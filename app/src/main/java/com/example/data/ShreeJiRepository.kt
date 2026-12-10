package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ShreeJiRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    @Volatile
    private var cachedSecondaryAdminEmail: String = ""

    private fun isOwnerAdminAuthorized(): Boolean {
        return isVerifiedOwnerAdmin(auth.currentUser, cachedSecondaryAdminEmail)
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google or Phone Number to continue.")
    }

    fun todayDateStr(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    suspend fun ensureUserProfileAndNormalize(firebaseUser: FirebaseUser): Result<UserProfile> {
        val uid = firebaseUser.uid
        val docPath = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val today = todayDateStr()
            val now = System.currentTimeMillis()

            if (!snap.exists()) {
                val fallbackName = firebaseUser.displayName?.takeIf { it.isNotBlank() }
                    ?: firebaseUser.phoneNumber?.takeIf { it.isNotBlank() }
                    ?: firebaseUser.email?.substringBefore("@")
                    ?: "User"
                val payload = mapOf(
                    "userId" to uid,
                    "email" to (firebaseUser.email ?: ""),
                    "phoneNumber" to (firebaseUser.phoneNumber ?: ""),
                    "displayName" to fallbackName,
                    "photoUrl" to (firebaseUser.photoUrl?.toString() ?: ""),
                    "planId" to "free",
                    "unlimitedAccess" to false,
                    "planExpiresAtMillis" to 0L,
                    "imagesUsedToday" to 0L,
                    "lastImageDate" to today,
                    "lastPaymentId" to "",
                    "lastPaymentAmountInr" to 0L,
                    "chatsCount" to 0L,
                    "tasksCount" to 0L,
                    "notebooksCount" to 0L,
                    "imagesCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                val created = docRef.get().await()
                    .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserProfile(
                        userId = uid,
                        email = firebaseUser.email ?: "",
                        phoneNumber = firebaseUser.phoneNumber ?: "",
                        displayName = fallbackName
                    )
                Result.success(created)
            } else {
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserProfile(userId = uid)
                val updates = mutableMapOf<String, Any>()

                val latestEmail = firebaseUser.email?.takeIf { it.isNotBlank() } ?: existing.email
                val latestPhone = firebaseUser.phoneNumber?.takeIf { it.isNotBlank() } ?: existing.phoneNumber
                val latestName = firebaseUser.displayName?.takeIf { it.isNotBlank() }
                    ?: existing.displayName.takeIf { it.isNotBlank() }
                    ?: latestPhone.takeIf { it.isNotBlank() }
                    ?: "User"
                val latestPhoto = firebaseUser.photoUrl?.toString() ?: existing.photoUrl
                if (latestEmail != existing.email) updates["email"] = latestEmail
                if (latestPhone != existing.phoneNumber) updates["phoneNumber"] = latestPhone
                if (latestName != existing.displayName) updates["displayName"] = latestName
                if (latestPhoto != existing.photoUrl) updates["photoUrl"] = latestPhoto

                // Automatic expiry back to Free tier
                if (existing.planId != "free" && existing.planExpiresAtMillis in 1..now) {
                    updates["planId"] = "free"
                    updates["planExpiresAtMillis"] = 0L
                }
                // Reset daily image quota on new day
                if (existing.lastImageDate != today) {
                    updates["lastImageDate"] = today
                    updates["imagesUsedToday"] = 0L
                }
                if (updates.isNotEmpty()) {
                    updates["updatedAt"] = FieldValue.serverTimestamp()
                    docRef.update(updates).await()
                    val refreshed = docRef.get().await()
                        .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: existing
                    Result.success(refreshed)
                } else {
                    Result.success(existing)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateUserDisplayName(displayName: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val clean = displayName.trim().take(115)
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to clean,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeGlobalConfig(): Flow<AppGlobalConfig> = flow {
        val path = "appConfig/global"
        emitAll(
            db.collection("appConfig").document("global")
                .snapshots()
                .map { snap ->
                    val cfg = snap.toObject(AppGlobalConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: AppGlobalConfig()
                    cachedSecondaryAdminEmail = cfg.secondaryAdminEmail.trim()
                    cfg
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeAdminSecrets(): Flow<AdminSecretsConfig> = flow {
        val path = "adminSecrets/config"
        emitAll(
            db.collection("adminSecrets").document("config")
                .snapshots()
                .map { snap ->
                    snap.toObject(AdminSecretsConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: AdminSecretsConfig()
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (isOwnerAdminAuthorized()) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    // ---------------- CHATS ----------------

    fun observeChats(userId: String): Flow<List<ChatThread>> = flow {
        val path = "users/$userId/chats"
        emitAll(
            db.collection("users").document(userId).collection("chats")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(ChatThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeChatMessages(userId: String, chatId: String): Flow<List<ChatMessage>> = flow {
        val path = "users/$userId/chats/$chatId/messages"
        emitAll(
            db.collection("users").document(userId).collection("chats").document(chatId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun createChatThread(title: String, modeHint: String = "", initialAssistantMessage: String? = null): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/chats"
        return try {
            val uid = requireUserId()
            val chatRef = db.collection("users").document(uid).collection("chats").document()
            docPath = chatRef.path
            val safeTitle = title.trim().ifBlank { "New Conversation" }.take(150)
            val preview = initialAssistantMessage?.take(300) ?: ""
            chatRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to safeTitle,
                    "modeHint" to modeHint.take(550),
                    "lastMessagePreview" to preview,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (!initialAssistantMessage.isNullOrBlank()) {
                chatRef.collection("messages").document().set(
                    mapOf(
                        "userId" to uid,
                        "role" to "assistant",
                        "content" to initialAssistantMessage.take(31000),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            try {
                db.collection("users").document(uid).update(
                    mapOf("chatsCount" to FieldValue.increment(1), "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Non-fatal if user profile doc is still finalizing after first sign-in
            }
            Result.success(chatRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun appendChatMessage(chatId: String, role: String, content: String, newTitleIfFirst: String? = null): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/chats/$chatId/messages"
        return try {
            val uid = requireUserId()
            require(chatId.isNotBlank())
            val chatRef = db.collection("users").document(uid).collection("chats").document(chatId)
            val msgRef = chatRef.collection("messages").document()
            docPath = msgRef.path
            msgRef.set(
                mapOf(
                    "userId" to uid,
                    "role" to role,
                    "content" to content.take(31500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val chatUpdate = mutableMapOf<String, Any>(
                "lastMessagePreview" to content.take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!newTitleIfFirst.isNullOrBlank()) {
                chatUpdate["title"] = newTitleIfFirst.take(150)
            }
            chatRef.update(chatUpdate).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteChatThread(chatId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/chats/$chatId"
        return try {
            val uid = requireUserId()
            val chatRef = db.collection("users").document(uid).collection("chats").document(chatId)
            docPath = chatRef.path
            chatRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearAllChats(): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/chats"
        return try {
            val uid = requireUserId()
            val snap = db.collection("users").document(uid).collection("chats").get().await()
            for (doc in snap.documents) {
                docPath = doc.reference.path
                doc.reference.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearAllGeneratedImages(): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/generatedImages"
        return try {
            val uid = requireUserId()
            val snap = db.collection("users").document(uid).collection("generatedImages").get().await()
            for (doc in snap.documents) {
                docPath = doc.reference.path
                doc.reference.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ---------------- TASKS ----------------

    fun observeTasks(userId: String): Flow<List<TaskItem>> = flow {
        val path = "users/$userId/tasks"
        emitAll(
            db.collection("users").document(userId).collection("tasks")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(TaskItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun addTask(title: String, priority: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/tasks"
        return try {
            val uid = requireUserId()
            val clean = title.trim()
            require(clean.isNotEmpty()) { "Task title cannot be empty" }
            val safePriority = if (priority in listOf("Low", "Normal", "High")) priority else "Normal"
            val docRef = db.collection("users").document(uid).collection("tasks").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to clean.take(290),
                    "priority" to safePriority,
                    "completed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            try {
                db.collection("users").document(uid).update(
                    mapOf("tasksCount" to FieldValue.increment(1), "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleTaskCompleted(taskId: String, completed: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/tasks/$taskId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("tasks").document(taskId)
            docPath = docRef.path
            docRef.update(mapOf("completed" to completed, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/tasks/$taskId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("tasks").document(taskId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ---------------- SHREE JI NOTEBOOK ----------------

    fun observeNotebooks(userId: String): Flow<List<NotebookEntry>> = flow {
        val path = "users/$userId/notebooks"
        emitAll(
            db.collection("users").document(userId).collection("notebooks")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(NotebookEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveNotebook(notebookId: String?, title: String, content: String, lastAiOutput: String): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/notebooks"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().ifBlank { "Untitled Note" }.take(155)
            val safeContent = content.take(49500)
            val safeAi = lastAiOutput.take(31500)
            val colRef = db.collection("users").document(uid).collection("notebooks")
            if (notebookId.isNullOrBlank()) {
                val docRef = colRef.document()
                docPath = docRef.path
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to cleanTitle,
                        "content" to safeContent,
                        "lastAiOutput" to safeAi,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                try {
                    db.collection("users").document(uid).update(
                        mapOf("notebooksCount" to FieldValue.increment(1), "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                }
                Result.success(docRef.id)
            } else {
                val docRef = colRef.document(notebookId)
                docPath = docRef.path
                docRef.update(
                    mapOf(
                        "title" to cleanTitle,
                        "content" to safeContent,
                        "lastAiOutput" to safeAi,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(notebookId)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNotebook(notebookId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/notebooks/$notebookId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("notebooks").document(notebookId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ---------------- AI IMAGE GENERATOR ----------------

    fun observeGeneratedImages(userId: String): Flow<List<GeneratedImageRecord>> = flow {
        val path = "users/$userId/generatedImages"
        emitAll(
            db.collection("users").document(userId).collection("generatedImages")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(GeneratedImageRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun recordGeneratedImage(prompt: String, aspectRatio: String, imageBase64: String, newUsedCount: Long): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/generatedImages"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("generatedImages").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "prompt" to prompt.trim().take(980),
                    "aspectRatio" to aspectRatio.take(20),
                    "imageBase64" to imageBase64.take(440000),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            try {
                db.collection("users").document(uid).update(
                    mapOf(
                        "imagesUsedToday" to newUsedCount,
                        "lastImageDate" to todayDateStr(),
                        "imagesCount" to FieldValue.increment(1),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteGeneratedImage(imageId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/generatedImages/$imageId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("generatedImages").document(imageId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ---------------- SUBSCRIPTIONS & RAZORPAY ----------------

    suspend fun activateProPlan(
        userProfile: UserProfile,
        plan: SubscriptionPlan,
        paymentId: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val now = System.currentTimeMillis()
            val baseTime = if (userProfile.isProActive(now)) userProfile.planExpiresAtMillis else now
            val newExpiry = baseTime + plan.days * 86_400_000L
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "planId" to plan.id,
                    "planExpiresAtMillis" to newExpiry,
                    "lastPaymentId" to paymentId.take(120),
                    "lastPaymentAmountInr" to plan.priceInr.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // ---------------- OWNER-ONLY ADMIN OPERATIONS ----------------

    fun observeAllUsersForAdmin(): Flow<List<UserProfile>> = flow {
        val path = "users"
        emitAll(
            db.collection("users")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (isOwnerAdminAuthorized()) handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveGlobalConfig(config: AppGlobalConfig): Result<Unit> {
        val docPath = "appConfig/global"
        return try {
            check(isOwnerAdminAuthorized()) { "Owner admin access required." }
            val validPresets = setOf(
                "obsidian_tech", "cyber_matrix", "royal_saffron",
                "violet_aurora", "crimson_pro", "emerald_carbon"
            )
            val validBgTypes = setOf("none", "image", "video")
            val safePreset = if (config.appThemePreset in validPresets) config.appThemePreset else "obsidian_tech"
            val isBuiltInAnim = config.chatBackgroundType.matches(Regex("^animated_[a-zA-Z0-9_]{1,40}$"))
            val isCustomAnim = config.chatBackgroundType.matches(Regex("^custom_[a-zA-Z0-9_\\-]{1,40}$"))
            val safeBgType = if (config.chatBackgroundType in validBgTypes || isBuiltInAnim || isCustomAnim) {
                config.chatBackgroundType
            } else {
                if (config.chatBackgroundBase64.isNotBlank()) "image" else "none"
            }
            val payload = mapOf(
                "customLogoBase64" to config.customLogoBase64.take(395000),
                "chatBackgroundBase64" to config.chatBackgroundBase64.take(195000),
                "chatBackgroundType" to safeBgType,
                "chatBackgroundVideoUrl" to config.chatBackgroundVideoUrl.trim().take(990),
                "companySupportGmail" to config.companySupportGmail.trim().take(190),
                "secondaryAdminEmail" to config.secondaryAdminEmail.trim().take(190),
                "globalUnlimitedMode" to config.globalUnlimitedMode,
                "trendingPhoto1" to config.trendingPhoto1.take(175000),
                "trendingPhoto2" to config.trendingPhoto2.take(175000),
                "trendingPhoto3" to config.trendingPhoto3.take(175000),
                "trendingPhoto4" to config.trendingPhoto4.take(175000),
                "trendingTitle1" to config.trendingTitle1.trim().take(115),
                "trendingTitle2" to config.trendingTitle2.trim().take(115),
                "trendingTitle3" to config.trendingTitle3.trim().take(115),
                "trendingTitle4" to config.trendingTitle4.trim().take(115),
                "festivalBannerText" to config.festivalBannerText.trim().take(490),
                "customSpokenGreeting" to config.customSpokenGreeting.trim().take(490),
                "customAppNickname" to config.customAppNickname.trim().take(60),
                "appThemePreset" to safePreset,
                "adsEnabled" to config.adsEnabled,
                "imageGenEnabled" to config.imageGenEnabled,
                "adBannerCode" to config.adBannerCode.take(19500),
                "adInterstitialCode" to config.adInterstitialCode.take(19500),
                "razorpayKeyId" to config.razorpayKeyId.trim().take(190),
                "razorpayMerchantName" to config.razorpayMerchantName.trim().ifBlank { "Shree Ji AI" }.take(115),
                "freeDailyLimit" to config.freeDailyLimit.coerceIn(0L, 1000L),
                "pro7PriceInr" to config.pro7PriceInr.coerceIn(1L, 100000L),
                "pro7DailyLimit" to config.pro7DailyLimit.coerceIn(0L, 1000L),
                "pro15PriceInr" to config.pro15PriceInr.coerceIn(1L, 100000L),
                "pro15DailyLimit" to config.pro15DailyLimit.coerceIn(0L, 1000L),
                "pro30PriceInr" to config.pro30PriceInr.coerceIn(1L, 100000L),
                "pro30DailyLimit" to config.pro30DailyLimit.coerceIn(0L, 1000L),
                "customAnimationsJson" to config.customAnimationsJson.take(15500),
                "trendingAnnouncementText" to config.trendingAnnouncementText.trim().take(490),
                "trendingAnnouncementVersion" to config.trendingAnnouncementVersion.coerceAtLeast(0L),
                "newAnimationBannerText" to config.newAnimationBannerText.trim().take(290),
                "newAnimationVersion" to config.newAnimationVersion.coerceAtLeast(0L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("appConfig").document("global").set(payload).await()
            cachedSecondaryAdminEmail = config.secondaryAdminEmail.trim()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveAdminSecrets(secrets: AdminSecretsConfig): Result<Unit> {
        val docPath = "adminSecrets/config"
        return try {
            check(isOwnerAdminAuthorized()) { "Owner admin access required." }
            val validVoiceProviders = setOf("firebase_ai", "gemini_rest", "openai", "elevenlabs")
            val validChatProviders = setOf("firebase_ai", "openai", "gemini_rest", "custom_assistant")
            val payload = mapOf(
                "chatProvider" to if (secrets.chatProvider in validChatProviders) secrets.chatProvider else "firebase_ai",
                "chatApiKey" to secrets.chatApiKey.trim().take(490),
                "chatModel" to secrets.chatModel.trim().ifBlank { "gemini-4-hydrogen" }.take(115),
                "chatBaseUrl" to secrets.chatBaseUrl.trim().ifBlank { "https://api.openai.com/v1" }.take(490),
                "imageProvider" to if (secrets.imageProvider in listOf("firebase_ai", "openai", "gemini_rest")) secrets.imageProvider else "firebase_ai",
                "imageApiKey" to secrets.imageApiKey.trim().take(490),
                "imageModel" to secrets.imageModel.trim().ifBlank { "gemini-nano-banana-2.1" }.take(115),
                "voiceProvider" to if (secrets.voiceProvider in validVoiceProviders) secrets.voiceProvider else "firebase_ai",
                "voiceApiKey" to secrets.voiceApiKey.trim().take(490),
                "voiceModel" to secrets.voiceModel.trim().ifBlank { "gemini-3.1-flash-tts-preview" }.take(150),
                "razorpayKeySecret" to secrets.razorpayKeySecret.trim().take(490),
                "bankAccountHolder" to secrets.bankAccountHolder.trim().take(145),
                "bankName" to secrets.bankName.trim().take(145),
                "bankAccountNumber" to secrets.bankAccountNumber.trim().take(55),
                "bankIfsc" to secrets.bankIfsc.trim().uppercase().take(28),
                "businessUpiId" to secrets.businessUpiId.trim().take(115),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("adminSecrets").document("config").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminAssignUserPlan(targetUid: String, planId: String, days: Int): Result<Unit> {
        val docPath = "users/$targetUid"
        return try {
            check(isOwnerAdminAuthorized()) { "Owner admin access required." }
            val expiry = if (planId == "free" || days <= 0) 0L else System.currentTimeMillis() + days * 86_400_000L
            db.collection("users").document(targetUid).update(
                mapOf(
                    "planId" to planId,
                    "planExpiresAtMillis" to expiry,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminSetUserUnlimited(targetUid: String, unlimited: Boolean): Result<Unit> {
        val docPath = "users/$targetUid"
        return try {
            check(isOwnerAdminAuthorized()) { "Owner admin access required." }
            db.collection("users").document(targetUid).update(
                mapOf(
                    "unlimitedAccess" to unlimited,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchUserHistoryForAdmin(profile: UserProfile): Result<UserHistoryDetail> {
        val uid = profile.userId
        val path = "users/$uid"
        return try {
            check(isOwnerAdminAuthorized()) { "Owner admin access required." }
            val chats = db.collection("users").document(uid).collection("chats")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(20).get().await()
                .toObjects(ChatThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val tasks = db.collection("users").document(uid).collection("tasks")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30).get().await()
                .toObjects(TaskItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val notebooks = db.collection("users").document(uid).collection("notebooks")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(20).get().await()
                .toObjects(NotebookEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(UserHistoryDetail(profile, chats, tasks, notebooks))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }
}
