package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GuestSeat
import com.example.data.model.LiveAudioCall
import com.example.data.model.LiveMessage
import com.example.data.model.LiveRoom
import com.example.data.model.PlatformSettings
import com.example.data.model.UserProfile
import com.example.ui.components.ChatOverlay
import com.example.ui.components.LocalIsInPipMode
import com.example.ui.components.RoomCoverImage
import com.example.ui.components.UserAvatar
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StarGold
import kotlinx.coroutines.delay

@Composable
fun VideoLiveRoomContent(
    room: LiveRoom,
    seats: List<GuestSeat>,
    messages: List<LiveMessage>,
    audioCalls: List<LiveAudioCall> = emptyList(),
    liveRooms: List<LiveRoom> = emptyList(),
    currentUser: UserProfile,
    isHost: Boolean,
    isMod: Boolean,
    isMuted: Boolean,
    hasStreamPermissions: Boolean,
    useFrontCamera: Boolean,
    hostMicMuted: Boolean,
    localMicLevel: Float = 0f,
    speakerEnabled: Boolean = true,
    isFollowingHost: Boolean = false,
    pipEnabled: Boolean = true,
    platformSettings: PlatformSettings = PlatformSettings(),
    activeUsers: List<UserProfile> = emptyList(),
    onEnterPip: () -> Unit = {},
    onToggleFollowHost: () -> Unit = {},
    onToggleCameraFlip: () -> Unit,
    onRequestStreamPermissions: () -> Unit,
    onToggleHostMic: () -> Unit,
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
    onToggleSeatMic: (String, Boolean) -> Unit,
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
    onToggleSpeaker: () -> Unit = {},
    onOpenCallManager: () -> Unit = {},
    onOpenLockSettings: () -> Unit = {},
    onOpenMoreOptions: () -> Unit = {},
    onOpenHostProfile: () -> Unit = {},
    visitorBoxElapsedSeconds: Long = 0L,
    visitorBoxClaiming: Boolean = false,
    onVisitorBoxClick: () -> Unit = {},
    onEndOrLeaveRoom: () -> Unit
) {
    val hostUser = remember(activeUsers, room.hostId) {
        activeUsers.firstOrNull { it.userId == room.hostId }
    }
    val hostOriginalAvatar = remember(hostUser, currentUser, room) {
        when {
            room.hostId == currentUser.userId -> currentUser.originalLivePhotoUrl.ifBlank { currentUser.avatarUrl }
            else -> hostUser?.originalLivePhotoUrl?.ifBlank { hostUser.avatarUrl }.orEmpty()
        }.ifBlank { room.hostCoverPhotoUrl.ifBlank { room.hostAvatarUrl } }
    }
    val hostFrameId = remember(hostUser, room.hostId, currentUser.userId, currentUser.equippedFrameId) {
        if (room.hostId == currentUser.userId) {
            currentUser.equippedFrameId
        } else {
            hostUser?.equippedFrameId ?: ""
        }
    }
    val hostPkWins = remember(room.hostPkWins, hostUser) {
        maxOf(room.hostPkWins, hostUser?.pkWinsCount ?: 0L)
    }
    val mySeat = seats.firstOrNull { it.guestId == currentUser.userId && it.seatStatus == "OCCUPIED" }
    val joinableSeat = seats.firstOrNull {
        it.seatStatus == "INVITED" && it.guestId == currentUser.userId
    } ?: seats.firstOrNull { it.seatStatus == "OPEN" }
    val occupiedCount = seats.count { it.seatStatus == "OCCUPIED" }

    val ringingCalls = remember(audioCalls) { audioCalls.filter { it.callStatus == "RINGING" } }
    val onAirCalls = remember(audioCalls) { audioCalls.filter { it.callStatus == "ON_AIR" } }
    val myCall = remember(audioCalls, currentUser.userId) {
        audioCalls.firstOrNull { it.callerId == currentUser.userId }
    }
    val hasSeatApproval = mySeat != null || currentUser.userId in room.approvedSeatUserIds
    val handleCutOrRejectCall: (String) -> Unit = { callerId ->
        val targetCall = audioCalls.firstOrNull { it.callerId == callerId }
        if (targetCall?.callStatus == "RINGING") {
            onRejectAudioCall(callerId, targetCall.callerName)
        } else {
            onCutAudioCall(callerId)
        }
    }
    val isVideoPk = room.pkActive && room.pkMode != "AUDIO"
    val isAudioPk = room.pkActive && room.pkMode == "AUDIO"

    var chatInput by remember { mutableStateOf("") }
    var showPkChatComposer by remember { mutableStateOf(false) }
    var pkChatFilter by remember { mutableStateOf("All") }
    var torchEnabled by remember { mutableStateOf(false) }
    var hasFlashUnit by remember { mutableStateOf(false) }
    var measuredFps by remember { mutableIntStateOf(0) }
    var frameResolution by remember { mutableStateOf("") }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var showGuestStrip by remember { mutableStateOf(occupiedCount > 0) }

    LaunchedEffect(occupiedCount) {
        if (occupiedCount > 0) showGuestStrip = true
    }

    val infiniteTransition = rememberInfiniteTransition(label = "video_live_pulse")
    val isInPipMode = LocalIsInPipMode.current
    val liveDotAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "video_live_dot_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("host_live_stage")
    ) {
        // 1. FULL-SCREEN REAL-TIME VIDEO LAYER (Video PK renders in centered split stage below)
        if (isVideoPk && !isInPipMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF190A24), Color(0xFF12081E), Color(0xFF0A0513))
                        )
                    )
            )
        } else if (!isVideoPk && isHost && hasStreamPermissions) {
            CameraXStreamPreview(
                useFrontCamera = useFrontCamera,
                isStreaming = true,
                torchEnabled = torchEnabled,
                onFlashAvailabilityChanged = { available ->
                    hasFlashUnit = available
                    if (!available) torchEnabled = false
                },
                onFrameMetrics = { fps, resolution ->
                    measuredFps = fps
                    frameResolution = resolution
                },
                onCameraError = { err -> cameraError = err },
                modifier = Modifier.fillMaxSize()
            )
        } else if (!isVideoPk) {
            val coverPhotoUrl = hostOriginalAvatar
            if (coverPhotoUrl.isNotBlank()) {
                coil.compose.AsyncImage(
                    model = coverPhotoUrl,
                    contentDescription = room.title,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                RoomCoverImage(
                    coverKey = room.coverKey,
                    contentDescription = room.title,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x660A0614))
            )
            if (isHost && !hasStreamPermissions) {
                Button(
                    onClick = onRequestStreamPermissions,
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .testTag("grant_live_video_permission_button")
                ) {
                    Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enable Camera & Mic to Stream", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Top & Bottom Scrim Gradients for sharp HUD legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xB8080512),
                            Color.Transparent,
                            Color.Transparent,
                            Color(0xD8080512)
                        )
                    )
                )
        )

        // 2. FOREGROUND LIVE STREAM HUD (Compact in PiP mode; full HUD otherwise)
        if (isInPipMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                if (isVideoPk) {
                    VideoPkSplitStage(
                        room = room,
                        isHost = isHost,
                        hasStreamPermissions = hasStreamPermissions,
                        useFrontCamera = useFrontCamera,
                        liveRooms = liveRooms,
                        isFullScreenStage = true,
                        showHeaderOverlay = true,
                        onRequestStreamPermissions = onRequestStreamPermissions,
                        onQuickBoostSide = onQuickBoostPkSide,
                        onEndPk = onEndPk,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (isAudioPk) {
                    AudioPkPartyBanner(
                        room = room,
                        isHost = isHost,
                        onEndPk = onEndPk,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 4.dp)
                    )
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .alpha(liveDotAlpha)
                                .clip(CircleShape)
                                .background(CoralPulse)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${room.hostName} • ${room.totalDiamondsEarned} Coins",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else if (isVideoPk) {
        // SCREENSHOT-MATCHED VIDEO PK BATTLE ARENA
        val topSupporters = remember(leftPkSenders, rightPkSenders) {
            (leftPkSenders + rightPkSenders).sortedByDescending { it.totalCoins }.take(3)
        }
        val filteredPkMessages = remember(messages, pkChatFilter) {
            when (pkChatFilter) {
                "Room" -> messages.filter { it.messageType == "SYSTEM" || it.messageType == "GIFT" }
                "Chat" -> messages.filter { it.messageType == "CHAT" }
                else -> messages
            }
        }
        val pkChatListState = rememberLazyListState()
        LaunchedEffect(filteredPkMessages.size) {
            if (filteredPkMessages.isNotEmpty()) {
                pkChatListState.animateScrollToItem(filteredPkMessages.size - 1)
            }
        }
        val pkRemainingSecs = rememberPkRemainingSeconds(room.pkEndsAtMillis, room.pkActive)
        var pkAutoEnded by remember(room.pkEndsAtMillis) { mutableStateOf(false) }
        LaunchedEffect(pkRemainingSecs, isHost, room.pkActive, room.pkEndsAtMillis) {
            if (isHost && room.pkActive && room.pkEndsAtMillis > 0L && pkRemainingSecs == 0L && !pkAutoEnded) {
                pkAutoEnded = true
                onEndPk()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            // 1. Screenshot Top Header: Host Pill + Center Orange Crown + 3 Supporter Circles + Viewers + Close
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .testTag("live_room_top_overlay")
            ) {
                Surface(
                    color = Color(0x881A102A),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onOpenHostProfile)
                        .testTag("streamer_profile_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 2.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
                    ) {
                        UserAvatar(
                            avatarUrl = hostOriginalAvatar,
                            displayName = room.hostName,
                            size = 24.dp,
                            online = true,
                            frameId = hostFrameId
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .padding(end = 4.dp)
                        ) {
                            Text(
                                text = room.hostName,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "ID:${room.hostStarId.ifBlank { room.hostId.take(8) }}",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.sp,
                                color = Color(0xFFD0C9E8),
                                maxLines = 1
                            )
                        }
                        if (!isHost) {
                            Surface(
                                color = if (isFollowingHost) Color.White.copy(alpha = 0.2f) else Color(0xFF3E6BFF),
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onToggleFollowHost)
                                    .testTag("live_room_follow_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isFollowingHost) Icons.Filled.Check else Icons.Filled.Add,
                                        contentDescription = "Follow",
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Center glowing orange Crown Crest matching reference
                Surface(
                    color = Color(0xFFFF9800),
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(24.dp)
                        .border(1.5.dp, Color(0xFFFFE57F), CircleShape)
                        .clickable(onClick = onOpenPkResults)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "PK Leaderboard",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    // 3 Circular Top Supporters with Mini Pill Badges
                    topSupporters.forEachIndexed { idx, sup ->
                        Box(contentAlignment = Alignment.BottomCenter) {
                            UserAvatar(
                                avatarUrl = sup.avatarUrl,
                                displayName = sup.displayName,
                                size = 21.dp,
                                online = false
                            )
                            Surface(
                                color = when (idx) {
                                    0 -> StarGold
                                    1 -> Color(0xFF33A1FF)
                                    else -> Color(0xFFFF6D4D)
                                },
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "${sup.totalCoins}",
                                    fontSize = 6.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.Black,
                                    modifier = Modifier.padding(horizontal = 3.dp)
                                )
                            }
                        }
                    }

                    // Viewer Count Pill
                    Surface(
                        color = Color(0x881A102A),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("camera_viewer_counter")
                    ) {
                        Text(
                            text = "${room.viewerCount}",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }

                    IconButton(
                        onClick = onEndOrLeaveRoom,
                        modifier = Modifier
                            .size(26.dp)
                            .testTag("leave_or_end_room_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = if (isHost) "End stream" else "Leave",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            // 2. Sub-Row: Hour Rank + Wishes + Gift/Chest + Results / End PK
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = Color(0x8824123B),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(0.6.dp, StarGold.copy(alpha = 0.45f), RoundedCornerShape(50))
                    ) {
                        Text(
                            text = "Hour NO.${(room.totalDiamondsEarned % 99L).coerceAtLeast(1L)}",
                            color = StarGold,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = Color(0x88221740),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.clickable(onClick = onOpenLuckyTasks)
                    ) {
                        Text(
                            text = "Wishes ${if (room.totalDiamondsEarned > 0L) 1 else 0}/1",
                            color = Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = Color(0xAA4D1935),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.clickable(onClick = onOpenGiftGallery)
                    ) {
                        Text(
                            text = formatDuration(pkRemainingSecs),
                            color = StarGold,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                    if (!isHost) {
                        VisitorRewardBoxPill(
                            elapsedSeconds = visitorBoxElapsedSeconds,
                            isClaiming = visitorBoxClaiming,
                            onClick = onVisitorBoxClick
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = Color(0xAA2B1B54),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .border(0.8.dp, CyanGlow.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenPkResults)
                            .testTag("pk_results_pill_button")
                    ) {
                        Text(
                            text = if (pkMatchesCount > 0) "Results ($pkMatchesCount)" else "PK Stats",
                            color = CyanGlow,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (isHost) {
                        Surface(
                            color = Color(0xCCAA1D40),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clickable(onClick = onEndPk)
                                .testTag("end_pk_button")
                        ) {
                            Text(
                                text = "End PK",
                                color = Color.White,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            // 3. Flush Full-Width Pink-vs-Blue Score Clash Bar + Full-Width 50/50 Split Video Stage
            PkScoreClashBar(
                leftScore = room.pkLeftScore,
                rightScore = room.pkRightScore,
                leftLabel = "",
                rightLabel = "",
                compact = true
            )

            VideoPkSplitStage(
                room = room,
                isHost = isHost,
                hasStreamPermissions = hasStreamPermissions,
                useFrontCamera = useFrontCamera,
                liveRooms = liveRooms,
                activeUsers = activeUsers,
                isFullScreenStage = true,
                showHeaderOverlay = false,
                onRequestStreamPermissions = onRequestStreamPermissions,
                onQuickBoostSide = onQuickBoostPkSide,
                onInspectSide = onInspectPkSide,
                onOpenResults = onOpenPkResults,
                pkMatchesCount = pkMatchesCount,
                onEndPk = onEndPk,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            Spacer(modifier = Modifier.height(3.dp))

            // 4. Directly beneath PK Split Frame: 3 Pink Left & 3 Blue Right Circles + Live Senders
            PkSendersAndReactionsBar(
                room = room,
                currentUserId = currentUser.userId,
                leftSenders = leftPkSenders,
                rightSenders = rightPkSenders,
                onReactSide = onReactPkSide,
                onInspectSide = onInspectPkSide,
                onOpenResults = onOpenPkResults
            )

            Spacer(modifier = Modifier.height(3.dp))

            // 5. Lower Chat with Vertical "All / Room / Chat" Tab Rail
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 66.dp, max = 96.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.width(34.dp)
                ) {
                    listOf("All", "Room", "Chat").forEach { label ->
                        val selected = pkChatFilter == label
                        Surface(
                            color = if (selected) Color(0xFF605BFF) else Color(0x661C1533),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { pkChatFilter = label }
                        ) {
                            Text(
                                text = label,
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
                LazyColumn(
                    state = pkChatListState,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .testTag("chat_overlay_list")
                ) {
                    items(filteredPkMessages, key = { it.id }) { msg ->
                        val senderProfile = activeUsers.firstOrNull { it.userId == msg.senderId }
                        val levelNum = senderProfile?.effectiveLevel() ?: 1L
                        Surface(
                            color = if (msg.messageType == "GIFT") Color(0x88361942) else Color(0x66140D26),
                            shape = RoundedCornerShape(9.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                if (msg.senderName.isNotBlank() && msg.messageType != "SYSTEM") {
                                    Surface(
                                        color = Color(0xFFFF7A2F),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = "$levelNum",
                                            color = Color.White,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 0.5.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${msg.senderName}: ",
                                        color = StarGold,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = msg.text,
                                    color = if (msg.messageType == "SYSTEM") CyanGlow else Color.White,
                                    fontSize = 9.5.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = showPkChatComposer) {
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
                                if (isMuted) "You are muted" else "Say something in PK...",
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
                                showPkChatComposer = false
                            }
                        },
                        enabled = !isMuted && chatInput.isNotBlank(),
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(ElectricViolet)
                            .testTag("send_chat_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(15.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 6. Screenshot Bottom Action Dock: [Chat] left; [Grid] [Mic] [Lucky] [Gift] right
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    VideoToolCircle(
                        icon = Icons.Filled.ChatBubbleOutline,
                        contentDescription = "Chat",
                        tint = Color.White,
                        testTag = "pk_chat_toggle_button",
                        onClick = { showPkChatComposer = !showPkChatComposer }
                    )
                    if (isHost && hasStreamPermissions) {
                        VideoToolCircle(
                            icon = Icons.Filled.Cameraswitch,
                            contentDescription = "Switch camera",
                            tint = Color.White,
                            testTag = "camera_switch_button",
                            onClick = onToggleCameraFlip
                        )
                    }
                    if (isHost) {
                        PkBadgeButton(
                            isActive = room.pkActive,
                            testTag = "video_pk_button",
                            onClick = onOpenPk
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    VideoToolCircle(
                        icon = if (isHost) Icons.Filled.GridView else Icons.Filled.MoreHoriz,
                        contentDescription = "Room tools",
                        tint = Color.White,
                        testTag = "room_mod_controls_button",
                        onClick = { if (isHost) onOpenControls() else onOpenMoreOptions() }
                    )
                    if (isHost) {
                        VideoToolCircle(
                            icon = if (hostMicMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                            contentDescription = "Host Mic",
                            tint = if (hostMicMuted) CoralPulse else EmeraldLive,
                            testTag = "camera_mic_button",
                            onClick = onToggleHostMic
                        )
                    }
                    IconButton(
                        onClick = onOpenLuckyPlay,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(StarGold, ElectricViolet)))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            .testTag("open_lucky_play_button")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "Lucky Play", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = onOpenGifts,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFFFF2F7A), StarGold)))
                            .testTag("open_gifts_button")
                    ) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = "Gift", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
        } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            // Top Overlay: Streamer Profile + Follow Button + Viewer Counter + Close
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_room_top_overlay")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.58f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .border(1.dp, CoralPulse.copy(alpha = 0.5f), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenHostProfile)
                            .testTag("streamer_profile_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 3.dp, end = 5.dp, top = 2.dp, bottom = 2.dp)
                        ) {
                            UserAvatar(
                                avatarUrl = hostOriginalAvatar,
                                displayName = room.hostName,
                                size = 24.dp,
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
                                    style = MaterialTheme.typography.labelMedium,
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.MonetizationOn, contentDescription = "Coins", tint = StarGold, modifier = Modifier.size(10.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("${room.totalDiamondsEarned} Coins", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = StarGold)
                                }
                            }

                            if (!isHost) {
                                Surface(
                                    color = if (isFollowingHost) Color.White.copy(alpha = 0.16f) else CoralPulse,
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
                                            contentDescription = if (isFollowingHost) "Following streamer" else "Follow streamer",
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
                                    color = ElectricViolet.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "Host",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.sp,
                                        color = CyanGlow,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Viewer Counter Pill
                        Surface(
                            color = Color.Black.copy(alpha = 0.58f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .border(1.dp, CyanGlow.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .testTag("camera_viewer_counter")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Filled.Visibility, contentDescription = "Viewers", tint = CyanGlow, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("${room.viewerCount}", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        IconButton(
                            onClick = onEndOrLeaveRoom,
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("leave_or_end_room_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.55f))
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = if (isHost) "Stop stream" else "Leave",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Second Overlay Row: LIVE Duration Badge + Stream Title / Telemetry + Join Video Call
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = CoralPulse.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("video_live_coin_badge")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .alpha(liveDotAlpha)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Icon(
                                    imageVector = Icons.Filled.MonetizationOn,
                                    contentDescription = null,
                                    tint = StarGold,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "LIVE • ${room.totalDiamondsEarned} Coins",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.5.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            color = Color.Black.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.widthIn(max = 175.dp)
                        ) {
                            Text(
                                text = if (isHost && frameResolution.isNotEmpty()) {
                                    "${room.title} • ${room.streamQuality.ifBlank { frameResolution }} • ${measuredFps.coerceAtLeast(1)} fps"
                                } else if (room.liveEventTitle.isNotBlank()) {
                                    "${room.title} • ${room.liveEventTitle}"
                                } else {
                                    "${room.title} • ${room.category}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.5.sp,
                                color = Color(0xFFE6E1F7),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                            )
                        }

                        if (room.roomLocked) {
                            Surface(
                                color = Color(0xCC2A143B),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.border(1.dp, StarGold.copy(alpha = 0.7f), RoundedCornerShape(50))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = StarGold, modifier = Modifier.size(10.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = if (room.privateTwoUserOnly) "2-User" else "Locked",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StarGold,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }

                    if (!isHost) {
                        Spacer(modifier = Modifier.width(4.dp))
                        ViewerAudioCallBar(
                            myCall = myCall,
                            onAirCount = onAirCalls.size,
                            speakerEnabled = speakerEnabled,
                            onRequestCall = { onRequestAudioCall("", -1L) },
                            onToggleSpeaker = onToggleSpeaker,
                            onHangUp = { onCutAudioCall(currentUser.userId) }
                        )
                    }
                }
            }

            // Top Marquee + Hourly Wage + Gift Gallery + Lucky Gift Tasks strip + Live Match Wins Badge
            if (hostPkWins > 0L) {
                Spacer(modifier = Modifier.height(3.dp))
                PkLiveWinsPictureBadge(winsCount = hostPkWins, compact = true)
            }
            val latestGiftMsg = remember(messages) { messages.lastOrNull { it.messageType == "GIFT" } }
            Spacer(modifier = Modifier.height(4.dp))
            RoomGiftMarqueeAndTasksStrip(
                room = room,
                currentUser = currentUser,
                latestGift = latestGiftMsg,
                settings = platformSettings,
                onOpenGallery = onOpenGiftGallery,
                onOpenLuckyTasks = onOpenLuckyTasks,
                showVisitorBox = !isHost,
                visitorBoxElapsedSeconds = visitorBoxElapsedSeconds,
                visitorBoxClaiming = visitorBoxClaiming,
                onVisitorBoxClick = onVisitorBoxClick
            )

            // Incoming Audio Call Banner strictly for Host while Live Streaming
            if (isHost) {
                IncomingCallFloatingBanner(
                    ringingCalls = ringingCalls,
                    onAttendCall = onAttendAudioCall,
                    onCutCall = handleCutOrRejectCall,
                    onOpenCallManager = onOpenCallManager,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            if (cameraError != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = cameraError ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (isAudioPk) {
                Spacer(modifier = Modifier.height(6.dp))
                AudioPkPartyBanner(
                    room = room,
                    isHost = isHost,
                    activeUsers = activeUsers,
                    onInspectSide = onInspectPkSide,
                    onOpenResults = onOpenPkResults,
                    pkMatchesCount = pkMatchesCount,
                    onEndPk = onEndPk
                )
                Spacer(modifier = Modifier.height(6.dp))
                PkSendersAndReactionsBar(
                    room = room,
                    currentUserId = currentUser.userId,
                    leftSenders = leftPkSenders,
                    rightSenders = rightPkSenders,
                    onReactSide = onReactPkSide,
                    onInspectSide = onInspectPkSide,
                    onOpenResults = onOpenPkResults
                )
            }

            // Middle Area + Right-Side Tool Rail
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(end = 6.dp)
                ) {}

                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(end = 2.dp)
                ) {
                    if (isHost || room.pkActive) {
                        PkBadgeButton(
                            isActive = room.pkActive,
                            testTag = "video_pk_button",
                            onClick = { if (isHost) onOpenPk() else onOpenGifts() }
                        )
                    }
                    if (pkMatchesCount > 0 || room.pkActive) {
                        BadgedBox(
                            badge = {
                                if (pkMatchesCount > 0) {
                                    Badge(containerColor = StarGold) {
                                        Text("$pkMatchesCount", color = Color(0xFF1F1200), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        ) {
                            VideoToolCircle(
                                icon = Icons.Filled.EmojiEvents,
                                contentDescription = "PK Match Results",
                                tint = StarGold,
                                testTag = "video_pk_results_button",
                                onClick = onOpenPkResults
                            )
                        }
                    }
                    if (isHost && hasStreamPermissions) {
                        VideoToolCircle(
                            icon = Icons.Filled.Cameraswitch,
                            contentDescription = "Switch camera",
                            tint = Color.White,
                            testTag = "camera_switch_button",
                            onClick = onToggleCameraFlip
                        )
                        VideoToolCircle(
                            icon = if (hostMicMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                            contentDescription = "Toggle mic",
                            tint = if (hostMicMuted) CoralPulse else EmeraldLive,
                            testTag = "camera_mic_button",
                            onClick = onToggleHostMic
                        )
                        if (hasFlashUnit) {
                            VideoToolCircle(
                                icon = if (torchEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                                contentDescription = "Flash",
                                tint = if (torchEnabled) StarGold else Color.White,
                                testTag = "camera_flash_button",
                                onClick = { torchEnabled = !torchEnabled }
                            )
                        }
                    }

                    // Multi-User Audio Call Manager (Host/Mod) or Toggle Call/Seats (Viewer)
                    val totalCallsBadge = ringingCalls.size + onAirCalls.size
                    BadgedBox(
                        badge = {
                            if (totalCallsBadge > 0) {
                                Badge(containerColor = if (ringingCalls.isNotEmpty()) CoralPulse else EmeraldLive) {
                                    Text("$totalCallsBadge", color = Color.White, fontSize = 10.sp)
                                }
                            }
                        }
                    ) {
                        VideoToolCircle(
                            icon = Icons.Filled.Call,
                            contentDescription = if (isHost) "Manage Live Calls" else "Live Audio Calls",
                            tint = if (totalCallsBadge > 0 || showGuestStrip) EmeraldLive else Color.White,
                            testTag = "toggle_call_seats_button",
                            onClick = {
                                if (isHost) {
                                    onOpenCallManager()
                                } else {
                                    showGuestStrip = !showGuestStrip
                                }
                            }
                        )
                    }

                    if (pipEnabled) {
                        VideoToolCircle(
                            icon = Icons.Filled.PictureInPictureAlt,
                            contentDescription = "Picture in Picture",
                            tint = CyanGlow,
                            testTag = "video_pip_button",
                            onClick = onEnterPip
                        )
                    }

                    VideoToolCircle(
                        icon = Icons.Filled.Storefront,
                        contentDescription = "VIP Rides & Frames Shop",
                        tint = StarGold,
                        testTag = "video_shop_button",
                        onClick = onOpenShop
                    )

                    VideoToolCircle(
                        icon = Icons.Filled.Share,
                        contentDescription = "Share room",
                        tint = Color.White,
                        testTag = "share_live_button",
                        onClick = onShareRoom
                    )

                    if (isHost) {
                        VideoToolCircle(
                            icon = if (room.roomLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                            contentDescription = "Room Lock & Password",
                            tint = if (room.roomLocked) StarGold else Color.White,
                            testTag = "room_lock_toggle_button",
                            onClick = onOpenLockSettings
                        )
                    }

                    if (isHost) {
                        VideoToolCircle(
                            icon = Icons.Filled.Shield,
                            contentDescription = "Host controls",
                            tint = StarGold,
                            testTag = "room_mod_controls_button",
                            onClick = onOpenControls
                        )
                    } else {
                        VideoToolCircle(
                            icon = Icons.Filled.Flag,
                            contentDescription = "Report room",
                            tint = Color.White,
                            testTag = "report_live_button",
                            onClick = onOpenReport
                        )
                    }
                }
            }

            // Multi-User Live Audio Conference Strip (1, 2, 3, 4+ users talking with Host & each other)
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

            // Optional Collapsible Guest Callers Strip
            AnimatedVisibility(visible = showGuestStrip && seats.isNotEmpty()) {
                Column(modifier = Modifier.padding(bottom = 6.dp)) {
                    Text(
                        text = "Joined on Seat ($occupiedCount/${seats.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldLive,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("call_participants_grid")
                    ) {
                        items(seats, key = { it.id }) { seat ->
                            val resolvedSeatAvatar = activeUsers.firstOrNull { it.userId == seat.guestId }
                                ?.let { it.originalLivePhotoUrl.ifBlank { it.avatarUrl } }
                                ?.ifBlank { seat.guestAvatarUrl }
                                ?: seat.guestAvatarUrl
                            CompactCallSeatCard(
                                seat = seat.copy(guestAvatarUrl = resolvedSeatAvatar),
                                isHost = isHost,
                                isCurrentUser = seat.guestId == currentUser.userId,
                                onTap = {
                                    when {
                                        isHost && seat.seatStatus == "OPEN" -> onInviteSeat(seat.id)
                                        isHost && seat.seatStatus == "OCCUPIED" -> {
                                            if (seat.guestId.isNotBlank() && seat.guestId != room.hostId) {
                                                onOpenKickUser(seat.guestId, seat.guestName)
                                            } else {
                                                onVacateSeat(seat.id)
                                            }
                                        }
                                        isHost && seat.seatStatus == "LOCKED" -> onToggleSeatLock(seat.id, false)
                                        !isHost && seat.seatStatus == "INVITED" && seat.guestId == currentUser.userId -> onJoinSeat(seat.id)
                                        !isHost && seat.seatStatus == "OPEN" && hasSeatApproval -> onJoinSeat(seat.id)
                                        !isHost && seat.seatStatus == "OPEN" -> onRequestAudioCall(seat.id, seat.seatIndex)
                                        !isHost && seat.seatStatus == "OCCUPIED" && seat.guestId == currentUser.userId -> onVacateSeat(seat.id)
                                    }
                                },
                                onToggleMic = { if (isHost) onToggleSeatMic(seat.id, !seat.micMuted) },
                                onToggleLock = { if (isHost) onToggleSeatLock(seat.id, seat.seatStatus != "LOCKED") }
                            )
                        }
                    }
                }
            }

            // Live Chat Overlay
            ChatOverlay(
                messages = messages,
                isMuted = isMuted,
                currentUserId = currentUser.userId,
                onSendMessage = onSendMessage,
                onOpenGifts = onOpenGifts,
                onOpenLuckyPlay = onOpenLuckyPlay,
                onGiftSender = onGiftUser,
                isModeratorOrHost = isHost,
                hostUserId = room.hostId,
                onKickSender = onOpenKickUser,
                onOpenMoreOptions = onOpenMoreOptions
            )

            if (isHost) {
                Spacer(modifier = Modifier.height(5.dp))
                Button(
                    onClick = onEndOrLeaveRoom,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD92647)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .testTag("stop_live_stream_button")
                ) {
                    Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Stop Live Stream", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                }
            }
        }
        }
    }
}

@Composable
private fun VideoToolCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = Color.Black.copy(alpha = 0.52f),
        shape = CircleShape,
        modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(34.dp)
                .testTag(testTag)
        ) {
            Icon(imageVector = icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun CompactCallSeatCard(
    seat: GuestSeat,
    isHost: Boolean,
    isCurrentUser: Boolean,
    onTap: () -> Unit,
    onToggleMic: () -> Unit,
    onToggleLock: () -> Unit = {}
) {
    Surface(
        color = Color.Black.copy(alpha = 0.56f),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .width(58.dp)
            .height(58.dp)
            .border(
                1.dp,
                when (seat.seatStatus) {
                    "OCCUPIED" -> EmeraldLive
                    "INVITED" -> StarGold
                    "LOCKED" -> CoralPulse.copy(alpha = 0.6f)
                    else -> Color.White.copy(alpha = 0.2f)
                },
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onTap)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp)
            ) {
                when (seat.seatStatus) {
                    "OCCUPIED" -> {
                        Box {
                            UserAvatar(
                                avatarUrl = seat.guestAvatarUrl,
                                displayName = seat.guestName,
                                size = 24.dp,
                                online = true
                            )
                            if (isCurrentUser || isHost) {
                                Icon(
                                    imageVector = if (seat.micMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                    contentDescription = if (isHost) "Toggle Mic" else "Mic controlled by Host",
                                    tint = if (seat.micMuted) CoralPulse else EmeraldLive,
                                    modifier = Modifier
                                        .size(12.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(Color.Black)
                                        .then(if (isHost) Modifier.clickable(onClick = onToggleMic) else Modifier)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = seat.guestName,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    "INVITED" -> {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(15.dp))
                        Text("Invited", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = StarGold)
                    }
                    "LOCKED" -> {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = CoralPulse, modifier = Modifier.size(14.dp))
                        Text("Locked", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = Color(0xFFB8B0CE))
                    }
                    else -> {
                        Icon(Icons.Filled.Add, contentDescription = "Request seat", tint = CyanGlow, modifier = Modifier.size(15.dp))
                        Text("Seat #${seat.seatIndex + 1}", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = Color.White)
                    }
                }
            }
            if (isHost && seat.seatStatus != "OCCUPIED") {
                val locked = seat.seatStatus == "LOCKED"
                Icon(
                    imageVector = if (locked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                    contentDescription = if (locked) "Unlock Seat #${seat.seatIndex + 1}" else "Lock Seat #${seat.seatIndex + 1}",
                    tint = if (locked) Color.White else StarGold,
                    modifier = Modifier
                        .size(14.dp)
                        .align(Alignment.TopEnd)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(if (locked) CoralPulse else Color(0xCC1E1438))
                        .clickable(onClick = onToggleLock)
                        .testTag("video_seat_lock_toggle_${seat.id}")
                )
            }
        }
    }
}

@Composable
private fun VideoLiveChatRow(msg: LiveMessage) {
    val bgColor = when (msg.messageType) {
        "GIFT" -> Color(0xCC4B2800)
        "SYSTEM" -> Color(0xAA291A4A)
        else -> Color(0x880F0A1B)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            if (msg.messageType == "GIFT") {
                Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = StarGold, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = "${msg.senderName}: ",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (msg.messageType == "GIFT") StarGold else CyanGlow
            )
            Text(
                text = msg.text,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White
            )
        }
    }
}
