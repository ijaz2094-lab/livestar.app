package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Agency
import com.example.data.model.AgencyApplication
import com.example.data.model.AgencyPost
import com.example.data.model.UserProfile
import com.example.data.model.resolvedInviteLink
import com.example.ui.components.MetricChip
import com.example.ui.components.UserAvatar
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal val AGENCY_SHIFT_PRESETS = listOf(
    "Flexible (8:00 PM - 11:00 PM PKT)",
    "Morning (10:00 AM - 1:00 PM PKT)",
    "Evening (6:00 PM - 9:00 PM PKT)",
    "Night Prime (8:00 PM - 11:00 PM PKT)",
    "Late Night (11:00 PM - 2:00 AM PKT)"
)

internal val AGENCY_POST_CATEGORIES = listOf(
    "HOST_RECRUIT" to "Host Recruit",
    "AUDIO_ROOM" to "Audio Room",
    "VIDEO_LIVE" to "Video Live",
    "PK_TEAM" to "PK Team"
)

fun formatAgencyTimestamp(ts: Timestamp?): String {
    if (ts == null) return "Just now"
    return try {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(ts.seconds * 1000L))
    } catch (_: Exception) {
        "Recent"
    }
}

fun shareAgencyLinkExternally(
    context: Context,
    title: String,
    inviteLink: String,
    shiftTiming: String
) {
    val shareText = buildString {
        append("Join $title on Live Star!\n")
        if (shiftTiming.isNotBlank()) append("Shift Timing: $shiftTiming\n")
        append("Apply via link: $inviteLink")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Live Star Agency Invite: $title")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Send Agency Link"))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgencyPropertiesSummaryCard(
    agency: Agency,
    isOwner: Boolean,
    isMember: Boolean,
    onCopyLink: (String) -> Unit,
    onSendLinkToUser: (String, String, String) -> Unit,
    onEditAgency: () -> Unit,
    onCreatePost: () -> Unit,
    onInviteHost: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val link = agency.resolvedInviteLink()

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))) {
        Column(
            verticalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Business, contentDescription = null, tint = StarGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(agency.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Owner: ${agency.ownerName} • Created ${formatAgencyTimestamp(agency.createdAt)}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                Surface(color = EmeraldLive.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                    Text(
                        text = if (isOwner) "OWNER" else if (isMember) "HOST" else agency.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldLive,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(agency.description.ifBlank { "Official Live Star Talent Agency" }, style = MaterialTheme.typography.bodySmall)

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MetricChip(Icons.Filled.MonetizationOn, "${agency.totalEarningsDiamonds} Earned", StarGold)
                MetricChip(Icons.Filled.Business, "${agency.commissionRatePercent}% Comm", StarGold)
                MetricChip(Icons.Filled.AccessTime, agency.shiftTiming.ifBlank { "Flexible" }, CyanGlow)
                MetricChip(Icons.Filled.GroupAdd, "${agency.hostCount} Hosts", EmeraldLive)
            }

            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.padding(9.dp)) {
                    Text(
                        text = "Targets: ${agency.dailyTargetMinutes} mins/day • ${agency.monthlyTargetHours} hrs/month • Min Lv.${agency.minHostLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = CyanGlow
                    )
                    if (agency.requirements.isNotBlank()) {
                        Text(
                            text = "Properties: ${agency.requirements}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Text(
                        text = "Code: ${agency.inviteCode} • Link: $link",
                        style = MaterialTheme.typography.labelSmall,
                        color = StarGold
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(link))
                        onCopyLink("Copied link for ${agency.name}")
                    },
                    modifier = Modifier.testTag("copy_my_agency_link")
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy link", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy Link")
                }
                OutlinedButton(
                    onClick = {
                        shareAgencyLinkExternally(context, agency.name, link, agency.shiftTiming)
                    },
                    modifier = Modifier.testTag("share_my_agency_link")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = "Share link", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share")
                }
                OutlinedButton(
                    onClick = { onSendLinkToUser(agency.name, link, agency.shiftTiming) },
                    modifier = Modifier.testTag("send_my_agency_link_user")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send link", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Send User")
                }
            }

            if (isOwner) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onCreatePost,
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("create_agency_post_button")
                    ) {
                        Icon(Icons.Filled.PostAdd, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Post", maxLines = 1)
                    }
                    Button(
                        onClick = onInviteHost,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("invite_host_button")
                    ) {
                        Icon(Icons.Filled.GroupAdd, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Invite Host", maxLines = 1)
                    }
                }
                OutlinedButton(
                    onClick = onEditAgency,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_agency_properties_button")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit Properties & Timing")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgencyPostCard(
    post: AgencyPost,
    isOwner: Boolean,
    alreadyInThisAgency: Boolean,
    onCopyMessage: (String) -> Unit,
    onApplyPost: (AgencyPost) -> Unit,
    onSendLinkToUser: (AgencyPost) -> Unit,
    onToggleStatus: ((AgencyPost, Boolean) -> Unit)? = null,
    onDeletePost: ((AgencyPost) -> Unit)? = null
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val link = post.resolvedInviteLink()
    val isOpen = post.status == "OPEN"

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(11.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(post.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${post.agencyName} • Owner: ${post.ownerName} • Posted ${formatAgencyTimestamp(post.createdAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanGlow
                    )
                }
                Surface(
                    color = (if (isOpen) EmeraldLive else CoralPulse).copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = post.status,
                        color = if (isOpen) EmeraldLive else CoralPulse,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (post.description.isNotBlank()) {
                Text(post.description, style = MaterialTheme.typography.bodySmall)
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                MetricChip(Icons.Filled.AccessTime, post.shiftTiming, CyanGlow)
                MetricChip(Icons.Filled.MonetizationOn, "${post.commissionPercent}% Comm", StarGold)
                Surface(color = ElectricViolet.copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                    Text(
                        text = "${post.dailyTargetMinutes}m/day • ${post.monthlyTargetHours}h/mo • Lv.${post.minLevel}+",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(color = StarGold.copy(alpha = 0.15f), shape = RoundedCornerShape(50)) {
                    Text(
                        text = "Slots: ${post.applicantsCount}/${post.maxSlots}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StarGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "Code: ${post.inviteCode} • Link: $link",
                style = MaterialTheme.typography.labelSmall,
                color = StarGold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!isOwner && !alreadyInThisAgency && isOpen) {
                    Button(
                        onClick = { onApplyPost(post) },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                        modifier = Modifier.testTag("apply_post_${post.id}")
                    ) {
                        Text("Apply")
                    }
                }
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(link))
                        onCopyMessage("Post link copied (${post.inviteCode})")
                    }
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy post link", modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy")
                }
                OutlinedButton(
                    onClick = {
                        shareAgencyLinkExternally(context, "${post.agencyName} - ${post.title}", link, post.shiftTiming)
                    }
                ) {
                    Icon(Icons.Filled.Share, contentDescription = "Share post link", modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share")
                }
                OutlinedButton(onClick = { onSendLinkToUser(post) }) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send post link", modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Send")
                }
                if (isOwner && onToggleStatus != null) {
                    Switch(
                        checked = isOpen,
                        onCheckedChange = { onToggleStatus(post, it) }
                    )
                }
                if (isOwner && onDeletePost != null) {
                    OutlinedButton(
                        onClick = { onDeletePost(post) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralPulse)
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete post", modifier = Modifier.size(15.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgencyDirectoryCard(
    agency: Agency,
    canApply: Boolean,
    onCopyMessage: (String) -> Unit,
    onApplyAgency: (Agency) -> Unit,
    onSendLinkToUser: (Agency) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val link = agency.resolvedInviteLink()

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(11.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(agency.name, fontWeight = FontWeight.Bold)
                    Text(
                        "Owner: ${agency.ownerName} • ${agency.hostCount} Hosts • Created ${formatAgencyTimestamp(agency.createdAt)}",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Text("${agency.totalEarningsDiamonds} Coins", color = StarGold, fontWeight = FontWeight.Bold)
            }
            if (agency.description.isNotBlank()) {
                Text(agency.description, style = MaterialTheme.typography.bodySmall)
            }
            Text(
                text = "Timing: ${agency.shiftTiming} • Daily ${agency.dailyTargetMinutes}m • Monthly ${agency.monthlyTargetHours}h • Comm ${agency.commissionRatePercent}% • Min Lv.${agency.minHostLevel}",
                style = MaterialTheme.typography.labelSmall,
                color = CyanGlow
            )
            if (agency.requirements.isNotBlank()) {
                Text("Requirements: ${agency.requirements}", style = MaterialTheme.typography.labelSmall)
            }
            Text("Code: ${agency.inviteCode} • Link: $link", style = MaterialTheme.typography.labelSmall, color = StarGold)

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (canApply) {
                    Button(
                        onClick = { onApplyAgency(agency) },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        modifier = Modifier.testTag("apply_agency_${agency.id}")
                    ) { Text("Apply") }
                }
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(link))
                        onCopyMessage("Copied ${agency.name} link")
                    }
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy agency link", modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy")
                }
                OutlinedButton(
                    onClick = { shareAgencyLinkExternally(context, agency.name, link, agency.shiftTiming) }
                ) {
                    Icon(Icons.Filled.Share, contentDescription = "Share agency link", modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share")
                }
                OutlinedButton(onClick = { onSendLinkToUser(agency) }) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send agency link", modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Send")
                }
            }
        }
    }
}

