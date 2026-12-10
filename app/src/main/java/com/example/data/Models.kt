package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.ceil

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val planId: String = "free",
    val unlimitedAccess: Boolean = false,
    val planExpiresAtMillis: Long = 0L,
    val imagesUsedToday: Long = 0L,
    val lastImageDate: String = "",
    val lastPaymentId: String = "",
    val lastPaymentAmountInr: Long = 0L,
    val chatsCount: Long = 0L,
    val tasksCount: Long = 0L,
    val notebooksCount: Long = 0L,
    val imagesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun isProActive(nowMillis: Long = System.currentTimeMillis()): Boolean {
        return unlimitedAccess || (planId != "free" && planExpiresAtMillis > nowMillis)
    }

    fun remainingDays(nowMillis: Long = System.currentTimeMillis()): Int {
        if (unlimitedAccess) return 999
        if (!isProActive(nowMillis)) return 0
        val diff = planExpiresAtMillis - nowMillis
        return ceil(diff / 86_400_000.0).toInt().coerceAtLeast(1)
    }

    fun isExpiringWithinDays(days: Int = 2, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (unlimitedAccess || planId == "free" || planExpiresAtMillis <= nowMillis) return false
        val diff = planExpiresAtMillis - nowMillis
        return diff <= days * 86_400_000L
    }

    fun isPlanExpiredRecently(nowMillis: Long = System.currentTimeMillis()): Boolean {
        return !unlimitedAccess && planId != "free" && planExpiresAtMillis in 1..nowMillis
    }

    fun planDisplayName(): String = when {
        unlimitedAccess -> "Unlimited VIP"
        planId == "pro_7" -> "Pro 7 Days"
        planId == "pro_15" -> "Pro 15 Days"
        planId == "pro_30" -> "Pro 30 Days"
        else -> "Free Tier"
    }
}

