package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.core.content.IntentCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AdminSecretsConfig
import com.example.data.AiRepository
import com.example.data.AppGlobalConfig
import com.example.data.ChatMessage
import com.example.data.ChatThread
import com.example.data.CustomChatAnimation
import com.example.data.GeneratedImageRecord
import com.example.data.NATURAL_AI_VOICES
import com.example.data.NotebookEntry
import com.example.data.PreferencesManager
import com.example.data.ShreeJiRepository
import com.example.data.SubscriptionPlan
import com.example.data.TaskItem
import com.example.data.UserAppSettings
import com.example.data.UserHistoryDetail
import com.example.data.UserProfile
import com.example.data.authStateFlow
import com.example.data.findAppLanguage
import com.example.data.serializeCustomAnimations
import com.example.ui.components.ALL_CHAT_ANIMATION_TYPES
import com.example.data.getLocalizedStrings
import com.example.data.getQuickModeSpokenGreeting
import com.example.data.isSecretAdminOpenCommand
import com.example.data.isVerifiedOwnerAdmin
import com.example.util.AdminSecurityHelper
import com.example.util.DeviceVoiceInfo
import com.example.util.ExternalBridgeHelper
import com.example.util.ImageUtils
import com.example.util.TtsManager
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

enum class MainTab(val label: String) {
    CHAT("Chat"),
    TASKS("Tasks"),
    NOTEBOOK("Notebook"),
    IMAGES("Images"),
    ADMIN("Admin")
}

data class QuickModePreset(
    val title: String,
    val subtitle: String,
    val systemHint: String
)

val QUICK_MODE_PRESETS = listOf(
    QuickModePreset(
        title = "Class / School Work",
        subtitle = "Homework, study guides & exam prep",
        systemHint = "Help with Class and School Work including step-by-step explanations, study notes, and exam preparation."
    ),
    QuickModePreset(
        title = "Business Ideas",
        subtitle = "Startups, pricing & growth strategy",
        systemHint = "Brainstorm practical Business Ideas, startup execution roadmaps, pricing models, and marketing growth."
    ),
    QuickModePreset(
        title = "Coding & Tech",
        subtitle = "Architecture, debugging & clean code",
        systemHint = "Assist with software development, debugging, system design, and technical engineering."
    ),
    QuickModePreset(
        title = "Content & Writing",
        subtitle = "Emails, proposals & professional copy",
        systemHint = "Draft polished emails, business proposals, articles, and professional copy."
    ),
    QuickModePreset(
        title = "Daily Productivity",
        subtitle = "Priorities, schedules & action plans",
        systemHint = "Organize daily schedules, task prioritization, and personal productivity workflows."
    )
)

