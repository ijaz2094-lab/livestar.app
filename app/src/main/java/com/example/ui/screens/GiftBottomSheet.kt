package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BUILT_IN_GIFT_CATALOG_ITEMS
import com.example.data.model.GIFT_MENU_CATEGORIES
import com.example.data.model.GuestSeat
import com.example.data.model.LiveMessage
import com.example.data.model.LiveRoom
import com.example.data.model.LuckyPlayRecord
import com.example.data.model.LuckyPlayResult
import com.example.data.model.PlatformSettings
import com.example.data.model.UserProfile
import com.example.data.model.VirtualGift
import com.example.data.model.levelTierLabel
import com.example.ui.components.GiftBadge
import com.example.ui.components.UserAvatar
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.OutfitDisplayFamily
import com.example.ui.theme.PlusJakartaBodyFamily
import com.example.ui.theme.StarGold
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class GiftRecipientTarget(
    val userId: String,
    val displayName: String,
    val avatarUrl: String,
    val isHost: Boolean,
    val pkSide: String,
    val frameId: String = ""
)

private fun normalizeGiftCategory(raw: String): String = when (raw.trim().lowercase()) {
    "new" -> "New"
    "gift", "classic" -> "Gift"
    "lucky" -> "Lucky"
    "lucky play", "lucky_play", "luckyplay" -> "Lucky Play"
    "engagement" -> "Engagement"
    "fan club", "fanclub", "fan_club" -> "Fan Club"
    "privilege", "luxury", "vip" -> "Privilege"
    else -> "Gift"
}

private fun mergeCatalogGifts(remoteGifts: List<VirtualGift>): List<VirtualGift> {
    val byId = LinkedHashMap<String, VirtualGift>()
    remoteGifts.forEach { gift ->
        val normalized = gift.copy(category = normalizeGiftCategory(gift.category))
        byId[normalized.id] = normalized
    }
    BUILT_IN_GIFT_CATALOG_ITEMS.forEach { builtIn ->
        val duplicateByNameAndCat = byId.values.any {
            it.name.equals(builtIn.name, ignoreCase = true) &&
                it.category.equals(builtIn.category, ignoreCase = true)
        }
        if (builtIn.id !in byId && !duplicateByNameAndCat) {
            byId[builtIn.id] = builtIn
        }
    }
    return byId.values.sortedWith(
        compareBy<VirtualGift> { if (it.sortOrder > 0L) it.sortOrder else Long.MAX_VALUE }
            .thenBy { it.coinPrice }
    )
}