@Keep
@IgnoreExtraProperties
data class ChatThread(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "New Conversation",
    val modeHint: String = "",
    val lastMessagePreview: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user",
    val content: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TaskItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val priority: String = "Normal",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotebookEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val lastAiOutput: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GeneratedImageRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val prompt: String = "",
    val aspectRatio: String = "1:1",
    val imageBase64: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TrendingPhotoSlot(
    val index: Int,
    val imageBase64: String,
    val title: String
)

@Keep
@IgnoreExtraProperties
data class AppGlobalConfig(
    @DocumentId val id: String = "",
    val customLogoBase64: String = "",
    val chatBackgroundBase64: String = "",
    val chatBackgroundType: String = "animated_tech",
    val chatBackgroundVideoUrl: String = "",
    val companySupportGmail: String = "",
    val secondaryAdminEmail: String = "",
    val globalUnlimitedMode: Boolean = false,
    val trendingPhoto1: String = "",
    val trendingPhoto2: String = "",
    val trendingPhoto3: String = "",
    val trendingPhoto4: String = "",
    val trendingTitle1: String = "",
    val trendingTitle2: String = "",
    val trendingTitle3: String = "",
    val trendingTitle4: String = "",
    val festivalBannerText: String = "",
    val customSpokenGreeting: String = "",
    val appThemePreset: String = "obsidian_tech",
    val adsEnabled: Boolean = true,
    val imageGenEnabled: Boolean = true,
    val adBannerCode: String = "",
    val adInterstitialCode: String = "",
    val razorpayKeyId: String = "",
    val razorpayMerchantName: String = "Shree Ji AI",
    val freeDailyLimit: Long = 3L,
    val pro7PriceInr: Long = 99L,
    val pro7DailyLimit: Long = 10L,
    val pro15PriceInr: Long = 179L,
    val pro15DailyLimit: Long = 14L,
    val pro30PriceInr: Long = 299L,
    val pro30DailyLimit: Long = 20L,
    val customAnimationsJson: String = "[]",
    val trendingAnnouncementText: String = "",
    val trendingAnnouncementVersion: Long = 0L,
    val newAnimationBannerText: String = "",
    val newAnimationVersion: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun customAnimationsList(): List<CustomChatAnimation> = parseCustomAnimations(customAnimationsJson)

    fun trendingSlots(): List<TrendingPhotoSlot> = listOf(
        TrendingPhotoSlot(1, trendingPhoto1, trendingTitle1),
        TrendingPhotoSlot(2, trendingPhoto2, trendingTitle2),
        TrendingPhotoSlot(3, trendingPhoto3, trendingTitle3),
        TrendingPhotoSlot(4, trendingPhoto4, trendingTitle4)
    )

    fun dailyLimitForPlan(planId: String): Int = when (planId) {
        "pro_7" -> pro7DailyLimit.toInt()
        "pro_15" -> pro15DailyLimit.toInt()
        "pro_30" -> pro30DailyLimit.toInt()
        else -> freeDailyLimit.toInt()
    }

    fun plansList(): List<SubscriptionPlan> = listOf(
        SubscriptionPlan(
            id = "free",
            name = "Free",
            priceInr = 0,
            days = 0,
            dailyImageLimit = freeDailyLimit.toInt(),
            adFree = false,
            unlimitedChat = false
        ),
        SubscriptionPlan(
            id = "pro_7",
            name = "Pro 7 Days",
            priceInr = pro7PriceInr.toInt(),
            days = 7,
            dailyImageLimit = pro7DailyLimit.toInt(),
            adFree = true,
            unlimitedChat = false
        ),
        SubscriptionPlan(
            id = "pro_15",
            name = "Pro 15 Days",
            priceInr = pro15PriceInr.toInt(),
            days = 15,
            dailyImageLimit = pro15DailyLimit.toInt(),
            adFree = true,
            unlimitedChat = false
        ),
        SubscriptionPlan(
            id = "pro_30",
            name = "Pro 30 Days",
            priceInr = pro30PriceInr.toInt(),
            days = 30,
            dailyImageLimit = pro30DailyLimit.toInt(),
            adFree = true,
            unlimitedChat = true
        )
    )
}

@Keep
@IgnoreExtraProperties
data class AdminSecretsConfig(
    @DocumentId val id: String = "",
    val chatProvider: String = "firebase_ai",
    val chatApiKey: String = "",
    val chatModel: String = "gemini-4-hydrogen",
    val chatBaseUrl: String = "https://api.openai.com/v1",
    val imageProvider: String = "firebase_ai",
    val imageApiKey: String = "",
    val imageModel: String = "gemini-nano-banana-2.1",
    val voiceProvider: String = "firebase_ai",
    val voiceApiKey: String = "",
    val voiceModel: String = "gemini-3.1-flash-tts-preview",
    val razorpayKeySecret: String = "",
    val bankAccountHolder: String = "",
    val bankName: String = "",
    val bankAccountNumber: String = "",
    val bankIfsc: String = "",
    val businessUpiId: String = "",
    val externalBridgeEnabled: Boolean = false,
    val externalBridgeName: String = "",
    val externalWebhookUrl: String = "",
    val externalBridgeToken: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class SubscriptionPlan(
    val id: String,
    val name: String,
    val priceInr: Int,
    val days: Int,
    val dailyImageLimit: Int,
    val adFree: Boolean,
    val unlimitedChat: Boolean
)

data class UserHistoryDetail(
    val profile: UserProfile,
    val chats: List<ChatThread>,
    val tasks: List<TaskItem>,
    val notebooks: List<NotebookEntry>
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
data class CustomChatAnimation(
    val id: String = "",
    val name: String = "",
    val baseStyle: String = "animated_quantum",
    val primaryHex: String = "#38BDF8",
    val secondaryHex: String = "#6366F1",
    val speedMultiplier: Float = 1.0f
)

fun parseCustomAnimations(json: String): List<CustomChatAnimation> {
    if (json.isBlank() || json == "[]") return emptyList()
    return try {
        val arr = JSONArray(json)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                val name = obj.optString("name").trim()
                if (id.isBlank() || name.isBlank()) continue
                add(
                    CustomChatAnimation(
                        id = id,
                        name = name,
                        baseStyle = obj.optString("baseStyle", "animated_quantum"),
                        primaryHex = obj.optString("primaryHex", "#38BDF8"),
                        secondaryHex = obj.optString("secondaryHex", "#6366F1"),
                        speedMultiplier = obj.optDouble("speedMultiplier", 1.0).toFloat().coerceIn(0.5f, 1.8f)
                    )
                )
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}

fun serializeCustomAnimations(list: List<CustomChatAnimation>): String {
    val arr = JSONArray()
    list.take(24).forEach { item ->
        arr.put(
            JSONObject().apply {
                put("id", item.id)
                put("name", item.name.take(40))
                put("baseStyle", item.baseStyle)
                put("primaryHex", item.primaryHex)
                put("secondaryHex", item.secondaryHex)
                put("speedMultiplier", item.speedMultiplier.toDouble())
            }
        )
    }
    return arr.toString()
}
