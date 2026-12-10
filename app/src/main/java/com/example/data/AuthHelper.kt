package com.example.data

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

const val OWNER_ADMIN_EMAIL = "porwalgaurav607@gmail.com"

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun isVerifiedOwnerAdmin(user: FirebaseUser?, secondaryAdminEmail: String = ""): Boolean {
    if (user == null) return false
    val googleProvider = user.providerData.firstOrNull { it.providerId == "google.com" && !it.email.isNullOrBlank() }
    val email = user.email?.trim()?.takeIf { it.isNotBlank() }
        ?: googleProvider?.email?.trim()
        ?: return false
    val emailVerified = user.isEmailVerified || googleProvider != null
    if (!emailVerified) return false
    if (email.equals(OWNER_ADMIN_EMAIL, ignoreCase = true)) return true
    val secondary = secondaryAdminEmail.trim()
    return secondary.isNotBlank() && email.equals(secondary, ignoreCase = true)
}

fun isSecretAdminOpenCommand(prompt: String): Boolean {
    val normalized = prompt.trim().lowercase().replace(Regex("\\s+"), " ")
    if (normalized.isEmpty() || normalized.length > 55) return false

    val exactCommands = setOf(
        "#admin",
        "admin",
        "open admin",
        "open admin panel",
        "show admin",
        "show admin panel",
        "admin kholo",
        "admin panel kholo",
        "admin panel",
        "admin mode",
        "owner admin",
        "open owner panel",
        "एडमिन",
        "एडमिन खोलो",
        "एडमिन खोल",
        "एडमिन पैनल",
        "एडमिन पैनल खोलो",
        "एडमिन पैनल खोल"
    )
    if (normalized in exactCommands) return true

    val hasQuestionPrefix = normalized.startsWith("what ") ||
        normalized.startsWith("why ") ||
        normalized.startsWith("how ") ||
        normalized.contains("kya hai") ||
        normalized.contains("क्या है")
    if (hasQuestionPrefix) return false

    val mentionsAdmin = "admin" in normalized || "एडमिन" in normalized
    if (!mentionsAdmin) return false

    val actionWords = listOf("open", "show", "khol", "panel", "unlock", "launch", "खोल", "दिखा", "पैनल")
    return actionWords.any { it in normalized }
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val activityContext = context.findActivity() ?: context
            val cred = credentialManager.getCredential(activityContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelled: (String?) -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val activityContext = context.findActivity() ?: context
            val cred = credentialManager.getCredential(activityContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type received.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            val detail = e.errorMessage?.toString()?.takeIf { it.isNotBlank() }
            onAuthCancelled(detail)
        } catch (e: NoCredentialException) {
            Log.w("Auth", "No Google credentials available on device", e)
            onAuthError("No Google account found on this device/emulator. Open Android Settings → Accounts (or Play Store) to add a Google account, or use Phone Number OTP below.")
        } catch (e: GetCredentialException) {
            Log.e("Auth", "CredentialManager error (${e.type}): ${e.errorMessage}", e)
            val raw = e.errorMessage?.toString() ?: e.localizedMessage
            onAuthError(raw ?: "Google Sign-In failed (${e.type}).")
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Google Sign-In failed")
        }
    }
}

fun normalizePhoneNumber(raw: String): String {
    val cleaned = raw.trim().replace(" ", "").replace("-", "").replace("(", "").replace(")", "")
    if (cleaned.isEmpty()) return ""
    return when {
        cleaned.startsWith("+") -> cleaned
        cleaned.length == 10 && cleaned.all { it.isDigit() } -> "+91$cleaned"
        cleaned.all { it.isDigit() } -> "+$cleaned"
        else -> cleaned
    }
}

fun startPhoneNumberVerification(
    context: Context,
    rawPhoneNumber: String,
    resendToken: PhoneAuthProvider.ForceResendingToken?,
    scope: CoroutineScope,
    onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken) -> Unit,
    onAutoVerified: () -> Unit,
    onError: (String) -> Unit
) {
    val activity = context.findActivity()
    if (activity == null) {
        onError("Phone verification requires an active screen context.")
        return
    }
    val formatted = normalizePhoneNumber(rawPhoneNumber)
    if (!formatted.matches(Regex("^\\+[1-9]\\d{7,14}$"))) {
        onError("Please enter a valid 10-digit mobile number or include country code (e.g., +919876543210).")
        return
    }

    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            scope.launch {
                try {
                    Firebase.auth.signInWithCredential(credential).await()
                    onAutoVerified()
                } catch (e: Exception) {
                    Log.e("Auth", "Auto phone verification sign-in failed", e)
                    onError(e.localizedMessage ?: "Phone sign-in failed.")
                }
            }
        }

        override fun onVerificationFailed(e: FirebaseException) {
            Log.e("Auth", "Phone verification failed", e)
            val msg = when {
                e is FirebaseAuthInvalidCredentialsException ->
                    "Invalid phone number format. Include country code (e.g., +91...)."
                e is FirebaseTooManyRequestsException ->
                    "Too many OTP requests. Please wait a bit or use Continue with Google."
                e is FirebaseAuthException && (
                    e.errorCode.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ||
                        e.message?.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) == true
                    ) ->
                    "Phone OTP provider needs to be enabled in Firebase Console (Authentication → Sign-in method → Phone). You can use Continue with Google right away."
                else -> e.localizedMessage ?: "Failed to send OTP. Please try again or use Google."
            }
            onError(msg)
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            onCodeSent(verificationId, token)
        }
    }

    val builder = PhoneAuthOptions.newBuilder(Firebase.auth)
        .setPhoneNumber(formatted)
        .setTimeout(60L, TimeUnit.SECONDS)
        .setActivity(activity)
        .setCallbacks(callbacks)
    if (resendToken != null) {
        builder.setForceResendingToken(resendToken)
    }
    PhoneAuthProvider.verifyPhoneNumber(builder.build())
}

fun verifyPhoneOtpCode(
    verificationId: String,
    otpCode: String,
    scope: CoroutineScope,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val cleanOtp = otpCode.trim()
    if (cleanOtp.length < 6) {
        onError("Enter the 6-digit OTP sent to your phone.")
        return
    }
    scope.launch {
        try {
            val credential = PhoneAuthProvider.getCredential(verificationId, cleanOtp)
            Firebase.auth.signInWithCredential(credential).await()
            onSuccess()
        } catch (e: Exception) {
            Log.e("Auth", "OTP verification failed", e)
            onError(e.localizedMessage ?: "Invalid OTP code. Please check and try again.")
        }
    }
}

fun performSignOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
