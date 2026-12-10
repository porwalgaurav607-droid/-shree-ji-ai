package com.example

import com.example.data.AdminSecretsConfig
import com.example.data.AppGlobalConfig
import com.example.data.PreferencesManager
import com.example.data.UserAppSettings
import com.example.data.UserProfile
import com.example.data.findAppLanguage
import com.example.data.getLocalizedStrings
import com.example.data.isSecretAdminOpenCommand
import com.example.data.normalizePhoneNumber
import com.example.ui.components.AGGRESSIVE_ANIMATION_IDS
import com.example.ui.components.AGGRESSIVE_CHAT_ANIMATIONS
import com.example.ui.components.BUILT_IN_CHAT_ANIMATIONS
import com.example.util.AdminSecurityHelper
import com.example.util.NetworkUrlValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun normalizePhoneNumber_formatsIndianAndInternationalNumbers() {
        assertEquals("+919876543210", normalizePhoneNumber("9876543210"))
        assertEquals("+919876543210", normalizePhoneNumber(" +91 98765-43210 "))
        assertEquals("+14155552671", normalizePhoneNumber("+1 (415) 555-2671"))
        assertEquals("", normalizePhoneNumber("   "))
    }

    @Test
    fun userProfile_planStatusAndExpiryWorkCorrectly() {
        val now = 1_700_000_000_000L
        val freeUser = UserProfile(userId = "u1", planId = "free", planExpiresAtMillis = 0L)
        assertFalse(freeUser.isProActive(now))
        assertEquals("Free Tier", freeUser.planDisplayName())

        val proUser = UserProfile(userId = "u2", planId = "pro_30", planExpiresAtMillis = now + 5 * 86_400_000L)
        assertTrue(proUser.isProActive(now))
        assertEquals(5, proUser.remainingDays(now))
        assertEquals("Pro 30 Days", proUser.planDisplayName())

        val expiredPro = UserProfile(userId = "u3", planId = "pro_7", planExpiresAtMillis = now - 1000L)
        assertFalse(expiredPro.isProActive(now))

        val vipUser = UserProfile(userId = "u4", unlimitedAccess = true)
        assertTrue(vipUser.isProActive(now))
        assertEquals("Unlimited VIP", vipUser.planDisplayName())
    }

    @Test
    fun appGlobalConfig_trendingSlotsAndLimits() {
        val defaultCfg = AppGlobalConfig()
        assertEquals(3L, defaultCfg.freeDailyLimit)
        assertEquals(3, defaultCfg.dailyLimitForPlan("free"))
        assertEquals("", defaultCfg.trendingAnnouncementText)
        assertEquals(0L, defaultCfg.trendingAnnouncementVersion)
        assertEquals("", defaultCfg.newAnimationBannerText)
        assertEquals(0L, defaultCfg.newAnimationVersion)

        val cfg = AppGlobalConfig(
            freeDailyLimit = 3L,
            pro7DailyLimit = 10L,
            pro15DailyLimit = 14L,
            pro30DailyLimit = 20L,
            trendingTitle1 = "Diwali Art"
        )
        assertEquals(4, cfg.trendingSlots().size)
        assertEquals("Diwali Art", cfg.trendingSlots().first().title)
        assertEquals(3, cfg.dailyLimitForPlan("free"))
        assertEquals(10, cfg.dailyLimitForPlan("pro_7"))
        assertEquals(14, cfg.dailyLimitForPlan("pro_15"))
        assertEquals(20, cfg.dailyLimitForPlan("pro_30"))
    }

    @Test
    fun localization_returnsValidStringsForHindiHinglishAndEnglish() {
        assertEquals("hi", findAppLanguage("hi").code)
        val hi = getLocalizedStrings("hi", "Gaurav")
        assertTrue(hi.welcomeTitle.contains("Gaurav"))
        assertEquals("चैट", hi.chatTab)

        val en = getLocalizedStrings("en", null)
        assertEquals("Welcome to Shree Ji AI", en.welcomeTitle)
    }

    @Test
    fun userProfile_twoDayExpiryReminderDetection() {
        val now = 1_700_000_000_000L
        val oneDayLeft = UserProfile(userId = "u5", planId = "pro_7", planExpiresAtMillis = now + 86_400_000L)
        assertTrue(oneDayLeft.isExpiringWithinDays(2, now))
        assertFalse(oneDayLeft.isPlanExpiredRecently(now))

        val twoDaysLeft = UserProfile(userId = "u6", planId = "pro_15", planExpiresAtMillis = now + 2 * 86_400_000L)
        assertTrue(twoDaysLeft.isExpiringWithinDays(2, now))

        val fiveDaysLeft = UserProfile(userId = "u7", planId = "pro_30", planExpiresAtMillis = now + 5 * 86_400_000L)
        assertFalse(fiveDaysLeft.isExpiringWithinDays(2, now))

        val vipExpiringDate = UserProfile(userId = "u8", planId = "pro_7", unlimitedAccess = true, planExpiresAtMillis = now + 1000L)
        assertFalse(vipExpiringDate.isExpiringWithinDays(2, now))

        val justExpired = UserProfile(userId = "u9", planId = "pro_7", planExpiresAtMillis = now - 5000L)
        assertFalse(justExpired.isExpiringWithinDays(2, now))
        assertTrue(justExpired.isPlanExpiredRecently(now))
    }

    @Test
    fun appGlobalConfig_backgroundAndAdminEmailDefaults() {
        val cfg = AppGlobalConfig(
            chatBackgroundType = "animated_aurora",
            companySupportGmail = "support@shreejiai.com",
            secondaryAdminEmail = "owner2@gmail.com"
        )
        assertEquals("animated_aurora", cfg.chatBackgroundType)
        assertEquals("support@shreejiai.com", cfg.companySupportGmail)
        assertEquals("owner2@gmail.com", cfg.secondaryAdminEmail)
    }

    @Test
    fun guestTrial_allowsThreeMessagesByDefault() {
        assertEquals(3, PreferencesManager.GUEST_FREE_CHAT_LIMIT)
        assertEquals(0, UserAppSettings().guestChatsUsed)
    }

    @Test
    fun adminSecurityHelper_hashesAndVerifiesMasterPassword() {
        val hash1 = AdminSecurityHelper.hashPassword("Gaurav@2026")
        val hash2 = AdminSecurityHelper.hashPassword("Gaurav@2026")
        assertTrue(hash1 != hash2) // distinct random salts
        assertTrue(AdminSecurityHelper.verifyPassword("Gaurav@2026", hash1))
        assertTrue(AdminSecurityHelper.verifyPassword("Gaurav@2026", hash2))
        assertFalse(AdminSecurityHelper.verifyPassword("WrongPass", hash1))
        assertFalse(AdminSecurityHelper.verifyPassword("", ""))
    }

    @Test
    fun secretAdminOpenCommand_matchesAuthorizedAdminPhrasesOnly() {
        assertTrue(isSecretAdminOpenCommand("open admin panel"))
        assertTrue(isSecretAdminOpenCommand("  Admin Kholo "))
        assertTrue(isSecretAdminOpenCommand("एडमिन पैनल खोलो"))
        assertTrue(isSecretAdminOpenCommand("#admin"))
        assertTrue(isSecretAdminOpenCommand("Shree Ji open admin"))

        assertFalse(isSecretAdminOpenCommand(""))
        assertFalse(isSecretAdminOpenCommand("What is an admin panel?"))
        assertFalse(isSecretAdminOpenCommand("Explain admin role in Hindi"))
        assertFalse(isSecretAdminOpenCommand("How do I write a poem today?"))
    }

    @Test
    fun builtInAnimations_hasFortySixUniquePresetsIncludingTenAggressive() {
        assertEquals(10, AGGRESSIVE_CHAT_ANIMATIONS.size)
        assertEquals(10, AGGRESSIVE_ANIMATION_IDS.size)
        assertEquals(46, BUILT_IN_CHAT_ANIMATIONS.size)
        assertEquals(BUILT_IN_CHAT_ANIMATIONS.size, BUILT_IN_CHAT_ANIMATIONS.map { it.id }.toSet().size)
        val builtInIds = BUILT_IN_CHAT_ANIMATIONS.map { it.id }.toSet()
        assertTrue(builtInIds.containsAll(AGGRESSIVE_ANIMATION_IDS))
        assertTrue(BUILT_IN_CHAT_ANIMATIONS.any { it.id == "animated_mech_gears" })
        assertTrue(BUILT_IN_CHAT_ANIMATIONS.any { it.id == "animated_piston_engine" })
        assertTrue(BUILT_IN_CHAT_ANIMATIONS.any { it.id == "animated_rgb_esport" })
        assertTrue(BUILT_IN_CHAT_ANIMATIONS.any { it.id == "animated_fps_crosshair" })
        assertTrue(BUILT_IN_CHAT_ANIMATIONS.any { it.id == "animated_nitro_racing" })
    }

    @Test
    fun networkUrlValidator_validatesHttpsAndRejectsUnsafeUrls() {
        val valid = NetworkUrlValidator.validateHttpsUrlSyntax("https://example.com/v1/chat")
        assertTrue(valid.isSuccess)
        assertEquals("https://example.com/v1/chat", valid.getOrNull())

        assertTrue(NetworkUrlValidator.validateHttpsUrlSyntax("").isFailure)
        assertTrue(NetworkUrlValidator.validateHttpsUrlSyntax("http://example.com/hook").isFailure)
        assertTrue(NetworkUrlValidator.validateHttpsUrlSyntax("https://localhost/hook").isFailure)
        assertTrue(NetworkUrlValidator.validateHttpsUrlSyntax("https://api.myservice.local/hook").isFailure)
        assertTrue(NetworkUrlValidator.validateHttpsUrlSyntax("https://127.0.0.1/hook").isFailure)
        assertTrue(NetworkUrlValidator.validateHttpsUrlSyntax("https://192.168.1.5/hook").isFailure)
        assertTrue(NetworkUrlValidator.validateHttpsUrlSyntax("https://10.0.0.1/hook").isFailure)
        assertTrue(NetworkUrlValidator.validateHttpsUrlSyntax("https://169.254.169.254/latest").isFailure)
    }

    @Test
    fun customAppNickname_appliesToConfigAndLocalizedStrings() {
        val cfg = AppGlobalConfig(customAppNickname = "Ankush AI")
        assertEquals("Ankush AI", cfg.customAppNickname)

        val en = getLocalizedStrings("en", "Rohan", cfg.customAppNickname)
        assertTrue(en.welcomeTitle.contains("Ankush AI"))
        assertTrue(en.messageHint.contains("Ankush AI"))

        val hi = getLocalizedStrings("hi", "Gaurav", cfg.customAppNickname)
        assertTrue(hi.welcomeTitle.contains("Ankush AI"))
        assertTrue(hi.messageHint.contains("Ankush AI"))

        val secrets = AdminSecretsConfig(chatProvider = "custom_assistant", chatBaseUrl = "https://my-ai.example.com/chat")
        assertEquals("custom_assistant", secrets.chatProvider)
    }
}
