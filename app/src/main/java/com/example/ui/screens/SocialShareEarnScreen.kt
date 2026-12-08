package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DEFAULT_APK_DOWNLOAD_URL
import com.example.data.model.DEFAULT_WEBSITE_SHARE_URL
import com.example.data.model.PlatformSettings
import com.example.data.model.SOCIAL_SHARE_NETWORKS
import com.example.data.model.SocialShareNetwork
import com.example.data.model.UserProfile
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold
import java.net.URLEncoder
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SocialShareEarnScreen(
    currentUser: UserProfile,
    settings: PlatformSettings,
    todayKey: String,
    isAdmin: Boolean,
    onClaimSocialShare: (SocialShareNetwork) -> Unit,
    onSaveShareSettings: (PlatformSettings) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val numberFmt = remember { NumberFormat.getNumberInstance(Locale.US) }

    val websiteUrl = settings.resolvedWebsiteShareUrl()
    val apkUrl = settings.resolvedApkDownloadUrl()
    val rewardPts = settings.socialShareRewardPoints.coerceIn(1L, 100_000L)
    val dailyLimit = settings.socialShareDailyLimit.coerceIn(1L, 20L).toInt()
    val sharedToday = remember(currentUser.lastSocialShareDate, currentUser.sharedSocialPlatformsToday, todayKey) {
        currentUser.effectiveSharedPlatformsToday(todayKey)
    }
    val todayProgress = (sharedToday.size.toFloat() / dailyLimit.toFloat()).coerceIn(0f, 1f)

    val goldCode = currentUser.resolvedGoldCodeId().ifBlank { currentUser.starId }
    val personalReferWebUrl = remember(websiteUrl, goldCode) {
        val cleanBase = websiteUrl.trimEnd('/')
        when {
            goldCode.isBlank() -> websiteUrl
            cleanBase.contains("ref=", ignoreCase = true) -> websiteUrl
            "?" in cleanBase -> "$cleanBase&ref=$goldCode"
            else -> "$cleanBase/?ref=$goldCode"
        }
    }
    val shareMessage = remember(personalReferWebUrl, apkUrl, goldCode) {
        "Join me on Live Star — Watch Video Live, Audio Party Rooms & PK Battles!\n" +
            "Invite Link: $personalReferWebUrl\n" +
            "Download APK: $apkUrl\n" +
            "Invite Gold Code ID: $goldCode"
    }

    var adminEnabled by remember(settings.socialShareEnabled) { mutableStateOf(settings.socialShareEnabled) }
    var adminRewardInput by remember(settings.socialShareRewardPoints) { mutableStateOf(settings.socialShareRewardPoints.toString()) }
    var adminLimitInput by remember(settings.socialShareDailyLimit) { mutableStateOf(settings.socialShareDailyLimit.toString()) }
    var adminWebUrlInput by remember(settings.websiteShareUrl) { mutableStateOf(websiteUrl) }
    var adminApkUrlInput by remember(settings.apkDownloadUrl) { mutableStateOf(apkUrl) }

    fun launchSocialShare(network: SocialShareNetwork) {
        val encodedText = runCatching { URLEncoder.encode(shareMessage, "UTF-8") }.getOrElse { personalReferWebUrl }
        val encodedUrl = runCatching { URLEncoder.encode(personalReferWebUrl, "UTF-8") }.getOrElse { personalReferWebUrl }

        val targetedIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Join Live Star App & Download APK")
            putExtra(Intent.EXTRA_TEXT, shareMessage)
            setPackage(network.packageName)
        }
        val launchedApp = runCatching {
            if (targetedIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(targetedIntent)
                true
            } else {
                false
            }
        }.getOrDefault(false)

        if (!launchedApp) {
            val genericShare = Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Share Live Star on ${network.name}")
                    putExtra(Intent.EXTRA_TEXT, shareMessage)
                },
                "Share on ${network.name} (+$rewardPts Points)"
            )
            val fallbackWebUrl = when (network.id) {
                "facebook", "telegram" -> "${network.webShareBaseUrl}$encodedUrl"
                "whatsapp", "x_twitter" -> "${network.webShareBaseUrl}$encodedText"
                else -> network.webShareBaseUrl
            }
            val chooserOk = runCatching {
                context.startActivity(genericShare)
                true
            }.getOrDefault(false)
            if (!chooserOk) {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(fallbackWebUrl)))
                }
            }
        }

        if (settings.socialShareEnabled && network.id !in sharedToday && sharedToday.size < dailyLimit) {
            onClaimSocialShare(network)
        } else if (network.id in sharedToday) {
            onShowMessage("Shared on ${network.name} again! (+$rewardPts Pts already claimed today)")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .testTag("social_share_earn_screen")
    ) {
        Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 72.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("social_share_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = "Share & Earn +$rewardPts Pts",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Surface(
                            color = StarGold.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "+$rewardPts/Share",
                                style = MaterialTheme.typography.labelSmall,
                                color = StarGold,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Points & Daily Progress Hero Card
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF281353), Color(0xFF5D1EB6), Color(0xFF8E24AA))
                                    )
                                )
                                .padding(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Surface(color = StarGold, shape = CircleShape, modifier = Modifier.size(28.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Stars, contentDescription = null, tint = Color(0xFF251600), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = "Share Live Star Website & APK",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Every network share credits +$rewardPts Coins (+$rewardPts Pts)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFEBD9FF)
                                        )
                                    }
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(color = Color.White.copy(alpha = 0.14f), shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text("Coins / Pts", style = MaterialTheme.typography.labelSmall, color = Color(0xFFE0D2FF))
                                        Text(numberFmt.format(currentUser.coins), fontWeight = FontWeight.ExtraBold, color = StarGold)
                                    }
                                }
                                Surface(color = Color.White.copy(alpha = 0.14f), shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text("Share Points", style = MaterialTheme.typography.labelSmall, color = Color(0xFFE0D2FF))
                                        Text(numberFmt.format(currentUser.socialSharePointsTotal), fontWeight = FontWeight.ExtraBold, color = CyanGlow)
                                    }
                                }
                                Surface(color = Color.White.copy(alpha = 0.14f), shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text("Today", style = MaterialTheme.typography.labelSmall, color = Color(0xFFE0D2FF))
                                        Text("${sharedToday.size}/$dailyLimit", fontWeight = FontWeight.ExtraBold, color = EmeraldLive)
                                    }
                                }
                            }

                            LinearProgressIndicator(
                                progress = { todayProgress },
                                color = StarGold,
                                trackColor = Color.White.copy(alpha = 0.22f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }

                // Website & Direct APK Download Link Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("social_share_apk_card")
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.Android, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(15.dp))
                                Text("Website & Direct APK Download Link", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.padding(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Icon(Icons.Filled.Language, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(13.dp))
                                        Text("Personal Refer Website Link:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        text = personalReferWebUrl,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyanGlow,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Icon(Icons.Filled.Download, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(13.dp))
                                        Text("APK Download Link:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        text = apkUrl,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EmeraldLive,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("social_share_apk_url_text")
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(personalReferWebUrl))
                                        onShowMessage("Personal referral website link copied!")
                                    },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(1f).height(38.dp).testTag("copy_website_ref_link_button")
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Copy Ref", fontSize = 11.sp, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(apkUrl))
                                        onShowMessage("APK download link copied!")
                                    },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(1f).height(38.dp).testTag("copy_apk_link_button")
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Copy APK", fontSize = 11.sp, maxLines = 1)
                                }
                                Button(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl)))
                                        }.onFailure {
                                            clipboard.setText(AnnotatedString(apkUrl))
                                            onShowMessage("APK link copied to clipboard.")
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = Color(0xFF0A1D14)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(1f).height(38.dp).testTag("download_apk_button")
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Download APK", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                // Social Media Networks List
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Social Media Networks (+$rewardPts Coins Each)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (!settings.socialShareEnabled) {
                            Text(
                                text = "Paused by Admin",
                                style = MaterialTheme.typography.labelSmall,
                                color = CoralPulse,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                items(SOCIAL_SHARE_NETWORKS, key = { it.id }) { network ->
                    val claimedToday = network.id in sharedToday
                    val limitReached = sharedToday.size >= dailyLimit
                    val accentColor = Color(network.accentHex)

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = if (claimedToday) EmeraldLive.copy(alpha = 0.55f) else accentColor.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .testTag("social_network_card_${network.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                        ) {
                            Surface(
                                color = accentColor,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = network.shortBadge,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(
                                        text = network.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        color = if (claimedToday) EmeraldLive.copy(alpha = 0.18f) else StarGold.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = if (claimedToday) "Claimed" else "+$rewardPts Pts",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (claimedToday) EmeraldLive else StarGold,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = network.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Button(
                                onClick = { launchSocialShare(network) },
                                enabled = settings.socialShareEnabled && (!limitReached || claimedToday),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (claimedToday) EmeraldLive.copy(alpha = 0.25f) else accentColor,
                                    contentColor = if (claimedToday) EmeraldLive else Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .height(34.dp)
                                    .testTag("social_share_btn_${network.id}")
                            ) {
                                Icon(
                                    imageVector = if (claimedToday) Icons.Filled.CheckCircle else Icons.Filled.Share,
                                    contentDescription = "Share on ${network.name}",
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = if (claimedToday) "Shared" else "+$rewardPts",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // Inline Admin Share & APK Config Panel
                if (isAdmin) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_inline_share_settings_card")
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Admin: Share Points & APK Link Setting", fontWeight = FontWeight.Bold, color = StarGold)
                                    Switch(checked = adminEnabled, onCheckedChange = { adminEnabled = it })
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = adminRewardInput,
                                        onValueChange = { adminRewardInput = it.filter { ch -> ch.isDigit() } },
                                        label = { Text("Points / Share") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = adminLimitInput,
                                        onValueChange = { adminLimitInput = it.filter { ch -> ch.isDigit() } },
                                        label = { Text("Daily Limit") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedTextField(
                                    value = adminWebUrlInput,
                                    onValueChange = { adminWebUrlInput = it },
                                    label = { Text("Website Share URL") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = adminApkUrlInput,
                                    onValueChange = { adminApkUrlInput = it },
                                    label = { Text("APK Download Link") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        onSaveShareSettings(
                                            settings.copy(
                                                socialShareEnabled = adminEnabled,
                                                socialShareRewardPoints = (adminRewardInput.toLongOrNull() ?: 100L).coerceIn(1L, 100_000L),
                                                socialShareDailyLimit = (adminLimitInput.toLongOrNull() ?: 8L).coerceIn(1L, 20L),
                                                websiteShareUrl = adminWebUrlInput.trim().ifBlank { DEFAULT_WEBSITE_SHARE_URL },
                                                apkDownloadUrl = adminApkUrlInput.trim().ifBlank { DEFAULT_APK_DOWNLOAD_URL }
                                            )
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                    modifier = Modifier.fillMaxWidth().height(46.dp).testTag("admin_save_inline_share_settings")
                                ) {
                                    Text("Save Share & APK Settings", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
