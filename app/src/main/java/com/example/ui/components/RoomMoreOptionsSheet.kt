package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RoomMoreOptions
import com.example.data.model.generateAutoRoomPassword
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomMoreOptionsSheet(
    options: RoomMoreOptions,
    roomLocked: Boolean,
    roomPassword: String,
    privateTwoUserOnly: Boolean,
    isHost: Boolean = true,
    showThemeSelector: Boolean = false,
    coverKey: String = "party",
    onSelectCoverKey: (String) -> Unit = {},
    onOptionsChanged: (RoomMoreOptions, notice: String?) -> Unit,
    onOpenKeyRoomLock: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var helpTooltipText by remember { mutableStateOf<String?>(null) }
    var showAssistantDialog by remember { mutableStateOf(false) }
    var showLiveEventDialog by remember { mutableStateOf(false) }
    var showQualityDialog by remember { mutableStateOf(false) }
    var showIntroDialog by remember { mutableStateOf(false) }
    var showSpeechDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF18181D),
        contentColor = Color.White,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .heightIn(max = 355.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .testTag("more_options_sheet")
        ) {
            Text(
                text = "More",
                style = MaterialTheme.typography.titleMedium,
                fontSize = 14.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 1.dp, bottom = 6.dp)
            )

            AnimatedVisibility(visible = helpTooltipText != null) {
                Surface(
                    color = Color(0xFF2C2D4A),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .border(1.dp, Color(0xFF5D62FF).copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = helpTooltipText.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE5E7FF),
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { helpTooltipText = null }) {
                            Text("OK", color = CyanGlow, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Surface(
                color = Color(0xFF232329),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // 1. Allow audience to send gifts (?) [Switch]
                    MoreToggleRow(
                        title = "Allow audience to send gifts",
                        checked = options.allowAudienceGifts,
                        enabled = isHost,
                        testTag = "more_allow_gifts_switch",
                        onHelpClick = {
                            helpTooltipText = "When enabled, audience members can send gifts and play Lucky Play in your room."
                        },
                        onCheckedChange = { checked ->
                            onOptionsChanged(
                                options.copy(allowAudienceGifts = checked),
                                if (checked) "Audience gifting enabled" else "Audience gifting paused"
                            )
                        }
                    )

                    // 2. Invisible Spectators (?) [Switch]
                    MoreToggleRow(
                        title = "Invisible Spectators",
                        checked = options.invisibleSpectators,
                        enabled = isHost,
                        testTag = "more_invisible_spectators_switch",
                        onHelpClick = {
                            helpTooltipText = "Hide silent room-entry announcements so spectators can watch quietly."
                        },
                        onCheckedChange = { checked ->
                            onOptionsChanged(
                                options.copy(invisibleSpectators = checked),
                                if (checked) "Invisible Spectators mode ON" else "Invisible Spectators mode OFF"
                            )
                        }
                    )

                    // 3. Momi Speaks in Public Chat (?) [Switch]
                    MoreToggleRow(
                        title = "Momi Speaks in Public Chat",
                        checked = options.momiSpeaksInPublicChat,
                        enabled = isHost,
                        testTag = "more_momi_speaks_switch",
                        onHelpClick = {
                            helpTooltipText = "Allow Momi Assistant to welcome guests and post room highlights in public chat."
                        },
                        onCheckedChange = { checked ->
                            onOptionsChanged(
                                options.copy(momiSpeaksInPublicChat = checked),
                                if (checked) "Momi Public Chat ON" else "Momi Public Chat OFF"
                            )
                        }
                    )

                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.06f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    // 4. Live Assistant >
                    MoreNavigationRow(
                        title = "Live Assistant",
                        valueText = options.liveAssistantName,
                        testTag = "more_live_assistant_row",
                        onClick = { showAssistantDialog = true }
                    )

                    // 5. LIVE Event >
                    MoreNavigationRow(
                        title = "LIVE Event",
                        valueText = options.liveEventTitle.ifBlank { "None" },
                        testTag = "more_live_event_row",
                        onClick = { showLiveEventDialog = true }
                    )

                    // 6. Key room > (Auto Password Lock)
                    MoreNavigationRow(
                        title = "Key room",
                        valueText = if (roomLocked && roomPassword.isNotBlank()) {
                            if (privateTwoUserOnly) "2-User • $roomPassword" else "PW: $roomPassword"
                        } else {
                            if (isHost) "Auto PW" else if (roomLocked) "Locked" else "Open"
                        },
                        highlightValue = roomLocked,
                        testTag = "more_key_room_row",
                        onClick = {
                            if (isHost) {
                                onDismiss()
                                onOpenKeyRoomLock()
                            } else {
                                helpTooltipText = if (roomLocked) {
                                    "This room is Key Room protected by the host."
                                } else {
                                    "Key Room lock can be configured by the room host."
                                }
                            }
                        }
                    )

                    // 7. Live stream quality >
                    MoreNavigationRow(
                        title = "Live stream quality",
                        valueText = options.streamQuality,
                        testTag = "more_stream_quality_row",
                        onClick = { showQualityDialog = true }
                    )

                    // 8. Live Stream Introduction >
                    MoreNavigationRow(
                        title = "Live Stream Introduction",
                        valueText = options.streamIntroduction.ifBlank { "Set welcome text" },
                        testTag = "more_stream_intro_row",
                        onClick = { showIntroDialog = true }
                    )

                    // 9. Speech Settings >
                    MoreNavigationRow(
                        title = "Speech Settings",
                        valueText = options.speechFilterMode,
                        testTag = "more_speech_settings_row",
                        onClick = { showSpeechDialog = true }
                    )
                }
            }

            if (showThemeSelector) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Room Stage Theme",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFC5C6D8),
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("party" to "Club Lounge", "music" to "Studio", "stage" to "Concert").forEach { (key, label) ->
                        val active = coverKey == key
                        Button(
                            onClick = { onSelectCoverKey(key) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) Color(0xFF5D62FF) else Color(0xFF282832),
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(30.dp)
                        ) {
                            Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }

    if (showAssistantDialog) {
        var draftAssistant by remember(showAssistantDialog) { mutableStateOf(options.liveAssistantName) }
        val presets = listOf("Star Assistant", "Momi Helper", "VIP Greeter", "PK Referee Bot")
        ModalBottomSheet(
            onDismissRequest = { showAssistantDialog = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color(0xFF1F1E28),
            contentColor = Color.White,
            dragHandle = null
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .heightIn(max = 345.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("Live Assistant", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    text = "Choose or customize the active room assistant persona.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFBDBED0)
                )
                presets.forEach { preset ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = isHost) { draftAssistant = preset }
                            .padding(vertical = 1.dp)
                    ) {
                        RadioButton(
                            selected = draftAssistant == preset,
                            onClick = { if (isHost) draftAssistant = preset },
                            colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF5D62FF)),
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(preset, style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }
                OutlinedTextField(
                    value = draftAssistant,
                    onValueChange = { if (isHost) draftAssistant = it.take(60) },
                    enabled = isHost,
                    label = { Text("Assistant Display Name") },
                    singleLine = true,
                    colors = darkFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(
                        onClick = { showAssistantDialog = false },
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                    ) {
                        Text("Cancel", color = Color(0xFFBDBED0), style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = {
                            if (isHost) {
                                val clean = draftAssistant.trim().ifBlank { "Star Assistant" }
                                onOptionsChanged(options.copy(liveAssistantName = clean), "Live Assistant: $clean")
                            }
                            showAssistantDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5D62FF)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                    ) {
                        Text(if (isHost) "Save" else "Close", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    if (showLiveEventDialog) {
        var draftEvent by remember(showLiveEventDialog) { mutableStateOf(options.liveEventTitle) }
        val presets = listOf("", "Lucky Gift Hour", "PK Champion Clash", "VIP Talent Showcase", "Weekend Music Party")
        ModalBottomSheet(
            onDismissRequest = { showLiveEventDialog = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color(0xFF1F1E28),
            contentColor = Color.White,
            dragHandle = null
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .heightIn(max = 350.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("LIVE Event", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    text = "Tag your room with a featured LIVE Event banner.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFBDBED0)
                )
                presets.forEach { preset ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = isHost) { draftEvent = preset }
                            .padding(vertical = 1.dp)
                    ) {
                        RadioButton(
                            selected = draftEvent == preset,
                            onClick = { if (isHost) draftEvent = preset },
                            colors = RadioButtonDefaults.colors(selectedColor = StarGold),
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (preset.isBlank()) "No Event" else preset, style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }
                OutlinedTextField(
                    value = draftEvent,
                    onValueChange = { if (isHost) draftEvent = it.take(80) },
                    enabled = isHost,
                    label = { Text("Custom LIVE Event Title") },
                    singleLine = true,
                    colors = darkFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(
                        onClick = { showLiveEventDialog = false },
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                    ) {
                        Text("Cancel", color = Color(0xFFBDBED0), style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = {
                            if (isHost) {
                                val clean = draftEvent.trim()
                                onOptionsChanged(
                                    options.copy(liveEventTitle = clean),
                                    if (clean.isBlank()) "LIVE Event cleared" else "LIVE Event: $clean"
                                )
                            }
                            showLiveEventDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5D62FF)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                    ) {
                        Text(if (isHost) "Save" else "Close", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    if (showQualityDialog) {
        var draftQuality by remember(showQualityDialog) { mutableStateOf(options.streamQuality) }
        val qualities = listOf(
            "Auto Adaptive" to "Adjusts bitrate automatically on weak networks",
            "Full HD 1080p" to "Crisp studio clarity for high-speed Wi-Fi",
            "HD 720p" to "Balanced quality and low latency (Recommended)",
            "Smooth 480p" to "Data-saver mode for uninterrupted audio & video"
        )
        ModalBottomSheet(
            onDismissRequest = { showQualityDialog = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color(0xFF1F1E28),
            contentColor = Color.White,
            dragHandle = null
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .heightIn(max = 335.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("Live stream quality", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                qualities.forEach { (label, subtitle) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { draftQuality = label }
                            .padding(vertical = 2.dp)
                    ) {
                        RadioButton(
                            selected = draftQuality == label,
                            onClick = { draftQuality = label },
                            colors = RadioButtonDefaults.colors(selectedColor = CyanGlow),
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(label, style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFFBDBED0))
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(
                        onClick = { showQualityDialog = false },
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                    ) {
                        Text("Cancel", color = Color(0xFFBDBED0), style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = {
                            onOptionsChanged(options.copy(streamQuality = draftQuality), "Stream quality: $draftQuality")
                            showQualityDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5D62FF)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                    ) {
                        Text("Apply", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    if (showIntroDialog) {
        var draftIntro by remember(showIntroDialog) { mutableStateOf(options.streamIntroduction) }
        ModalBottomSheet(
            onDismissRequest = { showIntroDialog = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color(0xFF1F1E28),
            contentColor = Color.White,
            dragHandle = null
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .heightIn(max = 315.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("Live Stream Introduction", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    text = "Shown in the room welcome introduction card for entering guests.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFBDBED0)
                )
                OutlinedTextField(
                    value = draftIntro,
                    onValueChange = { if (isHost) draftIntro = it.take(240) },
                    enabled = isHost,
                    label = { Text("Introduction Message") },
                    placeholder = { Text("Welcome! Say hi, claim a crown seat, or play Lucky Gift!") },
                    minLines = 2,
                    maxLines = 3,
                    colors = darkFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(
                        onClick = { showIntroDialog = false },
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                    ) {
                        Text("Cancel", color = Color(0xFFBDBED0), style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = {
                            if (isHost) {
                                onOptionsChanged(
                                    options.copy(streamIntroduction = draftIntro.trim()),
                                    "Live Stream Introduction updated"
                                )
                            }
                            showIntroDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5D62FF)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                    ) {
                        Text(if (isHost) "Save" else "Close", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    if (showSpeechDialog) {
        var draftMode by remember(showSpeechDialog) { mutableStateOf(options.speechFilterMode) }
        var draftNoise by remember(showSpeechDialog) { mutableStateOf(options.noiseSuppression) }
        var draftAutoGreet by remember(showSpeechDialog) { mutableStateOf(options.autoGreetingSpeech) }
        val modes = listOf("Natural", "Studio Warm", "Concert Reverb", "KTV Bright")
        ModalBottomSheet(
            onDismissRequest = { showSpeechDialog = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color(0xFF1F1E28),
            contentColor = Color.White,
            dragHandle = null
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .heightIn(max = 350.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("Speech Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Voice Profile", style = MaterialTheme.typography.labelMedium, color = StarGold)
                modes.forEach { mode ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { draftMode = mode }
                    ) {
                        RadioButton(
                            selected = draftMode == mode,
                            onClick = { draftMode = mode },
                            colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF5D62FF)),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(mode, style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("AI Noise Suppression", style = MaterialTheme.typography.bodySmall, color = Color.White, modifier = Modifier.weight(1f))
                    Switch(
                        checked = draftNoise,
                        onCheckedChange = { draftNoise = it },
                        colors = moreSwitchColors()
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Auto Greeting Voice Cue", style = MaterialTheme.typography.bodySmall, color = Color.White, modifier = Modifier.weight(1f))
                    Switch(
                        checked = draftAutoGreet,
                        onCheckedChange = { draftAutoGreet = it },
                        colors = moreSwitchColors()
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(
                        onClick = { showSpeechDialog = false },
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                    ) {
                        Text("Cancel", color = Color(0xFFBDBED0), style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = {
                            onOptionsChanged(
                                options.copy(
                                    speechFilterMode = draftMode,
                                    noiseSuppression = draftNoise,
                                    autoGreetingSpeech = draftAutoGreet
                                ),
                                "Speech Settings: $draftMode"
                            )
                            showSpeechDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5D62FF)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                    ) {
                        Text("Save", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeyRoomPasswordDialog(
    initialLocked: Boolean,
    initialPassword: String,
    initialTwoUserOnly: Boolean,
    unlockedUsersCount: Int = 0,
    onDismiss: () -> Unit,
    onSave: (locked: Boolean, password: String, privateTwoUserOnly: Boolean, resetUnlockedUsers: Boolean) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var draftLocked by remember { mutableStateOf(true) }
    var draftPassword by remember {
        mutableStateOf(initialPassword.trim().ifBlank { generateAutoRoomPassword() })
    }
    var draftTwoUser by remember {
        mutableStateOf(if (initialLocked) initialTwoUserOnly else true)
    }
    var resetUnlocked by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var copiedBanner by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFF1B1926),
        contentColor = Color.White,
        dragHandle = null
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .heightIn(max = 355.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(StarGold.copy(alpha = 0.2f))
                ) {
                    Icon(Icons.Filled.Key, contentDescription = null, tint = StarGold, modifier = Modifier.size(15.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Key Room • Auto Password", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    Text(
                        text = "Applies to Live & Audio Rooms",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanGlow
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Lock Room with Password", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = Color.White)
                    Text(
                        text = "Guests must enter this key to unlock room",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFBDBED0)
                    )
                }
                Switch(
                    checked = draftLocked,
                    onCheckedChange = { checked ->
                        draftLocked = checked
                        if (checked && draftPassword.isBlank()) {
                            draftPassword = generateAutoRoomPassword()
                        }
                        copiedBanner = false
                    },
                    colors = moreSwitchColors(),
                    modifier = Modifier.testTag("room_lock_enable_switch")
                )
            }

            if (draftLocked) {
                Surface(
                    color = Color(0xFF28243E),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StarGold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AUTO-GENERATED KEY",
                                style = MaterialTheme.typography.labelSmall,
                                color = StarGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            )
                            Text(
                                text = draftPassword,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 2.sp
                            )
                            if (copiedBanner) {
                                Text(
                                    text = "Password copied to clipboard",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldLive,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(draftPassword))
                                    copiedBanner = true
                                },
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("copy_auto_password_button")
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy password", tint = CyanGlow, modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = {
                                    draftPassword = generateAutoRoomPassword()
                                    passwordError = null
                                    copiedBanner = false
                                },
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("regenerate_auto_password_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Generate new password", tint = StarGold, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = draftPassword,
                    onValueChange = {
                        draftPassword = it.take(32)
                        passwordError = null
                        copiedBanner = false
                    },
                    label = { Text("Room Password (Editable)") },
                    placeholder = { Text("Auto-generated or custom key") },
                    isError = passwordError != null,
                    supportingText = passwordError?.let { msg -> { Text(msg) } },
                    trailingIcon = {
                        TextButton(
                            onClick = {
                                draftPassword = generateAutoRoomPassword()
                                passwordError = null
                                copiedBanner = false
                            },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = StarGold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Auto", color = StarGold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                        }
                    },
                    singleLine = true,
                    colors = darkFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("room_lock_password_input")
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("2-User Private Limit (Host + 1)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = Color.White)
                        Text(
                            text = "Only Host + 1 user with password can enter",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFBDBED0)
                        )
                    }
                    Switch(
                        checked = draftTwoUser,
                        onCheckedChange = { draftTwoUser = it },
                        colors = moreSwitchColors(),
                        modifier = Modifier.testTag("room_lock_two_user_switch")
                    )
                }

                if (unlockedUsersCount > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Reset Unlocked Users ($unlockedUsersCount)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = Color.White)
                            Text(
                                text = "Require new password for previous guests",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFBDBED0)
                            )
                        }
                        Switch(
                            checked = resetUnlocked,
                            onCheckedChange = { resetUnlocked = it },
                            colors = moreSwitchColors()
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (initialLocked) {
                    OutlinedButton(
                        onClick = { onSave(false, "", false, true) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                    ) {
                        Text("Unlock Room", color = CoralPulse, style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                    ) {
                        Text("Cancel", color = Color(0xFFBDBED0), style = MaterialTheme.typography.labelMedium)
                    }
                }

                Button(
                    onClick = {
                        val clean = draftPassword.trim()
                        if (draftLocked && clean.isEmpty()) {
                            passwordError = "Enter or generate a room password"
                            return@Button
                        }
                        onSave(
                            draftLocked,
                            if (draftLocked) clean else "",
                            draftLocked && draftTwoUser,
                            resetUnlocked
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5D62FF)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(34.dp)
                        .testTag("save_room_lock_button")
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (draftLocked) "Save Key Room" else "Keep Open", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun MoreToggleRow(
    title: String,
    checked: Boolean,
    enabled: Boolean,
    testTag: String,
    onHelpClick: () -> Unit,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 12.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Icon(
                imageVector = Icons.Filled.HelpOutline,
                contentDescription = "$title info",
                tint = Color(0xFF9C9DA8),
                modifier = Modifier
                    .size(14.dp)
                    .clickable(onClick = onHelpClick)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = moreSwitchColors(),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun MoreNavigationRow(
    title: String,
    valueText: String,
    highlightValue: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 12.sp,
            color = Color.White,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (valueText.isNotBlank()) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (highlightValue) StarGold else Color(0xFF9E9FA9),
                    fontWeight = if (highlightValue) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = title,
                tint = Color(0xFF9E9FA9),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun moreSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = Color.White,
    checkedTrackColor = Color(0xFF5D62FF),
    uncheckedThumbColor = Color.White,
    uncheckedTrackColor = Color(0xFF4B4B57),
    uncheckedBorderColor = Color.Transparent
)

@Composable
private fun darkFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = Color(0xFF5D62FF),
    unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
    focusedLabelColor = Color(0xFFB5B8FF),
    unfocusedLabelColor = Color(0xFF9E9FA9)
)