@Composable
fun RoomGiftMarqueeAndTasksStrip(
    room: LiveRoom,
    currentUser: UserProfile,
    latestGift: LiveMessage?,
    settings: PlatformSettings,
    onOpenGallery: () -> Unit,
    onOpenLuckyTasks: () -> Unit,
    showVisitorBox: Boolean = false,
    visitorBoxElapsedSeconds: Long = 0L,
    visitorBoxWaitSeconds: Long = UserProfile.VISITOR_BOX_WAIT_SECONDS,
    visitorBoxRewardCoins: Long = UserProfile.VISITOR_BOX_REWARD_COINS,
    visitorBoxClaiming: Boolean = false,
    onVisitorBoxClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val formatter = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val unlockedCount = currentUser.unlockedGiftIds.count { id ->
        BUILT_IN_GIFT_CATALOG_ITEMS.any { it.category == "Lucky" && it.id == id }
    }.coerceIn(0, 12)
    val hourlyBase = settings.partyHourlyRewardCoins.coerceAtLeast(1_000L)
    val hourlyHigh = settings.liveHourlyRewardCoins.coerceAtLeast(2_000L)
    val progress = ((room.totalDiamondsEarned % 3_000L) / 3_000f).coerceIn(0f, 1f)
    val pct = (progress * 100f).toInt().coerceAtLeast(1)
    val dailySpent = currentUser.effectiveDailyLuckySpent(todayKey)
    val dailyTarget = settings.luckyGiftTasksTargetCoins.coerceAtLeast(100L)
    val dailyReward = settings.luckyGiftTasksRewardCoins.coerceAtLeast(10L)

    Column(
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        // 1. Live Marquee Ticker + Top 40-Coin 5-Minute Visitor Treasure Box
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .weight(1f)
                    .border(0.8.dp, StarGold.copy(alpha = 0.5f), RoundedCornerShape(50))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF4B1B88),
                                    Color(0xFF9C257A),
                                    Color(0xFFD9643A)
                                )
                            )
                        )
                        .padding(horizontal = 8.dp, vertical = 2.5.dp)
                ) {
                    UserAvatar(
                        avatarUrl = latestGift?.senderAvatarUrl ?: room.hostAvatarUrl,
                        displayName = latestGift?.senderName ?: room.hostName,
                        size = 16.dp
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (latestGift != null) {
                            val isBagMarquee = latestGift.luckyMultiplierLabel.equals("BAG BACK-GIFT", ignoreCase = true) ||
                                latestGift.text.contains("Bag Vault Drop", ignoreCase = true)
                            val returnPart = if (latestGift.luckyReturnCoins > 0L) {
                                " • ⚡ Lucky +${formatter.format(latestGift.luckyReturnCoins)}!"
                            } else {
                                ""
                            }
                            val backPart = if (latestGift.backGiftName.isNotBlank()) {
                                " • 🎁 +1 ${latestGift.backGiftName}"
                            } else {
                                ""
                            }
                            if (isBagMarquee) {
                                "✦ ${latestGift.senderName} unleashed ${latestGift.giftName} from Bag Vault ✨$backPart"
                            } else {
                                "✦ ${latestGift.senderName} showered ${latestGift.giftName} (+${formatter.format(latestGift.giftCoins)})$returnPart$backPart"
                            }
                        } else {
                            "✦ ${room.hostName} • Starlight Gifts, Lucky Play & Bag Vault Live ✨"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (latestGift?.luckyReturnCoins ?: 0L > 0L) {
                        Surface(
                            color = StarGold,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = latestGift?.luckyMultiplierLabel?.ifBlank { "LUCKY" } ?: "LUCKY",
                                color = Color(0xFF201000),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            if (showVisitorBox) {
                VisitorRewardBoxPill(
                    elapsedSeconds = visitorBoxElapsedSeconds,
                    totalWaitSeconds = visitorBoxWaitSeconds,
                    rewardCoins = visitorBoxRewardCoins,
                    isClaiming = visitorBoxClaiming,
                    onClick = onVisitorBoxClick
                )
            }
        }

        // 2. Three Compact Cards: [Hourly Wage %] [Gift Gallery X/12] [Lucky Gift Tasks]
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                color = Color(0x991C1630),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1.05f)
                    .border(0.8.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(20.dp)) {
                        CircularProgressIndicator(
                            progress = { progress },
                            color = CyanGlow,
                            trackColor = Color.White.copy(alpha = 0.16f),
                            strokeWidth = 2.dp,
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = "$pct%",
                            color = Color.White,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "${formatter.format(hourlyBase)}/h",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.5.sp,
                            maxLines = 1
                        )
                        Text(
                            text = "↗ ${formatter.format(hourlyHigh)}/h",
                            color = CoralPulse,
                            fontWeight = FontWeight.Bold,
                            fontSize = 7.5.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            Surface(
                color = Color(0x991C1630),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .border(0.8.dp, StarGold.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenGallery)
                    .testTag("gift_gallery_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(StarGold.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = "Gift Gallery",
                            tint = StarGold,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Gallery $unlockedCount/12",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        LinearProgressIndicator(
                            progress = { (unlockedCount / 12f).coerceIn(0f, 1f) },
                            color = StarGold,
                            trackColor = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .clip(RoundedCornerShape(2.dp))
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1.2f)
                    .border(0.8.dp, Color(0xFFD06BFF).copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenLuckyTasks)
                    .testTag("lucky_gift_tasks_card")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF47168F), Color(0xFF8823B9), Color(0xFF3E1C8A))
                            )
                        )
                        .padding(horizontal = 5.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "Lucky Tasks",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 8.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "+${formatter.format(dailyReward)}",
                            color = StarGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 8.sp
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${formatter.format(dailySpent.coerceAtMost(dailyTarget))}/${formatter.format(dailyTarget)}",
                            color = CyanGlow,
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VisitorRewardBoxPill(
    elapsedSeconds: Long,
    totalWaitSeconds: Long = UserProfile.VISITOR_BOX_WAIT_SECONDS,
    rewardCoins: Long = UserProfile.VISITOR_BOX_REWARD_COINS,
    isClaiming: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeTarget = totalWaitSeconds.coerceAtLeast(1L)
    val clampedElapsed = elapsedSeconds.coerceIn(0L, safeTarget)
    val remaining = (safeTarget - clampedElapsed).coerceAtLeast(0L)
    val isReady = remaining == 0L
    val mins = remaining / 60L
    val secs = remaining % 60L
    val timerText = String.format(Locale.US, "%02d:%02d", mins, secs)

    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .border(
                width = if (isReady) 1.3.dp else 0.9.dp,
                color = if (isReady) StarGold else Color(0xFFFF8F40).copy(alpha = 0.75f),
                shape = RoundedCornerShape(10.dp)
            )
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = !isClaiming, onClick = onClick)
            .testTag("visitor_reward_box_button")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        if (isReady) {
                            listOf(Color(0xFFE09F1F), Color(0xFFB33978))
                        } else {
                            listOf(Color(0xFF3E155C), Color(0xFF6B1E47))
                        }
                    )
                )
                .padding(horizontal = 6.dp, vertical = 2.5.dp)
        ) {
            if (isClaiming) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 1.6.dp,
                    modifier = Modifier.size(13.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = "40 Coin Visitor Box",
                    tint = if (isReady) Color.White else StarGold,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.width(3.dp))
            Column {
                Text(
                    text = if (isReady) "OPEN +$rewardCoins" else "${rewardCoins}c Box",
                    color = if (isReady) Color.White else StarGold,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
                Text(
                    text = if (isReady) "Tap Reward!" else timerText,
                    color = if (isReady) Color(0xFFFFF8DC) else Color.White,
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LuckyGiftBottomSheet(
    room: LiveRoom? = null,
    seats: List<GuestSeat> = emptyList(),
    remoteGifts: List<VirtualGift>,
    currentUser: UserProfile,
    luckyPlays: List<LuckyPlayRecord>,
    settings: PlatformSettings,
    initialPkSide: String = "LEFT",
    initialTab: String = "Lucky",
    extraRecipient: UserProfile? = null,
    initialRecipientId: String? = null,
    activeUsers: List<UserProfile> = emptyList(),
    onDismiss: () -> Unit,
    onSendGift: (gift: VirtualGift, pkSide: String, quantity: Long, recipientId: String, recipientName: String, useFromBag: Boolean) -> Unit,
    onOpenLuckyTasks: () -> Unit = {},
    onOpenWallet: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val formatter = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val mergedGifts = remember(remoteGifts) { mergeCatalogGifts(remoteGifts).filter { it.active } }

    val enabledCategories = remember(settings.disabledGiftCategories, settings.luckyPlayEnabled) {
        GIFT_MENU_CATEGORIES.filter { cat ->
            val disabledByAdmin = settings.disabledGiftCategories.any { it.equals(cat, ignoreCase = true) }
            if (disabledByAdmin) return@filter false
            if (cat == "Lucky Play" && !settings.luckyPlayEnabled) return@filter false
            true
        }.ifEmpty { listOf("Gift") }
    }

    val recipients = remember(room, seats, extraRecipient, activeUsers, currentUser.userId) {
        fun frameFor(uid: String, fallback: String = ""): String =
            activeUsers.firstOrNull { it.userId == uid }?.equippedFrameId ?: fallback
        fun photoFor(uid: String, fallback: String = ""): String =
            activeUsers.firstOrNull { it.userId == uid }?.let { it.originalLivePhotoUrl.ifBlank { it.avatarUrl } } ?: fallback

        buildList {
            if (room != null) {
                if (room.hostId.isNotBlank() && room.hostId != currentUser.userId) {
                    add(
                        GiftRecipientTarget(
                            userId = room.hostId,
                            displayName = room.hostName.ifBlank { "Host" },
                            avatarUrl = photoFor(room.hostId, room.hostCoverPhotoUrl.ifBlank { room.hostAvatarUrl }),
                            isHost = true,
                            pkSide = "LEFT",
                            frameId = frameFor(room.hostId)
                        )
                    )
                }
                if (room.pkActive && room.pkOpponentId.isNotBlank() &&
                    room.pkOpponentId != room.hostId && room.pkOpponentId != currentUser.userId
                ) {
                    add(
                        GiftRecipientTarget(
                            userId = room.pkOpponentId,
                            displayName = room.pkOpponentName.ifBlank { "Challenger" },
                            avatarUrl = photoFor(room.pkOpponentId, room.pkOpponentAvatarUrl),
                            isHost = false,
                            pkSide = "RIGHT",
                            frameId = frameFor(room.pkOpponentId)
                        )
                    )
                }
                seats.filter {
                    it.seatStatus == "OCCUPIED" &&
                        it.guestId.isNotBlank() &&
                        it.guestId != room.hostId &&
                        it.guestId != currentUser.userId
                }.forEach { seat ->
                    if (none { it.userId == seat.guestId }) {
                        add(
                            GiftRecipientTarget(
                                userId = seat.guestId,
                                displayName = seat.guestName.ifBlank { "Guest ${seat.seatIndex + 1}" },
                                avatarUrl = photoFor(seat.guestId, seat.guestAvatarUrl),
                                isHost = false,
                                pkSide = "LEFT",
                                frameId = frameFor(seat.guestId)
                            )
                        )
                    }
                }
            }
            if (extraRecipient != null &&
                extraRecipient.userId.isNotBlank() &&
                extraRecipient.userId != currentUser.userId &&
                none { it.userId == extraRecipient.userId }
            ) {
                add(
                    GiftRecipientTarget(
                        userId = extraRecipient.userId,
                        displayName = extraRecipient.displayName.ifBlank { "User" },
                        avatarUrl = photoFor(extraRecipient.userId, extraRecipient.originalLivePhotoUrl.ifBlank { extraRecipient.avatarUrl }),
                        isHost = room?.hostId == extraRecipient.userId,
                        pkSide = "LEFT",
                        frameId = frameFor(extraRecipient.userId, extraRecipient.equippedFrameId)
                    )
                )
            }
        }
    }

    var selectedRecipientId by remember(recipients, initialPkSide, initialRecipientId) {
        val defaultTarget = when {
            !initialRecipientId.isNullOrBlank() ->
                recipients.firstOrNull { it.userId == initialRecipientId } ?: recipients.firstOrNull()
            initialPkSide == "RIGHT" ->
                recipients.firstOrNull { it.pkSide == "RIGHT" } ?: recipients.firstOrNull()
            else -> recipients.firstOrNull()
        }
        mutableStateOf(defaultTarget?.userId.orEmpty())
    }
    var selectedTab by remember(initialTab, enabledCategories) {
        val resolved = when {
            initialTab == "Bag" -> "Bag"
            enabledCategories.any { it.equals(initialTab, ignoreCase = true) } ->
                enabledCategories.first { it.equals(initialTab, ignoreCase = true) }
            initialTab.equals("Lucky Play", ignoreCase = true) && "Lucky" in enabledCategories -> "Lucky"
            else -> enabledCategories.first()
        }
        mutableStateOf(resolved)
    }
    val tabCatalogGifts = remember(mergedGifts, selectedTab) {
        if (selectedTab == "Bag") {
            emptyList()
        } else {
            mergedGifts.filter { it.category.equals(selectedTab, ignoreCase = true) }
        }
    }
    val bagGiftEntries = remember(mergedGifts, currentUser.bagGiftCounts) {
        mergedGifts.mapNotNull { gift ->
            val count = currentUser.bagGiftCounts[gift.id] ?: 0L
            if (count > 0L) gift to count else null
        }
    }
    var selectedGiftId by remember(selectedTab, tabCatalogGifts) {
        mutableStateOf(tabCatalogGifts.firstOrNull()?.id ?: mergedGifts.firstOrNull()?.id ?: "lucky_pop_pass")
    }
    var selectedBagGiftId by remember(bagGiftEntries) {
        mutableStateOf(bagGiftEntries.firstOrNull()?.first?.id ?: "")
    }
    val selectedGift = remember(mergedGifts, tabCatalogGifts, selectedGiftId) {
        tabCatalogGifts.firstOrNull { it.id == selectedGiftId }
            ?: tabCatalogGifts.firstOrNull()
            ?: mergedGifts.firstOrNull()
    }
    val selectedBagEntry = remember(bagGiftEntries, selectedBagGiftId) {
        bagGiftEntries.firstOrNull { it.first.id == selectedBagGiftId } ?: bagGiftEntries.firstOrNull()
    }
    var selectedQty by remember { mutableLongStateOf(1L) }

    val selectedRecipient = recipients.firstOrNull { it.userId == selectedRecipientId } ?: recipients.firstOrNull()
    val hasValidRecipient = selectedRecipient != null && selectedRecipient.userId != currentUser.userId
    val hostSharePct = remember(selectedGift) {
        val g = selectedGift ?: return@remember 80
        ((g.diamondValue * 100L) / g.coinPrice.coerceAtLeast(1L)).coerceIn(1L, 100L)
    }
    val totalBagCount = currentUser.totalBagGiftsCount()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF161622),
        contentColor = Color.White,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 5.dp, bottom = 8.dp)
                .testTag("lucky_gift_bottom_sheet")
        ) {
            // 1. Modern Glowing Notice Pill
            val noticeGiftTitle = if (selectedTab == "Bag") {
                selectedBagEntry?.first?.name ?: "Back-Gift Vault"
            } else {
                selectedGift?.name ?: "Lucky Play"
            }
            val noticeIsLucky = selectedTab == "Lucky Play" ||
                selectedGift?.let { it.luckyReturnEnabled || it.category == "Lucky" || it.category == "Lucky Play" } == true
            val noticeAccent = when {
                selectedTab == "Bag" -> EmeraldLive
                noticeIsLucky -> StarGold
                else -> CyanGlow
            }
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .border(0.9.dp, noticeAccent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                noticeAccent.copy(alpha = 0.16f),
                                Color(0xFF221E36)
                            )
                        )
                    )
                    .clickable(onClick = onOpenLuckyTasks)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    val backGiftNote = if (settings.luckyBackGiftEnabled) " + Vault Back-Gift ✨" else "!"
                    val notice = when {
                        selectedTab == "Bag" ->
                            "✦ 【$noticeGiftTitle】 Unleash treasured Back-Gifts FREE (0 Coins) ✨"
                        noticeIsLucky && settings.luckyPlayEnabled ->
                            "✦ 【$noticeGiftTitle】 Win up to ${settings.luckyMaxMultiplier}x Fortune Coins$backGiftNote"
                        else ->
                            "✦ 【$noticeGiftTitle】 Stage Tribute • Host earns $hostSharePct% Starlight"
                    }
                    Text(
                        text = notice,
                        fontFamily = PlusJakartaBodyFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFEEE9FF),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Details",
                        tint = noticeAccent,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 2. Send Recipient Avatars Row (No self-gifting allowed)
            if (recipients.isEmpty()) {
                Surface(
                    color = CoralPulse.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                        .testTag("no_self_gifting_notice")
                ) {
                    Text(
                        text = "Self-gifting disabled — invite a guest or start PK to send gifts",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = StarGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                ) {
                    Text(
                        text = "Send",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFC8C4DC),
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(recipients, key = { it.userId }) { target ->
                            val isSelected = target.userId == selectedRecipient?.userId
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedRecipientId = target.userId }
                                    .padding(horizontal = 2.dp, vertical = 1.dp)
                                    .testTag("gift_recipient_${target.userId}")
                            ) {
                                Box {
                                    UserAvatar(
                                        avatarUrl = target.avatarUrl,
                                        displayName = target.displayName,
                                        size = 26.dp,
                                        frameId = target.frameId,
                                        modifier = Modifier.border(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) StarGold else Color.White.copy(alpha = 0.2f),
                                            shape = CircleShape
                                        )
                                    )
                                    if (target.isHost) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(12.dp)
                                                .align(Alignment.BottomEnd)
                                                .clip(CircleShape)
                                                .background(Color(0xFF5D54F8))
                                                .border(1.dp, Color(0xFF161622), CircleShape)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Home,
                                                contentDescription = "Host",
                                                tint = Color.White,
                                                modifier = Modifier.size(7.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = target.displayName,
                                    color = if (isSelected) StarGold else Color(0xFFB5B0CC),
                                    fontSize = 8.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(40.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 2b. Primary Mode Switcher Buttons: [Gift] & [Lucky Play] + [Bag]
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                val isGiftMode = selectedTab != "Lucky Play" && selectedTab != "Lucky" && selectedTab != "Bag"
                val isLuckyMode = selectedTab == "Lucky Play" || selectedTab == "Lucky"
                val luckyTargetTab = if ("Lucky Play" in enabledCategories) "Lucky Play" else if ("Lucky" in enabledCategories) "Lucky" else enabledCategories.first()
                val giftTargetTab = if ("Gift" in enabledCategories) "Gift" else enabledCategories.first()

                Surface(
                    color = if (isGiftMode) Color(0xFF4838A8) else Color(0xFF232234),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 32.dp)
                        .border(
                            1.2.dp,
                            if (isGiftMode) CyanGlow else Color.White.copy(alpha = 0.14f),
                            RoundedCornerShape(10.dp)
                        )
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            selectedTab = giftTargetTab
                            mergedGifts.firstOrNull { it.category.equals(giftTargetTab, ignoreCase = true) }?.let {
                                selectedGiftId = it.id
                            }
                        }
                        .testTag("gift_mode_gift_button")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = "Gift Menu",
                            tint = if (isGiftMode) Color.White else Color(0xFFB5B0CC),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Gift",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isGiftMode) Color.White else Color(0xFFD0CCE4),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                if (settings.luckyPlayEnabled) {
                    Surface(
                        color = if (isLuckyMode) Color(0xFF3E2610) else Color(0xFF232234),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .heightIn(min = 32.dp)
                            .border(
                                1.2.dp,
                                if (isLuckyMode) StarGold else StarGold.copy(alpha = 0.35f),
                                RoundedCornerShape(10.dp)
                            )
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                selectedTab = luckyTargetTab
                                mergedGifts.firstOrNull { it.category.equals(luckyTargetTab, ignoreCase = true) }?.let {
                                    selectedGiftId = it.id
                                }
                            }
                            .testTag("gift_mode_lucky_play_button")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Lucky Play",
                                tint = StarGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (settings.luckyBackGiftEnabled) "Lucky • Back Gift" else "Lucky Play",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isLuckyMode) StarGold else Color(0xFFFFE082),
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    color = if (selectedTab == "Bag") Color(0xFF193C38) else Color(0xFF232234),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 32.dp)
                        .border(
                            1.2.dp,
                            if (selectedTab == "Bag") EmeraldLive else Color.White.copy(alpha = 0.14f),
                            RoundedCornerShape(10.dp)
                        )
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            selectedTab = if (selectedTab == "Bag") luckyTargetTab else "Bag"
                        }
                        .testTag("gift_tab_bag")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Backpack,
                            contentDescription = "Back-Gift Bag",
                            tint = if (selectedTab == "Bag") EmeraldLive else StarGold,
                            modifier = Modifier.size(14.dp)
                        )
                        if (totalBagCount > 0L) {
                            Spacer(modifier = Modifier.width(3.dp))
                            Surface(
                                color = EmeraldLive,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "$totalBagCount",
                                    color = Color(0xFF062018),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 0.5.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            // 3. Menu Category Chips Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(enabledCategories) { category ->
                    val active = selectedTab == category
                    val isLuckyCategory = category == "Lucky Play" || category == "Lucky"
                    val borderTint = when {
                        active && isLuckyCategory -> StarGold
                        active -> CyanGlow
                        isLuckyCategory -> StarGold.copy(alpha = 0.35f)
                        else -> Color.White.copy(alpha = 0.14f)
                    }
                    val fillTint = when {
                        active && isLuckyCategory -> Color(0xFF3A2912)
                        active -> Color(0xFF332D62)
                        else -> Color(0xFF201F30)
                    }
                    Surface(
                        color = fillTint,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .heightIn(min = 26.dp)
                            .border(1.dp, borderTint, RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                selectedTab = category
                                mergedGifts.firstOrNull { it.category.equals(category, ignoreCase = true) }?.let {
                                    selectedGiftId = it.id
                                }
                            }
                            .testTag("gift_tab_${category.lowercase().replace(" ", "_")}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            if (isLuckyCategory) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = StarGold,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                            }
                            Text(
                                text = category,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = when {
                                    active && isLuckyCategory -> StarGold
                                    active -> Color.White
                                    else -> Color(0xFFB5B0CC)
                                }
                            )
                        }
                    }
                }
            }

            // 4. Level / XP Bar + Daily Lucky Bonus Card
            val currentLv = currentUser.effectiveLevel()
            val xpInto = currentUser.xpIntoCurrentLevel()
            val xpStep = currentUser.xpStepForCurrentLevel()
            val xpNeeded = currentUser.xpNeededForNextLevel()
            val xpFrac = currentUser.levelProgressFraction().coerceIn(0.03f, 1f)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            color = Color(0xFF8BD83B),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "▲ $currentLv",
                                color = Color(0xFF102400),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(5.dp))
                        LinearProgressIndicator(
                            progress = { xpFrac },
                            color = Color(0xFF7B61FF),
                            trackColor = Color(0xFF2B2A3D),
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Lv.${currentLv + 1} >",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = Color(0xFFAAA6C2),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${formatter.format(xpInto)}/${formatter.format(xpStep)} XP • ${levelTierLabel(currentLv)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD2CEEA),
                            fontSize = 8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Need ${formatter.format(xpNeeded)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StarGold,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Right action pill: Lucky Won & Daily Tasks shortcut
                Surface(
                    color = Color(0xFF28263C),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .border(1.dp, StarGold.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenLuckyTasks)
                        .testTag("sheet_lucky_tasks_pill")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "Won ${formatter.format(currentUser.luckyTotalWonCoins)}",
                            color = StarGold,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${currentUser.luckyPlaysCount} Spins",
                            color = CyanGlow,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 5. Content Grid OR Modern Royal Back-Gift Vault & Lucky Chronicle (above bottom Send footer matching screenshot)
            if (selectedTab == "Bag") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 136.dp, max = 180.dp)
                        .padding(horizontal = 8.dp)
                ) {
                    // Section 1: Royal Back-Gift Vault (Send Free)
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Backpack,
                                contentDescription = null,
                                tint = EmeraldLive,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Royal Back-Gift Vault",
                                fontFamily = OutfitDisplayFamily,
                                fontSize = 12.sp,
                                color = EmeraldLive,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            color = StarGold.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(0.8.dp, StarGold.copy(alpha = 0.45f), RoundedCornerShape(50))
                        ) {
                            Text(
                                text = "$totalBagCount Vaulted",
                                fontFamily = PlusJakartaBodyFamily,
                                fontSize = 9.5.sp,
                                color = StarGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (bagGiftEntries.isEmpty()) {
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .border(
                                    1.dp,
                                    Brush.horizontalGradient(listOf(EmeraldLive.copy(alpha = 0.4f), StarGold.copy(alpha = 0.4f))),
                                    RoundedCornerShape(14.dp)
                                )
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(listOf(Color(0xFF172C2A), Color(0xFF231F36)))
                                )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = StarGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Spin Lucky Play gifts to unlock treasured Back-Gifts here and unleash them FREE on stage!",
                                    fontFamily = PlusJakartaBodyFamily,
                                    fontSize = 10.sp,
                                    lineHeight = 13.5.sp,
                                    color = Color(0xFFD5D0EE),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .testTag("bag_inventory_row")
                        ) {
                            items(bagGiftEntries, key = { it.first.id }) { (gift, count) ->
                                val isBagSelected = selectedBagEntry?.first?.id == gift.id
                                Surface(
                                    color = Color.Transparent,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .width(114.dp)
                                        .border(
                                            width = if (isBagSelected) 1.6.dp else 1.dp,
                                            brush = Brush.linearGradient(
                                                if (isBagSelected) {
                                                    listOf(EmeraldLive, CyanGlow, StarGold)
                                                } else {
                                                    listOf(StarGold.copy(alpha = 0.35f), ElectricViolet.copy(alpha = 0.35f))
                                                }
                                            ),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                if (isBagSelected) {
                                                    listOf(Color(0xFF18453C), Color(0xFF1A2838))
                                                } else {
                                                    listOf(Color(0xFF232138), Color(0xFF1A1829))
                                                }
                                            )
                                        )
                                        .clickable { selectedBagGiftId = gift.id }
                                        .testTag("bag_gift_${gift.id}")
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(8.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Surface(
                                                color = EmeraldLive,
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    text = "FREE",
                                                    fontFamily = PlusJakartaBodyFamily,
                                                    color = Color(0xFF042219),
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                            Surface(
                                                color = StarGold,
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    text = "×$count",
                                                    fontFamily = OutfitDisplayFamily,
                                                    color = Color(0xFF241300),
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(5.dp))
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.radialGradient(
                                                        listOf(
                                                            (if (isBagSelected) EmeraldLive else StarGold).copy(alpha = 0.28f),
                                                            Color.Transparent
                                                        )
                                                    )
                                                )
                                        ) {
                                            GiftBadge(iconKey = gift.iconKey, size = 38.dp)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = gift.name,
                                            fontFamily = OutfitDisplayFamily,
                                            fontSize = 11.5.sp,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Unleash Free ✨",
                                            fontFamily = PlusJakartaBodyFamily,
                                            color = EmeraldLive,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Section 2: Modern Lucky Play & Vault Chronicle
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Text(
                            text = "Lucky Play & Vault Chronicle",
                            fontFamily = OutfitDisplayFamily,
                            fontSize = 11.5.sp,
                            color = StarGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${luckyPlays.size} spins • ${currentUser.unlockedGiftIds.size} lit",
                            fontFamily = PlusJakartaBodyFamily,
                            fontSize = 9.5.sp,
                            color = CyanGlow,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (luckyPlays.isEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Text(
                                text = "Send any gift in Lucky Play to record fortune wins & vaulted Back-Gifts here.",
                                fontFamily = PlusJakartaBodyFamily,
                                fontSize = 10.sp,
                                color = Color(0xFFA8A3C4),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                            contentPadding = PaddingValues(bottom = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            items(luckyPlays, key = { it.id }) { play ->
                                Surface(
                                    color = Color.Transparent,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            1.dp,
                                            when {
                                                play.fromBag -> EmeraldLive.copy(alpha = 0.4f)
                                                play.returnCoins > 0L -> StarGold.copy(alpha = 0.45f)
                                                else -> Color.White.copy(alpha = 0.1f)
                                            },
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFF23203A), Color(0xFF19172B))
                                            )
                                        )
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        GiftBadge(iconKey = play.giftIconKey, size = 36.dp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${play.quantity}x ${play.giftName} → ${play.recipientName}",
                                                fontFamily = OutfitDisplayFamily,
                                                fontSize = 11.5.sp,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (play.fromBag) "Unleashed Free from Bag Vault ✨" else "Showered ${formatter.format(play.spentCoins)} Coins",
                                                fontFamily = PlusJakartaBodyFamily,
                                                fontSize = 9.5.sp,
                                                color = if (play.fromBag) EmeraldLive else Color(0xFFB3AED0)
                                            )
                                            if (play.backGiftName.isNotBlank()) {
                                                Text(
                                                    text = "🎁 +1 ${play.backGiftName} vaulted to Bag",
                                                    fontFamily = PlusJakartaBodyFamily,
                                                    fontSize = 9.5.sp,
                                                    color = StarGold,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            if (play.returnCoins > 0L) {
                                                Surface(
                                                    color = EmeraldLive.copy(alpha = 0.18f),
                                                    shape = RoundedCornerShape(50),
                                                    modifier = Modifier.border(0.8.dp, EmeraldLive.copy(alpha = 0.6f), RoundedCornerShape(50))
                                                ) {
                                                    Text(
                                                        text = "+${formatter.format(play.returnCoins)}",
                                                        fontFamily = OutfitDisplayFamily,
                                                        fontSize = 10.sp,
                                                        color = EmeraldLive,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.5.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = play.multiplierLabel.ifBlank { "LUCKY WIN" },
                                                    fontFamily = PlusJakartaBodyFamily,
                                                    fontSize = 8.5.sp,
                                                    color = StarGold,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            } else {
                                                Surface(
                                                    color = if (play.fromBag) EmeraldLive.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.08f),
                                                    shape = RoundedCornerShape(50)
                                                ) {
                                                    Text(
                                                        text = when {
                                                            play.fromBag -> "Vault Drop"
                                                            play.isLuckyPlay -> "Spun"
                                                            else -> "Showered"
                                                        },
                                                        fontFamily = PlusJakartaBodyFamily,
                                                        fontSize = 9.sp,
                                                        color = if (play.fromBag) EmeraldLive else Color(0xFFB0ABC9),
                                                        fontWeight = FontWeight.SemiBold,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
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
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 154.dp, max = 200.dp)
                ) {
                    items(tabCatalogGifts, key = { it.id }) { gift ->
                        val isSelected = selectedGift?.id == gift.id
                        val isUnlocked = gift.id in currentUser.unlockedGiftIds
                        val showUnlit = gift.unlit && !isUnlocked
                        val isLuckyItem = gift.luckyReturnEnabled || gift.category == "Lucky Play"
                        val bagOwned = currentUser.bagGiftCounts[gift.id] ?: 0L

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) Color(0xFF28273B) else Color(0xFF1D1C2C))
                                .border(
                                    width = if (isSelected) 1.2.dp else 0.6.dp,
                                    color = if (isSelected) Color(0xFF6B5CFF) else Color.White.copy(alpha = 0.06f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedGiftId = gift.id }
                                .padding(horizontal = 3.dp, vertical = 5.dp)
                                .testTag("send_gift_${gift.id}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(contentAlignment = Alignment.TopEnd) {
                                    GiftBadge(iconKey = gift.iconKey, size = 32.dp)
                                    when {
                                        bagOwned > 0L -> {
                                            Surface(
                                                color = EmeraldLive,
                                                shape = RoundedCornerShape(5.dp)
                                            ) {
                                                Text(
                                                    text = "Bag $bagOwned",
                                                    color = Color(0xFF042219),
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        showUnlit -> {
                                            Surface(
                                                color = Color(0xCC3C3A4E),
                                                shape = RoundedCornerShape(5.dp)
                                            ) {
                                                Text(
                                                    text = "Unlit",
                                                    color = Color.White,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        isLuckyItem && settings.luckyPlayEnabled -> {
                                            Surface(
                                                color = StarGold,
                                                shape = RoundedCornerShape(5.dp)
                                            ) {
                                                Text(
                                                    text = "Lucky",
                                                    color = Color(0xFF211200),
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        isUnlocked -> {
                                            Surface(
                                                color = EmeraldLive,
                                                shape = RoundedCornerShape(5.dp)
                                            ) {
                                                Text(
                                                    text = "Lit",
                                                    color = Color.White,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = gift.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = Color(0xFF9C98B8),
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = formatter.format(gift.coinPrice),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFA6A2C0),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 6. Bottom Footer Send Action Bar (Coins + First Recharge + Combo Qty + Send Button matching screenshot)
            Surface(
                color = Color(0xFF211F36),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .border(1.dp, Color(0xFF565378), RoundedCornerShape(12.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    onDismiss()
                                    onOpenWallet()
                                }
                                .padding(vertical = 3.dp, horizontal = 2.dp)
                                .testTag("gift_sheet_balance_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MonetizationOn,
                                contentDescription = "Coins",
                                tint = StarGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = formatter.format(currentUser.coins),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Open Wallet",
                                tint = Color(0xFFA09BB8),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    onDismiss()
                                    onOpenWallet()
                                }
                                .testTag("first_recharge_cta")
                        ) {
                            Text(
                                text = "First Recharge",
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFFFF9800), Color(0xFFFF4068))
                                        )
                                    )
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // Combo Qty Pill [1 | 10 | 50 | 100] + Prominent Send Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color(0xFF171625),
                            shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp),
                            modifier = Modifier.border(
                                1.dp,
                                Color(0xFF565378),
                                RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)
                            )
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                listOf(1L, 10L, 50L, 100L).forEach { qty ->
                                    val isActiveQty = selectedQty == qty
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isActiveQty) Color(0xFF474368) else Color.Transparent)
                                            .clickable { selectedQty = qty }
                                            .padding(horizontal = 6.dp, vertical = 5.dp)
                                            .testTag("gift_qty_$qty")
                                    ) {
                                        Text(
                                            text = "$qty",
                                            fontSize = 10.sp,
                                            color = if (isActiveQty) Color.White else Color(0xFFA5A1BD),
                                            fontWeight = if (isActiveQty) FontWeight.ExtraBold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        val isSendingFromBag = selectedTab == "Bag"
                        val sendEnabled = hasValidRecipient &&
                            (if (isSendingFromBag) selectedBagEntry != null else selectedGift != null)
                        Button(
                            onClick = {
                                val target = selectedRecipient ?: return@Button
                                if (isSendingFromBag) {
                                    val (bagGift, availableCount) = selectedBagEntry ?: return@Button
                                    onSendGift(
                                        bagGift,
                                        target.pkSide,
                                        minOf(selectedQty, availableCount).coerceAtLeast(1L),
                                        target.userId,
                                        target.displayName,
                                        true
                                    )
                                } else {
                                    val giftToSend = selectedGift ?: return@Button
                                    onSendGift(
                                        giftToSend,
                                        target.pkSide,
                                        selectedQty,
                                        target.userId,
                                        target.displayName,
                                        false
                                    )
                                }
                            },
                            enabled = sendEnabled,
                            shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSendingFromBag) EmeraldLive else Color(0xFF5D5CF7)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("confirm_send_gift_button")
                        ) {
                            Text(
                                text = if (isSendingFromBag) "Send Free" else "Send",
                                color = if (isSendingFromBag) Color(0xFF042219) else Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LuckyWinCelebrationCard(
    result: LuckyPlayResult,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val accent = if (result.fromBag) EmeraldLive else StarGold
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xF51D113A)),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.5.dp,
                Brush.horizontalGradient(listOf(accent, CyanGlow, StarGold)),
                RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onDismiss)
            .testTag("lucky_win_celebration_card")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            GiftBadge(iconKey = result.giftIconKey, size = 38.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    color = accent,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = when {
                            result.fromBag -> "ROYAL BAG VAULT DROP"
                            else -> result.multiplierLabel.ifBlank { "LUCKY FORTUNE" }
                        },
                        fontFamily = PlusJakartaBodyFamily,
                        color = Color(0xFF140D00),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.5.dp)
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = when {
                        result.fromBag -> "Unleashed Free ${result.quantity}x ${result.giftName}!"
                        result.returnCoins > 0L -> "Lucky Fortune! +${formatter.format(result.returnCoins)} Coins!"
                        else -> "Showered ${result.quantity}x ${result.giftName}!"
                    },
                    fontFamily = OutfitDisplayFamily,
                    fontSize = 13.sp,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (result.backGiftName.isNotBlank()) {
                    Text(
                        text = "🎁 +1 ${result.backGiftName} vaulted to Bag",
                        fontFamily = PlusJakartaBodyFamily,
                        fontSize = 9.5.sp,
                        color = EmeraldLive,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "+${result.xpGained} XP • Vault & Chronicle Updated",
                    fontFamily = PlusJakartaBodyFamily,
                    fontSize = 9.sp,
                    color = CyanGlow
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Filled.Close, contentDescription = "Close Lucky Win", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GiftGalleryDialog(
    currentUser: UserProfile,
    onDismiss: () -> Unit
) {
    val luckyGifts = remember { BUILT_IN_GIFT_CATALOG_ITEMS.filter { it.category == "Lucky" }.take(12) }
    val litCount = luckyGifts.count { it.id in currentUser.unlockedGiftIds }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF1A162B),
        contentColor = Color.White,
        dragHandle = null
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .heightIn(max = 335.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = StarGold, modifier = Modifier.size(16.dp))
                    Text("Gift Gallery ($litCount/12)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                }
                TextButton(onClick = onDismiss, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                    Text("Close", fontSize = 11.sp, color = CyanGlow)
                }
            }
            Text(
                text = "Send Lucky Gifts in a room to light up slots.",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFC4BBE0)
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.heightIn(max = 195.dp)
            ) {
                items(luckyGifts, key = { it.id }) { gift ->
                    val isLit = gift.id in currentUser.unlockedGiftIds
                    Surface(
                        color = if (isLit) Color(0xFF282047) else Color(0xFF141122),
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.border(
                            0.8.dp,
                            if (isLit) EmeraldLive else Color.White.copy(alpha = 0.12f),
                            RoundedCornerShape(9.dp)
                        )
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(5.dp)
                        ) {
                            GiftBadge(iconKey = gift.iconKey, size = 28.dp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = gift.name,
                                fontSize = 8.5.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isLit) "Lit ✓" else "Unlit",
                                fontSize = 8.sp,
                                color = if (isLit) EmeraldLive else Color(0xFF8E88A8),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LuckyGiftTasksDialog(
    currentUser: UserProfile,
    settings: PlatformSettings,
    luckyPlays: List<LuckyPlayRecord>,
    onClaimDailyReward: () -> Unit,
    onDismiss: () -> Unit
) {
    val formatter = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val spentToday = currentUser.effectiveDailyLuckySpent(todayKey)
    val claimedToday = currentUser.isLuckyTaskClaimedToday(todayKey)
    val targetCoins = settings.luckyGiftTasksTargetCoins.coerceAtLeast(100L)
    val rewardCoins = settings.luckyGiftTasksRewardCoins.coerceAtLeast(10L)
    val progress = (spentToday.toFloat() / targetCoins.toFloat()).coerceIn(0f, 1f)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF1A162B),
        contentColor = Color.White,
        dragHandle = null
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .heightIn(max = 340.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocalActivity, contentDescription = null, tint = StarGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Lucky Gift Tasks", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                }
                TextButton(onClick = onDismiss, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                    Text("Close", fontSize = 11.sp, color = Color(0xFFC9C2E3))
                }
            }

            Surface(
                color = Color(0xFF281D46),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(9.dp)
                ) {
                    Text(
                        text = "Daily Reward: +${formatter.format(rewardCoins)} Coins",
                        style = MaterialTheme.typography.labelLarge,
                        color = StarGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Send ${formatter.format(targetCoins)} Lucky coins • ${formatter.format(spentToday)} / ${formatter.format(targetCoins)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD9D3F0)
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        color = StarGold,
                        trackColor = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Plays: ${currentUser.luckyPlaysCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanGlow
                        )
                        Text(
                            text = "Won: ${formatter.format(currentUser.luckyTotalWonCoins)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldLive,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = "Recent Auto-Recorded Lucky Plays",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            if (luckyPlays.isEmpty()) {
                Text(
                    text = "No Lucky Plays recorded today yet.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF9F99B8)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.heightIn(max = 100.dp)
                ) {
                    items(luckyPlays.take(10), key = { it.id }) { play ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${play.quantity}x ${play.giftName} (${formatter.format(play.spentCoins)})",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (play.returnCoins > 0L) "+${formatter.format(play.returnCoins)} Won" else "Recorded",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (play.returnCoins > 0L) StarGold else Color(0xFF8C87A6),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onClaimDailyReward,
                enabled = !claimedToday && spentToday >= targetCoins && settings.luckyPlayEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (claimedToday) EmeraldLive else CoralPulse
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .testTag("claim_daily_lucky_task_button")
            ) {
                Icon(
                    imageVector = if (claimedToday) Icons.Filled.Verified else Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = when {
                        claimedToday -> "Claimed Today"
                        spentToday >= targetCoins -> "Claim +${formatter.format(rewardCoins)}"
                        else -> "Play More"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