@OptIn(ExperimentalCoroutinesApi::class)
class ShreeJiViewModel(
    private val repository: ShreeJiRepository,
    private val aiRepository: AiRepository,
    private val prefs: PreferencesManager,
    private val ttsManager: TtsManager
) : ViewModel() {

    val authUser: StateFlow<FirebaseUser?> = Firebase.auth.authStateFlow()
        .stateIn(viewModelScope, SharingStarted.Eagerly, Firebase.auth.currentUser)

    val isSignedIn: StateFlow<Boolean> = authUser
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, Firebase.auth.currentUser != null)

    val globalConfig: StateFlow<AppGlobalConfig> = repository.observeGlobalConfig()
        .catch { e ->
            unwrapFirestoreError(e)
            emit(AppGlobalConfig())
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppGlobalConfig())

    val isAdmin: StateFlow<Boolean> = combine(authUser, globalConfig) { user, cfg ->
        isVerifiedOwnerAdmin(user, cfg.secondaryAdminEmail)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, isVerifiedOwnerAdmin(Firebase.auth.currentUser))

    val appSettings: StateFlow<UserAppSettings> = prefs.appSettings
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserAppSettings())

    val isDarkTheme: StateFlow<Boolean> = appSettings
        .map { it.isDarkTheme }
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val isVoiceEnabled: StateFlow<Boolean> = appSettings
        .map { it.isVoiceEnabled }
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val availableDeviceVoices: StateFlow<List<DeviceVoiceInfo>> = ttsManager.availableDeviceVoices
    val isGeneratingNaturalVoice: StateFlow<Boolean> = ttsManager.isGeneratingNaturalVoice

    private val _selectedTab = MutableStateFlow(MainTab.CHAT)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _activeChatId = MutableStateFlow<String?>(null)
    val activeChatId: StateFlow<String?> = _activeChatId.asStateFlow()

    private val _ephemeralMessages = MutableStateFlow<List<ChatMessage>>(emptyList())

    private val _streamingReply = MutableStateFlow<String?>(null)
    val streamingReply: StateFlow<String?> = _streamingReply.asStateFlow()

    private val _isChatSending = MutableStateFlow(false)
    val isChatSending: StateFlow<Boolean> = _isChatSending.asStateFlow()

    private val _notebookAiOutput = MutableStateFlow<String?>(null)
    val notebookAiOutput: StateFlow<String?> = _notebookAiOutput.asStateFlow()

    private val _isNotebookAiLoading = MutableStateFlow(false)
    val isNotebookAiLoading: StateFlow<Boolean> = _isNotebookAiLoading.asStateFlow()

    private val _isImageGenerating = MutableStateFlow(false)
    val isImageGenerating: StateFlow<Boolean> = _isImageGenerating.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _headerGreeting = MutableStateFlow("Welcome to Shree Ji AI")
    val headerGreeting: StateFlow<String> = _headerGreeting.asStateFlow()

    private val _showInterstitialAd = MutableStateFlow(false)
    val showInterstitialAd: StateFlow<Boolean> = _showInterstitialAd.asStateFlow()

    private val _showAuthDialog = MutableStateFlow(false)
    val showAuthDialog: StateFlow<Boolean> = _showAuthDialog.asStateFlow()

    private val _inspectedUserHistory = MutableStateFlow<UserHistoryDetail?>(null)
    val inspectedUserHistory: StateFlow<UserHistoryDetail?> = _inspectedUserHistory.asStateFlow()

    private val _showExpiryReminderDialog = MutableStateFlow(false)
    val showExpiryReminderDialog: StateFlow<Boolean> = _showExpiryReminderDialog.asStateFlow()

    private val _isAdminSessionUnlocked = MutableStateFlow(false)
    val isAdminSessionUnlocked: StateFlow<Boolean> = _isAdminSessionUnlocked.asStateFlow()

    private val _showAdminLockDialog = MutableStateFlow(false)
    val showAdminLockDialog: StateFlow<Boolean> = _showAdminLockDialog.asStateFlow()

    private val _pendingChatPrompt = MutableStateFlow<String?>(null)
    val pendingChatPrompt: StateFlow<String?> = _pendingChatPrompt.asStateFlow()

    private val _pendingImagePrompt = MutableStateFlow<String?>(null)
    val pendingImagePrompt: StateFlow<String?> = _pendingImagePrompt.asStateFlow()

    private val _pendingEditPhotoUri = MutableStateFlow<Uri?>(null)
    val pendingEditPhotoUri: StateFlow<Uri?> = _pendingEditPhotoUri.asStateFlow()

    private var pendingAfterAuth: (() -> Unit)? = null
    private var launchGreetingSpoken = false
    private val sessionStartMs = System.currentTimeMillis()
    private var lastEventAdMs = 0L

    val userProfile: StateFlow<UserProfile?> = authUser
        .flatMapLatest { user ->
            if (user == null) flowOf(null)
            else repository.observeUserProfile(user.uid)
        }
        .catch { e ->
            unwrapFirestoreError(e)
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val adminSecrets: StateFlow<AdminSecretsConfig?> = isAdmin
        .flatMapLatest { admin ->
            if (!admin) flowOf(null)
            else repository.observeAdminSecrets().map<AdminSecretsConfig, AdminSecretsConfig?> { it }
        }
        .catch { e ->
            unwrapFirestoreError(e)
            emit(AdminSecretsConfig())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val allUsersForAdmin: StateFlow<List<UserProfile>> = isAdmin
        .flatMapLatest { admin ->
            if (!admin) flowOf(emptyList())
            else repository.observeAllUsersForAdmin()
        }
        .catch { e ->
            unwrapFirestoreError(e)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val chats: StateFlow<List<ChatThread>> = authUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else repository.observeChats(user.uid)
        }
        .catch { e ->
            unwrapFirestoreError(e)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeMessages: StateFlow<List<ChatMessage>> = combine(
        appSettings.map { it.saveChatHistory }.distinctUntilChanged(),
        authUser
    ) { saveHistory, user ->
        saveHistory to user
    }.flatMapLatest { (saveHistory, user) ->
        if (!saveHistory || user == null) {
            _ephemeralMessages
        } else {
            _activeChatId.flatMapLatest { chatId ->
                if (chatId.isNullOrBlank()) flowOf(emptyList())
                else repository.observeChatMessages(user.uid, chatId)
            }
        }
    }
        .catch { e ->
            unwrapFirestoreError(e)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val tasks: StateFlow<List<TaskItem>> = authUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else repository.observeTasks(user.uid)
        }
        .catch { e ->
            unwrapFirestoreError(e)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notebooks: StateFlow<List<NotebookEntry>> = authUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else repository.observeNotebooks(user.uid)
        }
        .catch { e ->
            unwrapFirestoreError(e)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val generatedImages: StateFlow<List<GeneratedImageRecord>> = authUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else repository.observeGeneratedImages(user.uid)
        }
        .catch { e ->
            unwrapFirestoreError(e)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            prefs.clearAdminLockForTestingOnce()
        }

        viewModelScope.launch {
            appSettings.collect { s ->
                val langOpt = findAppLanguage(s.languageCode)
                ttsManager.updateVoiceConfig(
                    locale = langOpt.ttsLocale,
                    speechRate = s.voiceSpeed,
                    pitch = s.voicePitch,
                    useNaturalAiVoice = s.useNaturalAiVoice,
                    selectedVoiceId = s.selectedVoiceId
                )
                val user = authUser.value
                val name = if (user != null) resolveDisplayName(user, userProfile.value) else null
                _headerGreeting.value = getLocalizedStrings(s.languageCode, name).welcomeTitle
            }
        }

        viewModelScope.launch {
            adminSecrets.collect { secrets ->
                ttsManager.updateAdminVoiceConfig(
                    provider = secrets?.voiceProvider ?: "firebase_ai",
                    apiKey = secrets?.voiceApiKey.orEmpty(),
                    model = secrets?.voiceModel.orEmpty()
                )
            }
        }

        viewModelScope.launch {
            ttsManager.voiceDiagnosticMessage.collect { msg ->
                if (!msg.isNullOrBlank()) {
                    _statusBanner.value = msg
                    ttsManager.clearVoiceDiagnostic()
                }
            }
        }

        viewModelScope.launch {
            var lastUid: String? = null
            authUser.collect { user ->
                if (user == null) {
                    lastUid = null
                    _activeChatId.value = null
                    _ephemeralMessages.value = emptyList()
                    _streamingReply.value = null
                    _notebookAiOutput.value = null
                    _inspectedUserHistory.value = null
                    _isAdminSessionUnlocked.value = false
                    _showAdminLockDialog.value = false
                    if (_selectedTab.value == MainTab.ADMIN) {
                        _selectedTab.value = MainTab.CHAT
                    }
                    _headerGreeting.value = getLocalizedStrings(appSettings.value.languageCode, null).welcomeTitle
                } else {
                    repository.ensureUserProfileAndNormalize(user)
                    val name = resolveDisplayName(user, userProfile.value)
                    val strings = getLocalizedStrings(appSettings.value.languageCode, name)
                    _headerGreeting.value = strings.welcomeTitle
                    if (lastUid != user.uid) {
                        lastUid = user.uid
                        _ephemeralMessages.value = emptyList()
                        _isAdminSessionUnlocked.value = false
                        _showAdminLockDialog.value = false
                        if (_selectedTab.value == MainTab.ADMIN) {
                            _selectedTab.value = MainTab.CHAT
                        }
                    }
                }
            }
        }

        // 10-minute periodic full-screen ad timer (applies even if user stays on Chat)
        viewModelScope.launch {
            while (true) {
                delay(15_000L)
                val cfg = globalConfig.value
                val isProOrUnlimited = cfg.globalUnlimitedMode || userProfile.value?.isProActive() == true
                if (cfg.adsEnabled &&
                    !isProOrUnlimited &&
                    cfg.adInterstitialCode.isNotBlank() &&
                    _selectedTab.value != MainTab.ADMIN &&
                    !_showInterstitialAd.value &&
                    !_showAuthDialog.value
                ) {
                    if (prefs.shouldShowPeriodicTimerAd(sessionStartMs)) {
                        prefs.markInterstitialAdShown()
                        lastEventAdMs = System.currentTimeMillis()
                        _showInterstitialAd.value = true
                    }
                }
            }
        }

        // Automated 2-day plan expiry reminder check (once per day)
        viewModelScope.launch {
            combine(userProfile, appSettings) { profile, settings ->
                profile to settings
            }.collect { (profile, settings) ->
                if (profile != null &&
                    settings.planExpiryReminderEnabled &&
                    (profile.isExpiringWithinDays(2) || profile.isPlanExpiredRecently())
                ) {
                    val today = repository.todayDateStr()
                    if (prefs.shouldShowExpiryReminderToday(today)) {
                        prefs.markExpiryReminderShown(today)
                        _showExpiryReminderDialog.value = true
                    }
                }
            }
        }
    }

    fun speakLaunchGreetingOnUiReady() {
        if (launchGreetingSpoken) return
        launchGreetingSpoken = true
        viewModelScope.launch {
            val savedSettings = prefs.appSettings.first()
            val langOpt = findAppLanguage(savedSettings.languageCode)
            ttsManager.updateVoiceConfig(
                locale = langOpt.ttsLocale,
                speechRate = savedSettings.voiceSpeed,
                pitch = savedSettings.voicePitch,
                useNaturalAiVoice = savedSettings.useNaturalAiVoice,
                selectedVoiceId = savedSettings.selectedVoiceId
            )
            val cfg = withTimeoutOrNull(900L) {
                repository.observeGlobalConfig().first()
            } ?: globalConfig.value
            delay(250L)
            val user = authUser.value
            val name = resolveDisplayName(user, userProfile.value)
            val strings = getLocalizedStrings(savedSettings.languageCode, name.takeIf { it != "Friend" })
            _headerGreeting.value = strings.welcomeTitle
            val spoken = buildEffectiveSpokenGreeting(savedSettings.languageCode, name.takeIf { it != "Friend" }, cfg)
            ttsManager.speak(spoken, savedSettings.isVoiceEnabled)
        }
    }

    private fun buildEffectiveSpokenGreeting(
        langCode: String,
        userName: String?,
        cfg: AppGlobalConfig = globalConfig.value
    ): String {
        val custom = cfg.customSpokenGreeting.trim()
        if (custom.isNotBlank()) {
            val cleanName = userName?.takeIf { it.isNotBlank() && it != "Friend" && it != "Guest" }
            return if (cleanName != null) {
                custom.replace("{name}", cleanName)
            } else {
                custom.replace("{name}", "").replace(Regex("\\s{2,}"), " ").trim().trimEnd(',', ' ')
            }
        }
        return getLocalizedStrings(langCode, userName).spokenLaunchGreeting
    }

    private fun resolveDisplayName(user: FirebaseUser?, profile: UserProfile?): String {
        val nick = appSettings.value.userNickname.trim()
        if (nick.isNotBlank()) return nick
        return profile?.displayName?.takeIf { it.isNotBlank() }
            ?: user?.displayName?.takeIf { it.isNotBlank() }
            ?: user?.phoneNumber?.takeIf { it.isNotBlank() }
            ?: user?.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
            ?: "Friend"
    }

    private fun unwrapFirestoreError(error: Throwable) {
        val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        Log.w("ShreeJiVM", "Firestore stream error", fsErr ?: error)
    }

    fun requireAuth(afterAuth: () -> Unit = {}) {
        if (Firebase.auth.currentUser != null) {
            afterAuth()
        } else {
            pendingAfterAuth = afterAuth
            _showAuthDialog.value = true
        }
    }

    fun onAuthSuccess() {
        _showAuthDialog.value = false
        val pending = pendingAfterAuth
        pendingAfterAuth = null
        pending?.invoke()
    }

    fun dismissAuthDialog() {
        _showAuthDialog.value = false
        pendingAfterAuth = null
    }

    fun showBannerMessage(message: String) {
        _statusBanner.value = message
    }

    fun selectTab(tab: MainTab) {
        if (tab == MainTab.ADMIN && (!isAdmin.value || !_isAdminSessionUnlocked.value)) return
        val prevTab = _selectedTab.value
        if (prevTab == tab) return
        if (prevTab == MainTab.ADMIN && tab != MainTab.ADMIN) {
            _isAdminSessionUnlocked.value = false
        }
        _selectedTab.value = tab

        val leavingNotebook = prevTab == MainTab.NOTEBOOK && tab != MainTab.ADMIN
        val enteringFeatureTab = tab == MainTab.TASKS || tab == MainTab.NOTEBOOK || tab == MainTab.IMAGES
        if (leavingNotebook || enteringFeatureTab) {
            triggerImmediateInterstitialAd()
        }
    }

    fun requestOpenAdminPanel() {
        val verifiedAdmin = isAdmin.value ||
            isVerifiedOwnerAdmin(Firebase.auth.currentUser, globalConfig.value.secondaryAdminEmail)
        if (!verifiedAdmin) return
        val hasActiveLock = appSettings.value.adminPasswordHash.isNotBlank() ||
            appSettings.value.adminFingerprintEnabled
        if (_isAdminSessionUnlocked.value || !hasActiveLock) {
            _isAdminSessionUnlocked.value = true
            _showAdminLockDialog.value = false
            _selectedTab.value = MainTab.ADMIN
        } else {
            _showAdminLockDialog.value = true
        }
    }

    fun disableAllAdminLock() {
        if (!isAdmin.value || !_isAdminSessionUnlocked.value) return
        viewModelScope.launch {
            prefs.clearAllAdminLock()
            _statusBanner.value = "Admin Lock turned OFF. You can now open Admin Panel directly while testing."
        }
    }

    fun dismissAdminLockDialog() {
        _showAdminLockDialog.value = false
    }

    fun skipAdminLockSetupForNow() {
        if (!isAdmin.value) return
        if (appSettings.value.adminPasswordHash.isNotBlank()) return
        _isAdminSessionUnlocked.value = true
        _showAdminLockDialog.value = false
        _selectedTab.value = MainTab.ADMIN
        _statusBanner.value = "Admin unlocked. You can add Master Password & Fingerprint Lock anytime from Admin Panel."
    }

    fun setupAdminLockAndUnlock(password: String, enableFingerprint: Boolean) {
        if (!isAdmin.value) return
        val hash = AdminSecurityHelper.hashPassword(password)
        viewModelScope.launch {
            prefs.setAdminPasswordHash(hash)
            prefs.setAdminFingerprintEnabled(enableFingerprint)
            _isAdminSessionUnlocked.value = true
            _showAdminLockDialog.value = false
            _selectedTab.value = MainTab.ADMIN
            _statusBanner.value = if (enableFingerprint) {
                "Admin Master Password & Fingerprint Lock saved!"
            } else {
                "Admin Master Password saved!"
            }
        }
    }

    fun verifyAdminPasswordAndUnlock(password: String): Boolean {
        if (!isAdmin.value) return false
        val ok = AdminSecurityHelper.verifyPassword(password, appSettings.value.adminPasswordHash)
        if (ok) {
            _isAdminSessionUnlocked.value = true
            _showAdminLockDialog.value = false
            _selectedTab.value = MainTab.ADMIN
        }
        return ok
    }

    fun unlockAdminViaBiometric() {
        if (!isAdmin.value) return
        _isAdminSessionUnlocked.value = true
        _showAdminLockDialog.value = false
        _selectedTab.value = MainTab.ADMIN
    }

    fun lockAndHideAdminPanel() {
        _isAdminSessionUnlocked.value = false
        _showAdminLockDialog.value = false
        _selectedTab.value = MainTab.CHAT
        _statusBanner.value = "Admin Panel locked & hidden."
    }

    fun enableAdminFingerprintLock() {
        if (!isAdmin.value || !_isAdminSessionUnlocked.value) return
        if (appSettings.value.adminPasswordHash.isBlank()) {
            _statusBanner.value = "Please set a Master Password before adding Fingerprint Lock."
            return
        }
        viewModelScope.launch {
            prefs.setAdminFingerprintEnabled(true)
            _statusBanner.value = "Fingerprint Lock added! Master Password is required to remove it."
        }
    }

    fun setupAdminLockFromPanel(password: String, enableFingerprint: Boolean) {
        if (!isAdmin.value || !_isAdminSessionUnlocked.value) return
        val hash = AdminSecurityHelper.hashPassword(password)
        viewModelScope.launch {
            prefs.setAdminPasswordHash(hash)
            prefs.setAdminFingerprintEnabled(enableFingerprint)
            _statusBanner.value = if (enableFingerprint) {
                "Master Password & Fingerprint Lock activated! Removing it now requires your Master Password."
            } else {
                "Admin Master Password saved!"
            }
        }
    }

    fun removeAdminFingerprintWithPassword(password: String): Boolean {
        if (!isAdmin.value || !_isAdminSessionUnlocked.value) return false
        val valid = AdminSecurityHelper.verifyPassword(password, appSettings.value.adminPasswordHash)
        if (!valid) return false
        viewModelScope.launch {
            prefs.setAdminFingerprintEnabled(false)
            _statusBanner.value = "Fingerprint Lock removed."
        }
        return true
    }

    fun changeAdminMasterPassword(currentPassword: String, newPassword: String): Boolean {
        if (!isAdmin.value || !_isAdminSessionUnlocked.value) return false
        val existingHash = appSettings.value.adminPasswordHash
        if (existingHash.isNotBlank() && !AdminSecurityHelper.verifyPassword(currentPassword, existingHash)) {
            return false
        }
        val newHash = AdminSecurityHelper.hashPassword(newPassword)
        viewModelScope.launch {
            prefs.setAdminPasswordHash(newHash)
            _statusBanner.value = "Admin Master Password updated."
        }
        return true
    }

    fun triggerNotebookClosedAd() {
        triggerImmediateInterstitialAd()
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun dismissExpiryReminderDialog() {
        _showExpiryReminderDialog.value = false
    }

    // ---------------- SETTINGS ACTIONS ----------------

    fun toggleTheme() {
        viewModelScope.launch { prefs.setDarkTheme(!isDarkTheme.value) }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefs.setDarkTheme(enabled) }
    }

    fun setThemePreset(preset: String) {
        viewModelScope.launch {
            prefs.setThemePreset(preset)
            _statusBanner.value = if (preset == "admin_default") {
                "Theme set to Follow Admin Default"
            } else {
                "Theme updated"
            }
        }
    }

    fun toggleVoice() {
        viewModelScope.launch {
            val next = !isVoiceEnabled.value
            prefs.setVoiceEnabled(next)
            if (!next) {
                ttsManager.stop()
            } else {
                val user = authUser.value
                val name = resolveDisplayName(user, userProfile.value).takeIf { it != "Friend" }
                val spoken = buildEffectiveSpokenGreeting(appSettings.value.languageCode, name)
                ttsManager.speak(spoken, true)
            }
        }
    }

    fun setVoiceEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setVoiceEnabled(enabled)
            if (!enabled) ttsManager.stop()
        }
    }

    fun setUseNaturalAiVoice(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setUseNaturalAiVoice(enabled)
            val currentId = appSettings.value.selectedVoiceId
            val nextVoiceId = if (enabled && !currentId.startsWith("natural_")) {
                "natural_kore"
            } else if (!enabled && currentId.startsWith("natural_")) {
                "device_auto"
            } else {
                currentId
            }
            if (nextVoiceId != currentId) {
                prefs.setSelectedVoiceId(nextVoiceId)
            }
            val s = appSettings.value
            val langOpt = findAppLanguage(s.languageCode)
            ttsManager.updateVoiceConfig(langOpt.ttsLocale, s.voiceSpeed, s.voicePitch, enabled, nextVoiceId)
            if (s.isVoiceEnabled) {
                val user = authUser.value
                val name = if (user != null) resolveDisplayName(user, userProfile.value) else null
                val strings = getLocalizedStrings(s.languageCode, name)
                ttsManager.speak(strings.spokenLaunchGreeting, true)
            }
        }
    }

    fun selectVoice(voiceId: String, preview: Boolean = true) {
        viewModelScope.launch {
            val isNatural = voiceId.startsWith("natural_")
            prefs.setUseNaturalAiVoice(isNatural)
            prefs.setSelectedVoiceId(voiceId)
            val s = appSettings.value
            val langOpt = findAppLanguage(s.languageCode)
            ttsManager.updateVoiceConfig(langOpt.ttsLocale, s.voiceSpeed, s.voicePitch, isNatural, voiceId)
            if (preview) {
                val user = authUser.value
                val name = if (user != null) resolveDisplayName(user, userProfile.value) else null
                val strings = getLocalizedStrings(s.languageCode, name)
                ttsManager.speak(strings.spokenLaunchGreeting, true)
            }
            val label = NATURAL_AI_VOICES.firstOrNull { it.id == voiceId }?.voiceName
                ?: availableDeviceVoices.value.firstOrNull { it.id == voiceId }?.label
                ?: "Device Auto HD"
            _statusBanner.value = "Voice switched to $label"
        }
    }

    fun setAutoReadReplies(enabled: Boolean) {
        viewModelScope.launch { prefs.setAutoReadReplies(enabled) }
    }

    fun setLanguageCode(code: String) {
        viewModelScope.launch {
            prefs.setLanguageCode(code)
            val langOpt = findAppLanguage(code)
            val s = appSettings.value
            ttsManager.updateVoiceConfig(
                locale = langOpt.ttsLocale,
                speechRate = s.voiceSpeed,
                pitch = s.voicePitch,
                useNaturalAiVoice = s.useNaturalAiVoice,
                selectedVoiceId = s.selectedVoiceId
            )
            val user = authUser.value
            val name = if (user != null) resolveDisplayName(user, userProfile.value) else null
            val strings = getLocalizedStrings(code, name)
            _headerGreeting.value = strings.welcomeTitle
            ttsManager.speak(strings.spokenLaunchGreeting, s.isVoiceEnabled)
            _statusBanner.value = "Language set to ${langOpt.nativeName}"
        }
    }

    fun setVoiceSpeed(speed: Float) {
        viewModelScope.launch { prefs.setVoiceSpeed(speed) }
    }

    fun setVoicePitch(pitch: Float) {
        viewModelScope.launch { prefs.setVoicePitch(pitch) }
    }

    fun setResponseStyle(style: String) {
        viewModelScope.launch { prefs.setResponseStyle(style) }
    }

    fun savePersonalization(
        nickname: String,
        aboutMe: String,
        instructions: String,
        useMemoryContext: Boolean
    ) {
        viewModelScope.launch {
            prefs.setUserNickname(nickname)
            prefs.setUserAboutMe(aboutMe)
            prefs.setCustomInstructions(instructions)
            prefs.setUseMemoryContext(useMemoryContext)
            val effectiveName = nickname.trim().takeIf { it.isNotBlank() }
                ?: if (authUser.value != null) resolveDisplayName(authUser.value, userProfile.value) else null
            _headerGreeting.value = getLocalizedStrings(appSettings.value.languageCode, effectiveName).welcomeTitle
            _statusBanner.value = "Personalization & memory settings saved"
        }
    }

    fun saveCustomInstructions(text: String) {
        viewModelScope.launch {
            prefs.setCustomInstructions(text)
            _statusBanner.value = "Custom instructions saved"
        }
    }

    fun setSaveChatHistory(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setSaveChatHistory(enabled)
            if (!enabled) _ephemeralMessages.value = emptyList()
        }
    }

    fun setHapticFeedback(enabled: Boolean) {
        viewModelScope.launch { prefs.setHapticFeedback(enabled) }
    }

    fun setChatFontScale(scale: Float) {
        viewModelScope.launch { prefs.setChatFontScale(scale) }
    }

    fun setCompactChatDensity(enabled: Boolean) {
        viewModelScope.launch { prefs.setCompactChatDensity(enabled) }
    }

    fun setAutoScrollStreaming(enabled: Boolean) {
        viewModelScope.launch { prefs.setAutoScrollStreaming(enabled) }
    }

    fun setShowPromptSuggestions(enabled: Boolean) {
        viewModelScope.launch { prefs.setShowPromptSuggestions(enabled) }
    }

    fun setPlanExpiryReminderEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setPlanExpiryReminderEnabled(enabled) }
    }

    fun setShowChatBackground(enabled: Boolean) {
        viewModelScope.launch { prefs.setShowChatBackground(enabled) }
    }

    fun setPersonalChatBgMode(mode: String) {
        val isAllowedBuiltIn = mode == "admin_default" || mode == "none" || mode in ALL_CHAT_ANIMATION_TYPES
        val isCustom = mode.matches(Regex("^custom_[a-zA-Z0-9_\\-]{1,40}$"))
        val safeMode = if (isAllowedBuiltIn || isCustom) mode else "admin_default"
        viewModelScope.launch {
            prefs.setPersonalChatBgMode(safeMode)
            if (safeMode != "none") {
                prefs.setShowChatBackground(true)
            }
            _statusBanner.value = when (safeMode) {
                "admin_default" -> "Chat animation set to App Default"
                "none" -> "Chat animation turned off (Plain)"
                else -> "Chat animation updated"
            }
        }
    }

    fun uploadPersonalChatBackgroundImage(context: Context, uri: Uri) {
        viewModelScope.launch {
            val path = ImageUtils.copyUriToInternalFile(
                context = context,
                uri = uri,
                fileName = "personal_chat_bg_img_${System.currentTimeMillis()}.jpg",
                maxBytes = 20L * 1024L * 1024L
            )
            if (path == null) {
                _statusBanner.value = "Could not load selected background photo."
                return@launch
            }
            prefs.setLocalChatBgImagePath(path)
            prefs.setPersonalChatBgMode("image")
            prefs.setShowChatBackground(true)
            _statusBanner.value = "Personal chat background photo applied!"
        }
    }

    fun uploadPersonalChatBackgroundVideo(context: Context, uri: Uri) {
        viewModelScope.launch {
            val path = ImageUtils.copyUriToInternalFile(
                context = context,
                uri = uri,
                fileName = "personal_chat_bg_video_${System.currentTimeMillis()}.mp4",
                maxBytes = 55L * 1024L * 1024L
            )
            if (path == null) {
                _statusBanner.value = "Video is too large (max 55 MB) or unreadable."
                return@launch
            }
            prefs.setLocalChatBgVideoPath(path)
            prefs.setPersonalChatBgMode("video")
            prefs.setShowChatBackground(true)
            _statusBanner.value = "Animated video chat background applied!"
        }
    }

    fun buildExportWorkspaceText(): String {
        val sb = StringBuilder()
        sb.appendLine("=== Shree Ji AI Workspace Export ===")
        sb.appendLine("User: ${resolveDisplayName(authUser.value, userProfile.value)}")
        sb.appendLine()
        val msgs = activeMessages.value
        if (msgs.isNotEmpty()) {
            sb.appendLine("--- Active Chat Messages (${msgs.size}) ---")
            msgs.forEach { m ->
                sb.appendLine("[${m.role.uppercase()}]: ${m.content}")
                sb.appendLine()
            }
        }
        val notes = notebooks.value
        if (notes.isNotEmpty()) {
            sb.appendLine("--- Saved Notebooks (${notes.size}) ---")
            notes.forEach { n ->
                sb.appendLine("* ${n.title}")
                sb.appendLine(n.content)
                if (n.lastAiOutput.isNotBlank()) {
                    sb.appendLine("AI Output: ${n.lastAiOutput}")
                }
                sb.appendLine()
            }
        }
        val tList = tasks.value
        if (tList.isNotEmpty()) {
            sb.appendLine("--- Tasks (${tList.size}) ---")
            tList.forEach { t ->
                sb.appendLine("- [${if (t.completed) "Done" else "Open"}] (${t.priority}) ${t.title}")
            }
        }
        if (msgs.isEmpty() && notes.isEmpty() && tList.isEmpty()) {
            sb.appendLine("No chats, notebooks, or tasks yet.")
        }
        return sb.toString()
    }

    fun testWelcomeVoice() {
        val user = authUser.value
        val name = resolveDisplayName(user, userProfile.value).takeIf { it != "Friend" }
        val spoken = buildEffectiveSpokenGreeting(appSettings.value.languageCode, name)
        ttsManager.speak(spoken, true)
    }

    fun speakTextAloud(text: String) {
        ttsManager.speak(text, true)
    }

    fun testAdminVoiceWithSecrets(text: String, secrets: AdminSecretsConfig) {
        ttsManager.speak(text, true, overrideSecrets = secrets)
    }

    fun clearAllChats() {
        requireAuth {
            viewModelScope.launch {
                _activeChatId.value = null
                _ephemeralMessages.value = emptyList()
                repository.clearAllChats()
                    .onSuccess { _statusBanner.value = "All chat history cleared" }
                    .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to clear chats" }
            }
        }
    }

    fun clearAllImages() {
        requireAuth {
            viewModelScope.launch {
                repository.clearAllGeneratedImages()
                    .onSuccess { _statusBanner.value = "Saved AI images cleared" }
                    .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to clear images" }
            }
        }
    }

    fun selectQuickModePreset(preset: QuickModePreset) {
        val user = Firebase.auth.currentUser
        val langCode = appSettings.value.languageCode
        if (user == null) {
            val spoken = getQuickModeSpokenGreeting(langCode, preset.title, null)
            ttsManager.speak(spoken, isVoiceEnabled.value)
            requireAuth { selectQuickModePreset(preset) }
            return
        }
        val name = resolveDisplayName(user, userProfile.value)
        val spoken = getQuickModeSpokenGreeting(langCode, preset.title, name)
        _headerGreeting.value = "${preset.title} • $name"
        ttsManager.speak(spoken, isVoiceEnabled.value)
        _selectedTab.value = MainTab.CHAT
        triggerImmediateInterstitialAd()

        viewModelScope.launch {
            val intro = "Hello $name! You selected ${preset.title}.\n\n${preset.systemHint} Tell me what you would like to work on."
            repository.createChatThread(
                title = preset.title,
                modeHint = preset.systemHint,
                initialAssistantMessage = intro
            ).onSuccess { newId ->
                _activeChatId.value = newId
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to create mode chat"
            }
        }
    }

    // ---------------- CHAT ACTIONS ----------------

    fun selectChat(chatId: String?) {
        _activeChatId.value = chatId
        _selectedTab.value = MainTab.CHAT
    }

    fun startNewChat() {
        _activeChatId.value = null
        _ephemeralMessages.value = emptyList()
        _selectedTab.value = MainTab.CHAT
    }

    fun deleteChat(chatId: String) {
        requireAuth {
            viewModelScope.launch {
                if (_activeChatId.value == chatId) _activeChatId.value = null
                repository.deleteChatThread(chatId)
            }
        }
    }

    private fun isHindiIdentityOrDevanagariQuery(prompt: String): Boolean {
        val lower = prompt.lowercase()
        val hasDevanagari = prompt.any { it in '\u0900'..'\u097F' }
        if (hasDevanagari) return true
        val identityTriggers = listOf(
            "tum kaun", "kaun ho", "kon ho", "aap kaun", "who are you",
            "what are you", "apna naam", "apna parichay", "who made you",
            "about yourself", "hindi mein baat", "hindi me baat", "speak hindi"
        )
        return identityTriggers.any { it in lower }
    }

    fun sendChatMessage(text: String) {
        val prompt = text.trim()
        if (prompt.isEmpty() || _isChatSending.value) return
        val user = Firebase.auth.currentUser
        val verifiedAdmin = isAdmin.value ||
            isVerifiedOwnerAdmin(user, globalConfig.value.secondaryAdminEmail)
        if (verifiedAdmin && isSecretAdminOpenCommand(prompt)) {
            requestOpenAdminPanel()
            return
        }
        val settingsSnapshot = appSettings.value
        val forceHindi = isHindiIdentityOrDevanagariQuery(prompt)
        val langOpt = findAppLanguage(if (forceHindi) "hi" else settingsSnapshot.languageCode)

        if (forceHindi && settingsSnapshot.languageCode != "hi") {
            viewModelScope.launch {
                prefs.setLanguageCode("hi")
                ttsManager.updateVoiceConfig(
                    locale = langOpt.ttsLocale,
                    speechRate = settingsSnapshot.voiceSpeed,
                    pitch = settingsSnapshot.voicePitch,
                    useNaturalAiVoice = settingsSnapshot.useNaturalAiVoice,
                    selectedVoiceId = settingsSnapshot.selectedVoiceId
                )
            }
        }

        if (user == null) {
            if (settingsSnapshot.guestChatsUsed >= PreferencesManager.GUEST_FREE_CHAT_LIMIT) {
                _statusBanner.value = "Free guest trial (${PreferencesManager.GUEST_FREE_CHAT_LIMIT} messages) used. Sign in to continue chatting!"
                requireAuth { sendChatMessage(prompt) }
                return
            }
            viewModelScope.launch {
                val freshUsed = prefs.appSettings.first().guestChatsUsed
                if (freshUsed >= PreferencesManager.GUEST_FREE_CHAT_LIMIT) {
                    _statusBanner.value = "Free guest trial (${PreferencesManager.GUEST_FREE_CHAT_LIMIT} messages) used. Sign in to continue chatting!"
                    requireAuth { sendChatMessage(prompt) }
                    return@launch
                }
                _isChatSending.value = true
                _streamingReply.value = ""
                try {
                    val userMsg = ChatMessage(
                        id = "u_${System.currentTimeMillis()}",
                        userId = "guest",
                        role = "user",
                        content = prompt
                    )
                    val historySnapshot = _ephemeralMessages.value
                    _ephemeralMessages.value = historySnapshot + userMsg

                    val reply = aiRepository.streamChatReply(
                        historyMessages = if (settingsSnapshot.useMemoryContext) historySnapshot else emptyList(),
                        userPrompt = prompt,
                        userName = "Guest",
                        modeHint = "",
                        languageName = langOpt.aiInstructionName,
                        responseStyle = settingsSnapshot.responseStyle,
                        customInstructions = settingsSnapshot.customInstructions,
                        userAboutMe = settingsSnapshot.userAboutMe,
                        adminSecrets = null,
                        onChunk = { partial -> _streamingReply.value = partial }
                    )
                    val botMsg = ChatMessage(
                        id = "a_${System.currentTimeMillis()}",
                        userId = "guest",
                        role = "assistant",
                        content = reply
                    )
                    _ephemeralMessages.value = _ephemeralMessages.value + botMsg
                    _streamingReply.value = null
                    val updatedUsed = prefs.incrementGuestChatsUsed()
                    val remaining = (PreferencesManager.GUEST_FREE_CHAT_LIMIT - updatedUsed).coerceAtLeast(0)
                    _statusBanner.value = if (remaining > 0) {
                        "Guest trial: $remaining free message(s) remaining before sign-in."
                    } else {
                        "Guest trial finished (3/3). Sign in to continue chatting!"
                    }
                    if (settingsSnapshot.autoReadReplies || forceHindi) {
                        ttsManager.speak(reply, settingsSnapshot.isVoiceEnabled || forceHindi)
                    }
                } catch (e: TimeoutCancellationException) {
                    _streamingReply.value = null
                    _statusBanner.value = "AI response timed out. Please try again."
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("ShreeJiVM", "Guest chat error", e)
                    _streamingReply.value = null
                    _statusBanner.value = e.localizedMessage ?: "Failed to generate AI response."
                } finally {
                    _isChatSending.value = false
                }
            }
            return
        }

        viewModelScope.launch {
            _isChatSending.value = true
            _streamingReply.value = ""
            try {
                val name = resolveDisplayName(user, userProfile.value)

                if (!settingsSnapshot.saveChatHistory) {
                    val userMsg = ChatMessage(id = "u_${System.currentTimeMillis()}", userId = user.uid, role = "user", content = prompt)
                    val historySnapshot = _ephemeralMessages.value
                    _ephemeralMessages.value = historySnapshot + userMsg

                    val reply = aiRepository.streamChatReply(
                        historyMessages = if (settingsSnapshot.useMemoryContext) historySnapshot else emptyList(),
                        userPrompt = prompt,
                        userName = name,
                        modeHint = "",
                        languageName = langOpt.aiInstructionName,
                        responseStyle = settingsSnapshot.responseStyle,
                        customInstructions = settingsSnapshot.customInstructions,
                        userAboutMe = settingsSnapshot.userAboutMe,
                        adminSecrets = if (isAdmin.value) adminSecrets.value else null,
                        onChunk = { partial -> _streamingReply.value = partial }
                    )
                    val botMsg = ChatMessage(id = "a_${System.currentTimeMillis()}", userId = user.uid, role = "assistant", content = reply)
                    _ephemeralMessages.value = _ephemeralMessages.value + botMsg
                    _streamingReply.value = null
                    if (settingsSnapshot.autoReadReplies || forceHindi) {
                        ttsManager.speak(reply, settingsSnapshot.isVoiceEnabled || forceHindi)
                    }
                    return@launch
                }

                var chatId = _activeChatId.value
                val isNewChat = chatId.isNullOrBlank()
                if (isNewChat) {
                    chatId = repository.createChatThread(title = prompt.take(40))
                        .getOrThrow()
                    _activeChatId.value = chatId
                }

                val currentThread = chats.value.firstOrNull { it.id == chatId }
                val historySnapshot = activeMessages.value

                repository.appendChatMessage(
                    chatId = chatId,
                    role = "user",
                    content = prompt,
                    newTitleIfFirst = if (currentThread == null || currentThread.title == "New Conversation") prompt.take(40) else null
                ).getOrThrow()

                val reply = aiRepository.streamChatReply(
                    historyMessages = if (settingsSnapshot.useMemoryContext) historySnapshot else emptyList(),
                    userPrompt = prompt,
                    userName = name,
                    modeHint = currentThread?.modeHint ?: "",
                    languageName = langOpt.aiInstructionName,
                    responseStyle = settingsSnapshot.responseStyle,
                    customInstructions = settingsSnapshot.customInstructions,
                    userAboutMe = settingsSnapshot.userAboutMe,
                    adminSecrets = if (isAdmin.value) adminSecrets.value else null,
                    onChunk = { partial -> _streamingReply.value = partial }
                )

                repository.appendChatMessage(chatId, "assistant", reply)
                _streamingReply.value = null
                if (settingsSnapshot.autoReadReplies || forceHindi) {
                    ttsManager.speak(reply, settingsSnapshot.isVoiceEnabled || forceHindi)
                }
            } catch (e: TimeoutCancellationException) {
                _streamingReply.value = null
                _statusBanner.value = "AI response timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ShreeJiVM", "Chat error", e)
                _streamingReply.value = null
                _statusBanner.value = e.localizedMessage ?: "Failed to generate AI response."
            } finally {
                _isChatSending.value = false
            }
        }
    }

    // ---------------- TASK ACTIONS ----------------

    fun addTask(title: String, priority: String) {
        if (Firebase.auth.currentUser == null) {
            requireAuth { addTask(title, priority) }
            return
        }
        viewModelScope.launch {
            repository.addTask(title, priority).onFailure {
                _statusBanner.value = it.localizedMessage ?: "Could not add task."
            }
        }
    }

    fun toggleTask(task: TaskItem) {
        if (Firebase.auth.currentUser == null) {
            requireAuth { toggleTask(task) }
            return
        }
        viewModelScope.launch {
            repository.toggleTaskCompleted(task.id, !task.completed)
        }
    }

    fun deleteTask(taskId: String) {
        if (Firebase.auth.currentUser == null) {
            requireAuth { deleteTask(taskId) }
            return
        }
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    // ---------------- NOTEBOOK ACTIONS ----------------

    fun saveNotebook(notebookId: String?, title: String, content: String, lastAiOutput: String, onSaved: (String) -> Unit) {
        if (Firebase.auth.currentUser == null) {
            requireAuth { saveNotebook(notebookId, title, content, lastAiOutput, onSaved) }
            return
        }
        viewModelScope.launch {
            repository.saveNotebook(notebookId, title, content, lastAiOutput)
                .onSuccess { id ->
                    _statusBanner.value = "Notebook saved"
                    onSaved(id)
                }
                .onFailure {
                    _statusBanner.value = it.localizedMessage ?: "Failed to save notebook"
                }
        }
    }

    fun deleteNotebook(notebookId: String) {
        if (Firebase.auth.currentUser == null) {
            requireAuth { deleteNotebook(notebookId) }
            return
        }
        viewModelScope.launch { repository.deleteNotebook(notebookId) }
    }

    fun askAiOnNotebook(notebookId: String?, title: String, content: String, instruction: String, onSaved: (String) -> Unit) {
        if (content.isBlank()) {
            _statusBanner.value = "Write some note content first."
            return
        }
        val user = Firebase.auth.currentUser
        if (user == null) {
            requireAuth { askAiOnNotebook(notebookId, title, content, instruction, onSaved) }
            return
        }
        val settingsSnapshot = appSettings.value
        val langOpt = findAppLanguage(settingsSnapshot.languageCode)

        viewModelScope.launch {
            _isNotebookAiLoading.value = true
            _notebookAiOutput.value = ""
            try {
                val name = resolveDisplayName(user, userProfile.value)
                val result = aiRepository.runNotebookAssistant(
                    noteTitle = title,
                    noteContent = content,
                    instruction = instruction,
                    userName = name,
                    languageName = langOpt.aiInstructionName,
                    responseStyle = settingsSnapshot.responseStyle,
                    customInstructions = settingsSnapshot.customInstructions,
                    userAboutMe = settingsSnapshot.userAboutMe,
                    adminSecrets = if (isAdmin.value) adminSecrets.value else null,
                    onChunk = { partial -> _notebookAiOutput.value = partial }
                )
                _notebookAiOutput.value = result
                repository.saveNotebook(notebookId, title, content, result).onSuccess { savedId ->
                    onSaved(savedId)
                }
                maybeTriggerInterstitialAd()
            } catch (e: TimeoutCancellationException) {
                _statusBanner.value = "Notebook AI timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusBanner.value = e.localizedMessage ?: "Notebook AI failed."
            } finally {
                _isNotebookAiLoading.value = false
            }
        }
    }

    // ---------------- AI IMAGE GENERATOR ----------------

    fun generateImage(
        context: Context,
        prompt: String,
        aspectRatioLabel: String,
        sourcePhotoUri: Uri? = null,
        sourceImageBase64: String? = null,
        backgroundPhotoUri: Uri? = null
    ) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isEmpty() || _isImageGenerating.value) return
        val user = Firebase.auth.currentUser
        if (user == null) {
            requireAuth {
                generateImage(context, cleanPrompt, aspectRatioLabel, sourcePhotoUri, sourceImageBase64, backgroundPhotoUri)
            }
            return
        }
        val cfg = globalConfig.value
        if (!cfg.imageGenEnabled) {
            _statusBanner.value = "AI Image Generation is currently disabled by Admin."
            return
        }

        val profile = userProfile.value ?: UserProfile(userId = user.uid)
        val hasUnlimited = cfg.globalUnlimitedMode || profile.unlimitedAccess
        val activePlanId = if (profile.isProActive()) profile.planId else "free"
        val limit = cfg.dailyLimitForPlan(activePlanId)
        val today = repository.todayDateStr()
        val usedToday = if (profile.lastImageDate == today) profile.imagesUsedToday.toInt() else 0

        if (!hasUnlimited && usedToday >= limit) {
            _statusBanner.value = "Daily limit reached ($usedToday/$limit images today). Upgrade to Pro for higher limits."
            return
        }

        viewModelScope.launch {
            _isImageGenerating.value = true
            try {
                val inputBitmap = when {
                    sourcePhotoUri != null -> {
                        ImageUtils.decodeUriToScaledBitmap(context, sourcePhotoUri, maxDim = 1024)
                            ?: throw IllegalStateException("Could not read selected photo. Please pick another image.")
                    }
                    !sourceImageBase64.isNullOrBlank() -> {
                        ImageUtils.decodeBase64ToBitmap(sourceImageBase64)
                    }
                    else -> null
                }
                val bgBitmap = if (backgroundPhotoUri != null) {
                    ImageUtils.decodeUriToScaledBitmap(context, backgroundPhotoUri, maxDim = 1024)
                        ?: throw IllegalStateException("Could not read selected background photo. Please pick another image.")
                } else {
                    null
                }

                val isEdit = inputBitmap != null || bgBitmap != null
                val fullPrompt = if (isEdit) {
                    cleanPrompt
                } else {
                    "$cleanPrompt (aspect ratio $aspectRatioLabel)"
                }
                val rawBitmap = aiRepository.generateImage(
                    prompt = fullPrompt,
                    adminSecrets = if (isAdmin.value) adminSecrets.value else null,
                    inputBitmap = inputBitmap,
                    backgroundBitmap = bgBitmap
                )
                val customLogoBmp = ImageUtils.decodeBase64ToBitmap(cfg.customLogoBase64)
                val watermarkedBitmap = ImageUtils.applyAppWatermark(
                    source = rawBitmap,
                    customLogoBitmap = customLogoBmp,
                    label = "Shree Ji AI"
                )
                val b64 = ImageUtils.bitmapToCompressedBase64(watermarkedBitmap)
                val savedLabel = if (isEdit) "Edited: $cleanPrompt" else cleanPrompt
                repository.recordGeneratedImage(
                    prompt = savedLabel,
                    aspectRatio = aspectRatioLabel,
                    imageBase64 = b64,
                    newUsedCount = (usedToday + 1).toLong()
                ).onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Failed to save image record."
                }
                maybeTriggerInterstitialAd()
            } catch (e: TimeoutCancellationException) {
                _statusBanner.value = "Image generation timed out after 60 seconds."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ShreeJiVM", "Image gen error", e)
                val raw = e.localizedMessage.orEmpty()
                val lower = raw.lowercase()
                _statusBanner.value = when {
                    "limit: 0" in lower || "free_tier" in lower || "billing" in lower -> {
                        "Image AI को चलाने के लिए Firebase प्रोजेक्ट पर Blaze प्लान (Billing) चालू होना ज़रूरी है, या Admin Panel -> AI Photo API में अपनी Billed Gemini / OpenAI API Key डालें।"
                    }
                    "quota" in lower || "429" in lower || "rate limit" in lower -> {
                        "Image AI की अभी की Quota लिमिट पूरी हो गई है। कृपया थोड़ी देर बाद फिर प्रयास करें।"
                    }
                    else -> raw.ifBlank { "Image generation failed." }
                }
            } finally {
                _isImageGenerating.value = false
            }
        }
    }

    fun deleteGeneratedImage(imageId: String) {
        if (Firebase.auth.currentUser == null) {
            requireAuth { deleteGeneratedImage(imageId) }
            return
        }
        viewModelScope.launch { repository.deleteGeneratedImage(imageId) }
    }

    fun saveImageToDevice(context: Context, record: GeneratedImageRecord) {
        viewModelScope.launch {
            val bmp = ImageUtils.decodeBase64ToBitmap(record.imageBase64)
            if (bmp == null) {
                _statusBanner.value = "Could not decode image."
                return@launch
            }
            val saved = ImageUtils.saveBitmapToGallery(context, bmp, record.prompt)
            _statusBanner.value = if (saved) "Saved to Pictures/ShreeJiAI" else "Failed to save image to gallery"
        }
    }

    fun shareImageToExternalApp(context: Context, record: GeneratedImageRecord) {
        viewModelScope.launch {
            val bmp = ImageUtils.decodeBase64ToBitmap(record.imageBase64)
            if (bmp == null) {
                _statusBanner.value = "Could not decode image."
                return@launch
            }
            val uri = ImageUtils.createShareableImageUri(context, bmp)
            if (uri == null) {
                _statusBanner.value = "Could not prepare image for sharing."
                return@launch
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, record.prompt)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            try {
                context.startActivity(Intent.createChooser(intent, "Send Photo to Video App / Any App"))
            } catch (_: Exception) {
                _statusBanner.value = "No app found to receive this photo."
            }
        }
    }

    // ---------------- SUBSCRIPTIONS & ADS ----------------

    fun onRazorpaySuccess(plan: SubscriptionPlan, paymentId: String) {
        val uid = Firebase.auth.currentUser?.uid ?: return
        val profile = userProfile.value ?: UserProfile(userId = uid)
        viewModelScope.launch {
            repository.activateProPlan(profile, plan, paymentId)
                .onSuccess {
                    _statusBanner.value = "Activated ${plan.name}! Ad-free experience enabled."
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Subscription activation failed."
                }
        }
    }

    private fun triggerImmediateInterstitialAd() {
        val cfg = globalConfig.value
        val isProOrUnlimited = cfg.globalUnlimitedMode || userProfile.value?.isProActive() == true
        if (!cfg.adsEnabled || isProOrUnlimited || cfg.adInterstitialCode.isBlank()) return
        val now = System.currentTimeMillis()
        if (now - lastEventAdMs < 1500L) return
        lastEventAdMs = now
        viewModelScope.launch {
            prefs.markInterstitialAdShown()
        }
        _showInterstitialAd.value = true
    }

    private fun maybeTriggerInterstitialAd() {
        val cfg = globalConfig.value
        val isProOrUnlimited = cfg.globalUnlimitedMode || userProfile.value?.isProActive() == true
        if (!cfg.adsEnabled || isProOrUnlimited || cfg.adInterstitialCode.isBlank()) return
        viewModelScope.launch {
            if (prefs.shouldShowInterstitialAd()) {
                prefs.markInterstitialAdShown()
                lastEventAdMs = System.currentTimeMillis()
                _showInterstitialAd.value = true
            }
        }
    }

    fun dismissInterstitialAd() {
        _showInterstitialAd.value = false
    }

    // ---------------- PRIVATE ADMIN ACTIONS ----------------

    fun uploadCustomLogoFromUri(context: Context, uri: Uri, currentConfig: AppGlobalConfig) {
        if (!isAdmin.value) return
        viewModelScope.launch {
            val b64 = ImageUtils.compressUriToBase64(context, uri)
            if (b64 == null) {
                _statusBanner.value = "Could not process selected image."
                return@launch
            }
            repository.saveGlobalConfig(currentConfig.copy(customLogoBase64 = b64))
                .onSuccess { _statusBanner.value = "Custom logo updated across Shree Ji AI!" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to upload logo." }
        }
    }

    fun resetCustomLogo(currentConfig: AppGlobalConfig) {
        if (!isAdmin.value) return
        viewModelScope.launch {
            repository.saveGlobalConfig(currentConfig.copy(customLogoBase64 = ""))
                .onSuccess { _statusBanner.value = "Logo reset to default Shree Ji AI emblem." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to reset logo." }
        }
    }

    fun uploadChatBackground(context: Context, uri: Uri, currentConfig: AppGlobalConfig) {
        if (!isAdmin.value) return
        viewModelScope.launch {
            val b64 = ImageUtils.compressChatBackgroundUriToBase64(context, uri)
            if (b64 == null) {
                _statusBanner.value = "Could not process selected background image."
                return@launch
            }
            repository.saveGlobalConfig(
                currentConfig.copy(
                    chatBackgroundBase64 = b64,
                    chatBackgroundType = "image"
                )
            )
                .onSuccess { _statusBanner.value = "Chat screen photo background updated for all users!" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to update chat background." }
        }
    }

    fun uploadAdminChatBackgroundVideo(context: Context, uri: Uri, currentConfig: AppGlobalConfig) {
        if (!isAdmin.value) return
        viewModelScope.launch {
            val path = ImageUtils.copyUriToInternalFile(
                context = context,
                uri = uri,
                fileName = "admin_chat_bg_video_${System.currentTimeMillis()}.mp4",
                maxBytes = 55L * 1024L * 1024L
            )
            if (path == null) {
                _statusBanner.value = "Selected video is too large (max 55 MB) or unreadable."
                return@launch
            }
            prefs.setAdminLocalChatBgVideoPath(path)
            repository.saveGlobalConfig(currentConfig.copy(chatBackgroundType = "video"))
                .onSuccess { _statusBanner.value = "Animated Video background activated! Tip: Also paste an MP4 URL so other users stream it." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to activate video background." }
        }
    }

    fun setAdminChatBackgroundPreset(type: String, currentConfig: AppGlobalConfig) {
        if (!isAdmin.value) return
        val animTitle = com.example.ui.components.BUILT_IN_CHAT_ANIMATIONS
            .firstOrNull { it.id == type }?.title
            ?: currentConfig.customAnimationsList().firstOrNull { it.id == type }?.name
            ?: "Custom Animation"
        val isActiveAnim = type != "none" && type != "image" && type != "video"
        val nowMs = System.currentTimeMillis()
        val updated = if (isActiveAnim) {
            currentConfig.copy(
                chatBackgroundType = type,
                newAnimationBannerText = "✨ New Animation Live: $animTitle!",
                newAnimationVersion = nowMs
            )
        } else {
            currentConfig.copy(chatBackgroundType = type)
        }
        viewModelScope.launch {
            repository.saveGlobalConfig(updated)
                .onSuccess {
                    _statusBanner.value = if (isActiveAnim) {
                        "\"$animTitle\" activated & sent live to all users!"
                    } else {
                        "Chat background style updated across Shree Ji AI!"
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to update chat background style." }
        }
    }

    fun addAdminCustomAnimation(anim: CustomChatAnimation, currentConfig: AppGlobalConfig) {
        if (!isAdmin.value) return
        val cleanName = anim.name.trim().take(40)
        if (cleanName.isBlank()) {
            _statusBanner.value = "Please enter an animation name."
            return
        }
        val existing = currentConfig.customAnimationsList()
        val safeId = anim.id.ifBlank { "custom_${System.currentTimeMillis()}" }
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .take(40)
        val newEntry = anim.copy(id = safeId, name = cleanName)
        val updatedList = (existing.filterNot { it.id == safeId } + newEntry).takeLast(20)
        val updatedConfig = currentConfig.copy(
            customAnimationsJson = serializeCustomAnimations(updatedList),
            chatBackgroundType = newEntry.id,
            newAnimationBannerText = "✨ New Animation Live: ${newEntry.name}!",
            newAnimationVersion = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.saveGlobalConfig(updatedConfig)
                .onSuccess {
                    _statusBanner.value = "Added \"${newEntry.name}\" & pushed live to all users!"
                }
                .onFailure {
                    _statusBanner.value = it.localizedMessage ?: "Failed to save custom animation."
                }
        }
    }

    fun deleteAdminCustomAnimation(animId: String, currentConfig: AppGlobalConfig) {
        if (!isAdmin.value) return
        val updatedList = currentConfig.customAnimationsList().filterNot { it.id == animId }
        val nextBgType = if (currentConfig.chatBackgroundType == animId) "animated_tech" else currentConfig.chatBackgroundType
        val updatedConfig = currentConfig.copy(
            customAnimationsJson = serializeCustomAnimations(updatedList),
            chatBackgroundType = nextBgType
        )
        viewModelScope.launch {
            repository.saveGlobalConfig(updatedConfig)
                .onSuccess { _statusBanner.value = "Custom animation removed." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to remove animation." }
        }
    }

    fun clearChatBackground(currentConfig: AppGlobalConfig) {
        if (!isAdmin.value) return
        viewModelScope.launch {
            prefs.setAdminLocalChatBgVideoPath("")
            repository.saveGlobalConfig(
                currentConfig.copy(
                    chatBackgroundBase64 = "",
                    chatBackgroundVideoUrl = "",
                    chatBackgroundType = "none"
                )
            )
                .onSuccess { _statusBanner.value = "Chat screen background removed." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to remove chat background." }
        }
    }

    fun toggleGlobalUnlimitedMode(enabled: Boolean, currentConfig: AppGlobalConfig) {
        if (!isAdmin.value) return
        viewModelScope.launch {
            repository.saveGlobalConfig(currentConfig.copy(globalUnlimitedMode = enabled))
                .onSuccess {
                    _statusBanner.value = if (enabled) {
                        "Global Unlimited Mode ACTIVATED! Everyone can use Shree Ji AI without limits or ads."
                    } else {
                        "Global Unlimited Mode turned OFF."
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to update Global Unlimited Mode." }
        }
    }

    fun adminToggleUserUnlimited(targetUid: String, unlimited: Boolean) {
        if (!isAdmin.value) return
        viewModelScope.launch {
            repository.adminSetUserUnlimited(targetUid, unlimited)
                .onSuccess {
                    _statusBanner.value = if (unlimited) {
                        "Unlimited Access granted to user!"
                    } else {
                        "Unlimited Access removed for user."
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to update Unlimited Access." }
        }
    }

    fun uploadTrendingPhoto(slotIndex: Int, context: Context, uri: Uri, currentConfig: AppGlobalConfig) {
        if (!isAdmin.value) return
        viewModelScope.launch {
            val b64 = ImageUtils.compressShowcaseUriToBase64(context, uri)
            if (b64 == null) {
                _statusBanner.value = "Could not process selected photo."
                return@launch
            }
            val caption = when (slotIndex) {
                1 -> currentConfig.trendingTitle1
                2 -> currentConfig.trendingTitle2
                3 -> currentConfig.trendingTitle3
                else -> currentConfig.trendingTitle4
            }.trim()
            val broadcastMsg = if (caption.isNotBlank()) {
                "🔥 नई Trending Photo ($caption)! इसे अपनी फोटो पर यूज़ करके देखो — कैसी बनी है?"
            } else {
                "🔥 नई Trending Photo आ गई है! इसे अपनी फोटो पर यूज़ करके देखो — कैसी अच्छी बनी है!"
            }
            val nowMs = System.currentTimeMillis()
            val updated = when (slotIndex) {
                1 -> currentConfig.copy(trendingPhoto1 = b64)
                2 -> currentConfig.copy(trendingPhoto2 = b64)
                3 -> currentConfig.copy(trendingPhoto3 = b64)
                else -> currentConfig.copy(trendingPhoto4 = b64)
            }.copy(
                trendingAnnouncementText = broadcastMsg,
                trendingAnnouncementVersion = nowMs
            )
            repository.saveGlobalConfig(updated)
                .onSuccess {
                    _statusBanner.value = "Trending Photo #$slotIndex uploaded & notification sent to all users!"
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to upload trending photo." }
        }
    }

    fun sendCustomTrendingBroadcast(message: String, currentConfig: AppGlobalConfig) {
        if (!isAdmin.value) return
        val cleanMsg = message.trim().ifBlank {
            "🔥 नई Trending Photo आ गई है! इसे अपनी फोटो पर यूज़ करके देखो — कैसी अच्छी बनी है!"
        }
        viewModelScope.launch {
            val updated = currentConfig.copy(
                trendingAnnouncementText = cleanMsg.take(490),
                trendingAnnouncementVersion = System.currentTimeMillis()
            )
            repository.saveGlobalConfig(updated)
                .onSuccess { _statusBanner.value = "Trending Photo message sent to all users!" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to send message." }
        }
    }

    fun markTrendingAnnouncementSeen() {
        val version = globalConfig.value.trendingAnnouncementVersion
        if (version > 0L) {
            viewModelScope.launch { prefs.markTrendingAnnouncementSeen(version) }
        }
    }

    fun markNewAnimationSeen() {
        val version = globalConfig.value.newAnimationVersion
        if (version > 0L) {
            viewModelScope.launch { prefs.markNewAnimationSeen(version) }
        }
    }

    fun clearTrendingPhoto(slotIndex: Int, currentConfig: AppGlobalConfig) {
        if (!isAdmin.value) return
        viewModelScope.launch {
            val updated = when (slotIndex) {
                1 -> currentConfig.copy(trendingPhoto1 = "", trendingTitle1 = "")
                2 -> currentConfig.copy(trendingPhoto2 = "", trendingTitle2 = "")
                3 -> currentConfig.copy(trendingPhoto3 = "", trendingTitle3 = "")
                else -> currentConfig.copy(trendingPhoto4 = "", trendingTitle4 = "")
            }
            repository.saveGlobalConfig(updated)
                .onSuccess { _statusBanner.value = "Trending Photo Box $slotIndex cleared." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to clear slot." }
        }
    }

    fun saveAdminConfiguration(config: AppGlobalConfig, secrets: AdminSecretsConfig) {
        if (!isAdmin.value) return
        viewModelScope.launch {
            val r1 = repository.saveGlobalConfig(config)
            val r2 = repository.saveAdminSecrets(secrets)
            if (r1.isSuccess && r2.isSuccess) {
                _statusBanner.value = "All Admin settings saved successfully."
            } else {
                _statusBanner.value = r1.exceptionOrNull()?.localizedMessage
                    ?: r2.exceptionOrNull()?.localizedMessage
                    ?: "Failed to save some admin settings."
            }
        }
    }

    fun adminAssignPlan(targetUid: String, planId: String) {
        if (!isAdmin.value) return
        val days = when (planId) {
            "pro_7" -> 7
            "pro_15" -> 15
            "pro_30" -> 30
            else -> 0
        }
        viewModelScope.launch {
            repository.adminAssignUserPlan(targetUid, planId, days)
                .onSuccess { _statusBanner.value = "Updated user plan to $planId" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to update user plan." }
        }
    }

    fun inspectUserHistory(profile: UserProfile) {
        if (!isAdmin.value) return
        viewModelScope.launch {
            repository.fetchUserHistoryForAdmin(profile)
                .onSuccess { _inspectedUserHistory.value = it }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to load user history." }
        }
    }

    fun closeUserHistoryInspector() {
        _inspectedUserHistory.value = null
    }

    // ---------------- EXTERNAL APP & ASSISTANT CONNECTOR ----------------

    fun consumePendingChatPrompt() {
        _pendingChatPrompt.value = null
    }

    fun consumePendingImagePrompt() {
        _pendingImagePrompt.value = null
    }

    fun consumePendingEditPhotoUri() {
        _pendingEditPhotoUri.value = null
    }

    fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val action = intent.action ?: return
        if (action == Intent.ACTION_VIEW) {
            val uri = intent.data ?: return
            if (!uri.scheme.equals("shreejiai", ignoreCase = true)) return
            val host = uri.host?.lowercase().orEmpty()
            val prompt = uri.getQueryParameter("prompt")?.trim()?.take(800).orEmpty()
            val title = uri.getQueryParameter("title")?.trim()?.take(200).orEmpty()
            val autoSend = uri.getQueryParameter("autosend") == "true"

            when (host) {
                "image", "edit", "photo" -> {
                    _selectedTab.value = MainTab.IMAGES
                    if (prompt.isNotBlank()) {
                        _pendingImagePrompt.value = prompt
                        _statusBanner.value = "Connected App loaded photo prompt!"
                    }
                }
                "tasks", "task" -> {
                    _selectedTab.value = MainTab.TASKS
                    val taskText = title.ifBlank { prompt }
                    if (taskText.isNotBlank()) {
                        addTask(taskText, "Normal")
                    }
                }
                "notebook", "note" -> {
                    _selectedTab.value = MainTab.NOTEBOOK
                }
                else -> {
                    _selectedTab.value = MainTab.CHAT
                    if (prompt.isNotBlank()) {
                        if (autoSend && Firebase.auth.currentUser != null) {
                            sendChatMessage(prompt)
                        } else {
                            _pendingChatPrompt.value = prompt
                        }
                    }
                }
            }
        } else if (action == Intent.ACTION_SEND) {
            val mime = intent.type.orEmpty()
            if (mime.startsWith("image/")) {
                val streamUri = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
                if (streamUri != null) {
                    _pendingEditPhotoUri.value = streamUri
                    _selectedTab.value = MainTab.IMAGES
                    _statusBanner.value = "Photo received from external app! Write anything to edit or change background."
                }
            } else if (mime == "text/plain") {
                val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim()?.take(800).orEmpty()
                if (sharedText.isNotBlank()) {
                    _selectedTab.value = MainTab.CHAT
                    _pendingChatPrompt.value = sharedText
                }
            }
        }
    }

    fun testExternalBridgeConnection(secrets: AdminSecretsConfig) {
        if (!isAdmin.value) return
        viewModelScope.launch {
            _statusBanner.value = "Testing connection to ${secrets.externalBridgeName.ifBlank { "External App / Assistant" }}..."
            val payload = org.json.JSONObject()
                .put("message", "Hello from Shree Ji AI! App Connector Bridge is active.")
                .put("deepLinkChat", "shreejiai://chat?prompt=Hello")
                .put("deepLinkImage", "shreejiai://image?prompt=Helicopter+behind+me")
            val result = ExternalBridgeHelper.sendBridgeEvent(
                webhookUrl = secrets.externalWebhookUrl,
                authToken = secrets.externalBridgeToken,
                targetAppName = secrets.externalBridgeName,
                eventType = "shreejiai_test_ping",
                data = payload
            )
            result.onSuccess { msg ->
                _statusBanner.value = msg
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "External connection test failed."
            }
        }
    }

    fun testAdminChatAi(secrets: AdminSecretsConfig) {
        if (!isAdmin.value) return
        viewModelScope.launch {
            _statusBanner.value = "Testing connected Chat AI..."
            val result = aiRepository.testChatProvider(secrets)
            result.onSuccess { reply ->
                _statusBanner.value = "AI Connected ✓ Reply: ${reply.take(120)}"
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to connect to selected AI."
            }
        }
    }

    companion object {
        fun provideFactory(
            db: FirebaseFirestore,
            prefs: PreferencesManager,
            ttsManager: TtsManager
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ShreeJiViewModel(
                    repository = ShreeJiRepository(db),
                    aiRepository = AiRepository(),
                    prefs = prefs,
                    ttsManager = ttsManager
                )
            }
        }
    }
}
