package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Agency
import com.example.data.model.AgencyApplication
import com.example.data.model.AgencyInvitation
import com.example.data.model.AgencyPost
import com.example.data.model.UserProfile
import com.example.data.model.resolvedInviteLink
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.UserAvatar
import com.example.ui.localization.AppStrings
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold

private data class ShareTargetPayload(
    val title: String,
    val inviteLink: String,
    val postTitle: String = "",
    val shiftTiming: String = ""
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AgencyScreen(
    strings: AppStrings,
    currentUser: UserProfile,
    agencies: List<Agency>,
    openAgencyPosts: List<AgencyPost>,
    ownerAgencyPosts: List<AgencyPost>,
    ownerApplications: List<AgencyApplication>,
    myApplications: List<AgencyApplication>,
    activeUsers: List<UserProfile>,
    incomingInvitations: List<AgencyInvitation>,
    sentInvitations: List<AgencyInvitation>,
    agenciesEnabled: Boolean = true,
    initialInviteLink: String = "",
    onConsumeInitialLink: () -> Unit = {},
    onShowLocalMessage: (String) -> Unit = {},
    onCreateAgency: (name: String, desc: String, commissionPercent: Long, shiftTiming: String, dailyMins: Long, monthlyHours: Long, minLevel: Long, requirements: String) -> Unit,
    onUpdateAgency: (Agency, String, String, Long, String, Long, Long, Long, String) -> Unit,
    onCreateAgencyPost: (Agency, String, String, String, Long, String, Long, Long, Long, Long) -> Unit,
    onToggleAgencyPostStatus: (AgencyPost, Boolean) -> Unit,
    onDeleteAgencyPost: (AgencyPost) -> Unit,
    onApplyToAgencyOrPost: (rawLink: String, preferredAgency: Agency?, preferredPost: AgencyPost?, preferredTiming: String, message: String) -> Unit,
    onReviewApplication: (AgencyApplication, Boolean, String) -> Unit,
    onSendLinkToUser: (recipient: UserProfile, agencyName: String, inviteLink: String, postTitle: String, shiftTiming: String) -> Unit,
    onInviteHost: (Agency, UserProfile) -> Unit,
    onRespondInvitation: (AgencyInvitation, Boolean) -> Unit,
    onJoinByCode: (String) -> Unit
) {
    val myAgency = agencies.firstOrNull { it.id == currentUser.agencyId || it.ownerId == currentUser.userId }
    val isOwner = myAgency?.ownerId == currentUser.userId

    var selectedTab by remember(myAgency?.id) {
        mutableIntStateOf(if (myAgency != null) 0 else 1)
    }

    var inviteCodeOrLinkInput by remember { mutableStateOf("") }
    var preferredTimingInput by remember { mutableStateOf("8:00 PM - 11:00 PM PKT") }
    var applyNoteInput by remember { mutableStateOf("") }
    var selectedPostCategory by remember { mutableStateOf("ALL") }

    var showCreateAgencyDialog by remember { mutableStateOf(false) }
    var showEditAgencyDialog by remember { mutableStateOf(false) }
    var showCreatePostDialog by remember { mutableStateOf(false) }
    var showInviteDialog by remember { mutableStateOf(false) }
    var applyTargetAgency by remember { mutableStateOf<Agency?>(null) }
    var applyTargetPost by remember { mutableStateOf<AgencyPost?>(null) }
    var shareTarget by remember { mutableStateOf<ShareTargetPayload?>(null) }

    LaunchedEffect(initialInviteLink) {
        if (initialInviteLink.isNotBlank()) {
            inviteCodeOrLinkInput = initialInviteLink
            selectedTab = 1
            onConsumeInitialLink()
        }
    }

    val pendingOwnerAppCount = remember(ownerApplications) {
        ownerApplications.count { it.status == "PENDING" }
    }
    val filteredOpenPosts = remember(openAgencyPosts, selectedPostCategory) {
        if (selectedPostCategory == "ALL") openAgencyPosts else openAgencyPosts.filter { it.category == selectedPostCategory }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(strings.agency, fontWeight = FontWeight.Bold) })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SecondaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = if (pendingOwnerAppCount > 0) "My Agency ($pendingOwnerAppCount)" else "My Agency",
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("agency_tab_mine")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            text = "Posts & Apply (${openAgencyPosts.size})",
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("agency_tab_posts")
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (selectedTab == 0) {
                    if (myAgency != null) {
                        item {
                            AgencyPropertiesSummaryCard(
                                agency = myAgency,
                                isOwner = isOwner,
                                isMember = currentUser.agencyId == myAgency.id,
                                onCopyLink = onShowLocalMessage,
                                onSendLinkToUser = { agName, link, shift ->
                                    shareTarget = ShareTargetPayload(agName, link, "", shift)
                                },
                                onEditAgency = { showEditAgencyDialog = true },
                                onCreatePost = { showCreatePostDialog = true },
                                onInviteHost = { showInviteDialog = true }
                            )
                        }

                        if (isOwner) {
                            item {
                                Text(
                                    "Host Applications (${ownerApplications.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (ownerApplications.isEmpty()) {
                                item {
                                    EmptyStateCard(
                                        "No host applications yet",
                                        "Share your Agency or Post link so hosts can apply for approval."
                                    )
                                }
                            } else {
                                items(ownerApplications, key = { it.id }) { app ->
                                    AgencyApplicationCard(
                                        app = app,
                                        canReview = true,
                                        onReview = { target, approve, note ->
                                            onReviewApplication(target, approve, note)
                                        }
                                    )
                                }
                            }

                            item {
                                Text(
                                    "My Agency Posts (${ownerAgencyPosts.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (ownerAgencyPosts.isEmpty()) {
                                item {
                                    EmptyStateCard(
                                        "No agency posts published",
                                        "Tap Add Post above to publish shift timings, targets & an apply link."
                                    )
                                }
                            } else {
                                items(ownerAgencyPosts, key = { it.id }) { post ->
                                    AgencyPostCard(
                                        post = post,
                                        isOwner = true,
                                        alreadyInThisAgency = true,
                                        onCopyMessage = onShowLocalMessage,
                                        onApplyPost = {},
                                        onSendLinkToUser = { p ->
                                            shareTarget = ShareTargetPayload(p.agencyName, p.resolvedInviteLink(), p.title, p.shiftTiming)
                                        },
                                        onToggleStatus = onToggleAgencyPostStatus,
                                        onDeletePost = onDeleteAgencyPost
                                    )
                                }
                            }
                        }

                        item {
                            Text("Host Performance & Timing Reports", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        val agencyHosts = activeUsers.filter { it.agencyId == myAgency.id }
                        if (agencyHosts.isEmpty()) {
                            item { EmptyStateCard("No hosts in agency yet", "Share code ${myAgency.inviteCode} or send a post link!") }
                        } else {
                            items(agencyHosts, key = { it.userId }) { host ->
                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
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
                                                UserAvatar(host.avatarUrl, host.displayName, size = 42.dp, online = host.online)
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        Text(host.displayName, fontWeight = FontWeight.Bold)
                                                        if (host.hostVerified) {
                                                            Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = CyanGlow, modifier = Modifier.size(14.dp))
                                                        }
                                                    }
                                                    Text(
                                                        "${host.starId} • Lv.${host.userLevel} • ${host.role} • Followers: ${host.followersCount}",
                                                        style = MaterialTheme.typography.labelSmall
                                                    )
                                                }
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("${host.diamonds} Coins", color = StarGold, fontWeight = FontWeight.Bold)
                                                Text("${host.totalGiftsReceived} Gifts", style = MaterialTheme.typography.labelSmall, color = CyanGlow)
                                            }
                                        }
                                        Text(
                                            text = "Timing Today: Live ${host.dailyLiveMinutes}m • Party ${host.dailyPartyMinutes}m • Monthly ${host.monthlyLiveMinutes / 60L}h ${host.monthlyLiveMinutes % 60L}m • Last Active: ${host.lastRewardDate.ifBlank { "Today" }}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyanGlow
                                        )
                                    }
                                }
                            }
                        }

                        if (isOwner && sentInvitations.isNotEmpty()) {
                            item {
                                Text("Sent Host Invitations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            items(sentInvitations, key = { it.id }) { inv ->
                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(11.dp)
                                    ) {
                                        Text("Invited ${inv.targetUserName}", fontWeight = FontWeight.SemiBold)
                                        Text(inv.status, color = StarGold, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Text("Launch Your Talent Agency", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (agenciesEnabled) {
                                            "Recruit Live Star hosts, publish posts with timings & targets, approve applications, and earn commissions."
                                        } else {
                                            "New agency registrations are temporarily paused by the Super Admin."
                                        },
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Button(
                                        onClick = { showCreateAgencyDialog = true },
                                        enabled = agenciesEnabled,
                                        colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("create_agency_button")
                                    ) {
                                        Text(if (agenciesEnabled) "Create Agency" else "Agency Registration Paused")
                                    }
                                    OutlinedButton(
                                        onClick = { selectedTab = 1 },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Browse Agency Posts & Apply via Link")
                                    }
                                }
                            }
                        }

                        val pendingInvites = incomingInvitations.filter { it.status == "PENDING" }
                        if (pendingInvites.isNotEmpty()) {
                            item {
                                Text("Pending Invitations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            items(pendingInvites, key = { it.id }) { inv ->
                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(inv.agencyName, fontWeight = FontWeight.Bold)
                                            Text("Invited you as a Host", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            OutlinedButton(onClick = { onRespondInvitation(inv, false) }) { Text("Decline") }
                                            Button(
                                                onClick = { onRespondInvitation(inv, true) },
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive)
                                            ) { Text("Accept") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // TAB 1: Apply via ANY Link/Code + Agency Posts + My Applications + Active Agencies Directory
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(7.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    "Apply via Any Link, Post, Agency or Host ID",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Paste any Agency link, Post link, Invite Code, or Host Star ID to apply for Owner & Admin approval.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                OutlinedTextField(
                                    value = inviteCodeOrLinkInput,
                                    onValueChange = { inviteCodeOrLinkInput = it },
                                    label = { Text("Link / Code / Host Star ID (e.g. https://livestar.app/agency?code=...)") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("agency_apply_link_input")
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(AGENCY_SHIFT_PRESETS) { preset ->
                                        FilterChip(
                                            selected = preferredTimingInput == preset,
                                            onClick = { preferredTimingInput = preset },
                                            label = { Text(preset.substringBefore(" (")) }
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = preferredTimingInput,
                                    onValueChange = { preferredTimingInput = it },
                                    label = { Text("Preferred Live Shift Timing") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = applyNoteInput,
                                    onValueChange = { applyNoteInput = it },
                                    label = { Text("Intro / Note (optional)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = {
                                            onApplyToAgencyOrPost(
                                                inviteCodeOrLinkInput,
                                                null,
                                                null,
                                                preferredTimingInput,
                                                applyNoteInput
                                            )
                                            inviteCodeOrLinkInput = ""
                                            applyNoteInput = ""
                                        },
                                        enabled = inviteCodeOrLinkInput.isNotBlank(),
                                        colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .testTag("apply_via_link_button")
                                    ) { Text("Apply for Approval") }
                                    OutlinedButton(
                                        onClick = {
                                            onJoinByCode(inviteCodeOrLinkInput)
                                            inviteCodeOrLinkInput = ""
                                        },
                                        enabled = inviteCodeOrLinkInput.isNotBlank(),
                                        modifier = Modifier.weight(0.9f)
                                    ) { Text("Quick Join") }
                                }
                            }
                        }
                    }

                    if (myApplications.isNotEmpty()) {
                        item {
                            Text("My Applications (${myApplications.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        items(myApplications, key = { "my_app_${it.id}" }) { app ->
                            AgencyApplicationCard(
                                app = app,
                                canReview = false,
                                onReapply = {
                                    onApplyToAgencyOrPost(app.appliedViaLink, null, null, app.preferredTiming, app.message)
                                }
                            )
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Agency Recruitment Posts (${filteredOpenPosts.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = selectedPostCategory == "ALL",
                                        onClick = { selectedPostCategory = "ALL" },
                                        label = { Text("All Posts") }
                                    )
                                }
                                items(AGENCY_POST_CATEGORIES) { (catKey, catLabel) ->
                                    FilterChip(
                                        selected = selectedPostCategory == catKey,
                                        onClick = { selectedPostCategory = catKey },
                                        label = { Text(catLabel) }
                                    )
                                }
                            }
                        }
                    }
                    if (filteredOpenPosts.isEmpty()) {
                        item {
                            EmptyStateCard(
                                "No open agency posts yet",
                                "Agency owners & admins can publish recruitment posts with shift timings and links."
                            )
                        }
                    } else {
                        items(filteredOpenPosts, key = { "open_post_${it.id}" }) { post ->
                            AgencyPostCard(
                                post = post,
                                isOwner = post.ownerId == currentUser.userId,
                                alreadyInThisAgency = currentUser.agencyId == post.agencyId,
                                onCopyMessage = onShowLocalMessage,
                                onApplyPost = { target -> applyTargetPost = target },
                                onSendLinkToUser = { p ->
                                    shareTarget = ShareTargetPayload(p.agencyName, p.resolvedInviteLink(), p.title, p.shiftTiming)
                                }
                            )
                        }
                    }

                    item {
                        Text("Active Agencies Directory (${agencies.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    if (agencies.isEmpty()) {
                        item { EmptyStateCard("No agencies registered yet", "Be the first to establish a Live Star agency!") }
                    } else {
                        items(agencies, key = { "dir_${it.id}" }) { agency ->
                            AgencyDirectoryCard(
                                agency = agency,
                                canApply = agency.ownerId != currentUser.userId && currentUser.agencyId != agency.id,
                                onCopyMessage = onShowLocalMessage,
                                onApplyAgency = { target -> applyTargetAgency = target },
                                onSendLinkToUser = { ag ->
                                    shareTarget = ShareTargetPayload(ag.name, ag.resolvedInviteLink(), "", ag.shiftTiming)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateAgencyDialog) {
        AgencyEditorDialog(
            existing = null,
            onDismiss = { showCreateAgencyDialog = false },
            onSave = { name, desc, comm, shift, dailyMins, monthlyHours, minLevel, reqs ->
                onCreateAgency(name, desc, comm, shift, dailyMins, monthlyHours, minLevel, reqs)
                showCreateAgencyDialog = false
            }
        )
    }

    if (showEditAgencyDialog && myAgency != null) {
        AgencyEditorDialog(
            existing = myAgency,
            onDismiss = { showEditAgencyDialog = false },
            onSave = { name, desc, comm, shift, dailyMins, monthlyHours, minLevel, reqs ->
                onUpdateAgency(myAgency, name, desc, comm, shift, dailyMins, monthlyHours, minLevel, reqs)
                showEditAgencyDialog = false
            }
        )
    }

    if (showCreatePostDialog && myAgency != null) {
        AgencyPostEditorDialog(
            agencyName = myAgency.name,
            defaultCommission = myAgency.commissionRatePercent,
            defaultShift = myAgency.shiftTiming,
            onDismiss = { showCreatePostDialog = false },
            onPublish = { title, desc, cat, comm, shift, dailyMins, monthlyHours, minLevel, maxSlots ->
                onCreateAgencyPost(myAgency, title, desc, cat, comm, shift, dailyMins, monthlyHours, minLevel, maxSlots)
                showCreatePostDialog = false
            }
        )
    }

    applyTargetPost?.let { post ->
        ApplyViaLinkDialog(
            targetLabel = "${post.agencyName} • ${post.title}",
            defaultTiming = post.shiftTiming,
            onDismiss = { applyTargetPost = null },
            onSubmit = { timing, msg ->
                onApplyToAgencyOrPost(post.resolvedInviteLink(), null, post, timing, msg)
                applyTargetPost = null
            }
        )
    }

    applyTargetAgency?.let { agency ->
        ApplyViaLinkDialog(
            targetLabel = agency.name,
            defaultTiming = agency.shiftTiming,
            onDismiss = { applyTargetAgency = null },
            onSubmit = { timing, msg ->
                onApplyToAgencyOrPost(agency.resolvedInviteLink(), agency, null, timing, msg)
                applyTargetAgency = null
            }
        )
    }

    shareTarget?.let { target ->
        SendLinkToUserDialog(
            title = if (target.postTitle.isNotBlank()) "${target.title} (${target.postTitle})" else target.title,
            inviteLink = target.inviteLink,
            users = activeUsers,
            currentUserId = currentUser.userId,
            onDismiss = { shareTarget = null },
            onSelectRecipient = { recipient ->
                onSendLinkToUser(recipient, target.title, target.inviteLink, target.postTitle, target.shiftTiming)
                shareTarget = null
            }
        )
    }

    if (showInviteDialog && myAgency != null) {
        AlertDialog(
            onDismissRequest = { showInviteDialog = false },
            title = { Text("Invite Creator as Host") },
            text = {
                val candidates = activeUsers.filter { it.userId != currentUser.userId && it.agencyId != myAgency.id }
                LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                    items(candidates, key = { it.userId }) { candidate ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onInviteHost(myAgency, candidate)
                                    showInviteDialog = false
                                }
                                .padding(vertical = 8.dp)
                        ) {
                            UserAvatar(candidate.avatarUrl, candidate.displayName, size = 36.dp, online = candidate.online)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(candidate.displayName, fontWeight = FontWeight.SemiBold)
                                Text(candidate.starId, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showInviteDialog = false }) { Text("Close") }
            }
        )
    }
}
