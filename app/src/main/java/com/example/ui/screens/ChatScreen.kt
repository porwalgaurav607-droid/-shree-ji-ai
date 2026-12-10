package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatMessage
import com.example.data.ChatThread
import com.example.data.CustomChatAnimation
import com.example.data.LocalizedUiStrings
import com.example.ui.components.BUILT_IN_CHAT_ANIMATIONS
import com.example.ui.components.BrandLogo
import com.example.ui.components.ChatBackgroundLayer

@Composable
fun ChatScreen(
    localizedStrings: LocalizedUiStrings,
    speechLocaleTag: String,
    customLogoBase64: String,
    chatBackgroundType: String,
    chatBackgroundBase64: String,
    chatBackgroundLocalImagePath: String,
    chatBackgroundLocalVideoPath: String,
    chatBackgroundVideoUrl: String,
    chatFontScale: Float,
    compactDensity: Boolean,
    autoScrollStreaming: Boolean,
    showPromptSuggestions: Boolean,
    customAnimations: List<CustomChatAnimation> = emptyList(),
    selectedAnimationMode: String = "admin_default",
    onSelectAnimationMode: (String) -> Unit = {},
    isSignedIn: Boolean,
    canChatWithoutSignIn: Boolean = false,
    isTemporaryMode: Boolean,
    activeThread: ChatThread?,
    messages: List<ChatMessage>,
    streamingReply: String?,
    isSending: Boolean,
    onSendMessage: (String) -> Unit,
    onSpeakMessage: (String) -> Unit,
    onRequireAuth: (() -> Unit) -> Unit,
    onVoiceError: (String) -> Unit,
    onNewChat: () -> Unit,
    onOpenDrawer: () -> Unit,
    onSwitchToTasks: () -> Unit = {},
    onSwitchToImages: () -> Unit = {},
    prefillPrompt: String? = null,
    onConsumePrefillPrompt: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var inputText by rememberSaveable { mutableStateOf("") }
    var showAnimationMenu by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(prefillPrompt) {
        if (!prefillPrompt.isNullOrBlank()) {
            inputText = prefillPrompt
            onConsumePrefillPrompt()
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotEmpty()) {
                inputText = if (inputText.isBlank()) spoken else "$inputText $spoken"
            }
        }
    }

    fun startVoiceDictation() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, speechLocaleTag)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Shree Ji AI")
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: Exception) {
            onVoiceError("Voice input is not supported on this device.")
        }
    }

    LaunchedEffect(messages.size, streamingReply, autoScrollStreaming) {
        if (!autoScrollStreaming) return@LaunchedEffect
        val total = messages.size + (if (streamingReply != null) 1 else 0)
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_chat_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = localizedStrings.chatHistory,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isTemporaryMode) "Temporary Chat"
                        else activeThread?.title ?: localizedStrings.newChat,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box {
                    val activePresetTitle = BUILT_IN_CHAT_ANIMATIONS
                        .firstOrNull { it.id == chatBackgroundType }?.shortLabel
                        ?: customAnimations.firstOrNull { it.id == chatBackgroundType }?.name?.take(8)
                        ?: "Live"
                    val animShortLabel = if (selectedAnimationMode == "none") "Plain" else activePresetTitle
                    TextButton(
                        onClick = { showAnimationMenu = true },
                        modifier = Modifier.testTag("chat_animation_picker_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Chat Animation Status",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(animShortLabel, maxLines = 1)
                    }
                    DropdownMenu(
                        expanded = showAnimationMenu,
                        onDismissRequest = { showAnimationMenu = false }
                    ) {
                        listOf(
                            "admin_default" to "Active Animation ($activePresetTitle)",
                            "none" to "Plain (Off)"
                        ).forEach { (modeId, label) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                trailingIcon = if (selectedAnimationMode == modeId || (selectedAnimationMode != "none" && modeId == "admin_default")) {
                                    { Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                onClick = {
                                    showAnimationMenu = false
                                    onSelectAnimationMode(modeId)
                                }
                            )
                        }
                    }
                }

                TextButton(
                    onClick = onNewChat,
                    modifier = Modifier.testTag("new_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = localizedStrings.newChat,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(localizedStrings.newChat, maxLines = 1)
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            ChatBackgroundLayer(
                bgType = chatBackgroundType,
                imageBase64 = chatBackgroundBase64,
                localImagePath = chatBackgroundLocalImagePath,
                localVideoPath = chatBackgroundLocalVideoPath,
                videoUrl = chatBackgroundVideoUrl,
                customAnimations = customAnimations,
                isActivePulse = isSending || streamingReply != null,
                modifier = Modifier.matchParentSize()
            )

            if (messages.isEmpty() && streamingReply == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.widthIn(max = 520.dp)
                    ) {
                        BrandLogo(customLogoBase64 = customLogoBase64, size = 68.dp)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = localizedStrings.welcomeTitle,
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = localizedStrings.welcomeSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        if (showPromptSuggestions) {
                            Spacer(modifier = Modifier.height(18.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                AssistChip(
                                    onClick = { onSendMessage("Create a weekly exam study plan for me.") },
                                    label = { Text("Study Plan") }
                                )
                                AssistChip(
                                    onClick = { onSendMessage("Suggest 5 scalable digital business ideas in India.") },
                                    label = { Text("Business Ideas") }
                                )
                            }
                            AssistChip(
                                onClick = { onSendMessage("Draft a crisp professional client proposal email.") },
                                label = { Text("Client Proposal") }
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = if (compactDensity) 10.dp else 14.dp,
                        vertical = if (compactDensity) 10.dp else 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(if (compactDensity) 8.dp else 12.dp)
                ) {
                    items(messages, key = { it.id.ifBlank { it.hashCode().toString() } }) { msg ->
                        MessageBubble(
                            role = msg.role,
                            content = msg.content,
                            fontScale = chatFontScale,
                            compactDensity = compactDensity,
                            onSpeakClick = if (msg.role == "assistant") {
                                { onSpeakMessage(msg.content) }
                            } else null,
                            onShareClick = if (msg.role == "assistant") {
                                {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, msg.content)
                                    }
                                    runCatching {
                                        context.startActivity(Intent.createChooser(shareIntent, "Send Reply to App"))
                                    }
                                }
                            } else null
                        )
                    }
                    if (streamingReply != null) {
                        item(key = "streaming_reply") {
                            MessageBubble(
                                role = "assistant",
                                content = streamingReply.ifBlank { "Thinking..." },
                                fontScale = chatFontScale,
                                compactDensity = compactDensity,
                                isStreaming = streamingReply.isBlank()
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (messages.isEmpty() && streamingReply == null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        tonalElevation = 2.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.testTag("chat_mode_pill_chat")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = localizedStrings.chatTab,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Surface(
                        onClick = onSwitchToTasks,
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        modifier = Modifier.testTag("chat_mode_pill_tasks")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = localizedStrings.tasksTab,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        onClick = onSwitchToImages,
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        modifier = Modifier.testTag("chat_mode_pill_images")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Image,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = localizedStrings.imagesTab,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 3.dp,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onNewChat,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = localizedStrings.newChat,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text(localizedStrings.messageHint) },
                        maxLines = 4,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input")
                    )
                    IconButton(
                        onClick = {
                            if (isSignedIn || canChatWithoutSignIn) {
                                startVoiceDictation()
                            } else {
                                onRequireAuth { startVoiceDictation() }
                            }
                        },
                        enabled = !isSending,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("voice_mic_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Voice Mic Input",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    FilledIconButton(
                        onClick = {
                            val toSend = inputText
                            if (isSignedIn || canChatWithoutSignIn) {
                                inputText = ""
                                onSendMessage(toSend)
                            } else {
                                onRequireAuth {
                                    inputText = ""
                                    onSendMessage(toSend)
                                }
                            }
                        },
                        enabled = inputText.isNotBlank() && !isSending,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("send_chat_button"),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        if (isSending) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send Message",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(
    role: String,
    content: String,
    fontScale: Float = 1.0f,
    compactDensity: Boolean = false,
    isStreaming: Boolean = false,
    onSpeakClick: (() -> Unit)? = null,
    onShareClick: (() -> Unit)? = null
) {
    val isUser = role == "user"
    val baseStyle = MaterialTheme.typography.bodyLarge
    val scaledSize = (baseStyle.fontSize.value * fontScale).sp
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 520.dp),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = if (compactDensity) 11.dp else 14.dp,
                    vertical = if (compactDensity) 7.dp else 10.dp
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isStreaming) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    }
                    val textColor = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    val linkColor = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                    val annotatedContent = remember(content, linkColor, isUser) {
                        if (isUser) AnnotatedString(content) else buildCleanChatAnnotatedText(content, linkColor)
                    }
                    Text(
                        text = annotatedContent,
                        style = baseStyle.copy(fontSize = scaledSize, lineHeight = (scaledSize.value * 1.42f).sp),
                        color = textColor
                    )
                }
                if (!isUser && !isStreaming && (onSpeakClick != null || onShareClick != null)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onShareClick != null) {
                            IconButton(
                                onClick = onShareClick,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = "Send Reply to Another App",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        if (onSpeakClick != null) {
                            IconButton(
                                onClick = onSpeakClick,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Read Reply Aloud",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val URL_EXTRACT_REGEX = Regex(
    """((?:https?://)?(?:[a-zA-Z0-9-]+\.)+(?:com|in|org|net|edu|gov|io|ai|co|app|dev|me|xyz|info)(?:/[^\s\])<>]*)?)""",
    RegexOption.IGNORE_CASE
)

private val MARKDOWN_LINK_REGEX = Regex("""\[([^\]]+)]\((https?://[^)\s]+)\)""")

private fun buildCleanChatAnnotatedText(raw: String, linkColor: Color): AnnotatedString {
    // Convert markdown [label](url) cleanly while keeping full URL with slashes intact
    var cleaned = raw.replace(MARKDOWN_LINK_REGEX) { match ->
        val label = match.groupValues[1].trim()
        val url = match.groupValues[2].trim()
        if (label.equals(url, ignoreCase = true) || label.contains('.')) url else "$label ($url)"
    }
    // Replace markdown bullet "* " with clean bullet dot "• " and strip stray **bold** stars
    cleaned = cleaned.lines().joinToString("\n") { line ->
        val trimmedStart = line.trimStart()
        val indent = line.substring(0, line.length - trimmedStart.length)
        val normalizedLine = when {
            trimmedStart.startsWith("* ") -> "$indent• ${trimmedStart.removePrefix("* ")}"
            trimmedStart.startsWith("- ") -> "$indent• ${trimmedStart.removePrefix("- ")}"
            else -> line
        }
        normalizedLine.replace(Regex("^#{1,6}\\s+"), "")
    }
    cleaned = cleaned.replace("**", "").replace("*", "")

    return buildAnnotatedString {
        var lastIdx = 0
        for (match in URL_EXTRACT_REGEX.findAll(cleaned)) {
            if (match.range.first > lastIdx) {
                append(cleaned.substring(lastIdx, match.range.first))
            }
            val displayUrl = match.value.trimEnd('.', ',', ';', ':', '!', '?')
            val trailingPunctuation = match.value.substring(displayUrl.length)
            val targetUrl = if (displayUrl.startsWith("http://", ignoreCase = true) ||
                displayUrl.startsWith("https://", ignoreCase = true)
            ) {
                displayUrl
            } else {
                "https://$displayUrl"
            }
            withLink(
                LinkAnnotation.Url(
                    url = targetUrl,
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = linkColor,
                            textDecoration = TextDecoration.Underline,
                            fontWeight = FontWeight.Medium
                        )
                    )
                )
            ) {
                append(displayUrl)
            }
            append(trailingPunctuation)
            lastIdx = match.range.last + 1
        }
        if (lastIdx < cleaned.length) {
            append(cleaned.substring(lastIdx))
        }
    }
}

