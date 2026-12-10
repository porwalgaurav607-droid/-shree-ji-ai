package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice as AndroidTtsVoice
import android.util.Base64
import android.util.Log
import com.example.data.AdminSecretsConfig
import com.example.data.NATURAL_AI_VOICES
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice as GeminiVoice
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.math.abs

data class DeviceVoiceInfo(
    val id: String,
    val rawName: String,
    val label: String,
    val isHd: Boolean,
    val localeTag: String
)

class TtsManager(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val cacheDir = File(appContext.cacheDir, "natural_tts_cache").apply { mkdirs() }
    private val ttsExceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Log.w("TtsManager", "Handled background TTS coroutine error safely", throwable)
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate + ttsExceptionHandler)

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private var activeNaturalJob: Job? = null
    private var isReady = false
    private var triedFallbackDefaultEngine = false

    private var pendingDeviceSpeech: String? = null
    private var currentLocale: Locale = Locale.US
    private var currentSpeechRate: Float = 1.0f
    private var currentPitch: Float = 1.0f
    private var useNaturalAiVoice: Boolean = true
    private var selectedVoiceId: String = "natural_kore"

    private var voiceProvider: String = "firebase_ai"
    private var voiceApiKey: String = ""
    private var voiceModel: String = "gemini-3.1-flash-tts-preview"

    private val _availableDeviceVoices = MutableStateFlow<List<DeviceVoiceInfo>>(emptyList())
    val availableDeviceVoices: StateFlow<List<DeviceVoiceInfo>> = _availableDeviceVoices.asStateFlow()

    private val _isGeneratingNaturalVoice = MutableStateFlow(false)
    val isGeneratingNaturalVoice: StateFlow<Boolean> = _isGeneratingNaturalVoice.asStateFlow()

    private val _voiceDiagnosticMessage = MutableStateFlow<String?>(null)
    val voiceDiagnosticMessage: StateFlow<String?> = _voiceDiagnosticMessage.asStateFlow()

    init {
        // Prefer Google Neural/HD TTS engine first for device fallback quality
        initEngine(enginePackage = "com.google.android.tts")
    }

    private fun initEngine(enginePackage: String?) {
        val listener = TextToSpeech.OnInitListener { status ->
            if (status == TextToSpeech.SUCCESS) {
                configureEngineAudio()
                applyDeviceVoiceSettings(currentLocale)
                refreshAvailableDeviceVoices()
                isReady = true
                pendingDeviceSpeech?.let { text ->
                    pendingDeviceSpeech = null
                    speakWithDeviceTtsInternal(text)
                }
            } else {
                Log.w("TtsManager", "Device TTS init failed (status=$status, pkg=$enginePackage)")
                if (!triedFallbackDefaultEngine && enginePackage != null) {
                    triedFallbackDefaultEngine = true
                    try {
                        tts?.shutdown()
                    } catch (_: Exception) {
                    }
                    initEngine(null)
                }
            }
        }
        tts = try {
            if (enginePackage != null) {
                TextToSpeech(appContext, listener, enginePackage)
            } else {
                TextToSpeech(appContext, listener)
            }
        } catch (e: Exception) {
            Log.w("TtsManager", "TextToSpeech constructor failed (pkg=$enginePackage)", e)
            if (!triedFallbackDefaultEngine && enginePackage != null) {
                triedFallbackDefaultEngine = true
                initEngine(null)
                return
            }
            null
        }
    }

    private fun configureEngineAudio() {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        try {
            tts?.setAudioAttributes(attrs)
        } catch (e: Exception) {
            Log.w("TtsManager", "Could not set AudioAttributes", e)
        }
    }

    fun updateVoiceConfig(
        locale: Locale,
        speechRate: Float,
        pitch: Float,
        useNaturalAiVoice: Boolean = this.useNaturalAiVoice,
        selectedVoiceId: String = this.selectedVoiceId
    ) {
        val localeChanged = currentLocale.language != locale.language || currentLocale.country != locale.country
        currentLocale = locale
        currentSpeechRate = speechRate.coerceIn(0.6f, 1.8f)
        currentPitch = pitch.coerceIn(0.6f, 1.6f)
        this.useNaturalAiVoice = useNaturalAiVoice
        this.selectedVoiceId = selectedVoiceId

        if (isReady) {
            applyDeviceVoiceSettings(currentLocale)
            if (localeChanged || _availableDeviceVoices.value.isEmpty()) {
                refreshAvailableDeviceVoices()
            }
        }
    }

    fun updateAdminVoiceConfig(
        provider: String,
        apiKey: String,
        model: String
    ) {
        voiceProvider = provider.ifBlank { "firebase_ai" }
        voiceApiKey = apiKey.trim()
        voiceModel = model.trim().ifBlank { "gemini-3.1-flash-tts-preview" }
    }

    fun clearVoiceDiagnostic() {
        _voiceDiagnosticMessage.value = null
    }

    private fun voiceQualityScore(voice: AndroidTtsVoice): Int {
        var score = voice.quality
        val lower = voice.name.lowercase(Locale.US)
        if ("neural" in lower || "wavenet" in lower || "studio" in lower || "journey" in lower) score += 250
        if ("network" in lower) score += 80
        if ("-in-" in lower || "_in_" in lower) score += 25
        return score
    }

    private fun refreshAvailableDeviceVoices() {
        val engine = tts ?: return
        val voices = try {
            engine.voices?.toList().orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
        if (voices.isEmpty()) {
            _availableDeviceVoices.value = emptyList()
            return
        }

        val targetLang = currentLocale.language
        val matching = voices.filter { v ->
            v.locale.language.equals(targetLang, ignoreCase = true)
        }.ifEmpty {
            voices.filter { v -> v.locale.language.equals("en", ignoreCase = true) }
        }

        val sorted = matching
            .sortedWith(
                compareByDescending<AndroidTtsVoice> { voiceQualityScore(it) }
                    .thenBy { it.name }
            )
            .take(8)
            .mapIndexed { idx, voice ->
                val isHd = voice.quality >= AndroidTtsVoice.QUALITY_HIGH ||
                    voice.name.contains("neural", ignoreCase = true) ||
                    voice.name.contains("wavenet", ignoreCase = true) ||
                    voice.name.contains("hd", ignoreCase = true)
                val countrySuffix = voice.locale.country.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
                val qualityTag = if (isHd) "HD" else "Standard"
                DeviceVoiceInfo(
                    id = "device:${voice.name}",
                    rawName = voice.name,
                    label = "${voice.locale.displayLanguage}$countrySuffix • Voice ${idx + 1} ($qualityTag)",
                    isHd = isHd,
                    localeTag = voice.locale.toLanguageTag()
                )
            }
        _availableDeviceVoices.value = sorted
    }

    private fun applyDeviceVoiceSettings(targetLocale: Locale) {
        val engine = tts ?: return
        val candidates = listOf(
            targetLocale,
            Locale.forLanguageTag("hi-IN"),
            Locale.forLanguageTag("en-IN"),
            Locale.US,
            Locale.ENGLISH,
            Locale.getDefault()
        )
        for (candidate in candidates) {
            val res = try {
                engine.setLanguage(candidate)
            } catch (_: Exception) {
                TextToSpeech.LANG_NOT_SUPPORTED
            }
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                break
            }
        }

        try {
            val voices = engine.voices.orEmpty()
            val explicitName = selectedVoiceId.removePrefix("device:").takeIf { selectedVoiceId.startsWith("device:") }
            val chosenVoice = if (!explicitName.isNullOrBlank()) {
                voices.firstOrNull { it.name == explicitName }
            } else {
                voices
                    .filter { it.locale.language.equals(targetLocale.language, ignoreCase = true) }
                    .maxByOrNull { voiceQualityScore(it) }
            }
            if (chosenVoice != null) {
                engine.voice = chosenVoice
            }
        } catch (_: Exception) {
        }

        try {
            engine.setSpeechRate(currentSpeechRate)
            engine.setPitch(currentPitch)
        } catch (_: Exception) {
        }
    }

    fun speak(
        text: String,
        enabled: Boolean,
        overrideSecrets: AdminSecretsConfig? = null
    ) {
        if (!enabled || text.isBlank()) return

        stopPlaybackOnly()

        val effectiveProvider = (overrideSecrets?.voiceProvider ?: voiceProvider).ifBlank { "firebase_ai" }
        val effectiveApiKey = (overrideSecrets?.voiceApiKey ?: voiceApiKey).trim()
        val effectiveModel = (overrideSecrets?.voiceModel ?: voiceModel).trim()

        val forceCustomVoiceTest = overrideSecrets != null
        val shouldUseNatural = forceCustomVoiceTest || (useNaturalAiVoice && !selectedVoiceId.startsWith("device:"))
        if (shouldUseNatural) {
            val cleanText = sanitizeTextForNaturalSpeech(text).take(1200)
            if (cleanText.isBlank()) return
            val persona = NATURAL_AI_VOICES.firstOrNull { it.id == selectedVoiceId } ?: NATURAL_AI_VOICES.first()
            val chunks = splitIntoSpeechChunks(cleanText, maxChunkLen = 220)
            if (chunks.isEmpty()) return

            activeNaturalJob = scope.launch {
                var nextStartIndex = 0
                try {
                    supervisorScope {
                        // Synthesize first chunk fast, then prefetch each next chunk while playing
                        var currentFileDeferred = async {
                            runCatching {
                                getOrGenerateNaturalAudio(
                                    text = chunks.first(),
                                    voiceName = persona.voiceName,
                                    provider = effectiveProvider,
                                    apiKey = effectiveApiKey,
                                    model = effectiveModel
                                )
                            }
                        }

                        for (index in chunks.indices) {
                            val firstResult = currentFileDeferred.await()
                            val audioFile = firstResult.getOrNull()
                                ?: firstResult.exceptionOrNull()?.let { throw it }
                                ?: getOrGenerateNaturalAudio(
                                    text = chunks[index],
                                    voiceName = persona.voiceName,
                                    provider = effectiveProvider,
                                    apiKey = effectiveApiKey,
                                    model = effectiveModel,
                                    markLoading = index == 0
                                )
                            if (audioFile == null || !audioFile.exists() || audioFile.length() <= 64L) {
                                throw IllegalStateException("Natural Gemini Voice returned empty audio.")
                            }
                            if (index == 0) {
                                _isGeneratingNaturalVoice.value = false
                                _voiceDiagnosticMessage.value = null
                            }

                            // Prefetch next chunk in parallel while this chunk plays cleanly
                            val nextDeferred = if (index + 1 < chunks.size) {
                                val nextText = chunks[index + 1]
                                async {
                                    runCatching {
                                        getOrGenerateNaturalAudio(
                                            text = nextText,
                                            voiceName = persona.voiceName,
                                            provider = effectiveProvider,
                                            apiKey = effectiveApiKey,
                                            model = effectiveModel,
                                            markLoading = false
                                        )
                                    }
                                }
                            } else null

                            val played = playAudioFileAndAwait(audioFile)
                            if (!played) {
                                audioFile.delete()
                                throw IllegalStateException("Natural audio playback error.")
                            }
                            nextStartIndex = index + 1
                            if (nextDeferred != null) {
                                currentFileDeferred = nextDeferred
                            }
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w("TtsManager", "Natural AI Voice ($effectiveProvider) failed; falling back to Device TTS", e)
                    val reason = e.message?.take(120)?.takeIf { it.isNotBlank() } ?: "network or quota error"
                    _voiceDiagnosticMessage.value = "Natural Voice ($effectiveProvider) fallback: $reason"
                    val remainingText = chunks.drop(nextStartIndex).joinToString(" ").trim()
                    if (remainingText.isNotEmpty()) {
                        speakWithDeviceTts(remainingText)
                    }
                } finally {
                    _isGeneratingNaturalVoice.value = false
                }
            }
        } else {
            speakWithDeviceTts(sanitizeTextForNaturalSpeech(text))
        }
    }

    private fun splitIntoSpeechChunks(text: String, maxChunkLen: Int = 220): List<String> {
        if (text.length <= maxChunkLen) return listOf(text)
        val rawSentences = text.split(Regex("(?<=[।.!?\\n])\\s+"))
        val result = mutableListOf<String>()
        val current = StringBuilder()

        fun flushCurrent() {
            val s = current.toString().trim()
            if (s.isNotEmpty()) result.add(s)
            current.clear()
        }

        for (sentence in rawSentences) {
            val s = sentence.trim()
            if (s.isEmpty()) continue
            if (s.length > maxChunkLen) {
                flushCurrent()
                var start = 0
                while (start < s.length) {
                    val end = minOf(start + maxChunkLen, s.length)
                    val splitPos = if (end < s.length) {
                        val lastSpace = s.lastIndexOf(' ', end)
                        if (lastSpace > start + 40) lastSpace else end
                    } else end
                    val part = s.substring(start, splitPos).trim()
                    if (part.isNotEmpty()) result.add(part)
                    start = if (splitPos > start) splitPos else end
                }
            } else if (current.isEmpty()) {
                current.append(s)
            } else if (current.length + 1 + s.length <= maxChunkLen) {
                current.append(' ').append(s)
            } else {
                flushCurrent()
                current.append(s)
            }
        }
        flushCurrent()
        return result.take(6)
    }

    private fun sanitizeTextForNaturalSpeech(raw: String): String {
        return raw
            .replace(Regex("```[\\s\\S]*?```"), " code snippet ")
            .replace(Regex("`([^`]*)`"), "$1")
            .replace(Regex("https?://\\S+"), "")
            .replace(Regex("[*_~#|>]+"), " ")
            .replace(Regex("(?m)^\\s*[-•]\\s+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private suspend fun getOrGenerateNaturalAudio(
        text: String,
        voiceName: String,
        provider: String,
        apiKey: String,
        model: String,
        markLoading: Boolean = true
    ): File? {
        val activeProvider = if (provider != "firebase_ai" && apiKey.isNotBlank()) provider else "firebase_ai"
        val ext = if (activeProvider == "openai" || activeProvider == "elevenlabs") "mp3" else "wav"
        val hash = sha256("v4|$activeProvider|$model|$voiceName|$text")
        val targetFile = File(cacheDir, "$hash.$ext")
        if (targetFile.exists() && targetFile.length() > 64L) {
            return targetFile
        }

        if (markLoading) {
            _isGeneratingNaturalVoice.value = true
        }
        return when (activeProvider) {
            "gemini_rest" -> generateViaGeminiRest(text, voiceName, apiKey, model, targetFile)
            "openai" -> generateViaOpenAiTts(text, voiceName, apiKey, model, targetFile)
            "elevenlabs" -> generateViaElevenLabs(text, apiKey, model, targetFile)
            else -> generateViaFirebaseAiWithRetry(text, voiceName, targetFile)
        }
    }

    @OptIn(PublicPreviewAPI::class)
    private suspend fun generateViaFirebaseAiWithRetry(
        text: String,
        voiceName: String,
        targetFile: File
    ): File {
        var lastError: Exception? = null
        val delays = listOf(450L, 1200L, 0L)
        for (attempt in 0..2) {
            try {
                return withContext(Dispatchers.IO) {
                    withTimeout(26_000L) {
                        val model = Firebase.ai.generativeModel(
                            modelName = "gemini-3.1-flash-tts-preview",
                            generationConfig = generationConfig {
                                responseModalities = listOf(ResponseModality.AUDIO)
                                speechConfig = SpeechConfig(voice = GeminiVoice(voiceName))
                            }
                        )
                        // Send pure clean text so Gemini's native neural prosody renders naturally without prompt artifacts
                        val response = model.generateContent(text)
                        val audioPart = response.candidates
                            .firstOrNull()
                            ?.content
                            ?.parts
                            ?.filterIsInstance<InlineDataPart>()
                            ?.firstOrNull()
                            ?: throw IllegalStateException("Gemini TTS returned empty audio part.")

                        val wavBytes = pcmToWavIfNeeded(audioPart.inlineData, audioPart.mimeType)
                        if (wavBytes.size <= 64) {
                            throw IllegalStateException("Gemini TTS audio buffer was empty.")
                        }

                        pruneOldCacheFiles()
                        targetFile.writeBytes(wavBytes)
                        targetFile
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                lastError = e
                Log.w("TtsManager", "Firebase AI TTS attempt ${attempt + 1} failed: ${e.message}")
                val waitMs = delays.getOrElse(attempt) { 0L }
                if (waitMs > 0L) delay(waitMs)
            }
        }
        throw lastError ?: IllegalStateException("Built-in Gemini TTS failed.")
    }

    private suspend fun generateViaGeminiRest(
        text: String,
        voiceName: String,
        apiKey: String,
        model: String,
        targetFile: File
    ): File = withContext(Dispatchers.IO) {
        val cleanModel = model.trim()
            .removePrefix("models/")
            .let { if (it.isBlank() || it == "gemini-3.1-flash-tts-preview") "gemini-2.5-flash-preview-tts" else it }
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$cleanModel:generateContent?key=$apiKey"
        val bodyJson = JSONObject()
            .put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", text))
                    )
                )
            )
            .put(
                "generationConfig",
                JSONObject()
                    .put("responseModalities", JSONArray().put("AUDIO"))
                    .put(
                        "speechConfig",
                        JSONObject().put(
                            "voiceConfig",
                            JSONObject().put(
                                "prebuiltVoiceConfig",
                                JSONObject().put("voiceName", voiceName)
                            )
                        )
                    )
            )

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
                throw IllegalStateException(errMsg.ifBlank { "Gemini Voice API error (${resp.code})" })
            }
            var foundData = ""
            var foundMime = "audio/L16;codec=pcm;rate=24000"
            val parts = json.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
            if (parts != null) {
                for (i in 0 until parts.length()) {
                    val inlineObj = parts.optJSONObject(i)?.optJSONObject("inlineData")
                        ?: parts.optJSONObject(i)?.optJSONObject("inline_data")
                    val b64 = inlineObj?.optString("data").orEmpty()
                    if (b64.isNotBlank()) {
                        foundData = b64
                        foundMime = inlineObj?.optString("mimeType")
                            ?.ifBlank { inlineObj.optString("mime_type") }
                            ?.ifBlank { foundMime }
                            ?: foundMime
                        break
                    }
                }
            }
            if (foundData.isBlank()) throw IllegalStateException("No audio returned by Gemini Voice API.")
            val decoded = Base64.decode(foundData, Base64.DEFAULT)
            val wavBytes = pcmToWavIfNeeded(decoded, foundMime)
            pruneOldCacheFiles()
            targetFile.writeBytes(wavBytes)
            targetFile
        }
    }

    private suspend fun generateViaOpenAiTts(
        text: String,
        voiceName: String,
        apiKey: String,
        model: String,
        targetFile: File
    ): File = withContext(Dispatchers.IO) {
        val cleanModel = model.trim().ifBlank { "gpt-4o-mini-tts" }
        val openAiVoice = when (voiceName.lowercase(Locale.US)) {
            "kore" -> "coral"
            "aoede" -> "nova"
            "zephyr" -> "shimmer"
            "leda" -> "alloy"
            "puck" -> "fable"
            "charon" -> "onyx"
            "orus" -> "echo"
            "fenrir" -> "ash"
            else -> "coral"
        }
        val bodyJson = JSONObject()
            .put("model", cleanModel)
            .put("input", text)
            .put("voice", openAiVoice)
            .put("response_format", "mp3")

        val request = Request.Builder()
            .url("https://api.openai.com/v1/audio/speech")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
            .build()

        httpClient.newCall(request).execute().use { resp ->
            val bytes = resp.body?.bytes() ?: ByteArray(0)
            if (!resp.isSuccessful) {
                val errText = runCatching {
                    JSONObject(String(bytes, Charsets.UTF_8)).optJSONObject("error")?.optString("message").orEmpty()
                }.getOrDefault("")
                throw IllegalStateException(errText.ifBlank { "OpenAI Voice API error (${resp.code})" })
            }
            if (bytes.size <= 64) throw IllegalStateException("OpenAI Voice API returned empty audio.")
            pruneOldCacheFiles()
            targetFile.writeBytes(bytes)
            targetFile
        }
    }

    private suspend fun generateViaElevenLabs(
        text: String,
        apiKey: String,
        voiceIdOrModel: String,
        targetFile: File
    ): File = withContext(Dispatchers.IO) {
        val cleanVoiceId = voiceIdOrModel.trim().let {
            if (it.isBlank() || it.startsWith("gemini") || it.startsWith("gpt") || it.startsWith("tts")) {
                "EXAVITQu4vr4xnSDxMaL"
            } else {
                it
            }
        }
        val url = "https://api.elevenlabs.io/v1/text-to-speech/$cleanVoiceId"
        val bodyJson = JSONObject()
            .put("text", text)
            .put("model_id", "eleven_multilingual_v2")

        val request = Request.Builder()
            .url(url)
            .addHeader("xi-api-key", apiKey)
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept", "audio/mpeg")
            .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
            .build()

        httpClient.newCall(request).execute().use { resp ->
            val bytes = resp.body?.bytes() ?: ByteArray(0)
            if (!resp.isSuccessful) {
                val errText = runCatching {
                    JSONObject(String(bytes, Charsets.UTF_8)).optJSONObject("detail")?.optString("message").orEmpty()
                }.getOrDefault("")
                throw IllegalStateException(errText.ifBlank { "ElevenLabs API error (${resp.code})" })
            }
            if (bytes.size <= 64) throw IllegalStateException("ElevenLabs returned empty audio.")
            pruneOldCacheFiles()
            targetFile.writeBytes(bytes)
            targetFile
        }
    }

    private fun pcmToWavIfNeeded(bytes: ByteArray, mimeType: String): ByteArray {
        val lower = mimeType.lowercase(Locale.US)
        val alreadyWav = bytes.size >= 12 &&
            bytes[0] == 'R'.code.toByte() &&
            bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() &&
            bytes[3] == 'F'.code.toByte()
        if (
            alreadyWav ||
            lower.contains("wav") ||
            lower.contains("mp3") ||
            lower.contains("mpeg") ||
            lower.contains("ogg") ||
            lower.contains("opus") ||
            lower.contains("aac") ||
            lower.contains("mp4")
        ) {
            return bytes
        }

        // Gemini TTS outputs audio/L16;codec=pcm;rate=24000 (16-bit signed little-endian mono PCM)
        val rateMatch = Regex("rate=(\\d+)").find(lower)
        val sampleRate = rateMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 24000
        val channels = 1
        val bitsPerSample = 16
        val byteRate = sampleRate * channels * (bitsPerSample / 8)
        val blockAlign = channels * (bitsPerSample / 8)
        val dataSize = bytes.size
        val chunkSize = 36 + dataSize

        return ByteArrayOutputStream(44 + dataSize).apply {
            write("RIFF".toByteArray(Charsets.US_ASCII))
            writeIntLE(chunkSize)
            write("WAVE".toByteArray(Charsets.US_ASCII))
            write("fmt ".toByteArray(Charsets.US_ASCII))
            writeIntLE(16) // PCM subchunk size
            writeShortLE(1) // AudioFormat = PCM (1)
            writeShortLE(channels)
            writeIntLE(sampleRate)
            writeIntLE(byteRate)
            writeShortLE(blockAlign)
            writeShortLE(bitsPerSample)
            write("data".toByteArray(Charsets.US_ASCII))
            writeIntLE(dataSize)
            write(bytes)
        }.toByteArray()
    }

    private fun ByteArrayOutputStream.writeIntLE(value: Int) {
        write(value and 0xFF)
        write((value shr 8) and 0xFF)
        write((value shr 16) and 0xFF)
        write((value shr 24) and 0xFF)
    }

    private fun ByteArrayOutputStream.writeShortLE(value: Int) {
        write(value and 0xFF)
        write((value shr 8) and 0xFF)
    }

    private fun pruneOldCacheFiles() {
        val files = cacheDir.listFiles()?.sortedBy { it.lastModified() } ?: return
        if (files.size > 40) {
            files.take(files.size - 30).forEach { it.delete() }
        }
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(32)
    }

    private suspend fun playAudioFileAndAwait(file: File): Boolean {
        requestSpeechAudioFocus()
        releaseMediaPlayer()

        return suspendCancellableCoroutine { cont ->
            try {
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    setDataSource(file.absolutePath)
                    prepare()
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && abs(currentSpeechRate - 1.0f) > 0.05f) {
                        try {
                            playbackParams = PlaybackParams().apply {
                                speed = currentSpeechRate.coerceIn(0.6f, 1.8f)
                            }
                        } catch (_: Exception) {
                        }
                    }
                    setVolume(1.0f, 1.0f)
                    setOnCompletionListener {
                        releaseMediaPlayer()
                        if (cont.isActive) cont.resume(true)
                    }
                    setOnErrorListener { _, what, extra ->
                        Log.w("TtsManager", "MediaPlayer error ($what, $extra)")
                        releaseMediaPlayer()
                        if (cont.isActive) cont.resume(false)
                        true
                    }
                    start()
                }
                mediaPlayer = mp
                cont.invokeOnCancellation {
                    releaseMediaPlayer()
                }
            } catch (e: Exception) {
                Log.e("TtsManager", "Failed to play Natural AI audio file", e)
                releaseMediaPlayer()
                if (cont.isActive) cont.resume(false)
            }
        }
    }

    private fun speakWithDeviceTts(text: String) {
        if (!isReady) {
            pendingDeviceSpeech = text
            return
        }
        speakWithDeviceTtsInternal(text)
    }

    private fun requestSpeechAudioFocus() {
        val am = audioManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .build()
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            }
        } catch (_: Exception) {
        }
    }

    private fun speakWithDeviceTtsInternal(text: String) {
        try {
            val hasDevanagari = text.any { it in '\u0900'..'\u097F' }
            val effectiveLocale = if (hasDevanagari) Locale.forLanguageTag("hi-IN") else currentLocale
            applyDeviceVoiceSettings(effectiveLocale)
            requestSpeechAudioFocus()
            val params = Bundle().apply {
                putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            }
            val code = tts?.speak(
                text,
                TextToSpeech.QUEUE_FLUSH,
                params,
                "shreeji_tts_${System.currentTimeMillis()}"
            )
            if (code == TextToSpeech.ERROR) {
                Log.w("TtsManager", "tts.speak returned ERROR; reinitializing")
                isReady = false
                pendingDeviceSpeech = text
                initEngine(if (triedFallbackDefaultEngine) "com.google.android.tts" else null)
            }
        } catch (e: Exception) {
            Log.e("TtsManager", "Failed to speak device TTS", e)
        }
    }

    private fun releaseMediaPlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    private fun stopPlaybackOnly() {
        activeNaturalJob?.cancel()
        activeNaturalJob = null
        _isGeneratingNaturalVoice.value = false
        pendingDeviceSpeech = null
        releaseMediaPlayer()
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun stop() {
        stopPlaybackOnly()
    }

    fun shutdown() {
        stopPlaybackOnly()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        } finally {
            tts = null
            isReady = false
        }
        scope.cancel()
    }
}
