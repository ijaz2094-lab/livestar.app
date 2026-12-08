package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GuestSeat
import com.example.data.model.LiveAudioCall
import com.example.data.model.LiveMessage
import com.example.data.model.LiveRoom
import com.example.data.model.PlatformSettings
import com.example.data.model.UserProfile
import com.example.data.model.resolvedCrownSeats
import com.example.ui.components.LocalIsInPipMode
import com.example.ui.components.UserAvatar
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold

private enum class PartyChatFilter(val label: String) {
    ALL("All"),
    ROOM("Room"),
    CHAT("Chat")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartyRoomContent(
    room: LiveRoom,
    seats: List<GuestSeat>,
    messages: List<LiveMessage>,
    audioCalls: List<LiveAudioCall> = emptyList(),
    liveRooms: List<LiveRoom> = emptyList(),
    currentUser: UserProfile,
    isHost: Boolean,
    isMod: Boolean,
    isMuted: Boolean,
    isVoiceParty: Boolean,
    hasStreamPermissions: Boolean,
    hasCameraPermission: Boolean = hasStreamPermissions,
    useFrontCamera: Boolean,
    hostMicMuted: Boolean,
    localMicLevel: Float = 0f,
    isFollowingHost: Boolean = false,
    pipEnabled: Boolean = true,
    platformSettings: PlatformSettings = PlatformSettings(),
    activeUsers: List<UserProfile> = emptyList(),
    activeGiftBurst: LiveMessage?,
    onEnterPip: () -> Unit = {},
    onToggleFollowHost: () -> Unit = {},
    onToggleCameraFlip: () -> Unit,
    onRequestStreamPermissions: () -> Unit,
    onRequestCameraPermission: () -> Unit = onRequestStreamPermissions,
    onToggleHostMic: () -> Unit,
    onToggleHostCamera: () -> Unit = {},
    onSendMessage: (String) -> Unit,
    onOpenGifts: () -> Unit,
    onOpenLuckyPlay: () -> Unit = onOpenGifts,
    onGiftUser: (userId: String, displayName: String, avatarUrl: String) -> Unit = { _, _, _ -> },
    onOpenShop: () -> Unit = {},
    onOpenGiftGallery: () -> Unit = {},
    onOpenLuckyTasks: () -> Unit = {},
    onQuickBoostPkSide: (String) -> Unit = {},
    leftPkSenders: List<PkGiftSenderSummary> = emptyList(),
    rightPkSenders: List<PkGiftSenderSummary> = emptyList(),
    onReactPkSide: (side: String, isLike: Boolean) -> Unit = { _, _ -> },
    onInspectPkSide: (side: String) -> Unit = {},
    onOpenControls: () -> Unit,
    onOpenReport: () -> Unit,
    onShareRoom: () -> Unit,
    onOpenKickUser: (userId: String, displayName: String) -> Unit = { _, _ -> },
    onJoinSeat: (String) -> Unit,
    onVacateSeat: (String) -> Unit,
    onInviteSeat: (String) -> Unit,
    onToggleSeatLock: (String, Boolean) -> Unit,
    onToggleAllSeatsLock: (Boolean) -> Unit = {},
    onToggleSeatMic: (String, Boolean) -> Unit,
    onToggleSeatCamera: (String, Boolean) -> Unit = { _, _ -> },
    onOpenPk: () -> Unit,
    pkMatchesCount: Int = 0,
    onOpenPkResults: () -> Unit = {},
    onEndPk: () -> Unit,
    onRequestAudioCall: (String, Long) -> Unit = { _, _ -> },
    onAttendAudioCall: (LiveAudioCall) -> Unit = {},
    onRejectAudioCall: (String, String) -> Unit = { _, _ -> },
    onSetAudioCallOnAir: (String, Boolean) -> Unit = { _, _ -> },
    onToggleAudioCallMic: (String, Boolean) -> Unit = { _, _ -> },
    onCutAudioCall: (String) -> Unit = {},
    onOpenCallManager: () -> Unit = {},
    onOpenLockSettings: () -> Unit = {},
    onOpenMoreOptions: () -> Unit = {},
    onOpenHostProfile: () -> Unit = {},
    visitorBoxElapsedSeconds: Long = 0L,
    visitorBoxClaiming: Boolean = false,
    onVisitorBoxClick: () -> Unit = {},
    onEndOrLeaveRoom: () -> Unit,
    cameraPreviewContent: @Composable (Modifier) -> Unit
) {
    val hostUser = remember(activeUsers, room.hostId) {
        activeUsers.firstOrNull { it.userId == room.hostId }
    }
    val hostOriginalAvatar = remember(
        hostUser?.originalLivePhotoUrl,
        hostUser?.avatarUrl,
        room.hostId,
        room.hostAvatarUrl,
        room.hostCoverPhotoUrl,
        currentUser.userId,
        currentUser.originalLivePhotoUrl,
        currentUser.avatarUrl
    ) {
        when {
            room.hostId == currentUser.userId -> currentUser.originalLivePhotoUrl.ifBlank { currentUser.avatarUrl }
            hostUser != null -> hostUser.originalLivePhotoUrl.ifBlank { hostUser.avatarUrl }
            else -> ""
        }.ifBlank { room.hostCoverPhotoUrl }.ifBlank { room.hostAvatarUrl }
    }
    val hostFrameId = remember(hostUser?.equippedFrameId, room.hostId, currentUser.userId, currentUser.equippedFrameId) {
        if (room.hostId == currentUser.userId) {
            currentUser.equippedFrameId
        } else {
            hostUser?.equippedFrameId ?: ""
        }
    }
    val hostPkWins = remember(room.hostPkWins, hostUser?.pkWinsCount) {
        maxOf(room.hostPkWins, hostUser?.pkWinsCount ?: 0L)
    }
    val mySeat = seats.firstOrNull { it.guestId == currentUser.userId && it.seatStatus == "OCCUPIED" }
    val hasSeatApproval = mySeat != null || currentUser.userId in room.approvedSeatUserIds
    val joinableSeat = seats.firstOrNull {
        it.seatStatus == "INVITED" && it.guestId == currentUser.userId
    } ?: seats.firstOrNull { it.seatStatus == "OPEN" }
    val occupiedCount = seats.count { it.seatStatus == "OCCUPIED" }
    val ringingCalls = remember(audioCalls) { audioCalls.filter { it.callStatus == "RINGING" } }
    val myCall = remember(audioCalls, currentUser.userId) {
        audioCalls.firstOrNull { it.callerId == currentUser.userId }
    }
    val handleCutOrRejectCall: (String) -> Unit = { callerId ->
        val targetCall = audioCalls.firstOrNull { it.callerId == callerId }
        if (targetCall?.callStatus == "RINGING") {
            onRejectAudioCall(callerId, targetCall.callerName)
        } else {
            onCutAudioCall(callerId)
        }
    }

    var chatTab by remember { mutableStateOf(PartyChatFilter.ALL) }
    var showChatComposer by remember { mutableStateOf(false) }
    var showEmojiStrip by remember { mutableStateOf(false) }
    var chatInput by remember { mutableStateOf("") }
    var cheeredHost by remember { mutableStateOf(false) }
    var selectedSeatId by remember { mutableStateOf<String?>(null) }
    var showSeatLockManagerSheet by remember { mutableStateOf(false) }

    val crownCount = room.resolvedCrownSeats()
    val lowerSeats = remember(seats, crownCount) { if (seats.size > crownCount) seats.drop(crownCount) else emptyList() }
    val lockedSeatsCount = remember(seats) { seats.count { it.seatStatus == "LOCKED" } }

    val filteredMessages = remember(messages, chatTab) {
        when (chatTab) {
            PartyChatFilter.ALL -> messages
            PartyChatFilter.ROOM -> messages.filter { it.messageType == "SYSTEM" || it.messageType == "GIFT" }
            PartyChatFilter.CHAT -> messages.filter { it.messageType == "CHAT" }
        }
    }

    val latestGift = activeGiftBurst ?: messages.lastOrNull { it.messageType == "GIFT" }
    val hourlyProgress = ((room.totalDiamondsEarned % 3000L) / 3000f).coerceIn(0f, 1f)
    val hourlyPercent = (hourlyProgress * 100).toInt()
    val stageScrollState = rememberScrollState()
    val isInPipMode = LocalIsInPipMode.current

    fun resolveSeatAvatar(seat: GuestSeat): String {
        if (seat.guestId.isBlank()) return ""
        val liveUser = if (seat.guestId == currentUser.userId) {
            currentUser
        } else {
            activeUsers.firstOrNull { it.userId == seat.guestId }
        }
        return liveUser?.originalLivePhotoUrl?.ifBlank { liveUser.avatarUrl }
            ?.ifBlank { seat.guestAvatarUrl }
            ?: seat.guestAvatarUrl
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("party_room_stage")
    ) {
        if (hostOriginalAvatar.isNotBlank()) {
            AsyncImage(
                model = hostOriginalAvatar,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.24f,
                modifier = Modifier.fillMaxSize()
            )
        }
        // Smoky Dark Slate-Cosmic Template Backdrop matching Audio Room Grid Stage
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xE61E1A2D),
                        Color(0xEB151322),
                        Color(0xF50B0A13)
                    )
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x3D5B3AA6),
                        Color(0x182A1A52),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.25f, size.height * 0.28f),
                    radius = size.width * 0.65f
                ),
                center = Offset(size.width * 0.25f, size.height * 0.28f),
                radius = size.width * 0.65f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            // 1. TOP BAR: Host Capsule + Follow Pill + Viewers + Close
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_room_top_overlay")
            ) {
                Surface(
                    color = Color(0x881F1638),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onOpenHostProfile)
                        .testTag("streamer_profile_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 3.dp, end = 5.dp, top = 2.5.dp, bottom = 2.5.dp)
                    ) {
                        UserAvatar(
                            avatarUrl = hostOriginalAvatar,
                            displayName = room.hostName,
                            size = 25.dp,
                            online = true,
                            frameId = hostFrameId
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .padding(end = 5.dp)
                        ) {
                            Text(
                                text = room.hostName,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.5.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${room.totalDiamondsEarned} Coins",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StarGold,
                                    fontSize = 9.sp
                                )
                                if (room.roomLocked) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Room Locked",
                                        tint = CoralPulse,
                                        modifier = Modifier.size(9.5.dp)
                                    )
                                }
                            }
                        }
                        if (!isHost) {
                            Surface(
                                color = if (isFollowingHost) Color.White.copy(alpha = 0.18f) else Color(0xFFFF4D8D),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onToggleFollowHost)
                                    .testTag("live_room_follow_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isFollowingHost) Icons.Filled.Check else Icons.Filled.Add,
                                        contentDescription = if (isFollowingHost) "Following host" else "Follow host",
                                        tint = Color.White,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = if (isFollowingHost) "Following" else "Follow",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.5.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        } else {
                            Surface(
                                color = if (cheeredHost) CoralPulse else Color(0xFFFF4D8D),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        if (!cheeredHost && !isMuted) {
                                            cheeredHost = true
                                            onSendMessage("♥ cheered for ${room.hostName}'s party!")
                                        }
                                    }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = "Cheer Host",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(horizontal = 7.dp, vertical = 3.5.dp)
                                        .size(12.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Top-Center Glowing Gold Crown Emblem matching Audio Template
                Surface(
                    color = Color(0xAA2B1C0E),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(28.dp)
                        .border(1.3.dp, StarGold.copy(alpha = 0.85f), CircleShape)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenGiftGallery)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Room Crown Ranking",
                            tint = StarGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Surface(
                        color = Color(0x881F1638),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("camera_viewer_counter")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Filled.Visibility, contentDescription = "Viewers", tint = CyanGlow, modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${room.viewerCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (pipEnabled && !isInPipMode) {
                        IconButton(
                            onClick = onEnterPip,
                            modifier = Modifier
                                .size(30.dp)
                                .testTag("party_pip_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PictureInPictureAlt,
                                contentDescription = "Picture in Picture",
                                tint = CyanGlow,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    if (isHost) {
                        IconButton(
                            onClick = onOpenLockSettings,
                            modifier = Modifier
                                .size(30.dp)
                                .testTag("room_lock_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (room.roomLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                                contentDescription = "Room Lock & Password",
                                tint = if (room.roomLocked) StarGold else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    if (!isVoiceParty && isHost && !hasStreamPermissions) {
                        OutlinedButton(
                            onClick = onRequestStreamPermissions,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 1.dp),
                            modifier = Modifier.height(26.dp)
                        ) {
                            Icon(Icons.Filled.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Cam", color = Color.White, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp)
                        }
                    }

                    IconButton(
                        onClick = onEndOrLeaveRoom,
                        modifier = Modifier
                            .size(30.dp)
                            .testTag("leave_or_end_room_button")
                    ) {
                        Icon(
                            imageVector = if (isHost) Icons.Filled.CallEnd else Icons.Filled.Close,
                            contentDescription = if (isHost) "End Party" else "Leave Party",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 2. SCREENSHOT GIFT MARQUEE + HOURLY WAGE + GIFT GALLERY (X/12) + LUCKY GIFT TASKS
            if (!isInPipMode) {
                RoomGiftMarqueeAndTasksStrip(
                    room = room,
                    currentUser = currentUser,
                    latestGift = latestGift,
                    settings = platformSettings,
                    onOpenGallery = onOpenGiftGallery,
                    onOpenLuckyTasks = onOpenLuckyTasks,
                    showVisitorBox = !isHost,
                    visitorBoxElapsedSeconds = visitorBoxElapsedSeconds,
                    visitorBoxClaiming = visitorBoxClaiming,
                    onVisitorBoxClick = onVisitorBoxClick
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (isHost) {
                IncomingCallFloatingBanner(
                    ringingCalls = ringingCalls,
                    onAttendCall = onAttendAudioCall,
                    onCutCall = handleCutOrRejectCall,
                    onOpenCallManager = onOpenCallManager,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            // 4. PARTY STAGE: LIVE PK (AUDIO OR VIDEO) + UPPER CROWN SEATS + HOST + LOWER 5-COLUMN SEATS
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(stageScrollState)
            ) {
                if (room.pkActive) {
                    if (room.pkMode == "VIDEO") {
                        VideoPkSplitStage(
                            room = room,
                            isHost = isHost,
                            hasStreamPermissions = hasStreamPermissions,
                            useFrontCamera = useFrontCamera,
                            liveRooms = liveRooms,
                            activeUsers = activeUsers,
                            isFullScreenStage = false,
                            showHeaderOverlay = true,
                            onRequestStreamPermissions = onRequestStreamPermissions,
                            onQuickBoostSide = onQuickBoostPkSide,
                            onInspectSide = onInspectPkSide,
                            onOpenResults = onOpenPkResults,
                            pkMatchesCount = pkMatchesCount,
                            onEndPk = onEndPk,
                            modifier = Modifier
                                .heightIn(min = 240.dp, max = 300.dp)
                                .padding(top = 2.dp, bottom = 4.dp)
                        )
                    } else {
                        AudioPkPartyBanner(
                            room = room,
                            isHost = isHost,
                            activeUsers = activeUsers,
                            onInspectSide = onInspectPkSide,
                            onOpenResults = onOpenPkResults,
                            pkMatchesCount = pkMatchesCount,
                            onEndPk = onEndPk,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                    PkSendersAndReactionsBar(
                        room = room,
                        currentUserId = currentUser.userId,
                        leftSenders = leftPkSenders,
                        rightSenders = rightPkSenders,
                        onReactSide = onReactPkSide,
                        onInspectSide = onInspectPkSide,
                        onOpenResults = onOpenPkResults,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                // Unified Tiled Grid Audio Template for ALL Audio Rooms (4 to 100 Seats)
                val topFeaturedSeat = seats.firstOrNull()
                val remainingGridSeats = if (seats.size > 1) seats.drop(1) else emptyList()
                val gridColumns = when {
                    seats.size <= 4 -> 2
                    seats.size <= 10 -> 3
                    seats.size <= 16 -> 4
                    else -> 5
                }
                val heroTileHeight = if (seats.size <= 8) 126.dp else 108.dp
                val gridTileHeight = when (gridColumns) {
                    2 -> 112.dp
                    3 -> 92.dp
                    4 -> 78.dp
                    else -> 70.dp
                }
                val gridRows = remember(remainingGridSeats, gridColumns) {
                    remainingGridSeats.chunked(gridColumns)
                }

                Surface(
                    color = Color(0x55181526),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.8.dp, Color.White.copy(alpha = 0.11f), RoundedCornerShape(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Top 2-Column Hero Grid: [Host Tile #1 | Seat Tile #2]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(heroTileHeight)
                        ) {
                            val hostCameraLive = isHost &&
                                ((room.hostCameraEnabled && hasCameraPermission) || (!isVoiceParty && hasStreamPermissions))
                            HostGridTile(
                                room = room,
                                hostOriginalAvatar = hostOriginalAvatar,
                                hostFrameId = hostFrameId,
                                hostCameraLive = hostCameraLive,
                                hostMicMuted = hostMicMuted,
                                hostPkWins = hostPkWins,
                                isHost = isHost,
                                onTapHost = {
                                    if (isHost) onOpenHostProfile()
                                    else onGiftUser(room.hostId, room.hostName, hostOriginalAvatar)
                                },
                                onToggleHostMic = { if (isHost) onToggleHostMic() },
                                cameraPreviewContent = cameraPreviewContent,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .testTag("host_live_stage")
                            )

                            Box(
                                modifier = Modifier
                                    .width(0.8.dp)
                                    .fillMaxSize()
                                    .background(Color.White.copy(alpha = 0.09f))
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            ) {
                                if (topFeaturedSeat != null) {
                                    val seatFrameId = if (topFeaturedSeat.guestId == currentUser.userId) currentUser.equippedFrameId
                                    else activeUsers.firstOrNull { it.userId == topFeaturedSeat.guestId }?.equippedFrameId ?: ""
                                    PartyGridSeatTile(
                                        seat = topFeaturedSeat,
                                        resolvedAvatarUrl = resolveSeatAvatar(topFeaturedSeat),
                                        displayNumber = (topFeaturedSeat.seatIndex + 2).toInt(),
                                        isCrown = topFeaturedSeat.seatIndex < crownCount,
                                        isCompact = false,
                                        isHostOrMod = isHost,
                                        isCurrentUser = topFeaturedSeat.guestId == currentUser.userId,
                                        hasCameraPermission = hasCameraPermission,
                                        frameId = seatFrameId,
                                        onTap = {
                                            handleSeatTap(
                                                seat = topFeaturedSeat,
                                                isHost = isHost,
                                                mySeat = mySeat,
                                                hasSeatApproval = hasSeatApproval,
                                                currentUserId = currentUser.userId,
                                                onJoinSeat = onJoinSeat,
                                                onRequestSeatCall = { target -> onRequestAudioCall(target.id, target.seatIndex) },
                                                onOpenSeatActions = { selectedSeatId = it }
                                            )
                                        },
                                        onToggleMic = { if (isHost) onToggleSeatMic(topFeaturedSeat.id, !topFeaturedSeat.micMuted) },
                                        onToggleLock = { if (isHost) onToggleSeatLock(topFeaturedSeat.id, topFeaturedSeat.seatStatus != "LOCKED") },
                                        onGiftSeat = {
                                            if (topFeaturedSeat.guestId.isNotBlank() && topFeaturedSeat.guestId != currentUser.userId) {
                                                onGiftUser(topFeaturedSeat.guestId, topFeaturedSeat.guestName, resolveSeatAvatar(topFeaturedSeat))
                                            }
                                        },
                                        cameraPreviewContent = cameraPreviewContent,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }

                        // Remaining Grid Rows (#3, #4, #5 ... up to 100 seats)
                        if (gridRows.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("call_participants_grid")
                            ) {
                                gridRows.forEach { rowSeats ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(0.8.dp)
                                            .background(Color.White.copy(alpha = 0.09f))
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(gridTileHeight)
                                    ) {
                                        rowSeats.forEachIndexed { colIndex, seat ->
                                            if (colIndex > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(0.8.dp)
                                                        .fillMaxSize()
                                                        .background(Color.White.copy(alpha = 0.09f))
                                                )
                                            }
                                            val seatFrameId = if (seat.guestId == currentUser.userId) currentUser.equippedFrameId
                                            else activeUsers.firstOrNull { it.userId == seat.guestId }?.equippedFrameId ?: ""
                                            PartyGridSeatTile(
                                                seat = seat,
                                                resolvedAvatarUrl = resolveSeatAvatar(seat),
                                                displayNumber = (seat.seatIndex + 2).toInt(),
                                                isCrown = seat.seatIndex < crownCount,
                                                isCompact = gridColumns >= 3,
                                                isHostOrMod = isHost,
                                                isCurrentUser = seat.guestId == currentUser.userId,
                                                hasCameraPermission = hasCameraPermission,
                                                frameId = seatFrameId,
                                                onTap = {
                                                    handleSeatTap(
                                                        seat = seat,
                                                        isHost = isHost,
                                                        mySeat = mySeat,
                                                        hasSeatApproval = hasSeatApproval,
                                                        currentUserId = currentUser.userId,
                                                        onJoinSeat = onJoinSeat,
                                                        onRequestSeatCall = { target -> onRequestAudioCall(target.id, target.seatIndex) },
                                                        onOpenSeatActions = { selectedSeatId = it }
                                                    )
                                                },
                                                onToggleMic = { if (isHost) onToggleSeatMic(seat.id, !seat.micMuted) },
                                                onToggleLock = { if (isHost) onToggleSeatLock(seat.id, seat.seatStatus != "LOCKED") },
                                                onGiftSeat = {
                                                    if (seat.guestId.isNotBlank() && seat.guestId != currentUser.userId) {
                                                        onGiftUser(seat.guestId, seat.guestName, resolveSeatAvatar(seat))
                                                    }
                                                },
                                                cameraPreviewContent = cameraPreviewContent,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxSize()
                                            )
                                        }
                                        repeat(gridColumns - rowSeats.size) {
                                            Box(
                                                modifier = Modifier
                                                    .width(0.8.dp)
                                                    .fillMaxSize()
                                                    .background(Color.White.copy(alpha = 0.09f))
                                            )
                                            Spacer(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxSize()
                                                    .background(Color(0x33141120))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Section indicator pill + 1-by-1 Seat Lock Manager button for Host/Mod
                Spacer(modifier = Modifier.height(5.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = Color(0x66271A46),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, StarGold.copy(alpha = 0.25f), RoundedCornerShape(50))
                    ) {
                        Text(
                            text = if (lowerSeats.isEmpty()) {
                                "$crownCount Crown Seats • 60m Crown=+${platformSettings.partyHourlyRewardCoins}c"
                            } else {
                                "$crownCount Crown • ${lowerSeats.size} Guest • 60m Crown=+${platformSettings.partyHourlyRewardCoins}c"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE7D9FF),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (isHost) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = if (lockedSeatsCount > 0) CoralPulse.copy(alpha = 0.28f) else Color(0x66271A46),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .border(
                                    1.dp,
                                    if (lockedSeatsCount > 0) CoralPulse.copy(alpha = 0.75f) else StarGold.copy(alpha = 0.45f),
                                    RoundedCornerShape(50)
                                )
                                .clip(RoundedCornerShape(50))
                                .clickable { showSeatLockManagerSheet = true }
                                .testTag("party_manage_seat_locks_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = if (lockedSeatsCount > 0) Icons.Filled.Lock else Icons.Filled.LockOpen,
                                    contentDescription = "Manage individual seat locks",
                                    tint = if (lockedSeatsCount > 0) StarGold else Color.White,
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = if (lockedSeatsCount > 0) "Seat Locks ($lockedSeatsCount)" else "Seat Locks",
                                    fontSize = 8.5.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (!isHost) {
                    val reqStatus = myCall?.callStatus ?: "ENDED"
                    val showStatusPill = mySeat != null || reqStatus == "RINGING" || reqStatus == "REJECTED"
                    if (showStatusPill) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = when {
                                    mySeat != null -> EmeraldLive.copy(alpha = 0.22f)
                                    reqStatus == "RINGING" -> StarGold.copy(alpha = 0.22f)
                                    else -> CoralPulse.copy(alpha = 0.24f)
                                },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .border(
                                        0.8.dp,
                                        when {
                                            mySeat != null -> EmeraldLive.copy(alpha = 0.65f)
                                            reqStatus == "RINGING" -> StarGold.copy(alpha = 0.7f)
                                            else -> CoralPulse.copy(alpha = 0.7f)
                                        },
                                        RoundedCornerShape(50)
                                    )
                                    .testTag("party_guest_seat_status_pill")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                                ) {
                                    Text(
                                        text = when {
                                            mySeat != null -> "On Seat • Tap any open Upper or Lower seat to switch"
                                            reqStatus == "RINGING" -> "Seat/Call Request Sent • Waiting Host Approve/Reject"
                                            else -> "Host Rejected • Tap seat or Call to request again"
                                        },
                                        fontSize = 8.5.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (reqStatus == "RINGING" && mySeat == null) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Cancel",
                                            fontSize = 8.5.sp,
                                            color = CoralPulse,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier
                                                .clickable { onCutAudioCall(currentUser.userId) }
                                                .testTag("party_cancel_seat_request_button")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (!isInPipMode) {
            LiveAudioConferenceStrip(
                room = room,
                audioCalls = audioCalls,
                currentUser = currentUser,
                isHost = isHost,
                hostMicMuted = hostMicMuted,
                localMicLevel = localMicLevel,
                onToggleHostMic = onToggleHostMic,
                onSetCallOnAir = onSetAudioCallOnAir,
                onToggleCallerMic = onToggleAudioCallMic,
                onCutCall = handleCutOrRejectCall,
                onOpenCallManager = onOpenCallManager,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            // 5. CHAT SECTION WITH VERTICAL "All / Room / Chat" TABS
            val chatListState = rememberLazyListState()
            LaunchedEffect(filteredMessages.size) {
                if (filteredMessages.isNotEmpty()) {
                    chatListState.animateScrollToItem(filteredMessages.size - 1)
                }
            }

            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 66.dp, max = 94.dp)
            ) {
                // Vertical Chat Filter Tabs (All, Room, Chat)
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.width(30.dp)
                ) {
                    PartyChatFilter.entries.forEach { tab ->
                        val selected = chatTab == tab
                        Surface(
                            color = if (selected) Color(0xFF605BFF) else Color(0x661C1533),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { chatTab = tab }
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.5.sp,
                                color = if (selected) Color.White else Color(0xFFBEB7D8),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 4.5.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Messages Feed
                LazyColumn(
                    state = chatListState,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    item(key = "intro_card") {
                        Surface(
                            color = Color(0x7717112B),
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                                Surface(
                                    color = Color(0x33FFFFFF),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "Live Stream Introduction",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFD6CFF0),
                                        fontSize = 8.5.sp,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = room.streamIntroduction.ifBlank {
                                        "${room.title} • Tap any open seat to sit or switch seats!"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 10.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    items(filteredMessages, key = { it.id }) { msg ->
                        PartyChatRow(
                            msg = msg,
                            currentUserId = currentUser.userId,
                            canKickSender = isHost &&
                                msg.senderId.isNotBlank() &&
                                msg.senderId != currentUser.userId &&
                                msg.senderId != room.hostId &&
                                msg.messageType != "SYSTEM",
                            onGiftSender = { senderId, senderName, senderAvatar ->
                                onGiftUser(senderId, senderName, senderAvatar)
                            },
                            onKickSender = { senderId, senderName ->
                                onOpenKickUser(senderId, senderName)
                            }
                        )
                    }
                }
            }

            // Expandable Quick Emoji Cheers Strip
            AnimatedVisibility(visible = showEmojiStrip) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    val cheers = listOf("👏 Clap", "🔥 Fire", "❤️ Love", "👑 Crown", "🎉 Party", "🪙 Rich")
                    items(cheers) { cheer ->
                        Surface(
                            color = Color(0xAA261B47),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                                .clickable {
                                    if (!isMuted) {
                                        onSendMessage(cheer)
                                        showEmojiStrip = false
                                    }
                                }
                        ) {
                            Text(
                                text = cheer,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Expandable Chat Input Composer
            AnimatedVisibility(visible = showChatComposer) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    OutlinedTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        enabled = !isMuted,
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        placeholder = {
                            Text(
                                if (isMuted) "You are muted in this room" else "Say something nice...",
                                color = Color(0xFFB3AACF),
                                fontSize = 11.sp
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xAA140E26),
                            unfocusedContainerColor = Color(0x99140E26),
                            focusedBorderColor = Color(0xFF605BFF),
                            unfocusedBorderColor = Color(0xFF45396B)
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 36.dp)
                            .testTag("room_chat_input")
                    )

                    IconButton(
                        onClick = {
                            if (chatInput.isNotBlank() && !isMuted) {
                                onSendMessage(chatInput)
                                chatInput = ""
                                showChatComposer = false
                            }
                        },
                        enabled = !isMuted && chatInput.isNotBlank(),
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ElectricViolet)
                            .testTag("send_chat_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(15.dp))
                    }

                    IconButton(
                        onClick = onOpenLuckyPlay,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(StarGold, ElectricViolet)))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            .testTag("composer_lucky_play_button")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "Lucky Play", tint = Color.White, modifier = Modifier.size(15.dp))
                    }

                    IconButton(
                        onClick = onOpenGifts,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFFFF4D8D), StarGold)))
                            .testTag("composer_gifts_button")
                    ) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = "Send Gift", tint = Color.White, modifier = Modifier.size(15.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 6. BOTTOM ACTION DOCK: Scrollable Secondary Tools (weight 1f) + Pinned Always-Visible Lucky Play & Gift Box!
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyRow(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    item(key = "dock_chat") {
                        PartyDockButton(
                            onClick = { showChatComposer = !showChatComposer },
                            testTag = "party_chat_toggle_button"
                        ) {
                            Icon(Icons.Filled.ChatBubbleOutline, contentDescription = "Chat", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }

                    item(key = "dock_mic") {
                        val micIsMuted = when {
                            isHost -> hostMicMuted
                            mySeat != null -> mySeat.micMuted
                            myCall != null -> myCall.micMuted
                            else -> true
                        }
                        PartyDockButton(
                            onClick = {
                                if (isHost) {
                                    onToggleHostMic()
                                }
                            },
                            tint = if (!micIsMuted && (isHost || mySeat != null)) Color(0x5520D47A) else Color(0x881F1638)
                        ) {
                            Icon(
                                imageVector = if (micIsMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                contentDescription = if (isHost) "Host Microphone" else "Mic controlled by Host",
                                tint = if (micIsMuted) Color.White else EmeraldLive,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    item(key = "dock_emoji") {
                        PartyDockButton(onClick = { showEmojiStrip = !showEmojiStrip }) {
                            Icon(Icons.Filled.Mood, contentDescription = "Emoji cheer", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }

                    item(key = "dock_controls") {
                        PartyDockButton(
                            onClick = {
                                if (isHost) onOpenControls() else onOpenReport()
                            },
                            testTag = "room_mod_controls_button"
                        ) {
                            Icon(
                                imageVector = if (isHost) Icons.Filled.GridView else Icons.Filled.Flag,
                                contentDescription = if (isHost) "Host controls" else "Report room",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    if (!isHost) {
                        item(key = "dock_seat") {
                            PartyDockButton(
                                onClick = {
                                    when {
                                        mySeat != null -> onVacateSeat(mySeat.id)
                                        hasSeatApproval && joinableSeat != null -> onJoinSeat(joinableSeat.id)
                                        myCall?.callStatus == "RINGING" -> onCutAudioCall(currentUser.userId)
                                        else -> {
                                            val target = joinableSeat
                                            onRequestAudioCall(target?.id.orEmpty(), target?.seatIndex ?: -1L)
                                        }
                                    }
                                },
                                tint = when {
                                    mySeat != null -> EmeraldLive.copy(alpha = 0.35f)
                                    myCall?.callStatus == "RINGING" -> StarGold.copy(alpha = 0.35f)
                                    else -> Color(0x881F1638)
                                },
                                testTag = if (mySeat != null) "leave_call_button" else "join_call_button"
                            ) {
                                ArmchairSeatIcon(
                                    hasCrown = false,
                                    tint = when {
                                        mySeat != null -> EmeraldLive
                                        myCall?.callStatus == "RINGING" -> StarGold
                                        else -> Color.White
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    if (isHost) {
                        val cameraOn = room.hostCameraEnabled
                        item(key = "dock_video_cam") {
                            PartyDockButton(
                                onClick = {
                                    if (cameraOn) {
                                        onToggleHostCamera()
                                    } else if (!hasCameraPermission) {
                                        onRequestCameraPermission()
                                    } else {
                                        onToggleHostCamera()
                                    }
                                },
                                tint = if (cameraOn) EmeraldLive.copy(alpha = 0.35f) else Color(0x881F1638),
                                testTag = "party_camera_toggle_button"
                            ) {
                                Icon(
                                    imageVector = if (cameraOn) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                                    contentDescription = if (cameraOn) "Turn Camera Off" else "Turn Camera On",
                                    tint = if (cameraOn) EmeraldLive else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    item(key = "dock_cam_share") {
                        if (isHost && ((!isVoiceParty && hasStreamPermissions) || (room.hostCameraEnabled && hasCameraPermission))) {
                            PartyDockButton(onClick = onToggleCameraFlip) {
                                Icon(Icons.Filled.Cameraswitch, contentDescription = "Switch camera", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        } else {
                            PartyDockButton(onClick = onShareRoom) {
                                Icon(Icons.Filled.Share, contentDescription = "Share party", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    item(key = "dock_call") {
                        val callsBadge = ringingCalls.size + audioCalls.count { it.callStatus == "ON_AIR" }
                        BadgedBox(
                            badge = {
                                if (callsBadge > 0) {
                                    Badge(containerColor = if (ringingCalls.isNotEmpty()) CoralPulse else EmeraldLive) {
                                        Text("$callsBadge", color = Color.White, fontSize = 9.sp)
                                    }
                                }
                            }
                        ) {
                            PartyDockButton(
                                onClick = {
                                    if (isHost) {
                                        onOpenCallManager()
                                    } else {
                                        val st = myCall?.callStatus
                                        if (st == "RINGING" || st == "ON_AIR" || st == "HOLD") {
                                            onCutAudioCall(currentUser.userId)
                                        } else {
                                            onRequestAudioCall("", -1L)
                                        }
                                    }
                                },
                                tint = if (myCall?.callStatus == "ON_AIR" || callsBadge > 0) {
                                    EmeraldLive.copy(alpha = 0.35f)
                                } else {
                                    Color(0x881F1638)
                                },
                                testTag = "party_audio_call_button"
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = if (isHost) "Manage Audio Calls" else "Call Host",
                                    tint = if (myCall?.callStatus == "ON_AIR") EmeraldLive else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    if (pkMatchesCount > 0 || room.pkActive) {
                        item(key = "dock_pk_results") {
                            BadgedBox(
                                badge = {
                                    if (pkMatchesCount > 0) {
                                        Badge(containerColor = StarGold) {
                                            Text("$pkMatchesCount", color = Color(0xFF1F1200), fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            ) {
                                PartyDockButton(
                                    onClick = onOpenPkResults,
                                    tint = Color(0x88311B5C),
                                    testTag = "party_pk_results_button"
                                ) {
                                    Icon(Icons.Filled.EmojiEvents, contentDescription = "PK Match Results", tint = StarGold, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    item(key = "dock_shop") {
                        PartyDockButton(
                            onClick = onOpenShop,
                            tint = Color(0x883A250C),
                            testTag = "party_shop_button"
                        ) {
                            Icon(Icons.Filled.Storefront, contentDescription = "VIP Rides & Frames Shop", tint = StarGold, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Pinned Right Actions: Always-visible PK + Lucky Play + Gift Box + Three Dots (More) in Audio & Party Rooms
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isHost || room.pkActive) {
                        PkBadgeButton(
                            isActive = room.pkActive,
                            testTag = "party_pk_button",
                            onClick = { if (isHost) onOpenPk() else onOpenGifts() }
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(StarGold, ElectricViolet)))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            .clickable(onClick = onOpenLuckyPlay)
                            .testTag("open_lucky_play_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Lucky Play",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFFFF4D8D), StarGold)))
                            .clickable(onClick = onOpenGifts)
                            .testTag("open_gifts_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = "Send Gift",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xAA23274A))
                            .border(1.dp, if (room.roomLocked) StarGold else Color.White.copy(alpha = 0.25f), CircleShape)
                            .clickable(onClick = onOpenMoreOptions)
                            .testTag("party_more_options_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreHoriz,
                            contentDescription = "More room options",
                            tint = if (room.roomLocked) StarGold else Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
            }
        }
    }

    val activeSheetSeat = selectedSeatId?.let { id -> seats.firstOrNull { it.id == id } }
    if (activeSheetSeat != null) {
        val seatIsLocked = activeSheetSeat.seatStatus == "LOCKED"
        val seatIsOccupied = activeSheetSeat.seatStatus == "OCCUPIED"
        val seatIsMine = seatIsOccupied && activeSheetSeat.guestId == currentUser.userId
        val seatAvatar = resolveSeatAvatar(activeSheetSeat)
        ModalBottomSheet(
            onDismissRequest = { selectedSeatId = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color(0xFF1A1130),
            dragHandle = null
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        if (seatIsOccupied) {
                            UserAvatar(
                                avatarUrl = seatAvatar,
                                displayName = activeSheetSeat.guestName,
                                size = 34.dp,
                                online = true
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Column {
                            Text(
                                text = if (seatIsOccupied) {
                                    "${activeSheetSeat.guestName} • Seat #${activeSheetSeat.seatIndex + 2}"
                                } else {
                                    "Seat #${activeSheetSeat.seatIndex + 2} (${activeSheetSeat.seatStatus})"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            val seatMeta = buildString {
                                if (activeSheetSeat.seatIndex < crownCount) append("Crown Seat • 60m = +${platformSettings.partyHourlyRewardCoins} Coins")
                                else append("Guest Seat")
                                if (seatIsOccupied) {
                                    append(if (activeSheetSeat.micMuted) " • Mic OFF" else " • Mic ON")
                                    append(if (activeSheetSeat.cameraEnabled) " • Cam ON" else " • Cam OFF")
                                }
                            }
                            Text(
                                text = seatMeta,
                                style = MaterialTheme.typography.labelSmall,
                                color = StarGold
                            )
                        }
                    }
                    IconButton(onClick = { selectedSeatId = null }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }

                if (seatIsMine && !isHost) {
                    Surface(
                        color = Color(0xFF261C42),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Text(
                                text = "Mic & Camera Controlled by Host (${room.hostName})",
                                style = MaterialTheme.typography.labelMedium,
                                color = StarGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Mic: ${if (activeSheetSeat.micMuted) "Muted" else "ON"} • Camera: ${if (activeSheetSeat.cameraEnabled) "ON" else "OFF"} • Tap any open Upper Crown or Lower Guest seat to switch seats.",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD6CFF0)
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            onVacateSeat(activeSheetSeat.id)
                            selectedSeatId = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .testTag("seat_sheet_leave_button")
                    ) {
                        Text("Leave Seat", color = CoralPulse)
                    }
                } else if (isHost) {
                    if (!seatIsOccupied && ringingCalls.isNotEmpty()) {
                        val nextCaller = ringingCalls.first()
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    onAttendAudioCall(nextCaller.copy(requestedSeatId = activeSheetSeat.id, requestedSeatIndex = activeSheetSeat.seatIndex))
                                    selectedSeatId = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .testTag("seat_sheet_approve_caller_button")
                            ) {
                                Text("Approve ${nextCaller.callerName}", color = Color(0xFF042615), fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    onRejectAudioCall(nextCaller.callerId, nextCaller.callerName)
                                    selectedSeatId = null
                                },
                                modifier = Modifier
                                    .weight(0.75f)
                                    .height(40.dp)
                                    .testTag("seat_sheet_reject_caller_button")
                            ) {
                                Text("Reject", color = CoralPulse, maxLines = 1)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (activeSheetSeat.seatStatus == "OPEN") {
                            Button(
                                onClick = {
                                    val sId = activeSheetSeat.id
                                    selectedSeatId = null
                                    onInviteSeat(sId)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .testTag("seat_sheet_invite_button")
                            ) {
                                Text("Invite Guest", maxLines = 1)
                            }
                        }
                        if (!seatIsOccupied) {
                            OutlinedButton(
                                onClick = {
                                    onToggleSeatLock(activeSheetSeat.id, !seatIsLocked)
                                    selectedSeatId = null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .testTag("seat_sheet_lock_toggle")
                            ) {
                                Icon(if (seatIsLocked) Icons.Filled.LockOpen else Icons.Filled.Lock, contentDescription = null, tint = StarGold, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (seatIsLocked) "Unlock Seat" else "Lock Seat", color = Color.White, maxLines = 1)
                            }
                        }
                    }
                    if (seatIsOccupied) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    onToggleSeatMic(activeSheetSeat.id, !activeSheetSeat.micMuted)
                                    selectedSeatId = null
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (activeSheetSeat.micMuted) EmeraldLive else CoralPulse
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .testTag("seat_sheet_mic_toggle")
                            ) {
                                Text(if (activeSheetSeat.micMuted) "Unmute Mic" else "Mute Mic", maxLines = 1)
                            }
                            Button(
                                onClick = {
                                    onToggleSeatCamera(activeSheetSeat.id, !activeSheetSeat.cameraEnabled)
                                    selectedSeatId = null
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (activeSheetSeat.cameraEnabled) Color(0xFF45396B) else CyanGlow
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .testTag("seat_sheet_cam_toggle")
                            ) {
                                Text(
                                    text = if (activeSheetSeat.cameraEnabled) "Cam OFF" else "Cam ON",
                                    color = if (activeSheetSeat.cameraEnabled) StarGold else Color(0xFF042615),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    onVacateSeat(activeSheetSeat.id)
                                    selectedSeatId = null
                                },
                                modifier = Modifier
                                    .weight(0.9f)
                                    .height(40.dp)
                            ) {
                                Text("Remove", color = CoralPulse, maxLines = 1)
                            }
                        }
                    }
                    if (seatIsOccupied && activeSheetSeat.guestId.isNotBlank() && activeSheetSeat.guestId != currentUser.userId && activeSheetSeat.guestId != room.hostId) {
                        Button(
                            onClick = {
                                val targetUid = activeSheetSeat.guestId
                                val targetName = activeSheetSeat.guestName
                                selectedSeatId = null
                                onOpenKickUser(targetUid, targetName)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .testTag("seat_kick_out_user_${activeSheetSeat.guestId}")
                        ) {
                            Icon(Icons.Filled.Block, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Kick / Out from Room", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (seatIsOccupied && activeSheetSeat.guestId.isNotBlank() && activeSheetSeat.guestId != currentUser.userId) {
                        Button(
                            onClick = {
                                onGiftUser(activeSheetSeat.guestId, activeSheetSeat.guestName, seatAvatar)
                                selectedSeatId = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StarGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                        ) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = Color(0xFF1F1200), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Send Gift to ${activeSheetSeat.guestName}", color = Color(0xFF1F1200), fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (seatIsOccupied && activeSheetSeat.guestId.isNotBlank() && activeSheetSeat.guestId != currentUser.userId) {
                    Button(
                        onClick = {
                            onGiftUser(activeSheetSeat.guestId, activeSheetSeat.guestName, seatAvatar)
                            selectedSeatId = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = StarGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                    ) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = Color(0xFF1F1200), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Send Gift to ${activeSheetSeat.guestName}", color = Color(0xFF1F1200), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Individual 1-by-1 Seat Lock Manager Sheet (lock/unlock any single seat individually)
    if (showSeatLockManagerSheet && isHost) {
        ModalBottomSheet(
            onDismissRequest = { showSeatLockManagerSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color(0xFF1B1330),
            contentColor = Color.White,
            dragHandle = null
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .heightIn(max = 420.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "Individual Seat Lock / Unlock",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tap any seat below to lock or unlock it one by one ($lockedSeatsCount locked)",
                            style = MaterialTheme.typography.labelSmall,
                            color = StarGold
                        )
                    }
                    IconButton(onClick = { showSeatLockManagerSheet = false }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.heightIn(max = 320.dp)
                ) {
                    items(seats, key = { it.id }) { seat ->
                        val seatLocked = seat.seatStatus == "LOCKED"
                        val seatOccupied = seat.seatStatus == "OCCUPIED"
                        val seatNumber = (seat.seatIndex + 2).toInt()
                        val isCrownSeat = seat.seatIndex < crownCount
                        Surface(
                            color = Color(0xFF261C42),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    0.8.dp,
                                    when {
                                        seatLocked -> CoralPulse.copy(alpha = 0.65f)
                                        seatOccupied -> EmeraldLive.copy(alpha = 0.55f)
                                        else -> Color.White.copy(alpha = 0.14f)
                                    },
                                    RoundedCornerShape(12.dp)
                                )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${if (isCrownSeat) "Crown" else "Guest"} Seat #$seatNumber",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = when {
                                            seatLocked -> "Locked (No guest can join)"
                                            seatOccupied -> "Occupied by ${seat.guestName}"
                                            seat.seatStatus == "INVITED" -> "Invited: ${seat.guestName}"
                                            else -> "Open"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when {
                                            seatLocked -> CoralPulse
                                            seatOccupied -> EmeraldLive
                                            else -> Color(0xFFC8C0E0)
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Button(
                                    onClick = { onToggleSeatLock(seat.id, !seatLocked) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (seatLocked) EmeraldLive else CoralPulse
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier
                                        .height(30.dp)
                                        .testTag("seat_manager_toggle_${seat.id}")
                                ) {
                                    Icon(
                                        imageVector = if (seatLocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (seatLocked) "Unlock" else "Lock",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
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

@Suppress("UNUSED_PARAMETER")
private fun handleSeatTap(
    seat: GuestSeat,
    isHost: Boolean,
    mySeat: GuestSeat?,
    hasSeatApproval: Boolean,
    currentUserId: String,
    onJoinSeat: (String) -> Unit,
    onRequestSeatCall: (GuestSeat) -> Unit,
    onOpenSeatActions: (String) -> Unit
) {
    when {
        isHost -> onOpenSeatActions(seat.id)
        seat.seatStatus == "INVITED" && seat.guestId == currentUserId -> onJoinSeat(seat.id)
        seat.seatStatus == "OPEN" && hasSeatApproval -> onJoinSeat(seat.id)
        seat.seatStatus == "OPEN" -> onRequestSeatCall(seat)
        seat.seatStatus == "OCCUPIED" -> onOpenSeatActions(seat.id)
    }
}

@Composable
private fun HostGridTile(
    room: LiveRoom,
    hostOriginalAvatar: String,
    hostFrameId: String,
    hostCameraLive: Boolean,
    hostMicMuted: Boolean,
    hostPkWins: Long,
    isHost: Boolean,
    onTapHost: () -> Unit,
    onToggleHostMic: () -> Unit,
    cameraPreviewContent: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    listOf(Color(0x6627213B), Color(0x55191627))
                )
            )
            .clickable(onClick = onTapHost)
            .padding(horizontal = 6.dp, vertical = 5.dp)
    ) {
        // Top-Left Orange Home Badge
        Surface(
            color = Color(0xFFFF8C3B),
            shape = CircleShape,
            modifier = Modifier
                .size(18.dp)
                .align(Alignment.TopStart)
                .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Filled.Home,
                contentDescription = "Host",
                tint = Color.White,
                modifier = Modifier.padding(3.dp)
            )
        }

        // Top-Right Pink Gift Counter Pill
        Surface(
            color = Color(0xFFD93B8A).copy(alpha = 0.9f),
            shape = RoundedCornerShape(50),
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(9.5.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "${room.totalDiamondsEarned}",
                    color = Color.White,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // Center Original Host Avatar / Live Camera
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .border(
                        1.8.dp,
                        if (room.hostCameraEnabled) EmeraldLive else Color.White.copy(alpha = 0.25f),
                        CircleShape
                    )
                    .background(Color(0xFF231D38))
            ) {
                if (hostCameraLive) {
                    cameraPreviewContent(Modifier.fillMaxSize())
                } else {
                    UserAvatar(
                        avatarUrl = hostOriginalAvatar,
                        displayName = room.hostName,
                        size = 58.dp,
                        online = true,
                        frameId = hostFrameId
                    )
                }
            }
            if (room.hostCameraEnabled) {
                Surface(
                    color = EmeraldLive,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = "CAM",
                        fontSize = 6.5.sp,
                        color = Color(0xFF042615),
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 0.5.dp)
                    )
                }
            }
            if (hostPkWins > 0L) {
                PkLiveWinsPictureBadge(
                    winsCount = hostPkWins,
                    compact = true,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }

        // Bottom-Left Mic + Host Name
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color(0x990D0A18))
                    .border(0.6.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                    .then(if (isHost) Modifier.clickable(onClick = onToggleHostMic) else Modifier)
            ) {
                Icon(
                    imageVector = if (hostMicMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                    contentDescription = if (hostMicMuted) "Muted" else "Mic active",
                    tint = if (hostMicMuted) CoralPulse else Color.White,
                    modifier = Modifier.size(10.dp)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = room.hostName,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PartyGridSeatTile(
    seat: GuestSeat,
    resolvedAvatarUrl: String = seat.guestAvatarUrl,
    displayNumber: Int,
    isCrown: Boolean,
    isCompact: Boolean,
    isHostOrMod: Boolean,
    isCurrentUser: Boolean,
    hasCameraPermission: Boolean = false,
    frameId: String = "",
    onTap: () -> Unit,
    onToggleMic: () -> Unit,
    onToggleLock: () -> Unit = {},
    onGiftSeat: () -> Unit = {},
    cameraPreviewContent: @Composable (Modifier) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isOccupied = seat.seatStatus == "OCCUPIED"
    val isLocked = seat.seatStatus == "LOCKED"
    val isInvited = seat.seatStatus == "INVITED"
    val avatarSize = if (isCompact) 36.dp else 54.dp

    Box(
        modifier = modifier
            .background(
                when {
                    isOccupied -> Brush.verticalGradient(listOf(Color(0x6627213B), Color(0x55181426)))
                    isLocked -> Brush.verticalGradient(listOf(Color(0x55291522), Color(0x4419111B)))
                    else -> Brush.verticalGradient(listOf(Color(0x4D231F31), Color(0x40171422)))
                }
            )
            .clickable(onClick = onTap)
            .padding(horizontal = if (isCompact) 4.dp else 6.dp, vertical = if (isCompact) 4.dp else 5.dp)
    ) {
        // Top-Left Number Circle (Gold for Crown / #2, Charcoal for Guest seats)
        Surface(
            color = when {
                isLocked -> CoralPulse.copy(alpha = 0.85f)
                isCrown -> Color(0xFFF4B63D)
                else -> Color(0xFF2B273F)
            },
            shape = CircleShape,
            modifier = Modifier
                .size(if (isCompact) 15.dp else 18.dp)
                .align(Alignment.TopStart)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "$displayNumber",
                    fontSize = if (isCompact) 8.sp else 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isCrown && !isLocked) Color(0xFF221400) else Color.White
                )
            }
        }

        // Top-Right Action: Gift badge when occupied, or Host Lock/Unlock toggle
        if (isOccupied && !isCurrentUser && seat.guestId.isNotBlank()) {
            Surface(
                color = Color(0xFFD93B8A).copy(alpha = 0.88f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onGiftSeat)
                    .testTag("gift_seat_${seat.id}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = "Gift ${seat.guestName}",
                        tint = Color.White,
                        modifier = Modifier.size(9.dp)
                    )
                }
            }
        } else if (isHostOrMod && !isOccupied) {
            Icon(
                imageVector = if (isLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                contentDescription = if (isLocked) "Unlock seat #$displayNumber" else "Lock seat #$displayNumber",
                tint = if (isLocked) Color.White else StarGold,
                modifier = Modifier
                    .size(if (isCompact) 14.dp else 16.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(if (isLocked) CoralPulse else Color(0xAA251F3A))
                    .border(0.6.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                    .padding(2.dp)
                    .clickable(onClick = onToggleLock)
                    .testTag("seat_lock_toggle_${seat.id}")
            )
        }

        // Center Content: Avatar / Camera / Armchair Sofa / Lock
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.align(Alignment.Center)
        ) {
            when {
                isOccupied -> {
                    Box(contentAlignment = Alignment.Center) {
                        if (isCurrentUser && seat.cameraEnabled && hasCameraPermission) {
                            cameraPreviewContent(
                                Modifier
                                    .size(avatarSize)
                                    .clip(CircleShape)
                                    .border(1.5.dp, CyanGlow, CircleShape)
                            )
                        } else {
                            UserAvatar(
                                avatarUrl = resolvedAvatarUrl.ifBlank { seat.guestAvatarUrl },
                                displayName = seat.guestName,
                                size = avatarSize,
                                online = true,
                                frameId = frameId
                            )
                        }
                        if (seat.cameraEnabled) {
                            Surface(
                                color = EmeraldLive,
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Text(
                                    text = "CAM",
                                    fontSize = 6.sp,
                                    color = Color(0xFF042615),
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 2.5.dp, vertical = 0.5.dp)
                                )
                            }
                        }
                    }
                }
                isInvited -> {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Invited",
                        tint = StarGold,
                        modifier = Modifier.size(if (isCompact) 18.dp else 24.dp)
                    )
                }
                isLocked -> {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked",
                        tint = CoralPulse.copy(alpha = 0.9f),
                        modifier = Modifier.size(if (isCompact) 16.dp else 22.dp)
                    )
                }
                else -> {
                    ArmchairSeatIcon(
                        hasCrown = isCrown && !isCompact,
                        tint = Color(0xFFF3E4C6),
                        modifier = Modifier.size(if (isCompact) 22.dp else 32.dp)
                    )
                }
            }
        }

        // Bottom-Left Mic & Guest Name (when occupied)
        if (isOccupied) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
            ) {
                if (isCurrentUser || isHostOrMod) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(if (isCompact) 13.dp else 15.dp)
                            .clip(CircleShape)
                            .background(Color(0x990D0A18))
                            .then(if (isHostOrMod) Modifier.clickable(onClick = onToggleMic) else Modifier)
                    ) {
                        Icon(
                            imageVector = if (seat.micMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                            contentDescription = if (isHostOrMod) "Toggle Mic" else "Mic controlled by Host",
                            tint = if (seat.micMuted) CoralPulse else EmeraldLive,
                            modifier = Modifier.size(if (isCompact) 8.5.dp else 10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(3.dp))
                }
                Text(
                    text = seat.guestName,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontSize = if (isCompact) 8.5.sp else 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ArmchairSeatIcon(
    hasCrown: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        if (hasCrown) {
            val crownPath = Path().apply {
                moveTo(w * 0.28f, h * 0.30f)
                lineTo(w * 0.24f, h * 0.12f)
                lineTo(w * 0.39f, h * 0.22f)
                lineTo(w * 0.50f, h * 0.08f)
                lineTo(w * 0.61f, h * 0.22f)
                lineTo(w * 0.76f, h * 0.12f)
                lineTo(w * 0.72f, h * 0.30f)
                close()
            }
            drawPath(crownPath, color = StarGold)
        }

        // Backrest
        val backTop = if (hasCrown) h * 0.34f else h * 0.22f
        val backBottom = h * 0.64f
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.20f, backTop),
            size = Size(w * 0.60f, backBottom - backTop),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )

        // Left & Right Armrests
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.11f, h * 0.46f),
            size = Size(w * 0.16f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.73f, h * 0.46f),
            size = Size(w * 0.16f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )

        // Seat Cushion
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.22f, h * 0.62f),
            size = Size(w * 0.56f, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )

        // Legs
        drawLine(
            color = tint,
            start = Offset(w * 0.22f, h * 0.80f),
            end = Offset(w * 0.22f, h * 0.90f),
            strokeWidth = w * 0.08f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.78f, h * 0.80f),
            end = Offset(w * 0.78f, h * 0.90f),
            strokeWidth = w * 0.08f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun PartyChatRow(
    msg: LiveMessage,
    currentUserId: String = "",
    canKickSender: Boolean = false,
    onGiftSender: (senderId: String, senderName: String, senderAvatar: String) -> Unit = { _, _, _ -> },
    onKickSender: (senderId: String, senderName: String) -> Unit = { _, _ -> }
) {
    val canGiftSender = msg.senderId.isNotBlank() &&
        msg.senderId != currentUserId &&
        msg.messageType != "SYSTEM"

    when {
        msg.entryRideId.isNotBlank() -> {
            Surface(
                color = Color(0xCC3E2405),
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(1.dp, StarGold.copy(alpha = 0.7f), RoundedCornerShape(50))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = StarGold,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${msg.senderName} ${msg.text}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        color = StarGold,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2
                    )
                }
            }
        }
        msg.messageType == "SYSTEM" -> {
            Surface(
                color = Color(0x88388E3C),
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                ) {
                    Text(
                        text = "▲ ${msg.senderName}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        color = Color(0xFFE9FBE9),
                        maxLines = 2
                    )
                }
            }
        }
        msg.messageType == "GIFT" -> {
            Surface(
                color = Color(0xAA6A3200),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = StarGold, modifier = Modifier.size(11.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${msg.senderName}: ${msg.text}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = StarGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (canGiftSender) {
                        Spacer(modifier = Modifier.width(4.dp))
                        PartyMessageGiftPill(
                            msgId = msg.id,
                            senderName = msg.senderName,
                            onClick = { onGiftSender(msg.senderId, msg.senderName, msg.senderAvatarUrl) }
                        )
                    }
                    if (canKickSender) {
                        Spacer(modifier = Modifier.width(4.dp))
                        PartyMessageKickPill(
                            msgId = msg.id,
                            senderName = msg.senderName,
                            onClick = { onKickSender(msg.senderId, msg.senderName) }
                        )
                    }
                }
            }
        }
        else -> {
            Surface(
                color = Color(0x66110B20),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${msg.senderName}: ",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = CyanGlow,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 10.sp,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    if (canGiftSender) {
                        Spacer(modifier = Modifier.width(4.dp))
                        PartyMessageGiftPill(
                            msgId = msg.id,
                            senderName = msg.senderName,
                            onClick = { onGiftSender(msg.senderId, msg.senderName, msg.senderAvatarUrl) }
                        )
                    }
                    if (canKickSender) {
                        Spacer(modifier = Modifier.width(4.dp))
                        PartyMessageKickPill(
                            msgId = msg.id,
                            senderName = msg.senderName,
                            onClick = { onKickSender(msg.senderId, msg.senderName) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PartyMessageKickPill(
    msgId: String,
    senderName: String,
    onClick: () -> Unit
) {
    Surface(
        color = CoralPulse.copy(alpha = 0.24f),
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .border(1.dp, CoralPulse.copy(alpha = 0.65f), RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("kick_party_message_$msgId")
    ) {
        Text(
            text = "Out",
            color = CoralPulse,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun PartyMessageGiftPill(
    msgId: String,
    senderName: String,
    onClick: () -> Unit
) {
    Surface(
        color = StarGold.copy(alpha = 0.24f),
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .border(1.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("gift_party_message_$msgId")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.CardGiftcard,
                contentDescription = "Gift $senderName",
                tint = StarGold,
                modifier = Modifier.size(9.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = "Gift",
                color = StarGold,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun PartyDockButton(
    onClick: () -> Unit,
    tint: Color = Color(0x881F1638),
    testTag: String? = null,
    content: @Composable () -> Unit
) {
    val baseModifier = Modifier
        .size(36.dp)
        .clip(CircleShape)
        .background(tint)
        .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
        .clickable(onClick = onClick)

    Box(
        contentAlignment = Alignment.Center,
        modifier = if (testTag != null) baseModifier.testTag(testTag) else baseModifier
    ) {
        content()
    }
}
