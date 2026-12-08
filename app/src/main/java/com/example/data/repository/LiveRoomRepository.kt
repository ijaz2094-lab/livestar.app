package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.GuestSeat
import com.example.data.model.LiveAudioCall
import com.example.data.model.LiveMessage
import com.example.data.model.LiveRoom
import com.example.data.model.LuckyPlayRecord
import com.example.data.model.LuckyPlayResult
import com.example.data.model.PkBattleRecord
import com.example.data.model.PlatformSettings
import com.example.data.model.RoomKickOption
import com.example.data.model.RoomMoreOptions
import com.example.data.model.UserProfile
import com.example.data.model.VirtualGift
import com.example.data.model.defaultCrownSeatsForTotal
import com.example.data.model.levelFromPoints
import com.example.data.model.levelFromXp
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class LiveRoomRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeLiveRooms(): Flow<List<LiveRoom>> =
        db.collection("live_rooms")
            .whereEqualTo("status", "LIVE")
            .snapshots()
            .map { snap ->
                snap.toObjects(LiveRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(
                        compareByDescending<LiveRoom> { it.viewerCount }
                            .thenByDescending { it.startedAt?.seconds ?: 0L }
                    )
            }

    fun observeRoom(roomId: String): Flow<LiveRoom?> =
        db.collection("live_rooms").document(roomId)
            .snapshots()
            .map { it.toObject(LiveRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeMessages(roomId: String): Flow<List<LiveMessage>> =
        db.collection("live_rooms").document(roomId).collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap ->
                snap.toObjects(LiveMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeSeats(roomId: String): Flow<List<GuestSeat>> =
        db.collection("live_rooms").document(roomId).collection("seats")
            .orderBy("seatIndex", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap ->
                snap.toObjects(GuestSeat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeAudioCalls(roomId: String): Flow<List<LiveAudioCall>> =
        db.collection("live_rooms").document(roomId).collection("audio_calls")
            .orderBy("requestedAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap ->
                snap.toObjects(LiveAudioCall::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    suspend fun startLiveRoom(
        host: UserProfile,
        title: String,
        category: String,
        coverKey: String,
        maxSeats: Int,
        roomType: String = "LIVE",
        crownSeatCount: Int = defaultCrownSeatsForTotal(maxSeats),
        roomLocked: Boolean = false,
        roomPassword: String = "",
        privateTwoUserOnly: Boolean = false,
        roomConfig: RoomMoreOptions = RoomMoreOptions(),
        customCoverPhotoUrl: String = ""
    ): Result<String> {
        var path = "live_rooms"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(100)
            require(cleanTitle.isNotEmpty()) { "Room title cannot be empty" }
            val cleanPassword = roomPassword.trim().take(32)
            if (roomLocked) {
                require(cleanPassword.isNotEmpty()) { "Please enter a room password to lock this room" }
            }
            val seatCount = maxSeats.coerceIn(2, 100)
            val cleanCrownSeats = crownSeatCount.coerceIn(0, seatCount.coerceAtMost(12))
            val validRoomType = if (roomType in listOf("LIVE", "PARTY_VIDEO", "PARTY_VOICE")) roomType else "LIVE"
            val isAudioPartyRoom = validRoomType != "LIVE"
            val isAdmin = host.role.equals("ADMIN", ignoreCase = true)

            if (isAudioPartyRoom) {
                val partyEligibility = host.evaluatePartyRoomEligibility(seatCount)
                require(partyEligibility.isUnlocked) { partyEligibility.blockReason }
            } else if (!isAdmin) {
                val eligibility = host.evaluateLiveEligibility()
                require(eligibility.canGoLiveNow) { eligibility.blockReason() }
            }

            val hostRoomsSnap = db.collection("live_rooms")
                .whereEqualTo("hostId", uid)
                .get()
                .await()
            val activeHostRooms = hostRoomsSnap.documents.filter { it.getString("status") == "LIVE" }
            if (isAudioPartyRoom) {
                val existingAudio = activeHostRooms.firstOrNull { (it.getString("roomType") ?: "LIVE") != "LIVE" }
                if (existingAudio != null) {
                    val existingTitle = existingAudio.getString("title").orEmpty().ifBlank { "Active Audio Room" }
                    val existingSeats = existingAudio.getLong("maxGuestSeats") ?: 8L
                    throw IllegalStateException(
                        "You already have 1 active Audio Room (\"$existingTitle\" • ${existingSeats} Seats). Close it first to open a new Audio Room."
                    )
                }
            } else {
                val existingLive = activeHostRooms.firstOrNull { (it.getString("roomType") ?: "LIVE") == "LIVE" }
                if (existingLive != null) {
                    val existingTitle = existingLive.getString("title").orEmpty().ifBlank { "Active Live Room" }
                    throw IllegalStateException(
                        "You already have 1 active Live Room (\"$existingTitle\"). Close it first to open a new Live Room."
                    )
                }
            }

            val roomRef = db.collection("live_rooms").document()
            path = roomRef.path

            val effectiveAvatar = host.originalLivePhotoUrl.ifBlank { host.avatarUrl }.take(74_000)
            val effectiveCoverPhoto = customCoverPhotoUrl.trim()
                .ifBlank { host.originalLivePhotoUrl }
                .ifBlank { host.avatarUrl }
                .take(74_000)
            val cleanIntro = roomConfig.streamIntroduction.trim().take(240)
            val roomPayload = mapOf(
                "hostId" to uid,
                "hostName" to host.displayName.ifBlank { "Star Host" }.take(60),
                "hostStarId" to host.resolvedGoldCodeId().ifBlank { host.starId.ifBlank { "GOLD-HOST" } }.take(32),
                "hostAvatarUrl" to effectiveAvatar,
                "hostCoverPhotoUrl" to effectiveCoverPhoto,
                "title" to cleanTitle,
                "category" to category.take(30),
                "coverKey" to coverKey.take(40),
                "roomType" to validRoomType,
                "status" to "LIVE",
                "viewerCount" to 1L,
                "totalDiamondsEarned" to 0L,
                "maxGuestSeats" to seatCount.toLong(),
                "crownSeatCount" to cleanCrownSeats.toLong(),
                "mutedUserIds" to emptyList<String>(),
                "blockedUserIds" to emptyList<String>(),
                "moderatorIds" to emptyList<String>(),
                "hostPkWins" to host.pkWinsCount,
                "hostPkLosses" to host.pkLossesCount,
                "pkMatchesPlayed" to (host.pkWinsCount + host.pkLossesCount),
                "hostMicMuted" to false,
                "hostCameraEnabled" to (validRoomType != "PARTY_VOICE"),
                "roomLocked" to roomLocked,
                "roomPassword" to if (roomLocked) cleanPassword else "",
                "privateTwoUserOnly" to (roomLocked && privateTwoUserOnly),
                "unlockedUserIds" to emptyList<String>(),
                "requireHostSeatApproval" to true,
                "approvedSeatUserIds" to emptyList<String>(),
                "allowAudienceGifts" to roomConfig.allowAudienceGifts,
                "invisibleSpectators" to roomConfig.invisibleSpectators,
                "momiSpeaksInPublicChat" to roomConfig.momiSpeaksInPublicChat,
                "liveAssistantName" to roomConfig.liveAssistantName.trim().ifBlank { "Star Assistant" }.take(60),
                "liveEventTitle" to roomConfig.liveEventTitle.trim().take(80),
                "streamQuality" to roomConfig.streamQuality.trim().ifBlank { "HD 720p" }.take(40),
                "streamIntroduction" to cleanIntro,
                "speechFilterMode" to roomConfig.speechFilterMode.trim().ifBlank { "Natural" }.take(40),
                "noiseSuppression" to roomConfig.noiseSuppression,
                "autoGreetingSpeech" to roomConfig.autoGreetingSpeech,
                "startedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            roomRef.set(roomPayload).await()

            val userRef = db.collection("users").document(uid)
            val userExists = userRef.get().await().exists()

            db.runBatch { batch ->
                for (i in 0 until seatCount) {
                    val seatRef = roomRef.collection("seats").document("seat_$i")
                    batch.set(
                        seatRef,
                        mapOf(
                            "roomId" to roomRef.id,
                            "seatIndex" to i.toLong(),
                            "guestId" to "",
                            "guestName" to "",
                            "guestAvatarUrl" to "",
                            "seatStatus" to "OPEN",
                            "micMuted" to false,
                            "cameraEnabled" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                val welcomeMsgRef = roomRef.collection("messages").document()
                val welcomeBody = cleanIntro.ifBlank {
                    "Welcome to ${cleanTitle}! Tap a seat to join or send a gift."
                }
                batch.set(
                    welcomeMsgRef,
                    mapOf(
                        "roomId" to roomRef.id,
                        "senderId" to uid,
                        "senderName" to host.displayName.ifBlank { "Star Host" }.take(60),
                        "senderStarId" to host.starId,
                        "text" to welcomeBody,
                        "messageType" to "SYSTEM",
                        "giftCoins" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                if (userExists) {
                    val slotField = if (isAudioPartyRoom) "activeAudioRoomId" else "activeLiveRoomId"
                    batch.update(
                        userRef,
                        mapOf(
                            slotField to roomRef.id,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(roomRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun endLiveRoom(roomId: String): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("live_rooms").document(roomId)
            val snap = roomRef.get().await()
            val roomType = snap.getString("roomType") ?: "LIVE"
            val hostId = snap.getString("hostId") ?: uid

            db.runBatch { batch ->
                batch.update(
                    roomRef,
                    mapOf(
                        "status" to "ENDED",
                        "endedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (snap.exists() && hostId == uid) {
                    val slotField = if (roomType != "LIVE") "activeAudioRoomId" else "activeLiveRoomId"
                    batch.update(
                        db.collection("users").document(hostId),
                        mapOf(
                            slotField to "",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adjustViewerCount(roomId: String, delta: Long): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            requireUserId()
            val roomRef = db.collection("live_rooms").document(roomId)
            db.runTransaction { tx ->
                val snap = tx.get(roomRef)
                if (snap.exists() && snap.getString("status") == "LIVE") {
                    val current = snap.getLong("viewerCount") ?: 0L
                    val next = (current + delta).coerceAtLeast(0L)
                    tx.update(
                        roomRef,
                        mapOf(
                            "viewerCount" to next,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendChatMessage(
        roomId: String,
        sender: UserProfile,
        text: String,
        messageType: String = "CHAT"
    ): Result<Unit> {
        val path = "live_rooms/$roomId/messages"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(300)
            require(cleanText.isNotEmpty()) { "Message cannot be empty" }
            db.collection("live_rooms").document(roomId).collection("messages").document()
                .set(
                    mapOf(
                        "roomId" to roomId,
                        "senderId" to uid,
                        "senderName" to sender.displayName.ifBlank { "Star User" }.take(60),
                        "senderStarId" to sender.starId.take(32),
                        "text" to cleanText,
                        "messageType" to messageType,
                        "giftCoins" to 0L,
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

    suspend fun joinSeat(roomId: String, seatId: String, user: UserProfile): Result<Unit> {
        val path = "live_rooms/$roomId/seats/$seatId"
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("live_rooms").document(roomId)
            val targetSeatRef = roomRef.collection("seats").document(seatId)
            val existingSeatsQuery = roomRef.collection("seats")
                .whereEqualTo("guestId", uid)
                .get()
                .await()
            val existingSeatRefs = existingSeatsQuery.documents
                .map { it.reference }
                .filter { it.id != seatId }

            db.runTransaction { tx ->
                val roomSnap = tx.get(roomRef)
                if (!roomSnap.exists() || roomSnap.getString("status") != "LIVE") {
                    throw IllegalStateException("This room is no longer live")
                }
                val hostId = roomSnap.getString("hostId").orEmpty()
                val blockedIds = (roomSnap.get("blockedUserIds") as? List<*>)
                    ?.mapNotNull { it as? String }
                    .orEmpty()
                if (uid in blockedIds) {
                    throw IllegalStateException("You are blocked from this room")
                }
                val nowMs = System.currentTimeMillis()
                val kickedUntil = ((roomSnap.get("kickedUntilByUser") as? Map<*, *>)
                    ?.get(uid) as? Number)?.toLong() ?: 0L
                if (kickedUntil > nowMs) {
                    throw IllegalStateException("You were temporarily removed from this room")
                }

                val targetSnap = tx.get(targetSeatRef)
                if (!targetSnap.exists()) {
                    throw IllegalStateException("Seat not found")
                }
                val targetStatus = targetSnap.getString("seatStatus").orEmpty()
                val targetGuestId = targetSnap.getString("guestId").orEmpty()
                if (targetStatus == "OCCUPIED" && targetGuestId == uid) {
                    return@runTransaction null
                }
                if (targetStatus == "LOCKED") {
                    throw IllegalStateException("This seat is locked")
                }
                if (targetStatus == "OCCUPIED" && targetGuestId.isNotBlank()) {
                    throw IllegalStateException("This seat is already occupied")
                }
                if (targetStatus == "INVITED" && targetGuestId.isNotBlank() && targetGuestId != uid) {
                    throw IllegalStateException("This seat is reserved for another invited guest")
                }

                val prevSnaps = existingSeatRefs.map { tx.get(it) }
                val occupiedPrev = prevSnaps.firstOrNull {
                    it.getString("guestId") == uid && it.getString("seatStatus") == "OCCUPIED"
                }

                val strictHost = roomSnap.getBoolean("requireHostSeatApproval") ?: false
                val approvedIds = (roomSnap.get("approvedSeatUserIds") as? List<*>)
                    ?.mapNotNull { it as? String }
                    .orEmpty()
                val isSelfInvited = targetStatus == "INVITED" && targetGuestId == uid
                if (strictHost && uid != hostId && uid !in approvedIds && occupiedPrev == null && !isSelfInvited) {
                    throw IllegalStateException("Place a Call/Request first — only the Host can approve your seat!")
                }

                val targetExistingMicMuted = targetSnap.getBoolean("micMuted") ?: false
                val targetExistingCamEnabled = targetSnap.getBoolean("cameraEnabled") ?: false
                val preserveMicMuted = if (strictHost && uid != hostId) {
                    targetExistingMicMuted
                } else {
                    occupiedPrev?.getBoolean("micMuted") ?: false
                }
                val preserveCamEnabled = if (strictHost && uid != hostId) {
                    targetExistingCamEnabled
                } else {
                    occupiedPrev?.getBoolean("cameraEnabled") ?: false
                }

                prevSnaps.forEach { prevSnap ->
                    if (prevSnap.exists() && prevSnap.getString("guestId") == uid) {
                        tx.update(
                            prevSnap.reference,
                            mapOf(
                                "guestId" to "",
                                "guestName" to "",
                                "guestAvatarUrl" to "",
                                "seatStatus" to "OPEN",
                                "micMuted" to false,
                                "cameraEnabled" to false,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }

                tx.update(
                    targetSeatRef,
                    mapOf(
                        "guestId" to uid,
                        "guestName" to user.displayName.ifBlank { "Guest" }.take(60),
                        "guestAvatarUrl" to user.originalLivePhotoUrl.ifBlank { user.avatarUrl }.take(74_000),
                        "seatStatus" to "OCCUPIED",
                        "micMuted" to preserveMicMuted,
                        "cameraEnabled" to preserveCamEnabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun inviteGuestToSeat(roomId: String, seatId: String, guest: UserProfile): Result<Unit> {
        val path = "live_rooms/$roomId/seats/$seatId"
        return try {
            val callerUid = requireUserId()
            val roomRef = db.collection("live_rooms").document(roomId)
            val roomSnap = roomRef.get().await()
            require(roomSnap.getString("hostId") == callerUid) {
                "Only the Host can invite guests to seats"
            }
            db.runBatch { batch ->
                batch.update(
                    db.document(path),
                    mapOf(
                        "guestId" to guest.userId,
                        "guestName" to guest.displayName.ifBlank { "Guest" }.take(60),
                        "guestAvatarUrl" to guest.originalLivePhotoUrl.ifBlank { guest.avatarUrl }.take(74_000),
                        "seatStatus" to "INVITED",
                        "micMuted" to false,
                        "cameraEnabled" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    roomRef,
                    mapOf(
                        "approvedSeatUserIds" to FieldValue.arrayUnion(guest.userId),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    db.collection("notifications").document(),
                    mapOf(
                        "recipientId" to guest.userId,
                        "title" to "Guest Seat Invitation",
                        "body" to "You were invited to join a guest seat in a Live Star stream!",
                        "category" to "LIVE",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun vacateSeat(roomId: String, seatId: String): Result<Unit> {
        val path = "live_rooms/$roomId/seats/$seatId"
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("live_rooms").document(roomId)
            val seatRef = roomRef.collection("seats").document(seatId)
            db.runTransaction { tx ->
                val roomSnap = tx.get(roomRef)
                val seatSnap = tx.get(seatRef)
                if (!seatSnap.exists()) return@runTransaction null
                val hostId = roomSnap.getString("hostId").orEmpty()
                val occupantUid = seatSnap.getString("guestId").orEmpty()
                if (uid != hostId && occupantUid != uid) {
                    throw IllegalStateException("Only the Host can remove another guest from a seat")
                }
                val callRef = if (occupantUid.isNotBlank()) roomRef.collection("audio_calls").document(occupantUid) else null
                val callSnap = callRef?.let { tx.get(it) }

                tx.update(
                    seatRef,
                    mapOf(
                        "guestId" to "",
                        "guestName" to "",
                        "guestAvatarUrl" to "",
                        "seatStatus" to "OPEN",
                        "micMuted" to false,
                        "cameraEnabled" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (occupantUid.isNotBlank()) {
                    tx.update(
                        roomRef,
                        mapOf(
                            "approvedSeatUserIds" to FieldValue.arrayRemove(occupantUid),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                if (uid == hostId && callSnap != null && callSnap.exists() && callSnap.getString("callStatus") !in listOf("ENDED", "REJECTED")) {
                    tx.update(
                        callRef,
                        mapOf(
                            "callStatus" to "ENDED",
                            "hostEnabled" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSeatLock(roomId: String, seatId: String, lock: Boolean): Result<Unit> {
        val path = "live_rooms/$roomId/seats/$seatId"
        return try {
            val uid = requireUserId()
            val roomSnap = db.collection("live_rooms").document(roomId).get().await()
            require(roomSnap.getString("hostId") == uid) {
                "Only the Host can lock or unlock seats"
            }
            db.document(path).update(
                mapOf(
                    "guestId" to "",
                    "guestName" to "",
                    "guestAvatarUrl" to "",
                    "seatStatus" to if (lock) "LOCKED" else "OPEN",
                    "micMuted" to false,
                    "cameraEnabled" to false,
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

    suspend fun toggleAllSeatsLock(roomId: String, seats: List<GuestSeat>, lock: Boolean): Result<Int> {
        val path = "live_rooms/$roomId/seats"
        return try {
            val uid = requireUserId()
            val roomSnap = db.collection("live_rooms").document(roomId).get().await()
            require(roomSnap.getString("hostId") == uid) {
                "Only the Host can lock or unlock seats"
            }
            val targetSeats = if (lock) {
                seats.filter { it.seatStatus == "OPEN" || it.seatStatus == "INVITED" }
            } else {
                seats.filter { it.seatStatus == "LOCKED" }
            }
            if (targetSeats.isEmpty()) return Result.success(0)
            val targetStatus = if (lock) "LOCKED" else "OPEN"
            db.runBatch { batch ->
                targetSeats.forEach { seat ->
                    batch.update(
                        db.collection("live_rooms").document(roomId).collection("seats").document(seat.id),
                        mapOf(
                            "guestId" to "",
                            "guestName" to "",
                            "guestAvatarUrl" to "",
                            "seatStatus" to targetStatus,
                            "micMuted" to false,
                            "cameraEnabled" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(targetSeats.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSeatMic(roomId: String, seatId: String, mute: Boolean): Result<Unit> {
        val path = "live_rooms/$roomId/seats/$seatId"
        return try {
            val uid = requireUserId()
            val roomSnap = db.collection("live_rooms").document(roomId).get().await()
            require(roomSnap.getString("hostId") == uid) {
                "Only the Host can control seat microphones"
            }
            db.document(path).update(
                mapOf(
                    "micMuted" to mute,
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

    suspend fun toggleSeatCamera(roomId: String, seatId: String, enabled: Boolean): Result<Unit> {
        val path = "live_rooms/$roomId/seats/$seatId"
        return try {
            val uid = requireUserId()
            val roomSnap = db.collection("live_rooms").document(roomId).get().await()
            require(roomSnap.getString("hostId") == uid) {
                "Only the Host can turn guest video cameras ON or OFF"
            }
            db.document(path).update(
                mapOf(
                    "cameraEnabled" to enabled,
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

    suspend fun updateHostMicMuted(roomId: String, muted: Boolean): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            requireUserId()
            db.collection("live_rooms").document(roomId).update(
                mapOf(
                    "hostMicMuted" to muted,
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

    suspend fun updateHostCameraEnabled(roomId: String, enabled: Boolean): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            requireUserId()
            db.collection("live_rooms").document(roomId).update(
                mapOf(
                    "hostCameraEnabled" to enabled,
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

    suspend fun requestAudioCall(
        roomId: String,
        caller: UserProfile,
        requestedSeatId: String = "",
        requestedSeatIndex: Long = -1L
    ): Result<Unit> {
        val uid = caller.userId.ifBlank { auth.currentUser?.uid.orEmpty() }
        val path = "live_rooms/$roomId/audio_calls/$uid"
        return try {
            val authUid = requireUserId()
            val roomRef = db.collection("live_rooms").document(roomId)
            val callRef = roomRef.collection("audio_calls").document(authUid)
            val cleanSeatId = requestedSeatId.trim().take(64)
            val cleanSeatIndex = requestedSeatIndex.coerceIn(-1L, 99L)
            val photoUrl = caller.originalLivePhotoUrl.ifBlank { caller.avatarUrl }.take(74_000)

            db.runTransaction { tx ->
                val roomSnap = tx.get(roomRef)
                if (!roomSnap.exists() || roomSnap.getString("status") != "LIVE") {
                    throw IllegalStateException("This room is no longer live")
                }
                val blockedIds = (roomSnap.get("blockedUserIds") as? List<*>)
                    ?.mapNotNull { it as? String }
                    .orEmpty()
                if (authUid in blockedIds) {
                    throw IllegalStateException("You are blocked from this room")
                }
                val nowMs = System.currentTimeMillis()
                val kickedUntil = ((roomSnap.get("kickedUntilByUser") as? Map<*, *>)
                    ?.get(authUid) as? Number)?.toLong() ?: 0L
                if (kickedUntil > nowMs) {
                    throw IllegalStateException("You were removed from this room")
                }

                val existingCall = tx.get(callRef)
                val currentStatus = existingCall.getString("callStatus").orEmpty()
                if (existingCall.exists() && currentStatus == "RINGING") {
                    tx.update(
                        callRef,
                        mapOf(
                            "requestedSeatId" to cleanSeatId,
                            "requestedSeatIndex" to cleanSeatIndex,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    tx.set(
                        callRef,
                        mapOf(
                            "roomId" to roomId,
                            "callerId" to authUid,
                            "callerName" to caller.displayName.ifBlank { "Live Caller" }.take(60),
                            "callerStarId" to caller.starId.take(32),
                            "callerAvatarUrl" to photoUrl,
                            "callStatus" to "RINGING",
                            "micMuted" to false,
                            "hostEnabled" to false,
                            "requestedSeatId" to cleanSeatId,
                            "requestedSeatIndex" to cleanSeatIndex,
                            "requestedAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun attendAudioCall(roomId: String, call: LiveAudioCall): Result<Unit> {
        val path = "live_rooms/$roomId/audio_calls/${call.callerId}"
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("live_rooms").document(roomId)
            val callRef = roomRef.collection("audio_calls").document(call.callerId)
            val msgRef = roomRef.collection("messages").document()
            val allSeatsSnap = roomRef.collection("seats")
                .orderBy("seatIndex", Query.Direction.ASCENDING)
                .get()
                .await()
            val seatRefs = allSeatsSnap.documents.map { it.reference }
            val callerSnap = db.collection("users").document(call.callerId).get().await()
            val callerAvatar = callerSnap.getString("originalLivePhotoUrl")
                ?.ifBlank { callerSnap.getString("avatarUrl") }
                ?.ifBlank { call.callerAvatarUrl }
                ?: call.callerAvatarUrl

            db.runTransaction { tx ->
                val roomSnap = tx.get(roomRef)
                if (!roomSnap.exists() || roomSnap.getString("status") != "LIVE") {
                    throw IllegalStateException("This room is no longer live")
                }
                require(roomSnap.getString("hostId") == uid) {
                    "Only the Host can approve incoming calls or seat requests"
                }
                val seatSnaps = seatRefs.map { tx.get(it) }
                val alreadySeated = seatSnaps.any {
                    it.getString("seatStatus") == "OCCUPIED" && it.getString("guestId") == call.callerId
                }

                tx.update(
                    callRef,
                    mapOf(
                        "callStatus" to "ON_AIR",
                        "hostEnabled" to true,
                        "micMuted" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    roomRef,
                    mapOf(
                        "approvedSeatUserIds" to FieldValue.arrayUnion(call.callerId),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                var placedSeatIdx: Long? = null
                if (!alreadySeated) {
                    val preferredSnap = if (call.requestedSeatId.isNotBlank()) {
                        seatSnaps.firstOrNull { snap ->
                            snap.id == call.requestedSeatId &&
                                (snap.getString("seatStatus") == "OPEN" ||
                                    (snap.getString("seatStatus") == "INVITED" && snap.getString("guestId") == call.callerId))
                        }
                    } else null
                    val targetSeatSnap = preferredSnap ?: seatSnaps.firstOrNull { snap ->
                        snap.getString("seatStatus") == "OPEN" ||
                            (snap.getString("seatStatus") == "INVITED" && snap.getString("guestId") == call.callerId)
                    }
                    if (targetSeatSnap != null) {
                        placedSeatIdx = targetSeatSnap.getLong("seatIndex")
                        tx.update(
                            targetSeatSnap.reference,
                            mapOf(
                                "guestId" to call.callerId,
                                "guestName" to call.callerName.ifBlank { "Guest" }.take(60),
                                "guestAvatarUrl" to callerAvatar.take(74_000),
                                "seatStatus" to "OCCUPIED",
                                "micMuted" to false,
                                "cameraEnabled" to false,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }

                val roomType = roomSnap.getString("roomType") ?: "LIVE"
                val displaySeat = placedSeatIdx?.let {
                    if (roomType != "LIVE") it + 2 else it + 1
                }
                val joinText = if (displaySeat != null) {
                    "Host approved ${call.callerName} to enter Seat #$displaySeat!"
                } else {
                    "Host approved ${call.callerName} for live audio call!"
                }
                tx.set(
                    msgRef,
                    mapOf(
                        "roomId" to roomId,
                        "senderId" to uid,
                        "senderName" to "Host Approval",
                        "senderStarId" to "HOST",
                        "text" to joinText.take(300),
                        "messageType" to "SYSTEM",
                        "giftCoins" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun attendAllRingingCalls(roomId: String, calls: List<LiveAudioCall>): Result<Unit> {
        val path = "live_rooms/$roomId/audio_calls"
        return try {
            val uid = requireUserId()
            val ringing = calls.filter { it.callStatus == "RINGING" }
            if (ringing.isEmpty()) return Result.success(Unit)
            val roomRef = db.collection("live_rooms").document(roomId)
            val allSeatsSnap = roomRef.collection("seats")
                .orderBy("seatIndex", Query.Direction.ASCENDING)
                .get()
                .await()
            val seatRefs = allSeatsSnap.documents.map { it.reference }

            db.runTransaction { tx ->
                val roomSnap = tx.get(roomRef)
                require(roomSnap.getString("hostId") == uid) {
                    "Only the Host can approve incoming calls"
                }
                val seatSnaps = seatRefs.map { tx.get(it) }.toMutableList()
                val claimedSeatIds = mutableSetOf<String>()

                ringing.forEach { call ->
                    tx.update(
                        roomRef.collection("audio_calls").document(call.callerId),
                        mapOf(
                            "callStatus" to "ON_AIR",
                            "hostEnabled" to true,
                            "micMuted" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    val alreadySeated = seatSnaps.any {
                        it.getString("seatStatus") == "OCCUPIED" && it.getString("guestId") == call.callerId
                    }
                    if (!alreadySeated) {
                        val preferred = if (call.requestedSeatId.isNotBlank()) {
                            seatSnaps.firstOrNull {
                                it.id == call.requestedSeatId &&
                                    it.id !in claimedSeatIds &&
                                    it.getString("seatStatus") == "OPEN"
                            }
                        } else null
                        val openSeat = preferred ?: seatSnaps.firstOrNull {
                            it.id !in claimedSeatIds && it.getString("seatStatus") == "OPEN"
                        }
                        if (openSeat != null) {
                            claimedSeatIds.add(openSeat.id)
                            tx.update(
                                openSeat.reference,
                                mapOf(
                                    "guestId" to call.callerId,
                                    "guestName" to call.callerName.ifBlank { "Guest" }.take(60),
                                    "guestAvatarUrl" to call.callerAvatarUrl.take(74_000),
                                    "seatStatus" to "OCCUPIED",
                                    "micMuted" to false,
                                    "cameraEnabled" to false,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        }
                    }
                }
                val approvedArray = ringing.map { it.callerId }.toTypedArray()
                tx.update(
                    roomRef,
                    mapOf(
                        "approvedSeatUserIds" to FieldValue.arrayUnion(*approvedArray),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    roomRef.collection("messages").document(),
                    mapOf(
                        "roomId" to roomId,
                        "senderId" to uid,
                        "senderName" to "Host Approval",
                        "senderStarId" to "HOST",
                        "text" to "Host approved ${ringing.size} caller(s) to join!",
                        "messageType" to "SYSTEM",
                        "giftCoins" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun rejectAudioCall(roomId: String, callerId: String, callerName: String = ""): Result<Unit> {
        val path = "live_rooms/$roomId/audio_calls/$callerId"
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("live_rooms").document(roomId)
            val callRef = roomRef.collection("audio_calls").document(callerId)
            val heldSeatsSnap = roomRef.collection("seats")
                .whereEqualTo("guestId", callerId)
                .get()
                .await()
            val heldSeatRefs = heldSeatsSnap.documents.map { it.reference }
            val msgRef = roomRef.collection("messages").document()

            db.runTransaction { tx ->
                val roomSnap = tx.get(roomRef)
                require(roomSnap.getString("hostId") == uid) {
                    "Only the Host can reject call or seat requests"
                }
                val callSnap = tx.get(callRef)
                val seatSnaps = heldSeatRefs.map { tx.get(it) }
                if (callSnap.exists()) {
                    tx.update(
                        callRef,
                        mapOf(
                            "callStatus" to "REJECTED",
                            "hostEnabled" to false,
                            "micMuted" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                seatSnaps.forEach { seatSnap ->
                    if (seatSnap.exists() && seatSnap.getString("guestId") == callerId) {
                        tx.update(
                            seatSnap.reference,
                            mapOf(
                                "guestId" to "",
                                "guestName" to "",
                                "guestAvatarUrl" to "",
                                "seatStatus" to "OPEN",
                                "micMuted" to false,
                                "cameraEnabled" to false,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                tx.update(
                    roomRef,
                    mapOf(
                        "approvedSeatUserIds" to FieldValue.arrayRemove(callerId),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val cleanName = callerName.trim()
                    .ifBlank { callSnap.getString("callerName").orEmpty() }
                    .ifBlank { "User" }
                    .take(60)
                tx.set(
                    msgRef,
                    mapOf(
                        "roomId" to roomId,
                        "senderId" to uid,
                        "senderName" to "Host Approval",
                        "senderStarId" to "HOST",
                        "text" to "Host rejected $cleanName's request.".take(300),
                        "messageType" to "SYSTEM",
                        "giftCoins" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setAudioCallActiveState(roomId: String, callerId: String, turnOn: Boolean): Result<Unit> {
        val path = "live_rooms/$roomId/audio_calls/$callerId"
        return try {
            val uid = requireUserId()
            val roomSnap = db.collection("live_rooms").document(roomId).get().await()
            require(roomSnap.getString("hostId") == uid) {
                "Only the Host can control caller ON AIR / HOLD state"
            }
            db.document(path).update(
                mapOf(
                    "callStatus" to if (turnOn) "ON_AIR" else "HOLD",
                    "hostEnabled" to turnOn,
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

    suspend fun toggleAudioCallMic(roomId: String, callerId: String, mute: Boolean): Result<Unit> {
        val path = "live_rooms/$roomId/audio_calls/$callerId"
        return try {
            val uid = requireUserId()
            val roomSnap = db.collection("live_rooms").document(roomId).get().await()
            require(roomSnap.getString("hostId") == uid) {
                "Only the Host can mute or unmute caller microphones"
            }
            db.document(path).update(
                mapOf(
                    "micMuted" to mute,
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

    suspend fun cutAudioCall(roomId: String, callerId: String): Result<Unit> {
        val path = "live_rooms/$roomId/audio_calls/$callerId"
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("live_rooms").document(roomId)
            val callRef = roomRef.collection("audio_calls").document(callerId)
            val heldSeatsSnap = roomRef.collection("seats")
                .whereEqualTo("guestId", callerId)
                .get()
                .await()
            val heldSeatRefs = heldSeatsSnap.documents.map { it.reference }

            db.runTransaction { tx ->
                val roomSnap = tx.get(roomRef)
                val hostId = roomSnap.getString("hostId").orEmpty()
                if (uid != hostId && uid != callerId) {
                    throw IllegalStateException("Only the Host can disconnect another user's call")
                }
                val callSnap = tx.get(callRef)
                val seatSnaps = heldSeatRefs.map { tx.get(it) }
                val isHostRejectingRinging = uid == hostId && callSnap.getString("callStatus") == "RINGING"

                if (callSnap.exists()) {
                    tx.update(
                        callRef,
                        mapOf(
                            "callStatus" to if (isHostRejectingRinging) "REJECTED" else "ENDED",
                            "hostEnabled" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                if (uid == hostId) {
                    seatSnaps.forEach { seatSnap ->
                        if (seatSnap.exists() && seatSnap.getString("guestId") == callerId) {
                            tx.update(
                                seatSnap.reference,
                                mapOf(
                                    "guestId" to "",
                                    "guestName" to "",
                                    "guestAvatarUrl" to "",
                                    "seatStatus" to "OPEN",
                                    "micMuted" to false,
                                    "cameraEnabled" to false,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        }
                    }
                    tx.update(
                        roomRef,
                        mapOf(
                            "approvedSeatUserIds" to FieldValue.arrayRemove(callerId),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cutAllAudioCalls(roomId: String, calls: List<LiveAudioCall>): Result<Unit> {
        val path = "live_rooms/$roomId/audio_calls"
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("live_rooms").document(roomId)
            val roomSnap = roomRef.get().await()
            require(roomSnap.getString("hostId") == uid) {
                "Only the Host can cut all calls"
            }
            val active = calls.filter { it.callStatus != "ENDED" && it.callStatus != "REJECTED" }
            if (active.isEmpty()) return Result.success(Unit)
            val seatsSnap = roomRef.collection("seats").get().await()
            val activeCallerIds = active.map { it.callerId }.toSet()

            db.runBatch { batch ->
                active.forEach { call ->
                    batch.update(
                        roomRef.collection("audio_calls").document(call.callerId),
                        mapOf(
                            "callStatus" to if (call.callStatus == "RINGING") "REJECTED" else "ENDED",
                            "hostEnabled" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                seatsSnap.documents.forEach { seatDoc ->
                    if (seatDoc.getString("guestId") in activeCallerIds) {
                        batch.update(
                            seatDoc.reference,
                            mapOf(
                                "guestId" to "",
                                "guestName" to "",
                                "guestAvatarUrl" to "",
                                "seatStatus" to "OPEN",
                                "micMuted" to false,
                                "cameraEnabled" to false,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                batch.update(
                    roomRef,
                    mapOf(
                        "approvedSeatUserIds" to emptyList<String>(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateModerationList(
        roomId: String,
        field: String,
        targetUid: String,
        add: Boolean
    ): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            val uid = requireUserId()
            val roomSnap = db.collection("live_rooms").document(roomId).get().await()
            require(roomSnap.getString("hostId") == uid) {
                "Only the Host can manage room moderation"
            }
            require(field in listOf("mutedUserIds", "blockedUserIds", "moderatorIds"))
            val op = if (add) FieldValue.arrayUnion(targetUid) else FieldValue.arrayRemove(targetUid)
            db.collection("live_rooms").document(roomId).update(
                mapOf(
                    field to op,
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

    suspend fun kickOrBlockUser(
        roomId: String,
        targetUid: String,
        targetName: String,
        option: RoomKickOption
    ): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            val callerUid = requireUserId()
            require(targetUid.isNotBlank()) { "Target user ID missing" }
            val roomRef = db.collection("live_rooms").document(roomId)
            val heldSeatsSnap = roomRef.collection("seats")
                .whereEqualTo("guestId", targetUid)
                .get()
                .await()
            val heldSeatRefs = heldSeatsSnap.documents.map { it.reference }
            val callRef = roomRef.collection("audio_calls").document(targetUid)
            val msgRef = roomRef.collection("messages").document()

            db.runTransaction { tx ->
                val roomSnap = tx.get(roomRef)
                if (!roomSnap.exists()) {
                    throw IllegalStateException("Room not found")
                }
                val hostId = roomSnap.getString("hostId").orEmpty()
                if (callerUid != hostId) {
                    throw IllegalStateException("Only the Host can remove or block users")
                }
                if (targetUid == hostId) {
                    throw IllegalArgumentException("Host cannot be removed from their own room")
                }
                val callSnap = tx.get(callRef)
                val seatSnaps = heldSeatRefs.map { tx.get(it) }

                seatSnaps.forEach { seatSnap ->
                    if (seatSnap.exists() && seatSnap.getString("guestId") == targetUid) {
                        tx.update(
                            seatSnap.reference,
                            mapOf(
                                "guestId" to "",
                                "guestName" to "",
                                "guestAvatarUrl" to "",
                                "seatStatus" to "OPEN",
                                "micMuted" to false,
                                "cameraEnabled" to false,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }

                if (callSnap.exists() && callSnap.getString("callStatus") !in listOf("ENDED", "REJECTED")) {
                    tx.update(
                        callRef,
                        mapOf(
                            "callStatus" to "ENDED",
                            "hostEnabled" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                val nowMs = System.currentTimeMillis()
                val currentKicks = (roomSnap.get("kickedUntilByUser") as? Map<*, *>)
                    ?.entries
                    ?.mapNotNull { entry ->
                        val k = entry.key as? String
                        val v = (entry.value as? Number)?.toLong()
                        if (!k.isNullOrBlank() && v != null && v > nowMs && k != targetUid) {
                            k to v
                        } else {
                            null
                        }
                    }
                    ?.sortedByDescending { it.second }
                    ?.take(195)
                    ?.toMap(mutableMapOf())
                    ?: mutableMapOf()

                val updates = mutableMapOf<String, Any>(
                    "approvedSeatUserIds" to FieldValue.arrayRemove(targetUid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (option.isPermanent) {
                    updates["blockedUserIds"] = FieldValue.arrayUnion(targetUid)
                    updates["kickedUntilByUser"] = currentKicks
                    updates["moderatorIds"] = FieldValue.arrayRemove(targetUid)
                } else {
                    currentKicks[targetUid] = nowMs + option.durationMillis
                    updates["kickedUntilByUser"] = currentKicks
                }
                tx.update(roomRef, updates)

                val cleanName = targetName.trim().ifBlank { "Guest" }.take(60)
                tx.set(
                    msgRef,
                    mapOf(
                        "roomId" to roomId,
                        "senderId" to callerUid,
                        "senderName" to "Host Control",
                        "senderStarId" to "HOST",
                        "text" to "$cleanName was removed (${option.label})".take(300),
                        "messageType" to "SYSTEM",
                        "giftCoins" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun allowUserBack(
        roomId: String,
        targetUid: String,
        targetName: String
    ): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            val callerUid = requireUserId()
            require(targetUid.isNotBlank()) { "Target user ID missing" }
            val roomRef = db.collection("live_rooms").document(roomId)
            val msgRef = roomRef.collection("messages").document()
            db.runTransaction { tx ->
                val roomSnap = tx.get(roomRef)
                if (!roomSnap.exists()) throw IllegalStateException("Room not found")
                if (roomSnap.getString("hostId") != callerUid) {
                    throw IllegalStateException("Only the Host can allow removed users back")
                }
                val nowMs = System.currentTimeMillis()
                val updatedKicks = (roomSnap.get("kickedUntilByUser") as? Map<*, *>)
                    ?.entries
                    ?.mapNotNull { entry ->
                        val k = entry.key as? String
                        val v = (entry.value as? Number)?.toLong()
                        if (!k.isNullOrBlank() && v != null && v > nowMs && k != targetUid) {
                            k to v
                        } else {
                            null
                        }
                    }
                    ?.toMap()
                    ?: emptyMap()
                tx.update(
                    roomRef,
                    mapOf(
                        "blockedUserIds" to FieldValue.arrayRemove(targetUid),
                        "kickedUntilByUser" to updatedKicks,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val cleanName = targetName.trim().ifBlank { "Guest" }.take(60)
                tx.set(
                    msgRef,
                    mapOf(
                        "roomId" to roomId,
                        "senderId" to callerUid,
                        "senderName" to "Room Control",
                        "senderStarId" to "MOD",
                        "text" to "$cleanName is allowed back in the room".take(300),
                        "messageType" to "SYSTEM",
                        "giftCoins" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRoomLock(
        roomId: String,
        locked: Boolean,
        password: String,
        privateTwoUserOnly: Boolean,
        resetUnlockedUsers: Boolean = false
    ): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            requireUserId()
            val cleanPassword = password.trim().take(32)
            if (locked) {
                require(cleanPassword.isNotEmpty()) { "Enter a password to lock this room" }
            }
            val updates = mutableMapOf<String, Any>(
                "roomLocked" to locked,
                "roomPassword" to if (locked) cleanPassword else "",
                "privateTwoUserOnly" to (locked && privateTwoUserOnly),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!locked || resetUnlockedUsers) {
                updates["unlockedUserIds"] = emptyList<String>()
            }
            db.collection("live_rooms").document(roomId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRoomMoreOptions(
        roomId: String,
        options: RoomMoreOptions
    ): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            requireUserId()
            db.collection("live_rooms").document(roomId).update(
                mapOf(
                    "allowAudienceGifts" to options.allowAudienceGifts,
                    "invisibleSpectators" to options.invisibleSpectators,
                    "momiSpeaksInPublicChat" to options.momiSpeaksInPublicChat,
                    "liveAssistantName" to options.liveAssistantName.trim().ifBlank { "Star Assistant" }.take(60),
                    "liveEventTitle" to options.liveEventTitle.trim().take(80),
                    "streamQuality" to options.streamQuality.trim().ifBlank { "HD 720p" }.take(40),
                    "streamIntroduction" to options.streamIntroduction.trim().take(240),
                    "speechFilterMode" to options.speechFilterMode.trim().ifBlank { "Natural" }.take(40),
                    "noiseSuppression" to options.noiseSuppression,
                    "autoGreetingSpeech" to options.autoGreetingSpeech,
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

    suspend fun unlockRoomWithPassword(
        roomId: String,
        enteredPassword: String
    ): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            val uid = requireUserId()
            val cleanInput = enteredPassword.trim()
            require(cleanInput.isNotEmpty()) { "Please enter room password" }
            val roomRef = db.collection("live_rooms").document(roomId)
            db.runTransaction { tx ->
                val snap = tx.get(roomRef)
                require(snap.exists()) { "Room not found" }
                require(snap.getString("status") == "LIVE") { "Room has ended" }
                val isLocked = snap.getBoolean("roomLocked") ?: false
                val hostId = snap.getString("hostId") ?: ""
                if (!isLocked || hostId == uid) return@runTransaction
                val expectedPassword = snap.getString("roomPassword") ?: ""
                require(cleanInput == expectedPassword) { "Incorrect password" }
                val twoUserLimit = snap.getBoolean("privateTwoUserOnly") ?: false
                val currentUnlocked = (snap.get("unlockedUserIds") as? List<*>)
                    ?.mapNotNull { it as? String }
                    .orEmpty()
                if (twoUserLimit && uid !in currentUnlocked && currentUnlocked.isNotEmpty()) {
                    throw IllegalStateException("Room is full (2-User Private Lock: Host + 1 user only)")
                }
                if (uid !in currentUnlocked) {
                    tx.update(
                        roomRef,
                        mapOf(
                            "unlockedUserIds" to (currentUnlocked + uid),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun startPkBattle(
        roomId: String,
        pkMode: String,
        opponentId: String,
        opponentName: String,
        opponentAvatarUrl: String,
        opponentRoomId: String,
        pkLabel: String,
        durationMinutes: Int
    ): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            val uid = requireUserId()
            val cleanMode = if (pkMode == "VIDEO") "VIDEO" else "AUDIO"
            val cleanName = opponentName.trim().ifBlank { "Challenger" }.take(60)
            val cleanLabel = pkLabel.trim().ifBlank { if (cleanMode == "VIDEO") "Video PK" else "Audio PK" }.take(60)
            val endsAt = System.currentTimeMillis() + durationMinutes.coerceIn(1, 15) * 60_000L
            val roomRef = db.collection("live_rooms").document(roomId)
            val msgRef = roomRef.collection("messages").document()

            db.runBatch { batch ->
                batch.update(
                    roomRef,
                    mapOf(
                        "pkActive" to true,
                        "pkMode" to cleanMode,
                        "pkOpponentId" to opponentId.take(128),
                        "pkOpponentName" to cleanName,
                        "pkOpponentAvatarUrl" to opponentAvatarUrl.take(74_000),
                        "pkOpponentRoomId" to opponentRoomId.take(128),
                        "pkLabel" to cleanLabel,
                        "pkLeftScore" to 0L,
                        "pkRightScore" to 0L,
                        "pkLeftLikes" to 0L,
                        "pkLeftDislikes" to 0L,
                        "pkRightLikes" to 0L,
                        "pkRightDislikes" to 0L,
                        "pkUserReactions" to emptyMap<String, String>(),
                        "pkEndsAtMillis" to endsAt,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    msgRef,
                    mapOf(
                        "roomId" to roomId,
                        "senderId" to uid,
                        "senderName" to "PK Arena",
                        "senderStarId" to "PK",
                        "text" to "$cleanLabel started against $cleanName (${durationMinutes}m)!",
                        "messageType" to "SYSTEM",
                        "giftCoins" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun getPkHistory(roomId: String): Flow<List<PkBattleRecord>> =
        db.collection("live_rooms").document(roomId)
            .collection("pk_history")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(10)
            .snapshots()
            .map { snap ->
                snap.toObjects(PkBattleRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    suspend fun endPkBattle(
        roomId: String,
        summaryText: String = "PK Battle finished!",
        leftTopSenderName: String = "",
        leftTopSenderPoints: Long = 0L,
        rightTopSenderName: String = "",
        rightTopSenderPoints: Long = 0L
    ): Result<PkBattleRecord> {
        val path = "live_rooms/$roomId"
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("live_rooms").document(roomId)
            val snap = roomRef.get().await()
            val hostId = (snap.getString("hostId") ?: uid).take(128)
            val hostName = (snap.getString("hostName") ?: "Host").take(60)
            val hostAvatar = (snap.getString("hostAvatarUrl") ?: "").take(74_000)
            val roomTitle = (snap.getString("title") ?: "").take(100)
            val rawRoomType = snap.getString("roomType") ?: "LIVE"
            val roomType = if (rawRoomType in listOf("LIVE", "PARTY_VIDEO", "PARTY_VOICE")) rawRoomType else "LIVE"
            val rawPkMode = snap.getString("pkMode") ?: if (roomType == "LIVE") "VIDEO" else "AUDIO"
            val pkMode = if (rawPkMode in listOf("VIDEO", "AUDIO", "")) rawPkMode else "VIDEO"
            val oppId = (snap.getString("pkOpponentId") ?: "").take(128)
            val oppName = (snap.getString("pkOpponentName") ?: "Challenger").take(60)
            val oppAvatar = (snap.getString("pkOpponentAvatarUrl") ?: "").take(74_000)
            val pkLabel = (snap.getString("pkLabel") ?: "PK Battle").take(60)
            val leftScore = (snap.getLong("pkLeftScore") ?: 0L).coerceAtLeast(0L)
            val rightScore = (snap.getLong("pkRightScore") ?: 0L).coerceAtLeast(0L)

            val isDraw = leftScore == rightScore
            val leftWon = leftScore > rightScore
            val rightWon = rightScore > leftScore

            val winnerId = when {
                leftWon -> hostId
                rightWon -> oppId
                else -> ""
            }.take(128)
            val winnerName = when {
                leftWon -> hostName
                rightWon -> oppName
                else -> "Draw"
            }.take(60)
            val loserId = when {
                leftWon -> oppId
                rightWon -> hostId
                else -> ""
            }.take(128)
            val loserName = when {
                leftWon -> oppName
                rightWon -> hostName
                else -> ""
            }.take(60)

            val winnerDiamonds = (if (isDraw) maxOf(60L, leftScore / 8L) else maxOf(100L, maxOf(leftScore, rightScore) / 5L))
                .coerceAtMost(50_000L)
            val loserDiamonds = (if (isDraw) maxOf(60L, leftScore / 8L) else maxOf(25L, minOf(leftScore, rightScore) / 10L))
                .coerceAtMost(25_000L)
            val winnerPkPoints = if (isDraw) 100L else 200L + (maxOf(leftScore, rightScore) / 10L)
            val loserPkPoints = if (isDraw) 100L else 50L + (minOf(leftScore, rightScore) / 20L)

            val hostDiamondsDelta = if (leftWon) winnerDiamonds else loserDiamonds
            val hostPointsDelta = if (leftWon) winnerPkPoints else loserPkPoints
            val oppDiamondsDelta = if (rightWon) winnerDiamonds else loserDiamonds
            val oppPointsDelta = if (rightWon) winnerPkPoints else loserPkPoints

            val finalSummary = when {
                leftWon -> "$hostName WON ($leftScore vs $rightScore) • $oppName LOST"
                rightWon -> "$oppName WON ($rightScore vs $leftScore) • $hostName LOST"
                else -> "Draw ($leftScore vs $rightScore)"
            }.take(200)

            val hostUserRef = db.collection("users").document(hostId)
            val hostSnap = hostUserRef.get().await()
            val hasDistinctOpp = oppId.isNotBlank() && oppId != hostId && oppId != "pk_match_arena"
            val oppUserRef = if (hasDistinctOpp) db.collection("users").document(oppId) else null
            val oppSnap = oppUserRef?.get()?.await()

            val prevHostWins = hostSnap.getLong("pkWinsCount") ?: (snap.getLong("hostPkWins") ?: 0L)
            val prevHostLosses = hostSnap.getLong("pkLossesCount") ?: (snap.getLong("hostPkLosses") ?: 0L)
            val prevHostPkPts = hostSnap.getLong("pkTotalPoints") ?: 0L
            val prevHostDiamonds = hostSnap.getLong("diamonds") ?: 0L
            val prevHostXp = hostSnap.getLong("xpPoints") ?: 0L

            val nextHostWins = prevHostWins + if (leftWon) 1L else 0L
            val nextHostLosses = prevHostLosses + if (rightWon) 1L else 0L
            val nextMatchesPlayed = maxOf(
                (snap.getLong("pkMatchesPlayed") ?: 0L) + 1L,
                nextHostWins + nextHostLosses
            )

            val cleanLeftSender = leftTopSenderName.trim().take(60)
            val cleanLeftSenderPts = leftTopSenderPoints.coerceAtLeast(0L)
            val cleanRightSender = rightTopSenderName.trim().take(60)
            val cleanRightSenderPts = rightTopSenderPoints.coerceAtLeast(0L)

            val historyRef = roomRef.collection("pk_history").document()
            val msgRef = roomRef.collection("messages").document()
            val hostTxRef = db.collection("transactions").document()
            val oppTxRef = db.collection("transactions").document()

            val recordMap = mapOf(
                "roomId" to roomId,
                "roomTitle" to roomTitle,
                "roomType" to roomType,
                "pkMode" to pkMode,
                "hostId" to hostId,
                "hostName" to hostName,
                "hostAvatarUrl" to hostAvatar,
                "opponentId" to oppId,
                "opponentName" to oppName,
                "opponentAvatarUrl" to oppAvatar,
                "pkLabel" to pkLabel,
                "leftScore" to leftScore,
                "rightScore" to rightScore,
                "winnerId" to winnerId,
                "winnerName" to winnerName,
                "loserId" to loserId,
                "loserName" to loserName,
                "isDraw" to isDraw,
                "leftTopSenderName" to cleanLeftSender,
                "leftTopSenderPoints" to cleanLeftSenderPts,
                "rightTopSenderName" to cleanRightSender,
                "rightTopSenderPoints" to cleanRightSenderPts,
                "rewardCoinsAwarded" to winnerDiamonds,
                "rewardPointsAwarded" to winnerPkPoints,
                "summaryText" to finalSummary,
                "createdAt" to FieldValue.serverTimestamp()
            )

            db.runBatch { batch ->
                batch.set(historyRef, recordMap)
                batch.update(
                    roomRef,
                    mapOf(
                        "pkActive" to false,
                        "pkMode" to "",
                        "pkEndsAtMillis" to 0L,
                        "hostPkWins" to nextHostWins,
                        "hostPkLosses" to nextHostLosses,
                        "pkMatchesPlayed" to nextMatchesPlayed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    msgRef,
                    mapOf(
                        "roomId" to roomId,
                        "senderId" to uid,
                        "senderName" to "PK Arena",
                        "senderStarId" to "PK",
                        "text" to "PK Ended ($pkLabel): $finalSummary • Payout +$winnerDiamonds Coins",
                        "messageType" to "SYSTEM",
                        "giftCoins" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                if (hostSnap.exists()) {
                    batch.update(
                        hostUserRef,
                        mapOf(
                            "pkWinsCount" to nextHostWins,
                            "pkLossesCount" to nextHostLosses,
                            "pkTotalPoints" to (prevHostPkPts + hostPointsDelta),
                            "diamonds" to (prevHostDiamonds + hostDiamondsDelta),
                            "xpPoints" to (prevHostXp + (hostPointsDelta / 2L).coerceAtLeast(10L)),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    batch.set(
                        hostTxRef,
                        mapOf(
                            "userId" to hostId,
                            "counterpartyId" to oppId.ifBlank { hostId },
                            "roomId" to roomId,
                            "type" to "PK_REWARD",
                            "coinsDelta" to hostPointsDelta,
                            "diamondsDelta" to hostDiamondsDelta,
                            "amountUsd" to 0.0,
                            "description" to "${if (leftWon) "PK WIN" else if (isDraw) "PK DRAW" else "PK MATCH"} Payout ($pkLabel): +$hostDiamondsDelta Coins & +$hostPointsDelta PK Pts".take(200),
                            "status" to "COMPLETED",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                if (oppUserRef != null && oppSnap != null && oppSnap.exists()) {
                    val prevOppWins = oppSnap.getLong("pkWinsCount") ?: 0L
                    val prevOppLosses = oppSnap.getLong("pkLossesCount") ?: 0L
                    val prevOppPkPts = oppSnap.getLong("pkTotalPoints") ?: 0L
                    val prevOppDiamonds = oppSnap.getLong("diamonds") ?: 0L
                    val prevOppXp = oppSnap.getLong("xpPoints") ?: 0L
                    batch.update(
                        oppUserRef,
                        mapOf(
                            "pkWinsCount" to (prevOppWins + if (rightWon) 1L else 0L),
                            "pkLossesCount" to (prevOppLosses + if (leftWon) 1L else 0L),
                            "pkTotalPoints" to (prevOppPkPts + oppPointsDelta),
                            "diamonds" to (prevOppDiamonds + oppDiamondsDelta),
                            "xpPoints" to (prevOppXp + (oppPointsDelta / 2L).coerceAtLeast(10L)),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    batch.set(
                        oppTxRef,
                        mapOf(
                            "userId" to oppId,
                            "counterpartyId" to hostId,
                            "roomId" to roomId,
                            "type" to "PK_REWARD",
                            "coinsDelta" to oppPointsDelta,
                            "diamondsDelta" to oppDiamondsDelta,
                            "amountUsd" to 0.0,
                            "description" to "${if (rightWon) "PK WIN" else if (isDraw) "PK DRAW" else "PK MATCH"} Payout ($pkLabel): +$oppDiamondsDelta Coins & +$oppPointsDelta PK Pts".take(200),
                            "status" to "COMPLETED",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()

            Result.success(
                PkBattleRecord(
                    id = historyRef.id,
                    roomId = roomId,
                    roomTitle = roomTitle,
                    roomType = roomType,
                    pkMode = pkMode,
                    hostId = hostId,
                    hostName = hostName,
                    hostAvatarUrl = hostAvatar,
                    opponentId = oppId,
                    opponentName = oppName,
                    opponentAvatarUrl = oppAvatar,
                    pkLabel = pkLabel,
                    leftScore = leftScore,
                    rightScore = rightScore,
                    winnerId = winnerId,
                    winnerName = winnerName,
                    loserId = loserId,
                    loserName = loserName,
                    isDraw = isDraw,
                    leftTopSenderName = cleanLeftSender,
                    leftTopSenderPoints = cleanLeftSenderPts,
                    rightTopSenderName = cleanRightSender,
                    rightTopSenderPoints = cleanRightSenderPts,
                    rewardCoinsAwarded = winnerDiamonds,
                    rewardPointsAwarded = winnerPkPoints,
                    summaryText = finalSummary
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private fun currentDayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun observeUserLuckyPlays(userId: String): Flow<List<LuckyPlayRecord>> =
        db.collection("users").document(userId)
            .collection("lucky_plays")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(40)
            .snapshots()
            .map { snap ->
                snap.toObjects(LuckyPlayRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    private fun rollLuckyReturn(
        totalCost: Long,
        maxMultiplier: Long,
        winChancePercent: Long
    ): Pair<Long, String> {
        val safeChance = winChancePercent.coerceIn(1L, 100L).toInt()
        if (Random.nextInt(100) >= safeChance) {
            return 0L to "GOOD LUCK"
        }
        val safeMax = maxMultiplier.coerceIn(2L, 500L)
        val roll = Random.nextInt(1000)
        return when {
            roll < 4 -> (totalCost * safeMax) to "${safeMax}x JACKPOT"
            roll < 15 -> {
                val m = minOf(25L, safeMax)
                (totalCost * m) to "${m}x SUPER"
            }
            roll < 45 -> {
                val m = minOf(10L, safeMax)
                (totalCost * m) to "${m}x LUCKY"
            }
            roll < 110 -> {
                val m = minOf(5L, safeMax)
                (totalCost * m) to "${m}x WIN"
            }
            roll < 250 -> (totalCost * 2L) to "2x DOUBLE"
            roll < 470 -> totalCost to "1x RETURN"
            roll < 740 -> (totalCost / 2L).coerceAtLeast(1L) to "0.5x BACK"
            else -> (totalCost / 5L).coerceAtLeast(1L) to "0.2x BACK"
        }
    }

    private fun rollLuckyBackGift(
        sentGift: VirtualGift,
        settings: PlatformSettings
    ): VirtualGift? {
        if (!settings.luckyBackGiftEnabled) return null
        val baseChance = settings.luckyBackGiftChancePercent.coerceIn(0L, 100L).toInt()
        if (baseChance <= 0) return null
        val effectiveChance = if (sentGift.category.equals("Lucky Play", ignoreCase = true)) {
            maxOf(baseChance, 85).coerceAtMost(100)
        } else {
            baseChance
        }
        if (Random.nextInt(100) >= effectiveChance) return null

        val poolIds = listOf(
            "lucky_rose",
            "lp_clover_pass",
            "lucky_clap",
            "lucky_pop_pass",
            "lucky_crown",
            "lp_star_rose",
            "lucky_lollipop",
            "lp_jackpot_crown",
            "lucky_bear",
            "lucky_kiss",
            "lucky_diamond"
        )
        val candidates = com.example.data.model.BUILT_IN_GIFT_CATALOG_ITEMS.filter { it.id in poolIds }
        if (candidates.isEmpty()) return null
        return candidates[Random.nextInt(candidates.size)]
    }

    suspend fun sendVirtualGift(
        room: LiveRoom,
        gift: VirtualGift,
        sender: UserProfile,
        pkSide: String = "LEFT",
        quantity: Long = 1L,
        settings: PlatformSettings = PlatformSettings(),
        recipientId: String = room.hostId,
        recipientName: String = room.hostName,
        useFromBag: Boolean = false
    ): Result<LuckyPlayResult> {
        val path = "live_rooms/${room.id}"
        return try {
            val uid = requireUserId()
            val cleanQty = quantity.coerceIn(1L, 100L)
            if (useFromBag) {
                val ownedCount = (sender.bagGiftCounts[gift.id] ?: 0L).coerceAtLeast(0L)
                require(ownedCount >= 1L) { "No ${gift.name} Back-Gift left in your Bag!" }
            } else {
                require(settings.disabledGiftCategories.none { it.equals(gift.category, ignoreCase = true) }) {
                    "${gift.category} menu is currently paused in Admin Control Room."
                }
                val expectedCost = (gift.coinPrice.coerceAtLeast(1L) * cleanQty)
                require(sender.coins >= expectedCost) {
                    "Need $expectedCost coins for ${cleanQty}x ${gift.name}. Please recharge!"
                }
            }

            val targetRecipientId = recipientId.ifBlank { room.hostId }
            require(targetRecipientId != uid) {
                "You cannot send gifts to yourself! Select a guest, host, or PK challenger."
            }
            val cleanRecipientName = recipientName.ifBlank { room.hostName.ifBlank { "Host" } }.take(60)
            val isLuckyCategory = gift.luckyReturnEnabled ||
                gift.category.equals("Lucky", ignoreCase = true) ||
                gift.category.equals("Lucky Play", ignoreCase = true)
            val isLuckyGift = !useFromBag && settings.luckyPlayEnabled && isLuckyCategory

            val today = currentDayKey()
            val cleanSide = if (pkSide == "RIGHT") "RIGHT" else "LEFT"

            val senderRef = db.collection("users").document(uid)
            val recipientRef = db.collection("users").document(targetRecipientId)
            val roomRef = db.collection("live_rooms").document(room.id)
            val msgRef = roomRef.collection("messages").document()
            val txSenderRef = db.collection("transactions").document()
            val txHostRef = db.collection("transactions").document()
            val txLuckyRef = db.collection("transactions").document()
            val txPkSupporterRef = db.collection("transactions").document()
            val luckyPlayRef = senderRef.collection("lucky_plays").document()

            data class TxGiftOutcome(
                val actualQty: Long,
                val spentCoins: Long,
                val returnCoins: Long,
                val multiplierLabel: String,
                val xpGained: Long,
                val newLevel: Long,
                val backGift: VirtualGift?
            )

            val outcome = db.runTransaction { tx ->
                val senderSnap = tx.get(senderRef)
                require(senderSnap.exists()) { "Sender profile not found" }

                val bagMap = mutableMapOf<String, Long>()
                val rawBag = senderSnap.get("bagGiftCounts") as? Map<*, *>
                rawBag?.forEach { (k, v) ->
                    val kStr = k as? String
                    val vLong = (v as? Number)?.toLong() ?: 0L
                    if (!kStr.isNullOrBlank() && vLong > 0L) {
                        bagMap[kStr] = vLong
                    }
                }

                val currentCoins = senderSnap.getLong("coins") ?: 0L
                val actualQty = if (useFromBag) {
                    val bagAvail = bagMap[gift.id] ?: 0L
                    require(bagAvail >= 1L) { "No ${gift.name} Back-Gift left in your Bag!" }
                    cleanQty.coerceAtMost(bagAvail)
                } else {
                    cleanQty
                }

                val pkGiftValue = (gift.coinPrice.coerceAtLeast(1L) * actualQty)
                val spentCoins = if (useFromBag) 0L else pkGiftValue
                val totalDiamonds = (gift.diamondValue.coerceAtLeast(1L) * actualQty)

                if (!useFromBag) {
                    require(currentCoins >= spentCoins) { "Insufficient coins. Please recharge your wallet." }
                } else {
                    val remaining = (bagMap[gift.id] ?: 0L) - actualQty
                    if (remaining > 0L) {
                        bagMap[gift.id] = remaining
                    } else {
                        bagMap.remove(gift.id)
                    }
                }

                val (returnCoins, baseMultiplierLabel) = if (isLuckyGift) {
                    rollLuckyReturn(spentCoins, settings.luckyMaxMultiplier, settings.luckyWinChancePercent)
                } else {
                    0L to if (useFromBag) "BAG BACK-GIFT" else ""
                }
                val backGift = if (isLuckyGift) rollLuckyBackGift(gift, settings) else null
                val multiplierLabel = when {
                    useFromBag -> "BAG BACK-GIFT"
                    backGift != null && returnCoins > 0L -> "$baseMultiplierLabel + GIFT"
                    backGift != null -> "+1 BACK GIFT"
                    else -> baseMultiplierLabel
                }
                if (backGift != null && (bagMap.size < 100 || backGift.id in bagMap)) {
                    bagMap[backGift.id] = (bagMap[backGift.id] ?: 0L) + 1L
                }

                val recipientSnap = if (targetRecipientId != uid) tx.get(recipientRef) else null
                val hostAgencyId = recipientSnap?.getString("agencyId").orEmpty()
                val agencyRef = if (hostAgencyId.isNotBlank()) db.collection("agencies").document(hostAgencyId) else null
                val agencySnap = if (agencyRef != null) tx.get(agencyRef) else null
                val agencyActive = agencySnap != null && agencySnap.exists() && agencySnap.getString("status") == "ACTIVE"

                val roomSnap = tx.get(roomRef)
                require(roomSnap.exists() && roomSnap.getString("status") == "LIVE") { "Room has ended" }

                val isPkActive = roomSnap.getBoolean("pkActive") == true
                val xpGained = (pkGiftValue / 10L).coerceAtLeast(4L * actualQty)
                val prevSent = senderSnap.getLong("totalGiftsSent") ?: 0L
                val prevXp = senderSnap.getLong("xpPoints") ?: 0L
                val prevWealthPts = senderSnap.getLong("wealthPoints") ?: 0L
                val prevSenderDiamonds = senderSnap.getLong("diamonds") ?: 0L
                val prevSenderPkPoints = senderSnap.getLong("pkTotalPoints") ?: 0L
                val prevPlays = senderSnap.getLong("luckyPlaysCount") ?: 0L
                val prevWon = senderSnap.getLong("luckyTotalWonCoins") ?: 0L
                val lastDate = senderSnap.getString("lastRewardDate") ?: ""
                val prevDailyLucky = if (lastDate == today) (senderSnap.getLong("dailyLuckyGiftSpentCoins") ?: 0L) else 0L

                val pkSupporterBonusDiamonds = if (isPkActive) (pkGiftValue / 5L).coerceAtLeast(1L).coerceAtMost(25_000L) else 0L
                val nextCoins = (currentCoins - spentCoins + returnCoins).coerceAtLeast(0L)
                val nextXp = prevXp + xpGained
                val unlockIds = mutableListOf(gift.id)
                if (backGift != null) {
                    unlockIds.add(backGift.id)
                }
                val senderUpdate = mutableMapOf<String, Any>(
                    "coins" to nextCoins,
                    "totalGiftsSent" to (prevSent + actualQty),
                    "xpPoints" to nextXp,
                    "wealthPoints" to (prevWealthPts + pkGiftValue),
                    "unlockedGiftIds" to FieldValue.arrayUnion(*unlockIds.toTypedArray()),
                    "bagGiftCounts" to bagMap,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (isPkActive) {
                    senderUpdate["pkTotalPoints"] = prevSenderPkPoints + pkGiftValue
                    senderUpdate["diamonds"] = prevSenderDiamonds + pkSupporterBonusDiamonds
                }
                if (isLuckyGift) {
                    senderUpdate["luckyPlaysCount"] = prevPlays + 1L
                    senderUpdate["luckyTotalWonCoins"] = prevWon + returnCoins
                    senderUpdate["dailyLuckyGiftSpentCoins"] = prevDailyLucky + spentCoins
                    senderUpdate["lastRewardDate"] = today
                }
                tx.update(senderRef, senderUpdate)

                if (recipientSnap != null && recipientSnap.exists()) {
                    val currentDiamonds = recipientSnap.getLong("diamonds") ?: 0L
                    val currentGiftsRecv = recipientSnap.getLong("totalGiftsReceived") ?: 0L
                    val currentLivePts = recipientSnap.getLong("livePoints") ?: 0L
                    tx.update(
                        recipientRef,
                        mapOf(
                            "diamonds" to (currentDiamonds + totalDiamonds),
                            "totalGiftsReceived" to (currentGiftsRecv + 1L),
                            "livePoints" to (currentLivePts + pkGiftValue),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                val prevRoomDiamonds = roomSnap.getLong("totalDiamondsEarned") ?: 0L
                val roomUpdate = mutableMapOf<String, Any>(
                    "totalDiamondsEarned" to (prevRoomDiamonds + totalDiamonds),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (isPkActive) {
                    val scoreField = if (cleanSide == "RIGHT") "pkRightScore" else "pkLeftScore"
                    val currentSideScore = roomSnap.getLong(scoreField) ?: 0L
                    roomUpdate[scoreField] = currentSideScore + pkGiftValue
                }
                tx.update(roomRef, roomUpdate)

                val qtyLabel = if (actualQty > 1L) "${actualQty}x " else ""
                val luckyTextSuffix = buildString {
                    if (returnCoins > 0L) append(" ⚡ Lucky Fortune +$returnCoins ($multiplierLabel)!")
                    if (backGift != null) append(" 🎁 Vaulted +1 ${backGift.name} in Bag!")
                }
                val messagePrefix = if (useFromBag) "✦ Bag Vault Drop: Unleashed" else "✦ Showered"
                val costNote = if (useFromBag) "• Free Vault Gift ✨" else "• ✨ $spentCoins Coins"
                tx.set(
                    msgRef,
                    mapOf(
                        "roomId" to room.id,
                        "senderId" to uid,
                        "senderName" to sender.displayName.ifBlank { "Fan" }.take(60),
                        "senderStarId" to sender.starId.take(32),
                        "senderAvatarUrl" to sender.originalLivePhotoUrl.ifBlank { sender.avatarUrl }.take(74_000),
                        "text" to "$messagePrefix $qtyLabel${gift.name} upon $cleanRecipientName $costNote$luckyTextSuffix".take(300),
                        "messageType" to "GIFT",
                        "giftId" to gift.id,
                        "giftName" to gift.name,
                        "giftCoins" to pkGiftValue,
                        "giftCount" to actualQty,
                        "luckyReturnCoins" to returnCoins,
                        "luckyMultiplierLabel" to multiplierLabel.take(30),
                        "backGiftName" to (backGift?.name ?: "").take(60),
                        "recipientId" to targetRecipientId,
                        "recipientName" to cleanRecipientName,
                        "pkSide" to if (roomSnap.getBoolean("pkActive") == true) cleanSide else "",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                tx.set(
                    txSenderRef,
                    mapOf(
                        "userId" to uid,
                        "counterpartyId" to targetRecipientId,
                        "roomId" to room.id,
                        "type" to if (useFromBag) "BAG_GIFT_SENT" else "GIFT_SENT",
                        "coinsDelta" to -spentCoins,
                        "diamondsDelta" to 0L,
                        "amountUsd" to 0.0,
                        "description" to "$messagePrefix $qtyLabel${gift.name} upon $cleanRecipientName".take(200),
                        "status" to "COMPLETED",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                if (targetRecipientId != uid) {
                    tx.set(
                        txHostRef,
                        mapOf(
                            "userId" to targetRecipientId,
                            "counterpartyId" to uid,
                            "roomId" to room.id,
                            "type" to "GIFT_RECEIVED",
                            "coinsDelta" to 0L,
                            "diamondsDelta" to totalDiamonds,
                            "amountUsd" to 0.0,
                            "description" to "Received starlight $qtyLabel${gift.name} from ${sender.displayName}".take(200),
                            "status" to "COMPLETED",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                if (returnCoins > 0L) {
                    tx.set(
                        txLuckyRef,
                        mapOf(
                            "userId" to uid,
                            "counterpartyId" to targetRecipientId,
                            "roomId" to room.id,
                            "type" to "LUCKY_GIFT_REWARD",
                            "coinsDelta" to returnCoins,
                            "diamondsDelta" to 0L,
                            "amountUsd" to 0.0,
                            "description" to "Lucky Fortune ($multiplierLabel) on $qtyLabel${gift.name}: +$returnCoins Coins${if (backGift != null) " + Vaulted ${backGift.name}" else ""}".take(200),
                            "status" to "COMPLETED",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                if (isPkActive && pkSupporterBonusDiamonds > 0L) {
                    tx.set(
                        txPkSupporterRef,
                        mapOf(
                            "userId" to uid,
                            "counterpartyId" to targetRecipientId,
                            "roomId" to room.id,
                            "type" to "PK_REWARD",
                            "coinsDelta" to pkGiftValue,
                            "diamondsDelta" to pkSupporterBonusDiamonds,
                            "amountUsd" to 0.0,
                            "description" to "PK Supporter Payout ($cleanSide): +$pkSupporterBonusDiamonds Earned Coins & +$pkGiftValue PK Pts".take(200),
                            "status" to "COMPLETED",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                tx.set(
                    luckyPlayRef,
                    mapOf(
                        "userId" to uid,
                        "roomId" to room.id,
                        "roomTitle" to room.title.take(100),
                        "recipientId" to targetRecipientId,
                        "recipientName" to cleanRecipientName,
                        "giftId" to gift.id,
                        "giftName" to gift.name.take(60),
                        "giftIconKey" to gift.iconKey.take(40),
                        "quantity" to actualQty,
                        "spentCoins" to spentCoins,
                        "returnCoins" to returnCoins,
                        "multiplierLabel" to multiplierLabel.take(30),
                        "isLuckyPlay" to isLuckyGift,
                        "backGiftId" to (backGift?.id ?: "").take(128),
                        "backGiftName" to (backGift?.name ?: "").take(60),
                        "backGiftIconKey" to (backGift?.iconKey ?: "").take(40),
                        "fromBag" to useFromBag,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                if (agencyActive && agencyRef != null && agencySnap != null) {
                    val prevAgencyEarnings = agencySnap.getLong("totalEarningsDiamonds") ?: 0L
                    val agencyBonus = (totalDiamonds / 10L).coerceAtLeast(1L)
                    tx.update(
                        agencyRef,
                        mapOf(
                            "totalEarningsDiamonds" to (prevAgencyEarnings + agencyBonus),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                TxGiftOutcome(
                    actualQty = actualQty,
                    spentCoins = spentCoins,
                    returnCoins = returnCoins,
                    multiplierLabel = multiplierLabel,
                    xpGained = xpGained,
                    newLevel = maxOf(
                        sender.userLevel,
                        levelFromXp(nextXp + (sender.liveXp() / 10L)),
                        levelFromPoints(prevWealthPts + pkGiftValue),
                        sender.liveLevel()
                    ).coerceIn(1L, 500L),
                    backGift = backGift
                )
            }.await()

            Result.success(
                LuckyPlayResult(
                    giftName = gift.name,
                    giftIconKey = gift.iconKey,
                    quantity = outcome.actualQty,
                    spentCoins = outcome.spentCoins,
                    returnCoins = outcome.returnCoins,
                    multiplierLabel = outcome.multiplierLabel,
                    isLuckyPlay = isLuckyGift,
                    xpGained = outcome.xpGained,
                    newLevel = outcome.newLevel,
                    backGiftId = outcome.backGift?.id ?: "",
                    backGiftName = outcome.backGift?.name ?: "",
                    backGiftIconKey = outcome.backGift?.iconKey ?: "",
                    fromBag = useFromBag
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun claimDailyLuckyTaskReward(settings: PlatformSettings): Result<Long> {
        val path = "users"
        return try {
            val uid = requireUserId()
            require(settings.luckyPlayEnabled) { "Lucky Play is currently paused by Admin." }
            val today = currentDayKey()
            val targetCoins = settings.luckyGiftTasksTargetCoins.coerceAtLeast(100L)
            val rewardCoins = settings.luckyGiftTasksRewardCoins.coerceAtLeast(10L)

            val userRef = db.collection("users").document(uid)
            val txRef = db.collection("transactions").document()
            val claimed = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                require(snap.exists()) { "User profile not found" }
                require(snap.getString("lastLuckyTaskClaimDate") != today) {
                    "Daily Lucky Gift Task reward already claimed today!"
                }
                val lastDate = snap.getString("lastRewardDate") ?: ""
                val dailySpent = if (lastDate == today) (snap.getLong("dailyLuckyGiftSpentCoins") ?: 0L) else 0L
                require(dailySpent >= targetCoins) {
                    "Send at least $targetCoins Lucky Gift coins today ($dailySpent / $targetCoins)."
                }
                val currentCoins = snap.getLong("coins") ?: 0L
                val prevWon = snap.getLong("luckyTotalWonCoins") ?: 0L
                val prevTodayTask = if (lastDate == today) (snap.getLong("todayTaskCoins") ?: 0L) else 0L
                val prevWeeklyTask = snap.getLong("weeklyTaskCoins") ?: 0L

                tx.update(
                    userRef,
                    mapOf(
                        "coins" to (currentCoins + rewardCoins),
                        "luckyTotalWonCoins" to (prevWon + rewardCoins),
                        "todayTaskCoins" to (prevTodayTask + rewardCoins),
                        "weeklyTaskCoins" to (prevWeeklyTask + rewardCoins),
                        "lastRewardDate" to today,
                        "lastLuckyTaskClaimDate" to today,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "counterpartyId" to "LUCKY_GIFT_TASKS",
                        "roomId" to "",
                        "type" to "LUCKY_TASK_REWARD",
                        "coinsDelta" to rewardCoins,
                        "diamondsDelta" to 0L,
                        "amountUsd" to 0.0,
                        "description" to "Lucky Gift Daily Task Bonus: +$rewardCoins Coins".take(200),
                        "status" to "COMPLETED",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                rewardCoins
            }.await()
            Result.success(claimed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun reactToPkSide(
        roomId: String,
        pkSide: String,
        isLike: Boolean
    ): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            val uid = requireUserId()
            val cleanSide = if (pkSide == "RIGHT") "RIGHT" else "LEFT"
            val targetVote = if (isLike) "LIKE" else "DISLIKE"
            val key = "${uid}_$cleanSide"
            val roomRef = db.collection("live_rooms").document(roomId)

            db.runTransaction { tx ->
                val snap = tx.get(roomRef)
                require(snap.exists()) { "Room not found" }
                require(snap.getString("status") == "LIVE") { "Room has ended" }
                require(snap.getBoolean("pkActive") == true) { "PK battle is not active" }

                val likesField = if (cleanSide == "RIGHT") "pkRightLikes" else "pkLeftLikes"
                val dislikesField = if (cleanSide == "RIGHT") "pkRightDislikes" else "pkLeftDislikes"
                var likes = (snap.getLong(likesField) ?: 0L).coerceAtLeast(0L)
                var dislikes = (snap.getLong(dislikesField) ?: 0L).coerceAtLeast(0L)

                val existingMap = mutableMapOf<String, String>()
                val rawReactions = snap.get("pkUserReactions") as? Map<*, *>
                rawReactions?.forEach { (k, v) ->
                    val kStr = k as? String
                    val vStr = v as? String
                    if (!kStr.isNullOrBlank() && (vStr == "LIKE" || vStr == "DISLIKE")) {
                        existingMap[kStr] = vStr
                    }
                }

                val currentVote = existingMap[key]
                when {
                    currentVote == targetVote -> {
                        existingMap.remove(key)
                        if (isLike) likes = (likes - 1L).coerceAtLeast(0L)
                        else dislikes = (dislikes - 1L).coerceAtLeast(0L)
                    }
                    currentVote == "LIKE" && !isLike -> {
                        likes = (likes - 1L).coerceAtLeast(0L)
                        dislikes += 1L
                        existingMap[key] = "DISLIKE"
                    }
                    currentVote == "DISLIKE" && isLike -> {
                        dislikes = (dislikes - 1L).coerceAtLeast(0L)
                        likes += 1L
                        existingMap[key] = "LIKE"
                    }
                    else -> {
                        if (isLike) likes += 1L else dislikes += 1L
                        if (existingMap.size < 500 || key in existingMap) {
                            existingMap[key] = targetVote
                        }
                    }
                }

                tx.update(
                    roomRef,
                    mapOf(
                        likesField to likes,
                        dislikesField to dislikes,
                        "pkUserReactions" to existingMap,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun announceVipRoomEntry(roomId: String, user: UserProfile): Result<Unit> {
        val path = "live_rooms/$roomId/messages"
        return try {
            val uid = requireUserId()
            val ride = com.example.data.model.findShopItemById(user.equippedRideId)
                ?: return Result.success(Unit)
            val displayName = user.displayName.ifBlank { "VIP Guest" }.take(60)
            val msgRef = db.collection("live_rooms").document(roomId)
                .collection("messages").document()
            msgRef.set(
                mapOf(
                    "roomId" to roomId,
                    "senderId" to uid,
                    "senderName" to displayName,
                    "senderStarId" to user.starId.take(32),
                    "senderAvatarUrl" to user.originalLivePhotoUrl.ifBlank { user.avatarUrl }.take(74_000),
                    "text" to "$displayName arrived riding ${ride.name}!",
                    "messageType" to "SYSTEM",
                    "giftCoins" to 0L,
                    "entryRideId" to ride.id,
                    "entryRideName" to ride.name.take(60),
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

    suspend fun sendDirectChatGift(
        sender: UserProfile,
        recipient: UserProfile,
        gift: VirtualGift,
        quantity: Long = 1L,
        settings: PlatformSettings = PlatformSettings(),
        useFromBag: Boolean = false
    ): Result<LuckyPlayResult> {
        val path = "direct_conversations"
        return try {
            val uid = requireUserId()
            require(uid != recipient.userId) { "Cannot send direct chat gift to yourself" }
            val cleanQty = quantity.coerceIn(1L, 100L)
            if (useFromBag) {
                val ownedCount = (sender.bagGiftCounts[gift.id] ?: 0L).coerceAtLeast(0L)
                require(ownedCount >= 1L) { "No ${gift.name} Back-Gift left in your Bag!" }
            } else {
                require(settings.disabledGiftCategories.none { it.equals(gift.category, ignoreCase = true) }) {
                    "${gift.category} menu is currently paused in Admin Control Room."
                }
                val expectedCost = gift.coinPrice.coerceAtLeast(1L) * cleanQty
                require(sender.coins >= expectedCost) {
                    "Need $expectedCost coins for ${cleanQty}x ${gift.name}. Please recharge!"
                }
            }

            val isLuckyCategory = gift.luckyReturnEnabled ||
                gift.category.equals("Lucky", ignoreCase = true) ||
                gift.category.equals("Lucky Play", ignoreCase = true)
            val isLuckyGift = !useFromBag && settings.luckyPlayEnabled && isLuckyCategory
            val today = currentDayKey()

            val convId = if (uid < recipient.userId) "${uid}_${recipient.userId}" else "${recipient.userId}_$uid"
            val participants = if (uid < recipient.userId) listOf(uid, recipient.userId) else listOf(recipient.userId, uid)

            val senderRef = db.collection("users").document(uid)
            val recipientRef = db.collection("users").document(recipient.userId)
            val convRef = db.collection("direct_conversations").document(convId)
            val msgRef = convRef.collection("messages").document()
            val txSenderRef = db.collection("transactions").document()
            val txRecipientRef = db.collection("transactions").document()
            val txLuckyRef = db.collection("transactions").document()
            val luckyPlayRef = senderRef.collection("lucky_plays").document()

            val cleanSenderName = sender.displayName.ifBlank { "Live Star" }.take(60)
            val cleanRecipientName = recipient.displayName.ifBlank { "Star User" }.take(60)

            data class DmGiftOutcome(
                val actualQty: Long,
                val spentCoins: Long,
                val returnCoins: Long,
                val multiplierLabel: String,
                val xpGained: Long,
                val newLevel: Long,
                val backGift: VirtualGift?
            )

            val outcome = db.runTransaction { tx ->
                val senderSnap = tx.get(senderRef)
                require(senderSnap.exists()) { "Sender profile not found" }
                val recipientSnap = tx.get(recipientRef)
                val convSnap = tx.get(convRef)
                val hostAgencyId = if (recipientSnap.exists()) recipientSnap.getString("agencyId").orEmpty() else ""
                val agencyRef = if (hostAgencyId.isNotBlank()) db.collection("agencies").document(hostAgencyId) else null
                val agencySnap = if (agencyRef != null) tx.get(agencyRef) else null
                val agencyActive = agencySnap != null && agencySnap.exists() && agencySnap.getString("status") == "ACTIVE"

                val bagMap = mutableMapOf<String, Long>()
                val rawBag = senderSnap.get("bagGiftCounts") as? Map<*, *>
                rawBag?.forEach { (k, v) ->
                    val kStr = k as? String
                    val vLong = (v as? Number)?.toLong() ?: 0L
                    if (!kStr.isNullOrBlank() && vLong > 0L) {
                        bagMap[kStr] = vLong
                    }
                }

                val currentCoins = senderSnap.getLong("coins") ?: 0L
                val actualQty = if (useFromBag) {
                    val bagAvail = bagMap[gift.id] ?: 0L
                    require(bagAvail >= 1L) { "No ${gift.name} Back-Gift left in your Bag!" }
                    cleanQty.coerceAtMost(bagAvail)
                } else {
                    cleanQty
                }

                val giftValue = gift.coinPrice.coerceAtLeast(1L) * actualQty
                val spentCoins = if (useFromBag) 0L else giftValue
                val totalDiamonds = gift.diamondValue.coerceAtLeast(1L) * actualQty

                if (!useFromBag) {
                    require(currentCoins >= spentCoins) { "Insufficient coins. Please recharge your wallet." }
                } else {
                    val remaining = (bagMap[gift.id] ?: 0L) - actualQty
                    if (remaining > 0L) bagMap[gift.id] = remaining else bagMap.remove(gift.id)
                }

                val (returnCoins, baseMultLabel) = if (isLuckyGift) {
                    rollLuckyReturn(spentCoins, settings.luckyMaxMultiplier, settings.luckyWinChancePercent)
                } else {
                    0L to if (useFromBag) "BAG BACK-GIFT" else ""
                }
                val backGift = if (isLuckyGift) rollLuckyBackGift(gift, settings) else null
                val multiplierLabel = when {
                    useFromBag -> "BAG BACK-GIFT"
                    backGift != null && returnCoins > 0L -> "$baseMultLabel + GIFT"
                    backGift != null -> "+1 BACK GIFT"
                    else -> baseMultLabel
                }
                if (backGift != null && (bagMap.size < 100 || backGift.id in bagMap)) {
                    bagMap[backGift.id] = (bagMap[backGift.id] ?: 0L) + 1L
                }

                val xpGained = (giftValue / 10L).coerceAtLeast(4L * actualQty)
                val prevSent = senderSnap.getLong("totalGiftsSent") ?: 0L
                val prevXp = senderSnap.getLong("xpPoints") ?: 0L
                val prevWealthPts = senderSnap.getLong("wealthPoints") ?: 0L
                val prevPlays = senderSnap.getLong("luckyPlaysCount") ?: 0L
                val prevWon = senderSnap.getLong("luckyTotalWonCoins") ?: 0L
                val lastDate = senderSnap.getString("lastRewardDate") ?: ""
                val prevDailyLucky = if (lastDate == today) (senderSnap.getLong("dailyLuckyGiftSpentCoins") ?: 0L) else 0L

                val nextCoins = (currentCoins - spentCoins + returnCoins).coerceAtLeast(0L)
                val nextXp = prevXp + xpGained
                val unlockIds = mutableListOf(gift.id)
                if (backGift != null) unlockIds.add(backGift.id)

                val senderUpdate = mutableMapOf<String, Any>(
                    "coins" to nextCoins,
                    "totalGiftsSent" to (prevSent + actualQty),
                    "xpPoints" to nextXp,
                    "wealthPoints" to (prevWealthPts + giftValue),
                    "unlockedGiftIds" to FieldValue.arrayUnion(*unlockIds.toTypedArray()),
                    "bagGiftCounts" to bagMap,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (isLuckyGift) {
                    senderUpdate["luckyPlaysCount"] = prevPlays + 1L
                    senderUpdate["luckyTotalWonCoins"] = prevWon + returnCoins
                    senderUpdate["dailyLuckyGiftSpentCoins"] = prevDailyLucky + spentCoins
                    senderUpdate["lastRewardDate"] = today
                }
                tx.update(senderRef, senderUpdate)

                if (recipientSnap.exists()) {
                    val currentDiamonds = recipientSnap.getLong("diamonds") ?: 0L
                    val currentGiftsRecv = recipientSnap.getLong("totalGiftsReceived") ?: 0L
                    val currentLivePts = recipientSnap.getLong("livePoints") ?: 0L
                    tx.update(
                        recipientRef,
                        mapOf(
                            "diamonds" to (currentDiamonds + totalDiamonds),
                            "totalGiftsReceived" to (currentGiftsRecv + 1L),
                            "livePoints" to (currentLivePts + giftValue),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                val qtyLabel = if (actualQty > 1L) "${actualQty}x " else ""
                val luckySuffix = buildString {
                    if (returnCoins > 0L) append(" • Lucky +$returnCoins ($multiplierLabel)")
                    if (backGift != null) append(" • Back Gift: +1 ${backGift.name}")
                }
                val prefix = if (useFromBag) "Bag Gift:" else "Sent Gift:"
                val costNote = if (useFromBag) "(Free Bag)" else "($spentCoins Coins)"
                val messageText = "$prefix $qtyLabel${gift.name} $costNote$luckySuffix".take(500)

                tx.set(
                    msgRef,
                    mapOf(
                        "conversationId" to convId,
                        "participantIds" to participants,
                        "senderId" to uid,
                        "senderName" to cleanSenderName,
                        "recipientId" to recipient.userId,
                        "text" to messageText,
                        "messageType" to "GIFT",
                        "giftId" to gift.id,
                        "giftName" to gift.name.take(60),
                        "giftCoins" to giftValue,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                val preview = "[Gift] $qtyLabel${gift.name}".take(300)
                if (!convSnap.exists()) {
                    tx.set(
                        convRef,
                        mapOf(
                            "participantIds" to participants,
                            "participantNames" to mapOf(
                                uid to cleanSenderName,
                                recipient.userId to cleanRecipientName
                            ),
                            "participantAvatars" to mapOf(
                                uid to sender.originalLivePhotoUrl.ifBlank { sender.avatarUrl }.take(74_000),
                                recipient.userId to recipient.originalLivePhotoUrl.ifBlank { recipient.avatarUrl }.take(74_000)
                            ),
                            "lastMessage" to preview,
                            "lastSenderId" to uid,
                            "unreadByUser" to mapOf(
                                uid to 0L,
                                recipient.userId to 1L
                            ),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    tx.update(
                        convRef,
                        mapOf(
                            "participantNames.$uid" to cleanSenderName,
                            "participantNames.${recipient.userId}" to cleanRecipientName,
                            "participantAvatars.$uid" to sender.originalLivePhotoUrl.ifBlank { sender.avatarUrl }.take(74_000),
                            "participantAvatars.${recipient.userId}" to recipient.originalLivePhotoUrl.ifBlank { recipient.avatarUrl }.take(74_000),
                            "lastMessage" to preview,
                            "lastSenderId" to uid,
                            "unreadByUser.${recipient.userId}" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                tx.set(
                    txSenderRef,
                    mapOf(
                        "userId" to uid,
                        "counterpartyId" to recipient.userId,
                        "roomId" to convId,
                        "type" to if (useFromBag) "BAG_GIFT_SENT" else "GIFT_SENT",
                        "coinsDelta" to -spentCoins,
                        "diamondsDelta" to 0L,
                        "amountUsd" to 0.0,
                        "description" to "DM Gift $qtyLabel${gift.name} to $cleanRecipientName".take(200),
                        "status" to "COMPLETED",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                if (recipientSnap.exists()) {
                    tx.set(
                        txRecipientRef,
                        mapOf(
                            "userId" to recipient.userId,
                            "counterpartyId" to uid,
                            "roomId" to convId,
                            "type" to "GIFT_RECEIVED",
                            "coinsDelta" to 0L,
                            "diamondsDelta" to totalDiamonds,
                            "amountUsd" to 0.0,
                            "description" to "Received DM Gift $qtyLabel${gift.name} from $cleanSenderName".take(200),
                            "status" to "COMPLETED",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                if (returnCoins > 0L) {
                    tx.set(
                        txLuckyRef,
                        mapOf(
                            "userId" to uid,
                            "counterpartyId" to recipient.userId,
                            "roomId" to convId,
                            "type" to "LUCKY_GIFT_REWARD",
                            "coinsDelta" to returnCoins,
                            "diamondsDelta" to 0L,
                            "amountUsd" to 0.0,
                            "description" to "Lucky Play DM Award ($multiplierLabel) on ${gift.name}: +$returnCoins Coins".take(200),
                            "status" to "COMPLETED",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tx.set(
                    luckyPlayRef,
                    mapOf(
                        "userId" to uid,
                        "roomId" to convId,
                        "roomTitle" to "Chat: $cleanRecipientName".take(100),
                        "recipientId" to recipient.userId,
                        "recipientName" to cleanRecipientName,
                        "giftId" to gift.id,
                        "giftName" to gift.name.take(60),
                        "giftIconKey" to gift.iconKey.take(40),
                        "quantity" to actualQty,
                        "spentCoins" to spentCoins,
                        "returnCoins" to returnCoins,
                        "multiplierLabel" to multiplierLabel.take(30),
                        "isLuckyPlay" to isLuckyGift,
                        "backGiftId" to (backGift?.id ?: "").take(128),
                        "backGiftName" to (backGift?.name ?: "").take(60),
                        "backGiftIconKey" to (backGift?.iconKey ?: "").take(40),
                        "fromBag" to useFromBag,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                if (agencyActive && agencyRef != null && agencySnap != null) {
                    val prevAgencyEarnings = agencySnap.getLong("totalEarningsDiamonds") ?: 0L
                    val agencyBonus = (totalDiamonds / 10L).coerceAtLeast(1L)
                    tx.update(
                        agencyRef,
                        mapOf(
                            "totalEarningsDiamonds" to (prevAgencyEarnings + agencyBonus),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                DmGiftOutcome(
                    actualQty = actualQty,
                    spentCoins = spentCoins,
                    returnCoins = returnCoins,
                    multiplierLabel = multiplierLabel,
                    xpGained = xpGained,
                    newLevel = maxOf(
                        sender.userLevel,
                        levelFromXp(nextXp + (sender.liveXp() / 10L)),
                        levelFromPoints(prevWealthPts + giftValue),
                        sender.liveLevel()
                    ).coerceIn(1L, 500L),
                    backGift = backGift
                )
            }.await()

            Result.success(
                LuckyPlayResult(
                    giftName = gift.name,
                    giftIconKey = gift.iconKey,
                    quantity = outcome.actualQty,
                    spentCoins = outcome.spentCoins,
                    returnCoins = outcome.returnCoins,
                    multiplierLabel = outcome.multiplierLabel,
                    isLuckyPlay = isLuckyGift,
                    xpGained = outcome.xpGained,
                    newLevel = outcome.newLevel,
                    backGiftId = outcome.backGift?.id ?: "",
                    backGiftName = outcome.backGift?.name ?: "",
                    backGiftIconKey = outcome.backGift?.iconKey ?: "",
                    fromBag = useFromBag
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
