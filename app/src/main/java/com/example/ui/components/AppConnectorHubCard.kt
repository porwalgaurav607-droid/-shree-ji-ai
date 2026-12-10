package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.util.ExternalBridgeHelper

private data class DeepLinkCommandItem(
    val title: String,
    val uri: String
)

private val CONNECTOR_DEEP_LINKS = listOf(
    DeepLinkCommandItem("AI Chat Command", "shreejiai://chat?prompt=Namaste"),
    DeepLinkCommandItem("Photo / Background Edit", "shreejiai://image?prompt=Paris+Eiffel+Tower+background"),
    DeepLinkCommandItem("Add Task Command", "shreejiai://tasks?title=Edit+Video+Reel")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppConnectorHubCard(
    bridgeEnabled: Boolean,
    bridgeName: String,
    webhookUrl: String,
    bridgeToken: String,
    onBridgeEnabledChange: (Boolean) -> Unit,
    onBridgeNameChange: (String) -> Unit,
    onWebhookUrlChange: (String) -> Unit,
    onBridgeTokenChange: (String) -> Unit,
    onTestConnection: () -> Unit,
    onSaveBridge: () -> Unit
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    var showToken by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Hub,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Connect App, Assistant & Video Apps",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "अपने किसी भी Future App, Video App या Assistant को कैसे जोड़ें:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "1. Video App / दूसरा Android App जोड़ें: किसी भी दूसरे ऐप से shreejiai://chat?prompt=... या shreejiai://image?prompt=... लिंक खोलें, या अपनी फोटो को Share -> Shree Ji AI करें। Shree Ji AI से बनी फोटो पर भी 'Send to App' दबाकर सीधे अपने Video App में भेजें।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "2. Siri AI / Voice Assistant जोड़ें: Siri केवल Apple iPhone पर चलता है — उसे जोड़ने के लिए iPhone Apple Shortcuts में नीचे दिया HTTPS Webhook URL व Token लगाएं। Android पर Google Assistant, Tasker या आपका अपना Assistant सीधे shreejiai:// लिंक से जुड़ जाता है।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "3. अपना खुद का AI Assistant / कोई भी AI जोड़ें: ऊपर 'Gemini, Custom AI & Photo APIs' कार्ड में जाकर 'My Own AI (Custom URL)' या 'OpenAI / Groq / DeepSeek' चुनें, अपने AI सर्वर का https://... लिंक व Secret Token डालें और Save करें — पूरा चैट आपके AI से चलने लगेगा!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "1-Tap Deep Link Commands (For Future Apps & Shortcuts)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CONNECTOR_DEEP_LINKS.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = item.uri,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(item.uri))
                                    Toast.makeText(context, "Copied: ${item.uri}", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy ${item.title}", modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.uri)))
                                    }.onFailure {
                                        Toast.makeText(context, "Could not launch deep link", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            ) {
                                Icon(Icons.Outlined.OpenInNew, contentDescription = "Test ${item.title}", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "External Assistant / Video App Bridge",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Connect Siri Shortcuts, Video Server, n8n, or your custom API via HTTPS + Secret Token.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = bridgeEnabled,
                    onCheckedChange = onBridgeEnabledChange,
                    modifier = Modifier.testTag("admin_bridge_enable_switch")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = bridgeName,
                onValueChange = onBridgeNameChange,
                label = { Text("Connected App / Assistant Name") },
                placeholder = { Text("e.g., Siri Shortcuts / My Video App / Custom Assistant") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_bridge_name_input"),
                shape = RoundedCornerShape(10.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = webhookUrl,
                onValueChange = onWebhookUrlChange,
                label = { Text("External HTTPS Webhook / API URL") },
                placeholder = { Text("https://your-app-server.com/shreeji-hook") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_bridge_url_input"),
                shape = RoundedCornerShape(10.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = bridgeToken,
                onValueChange = onBridgeTokenChange,
                label = { Text("Bridge Secret Token (Bearer Auth)") },
                placeholder = { Text("sjai_...") },
                visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showToken = !showToken }) {
                            Icon(
                                imageVector = if (showToken) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle Token Visibility"
                            )
                        }
                        if (bridgeToken.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(bridgeToken))
                                    Toast.makeText(context, "Secret token copied", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy Token", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_bridge_token_input"),
                shape = RoundedCornerShape(10.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = {
                        val newToken = ExternalBridgeHelper.generateSecureToken()
                        onBridgeTokenChange(newToken)
                        Toast.makeText(context, "New Bridge Token generated! Tap Save Bridge.", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("admin_bridge_generate_token_button")
                ) {
                    Icon(Icons.Outlined.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Generate Secret Token")
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onTestConnection,
                    modifier = Modifier.testTag("admin_bridge_test_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Outlined.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Test Connection")
                }
                Button(
                    onClick = onSaveBridge,
                    modifier = Modifier.testTag("admin_bridge_save_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Save App Connector")
                }
            }
        }
    }
}
