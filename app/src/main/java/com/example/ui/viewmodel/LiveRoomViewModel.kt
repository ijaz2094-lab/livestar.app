package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.unwrapFirestoreError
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
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.VirtualGift
import com.example.data.model.findShopItemById
import com.example.data.repository.LiveRoomRepository
import com.example.data.repository.WalletAgencyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LiveRoomViewModel(
    private val roomRepo: LiveRoomRepository,
    private val walletRepo: WalletAgencyRepository,
    private val roomId: String
) : ViewModel() {

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _activeGiftBurst = MutableStateFlow<LiveMessage?>(null)
    val activeGiftBurst: StateFlow<LiveMessage?> = _activeGiftBurst.asStateFlow()

    private val _latestLuckyResult = MutableStateFlow<LuckyPlayResult?>(null)
    val latestLuckyResult: StateFlow<LuckyPlayResult?> = _latestLuckyResult.asStateFlow()

    private val _activeEntryBanner = MutableStateFlow<LiveMessage?>(null)
    val activeEntryBanner: StateFlow<LiveMessage?> = _activeEntryBanner.asStateFlow()

    private val _latestEndedPkRecord = MutableStateFlow<PkBattleRecord?>(null)
    val latestEndedPkRecord: StateFlow<PkBattleRecord?> = _latestEndedPkRecord.asStateFlow()

    private val _claimingVisitorBox = MutableStateFlow(false)
    val claimingVisitorBox: StateFlow<Boolean> = _claimingVisitorBox.asStateFlow()

    private val _latestVisitorBoxCoins = MutableStateFlow<Long?>(null)
    val latestVisitorBoxCoins: StateFlow<Long?> = _latestVisitorBoxCoins.asStateFlow()

    private var lastSeenGiftId: String? = null
    private var lastSeenEntryId: String? = null
    private var initialMessagesLoaded = false
    private var entryRideAnnounced = false
    private var localEntryUserId: String? = null
    private var localEntryTriggeredAtMs: Long = 0L

    val roomState: StateFlow<UiState<LiveRoom?>> = roomRepo.observeRoom(roomId)
        .map<LiveRoom?, UiState<LiveRoom?>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Error observing room", root)
            emit(UiState.Error(root.message ?: "Failed to load room"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val messages: StateFlow<List<LiveMessage>> = roomRepo.observeMessages(roomId)
        .onEach { list ->
            val latestGift = list.lastOrNull { it.messageType == "GIFT" }
            val latestEntry = list.lastOrNull { it.entryRideId.isNotBlank() }
            if (!initialMessagesLoaded) {
                initialMessagesLoaded = true
                lastSeenGiftId = latestGift?.id
                lastSeenEntryId = latestEntry?.id
            } else {
                if (latestGift != null && latestGift.id != lastSeenGiftId) {
                    lastSeenGiftId = latestGift.id
                    _activeGiftBurst.value = latestGift
                }
                if (latestEntry != null && latestEntry.id != lastSeenEntryId) {
                    lastSeenEntryId = latestEntry.id
                    val isRecentSelfEcho = latestEntry.senderId == localEntryUserId &&
                        (System.currentTimeMillis() - localEntryTriggeredAtMs) < 7000L
                    if (!isRecentSelfEcho) {
                        _activeEntryBanner.value = latestEntry
                    }
                }
            }
        }
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val seats: StateFlow<List<GuestSeat>> = roomRepo.observeSeats(roomId)
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val audioCalls: StateFlow<List<LiveAudioCall>> = roomRepo.observeAudioCalls(roomId)
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Error observing audio calls", root)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val gifts: StateFlow<List<VirtualGift>> = walletRepo.observeActiveGifts()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val pkHistory: StateFlow<List<PkBattleRecord>> = roomRepo.getPkHistory(roomId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun observeLuckyPlays(userId: String): Flow<List<LuckyPlayRecord>> =
        roomRepo.observeUserLuckyPlays(userId)
            .catch { emit(emptyList()) }

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun clearGiftBurst() {
        _activeGiftBurst.value = null
    }

    fun clearLuckyResult() {
        _latestLuckyResult.value = null
    }

    fun clearEntryBanner() {
        _activeEntryBanner.value = null
    }

    fun clearLatestEndedPkRecord() {
        _latestEndedPkRecord.value = null
    }

    fun clearVisitorBoxCelebration() {
        _latestVisitorBoxCoins.value = null
    }

    fun claimVisitorWatchBox(onClaimed: () -> Unit = {}) {
        if (_claimingVisitorBox.value) return
        viewModelScope.launch {
            _claimingVisitorBox.value = true
            walletRepo.claimVisitorWatchBox(roomId)
                .onSuccess { awardedCoins ->
                    _latestVisitorBoxCoins.value = awardedCoins
                    _actionMessage.value = "40-Coin Box Opened! +$awardedCoins Coins added!"
                    onClaimed()
                }
                .onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "Stay 5 minutes to open this 40-Coin Box"
                }
            _claimingVisitorBox.value = false
        }
    }

    fun onEnterRoom(isHost: Boolean, enteringUser: UserProfile? = null) {
        if (!isHost) {
            viewModelScope.launch {
                roomRepo.adjustViewerCount(roomId, 1L)
            }
        }
        if (enteringUser != null) {
            maybeAnnounceEquippedRide(enteringUser)
        }
    }

    fun maybeAnnounceEquippedRide(enteringUser: UserProfile) {
        if (entryRideAnnounced || enteringUser.equippedRideId.isBlank() || enteringUser.userId.isBlank()) return
        val ride = findShopItemById(enteringUser.equippedRideId) ?: return
        entryRideAnnounced = true
        localEntryUserId = enteringUser.userId
        localEntryTriggeredAtMs = System.currentTimeMillis()
        _activeEntryBanner.value = LiveMessage(
            id = "local_entry_${roomId}_${enteringUser.userId}_${localEntryTriggeredAtMs}",
            roomId = roomId,
            senderId = enteringUser.userId,
            senderName = enteringUser.displayName.ifBlank { "VIP Guest" },
            senderStarId = enteringUser.starId,
            senderAvatarUrl = enteringUser.avatarUrl,
            text = "${enteringUser.displayName.ifBlank { "VIP Guest" }} arrived riding ${ride.name}!",
            messageType = "SYSTEM",
            giftCoins = 0L,
            entryRideId = ride.id,
            entryRideName = ride.name
        )
        viewModelScope.launch {
            roomRepo.announceVipRoomEntry(roomId, enteringUser)
        }
    }

    fun onLeaveRoom(isHost: Boolean) {
        if (!isHost) {
            viewModelScope.launch {
                roomRepo.adjustViewerCount(roomId, -1L)
            }
        }
    }

    fun endLiveRoom(onEnded: () -> Unit) {
        viewModelScope.launch {
            roomRepo.endLiveRoom(roomId)
                .onSuccess { onEnded() }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to end stream" }
        }
    }

    fun recordHostStreamMinute(isPartyRoom: Boolean, settings: PlatformSettings = PlatformSettings()) {
        viewModelScope.launch {
            walletRepo.recordHostStreamMinute(
                isPartyRoom = isPartyRoom,
                minutesToAdd = 1L,
                settings = settings
            ).onSuccess { outcome ->
                if (outcome.message.isNotBlank()) {
                    _actionMessage.value = outcome.message
                }
            }
        }
    }

    fun sendMessage(sender: UserProfile, text: String) {
        viewModelScope.launch {
            roomRepo.sendChatMessage(roomId, sender, text)
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to send message" }
        }
    }

    fun sendGift(
        room: LiveRoom,
        gift: VirtualGift,
        sender: UserProfile,
        pkSide: String = "LEFT",
        quantity: Long = 1L,
        settings: PlatformSettings = PlatformSettings(),
        recipientId: String = room.hostId,
        recipientName: String = room.hostName,
        useFromBag: Boolean = false
    ) {
        viewModelScope.launch {
            roomRepo.sendVirtualGift(
                room = room,
                gift = gift,
                sender = sender,
                pkSide = pkSide,
                quantity = quantity,
                settings = settings,
                recipientId = recipientId,
                recipientName = recipientName,
                useFromBag = useFromBag
            )
                .onSuccess { result ->
                    _latestLuckyResult.value = result
                    when {
                        result.fromBag -> {
                            _actionMessage.value = "✦ Vault Drop! Unleashed ${result.quantity}x ${result.giftName} upon $recipientName ✨"
                        }
                        result.returnCoins > 0L && result.backGiftName.isNotBlank() -> {
                            _actionMessage.value = "✦ Radiant Jackpot! Won +${result.returnCoins} Coins & +1 ${result.backGiftName} vaulted to Bag ✨"
                        }
                        result.returnCoins > 0L -> {
                            _actionMessage.value = "✦ Lucky Fortune! Won +${result.returnCoins} Coins (${result.multiplierLabel}) ✨"
                        }
                        result.backGiftName.isNotBlank() -> {
                            _actionMessage.value = "✦ Vault Surprise! +1 ${result.backGiftName} unlocked in your Bag 🎁"
                        }
                    }
                }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to send gift" }
        }
    }

    fun claimDailyLuckyTaskReward(settings: PlatformSettings) {
        viewModelScope.launch {
            roomRepo.claimDailyLuckyTaskReward(settings)
                .onSuccess { bonus ->
                    _actionMessage.value = "Lucky Gift Task Claimed! +$bonus Coins added!"
                }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Not eligible yet" }
        }
    }

    fun startPkBattle(
        pkMode: String,
        opponentId: String,
        opponentName: String,
        opponentAvatarUrl: String,
        opponentRoomId: String,
        pkLabel: String,
        durationMinutes: Int
    ) {
        viewModelScope.launch {
            roomRepo.startPkBattle(
                roomId = roomId,
                pkMode = pkMode,
                opponentId = opponentId,
                opponentName = opponentName,
                opponentAvatarUrl = opponentAvatarUrl,
                opponentRoomId = opponentRoomId,
                pkLabel = pkLabel,
                durationMinutes = durationMinutes
            ).onSuccess {
                _actionMessage.value = "$pkLabel started!"
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to start PK Battle"
            }
        }
    }

    fun endPkBattle(summaryText: String = "PK Battle ended") {
        viewModelScope.launch {
            val giftMsgs = messages.value.filter { it.messageType == "GIFT" && it.senderId.isNotBlank() }
            val topLeft = giftMsgs
                .filter { it.pkSide == "LEFT" || it.pkSide.isBlank() }
                .groupBy { it.senderId }
                .map { (_, list) -> list.last().senderName to list.sumOf { it.giftCoins.coerceAtLeast(0L) } }
                .maxByOrNull { it.second }
            val topRight = giftMsgs
                .filter { it.pkSide == "RIGHT" }
                .groupBy { it.senderId }
                .map { (_, list) -> list.last().senderName to list.sumOf { it.giftCoins.coerceAtLeast(0L) } }
                .maxByOrNull { it.second }

            roomRepo.endPkBattle(
                roomId = roomId,
                summaryText = summaryText,
                leftTopSenderName = topLeft?.first.orEmpty(),
                leftTopSenderPoints = topLeft?.second ?: 0L,
                rightTopSenderName = topRight?.first.orEmpty(),
                rightTopSenderPoints = topRight?.second ?: 0L
            ).onSuccess { record ->
                _latestEndedPkRecord.value = record
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to end PK"
            }
        }
    }

    fun reactToPkSide(pkSide: String, isLike: Boolean) {
        viewModelScope.launch {
            roomRepo.reactToPkSide(roomId, pkSide, isLike)
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to react to PK" }
        }
    }

    fun joinSeat(seatId: String, user: UserProfile) {
        viewModelScope.launch {
            roomRepo.joinSeat(roomId, seatId, user)
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Cannot join seat" }
        }
    }

    fun inviteGuestToSeat(seatId: String, guest: UserProfile) {
        viewModelScope.launch {
            roomRepo.inviteGuestToSeat(roomId, seatId, guest)
                .onSuccess { _actionMessage.value = "Invited ${guest.displayName} to seat" }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to invite guest" }
        }
    }

    fun vacateSeat(seatId: String) {
        viewModelScope.launch {
            roomRepo.vacateSeat(roomId, seatId)
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to leave seat" }
        }
    }

    fun toggleSeatLock(seatId: String, lock: Boolean) {
        viewModelScope.launch {
            roomRepo.toggleSeatLock(roomId, seatId, lock)
                .onSuccess {
                    _actionMessage.value = if (lock) "Seat locked" else "Seat unlocked"
                }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to update seat" }
        }
    }

    fun toggleAllSeatsLock(seats: List<GuestSeat>, lock: Boolean) {
        viewModelScope.launch {
            roomRepo.toggleAllSeatsLock(roomId, seats, lock)
                .onSuccess { count ->
                    _actionMessage.value = when {
                        count == 0 -> if (lock) "No open seats to lock" else "No locked seats to unlock"
                        lock -> "Locked $count open seat(s)"
                        else -> "Unlocked $count seat(s)"
                    }
                }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to update seats" }
        }
    }

    fun toggleSeatMic(seatId: String, mute: Boolean) {
        viewModelScope.launch {
            roomRepo.toggleSeatMic(roomId, seatId, mute)
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to toggle mic" }
        }
    }

    fun toggleSeatCamera(seatId: String, enabled: Boolean) {
        viewModelScope.launch {
            roomRepo.toggleSeatCamera(roomId, seatId, enabled)
                .onSuccess {
                    _actionMessage.value = if (enabled) "Seat video camera ON" else "Seat video camera OFF"
                }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to toggle seat camera" }
        }
    }

    fun updateHostMicMuted(muted: Boolean) {
        viewModelScope.launch {
            roomRepo.updateHostMicMuted(roomId, muted)
        }
    }

    fun updateHostCameraEnabled(enabled: Boolean) {
        viewModelScope.launch {
            roomRepo.updateHostCameraEnabled(roomId, enabled)
                .onSuccess {
                    _actionMessage.value = if (enabled) "Host camera ON" else "Host camera OFF"
                }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to toggle camera" }
        }
    }

    fun requestAudioCall(
        caller: UserProfile,
        requestedSeatId: String = "",
        requestedSeatIndex: Long = -1L
    ) {
        viewModelScope.launch {
            roomRepo.requestAudioCall(roomId, caller, requestedSeatId, requestedSeatIndex)
                .onSuccess {
                    _actionMessage.value = if (requestedSeatId.isNotBlank()) {
                        "Call/Seat request sent! Waiting for Host to Approve or Reject."
                    } else {
                        "Calling Host... waiting for Host to Approve or Reject."
                    }
                }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to place call request" }
        }
    }

    fun attendAudioCall(call: LiveAudioCall) {
        viewModelScope.launch {
            roomRepo.attendAudioCall(roomId, call)
                .onSuccess { _actionMessage.value = "Approved ${call.callerName}!" }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to approve request" }
        }
    }

    fun attendAllRingingCalls() {
        viewModelScope.launch {
            roomRepo.attendAllRingingCalls(roomId, audioCalls.value)
                .onSuccess { _actionMessage.value = "All incoming requests approved!" }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to approve calls" }
        }
    }

    fun rejectAudioCall(callerId: String, callerName: String = "") {
        viewModelScope.launch {
            roomRepo.rejectAudioCall(roomId, callerId, callerName)
                .onSuccess { _actionMessage.value = "Request rejected" }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to reject request" }
        }
    }

    fun setAudioCallActiveState(callerId: String, turnOn: Boolean) {
        viewModelScope.launch {
            roomRepo.setAudioCallActiveState(roomId, callerId, turnOn)
                .onSuccess {
                    _actionMessage.value = if (turnOn) "Caller turned ON" else "Caller placed on HOLD"
                }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to update call" }
        }
    }

    fun toggleAudioCallMic(callerId: String, mute: Boolean) {
        viewModelScope.launch {
            roomRepo.toggleAudioCallMic(roomId, callerId, mute)
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to toggle caller mic" }
        }
    }

    fun cutAudioCall(callerId: String) {
        viewModelScope.launch {
            roomRepo.cutAudioCall(roomId, callerId)
                .onSuccess { _actionMessage.value = "Call disconnected" }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to cut call" }
        }
    }

    fun cutAllAudioCalls() {
        viewModelScope.launch {
            roomRepo.cutAllAudioCalls(roomId, audioCalls.value)
                .onSuccess { _actionMessage.value = "All calls cleared" }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to clear calls" }
        }
    }

    fun toggleMuteUser(targetUid: String, mute: Boolean) {
        viewModelScope.launch {
            roomRepo.updateModerationList(roomId, "mutedUserIds", targetUid, mute)
                .onSuccess { _actionMessage.value = if (mute) "User muted" else "User unmuted" }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Action failed" }
        }
    }

    fun blockUser(targetUid: String) {
        viewModelScope.launch {
            roomRepo.updateModerationList(roomId, "blockedUserIds", targetUid, true)
                .onSuccess { _actionMessage.value = "User blocked from room" }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Block failed" }
        }
    }

    fun kickOrBlockUser(targetUid: String, targetName: String, option: RoomKickOption) {
        viewModelScope.launch {
            roomRepo.kickOrBlockUser(roomId, targetUid, targetName, option)
                .onSuccess {
                    val clean = targetName.ifBlank { "User" }
                    _actionMessage.value = "$clean removed (${option.label})"
                }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to remove user" }
        }
    }

    fun allowUserBack(targetUid: String, targetName: String) {
        viewModelScope.launch {
            roomRepo.allowUserBack(roomId, targetUid, targetName)
                .onSuccess {
                    val clean = targetName.ifBlank { "User" }
                    _actionMessage.value = "$clean is allowed back"
                }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to allow user back" }
        }
    }

    fun toggleModerator(targetUid: String, makeMod: Boolean) {
        viewModelScope.launch {
            roomRepo.updateModerationList(roomId, "moderatorIds", targetUid, makeMod)
                .onSuccess { _actionMessage.value = if (makeMod) "Promoted to Moderator" else "Moderator removed" }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Mod update failed" }
        }
    }

    fun updateRoomLock(
        locked: Boolean,
        password: String,
        privateTwoUserOnly: Boolean,
        resetUnlockedUsers: Boolean = false
    ) {
        viewModelScope.launch {
            roomRepo.updateRoomLock(roomId, locked, password, privateTwoUserOnly, resetUnlockedUsers)
                .onSuccess {
                    _actionMessage.value = if (locked) {
                        if (privateTwoUserOnly) "Room locked (2-User Private Password: $password)" else "Room locked with password: $password"
                    } else {
                        "Room unlocked"
                    }
                }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to update room lock" }
        }
    }

    fun updateRoomMoreOptions(options: RoomMoreOptions, message: String? = null) {
        viewModelScope.launch {
            roomRepo.updateRoomMoreOptions(roomId, options)
                .onSuccess {
                    if (!message.isNullOrBlank()) {
                        _actionMessage.value = message
                    }
                }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to update room settings" }
        }
    }

    fun showNotice(message: String) {
        _actionMessage.value = message
    }

    fun unlockRoomWithPassword(enteredPassword: String, onUnlocked: () -> Unit = {}) {
        viewModelScope.launch {
            roomRepo.unlockRoomWithPassword(roomId, enteredPassword)
                .onSuccess {
                    _actionMessage.value = "Room unlocked"
                    onUnlocked()
                }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Incorrect password" }
        }
    }

    private companion object {
        const val TAG = "LiveRoomVM"
    }
}
