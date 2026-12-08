package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LiveMessage
import com.example.data.model.LuckyPlayResult
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.OutfitDisplayFamily
import com.example.ui.theme.PlusJakartaBodyFamily
import com.example.ui.theme.StarGold
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

const val GIFT_SHOWCASE_DURATION_MS = 6500L

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CenterGiftShowcaseOverlay(
    giftMsg: LiveMessage?,
    luckyResult: LuckyPlayResult?,
    resolvedIconKey: String,
    currentUserDisplayName: String,
    currentUserAvatarUrl: String,
    defaultHostName: String,
    senderFrameId: String = "",
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (giftMsg == null && luckyResult == null) return

    val formatter = remember { NumberFormat.getIntegerInstance(Locale.US) }

    val senderName = giftMsg?.senderName?.ifBlank { currentUserDisplayName }
        ?: currentUserDisplayName.ifBlank { "Fan" }
    val senderAvatarUrl = giftMsg?.senderAvatarUrl?.ifBlank { currentUserAvatarUrl }
        ?: currentUserAvatarUrl
    val recipientName = giftMsg?.recipientName?.ifBlank { defaultHostName }
        ?: defaultHostName.ifBlank { "Host" }
    val giftName = giftMsg?.giftName?.ifBlank { luckyResult?.giftName.orEmpty() }
        ?: luckyResult?.giftName?.ifBlank { "Starlight Gift" }
        ?: "Starlight Gift"
    val giftCount = (giftMsg?.giftCount ?: luckyResult?.quantity ?: 1L).coerceAtLeast(1L)
    val giftCoins = giftMsg?.giftCoins ?: luckyResult?.spentCoins ?: 0L
    val returnCoins = maxOf(giftMsg?.luckyReturnCoins ?: 0L, luckyResult?.returnCoins ?: 0L)
    val multiplierLabel = luckyResult?.multiplierLabel?.ifBlank { giftMsg?.luckyMultiplierLabel.orEmpty() }
        ?: giftMsg?.luckyMultiplierLabel.orEmpty()
    val backGiftName = luckyResult?.backGiftName?.ifBlank { giftMsg?.backGiftName.orEmpty() }
        ?: giftMsg?.backGiftName.orEmpty()
    val xpGained = luckyResult?.xpGained ?: 0L
    val isBagGift = luckyResult?.fromBag == true ||
        giftMsg?.luckyMultiplierLabel.equals("BAG BACK-GIFT", ignoreCase = true) ||
        giftMsg?.text?.contains("Vaulted Bag Drop", ignoreCase = true) == true ||
        giftMsg?.text?.contains("Back-Gift", ignoreCase = true) == true
    val isLuckyWin = returnCoins > 0L || (luckyResult?.isLuckyPlay == true && !isBagGift)

    val showcaseKey = remember(giftMsg?.id, luckyResult?.giftName, luckyResult?.returnCoins, luckyResult?.backGiftName, giftCoins, giftCount) {
        "${giftMsg?.id.orEmpty()}_${luckyResult?.giftName.orEmpty()}_${luckyResult?.returnCoins ?: 0L}_${luckyResult?.backGiftName.orEmpty()}_${giftCoins}_${giftCount}"
    }

    val progress = remember(showcaseKey) { Animatable(0f) }
    LaunchedEffect(showcaseKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = GIFT_SHOWCASE_DURATION_MS.toInt(), easing = LinearEasing)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "center_gift_showcase_fx")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gift_pulse"
    )
    val rayRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gift_rays"
    )

    val primaryColor = when {
        isBagGift -> EmeraldLive
        returnCoins > 0L -> StarGold
        giftCoins >= 500L -> CoralPulse
        else -> StarGold
    }
    val secondaryColor = when {
        isBagGift -> CyanGlow
        returnCoins > 0L -> CoralPulse
        else -> ElectricViolet
    }

    val remainingSeconds = ((1f - progress.value) * (GIFT_SHOWCASE_DURATION_MS / 1000f))
        .coerceIn(0f, GIFT_SHOWCASE_DURATION_MS / 1000f)
    val remainingSecInt = ceil(remainingSeconds.toDouble()).toInt().coerceIn(1, 7)

    val qtyLabel = if (giftCount > 1L) "${giftCount}x " else ""
    val tierBadgeText = when {
        isBagGift -> "ROYAL BAG VAULT DROP • ${remainingSecInt}s"
        returnCoins > 0L && multiplierLabel.isNotBlank() ->
            "LUCKY JACKPOT • ${multiplierLabel.uppercase()} • ${remainingSecInt}s"
        returnCoins > 0L -> "GOLDEN LUCKY FORTUNE • ${remainingSecInt}s"
        backGiftName.isNotBlank() -> "TREASURE BACK-GIFT DROP • ${remainingSecInt}s"
        giftCoins >= 500L -> "GRAND STAGE SHOWER • ${remainingSecInt}s"
        else -> "STARLIGHT GIFT SHOWER • ${remainingSecInt}s"
    }

    val headlineText = when {
        isBagGift -> "$senderName Unleashed $qtyLabel$giftName!"
        returnCoins > 0L -> "Lucky Fortune! +${formatter.format(returnCoins)} Coins!"
        else -> "$senderName Showered $qtyLabel$giftName!"
    }

    val subtitleText = when {
        isBagGift ->
            "Bestowed free from the Royal Back-Gift Vault upon $recipientName"
        returnCoins > 0L && backGiftName.isNotBlank() ->
            "Sent $qtyLabel$giftName to $recipientName • Won Lucky Coins & Vaulted +1 $backGiftName"
        returnCoins > 0L ->
            "Sent $qtyLabel$giftName to $recipientName • Starlight fortune returned on stage"
        backGiftName.isNotBlank() ->
            "Sent $qtyLabel$giftName to $recipientName • Unlocked +1 $backGiftName in Bag"
        else ->
            "Illuminating $recipientName's stage with +${formatter.format(giftCoins)} Starlight Coins"
    }

    val cardTag = if (luckyResult != null) "lucky_win_celebration_card" else "center_gift_showcase_card"

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 360.dp)
    ) {
        Surface(
            color = Color.Transparent,
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.8.dp,
                    brush = Brush.linearGradient(
                        listOf(primaryColor, secondaryColor, StarGold)
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xF21D113A),
                            Color(0xF5120A26),
                            Color(0xF50E071D)
                        )
                    )
                )
                .clickable(onClick = onDismiss)
                .testTag(cardTag)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Animated radial spotlight rays & stardust aura in background
                Canvas(modifier = Modifier.matchParentSize()) {
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.38f

                    rotate(degrees = rayRotation, pivot = Offset(cx, cy)) {
                        val rayCount = 12
                        val maxR = size.maxDimension * 0.72f
                        for (i in 0 until rayCount) {
                            val theta = (i * 360f / rayCount) * (PI / 180.0)
                            val widthRad = 0.10
                            val path = Path().apply {
                                moveTo(cx, cy)
                                lineTo(
                                    cx + (maxR * cos(theta - widthRad)).toFloat(),
                                    cy + (maxR * sin(theta - widthRad)).toFloat()
                                )
                                lineTo(
                                    cx + (maxR * cos(theta + widthRad)).toFloat(),
                                    cy + (maxR * sin(theta + widthRad)).toFloat()
                                )
                                close()
                            }
                            drawPath(
                                path = path,
                                color = (if (i % 2 == 0) primaryColor else secondaryColor)
                                    .copy(alpha = 0.08f + pulse * 0.05f)
                            )
                        }
                    }

                    // Expanding radiance rings
                    for (ring in 0..1) {
                        val phase = ((progress.value * 4.5f) + ring * 0.5f) % 1f
                        drawCircle(
                            color = primaryColor.copy(alpha = (1f - phase) * 0.35f),
                            radius = size.minDimension * (0.14f + phase * 0.24f),
                            center = Offset(cx, cy),
                            style = Stroke(width = (1f - phase) * 4f + 1.5f)
                        )
                    }

                    // Orbiting stardust confetti
                    for (i in 0 until 14) {
                        val orbit = ((rayRotation * 1.6f) + i * (360f / 14f)) * (PI / 180.0)
                        val rx = size.width * (0.28f + (i % 3) * 0.07f)
                        val ry = size.height * (0.22f + (i % 2) * 0.09f)
                        drawCircle(
                            color = when (i % 3) {
                                0 -> StarGold.copy(alpha = 0.85f)
                                1 -> primaryColor.copy(alpha = 0.75f)
                                else -> Color.White.copy(alpha = 0.65f)
                            },
                            radius = if (i % 4 == 0) 4.5f else 2.6f,
                            center = Offset(
                                x = cx + (rx * cos(orbit)).toFloat(),
                                y = cy + (ry * sin(orbit)).toFloat()
                            )
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 14.dp)
                ) {
                    // Top Row: Tier Badge + Dismiss Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            color = primaryColor.copy(alpha = 0.20f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(
                                1.dp,
                                primaryColor.copy(alpha = 0.75f),
                                RoundedCornerShape(50)
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isBagGift) Icons.Filled.Backpack else Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = primaryColor,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = tierBadgeText,
                                    fontFamily = PlusJakartaBodyFamily,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("dismiss_gift_showcase_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .border(0.8.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Close gift showcase",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    // Center Gift Halo & Hero Badge
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .padding(top = 2.dp, bottom = 8.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(76.dp)
                                .scale(1f + pulse * 0.06f)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            primaryColor.copy(alpha = 0.42f),
                                            secondaryColor.copy(alpha = 0.18f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .border(
                                    1.5.dp,
                                    Brush.linearGradient(listOf(primaryColor, StarGold)),
                                    CircleShape
                                )
                        ) {
                            GiftBadge(iconKey = resolvedIconKey, size = 50.dp)
                        }

                        if (giftCount > 1L) {
                            Surface(
                                color = StarGold,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .border(1.5.dp, Color(0xFF140B29), RoundedCornerShape(50))
                            ) {
                                Text(
                                    text = "×$giftCount",
                                    fontFamily = OutfitDisplayFamily,
                                    color = Color(0xFF211200),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Fancy Headline & Modern Celebratory Copy
                    Text(
                        text = headlineText,
                        fontFamily = OutfitDisplayFamily,
                        fontSize = 17.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isBagGift) EmeraldLive else if (isLuckyWin) StarGold else Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = subtitleText,
                        fontFamily = PlusJakartaBodyFamily,
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFE6DDFB),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Sender -> Recipient Spotlight Strip
                    Surface(
                        color = Color.White.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            UserAvatar(
                                avatarUrl = senderAvatarUrl,
                                displayName = senderName,
                                size = 26.dp,
                                frameId = senderFrameId
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = senderName,
                                fontFamily = PlusJakartaBodyFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "gifted to",
                                tint = StarGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = secondaryColor.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = recipientName,
                                    fontFamily = PlusJakartaBodyFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyanGlow,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Modern Award / Bag / XP Pill Row
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isBagGift) {
                            ShowcaseStatPill(
                                label = "FREE BAG VAULT DROP",
                                tint = EmeraldLive
                            )
                        } else if (giftCoins > 0L) {
                            ShowcaseStatPill(
                                label = "+${formatter.format(giftCoins)} Coins",
                                tint = StarGold
                            )
                        }
                        if (returnCoins > 0L) {
                            val multTag = if (multiplierLabel.isNotBlank()) " ($multiplierLabel)" else ""
                            ShowcaseStatPill(
                                label = "Lucky +${formatter.format(returnCoins)}$multTag",
                                tint = EmeraldLive
                            )
                        }
                        if (backGiftName.isNotBlank()) {
                            ShowcaseStatPill(
                                label = "+1 $backGiftName → Bag",
                                tint = CyanGlow
                            )
                        }
                        if (xpGained > 0L) {
                            ShowcaseStatPill(
                                label = "+${formatter.format(xpGained)} XP",
                                tint = ElectricViolet
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 5-7s Animated Countdown Rail
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = (1f - progress.value).coerceIn(0.02f, 1f))
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(primaryColor, secondaryColor, StarGold)
                                    )
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShowcaseStatPill(
    label: String,
    tint: Color
) {
    Surface(
        color = tint.copy(alpha = 0.20f),
        shape = RoundedCornerShape(50),
        modifier = Modifier.border(1.dp, tint.copy(alpha = 0.65f), RoundedCornerShape(50))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontFamily = PlusJakartaBodyFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
