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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LiveAudioCall
import com.example.data.model.LiveRoom
import com.example.data.model.UserProfile
import com.example.ui.components.UserAvatar
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold

@Composable
fun IncomingCallFloatingBanner(
    ringingCalls: List<LiveAudioCall>,
    onAttendCall: (LiveAudioCall) -> Unit,
    onCutCall: (String) -> Unit,
    onOpenCallManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    val first = ringingCalls.firstOrNull()
    AnimatedVisibility(visible = first != null, modifier = modifier) {
        if (first != null) {
            val pulseTransition = rememberInfiniteTransition(label = "ring_pulse")
            val pulseAlpha by pulseTransition.animateFloat(
                initialValue = 1f,
                targetValue = 0.55f,
                animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
                label = "ring_alpha"
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xEE18102E),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, EmeraldLive.copy(alpha = pulseAlpha), RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenCallManager)
                    .testTag("incoming_call_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(EmeraldLive.copy(alpha = 0.2f))
                                .border(1.dp, EmeraldLive, CircleShape)
                        ) {
                            UserAvatar(first.callerAvatarUrl, first.callerName, size = 26.dp, online = true)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.PhoneInTalk,
                                    contentDescription = null,
                                    tint = EmeraldLive,
                                    modifier = Modifier
                                        .size(11.dp)
                                        .alpha(pulseAlpha)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = if (ringingCalls.size > 1) {
                                        "${first.callerName} +${ringingCalls.size - 1} Calling"
                                    } else {
                                        "${first.callerName} Calling..."
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = if (first.requestedSeatIndex >= 0L) {
                                    "Requesting Seat #${first.requestedSeatIndex + 1} • Approve or Reject"
                                } else {
                                    "Requesting to enter & talk • Approve or Reject"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanGlow,
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            color = Color(0xFFD92647),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onCutCall(first.callerId) }
                                .testTag("banner_cut_call_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Filled.CallEnd, contentDescription = "Reject Request", tint = Color.White, modifier = Modifier.size(11.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("Reject", style = MaterialTheme.typography.labelSmall, fontSize = 9.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        Surface(
                            color = EmeraldLive,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onAttendCall(first) }
                                .testTag("banner_attend_call_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = "Approve Request", tint = Color.White, modifier = Modifier.size(11.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("Approve", style = MaterialTheme.typography.labelSmall, fontSize = 9.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveAudioConferenceStrip(
    room: LiveRoom,
    audioCalls: List<LiveAudioCall>,
    currentUser: UserProfile,
    isHost: Boolean,
    hostMicMuted: Boolean,
    localMicLevel: Float,
    onToggleHostMic: () -> Unit,
    onSetCallOnAir: (String, Boolean) -> Unit,
    onToggleCallerMic: (String, Boolean) -> Unit,
    onCutCall: (String) -> Unit,
    onOpenCallManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeCalls = audioCalls.filter { it.callStatus == "ON_AIR" || it.callStatus == "HOLD" }
    val onAirCount = activeCalls.count { it.callStatus == "ON_AIR" }
    val ringingCount = audioCalls.count { it.callStatus == "RINGING" }

    AnimatedVisibility(visible = activeCalls.isNotEmpty(), modifier = modifier) {
        Surface(
            color = Color(0xBB140C28),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyanGlow.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                .testTag("live_audio_conference_strip")
        ) {
            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Live Audio Call • $onAirCount On Air (${activeCalls.size})",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.5.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (isHost) {
                        Surface(
                            color = ElectricViolet.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onOpenCallManager)
                        ) {
                            Text(
                                text = if (ringingCount > 0) "Manage (+$ringingCount)" else "Manage",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanGlow,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Host audio card
                    item(key = "host_call_card") {
                        val isLocalHost = room.hostId == currentUser.userId
                        val effectiveMuted = if (isLocalHost) hostMicMuted else room.hostMicMuted
                        val waveGlow = if (!effectiveMuted) (0.4f + localMicLevel * 0.6f).coerceIn(0.4f, 1f) else 0f
                        Surface(
                            color = Color(0xCC221542),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .width(76.dp)
                                .border(
                                    1.dp,
                                    if (!effectiveMuted) StarGold.copy(alpha = waveGlow) else Color.White.copy(alpha = 0.2f),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable(enabled = isLocalHost, onClick = onToggleHostMic)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp)
                            ) {
                                Box {
                                    UserAvatar(room.hostAvatarUrl, room.hostName, size = 25.dp, online = true)
                                    Icon(
                                        imageVector = if (effectiveMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                        contentDescription = "Host Mic",
                                        tint = if (effectiveMuted) CoralPulse else EmeraldLive,
                                        modifier = Modifier
                                            .size(11.dp)
                                            .align(Alignment.BottomEnd)
                                            .clip(CircleShape)
                                            .background(Color.Black)
                                            .padding(1.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = room.hostName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (effectiveMuted) "HOST • MUTED" else "HOST • LIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StarGold,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Multi-user connected callers (1, 2, 3, 4... unlimited!)
                    itemsIndexed(activeCalls, key = { _, call -> call.callerId }) { index, call ->
                        val isOnAir = call.callStatus == "ON_AIR"
                        val canControl = isHost
                        val borderColor = when {
                            isOnAir && !call.micMuted -> EmeraldLive
                            isOnAir -> StarGold
                            else -> Color(0xFFFFA726)
                        }
                        Surface(
                            color = Color(0xCC1B1235),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .width(92.dp)
                                .border(1.dp, borderColor.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                                .testTag("audio_caller_card_${call.callerId}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "#${index + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanGlow,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Surface(
                                        color = if (isOnAir) EmeraldLive.copy(alpha = 0.25f) else Color(0x44FFA726),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = if (isOnAir) "ON AIR" else "HOLD",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isOnAir) EmeraldLive else Color(0xFFFFCC80),
                                            fontSize = 7.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Box {
                                    UserAvatar(call.callerAvatarUrl, call.callerName, size = 24.dp, online = true)
                                    Icon(
                                        imageVector = if (call.micMuted || !isOnAir) Icons.Filled.MicOff else Icons.Filled.Mic,
                                        contentDescription = "Caller mic",
                                        tint = if (call.micMuted || !isOnAir) CoralPulse else EmeraldLive,
                                        modifier = Modifier
                                            .size(11.dp)
                                            .align(Alignment.BottomEnd)
                                            .clip(CircleShape)
                                            .background(Color.Black)
                                            .padding(1.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = call.callerName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (canControl) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (isHost) {
                                            Surface(
                                                color = if (isOnAir) Color(0x55FFA726) else EmeraldLive,
                                                shape = RoundedCornerShape(50),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .clickable { onSetCallOnAir(call.callerId, !isOnAir) }
                                            ) {
                                                Text(
                                                    text = if (isOnAir) "Off" else "On",
                                                    color = Color.White,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            color = Color.White.copy(alpha = 0.14f),
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .size(17.dp)
                                                .clip(CircleShape)
                                                .clickable { onToggleCallerMic(call.callerId, !call.micMuted) }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (call.micMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                                    contentDescription = "Toggle Mic",
                                                    tint = if (call.micMuted) CoralPulse else Color.White,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            color = Color(0xFFD92647),
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .size(17.dp)
                                                .clip(CircleShape)
                                                .clickable { onCutCall(call.callerId) }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.CallEnd,
                                                    contentDescription = "Cut Call",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(9.5.dp)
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
        }
    }
}

@Composable
fun ViewerAudioCallBar(
    myCall: LiveAudioCall?,
    onAirCount: Int,
    speakerEnabled: Boolean,
    onRequestCall: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onHangUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = myCall?.callStatus ?: "ENDED"
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
    ) {
        when (status) {
            "RINGING" -> {
                Surface(
                    color = Color(0xCC5A3500),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, StarGold, RoundedCornerShape(50))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.5.dp)
                    ) {
                        Icon(Icons.Filled.PhoneInTalk, contentDescription = null, tint = StarGold, modifier = Modifier.size(11.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Waiting Host...", style = MaterialTheme.typography.labelSmall, fontSize = 9.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Button(
                    onClick = onHangUp,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD92647)),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier
                        .height(26.dp)
                        .testTag("viewer_cancel_call_button")
                ) {
                    Icon(Icons.Filled.CallEnd, contentDescription = null, modifier = Modifier.size(11.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Cancel", style = MaterialTheme.typography.labelSmall, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                }
            }
            "ON_AIR", "HOLD" -> {
                val isOnAir = status == "ON_AIR"
                val muted = myCall?.micMuted == true
                Surface(
                    color = if (isOnAir) EmeraldLive.copy(alpha = 0.25f) else Color(0xAA4D3000),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, if (isOnAir) EmeraldLive else StarGold, RoundedCornerShape(50))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.5.dp)
                    ) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = if (isOnAir) EmeraldLive else StarGold, modifier = Modifier.size(11.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (isOnAir) "Approved ($onAirCount)" else "Hold",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.5.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    color = if (muted) CoralPulse.copy(alpha = 0.75f) else EmeraldLive.copy(alpha = 0.75f),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .testTag("viewer_call_mic_status")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (muted) Icons.Filled.MicOff else Icons.Filled.Mic,
                            contentDescription = if (muted) "Mic muted by Host" else "Mic enabled by Host",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Surface(
                    color = if (speakerEnabled) ElectricViolet else Color.Black.copy(alpha = 0.6f),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleSpeaker)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Speaker",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Surface(
                    color = Color(0xFFD92647),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onHangUp)
                        .testTag("viewer_hangup_call_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.CallEnd, contentDescription = "Leave Call", tint = Color.White, modifier = Modifier.size(13.dp))
                    }
                }
            }
            "REJECTED" -> {
                Surface(
                    color = CoralPulse.copy(alpha = 0.28f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, CoralPulse, RoundedCornerShape(50))
                ) {
                    Text(
                        text = "Rejected",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
                Button(
                    onClick = onRequestCall,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier
                        .height(26.dp)
                        .testTag("request_audio_call_button")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(11.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Call", style = MaterialTheme.typography.labelSmall, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                }
            }
            else -> {
                Button(
                    onClick = onRequestCall,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldLive
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier
                        .height(26.dp)
                        .testTag("request_audio_call_button")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(11.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (onAirCount > 0) "Call ($onAirCount)" else "Call",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveCallManagerSheet(
    audioCalls: List<LiveAudioCall>,
    isHost: Boolean,
    hostMicMuted: Boolean,
    speakerEnabled: Boolean,
    onToggleHostMic: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onAttendCall: (LiveAudioCall) -> Unit,
    onAttendAll: () -> Unit,
    onSetCallOnAir: (String, Boolean) -> Unit,
    onToggleCallerMic: (String, Boolean) -> Unit,
    onCutCall: (String) -> Unit,
    onCutAllCalls: () -> Unit,
    onDismiss: () -> Unit
) {
    val ringingCalls = audioCalls.filter { it.callStatus == "RINGING" }
    val connectedCalls = audioCalls.filter { it.callStatus == "ON_AIR" || it.callStatus == "HOLD" }
    val onAirCount = connectedCalls.count { it.callStatus == "ON_AIR" }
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
                .heightIn(max = 355.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Live Audio Calls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${ringingCalls.size} Ringing • $onAirCount On Air • ${connectedCalls.size - onAirCount} Hold",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = ElectricViolet.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Icon(Icons.Filled.People, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("${connectedCalls.size} Live", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    TextButton(
                        onClick = onDismiss,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Close", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Host Audio Controls Bar
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    if (isHost) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (hostMicMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                contentDescription = null,
                                tint = if (hostMicMuted) CoralPulse else EmeraldLive,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Host Mic", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Switch(
                                checked = !hostMicMuted,
                                onCheckedChange = { onToggleHostMic() },
                                colors = SwitchDefaults.colors(checkedThumbColor = EmeraldLive)
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = if (speakerEnabled) CyanGlow else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Speaker", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = speakerEnabled,
                            onCheckedChange = { onToggleSpeaker() }
                        )
                    }
                }
            }

            // Bulk Call Controls (Host Only)
            if (isHost && (ringingCalls.isNotEmpty() || connectedCalls.isNotEmpty())) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (ringingCalls.isNotEmpty()) {
                        Button(
                            onClick = onAttendAll,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .testTag("attend_all_calls_button")
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Approve All (${ringingCalls.size})", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                    if (ringingCalls.isNotEmpty() || connectedCalls.isNotEmpty()) {
                        OutlinedButton(
                            onClick = onCutAllCalls,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralPulse),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .testTag("cut_all_calls_button")
                        ) {
                            Icon(Icons.Filled.CallEnd, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reject / Cut All", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }

            if (ringingCalls.isEmpty() && connectedCalls.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Icon(Icons.Filled.PhoneInTalk, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("No Active Requests Right Now", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Users call or tap seats to request Host approval.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 175.dp)
                ) {
                    if (ringingCalls.isNotEmpty()) {
                        item(key = "header_ringing") {
                            Text(
                                text = "Pending Approvals (${ringingCalls.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldLive,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        itemsIndexed(ringingCalls, key = { _, c -> "ring_${c.callerId}" }) { index, call ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        UserAvatar(call.callerAvatarUrl, call.callerName, size = 30.dp, online = true)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text("#${index + 1} ${call.callerName}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                text = if (call.requestedSeatIndex >= 0L) {
                                                    "Seat Request (#${call.requestedSeatIndex + 1}) • ${call.callerStarId}"
                                                } else {
                                                    "Calling Host • ${call.callerStarId}"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 9.5.sp,
                                                color = EmeraldLive
                                            )
                                        }
                                    }
                                    if (isHost) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            OutlinedButton(
                                                onClick = { onCutCall(call.callerId) },
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralPulse),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier
                                                    .height(28.dp)
                                                    .testTag("manager_reject_call_${call.callerId}")
                                            ) {
                                                Text("Reject", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            }
                                            Button(
                                                onClick = { onAttendCall(call) },
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                modifier = Modifier
                                                    .height(28.dp)
                                                    .testTag("manager_approve_call_${call.callerId}")
                                            ) {
                                                Text("Approve", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (connectedCalls.isNotEmpty()) {
                        item(key = "header_connected") {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Connected Callers (${connectedCalls.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanGlow,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        itemsIndexed(connectedCalls, key = { _, c -> "conn_${c.callerId}" }) { index, call ->
                            val isOnAir = call.callStatus == "ON_AIR"
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        UserAvatar(call.callerAvatarUrl, call.callerName, size = 30.dp, online = true)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "Caller #${index + 1}: ${call.callerName}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isOnAir) {
                                                    if (call.micMuted) "ON AIR (Muted)" else "ON AIR • Talking"
                                                } else {
                                                    "OFF / ON HOLD"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 9.5.sp,
                                                color = if (isOnAir) EmeraldLive else Color(0xFFFFA726)
                                            )
                                        }
                                    }
                                    if (isHost) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Button(
                                                onClick = { onSetCallOnAir(call.callerId, !isOnAir) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isOnAir) Color(0xFFFF9800) else EmeraldLive
                                                ),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isOnAir) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Text(if (isOnAir) "Off" else "On", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                            }
                                            IconButton(onClick = { onToggleCallerMic(call.callerId, !call.micMuted) }, modifier = Modifier.size(30.dp)) {
                                                Icon(
                                                    imageVector = if (call.micMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                                    contentDescription = "Mute Mic",
                                                    tint = if (call.micMuted) CoralPulse else EmeraldLive,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            IconButton(onClick = { onCutCall(call.callerId) }, modifier = Modifier.size(30.dp)) {
                                                Icon(Icons.Filled.CallEnd, contentDescription = "Cut Call", tint = CoralPulse, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
