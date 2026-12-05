package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.audio.LiveAudioCallEngine
import com.example.data.model.GuestSeat
import com.example.data.model.LiveAudioCall
import com.example.data.model.LiveMessage
import com.example.data.model.LiveRoom
import com.example.data.model.LuckyPlayRecord
import com.example.data.model.LuckyPlayResult
import com.example.data.model.PkBattleRecord
import com.example.data.model.PlatformSettings
import com.example.data.model.RoomMoreOptions
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.VirtualGift
import com.example.data.model.findShopItemById
import com.example.data.preferences.BetaOptionsState
import com.example.ui.components.BindPipLifecycleController
import com.example.ui.components.GiftBadge
import com.example.ui.components.KeyRoomPasswordDialog
import com.example.ui.components.LocalIsInPipMode
import com.example.ui.components.RoomCoverImage
import com.example.ui.components.RoomMoreOptionsSheet
import com.example.ui.components.UserAvatar
import com.example.ui.components.VIP_ENTRANCE_DURATION_MS
import com.example.ui.components.VipRideEntranceOverlay
import com.example.ui.components.enterPipMode
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StarGold
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveRoomScreen(
    roomState: UiState<LiveRoom?>,
    messages: List<LiveMessage>,
    seats: List<GuestSeat>,
    audioCalls: List<LiveAudioCall> = emptyList(),
    gifts: List<VirtualGift>,
    activeGiftBurst: LiveMessage?,
    activeEntryBanner: LiveMessage? = null,
    luckyPlays: List<LuckyPlayRecord> = emptyList(),
    latestLuckyResult: LuckyPlayResult? = null,
    platformSettings: PlatformSettings = PlatformSettings(),
    currentUser: UserProfile,
    activeUsers: List<UserProfile>,
    liveRooms: List<LiveRoom> = emptyList(),
    pkHistory: List<PkBattleRecord> = emptyList(),
    latestEndedPkRecord: PkBattleRecord? = null,
    isFollowingHost: Boolean = false,
    betaOptions: BetaOptionsState = BetaOptionsState(),
    onToggleFollowHost: () -> Unit = {},
    actionMessage: String?,
    onClearMessage: () -> Unit,
    onClearGiftBurst: () -> Unit,
    onClearEntryBanner: () -> Unit = {},
    onClearLuckyResult: () -> Unit = {},
    onClearLatestPkResult: () -> Unit = {},
    onEnterRoom: (Boolean, UserProfile?) -> Unit,
    onAnnounceEquippedRide: (UserProfile) -> Unit = {},
    onLeaveRoom: (Boolean) -> Unit,
    onRecordHostStreamMinute: (isPartyRoom: Boolean) -> Unit = {},
    onEndRoom: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSendGift: (LiveRoom, VirtualGift, String, Long, String, String, Boolean) -> Unit,
    onClaimDailyLuckyTask: () -> Unit = {},
    onStartPk: (
        pkMode: String,
        opponentId: String,
        opponentName: String,
        opponentAvatarUrl: String,
        opponentRoomId: String,
        pkLabel: String,
        durationMinutes: Int
    ) -> Unit = { _, _, _, _, _, _, _ -> },
    onEndPk: (String) -> Unit = {},
    onReactPkSide: (pkSide: String, isLike: Boolean) -> Unit = { _, _ -> },
    onJoinSeat: (String) -> Unit,
    onInviteGuest: (String, UserProfile) -> Unit,
    onVacateSeat: (String) -> Unit,
    onToggleSeatLock: (String, Boolean) -> Unit,
    onToggleSeatMic: (String, Boolean) -> Unit,
    onSyncHostMicMuted: (Boolean) -> Unit = {},
    onRequestAudioCall: () -> Unit = {},
    onAttendAudioCall: (LiveAudioCall) -> Unit = {},
    onAttendAllAudioCalls: () -> Unit = {},
    onSetAudioCallOnAir: (String, Boolean) -> Unit = { _, _ -> },
    onToggleAudioCallMic: (String, Boolean) -> Unit = { _, _ -> },
    onCutAudioCall: (String) -> Unit = {},
    onCutAllAudioCalls: () -> Unit = {},
    onToggleMuteUser: (String, Boolean) -> Unit,
    onBlockUser: (String) -> Unit,
    onToggleModerator: (String, Boolean) -> Unit,
    onUpdateRoomLock: (locked: Boolean, password: String, privateTwoUserOnly: Boolean, resetUnlockedUsers: Boolean) -> Unit = { _, _, _, _ -> },
    onUpdateRoomMoreOptions: (options: RoomMoreOptions, notice: String?) -> Unit = { _, _ -> },
    onShowNotice: (String) -> Unit = {},
    onUnlockRoomWithPassword: (password: String, onUnlocked: () -> Unit) -> Unit = { _, _ -> },
    onReportRoom: (String, String, String) -> Unit,
    onToggleFollowUser: (UserProfile, Boolean) -> Unit = { _, _ -> },
    followingIds: Set<String> = emptySet(),
    onOpenDirectChat: (String) -> Unit = {},
    onOpenRoom: (String) -> Unit = {},
    onOpenShop: () -> Unit = {},
    onGoToWallet: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val room = (roomState as? UiState.Success)?.data
    val isHost = room?.hostId == currentUser.userId
    val isMod = room?.moderatorIds?.contains(currentUser.userId) == true
    val isMuted = room?.mutedUserIds?.contains(currentUser.userId) == true
    val isBlocked = room?.blockedUserIds?.contains(currentUser.userId) == true
    val isAuthorizedForRoom = room != null && room.status == "LIVE" && (
        !room.roomLocked ||
            isHost ||
            currentUser.role == "ADMIN" ||
            currentUser.userId in room.unlockedUserIds
        )

    var showGiftsSheet by remember { mutableStateOf(false) }
    var giftSheetInitialTab by remember { mutableStateOf("Lucky") }
    var giftTargetRecipient by remember { mutableStateOf<UserProfile?>(null) }
    var giftInitialRecipientId by remember { mutableStateOf<String?>(null) }
    var showGiftGalleryDialog by remember { mutableStateOf(false) }
    var showLuckyTasksDialog by remember { mutableStateOf(false) }
    var showPkSheet by remember { mutableStateOf(false) }
    var showPkResultsSheet by remember { mutableStateOf(false) }
    var selectedPkDashboardRecord by remember { mutableStateOf<PkBattleRecord?>(null) }
    var showCallManagerSheet by remember { mutableStateOf(false) }
    var giftPkSide by remember { mutableStateOf("LEFT") }
    var showControlsSheet by remember { mutableStateOf(false) }
    var showMoreOptionsSheet by remember { mutableStateOf(false) }
    var showRoomLockDialog by remember { mutableStateOf(false) }
    var showInviteSeatId by remember { mutableStateOf<String?>(null) }
    var showReportDialog by remember { mutableStateOf(false) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var hostMicMuted by remember { mutableStateOf(false) }
    var pendingCallAfterAudioPerm by remember { mutableStateOf(false) }
    var inspectedProfile by remember { mutableStateOf<UserProfile?>(null) }
    var inspectPkSide by remember { mutableStateOf<String?>(null) }
    var lastLiveSnapshot by remember { mutableStateOf<LiveRoom?>(null) }
    var liveElapsedSeconds by remember { mutableStateOf(0L) }

    val leftPkSenders = remember(messages, activeUsers, room?.pkActive) {
        if (room?.pkActive == true) aggregatePkGiftSenders(messages, activeUsers, "LEFT") else emptyList()
    }
    val rightPkSenders = remember(messages, activeUsers, room?.pkActive) {
        if (room?.pkActive == true) aggregatePkGiftSenders(messages, activeUsers, "RIGHT") else emptyList()
    }

    val audioEngine = remember(context) { LiveAudioCallEngine(context) }
    val localMicLevel by audioEngine.micLevel.collectAsStateWithLifecycle()
    val speakerEnabled by audioEngine.speakerphoneEnabled.collectAsStateWithLifecycle()

    DisposableEffect(audioEngine) {
        onDispose { audioEngine.release() }
    }

    var hasStreamPermissions by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val camOk = result[Manifest.permission.CAMERA] == true
        val micOk = result[Manifest.permission.RECORD_AUDIO] == true
        hasAudioPermission = micOk
        hasStreamPermissions = camOk && micOk
    }

    val audioOnlyPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (pendingCallAfterAudioPerm) {
            pendingCallAfterAudioPerm = false
            onRequestAudioCall()
        }
    }

    val triggerAudioCallRequest = {
        if (hasAudioPermission) {
            onRequestAudioCall()
        } else {
            pendingCallAfterAudioPerm = true
            audioOnlyPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val myAudioCall = remember(audioCalls, currentUser.userId) {
        audioCalls.firstOrNull { it.callerId == currentUser.userId }
    }
    val hasOnAirCallers = remember(audioCalls) {
        audioCalls.any { it.callStatus == "ON_AIR" }
    }

    LaunchedEffect(room?.id, room?.status, isHost, hostMicMuted, myAudioCall?.callStatus, myAudioCall?.micMuted, hasOnAirCallers, hasAudioPermission, isAuthorizedForRoom, isBlocked) {
        val roomLive = room != null && room.status == "LIVE" && !isBlocked && isAuthorizedForRoom
        val inVoiceCall = roomLive && ((isHost && hasOnAirCallers) || myAudioCall?.callStatus == "ON_AIR")
        val micOpen = if (isHost) !hostMicMuted else (myAudioCall?.callStatus == "ON_AIR" && !myAudioCall.micMuted)
        audioEngine.updateCallAudioState(inActiveVoiceCall = inVoiceCall, micOpen = micOpen)
    }

    LaunchedEffect(isHost, room?.roomType) {
        if (isHost && room?.roomType != "PARTY_VOICE" && !hasStreamPermissions) {
            permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
        } else if (isHost && room?.roomType == "PARTY_VOICE" && !hasAudioPermission) {
            audioOnlyPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(room) {
        if (room != null && room.status == "LIVE") {
            lastLiveSnapshot = room
        }
    }

    LaunchedEffect(room?.id, room?.status) {
        if (room != null && room.status == "LIVE") {
            val startSec = room.startedAt?.seconds
            while (true) {
                liveElapsedSeconds = if (startSec != null && startSec > 0L) {
                    (System.currentTimeMillis() / 1000L - startSec).coerceAtLeast(0L)
                } else {
                    liveElapsedSeconds + 1L
                }
                delay(1000L)
            }
        }
    }

    LaunchedEffect(room?.id, room?.status, isHost, room?.roomType) {
        if (room != null && room.status == "LIVE" && isHost) {
            val isParty = room.roomType != "LIVE"
            while (true) {
                delay(60_000L)
                onRecordHostStreamMinute(isParty)
            }
        }
    }

    var hasEnteredAuthorizedRoom by remember(room?.id) { mutableStateOf(false) }
    LaunchedEffect(room?.id, room?.status, isAuthorizedForRoom, isBlocked) {
        if (room != null && room.status == "LIVE" && isAuthorizedForRoom && !isBlocked && !hasEnteredAuthorizedRoom) {
            hasEnteredAuthorizedRoom = true
            onEnterRoom(room.hostId == currentUser.userId, currentUser)
        }
    }

    // Also trigger 5s entrance animation if profile/equippedRideId finishes syncing right after entering
    LaunchedEffect(room?.id, isAuthorizedForRoom, isBlocked, currentUser.equippedRideId, currentUser.userId) {
        if (room != null && room.status == "LIVE" && isAuthorizedForRoom && !isBlocked &&
            currentUser.userId.isNotBlank() && currentUser.equippedRideId.isNotBlank() && hasEnteredAuthorizedRoom
        ) {
            onAnnounceEquippedRide(currentUser)
        }
    }

    DisposableEffect(room?.id) {
        onDispose {
            if (room != null && hasEnteredAuthorizedRoom) {
                onLeaveRoom(room.hostId == currentUser.userId)
            }
        }
    }

    LaunchedEffect(actionMessage) {
        if (actionMessage != null) {
            snackbarHostState.showSnackbar(actionMessage)
            onClearMessage()
        }
    }

    LaunchedEffect(activeGiftBurst?.id) {
        if (activeGiftBurst != null) {
            delay(2800L)
            onClearGiftBurst()
        }
    }

    LaunchedEffect(activeEntryBanner?.id) {
        if (activeEntryBanner != null) {
            delay(VIP_ENTRANCE_DURATION_MS.toLong() + 150L)
            onClearEntryBanner()
        }
    }

    LaunchedEffect(latestLuckyResult) {
        if (latestLuckyResult != null) {
            delay(3600L)
            onClearLuckyResult()
        }
    }

    val isInPipMode = LocalIsInPipMode.current
    BindPipLifecycleController(
        enabled = betaOptions.pipEnabled,
        autoEnter = betaOptions.autoPipEnabled,
        active = room != null && room.status == "LIVE" && !isBlocked && isAuthorizedForRoom,
        aspectWidth = 9,
        aspectHeight = 16
    )

    BackHandler { onBack() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = ObsidianBg
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF130B24),
                            ObsidianBg,
                            Color(0xFF0A0614)
                        )
                    )
                )
        ) {
            when {
                roomState is UiState.Loading -> {
                    CircularProgressIndicator(
                        color = CoralPulse,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                room == null || room.status == "ENDED" -> {
                    val summaryRoom = room ?: lastLiveSnapshot
                    val earnedCoins = summaryRoom?.totalDiamondsEarned ?: 0L
                    val totalViewers = summaryRoom?.viewerCount ?: 0L
                    val hostDisplay = summaryRoom?.hostName?.ifBlank { "Live Star Host" } ?: "Live Star Host"
                    val streamTitle = summaryRoom?.title?.ifBlank { "Live Stream" } ?: "Live Stream"
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                            .testTag("broadcast_ended_summary")
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1D1433)),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, StarGold.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp)
                            ) {
                                if (summaryRoom != null) {
                                    UserAvatar(
                                        avatarUrl = summaryRoom.hostAvatarUrl,
                                        displayName = hostDisplay,
                                        size = 76.dp,
                                        online = false
                                    )
                                }
                                Text(
                                    text = if (room?.status == "ENDED" || summaryRoom != null) "Live Stream Ended" else "Room Unavailable",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                if (summaryRoom != null) {
                                    Text(
                                        text = "$hostDisplay • $streamTitle",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFD0C9E8),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Surface(
                                        color = StarGold.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                                            .testTag("ended_earned_coins_card")
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(16.dp)
                                        ) {
                                            Text(
                                                text = "TOTAL COINS EARNED",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = StarGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "+$earnedCoins Coins",
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = StarGold,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("$totalViewers", style = MaterialTheme.typography.titleMedium, color = CyanGlow, fontWeight = FontWeight.Bold)
                                            Text("Viewers", style = MaterialTheme.typography.labelSmall, color = Color(0xFFB8B0CE))
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(formatDuration(liveElapsedSeconds), style = MaterialTheme.typography.titleMedium, color = EmeraldLive, fontWeight = FontWeight.Bold)
                                            Text("Duration", style = MaterialTheme.typography.labelSmall, color = Color(0xFFB8B0CE))
                                        }
                                    }
                                } else {
                                    Text(
                                        text = "This live stream has finished.",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color(0xFFD0C9E8)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = onBack,
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("ended_back_to_discover_button")
                                ) {
                                    Text("Back to Discover", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                isBlocked -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        Icon(Icons.Filled.Block, contentDescription = null, tint = CoralPulse, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("You were blocked from this room", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onBack) { Text("Return Home") }
                    }
                }
                !isAuthorizedForRoom -> {
                    val twoUserFull = room.privateTwoUserOnly &&
                        room.unlockedUserIds.isNotEmpty() &&
                        currentUser.userId !in room.unlockedUserIds
                    var passwordEntry by remember(room.id) { mutableStateOf("") }
                    var showPasswordText by remember(room.id) { mutableStateOf(false) }
                    var verifyingUnlock by remember(room.id) { mutableStateOf(false) }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                            .testTag("room_password_gate")
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1330)),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, StarGold.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp)
                            ) {
                                Surface(
                                    color = CoralPulse.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Room Locked",
                                        tint = StarGold,
                                        modifier = Modifier
                                            .padding(14.dp)
                                            .size(34.dp)
                                    )
                                }
                                UserAvatar(
                                    avatarUrl = room.hostAvatarUrl,
                                    displayName = room.hostName,
                                    size = 60.dp,
                                    online = true
                                )
                                Text(
                                    text = if (room.roomType == "PARTY_VOICE") "Private Audio Room" else "Private Live Room",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "${room.hostName} • ${room.title}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CyanGlow,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Surface(
                                    color = ElectricViolet.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = when {
                                            twoUserFull -> "Room Full: 2-User Private Lock (Host + 1 user inside)"
                                            room.privateTwoUserOnly -> "2-User Private Lock • Enter password to join Host"
                                            else -> "Password Protected Room • Enter password to enter"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (twoUserFull) CoralPulse else StarGold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }

                                if (!twoUserFull) {
                                    OutlinedTextField(
                                        value = passwordEntry,
                                        onValueChange = { passwordEntry = it.take(32) },
                                        label = { Text("Enter Room Password") },
                                        singleLine = true,
                                        visualTransformation = if (showPasswordText) {
                                            VisualTransformation.None
                                        } else {
                                            PasswordVisualTransformation()
                                        },
                                        trailingIcon = {
                                            IconButton(onClick = { showPasswordText = !showPasswordText }) {
                                                Icon(
                                                    imageVector = if (showPasswordText) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                    contentDescription = "Toggle password visibility",
                                                    tint = Color.White
                                                )
                                            }
                                        },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            focusedBorderColor = StarGold,
                                            unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                                            focusedLabelColor = StarGold,
                                            unfocusedLabelColor = Color(0xFFC4BBE0)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("room_password_input")
                                    )

                                    Button(
                                        onClick = {
                                            verifyingUnlock = true
                                            onUnlockRoomWithPassword(passwordEntry.trim()) {
                                                verifyingUnlock = false
                                            }
                                        },
                                        enabled = passwordEntry.trim().isNotEmpty() && !verifyingUnlock,
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("unlock_room_button")
                                    ) {
                                        Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (verifyingUnlock) "Unlocking..." else "Unlock & Enter",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = onBack,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                        .testTag("locked_room_back_button")
                                ) {
                                    Text("Return Home", color = Color.White)
                                }
                            }
                        }
                    }
                }
                else -> {
                    val isPartyRoom = room.roomType == "PARTY_VOICE" || room.roomType == "PARTY_VIDEO"
                    val handleToggleHostMic = {
                        val nextMuted = !hostMicMuted
                        hostMicMuted = nextMuted
                        onSyncHostMicMuted(nextMuted)
                    }
                    if (isPartyRoom) {
                        PartyRoomContent(
                            room = room,
                            seats = seats,
                            messages = messages,
                            audioCalls = audioCalls,
                            liveRooms = liveRooms,
                            currentUser = currentUser,
                            isHost = isHost,
                            isMod = isMod,
                            isMuted = isMuted,
                            isVoiceParty = room.roomType == "PARTY_VOICE",
                            hasStreamPermissions = hasStreamPermissions,
                            useFrontCamera = useFrontCamera,
                            hostMicMuted = hostMicMuted,
                            localMicLevel = localMicLevel,
                            isFollowingHost = isFollowingHost,
                            pipEnabled = betaOptions.pipEnabled,
                            platformSettings = platformSettings,
                            activeUsers = activeUsers,
                            activeGiftBurst = activeGiftBurst,
                            onEnterPip = { enterPipMode(context, 9, 16) },
                            onToggleFollowHost = onToggleFollowHost,
                            onToggleCameraFlip = { useFrontCamera = !useFrontCamera },
                            onRequestStreamPermissions = {
                                permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
                            },
                            onToggleHostMic = handleToggleHostMic,
                            onSendMessage = onSendMessage,
                            onOpenGifts = {
                                if (!isHost && !room.allowAudienceGifts) {
                                    onShowNotice("Host has paused audience gifting in this room")
                                } else {
                                    giftTargetRecipient = null
                                    giftInitialRecipientId = null
                                    giftSheetInitialTab = "Gift"
                                    showGiftsSheet = true
                                }
                            },
                            onOpenLuckyPlay = {
                                if (!isHost && !room.allowAudienceGifts) {
                                    onShowNotice("Host has paused audience gifting in this room")
                                } else {
                                    giftTargetRecipient = null
                                    giftInitialRecipientId = null
                                    giftSheetInitialTab = "Lucky Play"
                                    showGiftsSheet = true
                                }
                            },
                            onGiftUser = { targetId, targetName, targetAvatar ->
                                if (!isHost && !room.allowAudienceGifts) {
                                    onShowNotice("Host has paused audience gifting in this room")
                                } else {
                                    giftTargetRecipient = activeUsers.firstOrNull { it.userId == targetId }
                                        ?: UserProfile(
                                            userId = targetId,
                                            displayName = targetName.ifBlank { "User" },
                                            avatarUrl = targetAvatar
                                        )
                                    giftInitialRecipientId = targetId
                                    giftSheetInitialTab = "Gift"
                                    showGiftsSheet = true
                                }
                            },
                            onOpenShop = onOpenShop,
                            onOpenGiftGallery = { showGiftGalleryDialog = true },
                            onOpenLuckyTasks = { showLuckyTasksDialog = true },
                            onQuickBoostPkSide = { side ->
                                if (!isHost && !room.allowAudienceGifts) {
                                    onShowNotice("Host has paused audience gifting in this room")
                                } else {
                                    giftTargetRecipient = null
                                    giftInitialRecipientId = null
                                    giftPkSide = side
                                    giftSheetInitialTab = "Lucky Play"
                                    showGiftsSheet = true
                                }
                            },
                            leftPkSenders = leftPkSenders,
                            rightPkSenders = rightPkSenders,
                            onReactPkSide = onReactPkSide,
                            onInspectPkSide = { side -> inspectPkSide = side },
                            onOpenControls = { showControlsSheet = true },
                            onOpenReport = { showReportDialog = true },
                            onShareRoom = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "Join ${room.hostName}'s Party Room on Live Star: ${room.title}")
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Party Room"))
                            },
                            onJoinSeat = onJoinSeat,
                            onVacateSeat = onVacateSeat,
                            onInviteSeat = { showInviteSeatId = it },
                            onToggleSeatLock = onToggleSeatLock,
                            onToggleSeatMic = onToggleSeatMic,
                            onOpenPk = { showPkSheet = true },
                            pkMatchesCount = pkHistory.size,
                            onOpenPkResults = { showPkResultsSheet = true },
                            onEndPk = {
                                onEndPk(
                                    "${room.hostName} (${room.pkLeftScore}) vs ${room.pkOpponentName.ifBlank { "Challenger" }} (${room.pkRightScore})"
                                )
                            },
                            onRequestAudioCall = triggerAudioCallRequest,
                            onAttendAudioCall = onAttendAudioCall,
                            onSetAudioCallOnAir = onSetAudioCallOnAir,
                            onToggleAudioCallMic = onToggleAudioCallMic,
                            onCutAudioCall = onCutAudioCall,
                            onOpenCallManager = { showCallManagerSheet = true },
                            onOpenLockSettings = { showRoomLockDialog = true },
                            onOpenMoreOptions = { showMoreOptionsSheet = true },
                            onOpenHostProfile = {
                                inspectedProfile = activeUsers.firstOrNull { it.userId == room.hostId }
                                    ?: UserProfile(
                                        userId = room.hostId,
                                        starId = room.hostStarId,
                                        displayName = room.hostName,
                                        avatarUrl = room.hostAvatarUrl,
                                        originalLivePhotoUrl = room.hostCoverPhotoUrl,
                                        online = true
                                    )
                            },
                            onEndOrLeaveRoom = { if (isHost) onEndRoom() else onBack() },
                            cameraPreviewContent = { camModifier ->
                                CameraPreviewSurface(
                                    useFrontCamera = useFrontCamera,
                                    modifier = camModifier
                                )
                            }
                        )
                    } else {
                        VideoLiveRoomContent(
                            room = room,
                            seats = seats,
                            messages = messages,
                            audioCalls = audioCalls,
                            liveRooms = liveRooms,
                            currentUser = currentUser,
                            isHost = isHost,
                            isMod = isMod,
                            isMuted = isMuted,
                            hasStreamPermissions = hasStreamPermissions,
                            useFrontCamera = useFrontCamera,
                            hostMicMuted = hostMicMuted,
                            localMicLevel = localMicLevel,
                            speakerEnabled = speakerEnabled,
                            isFollowingHost = isFollowingHost,
                            pipEnabled = betaOptions.pipEnabled,
                            platformSettings = platformSettings,
                            activeUsers = activeUsers,
                            onEnterPip = { enterPipMode(context, 9, 16) },
                            onToggleFollowHost = onToggleFollowHost,
                            onToggleCameraFlip = { useFrontCamera = !useFrontCamera },
                            onRequestStreamPermissions = {
                                permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
                            },
                            onToggleHostMic = handleToggleHostMic,
                            onSendMessage = onSendMessage,
                            onOpenGifts = {
                                if (!isHost && !room.allowAudienceGifts) {
                                    onShowNotice("Host has paused audience gifting in this room")
                                } else {
                                    giftTargetRecipient = null
                                    giftInitialRecipientId = null
                                    giftSheetInitialTab = "Gift"
                                    showGiftsSheet = true
                                }
                            },
                            onOpenLuckyPlay = {
                                if (!isHost && !room.allowAudienceGifts) {
                                    onShowNotice("Host has paused audience gifting in this room")
                                } else {
                                    giftTargetRecipient = null
                                    giftInitialRecipientId = null
                                    giftSheetInitialTab = "Lucky Play"
                                    showGiftsSheet = true
                                }
                            },
                            onGiftUser = { targetId, targetName, targetAvatar ->
                                if (!isHost && !room.allowAudienceGifts) {
                                    onShowNotice("Host has paused audience gifting in this room")
                                } else {
                                    giftTargetRecipient = activeUsers.firstOrNull { it.userId == targetId }
                                        ?: UserProfile(
                                            userId = targetId,
                                            displayName = targetName.ifBlank { "User" },
                                            avatarUrl = targetAvatar
                                        )
                                    giftInitialRecipientId = targetId
                                    giftSheetInitialTab = "Gift"
                                    showGiftsSheet = true
                                }
                            },
                            onOpenShop = onOpenShop,
                            onOpenGiftGallery = { showGiftGalleryDialog = true },
                            onOpenLuckyTasks = { showLuckyTasksDialog = true },
                            onQuickBoostPkSide = { side ->
                                if (!isHost && !room.allowAudienceGifts) {
                                    onShowNotice("Host has paused audience gifting in this room")
                                } else {
                                    giftTargetRecipient = null
                                    giftInitialRecipientId = null
                                    giftPkSide = side
                                    giftSheetInitialTab = "Lucky Play"
                                    showGiftsSheet = true
                                }
                            },
                            leftPkSenders = leftPkSenders,
                            rightPkSenders = rightPkSenders,
                            onReactPkSide = onReactPkSide,
                            onInspectPkSide = { side -> inspectPkSide = side },
                            onOpenControls = { showControlsSheet = true },
                            onOpenReport = { showReportDialog = true },
                            onShareRoom = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "Watch ${room.hostName} live on Live Star: ${room.title}")
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Live Stream"))
                            },
                            onJoinSeat = onJoinSeat,
                            onVacateSeat = onVacateSeat,
                            onInviteSeat = { showInviteSeatId = it },
                            onToggleSeatLock = onToggleSeatLock,
                            onToggleSeatMic = onToggleSeatMic,
                            onOpenPk = { showPkSheet = true },
                            pkMatchesCount = pkHistory.size,
                            onOpenPkResults = { showPkResultsSheet = true },
                            onEndPk = {
                                onEndPk(
                                    "${room.hostName} (${room.pkLeftScore}) vs ${room.pkOpponentName.ifBlank { "Challenger" }} (${room.pkRightScore})"
                                )
                            },
                            onRequestAudioCall = triggerAudioCallRequest,
                            onAttendAudioCall = onAttendAudioCall,
                            onSetAudioCallOnAir = onSetAudioCallOnAir,
                            onToggleAudioCallMic = onToggleAudioCallMic,
                            onCutAudioCall = onCutAudioCall,
                            onToggleSpeaker = { audioEngine.setSpeakerphone(!speakerEnabled) },
                            onOpenCallManager = { showCallManagerSheet = true },
                            onOpenLockSettings = { showRoomLockDialog = true },
                            onOpenMoreOptions = { showMoreOptionsSheet = true },
                            onOpenHostProfile = {
                                inspectedProfile = activeUsers.firstOrNull { it.userId == room.hostId }
                                    ?: UserProfile(
                                        userId = room.hostId,
                                        starId = room.hostStarId,
                                        displayName = room.hostName,
                                        avatarUrl = room.hostAvatarUrl,
                                        originalLivePhotoUrl = room.hostCoverPhotoUrl,
                                        online = true
                                    )
                            },
                            onEndOrLeaveRoom = { if (isHost) onEndRoom() else onBack() }
                        )
                    }

                    // Full-stage ~5-second Animated VIP Ride Entrance Showcase (Sher, Car, Motorcycle, Cycle)
                    AnimatedVisibility(
                        visible = activeEntryBanner != null && !isInPipMode,
                        enter = fadeIn() + scaleIn(initialScale = 0.94f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
                        exit = fadeOut() + scaleOut(targetScale = 1.04f),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        activeEntryBanner?.let { entryMsg ->
                            val frameId = if (entryMsg.senderId == currentUser.userId) {
                                currentUser.equippedFrameId
                            } else {
                                activeUsers.firstOrNull { it.userId == entryMsg.senderId }?.equippedFrameId ?: ""
                            }
                            VipRideEntranceOverlay(
                                rideId = entryMsg.entryRideId,
                                rideName = entryMsg.entryRideName,
                                senderName = entryMsg.senderName,
                                senderAvatarUrl = entryMsg.senderAvatarUrl,
                                senderFrameId = frameId,
                                onDismiss = onClearEntryBanner
                            )
                        }
                    }

                    // Animated Lucky Play Award Overlay (compact bottom banner)
                    AnimatedVisibility(
                        visible = latestLuckyResult != null && !isInPipMode,
                        enter = scaleIn(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                        exit = scaleOut() + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(start = 10.dp, end = 10.dp, bottom = 54.dp)
                    ) {
                        latestLuckyResult?.let { res ->
                            LuckyWinCelebrationCard(
                                result = res,
                                onDismiss = onClearLuckyResult
                            )
                        }
                    }

                    // Animated Gift Burst Overlay (compact bottom banner, never full/center screen)
                    AnimatedVisibility(
                        visible = activeGiftBurst != null && !isInPipMode,
                        enter = scaleIn(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                        exit = scaleOut() + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(start = 10.dp, end = 10.dp, bottom = 54.dp)
                    ) {
                        activeGiftBurst?.let { giftMsg ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xEE22153D)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, StarGold, RoundedCornerShape(14.dp))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                ) {
                                    GiftBadge(iconKey = "crown", size = 32.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        val qtyPrefix = if (giftMsg.giftCount > 1L) "${giftMsg.giftCount}x " else ""
                                        Text(
                                            text = "${giftMsg.senderName} sent $qtyPrefix${giftMsg.giftName}!",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = StarGold,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val luckyLine = if (giftMsg.luckyReturnCoins > 0L) {
                                            " • Lucky +${giftMsg.luckyReturnCoins} (${giftMsg.luckyMultiplierLabel})"
                                        } else {
                                            ""
                                        }
                                        val backGiftLine = if (giftMsg.backGiftName.isNotBlank()) {
                                            " • +Back Gift: ${giftMsg.backGiftName}"
                                        } else {
                                            ""
                                        }
                                        Text(
                                            text = "+${giftMsg.giftCoins} Coins Gift Shower$luckyLine$backGiftLine",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Virtual Gifts + Lucky Play Bottom Sheet (Screenshot Menu)
    if (showGiftsSheet && room != null) {
        LuckyGiftBottomSheet(
            room = room,
            seats = seats,
            remoteGifts = gifts,
            currentUser = currentUser,
            luckyPlays = luckyPlays,
            settings = platformSettings,
            initialPkSide = giftPkSide,
            initialTab = giftSheetInitialTab,
            extraRecipient = giftTargetRecipient,
            initialRecipientId = giftInitialRecipientId,
            activeUsers = activeUsers,
            onDismiss = {
                showGiftsSheet = false
                giftTargetRecipient = null
                giftInitialRecipientId = null
            },
            onSendGift = { gift, pkSide, qty, recipientId, recipientName, useFromBag ->
                onSendGift(room, gift, pkSide, qty, recipientId, recipientName, useFromBag)
            },
            onOpenLuckyTasks = { showLuckyTasksDialog = true },
            onOpenWallet = onGoToWallet
        )
    }

    if (showGiftGalleryDialog) {
        GiftGalleryDialog(
            currentUser = currentUser,
            onDismiss = { showGiftGalleryDialog = false }
        )
    }

    if (showLuckyTasksDialog) {
        LuckyGiftTasksDialog(
            currentUser = currentUser,
            settings = platformSettings,
            luckyPlays = luckyPlays,
            onClaimDailyReward = onClaimDailyLuckyTask,
            onDismiss = { showLuckyTasksDialog = false }
        )
    }

    // PK Battle Picker Sheet (Live Video PK & Live Audio PK)
    if (showPkSheet && room != null) {
        PkBattlePickerSheet(
            currentRoom = room,
            currentUser = currentUser,
            liveRooms = liveRooms,
            activeUsers = activeUsers,
            pkHistory = pkHistory,
            onDismiss = { showPkSheet = false },
            onStartPk = onStartPk
        )
    }

    if (showPkResultsSheet && room != null) {
        PkResultsDashboardSheet(
            room = room,
            pkHistory = pkHistory,
            onSelectRecord = { rec ->
                showPkResultsSheet = false
                selectedPkDashboardRecord = rec
            },
            onDismiss = { showPkResultsSheet = false }
        )
    }

    val activePkDashboard = selectedPkDashboardRecord ?: latestEndedPkRecord
    if (activePkDashboard != null) {
        val showLiveSendersForRecord = activePkDashboard.id == latestEndedPkRecord?.id
        PkResultDashboardDialog(
            record = activePkDashboard,
            leftSenders = if (showLiveSendersForRecord) aggregatePkGiftSenders(messages, activeUsers, "LEFT") else emptyList(),
            rightSenders = if (showLiveSendersForRecord) aggregatePkGiftSenders(messages, activeUsers, "RIGHT") else emptyList(),
            onOpenWalletPayout = onGoToWallet,
            onDismiss = {
                selectedPkDashboardRecord = null
                onClearLatestPkResult()
            }
        )
    }

    if (inspectPkSide != null && room != null) {
        PkSupportersDataSheet(
            room = room,
            initialSide = inspectPkSide ?: "LEFT",
            currentUserId = currentUser.userId,
            activeUsers = activeUsers,
            leftSenders = leftPkSenders,
            rightSenders = rightPkSenders,
            onReactSide = onReactPkSide,
            onOpenUserProfile = { target -> inspectedProfile = target },
            onDismiss = { inspectPkSide = null }
        )
    }

    // Host Multi-User Live Audio Call Manager Sheet
    if (showCallManagerSheet && room != null) {
        LiveCallManagerSheet(
            audioCalls = audioCalls,
            isHost = isHost,
            hostMicMuted = hostMicMuted,
            speakerEnabled = speakerEnabled,
            onToggleHostMic = {
                val nextMuted = !hostMicMuted
                hostMicMuted = nextMuted
                onSyncHostMicMuted(nextMuted)
            },
            onToggleSpeaker = { audioEngine.setSpeakerphone(!speakerEnabled) },
            onAttendCall = onAttendAudioCall,
            onAttendAll = onAttendAllAudioCalls,
            onSetCallOnAir = onSetAudioCallOnAir,
            onToggleCallerMic = onToggleAudioCallMic,
            onCutCall = onCutAudioCall,
            onCutAllCalls = onCutAllAudioCalls,
            onDismiss = { showCallManagerSheet = false }
        )
    }

    // Host & Moderator Controls Sheet (compact bottom sheet)
    if (showControlsSheet && room != null) {
        ModalBottomSheet(
            onDismissRequest = { showControlsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            dragHandle = null
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .heightIn(max = 360.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("Host & Moderator Controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                Text("Seat Locks", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(seats, key = { it.id }) { seat ->
                        val locked = seat.seatStatus == "LOCKED"
                        OutlinedButton(
                            onClick = { onToggleSeatLock(seat.id, !locked) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                "S${seat.seatIndex + 1}: ${if (locked) "Unlock" else "Lock"}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                Text("Active Users Moderation", style = MaterialTheme.typography.labelMedium)
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.heightIn(max = 140.dp)
                ) {
                    items(activeUsers.filter { it.userId != room.hostId }, key = { it.userId }) { user ->
                        val muted = room.mutedUserIds.contains(user.userId)
                        val mod = room.moderatorIds.contains(user.userId)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                UserAvatar(user.avatarUrl, user.displayName, size = 28.dp, online = user.online)
                                Spacer(modifier = Modifier.width(7.dp))
                                Column {
                                    Text(user.displayName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(user.starId, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                IconButton(
                                    onClick = { onToggleMuteUser(user.userId, !muted) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.VolumeOff,
                                        contentDescription = "Mute",
                                        tint = if (muted) CoralPulse else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                if (isHost) {
                                    IconButton(
                                        onClick = { onToggleModerator(user.userId, !mod) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Shield,
                                            contentDescription = "Moderator",
                                            tint = if (mod) StarGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onBlockUser(user.userId) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Block,
                                        contentDescription = "Block",
                                        tint = CoralPulse,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (isHost) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                showControlsSheet = false
                                showRoomLockDialog = true
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                        ) {
                            Icon(
                                imageVector = if (room.roomLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                                contentDescription = null,
                                tint = StarGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (room.roomLocked) "Room Lock" else "Lock Room",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = {
                                showControlsSheet = false
                                onEndRoom()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                        ) {
                            Text("End Live Stream", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }
                }
            }
        }
    }

    if (showMoreOptionsSheet && room != null) {
        RoomMoreOptionsSheet(
            options = room.toMoreOptions(),
            roomLocked = room.roomLocked,
            roomPassword = room.roomPassword,
            privateTwoUserOnly = room.privateTwoUserOnly,
            isHost = isHost,
            showThemeSelector = false,
            onOptionsChanged = { updated, notice ->
                if (isHost) {
                    onUpdateRoomMoreOptions(updated, notice)
                } else if (!notice.isNullOrBlank()) {
                    onShowNotice(notice)
                }
            },
            onOpenKeyRoomLock = { showRoomLockDialog = true },
            onDismiss = { showMoreOptionsSheet = false }
        )
    }

    if (showRoomLockDialog && room != null && isHost) {
        KeyRoomPasswordDialog(
            initialLocked = room.roomLocked,
            initialPassword = room.roomPassword,
            initialTwoUserOnly = room.privateTwoUserOnly,
            unlockedUsersCount = room.unlockedUserIds.size,
            onDismiss = { showRoomLockDialog = false },
            onSave = { locked, password, twoUserOnly, resetUnlocked ->
                onUpdateRoomLock(locked, password, twoUserOnly, resetUnlocked)
                showRoomLockDialog = false
            }
        )
    }

    // Invite Guest to Seat Bottom Sheet
    if (showInviteSeatId != null) {
        val seatId = showInviteSeatId!!
        ModalBottomSheet(
            onDismissRequest = { showInviteSeatId = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            dragHandle = null
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .heightIn(max = 310.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Invite Guest to Seat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    TextButton(
                        onClick = { showInviteSeatId = null },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("Close", style = MaterialTheme.typography.labelMedium)
                    }
                }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.heightIn(max = 195.dp)
                ) {
                    items(activeUsers.filter { it.userId != currentUser.userId }, key = { it.userId }) { user ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onInviteGuest(seatId, user)
                                    showInviteSeatId = null
                                }
                                .padding(vertical = 5.dp)
                        ) {
                            UserAvatar(user.avatarUrl, user.displayName, size = 28.dp, online = user.online)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(user.displayName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text(user.starId, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }

    // Report Room Bottom Sheet
    if (showReportDialog && room != null) {
        var reason by remember { mutableStateOf("Inappropriate content") }
        var details by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { showReportDialog = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            dragHandle = null
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .heightIn(max = 300.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("Report Live Room", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Details") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(
                        onClick = { showReportDialog = false },
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                    ) { Text("Cancel") }
                    Button(
                        onClick = {
                            onReportRoom(room.id, reason, details.ifBlank { "Reported from live room" })
                            showReportDialog = false
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                    ) { Text("Submit") }
                }
            }
        }
    }

    if (inspectedProfile != null) {
        val target = inspectedProfile!!
        val isFollowingTarget = followingIds.contains(target.userId)
        UserPublicProfileSheet(
            profile = target,
            currentUserId = currentUser.userId,
            liveRooms = liveRooms,
            isFollowing = isFollowingTarget,
            onToggleFollow = { onToggleFollowUser(target, isFollowingTarget) },
            onWatchLive = if (target.userId != room?.hostId) { rId -> onOpenRoom(rId) } else null,
            onMessage = { peer -> onOpenDirectChat(peer.userId) },
            onReport = { peer ->
                onReportRoom(peer.userId, "User profile report", "Reported from live room")
            },
            onDismiss = { inspectedProfile = null }
        )
    }
}

@Composable
private fun CameraPreviewSurface(
    useFrontCamera: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    DisposableEffect(lifecycleOwner, useFrontCamera) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        var providerRef: ProcessCameraProvider? = null
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                providerRef = cameraProvider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val preferred = if (useFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                val selector = when {
                    cameraProvider.hasCamera(preferred) -> preferred
                    cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                    else -> CameraSelector.DEFAULT_FRONT_CAMERA
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
            } catch (_: Exception) {
                // Fallback gracefully on devices without front/back camera lens
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            providerRef?.unbindAll()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier.testTag("camerax_preview_view")
    )
}
