package com.example.util

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.security.MessageDigest
import java.security.SecureRandom

object AdminSecurityHelper {

    private const val ITERATIONS = 5000

    fun hashPassword(password: String): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        val saltHex = salt.joinToString("") { "%02x".format(it) }
        val hashHex = computeIteratedHash(password, salt)
        return "$saltHex:$hashHex"
    }

    fun verifyPassword(password: String, storedValue: String): Boolean {
        if (storedValue.isBlank() || !storedValue.contains(":")) return false
        val parts = storedValue.split(":", limit = 2)
        if (parts.size != 2) return false
        val saltHex = parts[0]
        val expectedHash = parts[1]
        if (saltHex.length != 32) return false
        val salt = ByteArray(16) { idx ->
            saltHex.substring(idx * 2, idx * 2 + 2).toInt(16).toByte()
        }
        val actualHash = computeIteratedHash(password, salt)
        return MessageDigest.isEqual(
            actualHash.toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )
    }

    private fun computeIteratedHash(password: String, salt: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        var current = salt + password.toByteArray(Charsets.UTF_8)
        repeat(ITERATIONS) {
            current = digest.digest(current)
        }
        return current.joinToString("") { "%02x".format(it) }
    }

    fun biometricAvailability(context: Context): Int {
        val manager = BiometricManager.from(context)
        return manager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
        )
    }

    fun canAuthenticateBiometric(context: Context): Boolean {
        return biometricAvailability(context) == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun biometricStatusMessage(context: Context): String? {
        return when (biometricAvailability(context)) {
            BiometricManager.BIOMETRIC_SUCCESS -> null
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
                "This device has no fingerprint/biometric sensor."
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
                "Biometric sensor is currently unavailable."
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                "No fingerprint is enrolled on this device yet. Add one in Android Settings → Security, or unlock with your Master Password."
            else -> "Biometric authentication is not ready on this device."
        }
    }

    fun authenticate(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        negativeButtonText: String = "Use Master Password",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    onError(errString.toString())
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    onError("Fingerprint did not match. Please try again.")
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText(negativeButtonText)
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK
            )
            .build()

        prompt.authenticate(promptInfo)
    }
}
