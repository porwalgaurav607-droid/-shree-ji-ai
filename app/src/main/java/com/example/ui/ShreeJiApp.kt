package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.AdminSecretsConfig
import com.example.data.PreferencesManager
import com.example.data.SubscriptionPlan
import com.example.data.findAppLanguage
import com.example.data.getLocalizedStrings
import com.example.data.performSignOut
import com.example.ui.components.ALL_CHAT_ANIMATION_TYPES
import com.example.ui.components.BannerAdSlot
import com.example.ui.components.BrandLogo
import com.example.ui.components.CinematicLaunchSplashOverlay
import com.example.ui.components.InterstitialAdDialog
import com.example.ui.components.PlansDialog
import com.example.ui.components.PolicyDialog
import com.example.ui.components.RazorpayCheckoutDialog
import com.example.ui.screens.AdminLockGateDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthPromptDialog
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.ImageGenScreen
import com.example.ui.screens.NotebookScreen
import com.example.ui.screens.SettingsDialog
import com.example.ui.screens.TasksScreen
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ShreeJiMainShell(
    viewModel: ShreeJiViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val authUser by viewModel.authUser.collectAsStateWithLifecycle()
    val isSignedIn by viewModel.isSignedIn.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val globalConfig by viewModel.globalConfig.collectAsStateWithLifecycle()
    val adminSecrets by viewModel.adminSecrets.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsersForAdmin.collectAsStateWithLifecycle()
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val activeChatId by viewModel.activeChatId.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val streamingReply by viewModel.streamingReply.collectAsStateWithLifecycle()
    val isChatSending by viewModel.isChatSending.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val notebooks by viewModel.notebooks.collectAsStateWithLifecycle()
    val notebookAiOutput by viewModel.notebookAiOutput.collectAsStateWithLifecycle()
    val isNotebookAiLoading by viewModel.isNotebookAiLoading.collectAsStateWithLifecycle()
    val generatedImages by viewModel.generatedImages.collectAsStateWithLifecycle()
    val isImageGenerating by viewModel.isImageGenerating.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val headerGreeting by viewModel.headerGreeting.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val showInterstitialAd by viewModel.showInterstitialAd.collectAsStateWithLifecycle()
    val showAuthDialog by viewModel.showAuthDialog.collectAsStateWithLifecycle()
    val inspectedUserHistory by viewModel.inspectedUserHistory.collectAsStateWithLifecycle()
    val availableDeviceVoices by viewModel.availableDeviceVoices.collectAsStateWithLifecycle()
    val isGeneratingNaturalVoice by viewModel.isGeneratingNaturalVoice.collectAsStateWithLifecycle()
    val showExpiryReminderDialog by viewModel.showExpiryReminderDialog.collectAsStateWithLifecycle()
    val isAdminSessionUnlocked by viewModel.isAdminSessionUnlocked.collectAsStateWithLifecycle()
    val showAdminLockDialog by viewModel.showAdminLockDialog.collectAsStateWithLifecycle()
    val pendingChatPrompt by viewModel.pendingChatPrompt.collectAsStateWithLifecycle()
    val pendingImagePrompt by viewModel.pendingImagePrompt.collectAsStateWithLifecycle()
    val pendingEditPhotoUri by viewModel.pendingEditPhotoUri.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    var showDotsMenu by remember { mutableStateOf(false) }
    var showPlansDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var activePolicyKey by remember { mutableStateOf<String?>(null) }
    var checkoutPlan by remember { mutableStateOf<SubscriptionPlan?>(null) }
    var showLaunchSplash by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        viewModel.speakLaunchGreetingOnUiReady()
    }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    BackHandler(enabled = selectedTab != MainTab.CHAT) {
        if (selectedTab == MainTab.ADMIN) {
            viewModel.lockAndHideAdminPanel()
        } else {
            viewModel.selectTab(MainTab.CHAT)
        }
    }

    val visibleTabs = remember {
        listOf(MainTab.CHAT, MainTab.TASKS, MainTab.NOTEBOOK, MainTab.IMAGES)
    }

    val isProUser = userProfile?.isProActive() == true
    val isUnlimitedAccess = globalConfig.globalUnlimitedMode || userProfile?.unlimitedAccess == true
    val remainingDays = userProfile?.remainingDays() ?: 0
    val showBannerAds = globalConfig.adsEnabled && !isProUser && !isUnlimitedAccess && globalConfig.adBannerCode.isNotBlank()
    val todayDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val userName = appSettings.userNickname.ifBlank { null }
        ?: userProfile?.displayName?.ifBlank { null }
        ?: authUser?.displayName?.ifBlank { null }
        ?: authUser?.phoneNumber?.ifBlank { null }
        ?: authUser?.email?.substringBefore("@")?.ifBlank { null }
        ?: "Friend"
    val accountIdentity = userProfile?.email?.ifBlank { null }
        ?: userProfile?.phoneNumber?.ifBlank { null }
        ?: authUser?.email?.ifBlank { null }
        ?: authUser?.phoneNumber?.ifBlank { null }
        ?: ""
    val langOpt = remember(appSettings.languageCode) { findAppLanguage(appSettings.languageCode) }
    val localizedStrings = remember(appSettings.languageCode, userName, isSignedIn) {
        getLocalizedStrings(appSettings.languageCode, if (isSignedIn) userName else null)
    }

    fun openCompanySupportEmail() {
        val toEmail = globalConfig.companySupportGmail.trim()
        if (toEmail.isBlank()) {
            viewModel.showBannerMessage("Company Support Gmail is not configured yet.")
            return
        }
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:${Uri.encode(toEmail)}")
            putExtra(Intent.EXTRA_SUBJECT, "Shree Ji AI Support / Plan Renewal ($userName)")
            putExtra(
                Intent.EXTRA_TEXT,
                "Namaste Shree Ji AI Technology World Team,\n\nAccount: ${accountIdentity.ifBlank { userName }}\nPlan: ${userProfile?.planDisplayName() ?: "Free Tier"}\n\nMessage:\n"
            )
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            viewModel.showBannerMessage("No email app found on this device.")
        }
    }

    fun exportWorkspaceViaShareSheet() {
        val text = viewModel.buildExportWorkspaceText()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Shree Ji AI Workspace Export")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Export Shree Ji AI Chats & Notes"))
        } catch (_: Exception) {
            viewModel.showBannerMessage("Could not open share sheet on this device.")
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ModalNavigationDrawer(
            drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BrandLogo(
                            customLogoBase64 = globalConfig.customLogoBase64,
                            size = 40.dp,
                            modifier = if (isAdmin) {
                                Modifier.combinedClickable(
                                    onClick = {},
                                    onDoubleClick = {
                                        scope.launch { drawerState.close() }
                                        viewModel.requestOpenAdminPanel()
                                    },
                                    onLongClick = {
                                        scope.launch { drawerState.close() }
                                        viewModel.requestOpenAdminPanel()
                                    }
                                )
                            } else Modifier
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Shree Ji AI", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Shree Ji AI Technology World",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                scope.launch { drawerState.close() }
                                showSettingsDialog = true
                            },
                            modifier = Modifier.testTag("drawer_settings_icon_button")
                        ) {
                            Icon(Icons.Outlined.Settings, contentDescription = localizedStrings.settingsTitle)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = localizedStrings.chatHistory,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = {
                            viewModel.startNewChat()
                            scope.launch { drawerState.close() }
                        }) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(" ${localizedStrings.newChat}")
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (chats.isEmpty()) {
                            item {
                                Text(
                                    text = if (isSignedIn) "No saved conversations yet"
                                    else "Sign in when chatting to save history",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        } else {
                            items(chats, key = { it.id }) { thread ->
                                val isSelected = thread.id == activeChatId
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.selectChat(thread.id)
                                            scope.launch { drawerState.close() }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = thread.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { viewModel.deleteChat(thread.id) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = "Delete Chat",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (globalConfig.globalUnlimitedMode) {
                                    "Unlimited Mode (Global)"
                                } else {
                                    userProfile?.planDisplayName() ?: "Free Tier"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isProUser || isUnlimitedAccess) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isUnlimitedAccess)
                                    "Unlimited AI & Images • Ad-free"
                                else if (isProUser)
                                    "$remainingDays day(s) remaining • Ad-free"
                                else
                                    "${globalConfig.freeDailyLimit} images/day • Ads supported",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    showPlansDialog = true
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("drawer_upgrade_button"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(if (isProUser) "Extend / Manage Plan" else "Upgrade to Pro")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            scope.launch { drawerState.close() }
                            showSettingsDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("drawer_settings_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Outlined.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${localizedStrings.settingsTitle} (${langOpt.nativeName})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = { activePolicyKey = "privacy" }) {
                            Text("Privacy", style = MaterialTheme.typography.labelSmall)
                        }
                        TextButton(onClick = { activePolicyKey = "terms" }) {
                            Text("Terms", style = MaterialTheme.typography.labelSmall)
                        }
                        TextButton(onClick = { activePolicyKey = "refund" }) {
                            Text("No Refund", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    if (isSignedIn) {
                        TextButton(
                            onClick = {
                                performSignOut(credentialManager, scope)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sign Out (${accountIdentity.ifBlank { "Account" }})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    } else {
                        TextButton(
                            onClick = {
                                scope.launch { drawerState.close() }
                                viewModel.requireAuth()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("drawer_sign_in_button")
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sign In (Google / Phone)")
                        }
                    }
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp
            val isCompactTopBar = maxWidth < 420.dp

            Scaffold(
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("open_drawer_button")
                            ) {
                                Icon(Icons.Default.Menu, contentDescription = "Open Menu")
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (isAdmin) {
                                            Modifier.combinedClickable(
                                                onClick = {},
                                                onDoubleClick = { viewModel.requestOpenAdminPanel() },
                                                onLongClick = { viewModel.requestOpenAdminPanel() }
                                            )
                                        } else Modifier
                                    )
                            ) {
                                Text(
                                    text = "Shree Ji AI",
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1
                                )
                                Text(
                                    text = headerGreeting,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            val avatarUrl = userProfile?.photoUrl?.takeIf { it.isNotBlank() }
                                ?: authUser?.photoUrl?.toString()?.takeIf { it.isNotBlank() }
                            IconButton(
                                onClick = {
                                    if (isSignedIn) {
                                        showSettingsDialog = true
                                    } else {
                                        viewModel.requireAuth()
                                    }
                                },
                                modifier = Modifier.testTag("topbar_profile_button")
                            ) {
                                if (!avatarUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = avatarUrl,
                                        contentDescription = "Profile ($userName)",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                    )
                                } else if (isSignedIn) {
                                    val initial = userName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "S"
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = initial,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.AccountCircle,
                                        contentDescription = "Sign In Profile",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Box {
                                IconButton(
                                    onClick = { showDotsMenu = true },
                                    modifier = Modifier.testTag("quick_modes_menu_button")
                                ) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "Quick AI Modes")
                                }
                                DropdownMenu(
                                    expanded = showDotsMenu,
                                    onDismissRequest = { showDotsMenu = false }
                                ) {
                                    QUICK_MODE_PRESETS.forEach { preset ->
                                        DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text(preset.title, fontWeight = FontWeight.Medium)
                                                    Text(
                                                        text = preset.subtitle,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            },
                                            leadingIcon = {
                                                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                            },
                                            onClick = {
                                                showDotsMenu = false
                                                viewModel.selectQuickModePreset(preset)
                                            }
                                        )
                                    }
                                    HorizontalDivider()
                                    if (!isSignedIn) {
                                        DropdownMenuItem(
                                            text = { Text("Sign In (Google / Phone)") },
                                            leadingIcon = {
                                                Icon(Icons.AutoMirrored.Outlined.Login, contentDescription = null)
                                            },
                                            onClick = {
                                                showDotsMenu = false
                                                viewModel.requireAuth()
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text(if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                                contentDescription = null
                                            )
                                        },
                                        onClick = {
                                            showDotsMenu = false
                                            viewModel.toggleTheme()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("${localizedStrings.settingsTitle} & Language") },
                                        leadingIcon = {
                                            Icon(Icons.Outlined.Settings, contentDescription = null)
                                        },
                                        onClick = {
                                            showDotsMenu = false
                                            showSettingsDialog = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            val hasUnseenTrending = globalConfig.trendingAnnouncementVersion > appSettings.lastSeenTrendingVersion &&
                                globalConfig.trendingAnnouncementText.isNotBlank()
                            visibleTabs.forEach { tab ->
                                val selected = selectedTab == tab
                                val tabTitle = localizedTabLabel(tab, localizedStrings)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        TabIcon(
                                            tab = tab,
                                            selected = selected,
                                            contentDescription = tabTitle,
                                            showBadge = tab == MainTab.IMAGES && hasUnseenTrending
                                        )
                                    },
                                    label = { Text(tabTitle, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            val hasUnseenTrendingRail = globalConfig.trendingAnnouncementVersion > appSettings.lastSeenTrendingVersion &&
                                globalConfig.trendingAnnouncementText.isNotBlank()
                            visibleTabs.forEach { tab ->
                                val selected = selectedTab == tab
                                val tabTitle = localizedTabLabel(tab, localizedStrings)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        TabIcon(
                                            tab = tab,
                                            selected = selected,
                                            contentDescription = tabTitle,
                                            showBadge = tab == MainTab.IMAGES && hasUnseenTrendingRail
                                        )
                                    },
                                    label = { Text(tabTitle) },
                                    modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .consumeWindowInsets(innerPadding)
                            .imePadding()
                    ) {
                        if (globalConfig.festivalBannerText.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("global_festival_banner")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Celebration,
                                        contentDescription = "Festival Announcement",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = globalConfig.festivalBannerText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        if (globalConfig.newAnimationVersion > appSettings.lastSeenAnimationVersion &&
                            globalConfig.newAnimationBannerText.isNotBlank()
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("new_animation_live_banner")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "New Animation Live",
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = globalConfig.newAnimationBannerText,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        onClick = {
                                            viewModel.setShowChatBackground(true)
                                            viewModel.setPersonalChatBgMode("admin_default")
                                            viewModel.markNewAnimationSeen()
                                            viewModel.selectTab(MainTab.CHAT)
                                        }
                                    ) {
                                        Text("Watch", fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(onClick = viewModel::markNewAnimationSeen) {
                                        Text("✕")
                                    }
                                }
                            }
                        }

                        if (globalConfig.trendingAnnouncementVersion > appSettings.lastSeenTrendingVersion &&
                            globalConfig.trendingAnnouncementText.isNotBlank()
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("trending_photo_alert_banner")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Image,
                                        contentDescription = "New Trending Photo",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = globalConfig.trendingAnnouncementText,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        onClick = {
                                            viewModel.markTrendingAnnouncementSeen()
                                            viewModel.selectTab(MainTab.IMAGES)
                                        }
                                    ) {
                                        Text("Try Now", fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(onClick = viewModel::markTrendingAnnouncementSeen) {
                                        Text("✕")
                                    }
                                }
                            }
                        }

                        val activeUserProfile = userProfile
                        if (appSettings.planExpiryReminderEnabled &&
                            activeUserProfile != null &&
                            (activeUserProfile.isExpiringWithinDays(2) || activeUserProfile.isPlanExpiredRecently())
                        ) {
                            val expired = activeUserProfile.isPlanExpiredRecently()
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("plan_expiry_warning_banner")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.WarningAmber,
                                        contentDescription = "Plan Expiry Reminder",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (expired) {
                                            "Your Shree Ji AI Pro plan has expired. Renew now to restore ad-free Pro access."
                                        } else {
                                            "Plan Expiry Reminder: Your ${activeUserProfile.planDisplayName()} ends in ${activeUserProfile.remainingDays()} day(s)."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = { showPlansDialog = true }) {
                                        Text("Renew", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        if (showBannerAds) {
                            BannerAdSlot(adHtmlCode = globalConfig.adBannerCode)
                        }

                        val customAnimations = remember(globalConfig.customAnimationsJson) {
                            globalConfig.customAnimationsList()
                        }
                        val (effectiveBgType, effectiveBgBase64, effectiveLocalImg, effectiveLocalVid, effectiveVidUrl) = remember(
                            appSettings.showChatBackground,
                            appSettings.personalChatBgMode,
                            appSettings.adminLocalChatBgVideoPath,
                            globalConfig.chatBackgroundType,
                            globalConfig.chatBackgroundBase64,
                            globalConfig.chatBackgroundVideoUrl,
                            globalConfig.customAnimationsJson
                        ) {
                            val customIds = customAnimations.map { it.id }.toSet()
                            val allowedAnimations = ALL_CHAT_ANIMATION_TYPES + customIds + "none"
                            if (!appSettings.showChatBackground || appSettings.personalChatBgMode == "none") {
                                listOf("none", "", "", "", "")
                            } else if (appSettings.personalChatBgMode in allowedAnimations) {
                                listOf(appSettings.personalChatBgMode, "", "", "", "")
                            } else {
                                val resolvedAdminType = when {
                                    globalConfig.chatBackgroundType == "image" -> "image"
                                    globalConfig.chatBackgroundType == "video" -> "video"
                                    globalConfig.chatBackgroundType in allowedAnimations && globalConfig.chatBackgroundType != "none" ->
                                        globalConfig.chatBackgroundType
                                    globalConfig.chatBackgroundBase64.isNotBlank() -> "image"
                                    else -> "animated_tech"
                                }
                                listOf(
                                    resolvedAdminType,
                                    globalConfig.chatBackgroundBase64,
                                    "",
                                    appSettings.adminLocalChatBgVideoPath,
                                    globalConfig.chatBackgroundVideoUrl
                                )
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            when (selectedTab) {
                                MainTab.CHAT -> ChatScreen(
                                    localizedStrings = localizedStrings,
                                    speechLocaleTag = langOpt.speechLocaleTag,
                                    customLogoBase64 = globalConfig.customLogoBase64,
                                    chatBackgroundType = effectiveBgType,
                                    chatBackgroundBase64 = effectiveBgBase64,
                                    chatBackgroundLocalImagePath = effectiveLocalImg,
                                    chatBackgroundLocalVideoPath = effectiveLocalVid,
                                    chatBackgroundVideoUrl = effectiveVidUrl,
                                    chatFontScale = appSettings.chatFontScale,
                                    compactDensity = appSettings.compactChatDensity,
                                    autoScrollStreaming = appSettings.autoScrollStreaming,
                                    showPromptSuggestions = appSettings.showPromptSuggestions,
                                    customAnimations = customAnimations,
                                    selectedAnimationMode = appSettings.personalChatBgMode,
                                    onSelectAnimationMode = viewModel::setPersonalChatBgMode,
                                    isSignedIn = isSignedIn,
                                    canChatWithoutSignIn = appSettings.guestChatsUsed < PreferencesManager.GUEST_FREE_CHAT_LIMIT,
                                    isTemporaryMode = !appSettings.saveChatHistory,
                                    activeThread = chats.firstOrNull { it.id == activeChatId },
                                    messages = activeMessages,
                                    streamingReply = streamingReply,
                                    isSending = isChatSending,
                                    onSendMessage = viewModel::sendChatMessage,
                                    onSpeakMessage = viewModel::speakTextAloud,
                                    onRequireAuth = { afterAuth -> viewModel.requireAuth(afterAuth) },
                                    onVoiceError = { msg -> viewModel.showBannerMessage(msg) },
                                    onNewChat = viewModel::startNewChat,
                                    onOpenDrawer = { scope.launch { drawerState.open() } },
                                    onSwitchToTasks = { viewModel.selectTab(MainTab.TASKS) },
                                    onSwitchToImages = { viewModel.selectTab(MainTab.IMAGES) },
                                    prefillPrompt = pendingChatPrompt,
                                    onConsumePrefillPrompt = viewModel::consumePendingChatPrompt
                                )
                                MainTab.TASKS -> TasksScreen(
                                    tasks = tasks,
                                    onAddTask = viewModel::addTask,
                                    onToggleTask = viewModel::toggleTask,
                                    onDeleteTask = viewModel::deleteTask
                                )
                                MainTab.NOTEBOOK -> NotebookScreen(
                                    notebooks = notebooks,
                                    streamingAiOutput = notebookAiOutput,
                                    isAiLoading = isNotebookAiLoading,
                                    onSaveNotebook = viewModel::saveNotebook,
                                    onDeleteNotebook = viewModel::deleteNotebook,
                                    onAskAi = viewModel::askAiOnNotebook,
                                    onCloseNotebookWork = {
                                        viewModel.triggerNotebookClosedAd()
                                        viewModel.selectTab(MainTab.CHAT)
                                    }
                                )
                                MainTab.IMAGES -> ImageGenScreen(
                                    userProfile = userProfile,
                                    globalConfig = globalConfig,
                                    images = generatedImages,
                                    isGenerating = isImageGenerating,
                                    todayDate = todayDate,
                                    onGenerateImage = { prompt, ratio, photoUri, photoB64, bgUri ->
                                        viewModel.generateImage(context, prompt, ratio, photoUri, photoB64, bgUri)
                                    },
                                    onSaveToDevice = { rec -> viewModel.saveImageToDevice(context, rec) },
                                    onShareToExternalApp = { rec -> viewModel.shareImageToExternalApp(context, rec) },
                                    onDeleteImage = viewModel::deleteGeneratedImage,
                                    onOpenPlans = { showPlansDialog = true },
                                    prefillPrompt = pendingImagePrompt,
                                    onConsumePrefillPrompt = viewModel::consumePendingImagePrompt,
                                    prefillPhotoUri = pendingEditPhotoUri,
                                    onConsumePrefillPhotoUri = viewModel::consumePendingEditPhotoUri
                                )
                                MainTab.ADMIN -> {
                                    if (isAdmin && isAdminSessionUnlocked) {
                                        AdminPanelScreen(
                                            globalConfig = globalConfig,
                                            adminSecrets = adminSecrets ?: AdminSecretsConfig(),
                                            users = allUsers,
                                            inspectedHistory = inspectedUserHistory,
                                            hasMasterPassword = appSettings.adminPasswordHash.isNotBlank(),
                                            fingerprintEnabled = appSettings.adminFingerprintEnabled,
                                            onLockAndHideAdmin = viewModel::lockAndHideAdminPanel,
                                            onEnableFingerprintLock = viewModel::enableAdminFingerprintLock,
                                            onSetupLockFromPanel = viewModel::setupAdminLockFromPanel,
                                            onRemoveFingerprintWithPassword = viewModel::removeAdminFingerprintWithPassword,
                                            onChangeMasterPassword = viewModel::changeAdminMasterPassword,
                                            onDisableAllAdminLock = viewModel::disableAllAdminLock,
                                            onUploadLogoUri = { uri, cfg ->
                                                viewModel.uploadCustomLogoFromUri(context, uri, cfg)
                                            },
                                            onResetLogo = viewModel::resetCustomLogo,
                                            onUploadChatBackground = { uri, cfg ->
                                                viewModel.uploadChatBackground(context, uri, cfg)
                                            },
                                            onUploadChatBackgroundVideo = { uri, cfg ->
                                                viewModel.uploadAdminChatBackgroundVideo(context, uri, cfg)
                                            },
                                            onSelectChatBackgroundPreset = viewModel::setAdminChatBackgroundPreset,
                                            onAddCustomAnimation = viewModel::addAdminCustomAnimation,
                                            onDeleteCustomAnimation = viewModel::deleteAdminCustomAnimation,
                                            onClearChatBackground = viewModel::clearChatBackground,
                                            onToggleGlobalUnlimited = viewModel::toggleGlobalUnlimitedMode,
                                            onToggleUserUnlimited = viewModel::adminToggleUserUnlimited,
                                            onUploadTrendingPhoto = { slotIndex, uri, cfg ->
                                                viewModel.uploadTrendingPhoto(slotIndex, context, uri, cfg)
                                            },
                                            onClearTrendingPhoto = viewModel::clearTrendingPhoto,
                                            onSendTrendingBroadcast = viewModel::sendCustomTrendingBroadcast,
                                            onTestSpokenText = viewModel::speakTextAloud,
                                            onTestVoiceWithSecrets = viewModel::testAdminVoiceWithSecrets,
                                            onTestChatAi = viewModel::testAdminChatAi,
                                            onTestExternalBridge = viewModel::testExternalBridgeConnection,
                                            onSaveSettings = viewModel::saveAdminConfiguration,
                                            onAssignUserPlan = viewModel::adminAssignPlan,
                                            onInspectUser = viewModel::inspectUserHistory,
                                            onDismissInspector = viewModel::closeUserHistoryInspector
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
        if (showLaunchSplash) {
            CinematicLaunchSplashOverlay(
                customLogoBase64 = globalConfig.customLogoBase64,
                onSplashFinished = { showLaunchSplash = false }
            )
        }
    }

    if (showSettingsDialog) {
        val settingsCustomAnimations = remember(globalConfig.customAnimationsJson) {
            globalConfig.customAnimationsList()
        }
        SettingsDialog(
            settings = appSettings,
            adminThemePreset = globalConfig.appThemePreset,
            customAnimations = settingsCustomAnimations,
            isSignedIn = isSignedIn,
            isAdmin = isAdmin,
            userName = userName,
            accountIdentity = accountIdentity,
            companySupportGmail = globalConfig.companySupportGmail,
            userProfile = userProfile,
            availableDeviceVoices = availableDeviceVoices,
            isGeneratingNaturalVoice = isGeneratingNaturalVoice,
            onToggleDarkTheme = viewModel::setDarkTheme,
            onSelectThemePreset = viewModel::setThemePreset,
            onChangeChatFontScale = viewModel::setChatFontScale,
            onToggleCompactDensity = viewModel::setCompactChatDensity,
            onToggleShowChatBackground = viewModel::setShowChatBackground,
            onSelectPersonalChatBgMode = viewModel::setPersonalChatBgMode,
            onToggleVoiceGreeting = viewModel::setVoiceEnabled,
            onToggleNaturalAiVoice = viewModel::setUseNaturalAiVoice,
            onSelectVoice = { voiceId -> viewModel.selectVoice(voiceId, preview = true) },
            onToggleAutoReadReplies = viewModel::setAutoReadReplies,
            onSelectLanguage = viewModel::setLanguageCode,
            onChangeVoiceSpeed = viewModel::setVoiceSpeed,
            onChangeVoicePitch = viewModel::setVoicePitch,
            onChangeResponseStyle = viewModel::setResponseStyle,
            onSavePersonalization = viewModel::savePersonalization,
            onToggleAutoScrollStreaming = viewModel::setAutoScrollStreaming,
            onTogglePromptSuggestions = viewModel::setShowPromptSuggestions,
            onToggleExpiryReminder = viewModel::setPlanExpiryReminderEnabled,
            onToggleSaveChatHistory = viewModel::setSaveChatHistory,
            onToggleHapticFeedback = viewModel::setHapticFeedback,
            onTestWelcomeVoice = viewModel::testWelcomeVoice,
            onExportWorkspace = { exportWorkspaceViaShareSheet() },
            onClearAllChats = viewModel::clearAllChats,
            onClearAllImages = viewModel::clearAllImages,
            onOpenPlans = {
                showSettingsDialog = false
                showPlansDialog = true
            },
            onOpenAdminPanel = {
                showSettingsDialog = false
                viewModel.requestOpenAdminPanel()
            },
            onEmailCompanySupport = { openCompanySupportEmail() },
            onOpenPolicy = { key -> activePolicyKey = key },
            onRequestSignIn = {
                showSettingsDialog = false
                viewModel.requireAuth()
            },
            onSignOut = {
                performSignOut(credentialManager, scope)
            },
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showAdminLockDialog && isAdmin) {
        AdminLockGateDialog(
            hasMasterPassword = appSettings.adminPasswordHash.isNotBlank(),
            fingerprintEnabled = appSettings.adminFingerprintEnabled,
            onSetupLockAndUnlock = viewModel::setupAdminLockAndUnlock,
            onVerifyPasswordAndUnlock = viewModel::verifyAdminPasswordAndUnlock,
            onBiometricUnlocked = viewModel::unlockAdminViaBiometric,
            onSkipLockForNow = viewModel::skipAdminLockSetupForNow,
            onDismiss = viewModel::dismissAdminLockDialog
        )
    }

    if (showPlansDialog) {
        PlansDialog(
            userProfile = userProfile,
            globalConfig = globalConfig,
            onSelectPlan = { plan ->
                showPlansDialog = false
                viewModel.requireAuth {
                    checkoutPlan = plan
                }
            },
            onOpenPolicy = { key -> activePolicyKey = key },
            onDismiss = { showPlansDialog = false }
        )
    }

    val activeCheckoutPlan = checkoutPlan
    if (activeCheckoutPlan != null) {
        RazorpayCheckoutDialog(
            plan = activeCheckoutPlan,
            razorpayKeyId = globalConfig.razorpayKeyId,
            merchantName = globalConfig.razorpayMerchantName,
            userName = userName,
            userEmail = userProfile?.email ?: authUser?.email ?: "",
            onSuccess = { paymentId ->
                checkoutPlan = null
                viewModel.onRazorpaySuccess(activeCheckoutPlan, paymentId)
            },
            onDismiss = { checkoutPlan = null }
        )
    }

    if (showAuthDialog) {
        AuthPromptDialog(
            customLogoBase64 = globalConfig.customLogoBase64,
            onAuthSuccess = { viewModel.onAuthSuccess() },
            onOpenPolicy = { key -> activePolicyKey = key },
            onDismiss = { viewModel.dismissAuthDialog() }
        )
    }

    val currentPolicyKey = activePolicyKey
    if (currentPolicyKey != null) {
        PolicyDialog(
            policyKey = currentPolicyKey,
            onDismiss = { activePolicyKey = null }
        )
    }

    if (showInterstitialAd && globalConfig.adsEnabled && !isProUser && !isUnlimitedAccess && globalConfig.adInterstitialCode.isNotBlank()) {
        InterstitialAdDialog(
            adHtmlCode = globalConfig.adInterstitialCode,
            onDismiss = viewModel::dismissInterstitialAd,
            onUpgradeClick = { showPlansDialog = true }
        )
    }

    val reminderProfile = userProfile
    if (showExpiryReminderDialog && reminderProfile != null) {
        val expired = reminderProfile.isPlanExpiredRecently()
        val companyLine = globalConfig.companySupportGmail.trim().ifBlank { "Shree Ji AI Technology World" }
        AlertDialog(
            onDismissRequest = viewModel::dismissExpiryReminderDialog,
            title = {
                Text(if (expired) "Plan Expired • Shree Ji AI" else "2-Day Recharge Reminder • Shree Ji AI")
            },
            text = {
                Text(
                    text = if (expired) {
                        "Namaste $userName, your ${reminderProfile.planDisplayName()} plan has expired. Renew your plan to keep ad-free AI and higher daily limits.\n\nSupport: $companyLine"
                    } else {
                        "Namaste $userName, your ${reminderProfile.planDisplayName()} plan has ${reminderProfile.remainingDays()} day(s) remaining. Renew before expiry to continue uninterrupted Pro access.\n\nNotice from: $companyLine"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.dismissExpiryReminderDialog()
                        showPlansDialog = true
                    }
                ) {
                    Text("Renew Plan")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (globalConfig.companySupportGmail.isNotBlank()) {
                        TextButton(onClick = {
                            viewModel.dismissExpiryReminderDialog()
                            openCompanySupportEmail()
                        }) {
                            Text("Email Support")
                        }
                    }
                    TextButton(onClick = viewModel::dismissExpiryReminderDialog) {
                        Text("Later")
                    }
                }
            }
        )
    }
}

private fun localizedTabLabel(tab: MainTab, strings: com.example.data.LocalizedUiStrings): String = when (tab) {
    MainTab.CHAT -> strings.chatTab
    MainTab.TASKS -> strings.tasksTab
    MainTab.NOTEBOOK -> strings.notebookTab
    MainTab.IMAGES -> strings.imagesTab
    MainTab.ADMIN -> strings.adminTab
}

@Composable
private fun TabIcon(
    tab: MainTab,
    selected: Boolean,
    contentDescription: String,
    showBadge: Boolean = false
) {
    val icon = when (tab) {
        MainTab.CHAT -> if (selected) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline
        MainTab.TASKS -> if (selected) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle
        MainTab.NOTEBOOK -> if (selected) Icons.Filled.Description else Icons.Outlined.Description
        MainTab.IMAGES -> if (selected) Icons.Filled.Image else Icons.Outlined.Image
        MainTab.ADMIN -> if (selected) Icons.Filled.AdminPanelSettings else Icons.Outlined.AdminPanelSettings
    }
    Box {
        Icon(imageVector = icon, contentDescription = contentDescription)
        if (showBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error)
            )
        }
    }
}
