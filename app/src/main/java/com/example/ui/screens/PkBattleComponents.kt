package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.LiveMessage
import com.example.data.model.LiveRoom
import com.example.data.model.PkBattleRecord
import com.example.data.model.UserProfile
import com.example.ui.components.RoomCoverImage
import com.example.ui.components.UserAvatar
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold
import kotlinx.coroutines.delay

@Composable
fun PkLiveWinsPictureBadge(
    winsCount: Long,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    if (winsCount <= 0L) return
    val label = if (winsCount == 1L) "1 Match Won" else "$winsCount Matches Won"
    Surface(
        color = Color(0xCC1E1233),
        shape = RoundedCornerShape(50),
        modifier = modifier
            .border(1.dp, StarGold.copy(alpha = 0.85f), RoundedCornerShape(50))
            .testTag("pk_live_wins_picture_badge")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                horizontal = if (compact) 6.dp else 8.dp,
                vertical = if (compact) 2.dp else 3.dp
            )
        ) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = label,
                tint = StarGold,
                modifier = Modifier.size(if (compact) 10.dp else 12.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = if (compact) 9.sp else 10.sp,
                color = StarGold,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PkBadgeButton(
    isActive: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(
                if (isActive) {
                    Brush.linearGradient(listOf(Color(0xFFFF3D77), StarGold))
                } else {
                    Brush.linearGradient(listOf(Color(0xFF4C3AFF), Color(0xFFFF4D8D)))
                }
            )
            .border(1.2.dp, if (isActive) StarGold else Color.White.copy(alpha = 0.25f), CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = "PK",
            style = MaterialTheme.typography.labelMedium,
            fontSize = 11.sp,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.4.sp
        )
    }
}

