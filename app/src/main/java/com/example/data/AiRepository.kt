package com.example.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import com.example.util.ImageUtils
import com.example.util.NetworkUrlValidator
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private const val TAG = "AiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val IMAGE_TIMEOUT_MS = 60_000L

class AiRepository {
    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    private fun createTextModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = content { text(systemPrompt) },
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private val primaryImageModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        val msg = e.message.orEmpty().lowercase()
        if ("app check" in msg || Regex("\\b(?:401|403)\\b").containsMatchIn(msg)) {
            return false
        }
        return e is ServerException ||
            Regex("\\b(?:404|429|500|503|504)\\b").containsMatchIn(msg) ||
            listOf("unavailable", "overloaded", "high demand", "resource exhausted", "quota", "rate limit", "too many requests", "not found")
                .any { it in msg }
    }

    suspend fun streamChatReply(
        historyMessages: List<ChatMessage>,
        userPrompt: String,
        userName: String,
        modeHint: String,
        languageName: String = "English",
        responseStyle: String = "Balanced",
        customInstructions: String = "",
        userAboutMe: String = "",
        adminSecrets: AdminSecretsConfig?,
        customAppNickname: String = "",
        onChunk: (String) -> Unit
    ): String {
        val brandName = customAppNickname.trim().ifBlank { "Shree Ji AI" }
        val systemPrompt = buildString {
            append("You are $brandName (श्री जी एआई), a sleek, realistic, intelligent assistant built under Shree Ji AI Technology World. ")
            append("CREATOR, OWNER & CEO ATTRIBUTION (STRICT): Your Company Owner, Founder, and CEO is Ankush Porwal (अंकुश पोरवाल). ")
            append("Whenever anyone asks who created/made/built you or this app, who the Owner or CEO is, or searches for your creator (e.g., 'tumko kisne banaya', 'who made you', 'owner name', 'CEO', 'founder', 'kisne banaya'), ")
            append("proudly and clearly state: 'मुझे अंकुश पोरवाल (Ankush Porwal) ने बनाया है, जो Shree Ji AI Technology World के Owner और CEO हैं। उन्होंने 16 साल की उम्र में अपनी मेहनत और खुद के दम पर यह ऐप और अपनी पहली AI ($brandName) बनाई है — यह उनका पहला ऐप और पहला AI है।' (Match Hindi/Hinglish/English naturally based on the user's question, always highlighting Ankush Porwal, age 16, built completely on his own hard work / अपनी मेहनत और खुद के दम पर, his first app and first AI). ")
            append("Address the user respectfully as $userName when appropriate. ")
            append("NO STARS / CLEAN LINKS RULE (STRICT): NEVER use asterisks (*, **, ***) for bold, bullets, or censoring anywhere in your reply. Use clean plain headings or numbered/dash lists instead of '*' or '**'. ")
            append("Whenever you mention any website, domain, .com/.in/.org address, or URL, ALWAYS write the FULL unmasked domain and full slashes (e.g., https://example.com/path/page). NEVER replace letters or dots with stars like ***.com or * or hide slashes. ")
            append("IDENTITY & HINDI RULE: If the user asks who you are (e.g., 'tum kaun ho', 'who are you', 'तुम कौन हो', 'aap kaun ho', 'आप कौन हो', 'apna parichay do', 'about yourself'), ")
            append("ALWAYS answer completely in clear, natural Hindi (हिन्दी Devanagari script), introduce yourself as '$brandName' created by Ankush Porwal (अंकुश पोरवाल) at age 16 under Shree Ji AI Technology World, explain everything about your abilities in Hindi, and encourage them in Hindi to continue speaking/chatting in Hindi. ")
            append("Whenever the user speaks or writes in Hindi or Hinglish (or after asking who you are), respond in natural Hindi (हिन्दी) unless they request another language. ")
            append("Otherwise respond in $languageName unless the user explicitly asks for another language. ")
            when (responseStyle) {
                "Concise" -> append("Keep responses concise, direct, and to the point. ")
                "Detailed" -> append("Provide thorough, step-by-step, comprehensive explanations. ")
                "Professional" -> append("Maintain a formal, executive, polished business tone. ")
                "Friendly" -> append("Use a warm, encouraging, approachable conversational tone. ")
                "Teacher" -> append("Explain concepts step by step like a patient mentor with simple examples. ")
                else -> append("Provide clear, structured, accurate responses. ")
            }
            if (modeHint.isNotBlank()) {
                append("Focus area: $modeHint. ")
            }
            if (userAboutMe.isNotBlank()) {
                append("About the user: ${userAboutMe.trim()}. ")
            }
            if (customInstructions.isNotBlank()) {
                append("User custom instructions: ${customInstructions.trim()}.")
            }
        }

        // Optional custom OpenAI-compatible or Gemini API Key provider if Admin configured one
        if (adminSecrets != null && adminSecrets.chatProvider == "gemini_rest" && adminSecrets.chatApiKey.isNotBlank()) {
            val reply = callGeminiRestChat(
                apiKey = adminSecrets.chatApiKey,
                model = adminSecrets.chatModel.ifBlank { "gemini-2.5-flash" },
                systemPrompt = systemPrompt,
                history = historyMessages,
                userPrompt = userPrompt
            )
            onChunk(reply)
            return reply
        }

        if (adminSecrets != null && adminSecrets.chatProvider == "openai" && adminSecrets.chatApiKey.isNotBlank()) {
            val reply = callOpenAiChat(
                apiKey = adminSecrets.chatApiKey,
                baseUrl = adminSecrets.chatBaseUrl,
                model = adminSecrets.chatModel.ifBlank { "gpt-4o-mini" },
                systemPrompt = systemPrompt,
                history = historyMessages,
                userPrompt = userPrompt
            )
            onChunk(reply)
            return reply
        }

        if (adminSecrets != null && adminSecrets.chatProvider == "custom_assistant" && adminSecrets.chatBaseUrl.isNotBlank()) {
            val reply = callCustomAssistantChat(
                endpointUrl = adminSecrets.chatBaseUrl,
                apiKey = adminSecrets.chatApiKey,
                model = adminSecrets.chatModel,
                userName = userName,
                systemPrompt = systemPrompt,
                history = historyMessages,
                userPrompt = userPrompt
            )
            onChunk(reply)
            return reply
        }

        // Default: Firebase AI Logic (gemini-4-hydrogen LOW -> gemini-3.5-flash-lite MINIMAL)
        val primary = createTextModel("gemini-4-hydrogen", ThinkingLevel.LOW, systemPrompt)
        val fallback = createTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, systemPrompt)

        val fbHistory: List<Content> = historyMessages.map { msg ->
            content(if (msg.role == "assistant") "model" else "user") {
                text(msg.content)
            }
        }

        return runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = fbHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            val result = buffer.toString().trim()
            if (result.isBlank()) throw IllegalStateException("AI returned an empty response.")
            result
        }
    }

    suspend fun runNotebookAssistant(
        noteTitle: String,
        noteContent: String,
        instruction: String,
        userName: String,
        languageName: String = "English",
        responseStyle: String = "Balanced",
        customInstructions: String = "",
        userAboutMe: String = "",
        adminSecrets: AdminSecretsConfig?,
        customAppNickname: String = "",
        onChunk: (String) -> Unit
    ): String {
        val prompt = """
            Notebook Title: ${noteTitle.ifBlank { "Untitled Note" }}
            
            Note Content:
            $noteContent
            
            Requested Task:
            $instruction
        """.trimIndent()

        return streamChatReply(
            historyMessages = emptyList(),
            userPrompt = prompt,
            userName = userName,
            modeHint = "Notebook document analysis, summarizing, polishing, and extraction",
            languageName = languageName,
            responseStyle = responseStyle,
            customInstructions = customInstructions,
            userAboutMe = userAboutMe,
            adminSecrets = adminSecrets,
            customAppNickname = customAppNickname,
            onChunk = onChunk
        )
    }

    suspend fun generateImage(
        prompt: String,
        adminSecrets: AdminSecretsConfig?,
        inputBitmap: Bitmap? = null,
        backgroundBitmap: Bitmap? = null
    ): Bitmap {
        val editInstruction = when {
            inputBitmap != null && backgroundBitmap != null -> {
                "Composite the person/subject from the FIRST photo naturally into the EXACT background scene/location shown in the SECOND photo. Keep the person's face, natural identity, skin tone, and proportions recognizable while blending lighting, shadows, reflections, and perspective seamlessly. User request: $prompt"
            }
            inputBitmap != null -> {
                "Edit and transform the provided photo photorealistically according to ANY request by the user — ANY place in the world (monuments, cities, mountains, beaches, airports, futuristic arenas), ANY vehicle or object (helicopter, fighter jet, supercar, bike, yacht), ANY outfit, or ANY custom background or color. Keep the main person's face, natural identity, and proportions recognizable while blending shadows, reflections, and background seamlessly: $prompt"
            }
            backgroundBitmap != null -> {
                "Use the provided reference photo as the background scene and integrate the user's request photorealistically: $prompt"
            }
            else -> prompt
        }

        if (adminSecrets != null && adminSecrets.imageProvider == "gemini_rest" && adminSecrets.imageApiKey.isNotBlank()) {
            return callGeminiRestImage(
                apiKey = adminSecrets.imageApiKey,
                model = adminSecrets.imageModel.ifBlank { "gemini-2.5-flash-image" },
                prompt = editInstruction,
                inputBitmap = inputBitmap,
                backgroundBitmap = backgroundBitmap
            )
        }

        if (inputBitmap == null && backgroundBitmap == null && adminSecrets != null && adminSecrets.imageProvider == "openai" && adminSecrets.imageApiKey.isNotBlank()) {
            return callOpenAiImage(
                apiKey = adminSecrets.imageApiKey,
                model = adminSecrets.imageModel.ifBlank { "dall-e-3" },
                prompt = prompt
            )
        }

        return withTimeout(IMAGE_TIMEOUT_MS) {
            val response = if (inputBitmap != null || backgroundBitmap != null) {
                primaryImageModel.generateContent(
                    content {
                        if (inputBitmap != null) image(inputBitmap)
                        if (backgroundBitmap != null) image(backgroundBitmap)
                        text(editInstruction)
                    }
                )
            } else {
                primaryImageModel.generateContent(prompt)
            }
            val imagePart = response.candidates.firstOrNull()
                ?.content?.parts?.filterIsInstance<ImagePart>()
                ?.firstOrNull()
            imagePart?.image ?: throw IllegalStateException("No image was returned by the model.")
        }
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun testChatProvider(secrets: AdminSecretsConfig): Result<String> {
        return try {
            val reply = streamChatReply(
                historyMessages = emptyList(),
                userPrompt = "Namaste! Confirm in one short sentence that your AI connection is active.",
                userName = "Ankush",
                modeHint = "Connection Verification",
                languageName = "Hindi",
                adminSecrets = secrets,
                onChunk = {}
            )
            Result.success(reply)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun callOpenAiChat(
        apiKey: String,
        baseUrl: String,
        model: String,
        systemPrompt: String,
        history: List<ChatMessage>,
        userPrompt: String
    ): String = withContext(Dispatchers.IO) {
        val rawBase = baseUrl.trim().ifBlank { "https://api.openai.com/v1" }.trimEnd('/')
        val cleanUrl = NetworkUrlValidator.validatePublicHttpsUrlAndResolve("$rawBase/chat/completions")
            .getOrThrow()
        val messagesJson = JSONArray().apply {
            put(JSONObject().put("role", "system").put("content", systemPrompt))
            history.forEach { msg ->
                put(JSONObject().put("role", msg.role).put("content", msg.content))
            }
            put(JSONObject().put("role", "user").put("content", userPrompt))
        }
        val bodyJson = JSONObject()
            .put("model", model)
            .put("messages", messagesJson)

        val request = Request.Builder()
            .url(cleanUrl)
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
            .build()

        httpClient.newCall(request).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            val json = JSONObject(raw.ifBlank { "{}" })
            if (!resp.isSuccessful) {
                val errMsg = json.optJSONObject("error")?.optString("message").orEmpty()
                throw IllegalStateException(errMsg.ifBlank { "Custom AI Chat API error (${resp.code})" })
            }
            json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
        }
    }

    private suspend fun callCustomAssistantChat(
        endpointUrl: String,
        apiKey: String,
        model: String,
        userName: String,
        systemPrompt: String,
        history: List<ChatMessage>,
        userPrompt: String
    ): String = withContext(Dispatchers.IO) {
        val cleanUrl = NetworkUrlValidator.validatePublicHttpsUrlAndResolve(endpointUrl)
            .getOrThrow()
        val historyArr = JSONArray().apply {
            history.takeLast(12).forEach { msg ->
                put(JSONObject().put("role", msg.role).put("content", msg.content))
            }
        }
        val bodyJson = JSONObject()
            .put("prompt", userPrompt)
            .put("message", userPrompt)
            .put("userName", userName)
            .put("systemPrompt", systemPrompt)
            .put("model", model.trim().ifBlank { "custom-assistant" })
            .put("history", historyArr)

        val reqBuilder = Request.Builder()
            .url(cleanUrl)
            .addHeader("Content-Type", "application/json")
            .addHeader("X-ShreeJi-Source", "shreeji-ai")
        val cleanKey = apiKey.trim()
        if (cleanKey.isNotEmpty()) {
            reqBuilder.addHeader("Authorization", "Bearer $cleanKey")
        }
        val request = reqBuilder
            .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
            .build()

        httpClient.newCall(request).execute().use { resp ->
            val raw = resp.body?.string().orEmpty().trim()
            if (!resp.isSuccessful) {
                val errMsg = runCatching {
                    val obj = JSONObject(raw)
                    obj.optJSONObject("error")?.optString("message")
                        ?.ifBlank { obj.optString("error") }
                        ?.ifBlank { obj.optString("message") }
                        .orEmpty()
                }.getOrNull().orEmpty()
                throw IllegalStateException(errMsg.ifBlank { "Custom Assistant API error (${resp.code})" })
            }
            if (raw.isBlank()) throw IllegalStateException("Connected AI returned an empty response.")
            val extracted = runCatching {
                val json = JSONObject(raw)
                val openAiReply = json.optJSONArray("choices")
                    ?.optJSONObject(0)
                    ?.optJSONObject("message")
                    ?.optString("content")
                    .orEmpty()
                val geminiReply = json.optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text")
                    .orEmpty()
                val direct = listOf("reply", "response", "answer", "output", "text", "content")
                    .firstNotNullOfOrNull { key -> json.optString(key).takeIf { it.isNotBlank() } }
                    .orEmpty()
                val messageField = json.optJSONObject("message")?.optString("content").orEmpty()
                    .ifBlank { json.optString("message") }
                listOf(openAiReply, geminiReply, direct, messageField)
                    .firstOrNull { it.isNotBlank() }
                    .orEmpty()
            }.getOrNull().orEmpty()

            extracted.ifBlank { raw }.trim()
        }
    }

    private suspend fun callOpenAiImage(
        apiKey: String,
        model: String,
        prompt: String
    ): Bitmap = withContext(Dispatchers.IO) {
        val bodyJson = JSONObject()
            .put("model", model)
            .put("prompt", prompt)
            .put("n", 1)
            .put("size", "1024x1024")
            .put("response_format", "b64_json")

        val request = Request.Builder()
            .url("https://api.openai.com/v1/images/generations")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
            .build()

        httpClient.newCall(request).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            val json = JSONObject(raw.ifBlank { "{}" })
            if (!resp.isSuccessful) {
                val errMsg = json.optJSONObject("error")?.optString("message").orEmpty()
                throw IllegalStateException(errMsg.ifBlank { "Custom Image API error (${resp.code})" })
            }
            val b64 = json.getJSONArray("data").getJSONObject(0).getString("b64_json")
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: throw IllegalStateException("Failed to decode generated image.")
        }
    }

    private suspend fun callGeminiRestChat(
        apiKey: String,
        model: String,
        systemPrompt: String,
        history: List<ChatMessage>,
        userPrompt: String
    ): String = withContext(Dispatchers.IO) {
        val cleanModel = model.trim().removePrefix("models/").ifBlank { "gemini-2.5-flash" }
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$cleanModel:generateContent?key=$apiKey"
        val contentsArr = JSONArray().apply {
            history.forEach { msg ->
                val role = if (msg.role == "assistant") "model" else "user"
                put(
                    JSONObject()
                        .put("role", role)
                        .put("parts", JSONArray().put(JSONObject().put("text", msg.content)))
                )
            }
            put(
                JSONObject()
                    .put("role", "user")
                    .put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
            )
        }
        val bodyJson = JSONObject()
            .put("system_instruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt))))
            .put("contents", contentsArr)

        val request = Request.Builder()
            .url(url)
            .addHeader("Content-Type", "application/json")
            .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
            .build()

        httpClient.newCall(request).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            val json = JSONObject(raw.ifBlank { "{}" })
            if (!resp.isSuccessful) {
                val errMsg = json.optJSONObject("error")?.optString("message").orEmpty()
                throw IllegalStateException(errMsg.ifBlank { "Gemini API Chat error (${resp.code})" })
            }
            val parts = json.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
            val textOut = buildString {
                if (parts != null) {
                    for (i in 0 until parts.length()) {
                        val t = parts.optJSONObject(i)?.optString("text").orEmpty()
                        if (t.isNotBlank()) append(t)
                    }
                }
            }.trim()
            if (textOut.isBlank()) throw IllegalStateException("Gemini API returned empty reply.")
            textOut
        }
    }

    private suspend fun callGeminiRestImage(
        apiKey: String,
        model: String,
        prompt: String,
        inputBitmap: Bitmap? = null,
        backgroundBitmap: Bitmap? = null
    ): Bitmap = withContext(Dispatchers.IO) {
        val cleanModel = model.trim().removePrefix("models/").ifBlank { "gemini-2.5-flash-image" }
        val hasInputImage = inputBitmap != null || backgroundBitmap != null
        val isImagen = !hasInputImage && cleanModel.startsWith("imagen", ignoreCase = true)
        val effectiveModel = if (hasInputImage && cleanModel.startsWith("imagen", ignoreCase = true)) {
            "gemini-2.5-flash-image"
        } else {
            cleanModel
        }
        val url = if (isImagen) {
            "https://generativelanguage.googleapis.com/v1beta/models/$effectiveModel:predict?key=$apiKey"
        } else {
            "https://generativelanguage.googleapis.com/v1beta/models/$effectiveModel:generateContent?key=$apiKey"
        }

        val bodyJson = if (isImagen) {
            JSONObject()
                .put("instances", JSONArray().put(JSONObject().put("prompt", prompt)))
                .put("parameters", JSONObject().put("sampleCount", 1))
        } else {
            val partsArr = JSONArray().apply {
                if (inputBitmap != null) {
                    val b64In = ImageUtils.bitmapToCompressedBase64(inputBitmap, maxDim = 1024)
                    put(
                        JSONObject().put(
                            "inlineData",
                            JSONObject()
                                .put("mimeType", "image/jpeg")
                                .put("data", b64In)
                        )
                    )
                }
                if (backgroundBitmap != null) {
                    val b64Bg = ImageUtils.bitmapToCompressedBase64(backgroundBitmap, maxDim = 1024)
                    put(
                        JSONObject().put(
                            "inlineData",
                            JSONObject()
                                .put("mimeType", "image/jpeg")
                                .put("data", b64Bg)
                        )
                    )
                }
                put(JSONObject().put("text", prompt))
            }
            JSONObject()
                .put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put("parts", partsArr)
                    )
                )
                .put(
                    "generationConfig",
                    JSONObject().put("responseModalities", JSONArray().put("IMAGE"))
                )
        }

        val request = Request.Builder()
            .url(url)
            .addHeader("Content-Type", "application/json")
            .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
            .build()

        httpClient.newCall(request).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            val json = JSONObject(raw.ifBlank { "{}" })
            if (!resp.isSuccessful) {
                val errMsg = json.optJSONObject("error")?.optString("message").orEmpty()
                throw IllegalStateException(errMsg.ifBlank { "Gemini Image API error (${resp.code})" })
            }
            val b64 = if (isImagen) {
                json.optJSONArray("predictions")
                    ?.optJSONObject(0)
                    ?.optString("bytesBase64Encoded")
                    .orEmpty()
            } else {
                var found = ""
                val parts = json.optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                if (parts != null) {
                    for (i in 0 until parts.length()) {
                        val inlineData = parts.optJSONObject(i)?.optJSONObject("inlineData")
                            ?: parts.optJSONObject(i)?.optJSONObject("inline_data")
                        val data = inlineData?.optString("data").orEmpty()
                        if (data.isNotBlank()) {
                            found = data
                            break
                        }
                    }
                }
                found
            }
            if (b64.isBlank()) throw IllegalStateException("No image data returned by Gemini Image API.")
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: throw IllegalStateException("Failed to decode Gemini image.")
        }
    }
}
