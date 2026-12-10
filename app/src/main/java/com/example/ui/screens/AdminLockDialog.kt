package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.biometric.BiometricManager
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.fragment.app.FragmentActivity
import com.example.data.findActivity
import com.example.util.AdminSecurityHelper
import kotlinx.coroutines.delay

@Composable
fun AdminLockGateDialog(
    hasMasterPassword: Boolean,
    fingerprintEnabled: Boolean,
    onSetupLockAndUnlock: (password: String, enableFingerprint: Boolean) -> Unit,
    onVerifyPasswordAndUnlock: (password: String) -> Boolean,
    onBiometricUnlocked: () -> Unit,
    onSkipLockForNow: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val fragmentActivity = remember(context) { context.findActivity() as? FragmentActivity }
    val biometricStatus = remember(context) { AdminSecurityHelper.biometricAvailability(context) }
    val canBiometric = biometricStatus == BiometricManager.BIOMETRIC_SUCCESS
    val bioUnavailableMsg = remember(context) { AdminSecurityHelper.biometricStatusMessage(context) }

    var passwordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var enrollFingerprintOnSetup by remember { mutableStateOf(canBiometric) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun triggerFingerprintAuth() {
        val activity = fragmentActivity
        if (activity == null || !canBiometric) {
            errorMessage = bioUnavailableMsg ?: "Biometric sensor not available."
            return
        }
        errorMessage = null
        AdminSecurityHelper.authenticate(
            activity = activity,
            title = "Owner Admin Fingerprint",
            subtitle = "Verify your fingerprint to open Admin Panel",
            negativeButtonText = "Use Password",
            onSuccess = { onBiometricUnlocked() },
            onError = { err -> errorMessage = err }
        )
    }

    LaunchedEffect(hasMasterPassword, fingerprintEnabled) {
        if (hasMasterPassword && fingerprintEnabled && canBiometric && fragmentActivity != null) {
            delay(180L)
            triggerFingerprintAuth()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (fingerprintEnabled) Icons.Default.Fingerprint else Icons.Default.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (!hasMasterPassword) "Set Admin Lock" else "Owner Verification",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (!hasMasterPassword) {
                        "Set a Master Password for your Admin Panel. Once your fingerprint is added, removing it will always require this password."
                    } else if (fingerprintEnabled) {
                        "Scan your added fingerprint or enter your Admin Master Password to unlock."
                    } else {
                        "Enter your Admin Master Password to unlock the Admin Panel."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (!hasMasterPassword) {
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Create Master Password (min 4 chars)") },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_setup_password_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = confirmPasswordInput,
                        onValueChange = { confirmPasswordInput = it },
                        label = { Text("Confirm Master Password") },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_setup_confirm_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = enrollFingerprintOnSetup && canBiometric,
                            onCheckedChange = { enrollFingerprintOnSetup = it },
                            enabled = canBiometric
                        )
                        Text(
                            text = if (canBiometric) {
                                "Also add my Fingerprint Lock now"
                            } else {
                                bioUnavailableMsg ?: "Fingerprint sensor not enrolled"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val pw = passwordInput.trim()
                            val cf = confirmPasswordInput.trim()
                            if (pw.length < 4) {
                                errorMessage = "Password must be at least 4 characters."
                                return@Button
                            }
                            if (pw != cf) {
                                errorMessage = "Passwords do not match."
                                return@Button
                            }
                            if (enrollFingerprintOnSetup && canBiometric && fragmentActivity != null) {
                                AdminSecurityHelper.authenticate(
                                    activity = fragmentActivity,
                                    title = "Add Owner Fingerprint",
                                    subtitle = "Scan your fingerprint to lock Admin Panel",
                                    negativeButtonText = "Password Only",
                                    onSuccess = {
                                        onSetupLockAndUnlock(pw, true)
                                    },
                                    onError = { err ->
                                        errorMessage = err
                                    }
                                )
                            } else {
                                onSetupLockAndUnlock(pw, false)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_setup_unlock_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Set Lock & Open Admin", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = onSkipLockForNow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_skip_lock_button")
                    ) {
                        Text("Skip for Now (Add Lock Later)")
                    }
                } else {
                    if (fingerprintEnabled) {
                        Button(
                            onClick = { triggerFingerprintAuth() },
                            enabled = canBiometric,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_fingerprint_unlock_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Unlock with Fingerprint", fontWeight = FontWeight.SemiBold)
                        }
                        if (!canBiometric && bioUnavailableMsg != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = bioUnavailableMsg,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (biometricStatus == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED) {
                                TextButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                                        }
                                    }
                                ) {
                                    Text("Open Phone Fingerprint Settings")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Admin Master Password") },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_unlock_password_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            if (passwordInput.isBlank()) {
                                errorMessage = "Please enter your Master Password."
                                return@OutlinedButton
                            }
                            if (!onVerifyPasswordAndUnlock(passwordInput.trim())) {
                                errorMessage = "Incorrect Master Password."
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_password_unlock_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Unlock with Master Password")
                    }
                }
            }
        }
    }
}
