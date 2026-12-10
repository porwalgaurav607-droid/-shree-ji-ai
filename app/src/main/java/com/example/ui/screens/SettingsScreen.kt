package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CustomChatAnimation
import com.example.data.NATURAL_AI_VOICES
import com.example.data.SUPPORTED_APP_LANGUAGES
import com.example.data.UserAppSettings
import com.example.data.UserProfile
import com.example.data.findAppLanguage
import com.example.ui.components.ALL_CHAT_ANIMATION_TYPES
import com.example.ui.components.BUILT_IN_CHAT_ANIMATIONS
import com.example.ui.theme.APP_THEME_PRESETS
import com.example.util.DeviceVoiceInfo
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun SettingsDialog(
    settings: UserAppSettings,
    adminThemePreset: String,
    customAnimations: List<CustomChatAnimation> = emptyList(),
    isSignedIn: Boolean,
    isAdmin: Boolean,
    userName: String,
    accountIdentity: String,
    companySupportGmail: String,
    userProfile: UserProfile?,
    availableDeviceVoices: List<DeviceVoiceInfo>,
    isGeneratingNaturalVoice: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSelectThemePreset: (String) -> Unit,
    onChangeChatFontScale: (Float) -> Unit,
    onToggleCompactDensity: (Boolean) -> Unit,
    onToggleShowChatBackground: (Boolean) -> Unit,
    onSelectPersonalChatBgMode: (String) -> Unit,
    onToggleVoiceGreeting: (Boolean) -> Unit,
    onToggleNaturalAiVoice: (Boolean) -> Unit,
    onSelectVoice: (String) -> Unit,
    onToggleAutoReadReplies: (Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onChangeVoiceSpeed: (Float) -> Unit,
    onChangeVoicePitch: (Float) -> Unit,
    onChangeResponseStyle: (String) -> Unit,
    onSavePersonalization: (String, String, String, Boolean) -> Unit,
    onToggleAutoScrollStreaming: (Boolean) -> Unit,
    onTogglePromptSuggestions: (Boolean) -> Unit,
    onToggleExpiryReminder: (Boolean) -> Unit,
    onToggleSaveChatHistory: (Boolean) -> Unit,
    onToggleHapticFeedback: (Boolean) -> Unit,
    onTestWelcomeVoice: () -> Unit,
    onExportWorkspace: () -> Unit,
    onClearAllChats: () -> Unit,
    onClearAllImages: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onEmailCompanySupport: () -> Unit,
    onOpenPolicy: (String) -> Unit,
    onRequestSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    var languageMenuExpanded by remember { mutableStateOf(false) }
    var nicknameDraft by remember(settings.userNickname) {
        mutableStateOf(settings.userNickname)
    }
    var aboutMeDraft by remember(settings.userAboutMe) {
        mutableStateOf(settings.userAboutMe)
    }
    var customInstructionsDraft by remember(settings.customInstructions) {
        mutableStateOf(settings.customInstructions)
    }
    var useMemoryDraft by remember(settings.useMemoryContext) {
        mutableStateOf(settings.useMemoryContext)
    }
    var confirmAction by remember { mutableStateOf<String?>(null) }

    val selectedLang = findAppLanguage(settings.languageCode)
    val adminPresetTitle = APP_THEME_PRESETS.firstOrNull { it.id == adminThemePreset }?.title ?: "Obsidian Tech"

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Settings",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Personalization, Language, Voice & Data Controls",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Account, Subscription & Owner Admin Access
                SettingsSectionCard(
                    icon = Icons.Outlined.AccountCircle,
                    title = "Account & Subscription"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isSignedIn) userName else "Guest Session",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (isSignedIn) accountIdentity else "Sign in with Google or Phone to save chats, tasks, notes & pro plans",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSignedIn) {
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier.testTag("settings_sign_out_button")
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sign Out")
                            }
                        } else {
                            Button(
                                onClick = onRequestSignIn,
                                modifier = Modifier.testTag("settings_sign_in_button")
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.Login, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sign In")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Current Plan: ${userProfile?.planDisplayName() ?: "Free Tier"}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = if (userProfile?.isProActive() == true)
                                    "${userProfile.remainingDays()} day(s) remaining • Ad-Free"
                                else
                                    "Upgrade for higher daily AI image limits & ad-free usage",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = onOpenPlans) {
                            Text("Manage")
                        }
                    }
                }

                // 2. Language Settings (App + Voice + AI Replies)
                SettingsSectionCard(
                    icon = Icons.Outlined.Language,
                    title = "App & AI Language"
                ) {
                    Text(
                        text = "Changes app labels, welcome speech voice, voice mic recognition, and AI response language.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Box {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { languageMenuExpanded = true }
                                .testTag("settings_language_selector")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = selectedLang.nativeName,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = selectedLang.displayName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(Icons.Outlined.ArrowDropDown, contentDescription = "Choose Language")
                            }
                        }

                        DropdownMenu(
                            expanded = languageMenuExpanded,
                            onDismissRequest = { languageMenuExpanded = false }
                        ) {
                            SUPPORTED_APP_LANGUAGES.forEach { lang ->
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(lang.nativeName, fontWeight = FontWeight.Medium)
                                                Text(
                                                    text = lang.displayName,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (lang.code == settings.languageCode) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    },
                                    onClick = {
                                        languageMenuExpanded = false
                                        onSelectLanguage(lang.code)
                                    }
                                )
                            }
                        }
                    }
                }

                // 3. Appearance, Chat Text Size & Chat Background (Photo / Animated / Video)
                SettingsSectionCard(
                    icon = Icons.Outlined.Palette,
                    title = "Appearance & Chat Display"
                ) {
                    SettingsToggleRow(
                        title = "Dark Mode",
                        subtitle = if (settings.isDarkTheme) "Dark mode active" else "Light mode active",
                        checked = settings.isDarkTheme,
                        onCheckedChange = onToggleDarkTheme,
                        tag = "settings_dark_theme_switch"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    Text(
                        text = "Color Theme",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = settings.themePreset == "admin_default" || settings.themePreset.isBlank(),
                            onClick = { onSelectThemePreset("admin_default") },
                            label = { Text("App Default ($adminPresetTitle)") },
                            modifier = Modifier.testTag("settings_theme_admin_default")
                        )
                        APP_THEME_PRESETS.forEach { preset ->
                            FilterChip(
                                selected = settings.themePreset == preset.id,
                                onClick = { onSelectThemePreset(preset.id) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(preset.previewColor)
                                    )
                                },
                                label = { Text(preset.title) },
                                modifier = Modifier.testTag("settings_theme_${preset.id}")
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    Text(
                        text = "Chat Text Size",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            0.88f to "Small",
                            1.0f to "Normal",
                            1.16f to "Large"
                        ).forEach { (scale, label) ->
                            FilterChip(
                                selected = kotlin.math.abs(settings.chatFontScale - scale) < 0.05f,
                                onClick = { onChangeChatFontScale(scale) },
                                label = { Text(label) }
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    SettingsToggleRow(
                        title = "Compact Message Density",
                        subtitle = "Fit more conversation bubbles on screen",
                        checked = settings.compactChatDensity,
                        onCheckedChange = onToggleCompactDensity,
                        tag = "settings_compact_density_switch"
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    SettingsToggleRow(
                        title = "Chat Background Animation",
                        subtitle = "Live animations are managed & pushed from Admin Panel",
                        checked = settings.showChatBackground,
                        onCheckedChange = onToggleShowChatBackground,
                        tag = "settings_show_chat_bg_switch"
                    )
                    if (settings.showChatBackground) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val isPlain = settings.personalChatBgMode == "none"
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = !isPlain,
                                onClick = { onSelectPersonalChatBgMode("admin_default") },
                                label = { Text("App Live Animation (Admin)") },
                                modifier = Modifier.testTag("settings_chat_bg_admin_default")
                            )
                            FilterChip(
                                selected = isPlain,
                                onClick = { onSelectPersonalChatBgMode("none") },
                                label = { Text("Plain") },
                                modifier = Modifier.testTag("settings_chat_bg_none")
                            )
                        }
                    }
                }

                // 4. Voice & Speech (Natural AI Voice + Device Voice Picker)
                SettingsSectionCard(
                    icon = Icons.Outlined.RecordVoiceOver,
                    title = "Voice & Speech"
                ) {
                    SettingsToggleRow(
                        title = "Welcome Voice Greeting",
                        subtitle = "Speaks greeting in your selected language (${selectedLang.nativeName}) on launch",
                        checked = settings.isVoiceEnabled,
                        onCheckedChange = onToggleVoiceGreeting,
                        tag = "settings_voice_greeting_switch"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    SettingsToggleRow(
                        title = "Natural AI Voice (Studio HD)",
                        subtitle = if (settings.useNaturalAiVoice)
                            "Human-like natural voice active for Hindi, Hinglish, English & all languages"
                        else
                            "Using fast device Text-to-Speech voices",
                        checked = settings.useNaturalAiVoice,
                        onCheckedChange = onToggleNaturalAiVoice,
                        tag = "settings_natural_voice_switch"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    SettingsToggleRow(
                        title = "Auto-Read AI Replies Aloud",
                        subtitle = "Automatically speak AI answers after each message",
                        checked = settings.autoReadReplies,
                        onCheckedChange = onToggleAutoReadReplies,
                        tag = "settings_auto_read_switch"
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Natural AI Voices (Tap to Preview)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    if (isGeneratingNaturalVoice) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        NATURAL_AI_VOICES.forEach { persona ->
                            val isSelected = settings.useNaturalAiVoice && settings.selectedVoiceId == persona.id
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectVoice(persona.id) }
                                    .testTag("voice_option_${persona.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = persona.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = persona.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = "Selected Voice",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Device Voices (${selectedLang.nativeName})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val isDeviceAutoSelected = !settings.useNaturalAiVoice &&
                            (settings.selectedVoiceId == "device_auto" || !settings.selectedVoiceId.startsWith("device:"))
                        FilterChip(
                            selected = isDeviceAutoSelected,
                            onClick = { onSelectVoice("device_auto") },
                            label = { Text("Device Auto (Best HD)") },
                            modifier = Modifier.testTag("voice_option_device_auto")
                        )
                        availableDeviceVoices.forEach { dv ->
                            FilterChip(
                                selected = !settings.useNaturalAiVoice && settings.selectedVoiceId == dv.id,
                                onClick = { onSelectVoice(dv.id) },
                                label = { Text(dv.label) }
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    Text(
                        text = "Speech Rate: ${((settings.voiceSpeed * 10).roundToInt() / 10.0)}x",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = settings.voiceSpeed,
                        onValueChange = onChangeVoiceSpeed,
                        valueRange = 0.7f..1.5f
                    )

                    Text(
                        text = "Device Pitch: ${((settings.voicePitch * 10).roundToInt() / 10.0)}x",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = settings.voicePitch,
                        onValueChange = onChangeVoicePitch,
                        valueRange = 0.7f..1.4f
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = onTestWelcomeVoice,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_welcome_voice_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Test Welcome Voice (${selectedLang.nativeName})")
                    }
                }

                // 5. Personalization, Memory & Custom Instructions (ChatGPT & Gemini Style)
                SettingsSectionCard(
                    icon = Icons.Outlined.Psychology,
                    title = "Personalization & Memory"
                ) {
                    OutlinedTextField(
                        value = nicknameDraft,
                        onValueChange = { nicknameDraft = it },
                        label = { Text("What should Shree Ji AI call you?") },
                        placeholder = { Text("Your name or nickname (used in chat & greetings)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_nickname_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = aboutMeDraft,
                        onValueChange = { aboutMeDraft = it },
                        label = { Text("More about you (Profession, study, goals)") },
                        placeholder = { Text("e.g., Business owner in Jaipur / Class 12 student") },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Response Style",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Balanced", "Concise", "Detailed", "Professional", "Friendly", "Teacher").forEach { style ->
                            FilterChip(
                                selected = settings.responseStyle == style,
                                onClick = { onChangeResponseStyle(style) },
                                label = { Text(style) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = customInstructionsDraft,
                        onValueChange = { customInstructionsDraft = it },
                        label = { Text("Custom Instructions (How should AI respond?)") },
                        placeholder = { Text("e.g., Explain step-by-step in simple language with examples") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_custom_instructions_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingsToggleRow(
                        title = "Use Conversation Memory",
                        subtitle = "AI remembers previous messages in the current chat thread",
                        checked = useMemoryDraft,
                        onCheckedChange = { useMemoryDraft = it },
                        tag = "settings_memory_context_switch"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            onSavePersonalization(
                                nicknameDraft,
                                aboutMeDraft,
                                customInstructionsDraft,
                                useMemoryDraft
                            )
                        },
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("save_personalization_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save Personalization")
                    }
                }

                // 6. General & Chat Controls
                SettingsSectionCard(
                    icon = Icons.Outlined.Tune,
                    title = "General & Notifications"
                ) {
                    SettingsToggleRow(
                        title = "Auto-Scroll Streaming Replies",
                        subtitle = "Automatically scroll down as AI writes responses",
                        checked = settings.autoScrollStreaming,
                        onCheckedChange = onToggleAutoScrollStreaming,
                        tag = "settings_autoscroll_switch"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    SettingsToggleRow(
                        title = "Quick Prompt Suggestions",
                        subtitle = "Show starter prompt chips on empty chat screen",
                        checked = settings.showPromptSuggestions,
                        onCheckedChange = onTogglePromptSuggestions,
                        tag = "settings_prompt_suggestions_switch"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    SettingsToggleRow(
                        title = "2-Day Plan Expiry Reminders",
                        subtitle = "Notify 2 days before your Pro recharge expires",
                        checked = settings.planExpiryReminderEnabled,
                        onCheckedChange = onToggleExpiryReminder,
                        tag = "settings_expiry_reminder_switch"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    SettingsToggleRow(
                        title = "Haptic Feedback",
                        subtitle = "Subtle vibration feedback when interacting with AI controls",
                        checked = settings.hapticFeedback,
                        onCheckedChange = onToggleHapticFeedback,
                        tag = "settings_haptic_switch"
                    )
                }

                // 7. Data Controls & Privacy
                SettingsSectionCard(
                    icon = Icons.Outlined.Security,
                    title = "Data Controls & Export"
                ) {
                    SettingsToggleRow(
                        title = "Save Chat History",
                        subtitle = if (settings.saveChatHistory)
                            "Conversations are saved to your account"
                        else
                            "Temporary Chat mode: messages are not saved",
                        checked = settings.saveChatHistory,
                        onCheckedChange = onToggleSaveChatHistory,
                        tag = "settings_save_history_switch"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onExportWorkspace,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export Chats, Notes & Tasks")
                    }

                    if (isSignedIn) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { confirmAction = "chats" },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Clear Chats")
                            }
                            OutlinedButton(
                                onClick = { confirmAction = "images" },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Clear Images")
                            }
                        }
                    }
                }

                // 8. Legal, Company Gmail & About
                SettingsSectionCard(
                    icon = Icons.Outlined.Info,
                    title = "About, Support & Legal"
                ) {
                    Text(
                        text = "Shree Ji AI • Version 1.0",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = if (isAdmin) {
                            Modifier.combinedClickable(
                                onClick = {},
                                onDoubleClick = onOpenAdminPanel,
                                onLongClick = onOpenAdminPanel
                            )
                        } else Modifier
                    )
                    Text(
                        text = "Operated by Shree Ji AI Technology World",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Founder, Owner & CEO: Ankush Porwal (Built at age 16)",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (companySupportGmail.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Company Support Gmail: $companySupportGmail",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = onEmailCompanySupport,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Outlined.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Email Company Support")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { onOpenPolicy("privacy") }) { Text("Privacy Policy") }
                        TextButton(onClick = { onOpenPolicy("terms") }) { Text("Terms") }
                        TextButton(onClick = { onOpenPolicy("refund") }) { Text("No Refund") }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (confirmAction != null) {
        val isChats = confirmAction == "chats"
        AlertDialog(
            onDismissRequest = { confirmAction = null },
            title = { Text(if (isChats) "Clear All Chat History?" else "Clear Saved AI Images?") },
            text = {
                Text(
                    if (isChats)
                        "This will permanently delete all saved conversation threads from your account."
                    else
                        "This will permanently delete your generated image history from your account."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmAction = null
                        if (isChats) onClearAllChats() else onClearAllImages()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete All")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmAction = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = title, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}
