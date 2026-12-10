package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import com.example.data.normalizePhoneNumber
import com.example.data.onGoogleSignInClicked
import com.example.data.startPhoneNumberVerification
import com.example.data.verifyPhoneOtpCode
import com.example.ui.components.BrandLogo
import com.google.firebase.auth.PhoneAuthProvider

@Composable
fun AuthPromptDialog(
    customLogoBase64: String,
    onAuthSuccess: () -> Unit,
    onOpenPolicy: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isGoogleLoading by remember { mutableStateOf(false) }
    var isPhoneLoading by remember { mutableStateOf(false) }
    var phoneInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val anyLoading = isGoogleLoading || isPhoneLoading

    Dialog(
        onDismissRequest = { if (!anyLoading) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.size(40.dp))
                    BrandLogo(customLogoBase64 = customLogoBase64, size = 56.dp)
                    IconButton(
                        onClick = onDismiss,
                        enabled = !anyLoading,
                        modifier = Modifier.testTag("close_auth_dialog_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Sign In")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Sign in to continue",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Continue with Google or Phone Number to start chatting, use voice mic, and save your work in Shree Ji AI.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (errorMessage != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // 1. Continue with Google
                Button(
                    onClick = {
                        errorMessage = null
                        isGoogleLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = {
                                isGoogleLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isGoogleLoading = false
                                errorMessage = msg
                            },
                            onAuthCancelled = { detail ->
                                isGoogleLoading = false
                                errorMessage = detail
                                    ?: "Google Sign-In did not finish. On an emulator, make sure a Google account is signed into Android Settings / Play Store, then tap 'Continue with Google' again."
                            }
                        )
                    },
                    enabled = !anyLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("continue_with_google_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    if (isGoogleLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Connecting Google...", fontWeight = FontWeight.SemiBold)
                    } else {
                        Text("Continue with Google", fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f))
                    Text(
                        text = "  OR  ",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Continue with Phone Number (OTP)
                if (verificationId == null) {
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("Phone Number") },
                        placeholder = { Text("+91 9876543210") },
                        leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        enabled = !anyLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("phone_number_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            errorMessage = null
                            isPhoneLoading = true
                            startPhoneNumberVerification(
                                context = context,
                                rawPhoneNumber = phoneInput,
                                resendToken = null,
                                scope = scope,
                                onCodeSent = { verId, token ->
                                    isPhoneLoading = false
                                    verificationId = verId
                                    resendToken = token
                                },
                                onAutoVerified = {
                                    isPhoneLoading = false
                                    onAuthSuccess()
                                },
                                onError = { msg ->
                                    isPhoneLoading = false
                                    errorMessage = msg
                                }
                            )
                        },
                        enabled = !anyLoading && phoneInput.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("send_otp_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isPhoneLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Sending OTP...", fontWeight = FontWeight.SemiBold)
                        } else {
                            Text("Continue with Phone Number", fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
                    Text(
                        text = "Enter the 6-digit OTP sent to ${normalizePhoneNumber(phoneInput)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { if (it.length <= 6) otpInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("6-Digit OTP") },
                        placeholder = { Text("123456") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        enabled = !anyLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("otp_code_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            errorMessage = null
                            isPhoneLoading = true
                            verifyPhoneOtpCode(
                                verificationId = verificationId.orEmpty(),
                                otpCode = otpInput,
                                scope = scope,
                                onSuccess = {
                                    isPhoneLoading = false
                                    onAuthSuccess()
                                },
                                onError = { msg ->
                                    isPhoneLoading = false
                                    errorMessage = msg
                                }
                            )
                        },
                        enabled = !anyLoading && otpInput.length >= 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("verify_otp_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isPhoneLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Verifying...", fontWeight = FontWeight.SemiBold)
                        } else {
                            Text("Verify OTP & Continue", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = {
                                verificationId = null
                                otpInput = ""
                                errorMessage = null
                            },
                            enabled = !anyLoading
                        ) {
                            Text("Change Number")
                        }
                        TextButton(
                            onClick = {
                                errorMessage = null
                                isPhoneLoading = true
                                startPhoneNumberVerification(
                                    context = context,
                                    rawPhoneNumber = phoneInput,
                                    resendToken = resendToken,
                                    scope = scope,
                                    onCodeSent = { verId, token ->
                                        isPhoneLoading = false
                                        verificationId = verId
                                        resendToken = token
                                    },
                                    onAutoVerified = {
                                        isPhoneLoading = false
                                        onAuthSuccess()
                                    },
                                    onError = { msg ->
                                        isPhoneLoading = false
                                        errorMessage = msg
                                    }
                                )
                            },
                            enabled = !anyLoading
                        ) {
                            Text("Resend OTP")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = { onOpenPolicy("privacy") }) {
                        Text("Privacy Policy", style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { onOpenPolicy("terms") }) {
                        Text("Terms", style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { onOpenPolicy("refund") }) {
                        Text("No Refund", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