@Composable
fun rememberPkRemainingSeconds(endsAtMillis: Long, active: Boolean): Long {
    var remaining by remember(endsAtMillis, active) {
        mutableLongStateOf(
            if (active && endsAtMillis > 0L) ((endsAtMillis - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L) else 0L
        )
    }
    LaunchedEffect(endsAtMillis, active) {
        if (active && endsAtMillis > 0L) {
            while (true) {
                val secs = ((endsAtMillis - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L)
                remaining = secs
                if (secs <= 0L) break
                delay(1000L)
            }
        } else {
            remaining = 0L
        }
    }
    return remaining
}

@Composable
fun PkScoreClashBar(
    leftScore: Long,
    rightScore: Long,
    leftLabel: String,
    rightLabel: String,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val total = (leftScore + rightScore).coerceAtLeast(1L)
    val rawRatio = if (leftScore == 0L && rightScore == 0L) 0.5f else (leftScore.toFloat() / total.toFloat()).coerceIn(0.14f, 0.86f)
    val animatedRatio by animateFloatAsState(targetValue = rawRatio, label = "pk_ratio")

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 16.dp else 18.dp)
                .clip(RoundedCornerShape(if (compact) 4.dp else 50.dp))
                .background(Color(0xFF1A102E))
                .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(if (compact) 4.dp else 50.dp))
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Left: Vibrant Pink-Magenta bar matching screenshot
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .weight(animatedRatio)
                        .fillMaxHeight()
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFF2F7A), Color(0xFFFF5E99))))
                        .padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = "$leftScore",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
                // Right: Bright Sky Cyan-Blue bar matching screenshot
                Box(
                    contentAlignment = Alignment.CenterEnd,
                    modifier = Modifier
                        .weight(1f - animatedRatio)
                        .fillMaxHeight()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF54C0FF), Color(0xFF1C8DFF))))
                        .padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = "$rightScore",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }

            // Center Spark Emblem at clash boundary
            Surface(
                color = StarGold,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(14.dp)
                    .border(1.dp, Color.White, CircleShape)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = Color(0xFF221036),
                        modifier = Modifier.size(9.dp)
                    )
                }
            }
        }
        if (!compact && (leftLabel.isNotBlank() || rightLabel.isNotBlank())) {
            Spacer(modifier = Modifier.height(1.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = leftLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFF85B3),
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = rightLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanGlow,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun PkHudHeaderBar(
    room: LiveRoom,
    isHost: Boolean,
    onQuickBoostSide: ((String) -> Unit)? = null,
    onOpenResults: (() -> Unit)? = null,
    pkMatchesCount: Int = 0,
    onEndPk: () -> Unit,
    modifier: Modifier = Modifier
) {
    val remainingSecs = rememberPkRemainingSeconds(room.pkEndsAtMillis, room.pkActive)
    var autoEndTriggered by remember(room.pkEndsAtMillis) { mutableStateOf(false) }
    LaunchedEffect(remainingSecs, isHost, room.pkActive, room.pkEndsAtMillis) {
        if (isHost && room.pkActive && room.pkEndsAtMillis > 0L && remainingSecs == 0L && !autoEndTriggered) {
            autoEndTriggered = true
            onEndPk()
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .testTag("pk_hud_header_bar")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                color = Color(0xCC1B1033),
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(1.dp, StarGold.copy(alpha = 0.7f), RoundedCornerShape(50))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = StarGold, modifier = Modifier.size(11.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${room.pkLabel.ifBlank { "VIDEO PK" }} • ${formatDuration(remainingSecs)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (onOpenResults != null) {
                    Surface(
                        color = Color(0xCC2C1A52),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .border(1.dp, CyanGlow.copy(alpha = 0.6f), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenResults)
                            .testTag("pk_results_pill_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                        ) {
                            Icon(Icons.Filled.Assessment, contentDescription = "PK Results", tint = CyanGlow, modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (pkMatchesCount > 0) "Results ($pkMatchesCount)" else "Results",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.5.sp,
                                color = CyanGlow,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (isHost) {
                    Surface(
                        color = Color(0xCC9E1B3A),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onEndPk)
                            .testTag("end_pk_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "End PK", tint = Color.White, modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("End PK", style = MaterialTheme.typography.labelSmall, fontSize = 9.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        PkScoreClashBar(
            leftScore = room.pkLeftScore,
            rightScore = room.pkRightScore,
            leftLabel = room.hostName,
            rightLabel = room.pkOpponentName.ifBlank { "Challenger" }
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Surface(
                    color = Color(0xAA1C2B6B),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = room.hostName,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                    )
                }
                if (!isHost && onQuickBoostSide != null) {
                    Surface(
                        color = ElectricViolet,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onQuickBoostSide("LEFT") }
                            .testTag("pk_boost_left_button")
                    ) {
                        Text(
                            text = "+ Gift",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (!isHost && onQuickBoostSide != null) {
                    Surface(
                        color = CoralPulse,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onQuickBoostSide("RIGHT") }
                            .testTag("pk_boost_right_button")
                    ) {
                        Text(
                            text = "+ Gift",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                        )
                    }
                }
                Surface(
                    color = Color(0xAA6B1641),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = room.pkOpponentName.ifBlank { "Challenger" },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun VideoPkSplitStage(
    room: LiveRoom,
    isHost: Boolean,
    hasStreamPermissions: Boolean,
    useFrontCamera: Boolean,
    liveRooms: List<LiveRoom> = emptyList(),
    activeUsers: List<UserProfile> = emptyList(),
    isFullScreenStage: Boolean = false,
    showHeaderOverlay: Boolean = true,
    onRequestStreamPermissions: () -> Unit,
    onQuickBoostSide: ((String) -> Unit)? = null,
    onInspectSide: ((String) -> Unit)? = null,
    onOpenResults: (() -> Unit)? = null,
    pkMatchesCount: Int = 0,
    onEndPk: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oppLiveRoom = remember(liveRooms, room.pkOpponentRoomId, room.pkOpponentId) {
        liveRooms.firstOrNull {
            (room.pkOpponentRoomId.isNotBlank() && it.id == room.pkOpponentRoomId) ||
                (room.pkOpponentId.isNotBlank() && it.hostId == room.pkOpponentId)
        }
    }
    val hostUser = remember(activeUsers, room.hostId) {
        activeUsers.firstOrNull { it.userId == room.hostId }
    }
    val oppUser = remember(activeUsers, room.pkOpponentId) {
        activeUsers.firstOrNull { it.userId == room.pkOpponentId }
    }
    val hostWins = remember(room.hostPkWins, hostUser) {
        maxOf(room.hostPkWins, hostUser?.pkWinsCount ?: 0L)
    }
    val oppWins = remember(oppLiveRoom?.hostPkWins, oppUser) {
        maxOf(oppLiveRoom?.hostPkWins ?: 0L, oppUser?.pkWinsCount ?: 0L)
    }
    val leftPhotoUrl = hostUser?.originalLivePhotoUrl?.ifBlank { hostUser.avatarUrl }
        ?.ifBlank { room.hostCoverPhotoUrl.ifBlank { room.hostAvatarUrl } }
        ?: room.hostCoverPhotoUrl.ifBlank { room.hostAvatarUrl }
    val rightPhotoUrl = oppUser?.originalLivePhotoUrl?.ifBlank { oppUser.avatarUrl }
        ?.ifBlank { oppLiveRoom?.hostCoverPhotoUrl?.ifBlank { oppLiveRoom.hostAvatarUrl } }
        ?.ifBlank { room.pkOpponentAvatarUrl }
        ?: oppLiveRoom?.hostCoverPhotoUrl?.ifBlank { oppLiveRoom.hostAvatarUrl }
            ?.ifBlank { room.pkOpponentAvatarUrl }
        ?: room.pkOpponentAvatarUrl
    val stageShape = if (isFullScreenStage) RoundedCornerShape(0.dp) else RoundedCornerShape(10.dp)

    val remainingSecs = rememberPkRemainingSeconds(room.pkEndsAtMillis, room.pkActive)
    val leftLeading = room.pkLeftScore >= room.pkRightScore && room.pkLeftScore > 0L
    val rightLeading = room.pkRightScore > room.pkLeftScore

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(stageShape)
            .then(
                if (isFullScreenStage) {
                    Modifier
                } else {
                    Modifier.border(1.dp, Color(0xFF4AD0FF).copy(alpha = 0.45f), stageShape)
                }
            )
            .background(Color(0xFF0E081C))
            .testTag("video_pk_split_stage")
    ) {
        // 50/50 Side-by-Side Split Video/Original Photo Frames
        Row(modifier = Modifier.fillMaxSize()) {
            // LEFT SIDE: Host Live Video or Full-Height Original Photo
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                if (isHost && hasStreamPermissions) {
                    CameraXStreamPreview(
                        useFrontCamera = useFrontCamera,
                        isStreaming = true,
                        torchEnabled = false,
                        onFlashAvailabilityChanged = {},
                        onFrameMetrics = { _, _ -> },
                        onCameraError = {},
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (leftPhotoUrl.isNotBlank()) {
                    AsyncImage(
                        model = leftPhotoUrl,
                        contentDescription = room.hostName,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    RoomCoverImage(
                        coverKey = room.coverKey,
                        contentDescription = room.hostName,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x36000000), Color.Transparent, Color(0x78000000))
                            )
                        )
                )

                if (isHost && !hasStreamPermissions) {
                    Surface(
                        color = CoralPulse,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 26.dp)
                            .clickable(onClick = onRequestStreamPermissions)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Filled.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Enable Cam", color = Color.White, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp)
                        }
                    }
                }

                if (hostWins > 0L) {
                    PkLiveWinsPictureBadge(
                        winsCount = hostWins,
                        compact = true,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(5.dp)
                    )
                }

                // Armored Center VS Emblem for Left Host
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(end = 10.dp)
                ) {
                    if (leftLeading) {
                        PkWinMultiplierBadge(modifier = Modifier.padding(bottom = 3.dp))
                    }
                    PkArmoredShieldCrest(
                        avatarUrl = leftPhotoUrl,
                        displayName = room.hostName,
                        borderGradient = listOf(Color(0xFFFFD54F), Color(0xFFFF3D77)),
                        glowColor = Color(0xFF33B5FF),
                        onClick = { onInspectSide?.invoke("LEFT") }
                    )
                }

                // Bottom-left flower/supporter badges matching reference
                if (!isFullScreenStage) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                    ) {
                        Surface(
                            color = Color(0xCCFFE0F0),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(24.dp)
                                .border(1.5.dp, Color.White, CircleShape)
                                .clip(CircleShape)
                                .clickable {
                                    if (!isHost && onQuickBoostSide != null) {
                                        onQuickBoostSide("LEFT")
                                    } else {
                                        onInspectSide?.invoke("LEFT")
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = "Support ${room.hostName}",
                                    tint = Color(0xFFFF4081),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        Surface(
                            color = Color(0x9920143E),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(enabled = onInspectSide != null) { onInspectSide?.invoke("LEFT") }
                        ) {
                            Text(
                                text = room.hostName,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (!isHost && onQuickBoostSide != null) {
                            Surface(
                                color = Color(0xFFFF2F7A),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onQuickBoostSide("LEFT") }
                            ) {
                                Text(
                                    text = "+Gift",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // RIGHT SIDE: Challenger Full-Height Original Photo / Streamer Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                if (rightPhotoUrl.isNotBlank()) {
                    AsyncImage(
                        model = rightPhotoUrl,
                        contentDescription = room.pkOpponentName,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    RoomCoverImage(
                        coverKey = "party",
                        contentDescription = room.pkOpponentName,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x36000000), Color.Transparent, Color(0x78000000))
                            )
                        )
                )

                if (oppWins > 0L) {
                    PkLiveWinsPictureBadge(
                        winsCount = oppWins,
                        compact = true,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                    )
                }

                // Armored Center VS Emblem for Right Challenger + WIN x2 Badge when winning
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(start = 10.dp)
                ) {
                    if (rightLeading) {
                        PkWinMultiplierBadge(modifier = Modifier.padding(bottom = 3.dp))
                    }
                    PkArmoredShieldCrest(
                        avatarUrl = rightPhotoUrl,
                        displayName = room.pkOpponentName.ifBlank { "Challenger" },
                        borderGradient = listOf(Color(0xFFFF7A00), Color(0xFFFFD54F)),
                        glowColor = Color(0xFFFF7A00),
                        onClick = { onInspectSide?.invoke("RIGHT") }
                    )
                }

                if (!isFullScreenStage) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                    ) {
                        if (!isHost && onQuickBoostSide != null) {
                            Surface(
                                color = Color(0xFF1C8DFF),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onQuickBoostSide("RIGHT") }
                            ) {
                                Text(
                                    text = "+Gift",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Surface(
                            color = Color(0x996B1641),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(enabled = onInspectSide != null) { onInspectSide?.invoke("RIGHT") }
                        ) {
                            Text(
                                text = room.pkOpponentName.ifBlank { "Challenger" },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            color = Color(0xCCFFEAF3),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(24.dp)
                                .border(1.5.dp, Color.White, CircleShape)
                                .clip(CircleShape)
                                .clickable {
                                    if (!isHost && onQuickBoostSide != null) {
                                        onQuickBoostSide("RIGHT")
                                    } else {
                                        onInspectSide?.invoke("RIGHT")
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "Support ${room.pkOpponentName}",
                                    tint = StarGold,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Jagged Glowing Cyan-White Electric Lightning Divider down center seam
        Canvas(
            modifier = Modifier
                .align(Alignment.Center)
                .width(34.dp)
                .fillMaxHeight()
        ) {
            val midX = size.width / 2f
            val h = size.height
            val boltPath = Path().apply {
                moveTo(midX + 3f, 0f)
                lineTo(midX - 5f, h * 0.14f)
                lineTo(midX + 5f, h * 0.24f)
                lineTo(midX - 9f, h * 0.39f)
                lineTo(midX + 9f, h * 0.49f)
                lineTo(midX - 11f, h * 0.62f)
                lineTo(midX + 7f, h * 0.74f)
                lineTo(midX - 4f, h * 0.87f)
                lineTo(midX + 2f, h)
            }
            // Outer electric cyan glow
            drawPath(
                path = boltPath,
                color = Color(0xFF4FD8FF).copy(alpha = 0.55f),
                style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = boltPath,
                color = Color(0xFF7BE8FF).copy(alpha = 0.85f),
                style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Inner razor-sharp white lightning core
            drawPath(
                path = boltPath,
                color = Color.White,
                style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Side electric sparks at mid height
            val sparkLeft = Path().apply {
                moveTo(midX - 2f, h * 0.48f)
                lineTo(midX - 13f, h * 0.44f)
                lineTo(midX - 9f, h * 0.52f)
            }
            val sparkRight = Path().apply {
                moveTo(midX + 4f, h * 0.54f)
                lineTo(midX + 14f, h * 0.50f)
                lineTo(midX + 11f, h * 0.58f)
            }
            drawPath(sparkLeft, color = Color(0xFF7BE8FF), style = Stroke(width = 3f, cap = StrokeCap.Round))
            drawPath(sparkRight, color = Color(0xFFFFD56B), style = Stroke(width = 3f, cap = StrokeCap.Round))
        }

        // Top Center "PK mm:ss" Pill inside split stage
        Surface(
            color = Color(0xAA0C0719),
            shape = RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .border(0.8.dp, Color(0xFF4FD8FF).copy(alpha = 0.65f), RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
        ) {
            Text(
                text = "PK ${formatDuration(remainingSecs)}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 9.5.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
            )
        }

        if (showHeaderOverlay) {
            PkHudHeaderBar(
                room = room,
                isHost = isHost,
                onQuickBoostSide = if (isFullScreenStage) onQuickBoostSide else null,
                onOpenResults = onOpenResults,
                pkMatchesCount = pkMatchesCount,
                onEndPk = onEndPk,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(8.dp)
            )
        }
    }
}

@Composable
private fun PkWinMultiplierBadge(modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier
    ) {
        Surface(
            color = Color(0xFFFF8800),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.border(1.2.dp, Color(0xFFFFF1A8), RoundedCornerShape(6.dp))
        ) {
            Text(
                text = "WIN",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.6.sp,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
            )
        }
        Text(
            text = "x2",
            color = Color(0xFFFFE066),
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun PkArmoredShieldCrest(
    avatarUrl: String,
    displayName: String,
    borderGradient: List<Color>,
    glowColor: Color,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(glowColor.copy(alpha = 0.22f))
            .border(2.5.dp, Brush.linearGradient(borderGradient), CircleShape)
            .clickable(onClick = onClick)
            .padding(3.dp)
    ) {
        UserAvatar(
            avatarUrl = avatarUrl,
            displayName = displayName,
            size = 44.dp,
            online = true
        )
    }
}

@Composable
fun AudioPkPartyBanner(
    room: LiveRoom,
    isHost: Boolean,
    activeUsers: List<UserProfile> = emptyList(),
    onInspectSide: ((String) -> Unit)? = null,
    onOpenResults: (() -> Unit)? = null,
    pkMatchesCount: Int = 0,
    onEndPk: () -> Unit,
    modifier: Modifier = Modifier
) {
    val remainingSecs = rememberPkRemainingSeconds(room.pkEndsAtMillis, room.pkActive)
    var autoEndTriggered by remember(room.pkEndsAtMillis) { mutableStateOf(false) }
    LaunchedEffect(remainingSecs, isHost, room.pkActive, room.pkEndsAtMillis) {
        if (isHost && room.pkActive && room.pkEndsAtMillis > 0L && remainingSecs == 0L && !autoEndTriggered) {
            autoEndTriggered = true
            onEndPk()
        }
    }
    val hostUser = remember(activeUsers, room.hostId) {
        activeUsers.firstOrNull { it.userId == room.hostId }
    }
    val oppUser = remember(activeUsers, room.pkOpponentId) {
        activeUsers.firstOrNull { it.userId == room.pkOpponentId }
    }
    val hostWins = remember(room.hostPkWins, hostUser) {
        maxOf(room.hostPkWins, hostUser?.pkWinsCount ?: 0L)
    }
    val oppWins = remember(oppUser) {
        oppUser?.pkWinsCount ?: 0L
    }
    val hostResolvedAvatar = hostUser?.originalLivePhotoUrl?.ifBlank { hostUser.avatarUrl }
        ?.ifBlank { room.hostCoverPhotoUrl.ifBlank { room.hostAvatarUrl } }
        ?: room.hostCoverPhotoUrl.ifBlank { room.hostAvatarUrl }
    val oppResolvedAvatar = oppUser?.originalLivePhotoUrl?.ifBlank { oppUser.avatarUrl }
        ?.ifBlank { room.pkOpponentAvatarUrl }
        ?: room.pkOpponentAvatarUrl

    Surface(
        color = Color(0xCC1E123B),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.2.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .testTag("audio_pk_party_banner")
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Left Audio Team (Host)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = onInspectSide != null) { onInspectSide?.invoke("LEFT") }
                        .padding(vertical = 1.dp)
                ) {
                    Box {
                        UserAvatar(hostResolvedAvatar, room.hostName, size = 26.dp, online = true)
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = null,
                            tint = EmeraldLive,
                            modifier = Modifier
                                .size(11.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(Color(0xFF140A26))
                                .padding(1.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                    Column {
                        Text(
                            text = room.hostName,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(10.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = if (hostWins > 0L) "$hostWins Won" else "Voice Team",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.5.sp,
                                color = if (hostWins > 0L) StarGold else CyanGlow,
                                fontWeight = if (hostWins > 0L) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                // Center Audio PK Timer Badge
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        color = Color(0xFF3E1C70),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, StarGold, RoundedCornerShape(50))
                    ) {
                        Text(
                            text = "AUDIO PK • ${formatDuration(remainingSecs)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = StarGold,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 1.dp)
                    ) {
                        if (onOpenResults != null) {
                            Text(
                                text = if (pkMatchesCount > 0) "Results($pkMatchesCount)" else "Results",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = CyanGlow,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable(onClick = onOpenResults)
                            )
                        }
                        if (isHost) {
                            Text(
                                text = "End PK",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = Color(0xFFFF85B3),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable(onClick = onEndPk)
                            )
                        }
                    }
                }

                // Right Audio Team (Opponent)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = onInspectSide != null) { onInspectSide?.invoke("RIGHT") }
                        .padding(vertical = 1.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = room.pkOpponentName.ifBlank { "Challenger" },
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (oppWins > 0L) "$oppWins Won" else "Audio PK",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.5.sp,
                                color = if (oppWins > 0L) StarGold else Color(0xFFFF85B3),
                                fontWeight = if (oppWins > 0L) FontWeight.Bold else FontWeight.Normal
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = Color(0xFFFF85B3), modifier = Modifier.size(10.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                    Box {
                        UserAvatar(oppResolvedAvatar, room.pkOpponentName.ifBlank { "Challenger" }, size = 26.dp, online = true)
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = null,
                            tint = Color(0xFFFF85B3),
                            modifier = Modifier
                                .size(11.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(Color(0xFF140A26))
                                .padding(1.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            PkScoreClashBar(
                leftScore = room.pkLeftScore,
                rightScore = room.pkRightScore,
                leftLabel = room.pkLabel.ifBlank { "Audio PK Clash" },
                rightLabel = "Support with Gifts"
            )
        }
    }
}

@Composable
fun PkHistoryTabContent(
    historyList: List<PkBattleRecord>,
    onSelectRecord: ((PkBattleRecord) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 195.dp)
    ) {
        if (historyList.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(105.dp)
            ) {
                Text(
                    text = "No PK match results yet.\nCompleted Video & Audio PK duels appear here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(historyList, key = { it.id }) { record ->
                    val leftWon = !record.isDraw && record.leftScore > record.rightScore
                    val rightWon = !record.isDraw && record.rightScore > record.leftScore
                    val modeTag = if (record.pkMode == "AUDIO" || record.roomType.startsWith("PARTY")) "AUDIO PK" else "VIDEO PK"
                    Surface(
                        color = Color(0xFF1E1433),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StarGold.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = onSelectRecord != null) { onSelectRecord?.invoke(record) }
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Surface(
                                        color = Color(0xFF3E1C70),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = record.pkLabel.ifBlank { "PK Battle" },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StarGold,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Surface(
                                        color = if (modeTag.startsWith("AUDIO")) ElectricViolet.copy(alpha = 0.25f) else CoralPulse.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = modeTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 9.sp,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                val dateStr = record.createdAt?.toDate()?.let {
                                    android.text.format.DateFormat.format("MMM dd, HH:mm", it).toString()
                                } ?: "Just ended"
                                Text(
                                    text = dateStr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFB8B0CE),
                                    fontSize = 10.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(7.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    UserAvatar(record.hostAvatarUrl, record.hostName, size = 30.dp, online = true)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = record.hostName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (leftWon) StarGold else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Surface(
                                            color = when {
                                                record.isDraw -> StarGold.copy(alpha = 0.2f)
                                                leftWon -> EmeraldLive.copy(alpha = 0.25f)
                                                else -> CoralPulse.copy(alpha = 0.25f)
                                            },
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = if (record.isDraw) "DRAW" else if (leftWon) "WIN" else "LOSS",
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = when {
                                                    record.isDraw -> StarGold
                                                    leftWon -> EmeraldLive
                                                    else -> CoralPulse
                                                },
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${record.leftScore} : ${record.rightScore}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.End,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = record.opponentName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (rightWon) StarGold else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.End
                                        )
                                        Surface(
                                            color = when {
                                                record.isDraw -> StarGold.copy(alpha = 0.2f)
                                                rightWon -> EmeraldLive.copy(alpha = 0.25f)
                                                else -> CoralPulse.copy(alpha = 0.25f)
                                            },
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = if (record.isDraw) "DRAW" else if (rightWon) "WIN" else "LOSS",
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = when {
                                                    record.isDraw -> StarGold
                                                    rightWon -> EmeraldLive
                                                    else -> CoralPulse
                                                },
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    UserAvatar(record.opponentAvatarUrl, record.opponentName, size = 30.dp, online = true)
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            if (record.leftTopSenderName.isNotBlank() || record.rightTopSenderName.isNotBlank()) {
                                val sendersText = buildString {
                                    if (record.leftTopSenderName.isNotBlank()) {
                                        append("Left Top: ${record.leftTopSenderName} (+${record.leftTopSenderPoints} pts)")
                                    }
                                    if (record.rightTopSenderName.isNotBlank()) {
                                        if (isNotEmpty()) append(" • ")
                                        append("Right Top: ${record.rightTopSenderName} (+${record.rightTopSenderPoints} pts)")
                                    }
                                }
                                Text(
                                    text = sendersText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanGlow,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp)
                            ) {
                                Text(
                                    text = if (record.isDraw) "🤝 Draw Match" else "🏆 ${record.winnerName} Won",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StarGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val rewardText = if (record.rewardCoinsAwarded > 0L) {
                                    "+${record.rewardCoinsAwarded} Coins • Tap Dashboard"
                                } else {
                                    "Tap Dashboard"
                                }
                                Text(
                                    text = rewardText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldLive,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PkBattlePickerSheet(
    currentRoom: LiveRoom,
    currentUser: UserProfile,
    liveRooms: List<LiveRoom>,
    activeUsers: List<UserProfile>,
    pkHistory: List<PkBattleRecord>,
    onDismiss: () -> Unit,
    onStartPk: (
        pkMode: String,
        opponentId: String,
        opponentName: String,
        opponentAvatarUrl: String,
        opponentRoomId: String,
        pkLabel: String,
        durationMinutes: Int
    ) -> Unit
) {
    val isPartyRoom = currentRoom.roomType.startsWith("PARTY")
    var pkMode by remember(currentRoom.id) { mutableStateOf(if (isPartyRoom) "AUDIO" else "VIDEO") }
    val defaultLabel = if (pkMode == "AUDIO") "Live Audio PK" else "Live Video PK"

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Start PK, 1: PK History
    var selectedLabel by remember(pkMode) { mutableStateOf(defaultLabel) }
    var selectedDuration by remember { mutableIntStateOf(3) }

    val otherLiveRooms = remember(liveRooms, currentRoom.id) {
        liveRooms.filter { it.id != currentRoom.id && it.hostId != currentUser.userId }
    }
    val challengerUsers = remember(activeUsers, currentUser.userId) {
        activeUsers.filter { it.userId != currentUser.userId }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .heightIn(max = 360.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isPartyRoom) "Party Room PK Arena" else "Live Room PK Arena",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Start Live Video PK or Audio PK",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = if (pkMode == "AUDIO") ElectricViolet else CoralPulse,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (pkMode == "AUDIO") "AUDIO PK" else "VIDEO PK",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                    )
                }
            }

            // Tabs for Start PK vs PK History
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("Start Live PK", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (pkMode == "AUDIO") ElectricViolet else CoralPulse,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("History (${pkHistory.size})", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (pkMode == "AUDIO") ElectricViolet else CoralPulse,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            if (selectedTab == 1) {
                PkHistoryTabContent(historyList = pkHistory)
            } else {
                // Live PK Mode Switcher: Live Video PK vs Live Audio PK
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilterChip(
                        selected = pkMode == "VIDEO",
                        onClick = { pkMode = "VIDEO" },
                        leadingIcon = { Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(13.dp)) },
                        label = { Text("Video PK", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CoralPulse,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pk_mode_video_chip")
                    )
                    FilterChip(
                        selected = pkMode == "AUDIO",
                        onClick = { pkMode = "AUDIO" },
                        leadingIcon = { Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(13.dp)) },
                        label = { Text("Audio PK", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricViolet,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pk_mode_audio_chip")
                    )
                }

                // PK Theme Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val labels = if (pkMode == "AUDIO") {
                        listOf("Live Audio PK", "Voice Clash", "Punishment PK")
                    } else {
                        listOf("Live Video PK", "Punishment PK", "Dance Battle")
                    }
                    items(labels) { label ->
                        FilterChip(
                            selected = selectedLabel == label,
                            onClick = { selectedLabel = label },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (pkMode == "AUDIO") ElectricViolet else CoralPulse,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                // Duration Selector
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Duration:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    listOf(3, 5, 10).forEach { mins ->
                        FilterChip(
                            selected = selectedDuration == mins,
                            onClick = { selectedDuration = mins },
                            label = { Text("${mins}m", fontSize = 10.sp) }
                        )
                    }
                }

                // Auto-Match PK Button
                Button(
                    onClick = {
                        val roomTarget = otherLiveRooms.firstOrNull()
                        val userTarget = challengerUsers.firstOrNull()
                        val oppId = roomTarget?.hostId ?: userTarget?.userId ?: "pk_match_arena"
                        val oppName = roomTarget?.hostName ?: userTarget?.displayName ?: "Live Star Challenger"
                        val oppAvatar = roomTarget?.hostAvatarUrl ?: userTarget?.avatarUrl ?: ""
                        val oppRoomId = roomTarget?.id ?: ""
                        onStartPk(pkMode, oppId, oppName, oppAvatar, oppRoomId, selectedLabel, selectedDuration)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (pkMode == "AUDIO") ElectricViolet else CoralPulse
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .testTag("start_auto_pk_button")
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (otherLiveRooms.isNotEmpty()) {
                            "Match ${if (pkMode == "AUDIO") "Audio" else "Video"} PK (${otherLiveRooms.first().hostName})"
                        } else {
                            "Start Instant ${if (pkMode == "AUDIO") "Audio" else "Video"} PK"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (otherLiveRooms.isNotEmpty() || challengerUsers.isNotEmpty()) {
                    Text("Choose Challenger", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 125.dp)
                    ) {
                        items(otherLiveRooms, key = { "room_${it.id}" }) { oppRoom ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    UserAvatar(oppRoom.hostAvatarUrl, oppRoom.hostName, size = 30.dp, online = true)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(oppRoom.hostName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("LIVE • ${oppRoom.category}", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = CoralPulse)
                                    }
                                }
                                Button(
                                    onClick = {
                                        onStartPk(
                                            pkMode,
                                            oppRoom.hostId,
                                            oppRoom.hostName,
                                            oppRoom.hostAvatarUrl,
                                            oppRoom.id,
                                            selectedLabel,
                                            selectedDuration
                                        )
                                        onDismiss()
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text("PK", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        items(challengerUsers.take(6), key = { "user_${it.userId}" }) { user ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    UserAvatar(user.avatarUrl, user.displayName, size = 30.dp, online = user.online)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(user.displayName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(user.starId, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        onStartPk(
                                            pkMode,
                                            user.userId,
                                            user.displayName,
                                            user.avatarUrl,
                                            "",
                                            selectedLabel,
                                            selectedDuration
                                        )
                                        onDismiss()
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("Challenge", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class PkGiftSenderSummary(
    val userId: String,
    val displayName: String,
    val username: String,
    val starId: String,
    val avatarUrl: String,
    val totalCoins: Long,
    val giftCount: Int
)

fun aggregatePkGiftSenders(
    messages: List<LiveMessage>,
    activeUsers: List<UserProfile>,
    side: String
): List<PkGiftSenderSummary> {
    val usersById = activeUsers.associateBy { it.userId }
    val grouped = linkedMapOf<String, MutableList<LiveMessage>>()
    messages.forEach { msg ->
        if (msg.messageType == "GIFT" && msg.senderId.isNotBlank()) {
            val matchesSide = msg.pkSide == side || (side == "LEFT" && msg.pkSide.isBlank())
            if (matchesSide) {
                grouped.getOrPut(msg.senderId) { mutableListOf() }.add(msg)
            }
        }
    }
    return grouped.map { (uid, msgs) ->
        val profile = usersById[uid]
        val latest = msgs.last()
        PkGiftSenderSummary(
            userId = uid,
            displayName = profile?.displayName?.ifBlank { latest.senderName } ?: latest.senderName.ifBlank { "Supporter" },
            username = profile?.username.orEmpty(),
            starId = profile?.starId?.ifBlank { latest.senderStarId } ?: latest.senderStarId,
            avatarUrl = latest.senderAvatarUrl.ifBlank { profile?.avatarUrl.orEmpty() },
            totalCoins = msgs.sumOf { it.giftCoins.coerceAtLeast(0L) },
            giftCount = msgs.size
        )
    }.sortedWith(
        compareByDescending<PkGiftSenderSummary> { it.totalCoins }
            .thenByDescending { it.giftCount }
    )
}

@Composable
fun PkSendersAndReactionsBar(
    room: LiveRoom,
    currentUserId: String,
    leftSenders: List<PkGiftSenderSummary>,
    rightSenders: List<PkGiftSenderSummary>,
    onReactSide: (side: String, isLike: Boolean) -> Unit,
    onInspectSide: (side: String) -> Unit,
    onOpenResults: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val topLeft = leftSenders.firstOrNull()
    val topRight = rightSenders.firstOrNull()
    val totalSendersPoints = leftSenders.sumOf { it.totalCoins } + rightSenders.sumOf { it.totalCoins }

    Surface(
        color = Color(0xCC120B24),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
            .testTag("pk_senders_reactions_bar")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp)
        ) {
            // Screenshot Top Row: 3 Left Pink supporter circles + Live Sender Ticker + 3 Right Blue supporter circles
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onInspectSide("LEFT") }
                ) {
                    repeat(3) { idx ->
                        val sender = leftSenders.getOrNull(idx)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF7B144B))
                                .border(1.2.dp, Color(0xFFFF4D8D), CircleShape)
                        ) {
                            if (sender != null && sender.avatarUrl.isNotBlank()) {
                                UserAvatar(
                                    avatarUrl = sender.avatarUrl,
                                    displayName = sender.displayName,
                                    size = 20.dp,
                                    online = false
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.CardGiftcard,
                                    contentDescription = "Left supporter seat",
                                    tint = Color(0xFFFFB2CE),
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                ) {
                    val liveTicker = when {
                        topLeft != null && topRight != null ->
                            "${topLeft.displayName} +${topLeft.totalCoins} | ${topRight.displayName} +${topRight.totalCoins}"
                        topLeft != null ->
                            "${topLeft.displayName} +${topLeft.totalCoins} pts"
                        topRight != null ->
                            "${topRight.displayName} +${topRight.totalCoins} pts"
                        else ->
                            "PK Senders"
                    }
                    Text(
                        text = liveTicker,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.5.sp,
                        color = if (totalSendersPoints > 0L) StarGold else Color(0xFFD0C9E8),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    if (onOpenResults != null) {
                        Text(
                            text = "PK Results",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 8.sp,
                            color = CyanGlow,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable(onClick = onOpenResults)
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onInspectSide("RIGHT") }
                ) {
                    repeat(3) { idx ->
                        val sender = rightSenders.getOrNull(idx)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF103F75))
                                .border(1.2.dp, Color(0xFF33A1FF), CircleShape)
                        ) {
                            if (sender != null && sender.avatarUrl.isNotBlank()) {
                                UserAvatar(
                                    avatarUrl = sender.avatarUrl,
                                    displayName = sender.displayName,
                                    size = 20.dp,
                                    online = false
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.CardGiftcard,
                                    contentDescription = "Right supporter seat",
                                    tint = Color(0xFFAAD9FF),
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                PkSideSendersAndVoteColumn(
                    side = "LEFT",
                    hostLabel = room.hostName.ifBlank { "Host" },
                    likesCount = room.pkLeftLikes,
                    dislikesCount = room.pkLeftDislikes,
                    myVote = room.pkUserReactions["${currentUserId}_LEFT"].orEmpty(),
                    senders = leftSenders,
                    accentColor = Color(0xFFFF4D8D),
                    onLike = { onReactSide("LEFT", true) },
                    onDislike = { onReactSide("LEFT", false) },
                    onInspect = { onInspectSide("LEFT") },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(5.dp))
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(44.dp)
                        .background(Color.White.copy(alpha = 0.16f))
                )
                Spacer(modifier = Modifier.width(5.dp))

                PkSideSendersAndVoteColumn(
                    side = "RIGHT",
                    hostLabel = room.pkOpponentName.ifBlank { "Challenger" },
                    likesCount = room.pkRightLikes,
                    dislikesCount = room.pkRightDislikes,
                    myVote = room.pkUserReactions["${currentUserId}_RIGHT"].orEmpty(),
                    senders = rightSenders,
                    accentColor = Color(0xFF33A1FF),
                    onLike = { onReactSide("RIGHT", true) },
                    onDislike = { onReactSide("RIGHT", false) },
                    onInspect = { onInspectSide("RIGHT") },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PkSideSendersAndVoteColumn(
    side: String,
    hostLabel: String,
    likesCount: Long,
    dislikesCount: Long,
    myVote: String,
    senders: List<PkGiftSenderSummary>,
    accentColor: Color,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sideKey = side.lowercase()
    Column(
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .clickable(onClick = onInspect)
                .padding(horizontal = 2.dp, vertical = 1.dp)
                .testTag("pk_side_info_header_$sideKey")
        ) {
            Text(
                text = hostLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = accentColor.copy(alpha = 0.22f),
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(0.8.dp, accentColor.copy(alpha = 0.65f), RoundedCornerShape(50))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Group,
                        contentDescription = "Total gift senders",
                        tint = accentColor,
                        modifier = Modifier.size(9.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${senders.size}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .clickable(onClick = onInspect)
                .padding(horizontal = 4.dp, vertical = 2.5.dp)
                .testTag("pk_senders_strip_$sideKey")
        ) {
            if (senders.isEmpty()) {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = "Inspect host and senders",
                    tint = StarGold,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "0 senders • Tap data",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 8.5.sp,
                    color = Color(0xFFD0C9E8),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(senders.take(6), key = { "${side}_${it.userId}" }) { sender ->
                        Surface(
                            color = Color(0x99251745),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(0.8.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(50))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 2.dp, end = 5.dp, top = 1.5.dp, bottom = 1.5.dp)
                            ) {
                                UserAvatar(
                                    avatarUrl = sender.avatarUrl,
                                    displayName = sender.displayName,
                                    size = 15.dp,
                                    online = true
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "${sender.username.ifBlank { sender.displayName }.take(7)} • +${sender.totalCoins}pts",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 8.5.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    if (senders.size > 6) {
                        item {
                            Surface(
                                color = StarGold.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "+${senders.size - 6}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 8.5.sp,
                                    color = StarGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val likeSelected = myVote == "LIKE"
            val dislikeSelected = myVote == "DISLIKE"
            Surface(
                color = if (likeSelected) EmeraldLive.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .weight(1f)
                    .border(
                        1.dp,
                        if (likeSelected) EmeraldLive else Color.White.copy(alpha = 0.18f),
                        RoundedCornerShape(50)
                    )
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onLike)
                    .testTag("pk_${sideKey}_like_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ThumbUp,
                        contentDescription = "Like $hostLabel",
                        tint = if (likeSelected) EmeraldLive else Color(0xFFDCEEE2),
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "$likesCount",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Surface(
                color = if (dislikeSelected) CoralPulse.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .weight(1f)
                    .border(
                        1.dp,
                        if (dislikeSelected) CoralPulse else Color.White.copy(alpha = 0.18f),
                        RoundedCornerShape(50)
                    )
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onDislike)
                    .testTag("pk_${sideKey}_dislike_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ThumbDown,
                        contentDescription = "Dislike $hostLabel",
                        tint = if (dislikeSelected) CoralPulse else Color(0xFFF2D4DC),
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "$dislikesCount",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PkSupportersDataSheet(
    room: LiveRoom,
    initialSide: String,
    currentUserId: String,
    activeUsers: List<UserProfile>,
    leftSenders: List<PkGiftSenderSummary>,
    rightSenders: List<PkGiftSenderSummary>,
    onReactSide: (side: String, isLike: Boolean) -> Unit,
    onOpenUserProfile: (UserProfile) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedSide by remember(initialSide) {
        mutableStateOf(if (initialSide in listOf("LEFT", "RIGHT")) initialSide else "LEFT")
    }
    val leftHostProfile = remember(activeUsers, room.hostId) {
        activeUsers.firstOrNull { it.userId == room.hostId } ?: UserProfile(
            userId = room.hostId,
            starId = room.hostStarId,
            displayName = room.hostName,
            avatarUrl = room.hostAvatarUrl,
            originalLivePhotoUrl = room.hostCoverPhotoUrl,
            online = true
        )
    }
    val rightChallengerProfile = remember(activeUsers, room.pkOpponentId) {
        activeUsers.firstOrNull { it.userId == room.pkOpponentId } ?: UserProfile(
            userId = room.pkOpponentId,
            displayName = room.pkOpponentName.ifBlank { "Challenger" },
            avatarUrl = room.pkOpponentAvatarUrl,
            online = true
        )
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .heightIn(max = 360.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("pk_supporters_data_sheet")
        ) {
            Text(
                text = "PK Host & Gift Senders",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Supporters: ${leftSenders.size + rightSenders.size} • Left: ${leftSenders.size} • Right: ${rightSenders.size}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = selectedSide == "LEFT",
                    onClick = { selectedSide = "LEFT" },
                    label = {
                        Text(
                            "${room.hostName} (${leftSenders.size})",
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricViolet,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedSide == "RIGHT",
                    onClick = { selectedSide = "RIGHT" },
                    label = {
                        Text(
                            "${room.pkOpponentName.ifBlank { "Challenger" }} (${rightSenders.size})",
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CoralPulse,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            val isLeft = selectedSide == "LEFT"
            val hostProfile = if (isLeft) leftHostProfile else rightChallengerProfile
            val sideSenders = if (isLeft) leftSenders else rightSenders
            val sideScore = if (isLeft) room.pkLeftScore else room.pkRightScore
            val sideLikes = if (isLeft) room.pkLeftLikes else room.pkRightLikes
            val sideDislikes = if (isLeft) room.pkLeftDislikes else room.pkRightDislikes
            val myVote = room.pkUserReactions["${currentUserId}_$selectedSide"].orEmpty()

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            UserAvatar(
                                avatarUrl = hostProfile.avatarUrl,
                                displayName = hostProfile.displayName,
                                size = 34.dp,
                                online = hostProfile.online
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = hostProfile.displayName,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (hostProfile.hostVerified) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = "Official Verified Host",
                                            tint = CyanGlow,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = buildString {
                                        if (hostProfile.username.isNotBlank()) append("@${hostProfile.username} • ")
                                        if (hostProfile.starId.isNotBlank()) append("${hostProfile.starId} • ")
                                        append("Lv.${hostProfile.effectiveLevel()}")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = StarGold
                                )
                            }
                        }

                        if (hostProfile.userId.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onOpenUserProfile(hostProfile)
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("Profile", fontSize = 10.sp)
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            color = StarGold.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "PK Coins: $sideScore",
                                style = MaterialTheme.typography.labelSmall,
                                color = StarGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            color = CyanGlow.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Senders: ${sideSenders.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanGlow,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { onReactSide(selectedSide, true) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (myVote == "LIKE") EmeraldLive else MaterialTheme.colorScheme.surface
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ThumbUp,
                                contentDescription = "Like",
                                tint = if (myVote == "LIKE") Color.White else EmeraldLive,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Like ($sideLikes)",
                                fontSize = 10.sp,
                                color = if (myVote == "LIKE") Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = { onReactSide(selectedSide, false) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (myVote == "DISLIKE") CoralPulse else MaterialTheme.colorScheme.surface
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ThumbDown,
                                contentDescription = "Dislike",
                                tint = if (myVote == "DISLIKE") Color.White else CoralPulse,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Dislike ($sideDislikes)",
                                fontSize = 10.sp,
                                color = if (myVote == "DISLIKE") Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Text(
                text = "Gift Senders (${sideSenders.size})",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )

            if (sideSenders.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No gifts sent to ${hostProfile.displayName} yet during this PK.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 135.dp)
                ) {
                    items(sideSenders.size, key = { idx -> sideSenders[idx].userId }) { idx ->
                        val sender = sideSenders[idx]
                        val matchedUser = activeUsers.firstOrNull { it.userId == sender.userId } ?: UserProfile(
                            userId = sender.userId,
                            starId = sender.starId,
                            displayName = sender.displayName,
                            username = sender.username,
                            avatarUrl = sender.avatarUrl,
                            online = true
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onDismiss()
                                    onOpenUserProfile(matchedUser)
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(7.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (idx == 0) StarGold else CyanGlow,
                                        modifier = Modifier.width(22.dp)
                                    )
                                    UserAvatar(
                                        avatarUrl = sender.avatarUrl,
                                        displayName = sender.displayName,
                                        size = 28.dp,
                                        online = true
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = sender.displayName,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${sender.giftCount} gift(s)",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = "+${sender.totalCoins} Coins",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = StarGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PkResultDashboardDialog(
    record: PkBattleRecord,
    leftSenders: List<PkGiftSenderSummary> = emptyList(),
    rightSenders: List<PkGiftSenderSummary> = emptyList(),
    onOpenWalletPayout: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val leftWon = !record.isDraw && record.leftScore > record.rightScore
    val rightWon = !record.isDraw && record.rightScore > record.leftScore
    val modeLabel = if (record.pkMode == "AUDIO" || record.roomType.startsWith("PARTY")) "Audio Room PK" else "Video Live PK"
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF170F2D),
        contentColor = Color.White,
        dragHandle = null
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .heightIn(max = 365.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("pk_result_dashboard_dialog")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = StarGold, modifier = Modifier.size(18.dp))
                    Column {
                        Text(
                            text = "PK Match Dashboard",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "$modeLabel • ${record.pkLabel.ifBlank { "PK Battle" }}",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.5.sp,
                            color = CyanGlow
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Close Dashboard", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }

            Surface(
                color = if (record.isDraw) StarGold.copy(alpha = 0.16f) else EmeraldLive.copy(alpha = 0.16f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (record.isDraw) StarGold.copy(alpha = 0.6f) else EmeraldLive.copy(alpha = 0.65f),
                        RoundedCornerShape(10.dp)
                    )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text(
                        text = when {
                            record.isDraw -> "DRAW • TIED SCORE"
                            else -> "WIN: ${record.winnerName.uppercase()}  •  LOSS: ${record.loserName.ifBlank { if (leftWon) record.opponentName else record.hostName }}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (record.isDraw) StarGold else EmeraldLive,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    PkScoreClashBar(
                        leftScore = record.leftScore,
                        rightScore = record.rightScore,
                        leftLabel = record.hostName,
                        rightLabel = record.opponentName.ifBlank { "Challenger" }
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PkDashboardParticipantCard(
                    name = record.hostName,
                    avatarUrl = record.hostAvatarUrl,
                    score = record.leftScore,
                    statusLabel = when {
                        record.isDraw -> "DRAW"
                        leftWon -> "WIN"
                        else -> "LOSS"
                    },
                    statusColor = when {
                        record.isDraw -> StarGold
                        leftWon -> EmeraldLive
                        else -> CoralPulse
                    },
                    topSenderName = leftSenders.firstOrNull()?.displayName ?: record.leftTopSenderName,
                    topSenderPoints = leftSenders.firstOrNull()?.totalCoins ?: record.leftTopSenderPoints,
                    modifier = Modifier.weight(1f)
                )
                PkDashboardParticipantCard(
                    name = record.opponentName.ifBlank { "Challenger" },
                    avatarUrl = record.opponentAvatarUrl,
                    score = record.rightScore,
                    statusLabel = when {
                        record.isDraw -> "DRAW"
                        rightWon -> "WIN"
                        else -> "LOSS"
                    },
                    statusColor = when {
                        record.isDraw -> StarGold
                        rightWon -> EmeraldLive
                        else -> CoralPulse
                    },
                    topSenderName = rightSenders.firstOrNull()?.displayName ?: record.rightTopSenderName,
                    topSenderPoints = rightSenders.firstOrNull()?.totalCoins ?: record.rightTopSenderPoints,
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                color = StarGold.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StarGold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = StarGold, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "PK Coins & Points Credited",
                            style = MaterialTheme.typography.labelMedium,
                            color = StarGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Winner +${record.rewardCoinsAwarded} Coins & +${record.rewardPointsAwarded} PK Pts • Supporters earned 20% PK bonus coins!",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        color = Color(0xFFE5DCF8)
                    )
                }
            }

            val combinedSenders = remember(leftSenders, rightSenders) {
                (leftSenders.map { "Left" to it } + rightSenders.map { "Right" to it })
                    .sortedByDescending { it.second.totalCoins }
            }
            if (combinedSenders.isNotEmpty()) {
                Text(
                    text = "PK Gift Senders & Points (${combinedSenders.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    combinedSenders.take(4).forEach { (sideName, sender) ->
                        Surface(
                            color = Color(0xFF231742),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    UserAvatar(sender.avatarUrl, sender.displayName, size = 22.dp, online = true)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(sender.displayName, color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("$sideName • ${sender.giftCount} gift(s)", color = CyanGlow, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp)
                                    }
                                }
                                Text(
                                    text = "+${sender.totalCoins} pts",
                                    color = StarGold,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (onOpenWalletPayout != null) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenWalletPayout()
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                    ) {
                        Text("View Payout", color = StarGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                ) {
                    Text("Done", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PkDashboardParticipantCard(
    name: String,
    avatarUrl: String,
    score: Long,
    statusLabel: String,
    statusColor: Color,
    topSenderName: String,
    topSenderPoints: Long,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFF21163E),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.border(1.dp, statusColor.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(7.dp)
        ) {
            Surface(
                color = statusColor.copy(alpha = 0.22f),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = statusColor,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp)
                )
            }
            UserAvatar(avatarUrl, name, size = 32.dp, online = true)
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$score pts",
                style = MaterialTheme.typography.labelLarge,
                color = StarGold,
                fontWeight = FontWeight.ExtraBold
            )
            if (topSenderName.isNotBlank()) {
                Text(
                    text = "Top: $topSenderName (+$topSenderPoints)",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 8.5.sp,
                    color = CyanGlow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PkResultsDashboardSheet(
    room: LiveRoom,
    pkHistory: List<PkBattleRecord>,
    onSelectRecord: (PkBattleRecord) -> Unit,
    onDismiss: () -> Unit
) {
    val totalMatches = maxOf(room.pkMatchesPlayed, pkHistory.size.toLong())
    val winsCount = maxOf(
        room.hostPkWins,
        pkHistory.count { !it.isDraw && (it.winnerId == room.hostId || it.leftScore > it.rightScore) }.toLong()
    )
    val lossesCount = maxOf(
        room.hostPkLosses,
        pkHistory.count { !it.isDraw && (it.loserId == room.hostId || it.rightScore > it.leftScore) }.toLong()
    )
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .heightIn(max = 360.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("pk_results_dashboard_sheet")
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = StarGold, modifier = Modifier.size(18.dp))
                Column {
                    Text(
                        text = "PK Match Results",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Separate PK Leaderboard & Scoreboard",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = EmeraldLive.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(6.dp)) {
                        Text("$winsCount", style = MaterialTheme.typography.titleSmall, color = EmeraldLive, fontWeight = FontWeight.ExtraBold)
                        Text("Wins", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(
                    color = CoralPulse.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(6.dp)) {
                        Text("$lossesCount", style = MaterialTheme.typography.titleSmall, color = CoralPulse, fontWeight = FontWeight.ExtraBold)
                        Text("Losses", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(
                    color = StarGold.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(6.dp)) {
                        Text("$totalMatches", style = MaterialTheme.typography.titleSmall, color = StarGold, fontWeight = FontWeight.ExtraBold)
                        Text("Matches", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            PkHistoryTabContent(
                historyList = pkHistory,
                onSelectRecord = onSelectRecord
            )
        }
    }
}



