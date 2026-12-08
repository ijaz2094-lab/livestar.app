package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.data.model.AUDIO_ROOM_PRESETS
import com.example.data.model.AudioRoomPreset
import com.example.data.model.LiveRoom
import com.example.data.model.RoomMoreOptions
import com.example.data.model.UserProfile
import com.example.data.model.defaultCrownSeatsForTotal
import com.example.ui.components.KeyRoomPasswordDialog
import com.example.ui.components.RoomCoverImage
import com.example.ui.components.RoomMoreOptionsSheet
import com.example.ui.components.persistPickedPhotoForSync
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LivePartySetupScreen(
    currentUser: UserProfile,
    activeRooms: List<LiveRoom> = emptyList(),
    initialMode: String = "PARTY",
    onOpenHostVerification: () -> Unit = {},
    onOpenExistingRoom: (String) -> Unit = {},
    onEndExistingRoom: (String) -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onLaunchRoom: (
        title: String,
        category: String,
        coverKey: String,
        customCoverPhotoUrl: String,
        maxSeats: Int,
        roomType: String,
        crownSeats: Int,
        roomLocked: Boolean,
        roomPassword: String,
        privateTwoUserOnly: Boolean,
        roomConfig: RoomMoreOptions
    ) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isAdmin = currentUser.role.equals("ADMIN", ignoreCase = true)
    val isFemale = currentUser.gender.equals("FEMALE", ignoreCase = true)
    val userLevel = currentUser.effectiveLevel()
    val eligibility = remember(currentUser) {
        currentUser.evaluateLiveEligibility()
    }
    val canStartLiveVideo = eligibility.canGoLiveNow || isAdmin

    var selectedMode by remember { mutableStateOf(if (initialMode == "LIVE") "LIVE" else "PARTY") }
    var partyMediaType by remember { mutableStateOf("VOICE") } // "VIDEO" or "VOICE"
    var selectedPartySeats by remember { mutableIntStateOf(8) }
    var selectedCrownSeats by remember { mutableIntStateOf(4) }
    var selectedLiveSeats by remember { mutableIntStateOf(4) }

    val partyEligibility = remember(currentUser, selectedPartySeats) {
        currentUser.evaluatePartyRoomEligibility(selectedPartySeats)
    }
    val myActiveLiveRoom = remember(activeRooms, currentUser.userId) {
        activeRooms.firstOrNull {
            it.hostId == currentUser.userId && it.status == "LIVE" && it.roomType == "LIVE"
        }
    }
    val myActiveAudioRoom = remember(activeRooms, currentUser.userId) {
        activeRooms.firstOrNull {
            it.hostId == currentUser.userId && it.status == "LIVE" && it.roomType != "LIVE"
        }
    }
    val activeSlotForMode = if (selectedMode == "PARTY") myActiveAudioRoom else myActiveLiveRoom
    val canLaunchSelectedMode = activeSlotForMode == null && if (selectedMode == "PARTY") {
        partyEligibility.isUnlocked
    } else {
        canStartLiveVideo
    }
    var roomTitle by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Chatting") }
    var coverKey by remember { mutableStateOf("party") }
    var pickedCoverUri by remember { mutableStateOf<Uri?>(null) }
    var encodedPickedCover by remember { mutableStateOf("") }
    val hostOriginalCover = currentUser.originalLivePhotoUrl.ifBlank { currentUser.avatarUrl }
    var locationTagEnabled by remember { mutableStateOf(true) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var roomLocked by remember { mutableStateOf(false) }
    var roomPassword by remember { mutableStateOf("") }
    var privateTwoUserOnly by remember { mutableStateOf(true) }
    var showLockDialog by remember { mutableStateOf(false) }
    var roomConfig by remember { mutableStateOf(RoomMoreOptions()) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val coverPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedCoverUri = uri
            encodedPickedCover = persistPickedPhotoForSync(context, uri, "cover")
        }
    }

    val needsCameraPreview = selectedMode == "LIVE" || (selectedMode == "PARTY" && partyMediaType == "VIDEO")
    LaunchedEffect(needsCameraPreview) {
        if (needsCameraPreview && !hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val categories = listOf("Chatting", "Singing", "Dancing", "Make Friends", "Music", "Gaming")
    val rateTargets = listOf("3,000 Coins", "5,000 Coins", "9,000 Coins", "12,000 Coins")

    BackHandler { onBack() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07091A))
    ) {
        // Background: CameraX in Video/Live mode, Cosmic Nebula in Voice Party mode
        if (needsCameraPreview && hasCameraPermission) {
            SetupCameraPreview(
                useFrontCamera = useFrontCamera,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x99080A1D),
                                Color(0x33080A1D),
                                Color(0xCC070818)
                            )
                        )
                    )
            )
        } else {
            CosmicStageBackdrop(modifier = Modifier.fillMaxSize())
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
        ) {
            // Top Bar: Close (X) on left, Camera/Location icons on right
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("setup_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (needsCameraPreview) {
                        if (!hasCameraPermission) {
                            OutlinedButton(
                                onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Icon(Icons.Filled.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Enable Camera", color = Color.White, style = MaterialTheme.typography.labelSmall)
                            }
                        } else {
                            IconButton(
                                onClick = { useFrontCamera = !useFrontCamera },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Filled.Cameraswitch, contentDescription = "Flip camera", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    IconButton(
                        onClick = { locationTagEnabled = !locationTagEnabled },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "Toggle location visibility",
                            tint = if (locationTagEnabled) Color.White else Color.White.copy(alpha = 0.45f),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Surface(
                        color = if (roomLocked) CoralPulse.copy(alpha = 0.85f) else Color(0x881F2344),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .border(
                                1.dp,
                                if (roomLocked) StarGold else Color.White.copy(alpha = 0.25f),
                                RoundedCornerShape(50)
                            )
                            .clickable { showLockDialog = true }
                            .testTag("setup_room_lock_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = if (roomLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                                contentDescription = "Room Lock & Password",
                                tint = if (roomLocked) StarGold else Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (roomLocked) {
                                    if (privateTwoUserOnly) "2-User Lock" else "Locked"
                                } else {
                                    "Lock"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Main Room Setup Card (Cover, Title, Category Chips, Income Goal Bar)
            Surface(
                color = Color(0xCC1E203C),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(9.dp)) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Cover Thumbnail with "Change Cover" overlay
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                .clickable {
                                    coverPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("change_cover_button")
                        ) {
                            if (pickedCoverUri != null) {
                                AsyncImage(
                                    model = pickedCoverUri,
                                    contentDescription = "Room cover",
                                    contentScale = ContentScale.Crop,
                                    alignment = Alignment.TopCenter,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else if (hostOriginalCover.isNotBlank()) {
                                AsyncImage(
                                    model = hostOriginalCover,
                                    contentDescription = "Original Profile Cover",
                                    contentScale = ContentScale.Crop,
                                    alignment = Alignment.TopCenter,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                RoomCoverImage(
                                    coverKey = coverKey,
                                    contentDescription = "Room cover",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .background(Color(0xB3000000))
                                    .padding(vertical = 3.dp)
                            ) {
                                Text(
                                    text = "Change Cover",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    if (roomTitle.isEmpty()) {
                                        Text(
                                            text = "Please enter the content",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White.copy(alpha = 0.65f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = roomTitle,
                                        onValueChange = { roomTitle = it.take(80) },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        cursorBrush = SolidColor(CoralPulse),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("setup_room_title_input")
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Edit title",
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(categories) { category ->
                                    val isSelected = selectedCategory == category
                                    Surface(
                                        color = if (isSelected) Color(0xFF5D5DF8) else Color.Transparent,
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .border(
                                                1.dp,
                                                if (isSelected) Color(0xFF8C8CFF) else Color.White.copy(alpha = 0.35f),
                                                RoundedCornerShape(50)
                                            )
                                            .clickable { selectedCategory = category }
                                    ) {
                                        Text(
                                            text = category,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.10f),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    // Income & Level Goal Strip
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(StarGold, CoralPulse))
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MonetizationOn,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "1,000 Coins",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${currentUser.diamonds} coins earned",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFC8C2E6)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                items(rateTargets) { rate ->
                                    Surface(
                                        color = Color(0xFF2D3158),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.TrendingUp,
                                                contentDescription = null,
                                                tint = StarGold,
                                                modifier = Modifier.size(10.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = rate,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(7.dp))

            // Income Ranking Highlight Banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StarGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF7B2CBF),
                                    Color(0xFF9D4EDD),
                                    Color(0xFF5A189A)
                                )
                            )
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Column {
                        Text(
                            text = "Income Ranking",
                            style = MaterialTheme.typography.titleSmall,
                            color = StarGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "TOP LIVE STAR CREATORS • BONUS REWARDS",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = StarGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Bottom Studio Controls
            if (selectedMode == "PARTY") {
                // Video / Voice Toggle Pill
                Surface(
                    color = Color(0xAA171A36),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf("Video" to "VIDEO", "Voice" to "VOICE").forEach { (label, value) ->
                            val selected = partyMediaType == value
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) Color(0xFF5D5DF8) else Color.Transparent)
                                    .clickable { partyMediaType = value }
                                    .padding(horizontal = 24.dp, vertical = 8.dp)
                                    .testTag(if (value == "VIDEO") "party_video_toggle" else "party_voice_toggle")
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else Color(0xFFB3B7D6),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Dual-Slot Status Strip (1 Live Room + 1 Audio Room max per host)
                Surface(
                    color = Color(0xAA171A36),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                        .testTag("setup_room_slot_summary")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isFemale) {
                                "Women: All Seats & Live Unlocked (No Level Limit)"
                            } else {
                                "Men: Lv.5=50 Seats • Lv.10=100 Seats"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldLive,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Slots: ${if (myActiveLiveRoom != null) "1/1" else "0/1"} Live • ${if (myActiveAudioRoom != null) "1/1" else "0/1"} Audio",
                            style = MaterialTheme.typography.labelSmall,
                            color = StarGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Audio / Party Seat + Crown Layout Picker (4, 6, 8, 10, 15, 20, 30, 50, 100)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("party_seat_preset_row")
                ) {
                    items(AUDIO_ROOM_PRESETS, key = { it.seats }) { preset ->
                        val isSelected = selectedPartySeats == preset.seats
                        SeatLayoutOption(
                            preset = preset,
                            selected = isSelected,
                            userLevel = userLevel,
                            isAdmin = isAdmin,
                            isFemale = isFemale,
                            onClick = {
                                selectedPartySeats = preset.seats
                                selectedCrownSeats = preset.crownSeats
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val guestBelow = (selectedPartySeats - selectedCrownSeats).coerceAtLeast(0)
                val reqLabel = if (isFemale) "Women Free" else "Lv.${partyEligibility.requiredLevel}+"
                Text(
                    text = if (guestBelow > 0) {
                        "Host + $selectedCrownSeats Crown + $guestBelow Guest Seats ($selectedPartySeats Total • $reqLabel)"
                    } else {
                        "Host + $selectedCrownSeats Crown Seats ($selectedPartySeats Seat VIP Audio • $reqLabel)"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (partyEligibility.isUnlocked) StarGold else CoralPulse,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                // Live Mode Quick Options
                Surface(
                    color = Color(0xAA171A36),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(4.dp)
                    ) {
                        listOf(2 to "Solo + 2", 4 to "4 Callers", 6 to "6 Callers").forEach { (count, label) ->
                            val selected = selectedLiveSeats == count
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) CoralPulse else Color.Transparent)
                                    .clickable { selectedLiveSeats = count }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Real-time CameraX Video Live Stream • Flip, Flash, Viewers & Chat",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanGlow,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (activeSlotForMode != null) {
                Surface(
                    color = Color(0xDD1C234A),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .border(1.dp, CyanGlow.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .testTag("setup_active_slot_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (selectedMode == "PARTY") "1 Active Audio Room Running" else "1 Active Live Room Running",
                                style = MaterialTheme.typography.labelMedium,
                                color = StarGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${activeSlotForMode.title} (${activeSlotForMode.maxGuestSeats} Seats)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(
                                onClick = { onOpenExistingRoom(activeSlotForMode.id) },
                                modifier = Modifier.testTag("setup_enter_existing_room")
                            ) {
                                Text("Enter", color = CyanGlow, fontWeight = FontWeight.Bold)
                            }
                            TextButton(
                                onClick = { onEndExistingRoom(activeSlotForMode.id) },
                                modifier = Modifier.testTag("setup_close_existing_room")
                            ) {
                                Text("Close", color = CoralPulse, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else if (selectedMode == "PARTY" && !partyEligibility.isUnlocked) {
                Surface(
                    color = Color(0xDD2E1437),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .border(1.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .testTag("setup_party_level_lock_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = StarGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${partyEligibility.blockReason} Switch to 4–30 seats (Lv.1+ open to all) or level up!",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }
            } else if (selectedMode == "LIVE" && !canStartLiveVideo) {
                Surface(
                    color = Color(0xDD2E1437),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .border(1.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .clickable { onOpenHostVerification() }
                        .testTag("setup_lock_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = StarGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = eligibility.blockReason(),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Verify",
                            style = MaterialTheme.typography.labelMedium,
                            color = StarGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Primary Action Row: "Start Video Live" / "Hold Party" + "..." Menu Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Button(
                    onClick = {
                        if (activeSlotForMode != null) {
                            onShowMessage(
                                if (selectedMode == "PARTY") {
                                    "Only 1 Audio Room can run at a time. Entering or close your active room first."
                                } else {
                                    "Only 1 Live Room can run at a time. Close or enter your active Live Room first."
                                }
                            )
                            onOpenExistingRoom(activeSlotForMode.id)
                            return@Button
                        }
                        if (selectedMode == "PARTY" && !partyEligibility.isUnlocked) {
                            onShowMessage(partyEligibility.blockReason)
                            return@Button
                        }
                        if (selectedMode == "LIVE" && !canStartLiveVideo) {
                            onOpenHostVerification()
                            return@Button
                        }
                        val finalTitle = roomTitle.trim().ifBlank {
                            if (selectedMode == "PARTY") {
                                "$selectedCategory $selectedPartySeats-Seat Audio Room"
                            } else {
                                "$selectedCategory Live Stream"
                            }
                        }
                        val roomType = when {
                            selectedMode == "LIVE" -> "LIVE"
                            partyMediaType == "VIDEO" -> "PARTY_VIDEO"
                            else -> "PARTY_VOICE"
                        }
                        val seats = if (selectedMode == "PARTY") selectedPartySeats else selectedLiveSeats
                        val crowns = if (selectedMode == "PARTY") selectedCrownSeats else defaultCrownSeatsForTotal(selectedLiveSeats)
                        if (roomLocked && roomPassword.trim().isEmpty()) {
                            showLockDialog = true
                            return@Button
                        }
                        val finalCoverPhoto = encodedPickedCover.ifBlank { hostOriginalCover }
                        onLaunchRoom(
                            finalTitle,
                            selectedCategory,
                            coverKey,
                            finalCoverPhoto,
                            seats,
                            roomType,
                            crowns,
                            roomLocked,
                            roomPassword.trim(),
                            privateTwoUserOnly,
                            roomConfig
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            activeSlotForMode != null -> Color(0xFF1E3A5F)
                            !canLaunchSelectedMode -> Color(0xFF59326B)
                            selectedMode == "PARTY" -> Color(0xFF5D5DF8)
                            else -> CoralPulse
                        },
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("launch_live_or_party_button")
                ) {
                    if (activeSlotForMode == null && !canLaunchSelectedMode) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = StarGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    } else if (selectedMode == "LIVE" && activeSlotForMode == null) {
                        Icon(
                            imageVector = Icons.Filled.Videocam,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = when {
                            activeSlotForMode != null && selectedMode == "PARTY" -> "1 Audio Active • Open Room"
                            activeSlotForMode != null -> "1 Live Active • Open Room"
                            selectedMode == "PARTY" && !partyEligibility.isUnlocked ->
                                "Locked Until Lv.${partyEligibility.requiredLevel} (${partyEligibility.effectiveLevel}/${partyEligibility.requiredLevel})"
                            selectedMode == "LIVE" && !canStartLiveVideo && eligibility.isFullyVerified && !eligibility.isLevelUnlocked ->
                                "Video Locked Until Lv. 5 (${eligibility.effectiveLevel}/5)"
                            selectedMode == "LIVE" && !canStartLiveVideo -> "Complete Host Verification"
                            selectedMode == "PARTY" -> "Hold Party ($selectedPartySeats • $selectedCrownSeats Crown)"
                            else -> "Start Video Live"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    color = Color(0xAA23274A),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(40.dp)
                        .border(1.dp, if (roomLocked) StarGold else Color.White.copy(alpha = 0.16f), CircleShape)
                        .clip(CircleShape)
                        .clickable { showMoreSheet = true }
                        .testTag("setup_more_options_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.MoreHoriz,
                            contentDescription = "More room options",
                            tint = if (roomLocked) StarGold else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Mode Switcher: Live | Party
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                ModeTabItem(
                    label = "Live",
                    selected = selectedMode == "LIVE",
                    testTag = "mode_tab_live",
                    onClick = { selectedMode = "LIVE" }
                )
                Spacer(modifier = Modifier.width(28.dp))
                ModeTabItem(
                    label = "Audio Room",
                    selected = selectedMode == "PARTY",
                    testTag = "mode_tab_party",
                    onClick = { selectedMode = "PARTY" }
                )
            }
        }
    }

    if (showMoreSheet) {
        RoomMoreOptionsSheet(
            options = roomConfig,
            roomLocked = roomLocked,
            roomPassword = roomPassword,
            privateTwoUserOnly = privateTwoUserOnly,
            isHost = true,
            showThemeSelector = true,
            coverKey = coverKey,
            onSelectCoverKey = { coverKey = it },
            onOptionsChanged = { updated, _ ->
                roomConfig = updated
            },
            onOpenKeyRoomLock = { showLockDialog = true },
            onDismiss = { showMoreSheet = false }
        )
    }

    if (showLockDialog) {
        KeyRoomPasswordDialog(
            initialLocked = roomLocked,
            initialPassword = roomPassword,
            initialTwoUserOnly = privateTwoUserOnly,
            onDismiss = { showLockDialog = false },
            onSave = { locked, password, twoUserOnly, _ ->
                roomLocked = locked
                roomPassword = password
                privateTwoUserOnly = twoUserOnly
                showLockDialog = false
            }
        )
    }
}

@Composable
private fun SeatLayoutOption(
    preset: AudioRoomPreset,
    selected: Boolean,
    userLevel: Long = 1L,
    isAdmin: Boolean = false,
    isFemale: Boolean = false,
    onClick: () -> Unit
) {
    val isUnlocked = isFemale || isAdmin || userLevel >= preset.minLevel
    val cellColor = if (selected) Color.White else Color.White.copy(alpha = if (isUnlocked) 0.35f else 0.18f)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Color(0x555D5DF8) else Color(0x33141833))
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = when {
                    selected && !isUnlocked -> CoralPulse
                    selected -> StarGold
                    preset.minLevel > 1L && isUnlocked -> EmeraldLive.copy(alpha = 0.55f)
                    else -> Color.White.copy(alpha = 0.12f)
                },
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("seat_preset_${preset.seats}")
    ) {
        Canvas(modifier = Modifier.size(40.dp)) {
            val cols = preset.gridCols.coerceAtMost(5)
            val rows = preset.gridRows.coerceAtMost(4)
            val gap = (3.dp).toPx()
            val cellW = (size.width - gap * (cols - 1)) / cols
            val cellH = (size.height - gap * (rows - 1)) / rows
            val corner = (2.dp.toPx()).coerceAtMost(cellW * 0.25f)
            var drawn = 0
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val left = c * (cellW + gap)
                    val top = r * (cellH + gap)
                    val isCrownCell = drawn < preset.crownSeats
                    drawRoundRect(
                        color = if (isCrownCell) StarGold else cellColor,
                        topLeft = Offset(left, top),
                        size = Size(cellW, cellH),
                        cornerRadius = CornerRadius(corner, corner)
                    )
                    drawn++
                }
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = preset.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Color.White else Color(0xFFA9AED0),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
        Text(
            text = when {
                isFemale -> "Women Open"
                preset.minLevel > 1L -> if (isUnlocked) "Lv.${preset.minLevel}+ Open" else "Lock Lv.${preset.minLevel}"
                else -> preset.crownLabel
            },
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            color = when {
                isFemale -> EmeraldLive
                preset.minLevel > 1L && !isUnlocked -> CoralPulse
                preset.minLevel > 1L -> EmeraldLive
                else -> StarGold
            },
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ModeTabItem(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            color = if (selected) Color.White else Color(0xFF9EA4C8),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(if (selected) Color.White else Color.Transparent)
        )
    }
}

@Composable
private fun CosmicStageBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(
                    Color(0xFF0A0F2C),
                    Color(0xFF131A44),
                    Color(0xFF07091A)
                )
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x553B4CCA),
                    Color(0x221E235C),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.78f, size.height * 0.56f),
                radius = size.width * 0.55f
            ),
            center = Offset(size.width * 0.78f, size.height * 0.56f),
            radius = size.width * 0.55f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x337B2CBF),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.15f, size.height * 0.35f),
                radius = size.width * 0.45f
            ),
            center = Offset(size.width * 0.15f, size.height * 0.35f),
            radius = size.width * 0.45f
        )
    }
}

@Composable
private fun SetupCameraPreview(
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
                // Gracefully degrade to dark backdrop if camera is unavailable
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            providerRef?.unbindAll()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
