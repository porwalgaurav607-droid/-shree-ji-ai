package com.example.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.Inet4Address
import java.net.InetAddress
import java.security.SecureRandom
import java.util.concurrent.TimeUnit

object ExternalBridgeHelper {
    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    fun generateSecureToken(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789"
        val random = SecureRandom()
        return buildString {
            append("sjai_")
            repeat(28) {
                append(alphabet[random.nextInt(alphabet.length)])
            }
        }
    }

    fun validateHttpsUrlSyntax(rawUrl: String): Result<String> {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter your external HTTPS Webhook / API URL."))
        }
        val parsed = trimmed.toHttpUrlOrNull()
            ?: return Result.failure(IllegalArgumentException("Invalid URL format. Example: https://your-server.com/webhook"))
        if (!parsed.isHttps) {
            return Result.failure(IllegalArgumentException("Only secure https:// URLs are allowed for app connections."))
        }
        val host = parsed.host.lowercase()
        if (host.isBlank() || host == "localhost" || host.endsWith(".local") || host.endsWith(".internal")) {
            return Result.failure(IllegalArgumentException("Localhost and internal network hosts are not allowed."))
        }
        if (isPrivateOrLoopbackHostLiteral(host)) {
            return Result.failure(IllegalArgumentException("Private or loopback IP addresses are not allowed."))
        }
        return Result.success(parsed.toString())
    }

    private fun isPrivateOrLoopbackHostLiteral(host: String): Boolean {
        if (host == "::1" || host == "[::1]" || host == "0.0.0.0") return true
        val ipv4 = Regex("""^(\d{1,3})\.(\d{1,3})\.(\d{1,3})\.(\d{1,3})$""").matchEntire(host) ?: return false
        val a = ipv4.groupValues[1].toIntOrNull() ?: return true
        val b = ipv4.groupValues[2].toIntOrNull() ?: return true
        return a == 127 || a == 10 || a == 0 ||
            (a == 169 && b == 254) ||
            (a == 192 && b == 168) ||
            (a == 172 && b in 16..31)
    }

    private fun isUnsafeResolvedAddress(addr: InetAddress): Boolean {
        if (addr.isAnyLocalAddress || addr.isLoopbackAddress || addr.isLinkLocalAddress ||
            addr.isSiteLocalAddress || addr.isMulticastAddress
        ) {
            return true
        }
        if (addr is Inet4Address) {
            val bytes = addr.address
            val a = bytes[0].toInt() and 0xFF
            val b = bytes[1].toInt() and 0xFF
            if (a == 100 && b in 64..127) return true // carrier-grade NAT 100.64.0.0/10
        }
        return false
    }

    suspend fun validatePublicHttpsUrlAndResolve(rawUrl: String): Result<String> = withContext(Dispatchers.IO) {
        val cleanUrl = validateHttpsUrlSyntax(rawUrl).getOrElse { return@withContext Result.failure(it) }
        val host = cleanUrl.toHttpUrlOrNull()?.host
            ?: return@withContext Result.failure(IllegalArgumentException("Invalid host."))
        try {
            val resolved = InetAddress.getAllByName(host)
            if (resolved.isEmpty() || resolved.any { isUnsafeResolvedAddress(it) }) {
                return@withContext Result.failure(
                    IllegalArgumentException("Target host resolves to a restricted private or loopback network.")
                )
            }
            Result.success(cleanUrl)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException(e.localizedMessage ?: "Could not verify external host."))
        }
    }

    suspend fun sendBridgeEvent(
        webhookUrl: String,
        authToken: String,
        targetAppName: String,
        eventType: String,
        data: JSONObject
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanUrl = validatePublicHttpsUrlAndResolve(webhookUrl).getOrElse {
                return@withContext Result.failure(it)
            }

            val bodyJson = JSONObject()
                .put("event", eventType)
                .put("sourceApp", "Shree Ji AI")
                .put("targetApp", targetAppName.trim().ifBlank { "External Assistant / App" })
                .put("creator", "Ankush Porwal")
                .put("timestampMs", System.currentTimeMillis())
                .put("data", data)

            val reqBuilder = Request.Builder()
                .url(cleanUrl)
                .addHeader("Content-Type", "application/json")
                .addHeader("X-ShreeJi-Source", "shreeji-ai")
            val cleanToken = authToken.trim()
            if (cleanToken.isNotEmpty()) {
                reqBuilder.addHeader("Authorization", "Bearer $cleanToken")
            }
            val request = reqBuilder
                .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("Connected app responded with HTTP ${resp.code}.")
                    )
                }
                Result.success("Connected successfully (HTTP ${resp.code})!")
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.localizedMessage ?: "Failed to connect to external app URL."))
        }
    }
}
