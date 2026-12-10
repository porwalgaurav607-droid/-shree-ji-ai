package com.example.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.net.Inet4Address
import java.net.InetAddress

object NetworkUrlValidator {
    fun validateHttpsUrlSyntax(rawUrl: String): Result<String> {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter a valid HTTPS URL."))
        }
        val parsed = trimmed.toHttpUrlOrNull()
            ?: return Result.failure(IllegalArgumentException("Invalid URL format. Example: https://your-server.com/chat"))
        if (!parsed.isHttps) {
            return Result.failure(IllegalArgumentException("Only secure https:// URLs are allowed."))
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
            if (a == 100 && b in 64..127) return true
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
}
