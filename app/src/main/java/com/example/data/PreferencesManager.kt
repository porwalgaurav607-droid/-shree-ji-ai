package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "shree_ji_prefs")

data class UserAppSettings(
    val isDarkTheme: Boolean = true,
    val themePreset: String = "admin_default",
    val isVoiceEnabled: Boolean = true,
    val useNaturalAiVoice: Boolean = true,
    val selectedVoiceId: String = "natural_kore",
    val autoReadReplies: Boolean = false,
    val languageCode: String = "en",
    val voiceSpeed: Float = 1.0f,
    val voicePitch: Float = 1.0f,
    val responseStyle: String = "Balanced",
    val userNickname: String = "",
    val userAboutMe: String = "",
    val customInstructions: String = "",
    val useMemoryContext: Boolean = true,
    val saveChatHistory: Boolean = true,
    val hapticFeedback: Boolean = true,
    val chatFontScale: Float = 1.0f,
    val compactChatDensity: Boolean = false,
    val autoScrollStreaming: Boolean = true,
    val showPromptSuggestions: Boolean = true,
    val planExpiryReminderEnabled: Boolean = true,
    val showChatBackground: Boolean = true,
    val personalChatBgMode: String = "admin_default",
    val localChatBgVideoPath: String = "",
    val localChatBgImagePath: String = "",
    val adminLocalChatBgVideoPath: String = "",
    val guestChatsUsed: Int = 0,
    val adminPasswordHash: String = "",
    val adminFingerprintEnabled: Boolean = false,
    val lastSeenTrendingVersion: Long = 0L,
    val lastSeenAnimationVersion: Long = 0L
)

class PreferencesManager(private val context: Context) {
    companion object {
        private val DARK_THEME_KEY = booleanPreferencesKey("dark_theme")
        private val THEME_PRESET_KEY = stringPreferencesKey("theme_preset")
        private val VOICE_ENABLED_KEY = booleanPreferencesKey("voice_enabled")
        private val USE_NATURAL_AI_VOICE_KEY = booleanPreferencesKey("use_natural_ai_voice")
        private val SELECTED_VOICE_ID_KEY = stringPreferencesKey("selected_voice_id")
        private val AUTO_READ_REPLIES_KEY = booleanPreferencesKey("auto_read_replies")
        private val LANGUAGE_CODE_KEY = stringPreferencesKey("language_code")
        private val VOICE_SPEED_KEY = floatPreferencesKey("voice_speed")
        private val VOICE_PITCH_KEY = floatPreferencesKey("voice_pitch")
        private val RESPONSE_STYLE_KEY = stringPreferencesKey("response_style")
        private val USER_NICKNAME_KEY = stringPreferencesKey("user_nickname")
        private val USER_ABOUT_ME_KEY = stringPreferencesKey("user_about_me")
        private val CUSTOM_INSTRUCTIONS_KEY = stringPreferencesKey("custom_instructions")
        private val USE_MEMORY_CONTEXT_KEY = booleanPreferencesKey("use_memory_context")
        private val SAVE_CHAT_HISTORY_KEY = booleanPreferencesKey("save_chat_history")
        private val HAPTIC_FEEDBACK_KEY = booleanPreferencesKey("haptic_feedback")
        private val CHAT_FONT_SCALE_KEY = floatPreferencesKey("chat_font_scale")
        private val COMPACT_CHAT_DENSITY_KEY = booleanPreferencesKey("compact_chat_density")
        private val AUTO_SCROLL_STREAMING_KEY = booleanPreferencesKey("auto_scroll_streaming")
        private val SHOW_PROMPT_SUGGESTIONS_KEY = booleanPreferencesKey("show_prompt_suggestions")
        private val PLAN_EXPIRY_REMINDER_ENABLED_KEY = booleanPreferencesKey("plan_expiry_reminder_enabled")
        private val SHOW_CHAT_BACKGROUND_KEY = booleanPreferencesKey("show_chat_background")
        private val PERSONAL_CHAT_BG_MODE_KEY = stringPreferencesKey("personal_chat_bg_mode")
        private val LOCAL_CHAT_BG_VIDEO_PATH_KEY = stringPreferencesKey("local_chat_bg_video_path")
        private val LOCAL_CHAT_BG_IMAGE_PATH_KEY = stringPreferencesKey("local_chat_bg_image_path")
        private val ADMIN_LOCAL_CHAT_BG_VIDEO_PATH_KEY = stringPreferencesKey("admin_local_chat_bg_video_path")
        private val LAST_EXPIRY_REMINDER_DAY_KEY = stringPreferencesKey("last_expiry_reminder_day")
        private val LAST_INTERSTITIAL_MS_KEY = longPreferencesKey("last_interstitial_ms")
        private val GUEST_CHATS_USED_KEY = intPreferencesKey("guest_chats_used")
        private val ADMIN_PASSWORD_HASH_KEY = stringPreferencesKey("admin_password_hash")
        private val ADMIN_FINGERPRINT_ENABLED_KEY = booleanPreferencesKey("admin_fingerprint_enabled")
        private val ADMIN_LOCK_TESTING_RESET_V1 = booleanPreferencesKey("admin_lock_testing_reset_v1")
        private val NATURAL_VOICE_DEFAULT_V1 = booleanPreferencesKey("natural_voice_default_v1")
        private val LAST_SEEN_TRENDING_VERSION_KEY = longPreferencesKey("last_seen_trending_version")
        private val LAST_SEEN_ANIMATION_VERSION_KEY = longPreferencesKey("last_seen_animation_version")
        const val INTERSTITIAL_COOLDOWN_MS = 10 * 60 * 1000L // 10 minutes
        const val GUEST_FREE_CHAT_LIMIT = 3
    }

