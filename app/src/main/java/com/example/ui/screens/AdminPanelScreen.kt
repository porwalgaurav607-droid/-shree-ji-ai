package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AdUnits
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.fragment.app.FragmentActivity
import androidx.compose.ui.graphics.Color
import com.example.data.AdminSecretsConfig
import com.example.data.AppGlobalConfig
import com.example.data.CustomChatAnimation
import com.example.data.OWNER_ADMIN_EMAIL
import com.example.data.UserHistoryDetail
import com.example.data.UserProfile
import com.example.data.findActivity
import com.example.ui.components.AGGRESSIVE_CHAT_ANIMATIONS
import com.example.ui.components.BUILT_IN_CHAT_ANIMATIONS
import com.example.ui.components.BannerAdSlot
import com.example.ui.components.BrandLogo
import com.example.ui.components.InterstitialAdDialog
import com.example.ui.components.parseHexColorOrDefault
import com.example.ui.theme.APP_THEME_PRESETS
import com.example.util.AdminSecurityHelper
import com.example.util.ImageUtils

private const val SAMPLE_BANNER_AD_HTML = """<div style="width:100%;padding:8px 14px;background:linear-gradient(90deg,#1D4ED8,#7C3AED);color:#FFFFFF;border-radius:10px;text-align:center;font-weight:600;font-size:13px;">Shree Ji AI Pro — Ad-Free Experience & Priority AI</div>"""
private const val SAMPLE_FULLSCREEN_AD_HTML = """<div style="padding:26px;border-radius:16px;background:linear-gradient(145deg,#1E293B,#0F172A);color:#F8FAFC;border:1px solid #38BDF8;text-align:center;max-width:340px;"><div style="font-size:12px;color:#38BDF8;font-weight:700;letter-spacing:1px;">SPONSORED PARTNER</div><h2 style="margin:10px 0 8px 0;font-size:22px;">Shree Ji AI Studio</h2><p style="margin:0;font-size:14px;color:#CBD5E1;line-height:1.45;">Replace this HTML with your own AdSense / Adsterra / Custom Sponsor Banner & Full-Screen Ad code anytime.</p></div>"""

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPanelScreen(
    globalConfig: AppGlobalConfig,
    adminSecrets: AdminSecretsConfig,
    users: List<UserProfile>,
    inspectedHistory: UserHistoryDetail?,
    hasMasterPassword: Boolean,
    fingerprintEnabled: Boolean,
    onLockAndHideAdmin: () -> Unit,
    onEnableFingerprintLock: () -> Unit,
    onSetupLockFromPanel: (password: String, enableFingerprint: Boolean) -> Unit,
    onRemoveFingerprintWithPassword: (String) -> Boolean,
    onChangeMasterPassword: (currentPassword: String, newPassword: String) -> Boolean,
    onDisableAllAdminLock: () -> Unit,
    onUploadLogoUri: (Uri, AppGlobalConfig) -> Unit,
    onResetLogo: (AppGlobalConfig) -> Unit,
    onUploadChatBackground: (Uri, AppGlobalConfig) -> Unit,
    onUploadChatBackgroundVideo: (Uri, AppGlobalConfig) -> Unit,
    onSelectChatBackgroundPreset: (String, AppGlobalConfig) -> Unit,
    onAddCustomAnimation: (CustomChatAnimation, AppGlobalConfig) -> Unit,
    onDeleteCustomAnimation: (String, AppGlobalConfig) -> Unit,
    onClearChatBackground: (AppGlobalConfig) -> Unit,
    onToggleGlobalUnlimited: (Boolean, AppGlobalConfig) -> Unit,
    onToggleUserUnlimited: (String, Boolean) -> Unit,
    onUploadTrendingPhoto: (Int, Uri, AppGlobalConfig) -> Unit,
    onClearTrendingPhoto: (Int, AppGlobalConfig) -> Unit,
    onSendTrendingBroadcast: (String, AppGlobalConfig) -> Unit = { _, _ -> },
    onTestSpokenText: (String) -> Unit,
    onTestVoiceWithSecrets: (String, AdminSecretsConfig) -> Unit,
    onTestChatAi: (AdminSecretsConfig) -> Unit = {},
    onSaveSettings: (AppGlobalConfig, AdminSecretsConfig) -> Unit,
    onAssignUserPlan: (String, String) -> Unit,
    onInspectUser: (UserProfile) -> Unit,
    onDismissInspector: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val fragmentActivity = remember(context) { context.findActivity() as? FragmentActivity }
    val biometricStatus = remember(context) { AdminSecurityHelper.biometricAvailability(context) }
    val canBiometric = biometricStatus == BiometricManager.BIOMETRIC_SUCCESS
    val biometricReadinessMessage = remember(context) { AdminSecurityHelper.biometricStatusMessage(context) }
    var showRemoveFingerprintDialog by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showSetupPasswordAndFingerprintDialog by remember { mutableStateOf(false) }
    var securityActionError by remember { mutableStateOf<String?>(null) }
    var securityActionSuccess by remember { mutableStateOf<String?>(null) }
    var passwordPromptInput by remember { mutableStateOf("") }
    var newPasswordInput by remember { mutableStateOf("") }
    var confirmNewPasswordInput by remember { mutableStateOf("") }
    var userSearchQuery by remember { mutableStateOf("") }
    var onlyExpiringUsers by remember { mutableStateOf(false) }
    var festivalBannerText by remember { mutableStateOf(globalConfig.festivalBannerText) }
    var customSpokenGreeting by remember { mutableStateOf(globalConfig.customSpokenGreeting) }
    var customAppNickname by remember { mutableStateOf(globalConfig.customAppNickname) }
    var appThemePreset by remember { mutableStateOf(globalConfig.appThemePreset) }
    var chatBackgroundType by remember { mutableStateOf(globalConfig.chatBackgroundType) }
    var chatBackgroundVideoUrl by remember { mutableStateOf(globalConfig.chatBackgroundVideoUrl) }
    var companySupportGmail by remember { mutableStateOf(globalConfig.companySupportGmail) }
    var secondaryAdminEmail by remember { mutableStateOf(globalConfig.secondaryAdminEmail) }

    var trendingTitle1 by remember { mutableStateOf(globalConfig.trendingTitle1) }
    var trendingTitle2 by remember { mutableStateOf(globalConfig.trendingTitle2) }
    var trendingTitle3 by remember { mutableStateOf(globalConfig.trendingTitle3) }
    var trendingTitle4 by remember { mutableStateOf(globalConfig.trendingTitle4) }

    var adsEnabled by remember { mutableStateOf(globalConfig.adsEnabled) }
    var imageGenEnabled by remember { mutableStateOf(globalConfig.imageGenEnabled) }
    var adBannerCode by remember { mutableStateOf(globalConfig.adBannerCode) }
    var adInterstitialCode by remember { mutableStateOf(globalConfig.adInterstitialCode) }
    var razorpayKeyId by remember { mutableStateOf(globalConfig.razorpayKeyId) }
    var razorpayMerchantName by remember { mutableStateOf(globalConfig.razorpayMerchantName) }
    var freeLimit by remember { mutableStateOf(globalConfig.freeDailyLimit.toString()) }
    var pro7Price by remember { mutableStateOf(globalConfig.pro7PriceInr.toString()) }
    var pro7Limit by remember { mutableStateOf(globalConfig.pro7DailyLimit.toString()) }
    var pro15Price by remember { mutableStateOf(globalConfig.pro15PriceInr.toString()) }
    var pro15Limit by remember { mutableStateOf(globalConfig.pro15DailyLimit.toString()) }
    var pro30Price by remember { mutableStateOf(globalConfig.pro30PriceInr.toString()) }
    var pro30Limit by remember { mutableStateOf(globalConfig.pro30DailyLimit.toString()) }

    var chatProvider by remember { mutableStateOf(adminSecrets.chatProvider) }
    var chatApiKey by remember { mutableStateOf(adminSecrets.chatApiKey) }
    var chatModel by remember { mutableStateOf(adminSecrets.chatModel) }
    var chatBaseUrl by remember { mutableStateOf(adminSecrets.chatBaseUrl) }
    var imageProvider by remember { mutableStateOf(adminSecrets.imageProvider) }
    var imageApiKey by remember { mutableStateOf(adminSecrets.imageApiKey) }
    var imageModel by remember { mutableStateOf(adminSecrets.imageModel) }
    var voiceProvider by remember { mutableStateOf(adminSecrets.voiceProvider) }
    var voiceApiKey by remember { mutableStateOf(adminSecrets.voiceApiKey) }
    var voiceModel by remember { mutableStateOf(adminSecrets.voiceModel) }
    var razorpaySecret by remember { mutableStateOf(adminSecrets.razorpayKeySecret) }
    var bankAccountHolder by remember { mutableStateOf(adminSecrets.bankAccountHolder) }
    var bankName by remember { mutableStateOf(adminSecrets.bankName) }
    var bankAccountNumber by remember { mutableStateOf(adminSecrets.bankAccountNumber) }
    var bankIfsc by remember { mutableStateOf(adminSecrets.bankIfsc) }
    var businessUpiId by remember { mutableStateOf(adminSecrets.businessUpiId) }

    var showChatApiKey by remember { mutableStateOf(false) }
    var showImageApiKey by remember { mutableStateOf(false) }
    var showVoiceApiKey by remember { mutableStateOf(false) }
    var showRazorpaySecret by remember { mutableStateOf(false) }
    var showBankAccountNumber by remember { mutableStateOf(false) }
    var showPreviewInterstitial by remember { mutableStateOf(false) }
    var activeTrendingSlotIndex by remember { mutableIntStateOf(1) }

    var newAnimName by remember { mutableStateOf("") }
    var newAnimEngine by remember { mutableStateOf("animated_agg_inferno") }
    var newAnimColorPairIndex by remember { mutableIntStateOf(0) }
    var newAnimSpeed by remember { mutableStateOf(1.5f) }
    var showAddMoreAnimations by remember { mutableStateOf(false) }
    var trendingBroadcastDraft by remember(globalConfig.trendingAnnouncementText) {
        mutableStateOf(globalConfig.trendingAnnouncementText)
    }

    LaunchedEffect(globalConfig) {
        festivalBannerText = globalConfig.festivalBannerText
        customSpokenGreeting = globalConfig.customSpokenGreeting
        customAppNickname = globalConfig.customAppNickname
        appThemePreset = globalConfig.appThemePreset
        chatBackgroundType = globalConfig.chatBackgroundType
        chatBackgroundVideoUrl = globalConfig.chatBackgroundVideoUrl
        companySupportGmail = globalConfig.companySupportGmail
        secondaryAdminEmail = globalConfig.secondaryAdminEmail
        trendingTitle1 = globalConfig.trendingTitle1
        trendingTitle2 = globalConfig.trendingTitle2
        trendingTitle3 = globalConfig.trendingTitle3
        trendingTitle4 = globalConfig.trendingTitle4
        adsEnabled = globalConfig.adsEnabled
        imageGenEnabled = globalConfig.imageGenEnabled
        adBannerCode = globalConfig.adBannerCode
        adInterstitialCode = globalConfig.adInterstitialCode
        razorpayKeyId = globalConfig.razorpayKeyId
        razorpayMerchantName = globalConfig.razorpayMerchantName
        freeLimit = globalConfig.freeDailyLimit.toString()
        pro7Price = globalConfig.pro7PriceInr.toString()
        pro7Limit = globalConfig.pro7DailyLimit.toString()
        pro15Price = globalConfig.pro15PriceInr.toString()
        pro15Limit = globalConfig.pro15DailyLimit.toString()
        pro30Price = globalConfig.pro30PriceInr.toString()
        pro30Limit = globalConfig.pro30DailyLimit.toString()
    }

    LaunchedEffect(adminSecrets) {
        chatProvider = adminSecrets.chatProvider
        chatApiKey = adminSecrets.chatApiKey
        chatModel = adminSecrets.chatModel
        chatBaseUrl = adminSecrets.chatBaseUrl
        imageProvider = adminSecrets.imageProvider
        imageApiKey = adminSecrets.imageApiKey
        imageModel = adminSecrets.imageModel
        voiceProvider = adminSecrets.voiceProvider
        voiceApiKey = adminSecrets.voiceApiKey
        voiceModel = adminSecrets.voiceModel
        razorpaySecret = adminSecrets.razorpayKeySecret
        bankAccountHolder = adminSecrets.bankAccountHolder
        bankName = adminSecrets.bankName
        bankAccountNumber = adminSecrets.bankAccountNumber
        bankIfsc = adminSecrets.bankIfsc
        businessUpiId = adminSecrets.businessUpiId
    }

    fun triggerAddFingerprintFlow() {
        securityActionError = null
        securityActionSuccess = null
        val activity = fragmentActivity
        if (activity == null || !canBiometric) {
            securityActionError = biometricReadinessMessage
                ?: "Biometric sensor unavailable on this device."
            return
        }
        if (!hasMasterPassword) {
            newPasswordInput = ""
            confirmNewPasswordInput = ""
            showSetupPasswordAndFingerprintDialog = true
            return
        }
        AdminSecurityHelper.authenticate(
            activity = activity,
            title = "Add Owner Fingerprint",
            subtitle = "Scan your fingerprint to lock Admin Panel",
            negativeButtonText = "Cancel",
            onSuccess = {
                onEnableFingerprintLock()
                securityActionSuccess = "Fingerprint Lock added! It will guard Admin Panel every time."
            },
            onError = { err -> securityActionError = err }
        )
    }

    fun buildCurrentGlobalConfig(): AppGlobalConfig = globalConfig.copy(
        festivalBannerText = festivalBannerText,
        customSpokenGreeting = customSpokenGreeting,
        customAppNickname = customAppNickname.trim(),
        appThemePreset = appThemePreset,
        chatBackgroundType = chatBackgroundType,
        chatBackgroundVideoUrl = chatBackgroundVideoUrl,
        companySupportGmail = companySupportGmail,
        secondaryAdminEmail = secondaryAdminEmail,
        trendingTitle1 = trendingTitle1,
        trendingTitle2 = trendingTitle2,
        trendingTitle3 = trendingTitle3,
        trendingTitle4 = trendingTitle4,
        adsEnabled = adsEnabled,
        imageGenEnabled = imageGenEnabled,
        adBannerCode = adBannerCode,
        adInterstitialCode = adInterstitialCode,
        razorpayKeyId = razorpayKeyId,
        razorpayMerchantName = razorpayMerchantName.ifBlank { "Shree Ji AI" },
        freeDailyLimit = freeLimit.toLongOrNull() ?: 3L,
        pro7PriceInr = pro7Price.toLongOrNull() ?: 99L,
        pro7DailyLimit = pro7Limit.toLongOrNull() ?: 10L,
        pro15PriceInr = pro15Price.toLongOrNull() ?: 179L,
        pro15DailyLimit = pro15Limit.toLongOrNull() ?: 14L,
        pro30PriceInr = pro30Price.toLongOrNull() ?: 299L,
        pro30DailyLimit = pro30Limit.toLongOrNull() ?: 20L
    )

    fun buildCurrentSecretsConfig(): AdminSecretsConfig = adminSecrets.copy(
        chatProvider = chatProvider,
        chatApiKey = chatApiKey,
        chatModel = chatModel,
        chatBaseUrl = chatBaseUrl,
        imageProvider = imageProvider,
        imageApiKey = imageApiKey,
        imageModel = imageModel,
        voiceProvider = voiceProvider,
        voiceApiKey = voiceApiKey,
        voiceModel = voiceModel,
        razorpayKeySecret = razorpaySecret,
        bankAccountHolder = bankAccountHolder,
        bankName = bankName,
        bankAccountNumber = bankAccountNumber,
        bankIfsc = bankIfsc,
        businessUpiId = businessUpiId
    )

    val logoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUploadLogoUri(uri, buildCurrentGlobalConfig())
        }
    }

    val trendingPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUploadTrendingPhoto(activeTrendingSlotIndex, uri, buildCurrentGlobalConfig())
        }
    }

    val chatBackgroundPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUploadChatBackground(uri, buildCurrentGlobalConfig())
        }
    }

    val chatBackgroundVideoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUploadChatBackgroundVideo(uri, buildCurrentGlobalConfig())
        }
    }

    val filteredSortedUsers = remember(users, userSearchQuery, onlyExpiringUsers) {
        val base = if (onlyExpiringUsers) {
            users.filter { it.isExpiringWithinDays(2) || it.isPlanExpiredRecently() }
        } else {
            users
        }
        val q = userSearchQuery.trim().lowercase()
        if (q.isEmpty()) {
            base
        } else {
            base.mapNotNull { u ->
                val name = u.displayName.lowercase()
                val email = u.email.lowercase()
                val phone = u.phoneNumber.lowercase()
                val uid = u.userId.lowercase()
                val score = when {
                    name == q || email == q || phone == q -> 0
                    name.startsWith(q) || email.startsWith(q) || phone.startsWith(q) -> 1
                    name.contains(q) || email.contains(q) -> 2
                    phone.contains(q) || uid.contains(q) -> 3
                    else -> null
                }
                if (score != null) score to u else null
            }.sortedWith(compareBy({ it.first }, { it.second.displayName.lowercase() }))
                .map { it.second }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Private Owner Admin Panel", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Verified Owner: $OWNER_ADMIN_EMAIL",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onLockAndHideAdmin,
                        modifier = Modifier.testTag("lock_and_hide_admin_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Lock")
                    }
                    Button(
                        onClick = {
                            onSaveSettings(
                                buildCurrentGlobalConfig(),
                                buildCurrentSecretsConfig()
                            )
                        },
                        modifier = Modifier.testTag("save_admin_settings_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save All")
                    }
                }
            }
        }

        // 0A. Company Gmail & Additional Owner Admin Login (Top Priority for Quick Setup)
        item {
            AdminCard(title = "Company Gmail & Admin Account Settings") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Primary Owner ($OWNER_ADMIN_EMAIL) is always verified. Add a Secondary Admin Gmail or Company Support Gmail below and tap Save.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = secondaryAdminEmail,
                    onValueChange = { secondaryAdminEmail = it },
                    label = { Text("Secondary / Additional Owner Admin Gmail") },
                    placeholder = { Text("e.g., official.shreejiai@gmail.com") },
                    supportingText = {
                        Text("This verified Gmail will also get full Owner Admin Panel access.")
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_secondary_email_input"),
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = companySupportGmail,
                    onValueChange = { companySupportGmail = it },
                    label = { Text("Company Support / Reminder Gmail ID") },
                    placeholder = { Text("e.g., shreejiaitechworld@gmail.com") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_company_gmail_input"),
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        onSaveSettings(buildCurrentGlobalConfig(), buildCurrentSecretsConfig())
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_admin_gmail_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Save Admin Gmail & Support Email")
                }
            }
        }

        // Security Lock Card (OFF for direct testing; enable Fingerprint + Password anytime later)
        item {
            AdminCard(title = "Admin Security Lock (Fingerprint & Password)") {
                val isLockActive = fingerprintEnabled || hasMasterPassword
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (fingerprintEnabled) Icons.Default.Fingerprint else Icons.Outlined.Security,
                        contentDescription = null,
                        tint = if (isLockActive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                fingerprintEnabled -> "Fingerprint Lock: ACTIVE ✓"
                                hasMasterPassword -> "Master Password Lock: ACTIVE ✓"
                                else -> "Lock Status: OFF (Direct Open for Testing)"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isLockActive) {
                                "Your lock protects Admin Panel. Turn it off anytime while testing, or keep Fingerprint Lock enabled."
                            } else {
                                "No fingerprint or password lock is blocking you right now. When you are ready later, tap below to add Fingerprint Lock."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (securityActionSuccess != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = securityActionSuccess.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
                if (securityActionError != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = securityActionError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!fingerprintEnabled) {
                        OutlinedButton(
                            onClick = { triggerAddFingerprintFlow() },
                            modifier = Modifier.testTag("add_admin_fingerprint_button")
                        ) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Fingerprint Lock (Later)")
                        }
                    } else {
                        Button(
                            onClick = {
                                securityActionError = null
                                securityActionSuccess = null
                                val activity = fragmentActivity
                                if (activity == null || !canBiometric) {
                                    securityActionError = biometricReadinessMessage ?: "Biometric sensor unavailable."
                                    return@Button
                                }
                                AdminSecurityHelper.authenticate(
                                    activity = activity,
                                    title = "Verify Admin Fingerprint",
                                    subtitle = "Touch fingerprint sensor to verify your lock",
                                    negativeButtonText = "Cancel",
                                    onSuccess = {
                                        securityActionSuccess = "Fingerprint verified ✓ Admin Panel lock is working properly!"
                                    },
                                    onError = { err -> securityActionError = err }
                                )
                            },
                            modifier = Modifier.testTag("test_admin_fingerprint_button")
                        ) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Test Fingerprint Now")
                        }
                        OutlinedButton(
                            onClick = {
                                securityActionError = null
                                securityActionSuccess = null
                                passwordPromptInput = ""
                                showRemoveFingerprintDialog = true
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.testTag("remove_admin_fingerprint_button")
                        ) {
                            Text("Remove Fingerprint (Password Required)")
                        }
                    }

                    if (isLockActive) {
                        OutlinedButton(
                            onClick = {
                                onDisableAllAdminLock()
                                securityActionSuccess = "All Admin Locks turned OFF for testing."
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.testTag("disable_all_admin_lock_button")
                        ) {
                            Text("Turn Off All Lock (Test Mode)")
                        }
                    }

                    if (!canBiometric && biometricStatus == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED) {
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                                }
                            }
                        ) {
                            Text("Open Phone Fingerprint Settings")
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            securityActionError = null
                            securityActionSuccess = null
                            passwordPromptInput = ""
                            newPasswordInput = ""
                            confirmNewPasswordInput = ""
                            showChangePasswordDialog = true
                        },
                        modifier = Modifier.testTag("change_admin_password_button")
                    ) {
                        Text(if (hasMasterPassword) "Change Master Password" else "Set Master Password")
                    }
                }
            }
        }

        // 0. Manual Unlimited Mode Button (All Users)
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (globalConfig.globalUnlimitedMode) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    width = if (globalConfig.globalUnlimitedMode) 1.5.dp else 1.dp,
                    color = if (globalConfig.globalUnlimitedMode) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline
                    }
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AllInclusive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Manual Unlimited Control (All Users)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (globalConfig.globalUnlimitedMode) {
                            "UNLIMITED MODE IS ON — All users can generate unlimited AI images, chat freely, and enjoy zero ads."
                        } else {
                            "Tap below anytime to unlock unlimited images, chat & ad-free usage for every user without limits."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onToggleGlobalUnlimited(!globalConfig.globalUnlimitedMode, buildCurrentGlobalConfig())
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_global_unlimited_button"),
                        colors = if (globalConfig.globalUnlimitedMode) {
                            ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary
                            )
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AllInclusive,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (globalConfig.globalUnlimitedMode) {
                                "Unlimited ACTIVE ✓ (Tap to Turn Off)"
                            } else {
                                "Activate Unlimited For All Users"
                            }
                        )
                    }
                }
            }
        }

        // 1. Custom Logo Uploader & Chat Background Image
        item {
            AdminCard(title = "App Logo, Chat Background & Toggles") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BrandLogo(customLogoBase64 = globalConfig.customLogoBase64, size = 56.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Custom App Logo", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Upload or change your brand logo anytime — updates live for all users.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            logoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("upload_custom_logo_button")
                    ) {
                        Text("Upload / Change Logo")
                    }
                    OutlinedButton(onClick = { onResetLogo(buildCurrentGlobalConfig()) }) {
                        Text("Reset Default")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = customAppNickname,
                    onValueChange = { customAppNickname = it },
                    label = { Text("App / AI Nickname (Saved Permanently for All Users)") },
                    placeholder = { Text("Default: Shree Ji AI (e.g., Ankush AI / My Brand AI)") },
                    supportingText = {
                        Text("Updates the top title, welcome greeting, AI identity, and photo watermark permanently for all users.")
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_custom_app_nickname_input"),
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            onSaveSettings(buildCurrentGlobalConfig(), buildCurrentSecretsConfig())
                        },
                        modifier = Modifier.testTag("save_admin_nickname_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save App Nickname")
                    }
                    if (customAppNickname.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                customAppNickname = ""
                                onSaveSettings(buildCurrentGlobalConfig(), buildCurrentSecretsConfig())
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Reset Default")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Chat Screen Background (Photo, Animated Motion & Video)
                val chatBgBmp = remember(globalConfig.chatBackgroundBase64) {
                    ImageUtils.decodeBase64ToBitmap(globalConfig.chatBackgroundBase64)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        if (chatBackgroundType == "video") {
                            Icon(
                                imageVector = Icons.Outlined.Movie,
                                contentDescription = "Video Background Active",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        } else if (chatBgBmp != null && chatBackgroundType == "image") {
                            Image(
                                bitmap = chatBgBmp.asImageBitmap(),
                                contentDescription = "Current Chat Background",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Wallpaper,
                                contentDescription = "Default Chat Background",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Chat Screen Background (Photo / Video)", style = MaterialTheme.typography.titleSmall)
                        val customAnimList = remember(globalConfig.customAnimationsJson) {
                            globalConfig.customAnimationsList()
                        }
                        val activeMotionTitle = BUILT_IN_CHAT_ANIMATIONS
                            .firstOrNull { it.id == chatBackgroundType }?.title
                            ?: customAnimList.firstOrNull { it.id == chatBackgroundType }?.name
                        Text(
                            text = when {
                                chatBackgroundType == "video" -> "Animated Video wallpaper active on Chat."
                                activeMotionTitle != null -> "Animated $activeMotionTitle active for users."
                                chatBackgroundType == "image" -> "Custom photo wallpaper active on Chat."
                                else -> "Default Tech Neural Core or choose photo/video/motion."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = {
                            chatBackgroundPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("upload_chat_background_button")
                    ) {
                        Text("Pick Photo")
                    }
                    Button(
                        onClick = {
                            chatBackgroundVideoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        },
                        modifier = Modifier.testTag("upload_chat_video_button")
                    ) {
                        Icon(Icons.Outlined.Movie, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pick Video")
                    }
                    if (chatBackgroundType != "none" || globalConfig.chatBackgroundBase64.isNotBlank() || chatBackgroundVideoUrl.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                chatBackgroundType = "none"
                                chatBackgroundVideoUrl = ""
                                onClearChatBackground(buildCurrentGlobalConfig())
                            },
                            modifier = Modifier.testTag("clear_chat_background_button")
                        ) {
                            Text("Clear")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "🔥 10 Aggressive Power Animations (Tap to Push Live):",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                val customAnimList = remember(globalConfig.customAnimationsJson) {
                    globalConfig.customAnimationsList()
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AGGRESSIVE_CHAT_ANIMATIONS.forEach { preset ->
                        FilterChip(
                            selected = chatBackgroundType == preset.id,
                            onClick = {
                                chatBackgroundType = preset.id
                                onSelectChatBackgroundPreset(preset.id, buildCurrentGlobalConfig())
                            },
                            label = { Text("🔥 ${preset.title}") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { showAddMoreAnimations = !showAddMoreAnimations },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_toggle_add_more_animations"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (showAddMoreAnimations) "Hide More Animations" else "Add More Animations (${BUILT_IN_CHAT_ANIMATIONS.size}+ Effects & Custom Studio)")
                }

                if (showAddMoreAnimations) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "All Classic, Gaming & Custom Presets (Tap to Activate Live):",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = chatBackgroundType == "none",
                            onClick = {
                                chatBackgroundType = "none"
                                onSelectChatBackgroundPreset("none", buildCurrentGlobalConfig())
                            },
                            label = { Text("Plain / Default") }
                        )
                        BUILT_IN_CHAT_ANIMATIONS.filterNot { preset ->
                            AGGRESSIVE_CHAT_ANIMATIONS.any { it.id == preset.id }
                        }.forEach { preset ->
                            FilterChip(
                                selected = chatBackgroundType == preset.id,
                                onClick = {
                                    chatBackgroundType = preset.id
                                    onSelectChatBackgroundPreset(preset.id, buildCurrentGlobalConfig())
                                },
                                label = { Text(preset.title) }
                            )
                        }
                        customAnimList.forEach { custom ->
                            FilterChip(
                                selected = chatBackgroundType == custom.id,
                                onClick = {
                                    chatBackgroundType = custom.id
                                    onSelectChatBackgroundPreset(custom.id, buildCurrentGlobalConfig())
                                },
                                label = { Text("${custom.name} ★") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Create & Push New Custom Animation",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Create your own custom center-screen animation anytime. Users can immediately switch to it in Chat FX or Settings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newAnimName,
                            onValueChange = { newAnimName = it },
                            label = { Text("New Animation Name") },
                            placeholder = { Text("e.g., Cyber Pulse Pro / Shree Ji Aura") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_custom_anim_name_input"),
                            shape = RoundedCornerShape(10.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Animation Engine:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            BUILT_IN_CHAT_ANIMATIONS.forEach { preset ->
                                FilterChip(
                                    selected = newAnimEngine == preset.id,
                                    onClick = { newAnimEngine = preset.id },
                                    label = { Text(preset.shortLabel) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Color Glow Theme:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val colorPalettes = remember {
                            listOf(
                                Triple("Neon Cyan", "#38BDF8", "#6366F1"),
                                Triple("Saffron Fire", "#F59E0B", "#EC4899"),
                                Triple("Emerald Tech", "#10B981", "#06B6D4"),
                                Triple("Royal Violet", "#A855F7", "#F43F5E"),
                                Triple("Cyber Lime", "#84CC16", "#38BDF8"),
                                Triple("Gold Plasma", "#FBBF24", "#22D3EE")
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            colorPalettes.forEachIndexed { idx, (label, primaryHex, _) ->
                                FilterChip(
                                    selected = newAnimColorPairIndex == idx,
                                    onClick = { newAnimColorPairIndex = idx },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(parseHexColorOrDefault(primaryHex, Color(0xFF38BDF8)))
                                        )
                                    },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Motion Speed:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0.7f to "Calm (0.7x)", 1.0f to "Normal (1.0x)", 1.45f to "Turbo (1.45x)").forEach { (spd, label) ->
                                FilterChip(
                                    selected = kotlin.math.abs(newAnimSpeed - spd) < 0.05f,
                                    onClick = { newAnimSpeed = spd },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                val (_, pHex, sHex) = colorPalettes[newAnimColorPairIndex.coerceIn(0, colorPalettes.lastIndex)]
                                val anim = CustomChatAnimation(
                                    id = "custom_${System.currentTimeMillis()}",
                                    name = newAnimName.trim(),
                                    baseStyle = newAnimEngine,
                                    primaryHex = pHex,
                                    secondaryHex = sHex,
                                    speedMultiplier = newAnimSpeed
                                )
                                onAddCustomAnimation(anim, buildCurrentGlobalConfig())
                                chatBackgroundType = anim.id
                                newAnimName = ""
                            },
                            enabled = newAnimName.trim().isNotEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_add_custom_anim_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add & Activate Animation")
                        }

                        if (customAnimList.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Your Custom Animations (${customAnimList.size}):",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                customAnimList.forEach { custom ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(parseHexColorOrDefault(custom.primaryHex, Color(0xFF38BDF8)))
                                        )
                                        Text(
                                            text = custom.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        TextButton(
                                            onClick = {
                                                chatBackgroundType = custom.id
                                                onSelectChatBackgroundPreset(custom.id, buildCurrentGlobalConfig())
                                            }
                                        ) {
                                            Text(if (chatBackgroundType == custom.id) "Active" else "Apply")
                                        }
                                        IconButton(
                                            onClick = {
                                                if (chatBackgroundType == custom.id) chatBackgroundType = "animated_tech"
                                                onDeleteCustomAnimation(custom.id, buildCurrentGlobalConfig())
                                            },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = "Delete Custom Animation",
                                                tint = MaterialTheme.colorScheme.error,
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
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = chatBackgroundVideoUrl,
                    onValueChange = {
                        chatBackgroundVideoUrl = it
                        if (it.trim().startsWith("http")) chatBackgroundType = "video"
                    },
                    label = { Text("Streaming Video MP4 URL (Optional for all users)") },
                    placeholder = { Text("https://.../looping-background.mp4") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable Advertisements (Free Tier)", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = adsEnabled, onCheckedChange = { adsEnabled = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable AI Image Generation", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = imageGenEnabled, onCheckedChange = { imageGenEnabled = it })
                }
            }
        }



        // 2. Global Festival Banner & Custom Spoken Greeting
        item {
            AdminCard(title = "Festival Banner & Custom Spoken Voice") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Celebration,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Shown on every user's screen & spoken aloud when set.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = festivalBannerText,
                    onValueChange = { festivalBannerText = it },
                    label = { Text("Festival / Announcement Banner Text") },
                    placeholder = { Text("e.g., Happy Diwali! Wishing you joy & success from Shree Ji AI") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_festival_banner_input"),
                    shape = RoundedCornerShape(10.dp)
                )
                if (festivalBannerText.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { festivalBannerText = "" }) {
                            Text("Clear Banner")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = customSpokenGreeting,
                    onValueChange = { customSpokenGreeting = it },
                    label = { Text("Custom Spoken Welcome / Festival Voice Text") },
                    placeholder = { Text("e.g., Happy Diwali {name}! Shree Ji AI mein aapka swagat hai.") },
                    supportingText = { Text("Leave blank to use automatic language welcome greeting. Use {name} for user's name.") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_spoken_greeting_input"),
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val textToSpeak = customSpokenGreeting.trim().ifBlank {
                                festivalBannerText.trim().ifBlank { "Welcome to Shree Ji AI" }
                            }
                            onTestSpokenText(textToSpeak)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Test Voice")
                    }
                    if (customSpokenGreeting.isNotBlank()) {
                        OutlinedButton(onClick = { customSpokenGreeting = "" }) {
                            Text("Reset Voice")
                        }
                    }
                }
            }
        }

        // 3. Global App Theme Customizer (Tech / Festival / Studio themes)
        item {
            AdminCard(title = "Global App Theme (All Users)") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Choose any tech or festival color theme and tap Save All.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    APP_THEME_PRESETS.forEach { preset ->
                        val selected = appThemePreset == preset.id
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .clickable { appThemePreset = preset.id }
                                .testTag("admin_theme_preset_${preset.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(preset.previewColor)
                                )
                                Column {
                                    Text(
                                        text = preset.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = preset.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = "Selected Theme",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. 4 Empty Trending Photo Boxes (Owner-Only Upload)
        item {
            AdminCard(title = "Trending Photo Boxes (4 Owner-Only Slots)") {
                Text(
                    text = "Only you can add or remove photos here. Filled boxes appear in the Trending section of the Images tab for all users.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))

                val slotConfigs = listOf(
                    Triple(1, globalConfig.trendingPhoto1, trendingTitle1 to { v: String -> trendingTitle1 = v }),
                    Triple(2, globalConfig.trendingPhoto2, trendingTitle2 to { v: String -> trendingTitle2 = v }),
                    Triple(3, globalConfig.trendingPhoto3, trendingTitle3 to { v: String -> trendingTitle3 = v }),
                    Triple(4, globalConfig.trendingPhoto4, trendingTitle4 to { v: String -> trendingTitle4 = v })
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    slotConfigs.chunked(2).forEach { rowSlots ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowSlots.forEach { (slotIndex, base64, titlePair) ->
                                TrendingAdminSlotBox(
                                    slotIndex = slotIndex,
                                    imageBase64 = base64,
                                    caption = titlePair.first,
                                    onCaptionChange = titlePair.second,
                                    onPickImage = {
                                        activeTrendingSlotIndex = slotIndex
                                        trendingPhotoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    onClearImage = {
                                        onClearTrendingPhoto(slotIndex, buildCurrentGlobalConfig())
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Uploading any Trending Photo automatically sends a notification to all users. You can also send a custom Trending Photo alert below:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = trendingBroadcastDraft,
                    onValueChange = { trendingBroadcastDraft = it },
                    label = { Text("Trending Photo User Notification Message") },
                    placeholder = { Text("🔥 नई Trending Photo आई है! अपनी फोटो पर यूज़ करके देखो — कैसी बनी है?") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_trending_broadcast_input"),
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onSendTrendingBroadcast(trendingBroadcastDraft, buildCurrentGlobalConfig()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_send_trending_broadcast_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Send Trending Photo Message to All Users")
                }
            }
        }

        // 5. Ads Manager (Banner & Full-Screen Interstitial)
        item {
            AdminCard(title = "Ads Manager (Banner & Full-Screen Ads)") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AdUnits,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "How to add Ads: Paste AdSense/Adsterra HTML script, an ad URL, or your AdMob Unit ID (ca-app-pub-...), then tap Save All.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "Active Ad Rules (Free Users):\n" +
                            "• Chat Screen: No popup while chatting; 1 Full Ad after 10 mins.\n" +
                            "• Tasks / Images / Business Modes: Full Ad on entry.\n" +
                            "• Notebook: Full Ad on Open & immediately on Close/Exit.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = adBannerCode,
                    onValueChange = { adBannerCode = it },
                    label = { Text("Banner Ad Code / Script / AdMob Unit ID") },
                    placeholder = { Text("Paste <script>...</script>, HTML banner, URL, or ca-app-pub-...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_banner_ad_input"),
                    shape = RoundedCornerShape(10.dp)
                )
                if (adBannerCode.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Live Banner Preview:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    BannerAdSlot(adHtmlCode = adBannerCode)
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = adInterstitialCode,
                    onValueChange = { adInterstitialCode = it },
                    label = { Text("Full-Screen Interstitial Ad Code / Unit ID") },
                    placeholder = { Text("Shown after 10 mins on Chat, on Tasks/Images/Business, and on Notebook Open & Close") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_interstitial_ad_input"),
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (adBannerCode.isBlank()) adBannerCode = SAMPLE_BANNER_AD_HTML
                            if (adInterstitialCode.isBlank()) adInterstitialCode = SAMPLE_FULLSCREEN_AD_HTML
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Insert Sample Ad")
                    }
                    Button(
                        onClick = { showPreviewInterstitial = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("test_fullscreen_ad_button")
                    ) {
                        Text("Test Full Ad")
                    }
                }
            }
        }

        // 6. AI Chat (Gemini / Own Custom AI) & AI Photo APIs
        item {
            AdminCard(title = "Gemini, Custom AI & Photo APIs") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Key,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Built-in Gemini works automatically! To connect YOUR OWN AI Assistant or any AI (OpenAI, Groq, DeepSeek, OpenRouter, or your Python/Node AI server), pick 'OpenAI / Custom' or 'My Own AI (Custom URL)', enter URL & Key, tap Test Chat AI, and Save.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Text("Gemini / Any Custom AI Chat Engine", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "firebase_ai" to "Built-in Gemini",
                        "gemini_rest" to "Gemini API Key",
                        "openai" to "OpenAI / Groq / DeepSeek",
                        "custom_assistant" to "My Own AI (Custom URL)"
                    ).forEach { (id, label) ->
                        FilterChip(
                            selected = chatProvider == id,
                            onClick = {
                                chatProvider = id
                                if (id == "gemini_rest" && (chatModel == "gemini-4-hydrogen" || chatModel.startsWith("gpt") || chatModel == "custom-assistant")) {
                                    chatModel = "gemini-2.5-flash"
                                } else if (id == "openai" && (chatModel.startsWith("gemini") || chatModel == "custom-assistant")) {
                                    chatModel = "gpt-4o-mini"
                                } else if (id == "custom_assistant") {
                                    chatModel = "custom-assistant"
                                    if (chatBaseUrl == "https://api.openai.com/v1") {
                                        chatBaseUrl = ""
                                    }
                                } else if (id == "firebase_ai") {
                                    chatModel = "gemini-4-hydrogen"
                                }
                            },
                            label = { Text(label) }
                        )
                    }
                }
                if (chatProvider == "openai") {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            Triple("OpenAI", "https://api.openai.com/v1", "gpt-4o-mini"),
                            Triple("Groq", "https://api.groq.com/openai/v1", "llama-3.3-70b-versatile"),
                            Triple("OpenRouter", "https://openrouter.ai/api/v1", "openai/gpt-4o-mini"),
                            Triple("DeepSeek", "https://api.deepseek.com/v1", "deepseek-chat")
                        ).forEach { (label, url, modelName) ->
                            FilterChip(
                                selected = chatBaseUrl == url,
                                onClick = {
                                    chatBaseUrl = url
                                    chatModel = modelName
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = chatApiKey,
                    onValueChange = { chatApiKey = it },
                    label = {
                        Text(
                            when (chatProvider) {
                                "gemini_rest" -> "Your Gemini API Key (AIza...)"
                                "openai" -> "Your AI API Key (sk-... / gsk_...)"
                                "custom_assistant" -> "Secret Token / API Key (Optional if custom server)"
                                else -> "AI Chat API Key (Optional if Built-in)"
                            }
                        )
                    },
                    visualTransformation = if (showChatApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showChatApiKey = !showChatApiKey }) {
                            Icon(
                                imageVector = if (showChatApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle Chat API Key Visibility"
                            )
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_chat_api_key_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chatModel,
                        onValueChange = { chatModel = it },
                        label = { Text("Chat Model") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = chatBaseUrl,
                        onValueChange = { chatBaseUrl = it },
                        label = {
                            Text(
                                if (chatProvider == "custom_assistant") {
                                    "Your AI Server HTTPS URL"
                                } else {
                                    "Base URL (OpenAI / Groq)"
                                }
                            )
                        },
                        placeholder = {
                            Text(
                                if (chatProvider == "custom_assistant") {
                                    "https://your-ai-server.com/chat"
                                } else {
                                    "https://api.openai.com/v1"
                                }
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onTestChatAi(buildCurrentSecretsConfig()) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_test_chat_api_button")
                    ) {
                        Text("Test Chat AI Now")
                    }
                    Button(
                        onClick = {
                            onSaveSettings(buildCurrentGlobalConfig(), buildCurrentSecretsConfig())
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save Chat AI")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("AI Photo / Image Generation API", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "If Built-in Image AI shows 'limit: 0 / Free Tier quota exceeded', enable Firebase Blaze billing OR select 'Gemini Photo API' / 'OpenAI Images' below and paste a billed API Key.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "firebase_ai" to "Built-in Nano/Imagen",
                        "gemini_rest" to "Gemini Photo API",
                        "openai" to "OpenAI Images"
                    ).forEach { (id, label) ->
                        FilterChip(
                            selected = imageProvider == id,
                            onClick = {
                                imageProvider = id
                                if (id == "gemini_rest" && (imageModel == "gemini-nano-banana-2.1" || imageModel.startsWith("dall-e"))) {
                                    imageModel = "gemini-2.5-flash-image"
                                } else if (id == "openai" && (imageModel.startsWith("gemini") || imageModel.startsWith("imagen"))) {
                                    imageModel = "dall-e-3"
                                } else if (id == "firebase_ai") {
                                    imageModel = "gemini-nano-banana-2.1"
                                }
                            },
                            label = { Text(label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = imageApiKey,
                    onValueChange = { imageApiKey = it },
                    label = {
                        Text(
                            when (imageProvider) {
                                "gemini_rest" -> "Your Gemini Photo API Key (AIza...)"
                                "openai" -> "Your OpenAI Image API Key (sk-...)"
                                else -> "AI Photo API Key (Optional if Built-in)"
                            }
                        )
                    },
                    visualTransformation = if (showImageApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showImageApiKey = !showImageApiKey }) {
                            Icon(
                                imageVector = if (showImageApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle Image API Key Visibility"
                            )
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_image_api_key_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = imageModel,
                    onValueChange = { imageModel = it },
                    label = { Text("Photo Model (e.g., gemini-2.5-flash-image / imagen-3.0-generate-002 / dall-e-3)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text("Natural AI Voice / Speech API (Gemini-Like Voice)", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Built-in Gemini Natural Voice needs NO paid API key! If you want to test or route your own paid key (Gemini TTS Key, OpenAI HD Voice, or ElevenLabs), choose it below and tap Save All.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "firebase_ai" to "Built-in Gemini HD",
                        "gemini_rest" to "Gemini Voice Key",
                        "openai" to "OpenAI HD Voice",
                        "elevenlabs" to "ElevenLabs"
                    ).forEach { (id, label) ->
                        FilterChip(
                            selected = voiceProvider == id,
                            onClick = {
                                voiceProvider = id
                                voiceModel = when (id) {
                                    "gemini_rest" -> "gemini-2.5-flash-preview-tts"
                                    "openai" -> "gpt-4o-mini-tts"
                                    "elevenlabs" -> "EXAVITQu4vr4xnSDxMaL"
                                    else -> "gemini-3.1-flash-tts-preview"
                                }
                            },
                            label = { Text(label) },
                            modifier = Modifier.testTag("admin_voice_provider_$id")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = voiceApiKey,
                    onValueChange = { voiceApiKey = it },
                    label = {
                        Text(
                            when (voiceProvider) {
                                "gemini_rest" -> "Your Gemini Voice API Key (AIza...)"
                                "openai" -> "Your OpenAI TTS API Key (sk-...)"
                                "elevenlabs" -> "Your ElevenLabs API Key (xi-...)"
                                else -> "Voice API Key (Not needed for Built-in Gemini HD)"
                            }
                        )
                    },
                    visualTransformation = if (showVoiceApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showVoiceApiKey = !showVoiceApiKey }) {
                            Icon(
                                imageVector = if (showVoiceApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle Voice API Key Visibility"
                            )
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_voice_api_key_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = voiceModel,
                    onValueChange = { voiceModel = it },
                    label = {
                        Text(
                            if (voiceProvider == "elevenlabs") {
                                "ElevenLabs Voice ID (default EXAVITQu4vr4xnSDxMaL)"
                            } else {
                                "Voice Model (e.g., gemini-3.1-flash-tts-preview / gemini-2.5-flash-preview-tts / gpt-4o-mini-tts)"
                            }
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onTestVoiceWithSecrets(
                                "नमस्ते! श्री जी एआई की आवाज़ अब बिल्कुल Gemini जैसी स्मूथ और नैचुरल है।",
                                buildCurrentSecretsConfig()
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_test_voice_api_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Test Voice API Now")
                    }
                    Button(
                        onClick = {
                            onSaveSettings(buildCurrentGlobalConfig(), buildCurrentSecretsConfig())
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save Voice API")
                    }
                }
            }
        }

        // 7. Razorpay Payment, Bank Settlement Details & Plan Pricing
        item {
            AdminCard(title = "Razorpay, Bank Details & Plan Pricing") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountBalance,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Enter your Razorpay Key ID & Secret from Razorpay Dashboard -> API Keys, plus your linked Bank / UPI details for owner records (payouts settle automatically to your Razorpay bank).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = razorpayMerchantName,
                    onValueChange = { razorpayMerchantName = it },
                    label = { Text("Business / Merchant Name (Shown on Razorpay)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = razorpayKeyId,
                    onValueChange = { razorpayKeyId = it },
                    label = { Text("Razorpay Key ID (rzp_live_... or rzp_test_...)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_razorpay_key_id_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = razorpaySecret,
                    onValueChange = { razorpaySecret = it },
                    label = { Text("Razorpay Key Secret") },
                    visualTransformation = if (showRazorpaySecret) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showRazorpaySecret = !showRazorpaySecret }) {
                            Icon(
                                imageVector = if (showRazorpaySecret) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle Razorpay Secret Visibility"
                            )
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Settlement Bank & UPI Details (Private Owner Vault)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = bankAccountHolder,
                    onValueChange = { bankAccountHolder = it },
                    label = { Text("Account Holder Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_bank_holder_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Bank Name (e.g., SBI, HDFC, ICICI)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bankAccountNumber,
                        onValueChange = { bankAccountNumber = it },
                        label = { Text("Bank Account No.") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        visualTransformation = if (showBankAccountNumber) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showBankAccountNumber = !showBankAccountNumber }) {
                                Icon(
                                    imageVector = if (showBankAccountNumber) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle Account Number Visibility"
                                )
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = bankIfsc,
                        onValueChange = { bankIfsc = it.uppercase() },
                        label = { Text("IFSC Code") },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = businessUpiId,
                    onValueChange = { businessUpiId = it },
                    label = { Text("Business UPI ID (Optional)") },
                    placeholder = { Text("e.g., yourname@okicici") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = freeLimit,
                    onValueChange = { freeLimit = it },
                    label = { Text("Free Daily Image Limit") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                PlanEditRow("Pro 7 Days", pro7Price, { pro7Price = it }, pro7Limit, { pro7Limit = it })
                Spacer(modifier = Modifier.height(8.dp))
                PlanEditRow("Pro 15 Days", pro15Price, { pro15Price = it }, pro15Limit, { pro15Limit = it })
                Spacer(modifier = Modifier.height(8.dp))
                PlanEditRow("Pro 30 Days", pro30Price, { pro30Price = it }, pro30Limit, { pro30Limit = it })
            }
        }

        // 8. Full User Gmail / Phone Database & Search
        item {
            val gmailCount = remember(users) { users.count { it.email.isNotBlank() } }
            val phoneCount = remember(users) { users.count { it.phoneNumber.isNotBlank() } }
            val unlimitedCount = remember(users) { users.count { it.unlimitedAccess } }
            val expiringCount = remember(users) {
                users.count { it.isExpiringWithinDays(2) || it.isPlanExpiredRecently() }
            }

            AdminCard(title = "User Database (Gmail, Phone & Expiry)") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "Total: ${users.size}",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "Gmail: $gmailCount",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "Phone: $phoneCount",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Unlimited VIP: $unlimitedCount",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    FilterChip(
                        selected = onlyExpiringUsers,
                        onClick = { onlyExpiringUsers = !onlyExpiringUsers },
                        label = { Text("Expiring <= 2d ($expiringCount)") }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = userSearchQuery,
                    onValueChange = { userSearchQuery = it },
                    placeholder = { Text("Search by Name, Gmail, Phone, or UID...") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search Users")
                    },
                    trailingIcon = {
                        if (userSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { userSearchQuery = "" }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Clear Search")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_user_search_input"),
                    shape = RoundedCornerShape(10.dp)
                )
                if (userSearchQuery.isNotBlank() || onlyExpiringUsers) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Showing ${filteredSortedUsers.size} matching user(s).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (filteredSortedUsers.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = if (onlyExpiringUsers) "No plans expiring within 2 days."
                        else if (userSearchQuery.isBlank()) "No registered users yet."
                        else "No user found matching \"$userSearchQuery\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                }
            }
        }

        items(filteredSortedUsers, key = { it.userId }) { u ->
            val isExpiringSoon = u.isExpiringWithinDays(2)
            val isExpiredPlan = u.isPlanExpiredRecently()
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (u.unlimitedAccess || isExpiringSoon) 1.5.dp else 1.dp,
                    color = when {
                        u.unlimitedAccess -> MaterialTheme.colorScheme.primary
                        isExpiringSoon || isExpiredPlan -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.outline
                    }
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = u.displayName.ifBlank { "Unnamed User" },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (u.unlimitedAccess) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "UNLIMITED VIP",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (isExpiringSoon) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.tertiaryContainer
                                    ) {
                                        Text(
                                            text = "EXPIRES IN ${u.remainingDays()}d",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                } else if (isExpiredPlan) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.errorContainer
                                    ) {
                                        Text(
                                            text = "EXPIRED",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Gmail / Email: ${u.email.ifBlank { "Not provided" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Phone: ${u.phoneNumber.ifBlank { "Not provided" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "UID: ${u.userId}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(onClick = { onInspectUser(u) }) {
                            Text("Inspect History")
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${u.planDisplayName()} (${if (u.unlimitedAccess) "Unlimited" else "${u.remainingDays()}d left"}) • Images today: ${u.imagesUsedToday} • ${u.chatsCount}C / ${u.tasksCount}T / ${u.notebooksCount}N",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (u.unlimitedAccess) {
                        OutlinedButton(
                            onClick = { onToggleUserUnlimited(u.userId, false) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_toggle_unlimited_${u.userId}"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Outlined.AllInclusive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Unlimited ON ✓ (Tap to Revoke)")
                        }
                    } else {
                        Button(
                            onClick = { onToggleUserUnlimited(u.userId, true) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_toggle_unlimited_${u.userId}"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Outlined.AllInclusive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Make Unlimited")
                        }
                    }
                    if (u.email.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = {
                                val senderLine = companySupportGmail.trim().ifBlank { "Shree Ji AI Technology World" }
                                val subject = "Shree Ji AI Plan Expiry Reminder (${u.planDisplayName()})"
                                val body = "Namaste ${u.displayName.ifBlank { "User" }},\n\n" +
                                    "Your Shree Ji AI ${u.planDisplayName()} recharge is expiring soon (${u.remainingDays()} day(s) remaining). " +
                                    "Please renew inside Shree Ji AI to continue uninterrupted Pro features and ad-free usage.\n\n" +
                                    "Regards,\n$senderLine\nShree Ji AI Technology World"
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:${Uri.encode(u.email)}")
                                    putExtra(Intent.EXTRA_SUBJECT, subject)
                                    putExtra(Intent.EXTRA_TEXT, body)
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Outlined.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Send Company Gmail Reminder")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("free" to "Free", "pro_7" to "Pro 7d", "pro_15" to "Pro 15d", "pro_30" to "Pro 30d")
                            .forEach { (pid, label) ->
                                FilterChip(
                                    selected = u.planId == pid,
                                    onClick = { onAssignUserPlan(u.userId, pid) },
                                    label = { Text(label) }
                                )
                            }
                    }
                }
            }
        }
    }

    if (showPreviewInterstitial) {
        InterstitialAdDialog(
            adHtmlCode = adInterstitialCode.ifBlank { SAMPLE_FULLSCREEN_AD_HTML },
            onDismiss = { showPreviewInterstitial = false },
            onUpgradeClick = { showPreviewInterstitial = false }
        )
    }

    if (inspectedHistory != null) {
        Dialog(
            onDismissRequest = onDismissInspector,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Records: ${inspectedHistory.profile.displayName}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = inspectedHistory.profile.email.ifBlank { inspectedHistory.profile.phoneNumber },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onDismissInspector) {
                            Icon(Icons.Default.Close, contentDescription = "Close Inspector")
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Chats (${inspectedHistory.chats.size})", fontWeight = FontWeight.SemiBold)
                    inspectedHistory.chats.forEach { c ->
                        Text("• ${c.title} — ${c.lastMessagePreview}", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Tasks (${inspectedHistory.tasks.size})", fontWeight = FontWeight.SemiBold)
                    inspectedHistory.tasks.forEach { t ->
                        Text("• [${if (t.completed) "Done" else "Open"}] ${t.title}", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Notebooks (${inspectedHistory.notebooks.size})", fontWeight = FontWeight.SemiBold)
                    inspectedHistory.notebooks.forEach { n ->
                        Text("• ${n.title}: ${n.content.take(120)}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }

    if (showRemoveFingerprintDialog) {
        var removeErr by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showRemoveFingerprintDialog = false },
            title = { Text("Remove Fingerprint Lock") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter your Admin Master Password to remove your fingerprint lock.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (removeErr != null) {
                        Text(
                            text = removeErr.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    OutlinedTextField(
                        value = passwordPromptInput,
                        onValueChange = { passwordPromptInput = it },
                        label = { Text("Master Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("remove_fingerprint_password_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onRemoveFingerprintWithPassword(passwordPromptInput.trim())) {
                            showRemoveFingerprintDialog = false
                            passwordPromptInput = ""
                        } else {
                            removeErr = "Incorrect Master Password. Fingerprint lock was NOT removed."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Verify & Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveFingerprintDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showChangePasswordDialog) {
        var changeErr by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showChangePasswordDialog = false },
            title = { Text(if (hasMasterPassword) "Change Master Password" else "Set Master Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (changeErr != null) {
                        Text(
                            text = changeErr.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (hasMasterPassword) {
                        OutlinedTextField(
                            value = passwordPromptInput,
                            onValueChange = { passwordPromptInput = it },
                            label = { Text("Current Master Password") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(
                        value = newPasswordInput,
                        onValueChange = { newPasswordInput = it },
                        label = { Text("New Master Password (min 4 chars)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmNewPasswordInput,
                        onValueChange = { confirmNewPasswordInput = it },
                        label = { Text("Confirm New Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val np = newPasswordInput.trim()
                        if (np.length < 4) {
                            changeErr = "New password must be at least 4 characters."
                            return@Button
                        }
                        if (np != confirmNewPasswordInput.trim()) {
                            changeErr = "New passwords do not match."
                            return@Button
                        }
                        if (onChangeMasterPassword(passwordPromptInput.trim(), np)) {
                            showChangePasswordDialog = false
                            passwordPromptInput = ""
                            newPasswordInput = ""
                            confirmNewPasswordInput = ""
                        } else {
                            changeErr = "Current Master Password is incorrect."
                        }
                    }
                ) {
                    Text("Save Password")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangePasswordDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showSetupPasswordAndFingerprintDialog) {
        var setupErr by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showSetupPasswordAndFingerprintDialog = false },
            title = { Text("Backup Password & Fingerprint Lock") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "First enter a backup Master Password (min 4 chars), then scan your fingerprint so nobody else can remove it or open Admin Panel even with Admin Gmail.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (setupErr != null) {
                        Text(
                            text = setupErr.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    OutlinedTextField(
                        value = newPasswordInput,
                        onValueChange = { newPasswordInput = it },
                        label = { Text("Create Master Password (min 4 chars)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("panel_setup_password_input")
                    )
                    OutlinedTextField(
                        value = confirmNewPasswordInput,
                        onValueChange = { confirmNewPasswordInput = it },
                        label = { Text("Confirm Master Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("panel_setup_confirm_password_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val np = newPasswordInput.trim()
                        if (np.length < 4) {
                            setupErr = "Password must be at least 4 characters."
                            return@Button
                        }
                        if (np != confirmNewPasswordInput.trim()) {
                            setupErr = "Passwords do not match."
                            return@Button
                        }
                        val activity = fragmentActivity
                        if (activity == null || !canBiometric) {
                            setupErr = biometricReadinessMessage ?: "Biometric sensor unavailable."
                            return@Button
                        }
                        AdminSecurityHelper.authenticate(
                            activity = activity,
                            title = "Add Owner Fingerprint Lock",
                            subtitle = "Scan your fingerprint to lock Admin Panel",
                            negativeButtonText = "Cancel",
                            onSuccess = {
                                showSetupPasswordAndFingerprintDialog = false
                                newPasswordInput = ""
                                confirmNewPasswordInput = ""
                                onSetupLockFromPanel(np, true)
                                securityActionSuccess = "Master Password & Fingerprint Lock activated ✓"
                            },
                            onError = { err ->
                                setupErr = err
                            }
                        )
                    },
                    modifier = Modifier.testTag("panel_scan_fingerprint_activate_button")
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Scan Fingerprint & Lock")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSetupPasswordAndFingerprintDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun TrendingAdminSlotBox(
    slotIndex: Int,
    imageBase64: String,
    caption: String,
    onCaptionChange: (String) -> Unit,
    onPickImage: () -> Unit,
    onClearImage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bmp = remember(imageBase64) { ImageUtils.decodeBase64ToBitmap(imageBase64) }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable(onClick = onPickImage)
                    .testTag("admin_trending_box_$slotIndex"),
                contentAlignment = Alignment.Center
            ) {
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Trending Box $slotIndex",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = onClearImage,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(32.dp)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Clear Slot $slotIndex",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Add Trending Photo $slotIndex",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Box $slotIndex (Empty)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Tap to Add",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = caption,
                onValueChange = onCaptionChange,
                placeholder = { Text("Optional title / prompt") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )
        }
    }
}

@Composable
private fun AdminCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun PlanEditRow(
    label: String,
    priceValue: String,
    onPriceChange: (String) -> Unit,
    limitValue: String,
    onLimitChange: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = priceValue,
            onValueChange = onPriceChange,
            label = { Text("$label Price (₹)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = limitValue,
            onValueChange = onLimitChange,
            label = { Text("$label Daily Limit") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
    }
}