@Composable
fun AgencyApplicationCard(
    app: AgencyApplication,
    canReview: Boolean,
    onReview: (AgencyApplication, Boolean, String) -> Unit = { _, _, _ -> },
    onReapply: (() -> Unit)? = null
) {
    var noteInput by remember(app.id) { mutableStateOf("") }
    val statusColor = when (app.status) {
        "APPROVED" -> EmeraldLive
        "REJECTED" -> CoralPulse
        else -> StarGold
    }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(11.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    UserAvatar(app.applicantAvatarUrl, app.applicantName, size = 38.dp, online = true)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(app.applicantName, fontWeight = FontWeight.Bold)
                            if (app.applicantHostVerified) {
                                Icon(Icons.Filled.Verified, contentDescription = "Verified Host", tint = CyanGlow, modifier = Modifier.size(14.dp))
                            }
                        }
                        Text(
                            "${app.applicantStarId} • Lv.${app.applicantLevel} • Agency: ${app.agencyName}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                Surface(color = statusColor.copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                    Text(
                        text = app.status,
                        color = statusColor,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            if (app.postTitle.isNotBlank()) {
                Text("Post: ${app.postTitle}", style = MaterialTheme.typography.labelSmall, color = CyanGlow)
            }
            Text(
                text = "Timing: ${app.preferredTiming} • Today ${app.applicantDailyLiveMinutes}m • Month ${app.applicantMonthlyLiveMinutes / 60L}h ${app.applicantMonthlyLiveMinutes % 60L}m",
                style = MaterialTheme.typography.labelSmall,
                color = CyanGlow
            )
            if (app.appliedViaLink.isNotBlank()) {
                Text("Link/Code: ${app.appliedViaLink}", style = MaterialTheme.typography.labelSmall, color = StarGold)
            }
            if (app.message.isNotBlank()) {
                Text("Note: ${app.message}", style = MaterialTheme.typography.bodySmall)
            }
            Text("Applied: ${formatAgencyTimestamp(app.createdAt)}", style = MaterialTheme.typography.labelSmall)
            if (app.reviewNote.isNotBlank() || app.reviewedByName.isNotBlank()) {
                Text(
                    "Reviewed by ${app.reviewedByName.ifBlank { "Admin" }}: ${app.reviewNote}",
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor
                )
            }

            if (canReview && app.status == "PENDING") {
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("Approval / Rejection Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { onReview(app, true, noteInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("approve_app_${app.id}")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Approve")
                    }
                    OutlinedButton(
                        onClick = { onReview(app, false, noteInput) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralPulse),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Decline")
                    }
                }
            } else if (!canReview && app.status == "REJECTED" && onReapply != null) {
                OutlinedButton(onClick = onReapply, modifier = Modifier.fillMaxWidth()) {
                    Text("Apply Again")
                }
            }
        }
    }
}

