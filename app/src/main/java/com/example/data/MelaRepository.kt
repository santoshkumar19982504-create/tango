package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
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

class MelaRepository(private val db: FirebaseFirestore) {
    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun currentDayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun safeHandle(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String? = null,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        val exceptionToLog = firestoreError ?: error
        if (expectedUid == null || auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    // --- User Profile ---

    suspend fun ensureUserProfileExists(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val firebaseUser = auth.currentUser
                val rawName = (firebaseUser?.displayName ?: "Mela Star").trim().take(60)
                val safeName = rawName.ifBlank { "Mela Star" }
                val handleBase = safeName.lowercase(Locale.US)
                    .replace(Regex("[^a-z0-9]"), "")
                    .take(18)
                    .ifBlank { "melastar" }
                val handle = "@${handleBase}_${uid.take(4).lowercase(Locale.US)}"
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    put("handle", handle.take(40))
                    put("bio", "Music, PK battles, and late-night chai chats on Mela Live.")
                    put("city", "Mumbai")
                    put("language", "Hindi")
                    firebaseUser?.photoUrl?.toString()?.takeIf { it.isNotBlank() && it.length <= 500 }?.let {
                        put("photoUrl", it)
                    }
                    put("coins", 1000L)
                    put("diamonds", 0L)
                    put("fanLevel", 1L)
                    put("totalGifted", 0L)
                    put("followingCount", 0L)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                val batch = db.batch()
                batch.set(docRef, payload)
                val welcomeTx = docRef.collection("transactions").document()
                batch.set(
                    welcomeTx,
                    mapOf(
                        "txType" to "WELCOME_BONUS",
                        "title" to "Welcome to Mela Live Bonus",
                        "coinsAmount" to 1000L,
                        "direction" to "CREDIT",
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    safeHandle(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    suspend fun updateProfile(
        displayName: String,
        bio: String,
        city: String,
        language: String,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val cleanName = displayName.trim().take(60)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty" }
            val cleanBio = bio.trim().take(200)
            val cleanCity = city.trim().ifBlank { "Mumbai" }.take(40)
            val cleanLang = language.trim().ifBlank { "Hindi" }.take(30)
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "bio" to cleanBio,
                    "city" to cleanCity,
                    "language" to cleanLang,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Follows ---

    fun observeFollows(uid: String): Flow<List<FollowRecord>> = flow {
        val path = "users/$uid/follows"
        emitAll(
            db.collection("users").document(uid).collection("follows")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FollowRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    safeHandle(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun toggleFollow(
        creatorId: String,
        creatorName: String,
        creatorCity: String,
        creatorCategory: String,
        creatorAvatarKey: String,
        currentlyFollowing: Boolean,
    ): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeCreatorId = creatorId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val followPath = "users/$uid/follows/$safeCreatorId"
        return try {
            val userRef = db.collection("users").document(uid)
            val followRef = userRef.collection("follows").document(safeCreatorId)
            val batch = db.batch()
            if (currentlyFollowing) {
                batch.delete(followRef)
                batch.update(
                    userRef,
                    mapOf(
                        "followingCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            } else {
                batch.set(
                    followRef,
                    mapOf(
                        "creatorId" to safeCreatorId,
                        "creatorName" to creatorName.trim().take(60).ifBlank { "Creator" },
                        "creatorCity" to creatorCity.trim().take(40).ifBlank { "Mumbai" },
                        "creatorCategory" to creatorCategory.trim().take(40).ifBlank { "Live" },
                        "creatorAvatarKey" to creatorAvatarKey.trim().take(40).ifBlank { "bollywood" },
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
                batch.update(
                    userRef,
                    mapOf(
                        "followingCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(!currentlyFollowing)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, followPath)
            Result.failure(e)
        }
    }

    // --- Wallet & Transactions ---

    fun observeTransactions(uid: String): Flow<List<CoinTransaction>> = flow {
        val path = "users/$uid/transactions"
        emitAll(
            db.collection("users").document(uid).collection("transactions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CoinTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    safeHandle(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun claimDailyBonus(currentProfile: UserProfile): Result<Long> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val today = currentDayKey()
        if (currentProfile.lastDailyClaimDay == today) {
            return Result.failure(IllegalStateException("Daily bonus already claimed today"))
        }
        val bonus = 200L
        val path = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val txRef = userRef.collection("transactions").document()
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to FieldValue.increment(bonus),
                    "lastDailyClaimDay" to today,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.set(
                txRef,
                mapOf(
                    "txType" to "DAILY_BONUS",
                    "title" to "Daily Check-In Bonus",
                    "coinsAmount" to bonus,
                    "direction" to "CREDIT",
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(bonus)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun rechargeDemoPack(pack: CoinPack): Result<Long> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val totalCoins = (pack.coins + pack.bonusCoins).toLong()
        val path = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val txRef = userRef.collection("transactions").document()
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to FieldValue.increment(totalCoins),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.set(
                txRef,
                mapOf(
                    "txType" to "RECHARGE",
                    "title" to "Demo Pack (₹${pack.priceInr} • ${pack.coins}+${pack.bonusCoins})",
                    "coinsAmount" to totalCoins,
                    "direction" to "CREDIT",
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(totalCoins)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Live Streams ---

    fun observeLiveStreams(uid: String): Flow<List<LiveStreamDoc>> = flow {
        val path = "streams"
        emitAll(
            db.collection("streams")
                .whereEqualTo("status", "live")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LiveStreamDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    safeHandle(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun startBroadcast(
        title: String,
        category: String,
        city: String,
        language: String,
        mode: StreamMode,
        hostName: String,
        avatarKey: String,
    ): Result<LiveStreamDoc> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanTitle = title.trim().take(80)
        if (cleanTitle.length < 2) {
            return Result.failure(IllegalArgumentException("Stream title must be at least 2 characters"))
        }
        val streamRef = db.collection("streams").document()
        val path = streamRef.path
        return try {
            val opponent = if (mode == StreamMode.PK_BATTLE) "Kavya Nair" else null
            val payload = buildMap<String, Any> {
                put("hostId", uid)
                put("hostName", hostName.trim().take(60).ifBlank { "Mela Star" })
                put("title", cleanTitle)
                put("category", category.trim().take(40).ifBlank { "Desi Chat" })
                put("city", city.trim().take(40).ifBlank { "Mumbai" })
                put("language", language.trim().take(30).ifBlank { "Hindi" })
                put("mode", mode.wireName)
                put("status", "live")
                put("avatarKey", avatarKey.trim().take(40).ifBlank { "podcast" })
                put("viewerCount", 1L)
                put("likesCount", 0L)
                put("giftCoins", 0L)
                put("pkScoreA", 0L)
                put("pkScoreB", if (mode == StreamMode.PK_BATTLE) 150L else 0L)
                opponent?.let { put("pkOpponentName", it) }
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            streamRef.set(payload).await()
            val msgRef = streamRef.collection("messages").document()
            msgRef.set(
                mapOf(
                    "senderId" to uid,
                    "senderName" to hostName.trim().take(60).ifBlank { "Mela Star" },
                    "senderLevel" to 1L,
                    "body" to "Started a live ${mode.label}! Welcome everyone 🎉",
                    "msgType" to MessageType.SYSTEM.wireName,
                    "roomVisibility" to "public",
                    "giftCoins" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(
                LiveStreamDoc(
                    id = streamRef.id,
                    hostId = uid,
                    hostName = hostName,
                    title = cleanTitle,
                    category = category,
                    city = city,
                    language = language,
                    mode = mode.wireName,
                    status = "live",
                    avatarKey = avatarKey,
                    viewerCount = 1L,
                    pkOpponentName = opponent,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun endBroadcast(streamId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "streams/$streamId"
        return try {
            db.collection("streams").document(streamId).update(
                mapOf(
                    "status" to "ended",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementStreamLikes(streamId: String): Result<Unit> {
        val path = "streams/$streamId"
        return try {
            requireUserId()
            db.collection("streams").document(streamId).update(
                mapOf(
                    "likesCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Live Chat & Virtual Gifting ---

    fun observeStreamMessages(streamId: String, uid: String): Flow<List<ChatMessageDoc>> = flow {
        val path = "streams/$streamId/messages"
        emitAll(
            db.collection("streams").document(streamId).collection("messages")
                .whereEqualTo("roomVisibility", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ChatMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    safeHandle(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeShowcaseMessages(uid: String): Flow<List<ChatMessageDoc>> = flow {
        val path = "users/$uid/showcaseMessages"
        emitAll(
            db.collection("users").document(uid).collection("showcaseMessages")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ChatMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    safeHandle(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun sendChatMessage(
        room: StreamRoomUi,
        senderProfile: UserProfile,
        messageText: String,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanText = messageText.trim().take(300)
        if (cleanText.isEmpty()) return Result.success(Unit)
        val path = if (room.realFirestoreStream) "streams/${room.id}/messages" else "users/$uid/showcaseMessages"
        return try {
            val senderName = senderProfile.displayName.trim().take(60).ifBlank { "Mela Star" }
            val senderLevel = senderProfile.fanLevel.coerceIn(1L, 100L)
            if (room.realFirestoreStream) {
                db.collection("streams").document(room.id).collection("messages").document().set(
                    mapOf(
                        "senderId" to uid,
                        "senderName" to senderName,
                        "senderLevel" to senderLevel,
                        "body" to cleanText,
                        "msgType" to MessageType.CHAT.wireName,
                        "roomVisibility" to "public",
                        "giftCoins" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                val safeRoomId = room.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
                db.collection("users").document(uid).collection("showcaseMessages").document().set(
                    mapOf(
                        "roomId" to safeRoomId,
                        "senderId" to uid,
                        "senderName" to senderName,
                        "senderLevel" to senderLevel,
                        "body" to cleanText,
                        "msgType" to MessageType.CHAT.wireName,
                        "giftCoins" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendGift(
        room: StreamRoomUi,
        senderProfile: UserProfile,
        gift: GiftItem,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cost = gift.coins.toLong()
        if (senderProfile.coins < cost) {
            return Result.failure(IllegalStateException("Not enough Mela Coins. Top up your wallet!"))
        }
        val path = "users/$uid/transactions"
        return try {
            val userRef = db.collection("users").document(uid)
            val txRef = userRef.collection("transactions").document()
            val newTotalGifted = senderProfile.totalGifted + cost
            val computedLevel = (1L + (newTotalGifted / 500L)).coerceIn(1L, 100L)
            val senderName = senderProfile.displayName.trim().take(60).ifBlank { "Mela Star" }
            val safeTargetName = room.hostName.trim().take(60)
            val batch = db.batch()

            batch.update(
                userRef,
                mapOf(
                    "coins" to FieldValue.increment(-cost),
                    "totalGifted" to FieldValue.increment(cost),
                    "fanLevel" to computedLevel,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.set(
                txRef,
                mapOf(
                    "txType" to "GIFT_SENT",
                    "title" to "Sent ${gift.name} ${gift.emoji}",
                    "coinsAmount" to cost,
                    "direction" to "DEBIT",
                    "targetName" to safeTargetName,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )

            if (room.realFirestoreStream) {
                val streamRef = db.collection("streams").document(room.id)
                val msgRef = streamRef.collection("messages").document()
                batch.update(
                    streamRef,
                    mapOf(
                        "giftCoins" to FieldValue.increment(cost),
                        "pkScoreA" to FieldValue.increment(if (room.mode == StreamMode.PK_BATTLE) cost else 0L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                batch.set(
                    msgRef,
                    mapOf(
                        "senderId" to uid,
                        "senderName" to senderName,
                        "senderLevel" to computedLevel,
                        "body" to "sent ${gift.name} ${gift.emoji}",
                        "msgType" to MessageType.GIFT.wireName,
                        "roomVisibility" to "public",
                        "giftName" to gift.name.take(40),
                        "giftCoins" to cost,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
            } else {
                val safeRoomId = room.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
                val msgRef = userRef.collection("showcaseMessages").document()
                batch.set(
                    msgRef,
                    mapOf(
                        "roomId" to safeRoomId,
                        "senderId" to uid,
                        "senderName" to senderName,
                        "senderLevel" to computedLevel,
                        "body" to "sent ${gift.name} ${gift.emoji}",
                        "msgType" to MessageType.GIFT.wireName,
                        "giftName" to gift.name.take(40),
                        "giftCoins" to cost,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