    val isDarkTheme: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[DARK_THEME_KEY] ?: true
    }

    val isVoiceEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[VOICE_ENABLED_KEY] ?: true
    }

    val appSettings: Flow<UserAppSettings> = context.dataStore.data.map { prefs ->
        UserAppSettings(
            isDarkTheme = prefs[DARK_THEME_KEY] ?: true,
            themePreset = prefs[THEME_PRESET_KEY] ?: "admin_default",
            isVoiceEnabled = prefs[VOICE_ENABLED_KEY] ?: true,
            useNaturalAiVoice = prefs[USE_NATURAL_AI_VOICE_KEY] ?: true,
            selectedVoiceId = prefs[SELECTED_VOICE_ID_KEY] ?: "natural_kore",
            autoReadReplies = prefs[AUTO_READ_REPLIES_KEY] ?: false,
            languageCode = prefs[LANGUAGE_CODE_KEY] ?: "en",
            voiceSpeed = prefs[VOICE_SPEED_KEY] ?: 1.0f,
            voicePitch = prefs[VOICE_PITCH_KEY] ?: 1.0f,
            responseStyle = prefs[RESPONSE_STYLE_KEY] ?: "Balanced",
            userNickname = prefs[USER_NICKNAME_KEY] ?: "",
            userAboutMe = prefs[USER_ABOUT_ME_KEY] ?: "",
            customInstructions = prefs[CUSTOM_INSTRUCTIONS_KEY] ?: "",
            useMemoryContext = prefs[USE_MEMORY_CONTEXT_KEY] ?: true,
            saveChatHistory = prefs[SAVE_CHAT_HISTORY_KEY] ?: true,
            hapticFeedback = prefs[HAPTIC_FEEDBACK_KEY] ?: true,
            chatFontScale = prefs[CHAT_FONT_SCALE_KEY] ?: 1.0f,
            compactChatDensity = prefs[COMPACT_CHAT_DENSITY_KEY] ?: false,
            autoScrollStreaming = prefs[AUTO_SCROLL_STREAMING_KEY] ?: true,
            showPromptSuggestions = prefs[SHOW_PROMPT_SUGGESTIONS_KEY] ?: true,
            planExpiryReminderEnabled = prefs[PLAN_EXPIRY_REMINDER_ENABLED_KEY] ?: true,
            showChatBackground = prefs[SHOW_CHAT_BACKGROUND_KEY] ?: true,
            personalChatBgMode = prefs[PERSONAL_CHAT_BG_MODE_KEY] ?: "admin_default",
            localChatBgVideoPath = prefs[LOCAL_CHAT_BG_VIDEO_PATH_KEY] ?: "",
            localChatBgImagePath = prefs[LOCAL_CHAT_BG_IMAGE_PATH_KEY] ?: "",
            adminLocalChatBgVideoPath = prefs[ADMIN_LOCAL_CHAT_BG_VIDEO_PATH_KEY] ?: "",
            guestChatsUsed = prefs[GUEST_CHATS_USED_KEY] ?: 0,
            adminPasswordHash = prefs[ADMIN_PASSWORD_HASH_KEY] ?: "",
            adminFingerprintEnabled = prefs[ADMIN_FINGERPRINT_ENABLED_KEY] ?: false,
            lastSeenTrendingVersion = prefs[LAST_SEEN_TRENDING_VERSION_KEY] ?: 0L,
            lastSeenAnimationVersion = prefs[LAST_SEEN_ANIMATION_VERSION_KEY] ?: 0L
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[DARK_THEME_KEY] = enabled }
    }

    suspend fun setThemePreset(preset: String) {
        context.dataStore.edit { it[THEME_PRESET_KEY] = preset }
    }

    suspend fun setVoiceEnabled(enabled: Boolean) {
        context.dataStore.edit { it[VOICE_ENABLED_KEY] = enabled }
    }

    suspend fun setUseNaturalAiVoice(enabled: Boolean) {
        context.dataStore.edit { it[USE_NATURAL_AI_VOICE_KEY] = enabled }
    }

    suspend fun setSelectedVoiceId(voiceId: String) {
        context.dataStore.edit { it[SELECTED_VOICE_ID_KEY] = voiceId }
    }

    suspend fun setAutoReadReplies(enabled: Boolean) {
        context.dataStore.edit { it[AUTO_READ_REPLIES_KEY] = enabled }
    }

    suspend fun setLanguageCode(code: String) {
        context.dataStore.edit { it[LANGUAGE_CODE_KEY] = code }
    }

    suspend fun setVoiceSpeed(speed: Float) {
        context.dataStore.edit { it[VOICE_SPEED_KEY] = speed.coerceIn(0.6f, 1.8f) }
    }

    suspend fun setVoicePitch(pitch: Float) {
        context.dataStore.edit { it[VOICE_PITCH_KEY] = pitch.coerceIn(0.6f, 1.6f) }
    }

    suspend fun setResponseStyle(style: String) {
        context.dataStore.edit { it[RESPONSE_STYLE_KEY] = style }
    }

    suspend fun setUserNickname(name: String) {
        context.dataStore.edit { it[USER_NICKNAME_KEY] = name.trim().take(60) }
    }

    suspend fun setUserAboutMe(aboutMe: String) {
        context.dataStore.edit { it[USER_ABOUT_ME_KEY] = aboutMe.trim().take(600) }
    }

    suspend fun setCustomInstructions(instructions: String) {
        context.dataStore.edit { it[CUSTOM_INSTRUCTIONS_KEY] = instructions.take(1500) }
    }

    suspend fun setUseMemoryContext(enabled: Boolean) {
        context.dataStore.edit { it[USE_MEMORY_CONTEXT_KEY] = enabled }
    }

    suspend fun setSaveChatHistory(enabled: Boolean) {
        context.dataStore.edit { it[SAVE_CHAT_HISTORY_KEY] = enabled }
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        context.dataStore.edit { it[HAPTIC_FEEDBACK_KEY] = enabled }
    }

    suspend fun setChatFontScale(scale: Float) {
        context.dataStore.edit { it[CHAT_FONT_SCALE_KEY] = scale.coerceIn(0.85f, 1.25f) }
    }

    suspend fun setCompactChatDensity(enabled: Boolean) {
        context.dataStore.edit { it[COMPACT_CHAT_DENSITY_KEY] = enabled }
    }

    suspend fun setAutoScrollStreaming(enabled: Boolean) {
        context.dataStore.edit { it[AUTO_SCROLL_STREAMING_KEY] = enabled }
    }

    suspend fun setShowPromptSuggestions(enabled: Boolean) {
        context.dataStore.edit { it[SHOW_PROMPT_SUGGESTIONS_KEY] = enabled }
    }

    suspend fun setPlanExpiryReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PLAN_EXPIRY_REMINDER_ENABLED_KEY] = enabled }
    }

    suspend fun setShowChatBackground(enabled: Boolean) {
        context.dataStore.edit { it[SHOW_CHAT_BACKGROUND_KEY] = enabled }
    }

    suspend fun setPersonalChatBgMode(mode: String) {
        context.dataStore.edit { it[PERSONAL_CHAT_BG_MODE_KEY] = mode }
    }

    suspend fun setLocalChatBgVideoPath(path: String) {
        context.dataStore.edit { it[LOCAL_CHAT_BG_VIDEO_PATH_KEY] = path }
    }

    suspend fun setLocalChatBgImagePath(path: String) {
        context.dataStore.edit { it[LOCAL_CHAT_BG_IMAGE_PATH_KEY] = path }
    }

    suspend fun setAdminLocalChatBgVideoPath(path: String) {
        context.dataStore.edit { it[ADMIN_LOCAL_CHAT_BG_VIDEO_PATH_KEY] = path }
    }

    suspend fun shouldShowExpiryReminderToday(todayDate: String): Boolean {
        val last = context.dataStore.data.map { it[LAST_EXPIRY_REMINDER_DAY_KEY] ?: "" }.first()
        return last != todayDate
    }

    suspend fun markExpiryReminderShown(todayDate: String) {
        context.dataStore.edit { it[LAST_EXPIRY_REMINDER_DAY_KEY] = todayDate }
    }

    suspend fun shouldShowInterstitialAd(): Boolean {
        val lastShown = context.dataStore.data.map { it[LAST_INTERSTITIAL_MS_KEY] ?: 0L }.first()
        return System.currentTimeMillis() - lastShown >= INTERSTITIAL_COOLDOWN_MS
    }

    suspend fun shouldShowPeriodicTimerAd(sessionStartMs: Long): Boolean {
        val lastShown = context.dataStore.data.map { it[LAST_INTERSTITIAL_MS_KEY] ?: 0L }.first()
        val referenceMs = maxOf(sessionStartMs, lastShown)
        return System.currentTimeMillis() - referenceMs >= INTERSTITIAL_COOLDOWN_MS
    }

    suspend fun markInterstitialAdShown() {
        context.dataStore.edit { it[LAST_INTERSTITIAL_MS_KEY] = System.currentTimeMillis() }
    }

    suspend fun incrementGuestChatsUsed(): Int {
        var updated = 0
        context.dataStore.edit { prefs ->
            val current = prefs[GUEST_CHATS_USED_KEY] ?: 0
            updated = (current + 1).coerceAtMost(GUEST_FREE_CHAT_LIMIT)
            prefs[GUEST_CHATS_USED_KEY] = updated
        }
        return updated
    }

    suspend fun setAdminPasswordHash(hash: String) {
        context.dataStore.edit { it[ADMIN_PASSWORD_HASH_KEY] = hash }
    }

    suspend fun setAdminFingerprintEnabled(enabled: Boolean) {
        context.dataStore.edit { it[ADMIN_FINGERPRINT_ENABLED_KEY] = enabled }
    }

    suspend fun clearAllAdminLock() {
        context.dataStore.edit {
            it[ADMIN_PASSWORD_HASH_KEY] = ""
            it[ADMIN_FINGERPRINT_ENABLED_KEY] = false
        }
    }

    suspend fun markTrendingAnnouncementSeen(version: Long) {
        context.dataStore.edit { prefs ->
            val current = prefs[LAST_SEEN_TRENDING_VERSION_KEY] ?: 0L
            if (version > current) prefs[LAST_SEEN_TRENDING_VERSION_KEY] = version
        }
    }

    suspend fun markNewAnimationSeen(version: Long) {
        context.dataStore.edit { prefs ->
            val current = prefs[LAST_SEEN_ANIMATION_VERSION_KEY] ?: 0L
            if (version > current) prefs[LAST_SEEN_ANIMATION_VERSION_KEY] = version
        }
    }

    suspend fun clearAdminLockForTestingOnce() {
        context.dataStore.edit { prefs ->
            if (prefs[ADMIN_LOCK_TESTING_RESET_V1] != true) {
                prefs[ADMIN_PASSWORD_HASH_KEY] = ""
                prefs[ADMIN_FINGERPRINT_ENABLED_KEY] = false
                prefs[ADMIN_LOCK_TESTING_RESET_V1] = true
            }
            if (prefs[NATURAL_VOICE_DEFAULT_V1] != true) {
                prefs[USE_NATURAL_AI_VOICE_KEY] = true
                val curVoice = prefs[SELECTED_VOICE_ID_KEY].orEmpty()
                if (!curVoice.startsWith("natural_")) {
                    prefs[SELECTED_VOICE_ID_KEY] = "natural_kore"
                }
                prefs[NATURAL_VOICE_DEFAULT_V1] = true
            }
        }
    }
}