@Composable
fun AgencyEditorDialog(
    existing: Agency?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        desc: String,
        commission: Long,
        shiftTiming: String,
        dailyMins: Long,
        monthlyHours: Long,
        minLevel: Long,
        requirements: String
    ) -> Unit
) {
    var name by remember(existing?.id) { mutableStateOf(existing?.name.orEmpty()) }
    var desc by remember(existing?.id) { mutableStateOf(existing?.description.orEmpty()) }
    var rate by remember(existing?.id) { mutableStateOf((existing?.commissionRatePercent ?: 10L).toString()) }
    var shiftTiming by remember(existing?.id) {
        mutableStateOf(existing?.shiftTiming ?: "Flexible (8:00 PM - 11:00 PM PKT)")
    }
    var dailyMins by remember(existing?.id) { mutableStateOf((existing?.dailyTargetMinutes ?: 60L).toString()) }
    var monthlyHours by remember(existing?.id) { mutableStateOf((existing?.monthlyTargetHours ?: 30L).toString()) }
    var minLevel by remember(existing?.id) { mutableStateOf((existing?.minHostLevel ?: 1L).toString()) }
    var requirements by remember(existing?.id) {
        mutableStateOf(existing?.requirements ?: "Verified Face & Phone • Active Daily Live")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Create Talent Agency" else "Edit Properties & Timing", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Agency Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = rate,
                    onValueChange = { rate = it.filter { c -> c.isDigit() } },
                    label = { Text("Commission Rate % (0-50)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Shift Timing Presets", style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AGENCY_SHIFT_PRESETS) { preset ->
                        FilterChip(
                            selected = shiftTiming == preset,
                            onClick = { shiftTiming = preset },
                            label = { Text(preset.substringBefore(" (")) }
                        )
                    }
                }
                OutlinedTextField(value = shiftTiming, onValueChange = { shiftTiming = it }, label = { Text("Shift Timing Window") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dailyMins,
                        onValueChange = { dailyMins = it.filter { c -> c.isDigit() } },
                        label = { Text("Daily Mins") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = monthlyHours,
                        onValueChange = { monthlyHours = it.filter { c -> c.isDigit() } },
                        label = { Text("Monthly Hrs") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = minLevel,
                    onValueChange = { minLevel = it.filter { c -> c.isDigit() } },
                    label = { Text("Min Host Level (1-500)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = requirements, onValueChange = { requirements = it }, label = { Text("Properties / Requirements") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name,
                        desc,
                        (rate.toLongOrNull() ?: 10L).coerceIn(0L, 50L),
                        shiftTiming,
                        (dailyMins.toLongOrNull() ?: 60L).coerceIn(0L, 1440L),
                        (monthlyHours.toLongOrNull() ?: 30L).coerceIn(0L, 720L),
                        (minLevel.toLongOrNull() ?: 1L).coerceIn(1L, 500L),
                        requirements
                    )
                },
                enabled = name.trim().length >= 2
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AgencyPostEditorDialog(
    agencyName: String,
    defaultCommission: Long,
    defaultShift: String,
    onDismiss: () -> Unit,
    onPublish: (
        title: String,
        desc: String,
        category: String,
        commission: Long,
        shiftTiming: String,
        dailyMins: Long,
        monthlyHours: Long,
        minLevel: Long,
        maxSlots: Long
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("HOST_RECRUIT") }
    var commission by remember { mutableStateOf(defaultCommission.toString()) }
    var shiftTiming by remember { mutableStateOf(defaultShift.ifBlank { "8:00 PM - 11:00 PM PKT" }) }
    var dailyMins by remember { mutableStateOf("60") }
    var monthlyHours by remember { mutableStateOf("30") }
    var minLevel by remember { mutableStateOf("1") }
    var maxSlots by remember { mutableStateOf("20") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Agency Post ($agencyName)", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Post Title (e.g. Evening Audio Host Hiring)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Post Properties / Perks / Rules") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Category", style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AGENCY_POST_CATEGORIES) { (key, label) ->
                        FilterChip(
                            selected = category == key,
                            onClick = { category = key },
                            label = { Text(label) }
                        )
                    }
                }
                Text("Quick Shift Timing", style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AGENCY_SHIFT_PRESETS) { preset ->
                        FilterChip(
                            selected = shiftTiming == preset,
                            onClick = { shiftTiming = preset },
                            label = { Text(preset.substringBefore(" (")) }
                        )
                    }
                }
                OutlinedTextField(
                    value = shiftTiming,
                    onValueChange = { shiftTiming = it },
                    label = { Text("Shift Timing") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = commission,
                        onValueChange = { commission = it.filter { c -> c.isDigit() } },
                        label = { Text("Comm %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxSlots,
                        onValueChange = { maxSlots = it.filter { c -> c.isDigit() } },
                        label = { Text("Max Slots") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dailyMins,
                        onValueChange = { dailyMins = it.filter { c -> c.isDigit() } },
                        label = { Text("Daily Mins") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = monthlyHours,
                        onValueChange = { monthlyHours = it.filter { c -> c.isDigit() } },
                        label = { Text("Monthly Hrs") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minLevel,
                        onValueChange = { minLevel = it.filter { c -> c.isDigit() } },
                        label = { Text("Min Lv") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onPublish(
                        title,
                        desc,
                        category,
                        (commission.toLongOrNull() ?: 10L).coerceIn(0L, 50L),
                        shiftTiming,
                        (dailyMins.toLongOrNull() ?: 60L).coerceIn(0L, 1440L),
                        (monthlyHours.toLongOrNull() ?: 30L).coerceIn(0L, 720L),
                        (minLevel.toLongOrNull() ?: 1L).coerceIn(1L, 500L),
                        (maxSlots.toLongOrNull() ?: 20L).coerceIn(1L, 1000L)
                    )
                },
                enabled = title.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = CoralPulse)
            ) { Text("Publish Post") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ApplyViaLinkDialog(
    targetLabel: String,
    defaultTiming: String,
    onDismiss: () -> Unit,
    onSubmit: (preferredTiming: String, message: String) -> Unit
) {
    var timing by remember { mutableStateOf(defaultTiming.ifBlank { "8:00 PM - 11:00 PM PKT" }) }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Apply: $targetLabel", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select your preferred live shift timing & submit for Owner / Admin approval.", style = MaterialTheme.typography.bodySmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AGENCY_SHIFT_PRESETS) { preset ->
                        FilterChip(
                            selected = timing == preset,
                            onClick = { timing = preset },
                            label = { Text(preset.substringBefore(" (")) }
                        )
                    }
                }
                OutlinedTextField(value = timing, onValueChange = { timing = it }, label = { Text("Preferred Timing") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Host Intro / Experience (optional)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(timing, message) },
                colors = ButtonDefaults.buttonColors(containerColor = CoralPulse)
            ) { Text("Submit Application") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun SendLinkToUserDialog(
    title: String,
    inviteLink: String,
    users: List<UserProfile>,
    currentUserId: String,
    onDismiss: () -> Unit,
    onSelectRecipient: (UserProfile) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(users, searchQuery, currentUserId) {
        val q = searchQuery.trim()
        users.filter { it.userId != currentUserId }.filter {
            q.isBlank() || it.displayName.contains(q, ignoreCase = true) || it.starId.contains(q, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Send Link: $title", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Link, contentDescription = null, tint = StarGold, modifier = Modifier.size(16.dp))
                    Text(inviteLink, style = MaterialTheme.typography.labelSmall, color = StarGold)
                }
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search Host or User by Name / Star ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                    items(filtered, key = { it.userId }) { u ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectRecipient(u) }
                                .padding(vertical = 7.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                UserAvatar(u.avatarUrl, u.displayName, size = 36.dp, online = u.online)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(u.displayName, fontWeight = FontWeight.SemiBold)
                                    Text("${u.starId} • Lv.${u.userLevel} • ${u.role}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = CyanGlow, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
