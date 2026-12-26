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

class NabdRepository(private val db: FirebaseFirestore) {

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun safeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "id_default" }

    fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    // --- USER PROFILE ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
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
                val ex = firestoreError ?: (error as? Exception)
                if (ex != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(ex, OperationType.GET, "users/$userId")
                }
                throw error
            }

    suspend fun ensureUserProfileExists(displayName: String, photoUrl: String?): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().ifBlank { "نجم نبض" }.take(50)
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "bio" to "مستكشف حفلات صوتية وبث مباشر على نبض لايف",
                    "coins" to 2000L,
                    "diamonds" to 0L,
                    "level" to 1L,
                    "followersCount" to 0L,
                    "followingCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!photoUrl.isNullOrBlank() && photoUrl.length <= 500) {
                    payload["photoUrl"] = photoUrl
                }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(displayName: String, bio: String, photoUrl: String? = null): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val cleanName = displayName.trim().ifBlank { return Result.failure(IllegalArgumentException("الاسم مطلوب")) }.take(50)
            val cleanBio = bio.trim().take(200)
            val payload = mutableMapOf<String, Any>(
                "displayName" to cleanName,
                "bio" to cleanBio,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!photoUrl.isNullOrBlank() && photoUrl.length <= 500) {
                payload["photoUrl"] = photoUrl
            }
            ref.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addCoins(amount: Long): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            require(amount in 1L..50000L) { "Invalid coin pack amount" }
            val ref = db.collection("users").document(uid)
            path = ref.path
            ref.update(
                mapOf(
                    "coins" to FieldValue.increment(amount),
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun claimDailyBonus(): Result<Long> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val today = todayKey()
            val bonus = 300L
            ref.update(
                mapOf(
                    "coins" to FieldValue.increment(bonus),
                    "lastCheckInDay" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(bonus)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- FOLLOWING & GIFT LOGS ---

    fun observeFollowing(userId: String): Flow<List<FollowEntry>> =
        db.collection("users").document(userId).collection("following")
            .snapshots()
            .map { snap -> snap.toObjects(FollowEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val ex = firestoreError ?: (error as? Exception)
                if (ex != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(ex, OperationType.LIST, "users/$userId/following")
                }
                throw error
            }

    suspend fun toggleFollow(targetId: String, targetName: String, targetLevel: Long, currentlyFollowing: Boolean): Result<Boolean> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val safeTarget = safeDocId(targetId)
            val followRef = db.collection("users").document(uid).collection("following").document(safeTarget)
            val userRef = db.collection("users").document(uid)
            path = followRef.path
            if (currentlyFollowing) {
                followRef.delete().await()
                userRef.update(
                    mapOf(
                        "followingCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(false)
            } else {
                followRef.set(
                    mapOf(
                        "targetId" to safeTarget,
                        "targetName" to targetName.trim().ifBlank { "مضيف" }.take(50),
                        "targetLevel" to targetLevel.coerceIn(1L, 99L),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                userRef.update(
                    mapOf(
                        "followingCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeGiftLogs(userId: String): Flow<List<GiftLog>> =
        db.collection("users").document(userId).collection("gift_logs")
            .snapshots()
            .map { snap ->
                snap.toObjects(GiftLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val ex = firestoreError ?: (error as? Exception)
                if (ex != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(ex, OperationType.LIST, "users/$userId/gift_logs")
                }
                throw error
            }

    suspend fun spendCoinsAndLogGift(
        room: LiveRoom,
        gift: GiftItem,
        combo: Int,
        senderName: String,
        senderLevel: Long,
        currentCoins: Long,
        boostHostPk: Boolean = true,
        luckyBonusCoins: Long = 0L,
        luckyMultiplier: Int = 0
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val totalCost = gift.cost * combo
            if (currentCoins < totalCost) {
                return Result.failure(IllegalStateException("رصيد العملات غير كافٍ، اشحن من المتجر أو استلم المكافأة اليومية"))
            }
            val safeBonus = luckyBonusCoins.coerceIn(0L, 50000L)
            val netDelta = safeBonus - totalCost
            val userRef = db.collection("users").document(uid)
            val logRef = userRef.collection("gift_logs").document()
            path = logRef.path
            userRef.update(
                mapOf(
                    "coins" to FieldValue.increment(netDelta),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logRef.set(
                mapOf(
                    "roomId" to safeDocId(room.id),
                    "roomTitle" to room.title.trim().ifBlank { "غرفة بث" }.take(80),
                    "giftId" to gift.id.take(40),
                    "giftName" to gift.name.take(40),
                    "giftEmoji" to gift.emoji.take(16),
                    "cost" to totalCost.coerceIn(1L, 500000L),
                    "combo" to combo.toLong().coerceIn(1L, 99L),
                    "recipientName" to room.hostName.trim().ifBlank { "مضيف" }.take(50),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (!room.showcaseOnly && room.id.isNotBlank()) {
                val roomRef = db.collection("rooms").document(room.id)
                val pkField = if (boostHostPk) "pkScoreHost" else "pkScoreOpponent"
                val updateMap = mutableMapOf<String, Any>(
                    "likesCount" to FieldValue.increment(combo.toLong()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (room.category == "PK") {
                    updateMap[pkField] = FieldValue.increment(totalCost)
                }
                roomRef.update(updateMap).await()
                val chatText = if (safeBonus > 0L) {
                    "أرسل ${gift.name} ×$combo وربح مردود حظ ×$luckyMultiplier (+$safeBonus عملة!)"
                } else {
                    "أرسل ${gift.name} ×$combo"
                }
                roomRef.collection("messages").document().set(
                    mapOf(
                        "senderId" to uid,
                        "senderName" to senderName.trim().ifBlank { "زائر" }.take(50),
                        "senderLevel" to senderLevel.coerceIn(1L, 99L),
                        "text" to chatText.take(200),
                        "msgType" to "GIFT",
                        "roomStatus" to "live",
                        "giftEmoji" to gift.emoji.take(16),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- LIVE ROOMS ---

    fun observeLiveRooms(): Flow<List<LiveRoom>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms")
                .whereEqualTo("status", "live")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LiveRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, "rooms")
                    }
                    throw error
                }
        )
    }

    suspend fun createRoom(
        title: String,
        category: String,
        roomType: String,
        themeIndex: Int,
        pkOpponentName: String?,
        hostName: String,
        hostLevel: Long
    ): Result<LiveRoom> {
        var path = "rooms"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().ifBlank { "بث مباشر جديد" }.take(60)
            val safeCategory = if (category in listOf("HOT", "PARTY", "PK", "MUSIC", "CHAT")) category else "HOT"
            val safeType = if (roomType in listOf("LIVE", "PARTY")) roomType else "LIVE"
            val seatCount = if (safeType == "PARTY") 8L else 0L
            val docRef = db.collection("rooms").document()
            path = docRef.path
            val payload = mutableMapOf<String, Any>(
                "hostId" to uid,
                "hostName" to hostName.trim().ifBlank { "نجم نبض" }.take(50),
                "hostLevel" to hostLevel.coerceIn(1L, 99L),
                "title" to cleanTitle,
                "category" to safeCategory,
                "roomType" to safeType,
                "status" to "live",
                "themeIndex" to themeIndex.toLong().coerceIn(0L, 5L),
                "viewerCount" to 1L,
                "likesCount" to 0L,
                "pkScoreHost" to 0L,
                "pkScoreOpponent" to 0L,
                "seatCount" to seatCount,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (safeCategory == "PK" && !pkOpponentName.isNullOrBlank()) {
                payload["pkOpponentName"] = pkOpponentName.trim().take(50)
            }
            docRef.set(payload).await()

            // Initial welcome system message
            docRef.collection("messages").document().set(
                mapOf(
                    "senderId" to uid,
                    "senderName" to "نبض لايف",
                    "senderLevel" to hostLevel.coerceIn(1L, 99L),
                    "text" to "مرحباً بالجميع في $cleanTitle! التزموا باللطف واستمتعوا بالبث.",
                    "msgType" to "SYSTEM",
                    "roomStatus" to "live",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Seat 0 belongs to host in Party room
            if (safeType == "PARTY") {
                docRef.collection("seats").document("seat_0").set(
                    mapOf(
                        "seatIndex" to 0L,
                        "occupantId" to uid,
                        "occupantName" to hostName.trim().ifBlank { "المضيف" }.take(50),
                        "occupantLevel" to hostLevel.coerceIn(1L, 99L),
                        "muted" to false,
                        "roomStatus" to "live",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(
                LiveRoom(
                    id = docRef.id,
                    hostId = uid,
                    hostName = hostName.trim().ifBlank { "نجم نبض" }.take(50),
                    hostLevel = hostLevel.coerceIn(1L, 99L),
                    title = cleanTitle,
                    category = safeCategory,
                    roomType = safeType,
                    status = "live",
                    themeIndex = themeIndex.toLong().coerceIn(0L, 5L),
                    viewerCount = 1L,
                    likesCount = 0L,
                    pkOpponentName = pkOpponentName?.trim()?.take(50),
                    pkScoreHost = 0L,
                    pkScoreOpponent = 0L,
                    seatCount = seatCount
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun endRoom(roomId: String): Result<Unit> {
        val path = "rooms/$roomId"
        return try {
            requireUserId()
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "status" to "ended",
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun incrementRoomLikes(roomId: String, amount: Long = 1L): Result<Unit> {
        val path = "rooms/$roomId"
        return try {
            requireUserId()
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "likesCount" to FieldValue.increment(amount),
                    "updatedAt" to FieldValue.serverTimestamp()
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

    // --- ROOM MESSAGES ---

    fun observeRoomMessages(roomId: String): Flow<List<RoomMessage>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms").document(roomId).collection("messages")
                .whereEqualTo("roomStatus", "live")
                .snapshots()
                .map { snap ->
                    snap.toObjects(RoomMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, "rooms/$roomId/messages")
                    }
                    throw error
                }
        )
    }

    suspend fun sendRoomMessage(roomId: String, text: String, senderName: String, senderLevel: Long): Result<Unit> {
        var path = "rooms/$roomId/messages"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(200)
            if (cleanText.isBlank()) return Result.failure(IllegalArgumentException("الرسالة فارغة"))
            val docRef = db.collection("rooms").document(roomId).collection("messages").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "senderId" to uid,
                    "senderName" to senderName.trim().ifBlank { "زائر" }.take(50),
                    "senderLevel" to senderLevel.coerceIn(1L, 99L),
                    "text" to cleanText,
                    "msgType" to "CHAT",
                    "roomStatus" to "live",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- VOICE SEATS ---

    fun observeRoomSeats(roomId: String): Flow<List<VoiceSeat>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms").document(roomId).collection("seats")
                .whereEqualTo("roomStatus", "live")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VoiceSeat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.seatIndex }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, "rooms/$roomId/seats")
                    }
                    throw error
                }
        )
    }

    suspend fun occupyOrLeaveSeat(
        roomId: String,
        seatIndex: Int,
        currentOccupantId: String,
        userName: String,
        userLevel: Long
    ): Result<Unit> {
        val seatDocId = "seat_$seatIndex"
        val path = "rooms/$roomId/seats/$seatDocId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("rooms").document(roomId).collection("seats").document(seatDocId)
            val snap = ref.get().await()
            val isLeaving = currentOccupantId == uid
            val payload = mapOf(
                "seatIndex" to seatIndex.toLong().coerceIn(0L, 7L),
                "occupantId" to if (isLeaving) "" else uid,
                "occupantName" to if (isLeaving) "" else userName.trim().ifBlank { "متحدث" }.take(50),
                "occupantLevel" to if (isLeaving) 0L else userLevel.coerceIn(1L, 99L),
                "muted" to false,
                "roomStatus" to "live",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "occupantId" to payload["occupantId"]!!,
                        "occupantName" to payload["occupantName"]!!,
                        "occupantLevel" to payload["occupantLevel"]!!,
                        "muted" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSeatMute(roomId: String, seatIndex: Int, newMuted: Boolean): Result<Unit> {
        val path = "rooms/$roomId/seats/seat_$seatIndex"
        return try {
            requireUserId()
            db.collection("rooms").document(roomId).collection("seats").document("seat_$seatIndex")
                .update(
                    mapOf(
                        "muted" to newMuted,
                        "updatedAt" to FieldValue.serverTimestamp()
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

    // --- MOMENTS FEED ---

    fun observeMoments(): Flow<List<MomentPost>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("moments")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MomentPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, "moments")
                    }
                    throw error
                }
        )
    }

    suspend fun createMoment(caption: String, tag: String, themeIndex: Int, authorName: String, authorLevel: Long): Result<Unit> {
        var path = "moments"
        return try {
            val uid = requireUserId()
            val cleanCaption = caption.trim().take(300)
            if (cleanCaption.isBlank()) return Result.failure(IllegalArgumentException("اكتب نص اللحظة أولاً"))
            val safeTag = if (tag in listOf("LIVE", "PARTY", "DAILY", "PK")) tag else "DAILY"
            val docRef = db.collection("moments").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to authorName.trim().ifBlank { "نجم نبض" }.take(50),
                    "authorLevel" to authorLevel.coerceIn(1L, 99L),
                    "caption" to cleanCaption,
                    "tag" to safeTag,
                    "visibility" to "public",
                    "likesCount" to 0L,
                    "themeIndex" to themeIndex.toLong().coerceIn(0L, 5L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun likeMoment(momentId: String): Result<Unit> {
        val path = "moments/$momentId"
        return try {
            requireUserId()
            db.collection("moments").document(momentId).update(
                mapOf(
                    "likesCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun deleteMoment(momentId: String): Result<Unit> {
        val path = "moments/$momentId"
        return try {
            requireUserId()
            db.collection("moments").document(momentId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
