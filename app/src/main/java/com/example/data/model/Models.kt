package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.security.MessageDigest

fun stepXpForLevel(level: Long): Long {
    val lv = level.coerceIn(1L, 500L)
    return when {
        lv == 1L -> 2_500L
        lv == 2L -> 3_500L
        lv == 3L -> 5_000L
        lv == 4L -> 7_000L
        lv == 5L -> 12_000L
        lv == 6L -> 18_000L
        lv == 7L -> 26_000L
        lv == 8L -> 36_000L
        lv == 9L -> 50_000L
        lv in 10L..14L -> 75_000L + ((lv - 10L) * 35_000L)
        else -> {
            val band = lv / 5L
            val pos = lv % 5L
            val b = band - 3L
            val bandStart = 280_000L + (b * 250_000L) + (b * b * 120_000L)
            val perLevelStep = 65_000L + (b * 45_000L)
            bandStart + (pos * perLevelStep)
        }
    }
}

fun cumulativeXpForLevel(level: Long): Long {
    val target = level.coerceIn(1L, 500L)
    if (target <= 1L) return 0L
    var total = 0L
    var lv = 1L
    while (lv < target) {
        total += stepXpForLevel(lv)
        lv++
    }
    return total
}

fun levelFromXp(xp: Long): Long {
    val safeXp = xp.coerceAtLeast(0L)
    var total = 0L
    var lv = 1L
    while (lv < 500L) {
        val nextStep = stepXpForLevel(lv)
        if (safeXp < total + nextStep) break
        total += nextStep
        lv++
    }
    return lv
}

fun stepPointsForLevel(level: Long): Long = stepXpForLevel(level) * 10L

fun cumulativePointsForLevel(level: Long): Long = cumulativeXpForLevel(level) * 10L

fun levelFromPoints(points: Long): Long = levelFromXp(points.coerceAtLeast(0L) / 10L)

fun levelTierLabel(level: Long): String = when {
    level <= 5L -> "Normal Tier (Lv.1-5)"
    level <= 10L -> "Difficult Tier (Lv.6-10)"
    level <= 15L -> "Hard Tier (Lv.11-15)"
    level <= 20L -> "Master Tier (Lv.16-20)"
    else -> "Legend Tier (Lv.21+)"
}

fun generateGoldNumberForUid(uid: String): String {
    val clean = uid.trim()
    if (clean.isBlank()) return "0000000"
    val bytes = MessageDigest.getInstance("SHA-256").digest(clean.toByteArray(Charsets.UTF_8))
    val raw = ((bytes[0].toLong() and 0x7FL) shl 24) or
        ((bytes[1].toLong() and 0xFFL) shl 16) or
        ((bytes[2].toLong() and 0xFFL) shl 8) or
        (bytes[3].toLong() and 0xFFL)
    val sevenDigits = 1_000_000L + (raw % 9_000_000L)
    return sevenDigits.toString()
}

fun generateGoldCodeIdForUid(uid: String): String =
    if (uid.trim().isBlank()) "" else "GOLD-${generateGoldNumberForUid(uid)}"

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val starId: String = "",
    val goldCodeId: String = "",
    val displayName: String = "",
    val username: String = "",
    val gender: String = "",
    val userLevel: Long = 1L,
    val hostVerified: Boolean = false,
    val faceVerified: Boolean = false,
    val hostPhoneVerified: Boolean = false,
    val originalLivePhotoUrl: String = "",
    val hostCityCountry: String = "",
    val bio: String = "",
    val avatarUrl: String = "",
    val galleryPhotos: List<String> = emptyList(),
    val online: Boolean = true,
    val accountStatus: String = "ACTIVE",
    val role: String = "USER",
    val agencyId: String = "",
    val coins: Long = 0L,
    val diamonds: Long = 0L,
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    val totalGiftsSent: Long = 0L,
    val totalGiftsReceived: Long = 0L,
    val preferredLanguage: String = "en",
    val darkModeEnabled: Boolean = true,
    val dailyLiveMinutes: Long = 0L,
    val dailyPartyMinutes: Long = 0L,
    val lastRewardDate: String = "",
    val lastLiveRewardClaimDate: String = "",
    val lastPartyRewardClaimDate: String = "",
    val lastPkRewardClaimDate: String = "",
    val todayTaskCoins: Long = 0L,
    val weeklyTaskCoins: Long = 0L,
    val monthlyLiveMinutes: Long = 0L,
    val activeLiveMonthsCompleted: Long = 0L,
    val referredByUserId: String = "",
    val referredByStarId: String = "",
    val xpPoints: Long = 0L,
    val unlockedGiftIds: List<String> = emptyList(),
    val luckyPlaysCount: Long = 0L,
    val luckyTotalWonCoins: Long = 0L,
    val dailyLuckyGiftSpentCoins: Long = 0L,
    val lastLuckyTaskClaimDate: String = "",
    val bagGiftCounts: Map<String, Long> = emptyMap(),
    val ownedShopItemIds: List<String> = emptyList(),
    val equippedRideId: String = "",
    val equippedFrameId: String = "",
    val activeLiveRoomId: String = "",
    val activeAudioRoomId: String = "",
    val lastSocialShareDate: String = "",
    val sharedSocialPlatformsToday: List<String> = emptyList(),
    val totalSocialShares: Long = 0L,
    val socialSharePointsTotal: Long = 0L,
    val pkWinsCount: Long = 0L,
    val pkLossesCount: Long = 0L,
    val pkTotalPoints: Long = 0L,
    val wealthPoints: Long = 0L,
    val livePoints: Long = 0L,
    val nameChangeCount: Long = 0L,
    val lastVisitorBoxClaimAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val NAME_CHANGE_FEE_COINS = 10_000L
        const val VISITOR_BOX_REWARD_COINS = 40L
        const val VISITOR_BOX_WAIT_SECONDS = 300L
    }

    fun nextNameChangeFeeCoins(): Long =
        if (nameChangeCount <= 0L) 0L else NAME_CHANGE_FEE_COINS

    fun hasFreeNameChangeLeft(): Boolean = nameChangeCount <= 0L

    fun resolvedGoldCodeId(): String =
        goldCodeId.trim().ifBlank {
            when {
                starId.startsWith("GOLD-", ignoreCase = true) -> starId.trim().uppercase()
                userId.isNotBlank() -> generateGoldCodeIdForUid(userId)
                else -> starId.trim()
            }
        }

    fun goldNumericCode(): String =
        resolvedGoldCodeId().filter { it.isDigit() }.ifBlank { resolvedGoldCodeId() }

    fun totalBagGiftsCount(): Long =
        bagGiftCounts.values.sumOf { it.coerceAtLeast(0L) }
    fun effectiveDailyLiveMinutes(todayKey: String): Long =
        if (lastRewardDate == todayKey) dailyLiveMinutes.coerceAtLeast(0L) else 0L

    fun effectiveDailyPartyMinutes(todayKey: String): Long =
        if (lastRewardDate == todayKey) dailyPartyMinutes.coerceAtLeast(0L) else 0L

    fun effectiveTodayTaskCoins(todayKey: String): Long =
        if (lastRewardDate == todayKey) todayTaskCoins.coerceAtLeast(0L) else 0L

    fun effectiveDailyLuckySpent(todayKey: String): Long =
        if (lastRewardDate == todayKey) dailyLuckyGiftSpentCoins.coerceAtLeast(0L) else 0L

    fun isLuckyTaskClaimedToday(todayKey: String): Boolean =
        lastLuckyTaskClaimDate == todayKey

    fun effectiveSharedPlatformsToday(todayKey: String): List<String> =
        if (lastSocialShareDate == todayKey) sharedSocialPlatformsToday else emptyList()

    fun isLiveRewardClaimedToday(todayKey: String): Boolean =
        lastLiveRewardClaimDate == todayKey

    fun isPartyRewardClaimedToday(todayKey: String): Boolean =
        lastPartyRewardClaimDate == todayKey

    fun isPkRewardClaimedToday(todayKey: String): Boolean =
        lastPkRewardClaimDate == todayKey

    fun wealthXp(): Long = wealthPoints.coerceAtLeast(0L)

    fun wealthLevel(): Long = levelFromPoints(wealthXp()).coerceIn(1L, 500L)

    fun wealthStepForCurrentLevel(): Long = stepPointsForLevel(wealthLevel())

    fun wealthIntoCurrentLevel(): Long {
        val lv = wealthLevel()
        return (wealthXp() - cumulativePointsForLevel(lv)).coerceIn(0L, stepPointsForLevel(lv))
    }

    fun wealthNeededForNextLevel(): Long =
        (wealthStepForCurrentLevel() - wealthIntoCurrentLevel()).coerceAtLeast(1L)

    fun wealthProgressFraction(): Float {
        val step = wealthStepForCurrentLevel().coerceAtLeast(1L)
        return (wealthIntoCurrentLevel().toFloat() / step.toFloat()).coerceIn(0f, 1f)
    }

    fun liveXp(): Long = maxOf(livePoints.coerceAtLeast(0L), diamonds.coerceAtLeast(0L))

    fun liveLevel(): Long = levelFromPoints(liveXp()).coerceIn(1L, 500L)

    fun liveStepForCurrentLevel(): Long = stepPointsForLevel(liveLevel())

    fun liveIntoCurrentLevel(): Long {
        val lv = liveLevel()
        return (liveXp() - cumulativePointsForLevel(lv)).coerceIn(0L, stepPointsForLevel(lv))
    }

    fun liveNeededForNextLevel(): Long =
        (liveStepForCurrentLevel() - liveIntoCurrentLevel()).coerceAtLeast(1L)

    fun liveProgressFraction(): Float {
        val step = liveStepForCurrentLevel().coerceAtLeast(1L)
        return (liveIntoCurrentLevel().toFloat() / step.toFloat()).coerceIn(0f, 1f)
    }

    fun totalXp(): Long =
        xpPoints.coerceAtLeast(0L) + (liveXp() / 10L)

    fun effectiveLevel(): Long =
        maxOf(
            userLevel.coerceIn(1L, 500L),
            levelFromXp(totalXp()),
            wealthLevel(),
            liveLevel()
        ).coerceIn(1L, 500L)

    fun xpStepForCurrentLevel(): Long = stepXpForLevel(effectiveLevel())

    fun xpIntoCurrentLevel(): Long {
        val lv = effectiveLevel()
        return (totalXp() - cumulativeXpForLevel(lv)).coerceIn(0L, stepXpForLevel(lv))
    }

    fun xpNeededForNextLevel(): Long =
        (xpStepForCurrentLevel() - xpIntoCurrentLevel()).coerceAtLeast(1L)

    fun levelProgressFraction(): Float {
        val step = xpStepForCurrentLevel().coerceAtLeast(1L)
        return (xpIntoCurrentLevel().toFloat() / step.toFloat()).coerceIn(0f, 1f)
    }

    fun evaluateLiveEligibility(): LiveEligibilityStatus {
        val level = effectiveLevel()
        val isFemale = gender.equals("FEMALE", ignoreCase = true)
        val isMale = gender.equals("MALE", ignoreCase = true)
        val isGenderSelected = isFemale || isMale
        val requiredLevel = if (isFemale) 0L else 5L
        val levelUnlocked = if (isFemale) true else (isMale && level >= 5L)
        val hasProfileDetails = isGenderSelected && username.trim().length >= 3 && displayName.trim().length >= 2
        val hasOriginalPhoto = originalLivePhotoUrl.isNotBlank()
        val hasFace = faceVerified
        val verifiedAll = hasProfileDetails && hasOriginalPhoto && hasFace
        val canGoLive = verifiedAll && levelUnlocked
        return LiveEligibilityStatus(
            isGenderSelected = isGenderSelected,
            isFemale = isFemale,
            effectiveLevel = level,
            requiredLevel = requiredLevel,
            isLevelUnlocked = levelUnlocked,
            hasUsernameAndDetails = hasProfileDetails,
            hasOriginalLivePhoto = hasOriginalPhoto,
            hasFaceVerified = hasFace,
            isFullyVerified = verifiedAll,
            canGoLiveNow = canGoLive
        )
    }

    fun evaluatePartyRoomEligibility(seatCount: Int): PartyRoomEligibilityStatus {
        val level = effectiveLevel()
        val isFemale = gender.equals("FEMALE", ignoreCase = true)
        val isAdmin = role.equals("ADMIN", ignoreCase = true)
        val required = if (isFemale) 0L else requiredLevelForAudioRoomSeats(seatCount)
        val unlocked = isFemale || isAdmin || level >= required
        val reason = if (unlocked) {
            ""
        } else {
            "Level $required is required for men to open a $seatCount-seat Audio Room (Current: Lv. $level / $required). Women enter & host without level limits."
        }
        return PartyRoomEligibilityStatus(
            seatCount = seatCount,
            effectiveLevel = level,
            requiredLevel = required,
            isUnlocked = unlocked,
            blockReason = reason
        )
    }
}

@Keep
data class PartyRoomEligibilityStatus(
    val seatCount: Int,
    val effectiveLevel: Long,
    val requiredLevel: Long,
    val isUnlocked: Boolean,
    val blockReason: String
)

@Keep
data class LiveEligibilityStatus(
    val isGenderSelected: Boolean,
    val isFemale: Boolean,
    val effectiveLevel: Long,
    val requiredLevel: Long,
    val isLevelUnlocked: Boolean,
    val hasUsernameAndDetails: Boolean,
    val hasOriginalLivePhoto: Boolean,
    val hasFaceVerified: Boolean,
    val isFullyVerified: Boolean,
    val canGoLiveNow: Boolean
) {
    fun blockReason(): String = when {
        !isGenderSelected -> "Select Woman or Man and complete Host Verification first for Video Live."
        !isFemale && !isLevelUnlocked -> "Video Live is locked for Men until Level 5 (Current: Lv. $effectiveLevel / 5). Party Rooms 4-30 seats are open now!"
        !hasUsernameAndDetails -> "Add your @username and creator profile details first."
        !hasOriginalLivePhoto -> "Add your Original / Clear Photo for live streaming."
        !hasFaceVerified -> "Complete Face Verification using the live camera check."
        else -> "Complete Host Verification to go Video LIVE."
    }
}

@Keep
@IgnoreExtraProperties
data class UserPrivateInfo(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val payoutMethod: String = "",
    val payoutAccount: String = "",
    val payoutAccountTitle: String = "",
    val bankName: String = "",
    val verifiedPhoneNumber: String = "",
    val payoutVerified: Boolean = false,
    val jazzCashNumber: String = "",
    val jazzCashName: String = "",
    val easyPaisaNumber: String = "",
    val easyPaisaName: String = "",
    val bankAccountNumber: String = "",
    val bankAccountName: String = "",
    val binanceUsdtAddress: String = "",
    val binanceUsdtName: String = "",
    val binanceUsdtNetwork: String = "",
    val faceVerificationUri: String = "",
    @ServerTimestamp val payoutVerifiedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedJazzCashNumber(): String =
        jazzCashNumber.ifBlank { if (payoutMethod.equals("JazzCash", ignoreCase = true)) payoutAccount else "" }

    fun resolvedJazzCashName(): String =
        jazzCashName.ifBlank { if (payoutMethod.equals("JazzCash", ignoreCase = true)) payoutAccountTitle else "" }

    fun resolvedEasyPaisaNumber(): String =
        easyPaisaNumber.ifBlank { if (payoutMethod.equals("EasyPaisa", ignoreCase = true)) payoutAccount else "" }

    fun resolvedEasyPaisaName(): String =
        easyPaisaName.ifBlank { if (payoutMethod.equals("EasyPaisa", ignoreCase = true)) payoutAccountTitle else "" }

    fun resolvedBankName(): String =
        bankName.takeIf { it.isNotBlank() && it !in listOf("TRC20", "BEP20", "ERC20", "Binance Pay ID") } ?: ""

    fun resolvedBankAccountNumber(): String =
        bankAccountNumber.ifBlank { if (payoutMethod.equals("Bank Account", ignoreCase = true)) payoutAccount else "" }

    fun resolvedBankAccountName(): String =
        bankAccountName.ifBlank { if (payoutMethod.equals("Bank Account", ignoreCase = true)) payoutAccountTitle else "" }

    fun resolvedBinanceUsdtAddress(): String =
        binanceUsdtAddress.ifBlank { if (payoutMethod.equals("Binance USDT", ignoreCase = true)) payoutAccount else "" }

    fun resolvedBinanceUsdtName(): String =
        binanceUsdtName.ifBlank { if (payoutMethod.equals("Binance USDT", ignoreCase = true)) payoutAccountTitle else "" }

    fun resolvedBinanceUsdtNetwork(): String =
        binanceUsdtNetwork.ifBlank {
            if (payoutMethod.equals("Binance USDT", ignoreCase = true) && bankName.isNotBlank()) bankName else "TRC20"
        }

    fun hasSavedMethod(method: String): Boolean = when (method) {
        "JazzCash" -> resolvedJazzCashNumber().isNotBlank()
        "EasyPaisa" -> resolvedEasyPaisaNumber().isNotBlank()
        "Bank Account" -> resolvedBankAccountNumber().isNotBlank() && resolvedBankName().isNotBlank()
        "Binance USDT" -> resolvedBinanceUsdtAddress().isNotBlank()
        else -> false
    }

    fun hasAnySavedPayout(): Boolean =
        hasSavedMethod("JazzCash") ||
            hasSavedMethod("EasyPaisa") ||
            hasSavedMethod("Bank Account") ||
            hasSavedMethod("Binance USDT") ||
            (payoutVerified && payoutAccount.isNotBlank())

    fun titleForMethod(method: String): String = when (method) {
        "JazzCash" -> resolvedJazzCashName()
        "EasyPaisa" -> resolvedEasyPaisaName()
        "Bank Account" -> resolvedBankAccountName()
        "Binance USDT" -> resolvedBinanceUsdtName()
        else -> payoutAccountTitle
    }

    fun withdrawalAccountStringFor(method: String): String = when (method) {
        "JazzCash" -> listOf(resolvedJazzCashNumber(), resolvedJazzCashName())
            .filter { it.isNotBlank() }
            .joinToString(" • ")
        "EasyPaisa" -> listOf(resolvedEasyPaisaNumber(), resolvedEasyPaisaName())
            .filter { it.isNotBlank() }
            .joinToString(" • ")
        "Bank Account" -> listOf(resolvedBankName(), resolvedBankAccountNumber(), resolvedBankAccountName())
            .filter { it.isNotBlank() }
            .joinToString(" • ")
        "Binance USDT" -> listOf(
            resolvedBinanceUsdtAddress().takeIf { it.isNotBlank() }?.let { "${resolvedBinanceUsdtNetwork()}: $it" }.orEmpty(),
            resolvedBinanceUsdtName()
        ).filter { it.isNotBlank() }.joinToString(" • ")
        else -> ""
    }
}

@Keep
@IgnoreExtraProperties
data class LiveRoom(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val hostStarId: String = "",
    val hostAvatarUrl: String = "",
    val hostCoverPhotoUrl: String = "",
    val title: String = "",
    val category: String = "Music",
    val coverKey: String = "stage",
    val roomType: String = "LIVE",
    val status: String = "LIVE",
    val viewerCount: Long = 1L,
    val totalDiamondsEarned: Long = 0L,
    val maxGuestSeats: Long = 4L,
    val crownSeatCount: Long = 0L,
    val mutedUserIds: List<String> = emptyList(),
    val blockedUserIds: List<String> = emptyList(),
    val moderatorIds: List<String> = emptyList(),
    val kickedUntilByUser: Map<String, Long> = emptyMap(),
    val hostPkWins: Long = 0L,
    val hostPkLosses: Long = 0L,
    val pkMatchesPlayed: Long = 0L,
    val pkActive: Boolean = false,
    val pkMode: String = "",
    val pkOpponentId: String = "",
    val pkOpponentName: String = "",
    val pkOpponentAvatarUrl: String = "",
    val pkOpponentRoomId: String = "",
    val pkLabel: String = "",
    val pkLeftScore: Long = 0L,
    val pkRightScore: Long = 0L,
    val pkLeftLikes: Long = 0L,
    val pkLeftDislikes: Long = 0L,
    val pkRightLikes: Long = 0L,
    val pkRightDislikes: Long = 0L,
    val pkUserReactions: Map<String, String> = emptyMap(),
    val pkEndsAtMillis: Long = 0L,
    val hostMicMuted: Boolean = false,
    val hostCameraEnabled: Boolean = false,
    val roomLocked: Boolean = false,
    val roomPassword: String = "",
    val privateTwoUserOnly: Boolean = false,
    val unlockedUserIds: List<String> = emptyList(),
    val requireHostSeatApproval: Boolean = false,
    val approvedSeatUserIds: List<String> = emptyList(),
    val allowAudienceGifts: Boolean = true,
    val invisibleSpectators: Boolean = false,
    val momiSpeaksInPublicChat: Boolean = true,
    val liveAssistantName: String = "Star Assistant",
    val liveEventTitle: String = "",
    val streamQuality: String = "HD 720p",
    val streamIntroduction: String = "",
    val speechFilterMode: String = "Natural",
    val noiseSuppression: Boolean = true,
    val autoGreetingSpeech: Boolean = false,
    @ServerTimestamp val startedAt: Timestamp? = null,
    @ServerTimestamp val endedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun activeKickUntilMillis(userId: String, nowMillis: Long = System.currentTimeMillis()): Long =
        (kickedUntilByUser[userId] ?: 0L).takeIf { it > nowMillis } ?: 0L

    fun toMoreOptions(): RoomMoreOptions = RoomMoreOptions(
        allowAudienceGifts = allowAudienceGifts,
        invisibleSpectators = invisibleSpectators,
        momiSpeaksInPublicChat = momiSpeaksInPublicChat,
        liveAssistantName = liveAssistantName,
        liveEventTitle = liveEventTitle,
        streamQuality = streamQuality,
        streamIntroduction = streamIntroduction,
        speechFilterMode = speechFilterMode,
        noiseSuppression = noiseSuppression,
        autoGreetingSpeech = autoGreetingSpeech
    )
}

enum class RoomKickOption(
    val label: String,
    val subtitle: String,
    val durationMillis: Long,
    val isPermanent: Boolean = false
) {
    KICK_NOW(
        label = "Kick Out Now",
        subtitle = "Remove user from room immediately",
        durationMillis = 15_000L,
        isPermanent = false
    ),
    THIRTY_MINUTES(
        label = "Out for 30 Minutes",
        subtitle = "User cannot re-enter for 30 minutes",
        durationMillis = 30L * 60_000L,
        isPermanent = false
    ),
    TWENTY_FOUR_HOURS(
        label = "Out for 24 Hours",
        subtitle = "User cannot re-enter for 24 hours",
        durationMillis = 24L * 60L * 60_000L,
        isPermanent = false
    ),
    PERMANENT(
        label = "Permanent Block",
        subtitle = "Permanently blocked until you Allow Back",
        durationMillis = 0L,
        isPermanent = true
    )
}

@Keep
data class RoomMoreOptions(
    val allowAudienceGifts: Boolean = true,
    val invisibleSpectators: Boolean = false,
    val momiSpeaksInPublicChat: Boolean = true,
    val liveAssistantName: String = "Star Assistant",
    val liveEventTitle: String = "",
    val streamQuality: String = "HD 720p",
    val streamIntroduction: String = "",
    val speechFilterMode: String = "Natural",
    val noiseSuppression: Boolean = true,
    val autoGreetingSpeech: Boolean = false
)

fun generateAutoRoomPassword(length: Int = 6): String {
    val digits = "0123456789"
    return buildString {
        repeat(length.coerceIn(4, 12)) {
            append(digits.random())
        }
    }
}

@Keep
@IgnoreExtraProperties
data class LiveMessage(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderStarId: String = "",
    val senderAvatarUrl: String = "",
    val text: String = "",
    val messageType: String = "CHAT",
    val giftId: String = "",
    val giftName: String = "",
    val giftCoins: Long = 0L,
    val giftCount: Long = 1L,
    val luckyReturnCoins: Long = 0L,
    val luckyMultiplierLabel: String = "",
    val backGiftName: String = "",
    val recipientId: String = "",
    val recipientName: String = "",
    val pkSide: String = "",
    val entryRideId: String = "",
    val entryRideName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GuestSeat(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val seatIndex: Long = 0L,
    val guestId: String = "",
    val guestName: String = "",
    val guestAvatarUrl: String = "",
    val seatStatus: String = "OPEN",
    val micMuted: Boolean = false,
    val cameraEnabled: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveAudioCall(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val callerId: String = "",
    val callerName: String = "",
    val callerStarId: String = "",
    val callerAvatarUrl: String = "",
    val callStatus: String = "RINGING",
    val micMuted: Boolean = false,
    val hostEnabled: Boolean = false,
    val requestedSeatId: String = "",
    val requestedSeatIndex: Long = -1L,
    @ServerTimestamp val requestedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VirtualGift(
    @DocumentId val id: String = "",
    val name: String = "",
    val category: String = "Gift",
    val coinPrice: Long = 10L,
    val diamondValue: Long = 8L,
    val iconKey: String = "rose",
    val luckyReturnEnabled: Boolean = false,
    val unlit: Boolean = false,
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RechargePackage(
    @DocumentId val id: String = "",
    val title: String = "",
    val coins: Long = 100L,
    val bonusCoins: Long = 0L,
    val priceUsd: Double = 0.99,
    val badge: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val counterpartyId: String = "",
    val roomId: String = "",
    val type: String = "RECHARGE",
    val coinsDelta: Long = 0L,
    val diamondsDelta: Long = 0L,
    val amountUsd: Double = 0.0,
    val description: String = "",
    val status: String = "COMPLETED",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val diamondsAmount: Long = 0L,
    val grossUsd: Double = 0.0,
    val feeUsd: Double = 1.0,
    val payoutUsd: Double = 0.0,
    val payoutInr: Double = 0.0,
    val payoutMethod: String = "Bank Transfer",
    val payoutAccount: String = "",
    val status: String = "PENDING",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DepositRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userStarId: String = "",
    val packageId: String = "",
    val packageTitle: String = "",
    val coins: Long = 0L,
    val bonusCoins: Long = 0L,
    val priceUsd: Double = 0.0,
    val amountInr: Long = 0L,
    val paymentMethod: String = "JazzCash",
    val receiverName: String = "Nash",
    val receiverAccount: String = "",
    val receiverMerchantId: String = "",
    val cidNumber: String = "",
    val senderPhone: String = "",
    val screenshotUrl: String = "",
    val status: String = "PENDING",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Agency(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val name: String = "",
    val description: String = "",
    val inviteCode: String = "",
    val commissionRatePercent: Long = 10L,
    val totalEarningsDiamonds: Long = 0L,
    val hostCount: Long = 1L,
    val status: String = "ACTIVE",
    val shiftTiming: String = "Flexible (8:00 PM - 11:00 PM PKT)",
    val dailyTargetMinutes: Long = 60L,
    val monthlyTargetHours: Long = 30L,
    val minHostLevel: Long = 1L,
    val requirements: String = "Verified Face & Phone • Active Daily Live",
    val inviteLink: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun Agency.resolvedInviteLink(): String =
    inviteLink.ifBlank { "https://livestar.app/agency?code=${inviteCode}" }

@Keep
@IgnoreExtraProperties
data class AgencyPost(
    @DocumentId val id: String = "",
    val agencyId: String = "",
    val agencyName: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "HOST_RECRUIT",
    val commissionPercent: Long = 10L,
    val shiftTiming: String = "8:00 PM - 11:00 PM PKT",
    val dailyTargetMinutes: Long = 60L,
    val monthlyTargetHours: Long = 30L,
    val minLevel: Long = 1L,
    val maxSlots: Long = 20L,
    val applicantsCount: Long = 0L,
    val inviteCode: String = "",
    val inviteLink: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun AgencyPost.resolvedInviteLink(): String =
    inviteLink.ifBlank { "https://livestar.app/agency?code=${inviteCode}&post=${id}" }

@Keep
@IgnoreExtraProperties
data class AgencyApplication(
    @DocumentId val id: String = "",
    val agencyId: String = "",
    val agencyName: String = "",
    val ownerId: String = "",
    val postId: String = "",
    val postTitle: String = "",
    val applicantId: String = "",
    val applicantName: String = "",
    val applicantStarId: String = "",
    val applicantAvatarUrl: String = "",
    val applicantLevel: Long = 1L,
    val applicantGender: String = "",
    val applicantHostVerified: Boolean = false,
    val applicantDailyLiveMinutes: Long = 0L,
    val applicantMonthlyLiveMinutes: Long = 0L,
    val appliedViaLink: String = "",
    val message: String = "",
    val preferredTiming: String = "8:00 PM - 11:00 PM PKT",
    val status: String = "PENDING",
    val reviewedByUid: String = "",
    val reviewedByName: String = "",
    val reviewNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AgencyInvitation(
    @DocumentId val id: String = "",
    val agencyId: String = "",
    val agencyName: String = "",
    val ownerId: String = "",
    val targetUserId: String = "",
    val targetUserName: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FollowRelation(
    @DocumentId val id: String = "",
    val followerId: String = "",
    val followerName: String = "",
    val targetId: String = "",
    val targetName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val recipientId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "SYSTEM",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DirectConversation(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val participantAvatars: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    val lastSenderId: String = "",
    val unreadByUser: Map<String, Long> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DirectMessage(
    @DocumentId val id: String = "",
    val conversationId: String = "",
    val participantIds: List<String> = emptyList(),
    val senderId: String = "",
    val senderName: String = "",
    val recipientId: String = "",
    val text: String = "",
    val messageType: String = "TEXT",
    val giftId: String = "",
    val giftName: String = "",
    val giftCoins: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PromoBanner(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val actionRoute: String = "discover",
    val imageKey: String = "stage",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReportTicket(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val targetId: String = "",
    val targetType: String = "SUPPORT",
    val reason: String = "",
    val details: String = "",
    val status: String = "OPEN",
    val adminReply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlatformSettings(
    @DocumentId val id: String = "",
    val defaultAgencyCommissionPercent: Long = 10L,
    val platformFeePercent: Long = 20L,
    val minWithdrawalDiamonds: Long = 100_000L,
    val maxWithdrawalDiamonds: Long = 100_000L,
    val usdToInrRate: Long = 270L,
    val withdrawalFeeUsd: Double = 1.0,
    val paymentGatewayLabel: String = "JazzCash • EasyPaisa • Bank • Binance USDT",
    val paymentGatewayEnabled: Boolean = true,
    val maintenanceMode: Boolean = false,
    val welcomeCoins: Long = 250L,
    val depositHolderName: String = "Nash",
    val depositJazzCashNumber: String = "",
    val depositJazzCashMerchantId: String = "",
    val depositEasyPaisaNumber: String = "",
    val depositEasyPaisaMerchantId: String = "",
    val depositBankAccountNumber: String = "",
    val depositBankName: String = "",
    val depositBankMerchantId: String = "",
    val depositBinanceUsdtAddress: String = "",
    val depositBinanceUsdtNetwork: String = "TRC20",
    val liveHourlyRewardCoins: Long = 2_000L,
    val partyHourlyRewardCoins: Long = 1_000L,
    val pkMissionRewardCoins: Long = 500L,
    val liveAutoRewardMinutes: Long = 60L,
    val rewardRequiredMinutes: Long = 60L,
    val rewardsEnabled: Boolean = true,
    val rewardBannerTitle: String = "لائیو ٹاسک لیول کی تفصیلات",
    val rewardBannerSubtitle: String = "تفصیلات کے لیے یہاں کلک کریں۔",
    val referralBonusUsd: Double = 25.0,
    val referralRequiredMonths: Long = 1L,
    val referralMinLiveHoursPerMonth: Long = 30L,
    val gamesEnabled: Boolean = true,
    val gamesMinStakeCoins: Long = 10L,
    val gamesMaxStakeCoins: Long = 1000L,
    val agenciesEnabled: Boolean = true,
    val referralsEnabled: Boolean = true,
    val luckyPlayEnabled: Boolean = true,
    val luckyGiftTasksTargetCoins: Long = 1_000L,
    val luckyGiftTasksRewardCoins: Long = 5_550L,
    val luckyMaxMultiplier: Long = 50L,
    val luckyBackGiftEnabled: Boolean = true,
    val luckyWinChancePercent: Long = 85L,
    val luckyBackGiftChancePercent: Long = 70L,
    val shopEnabled: Boolean = true,
    val disabledGiftCategories: List<String> = emptyList(),
    val maintenanceMessage: String = "Live Star is currently under scheduled maintenance. Please check back shortly.",
    val socialShareEnabled: Boolean = true,
    val socialShareRewardPoints: Long = 100L,
    val socialShareDailyLimit: Long = 8L,
    val websiteShareUrl: String = DEFAULT_WEBSITE_SHARE_URL,
    val apkDownloadUrl: String = DEFAULT_APK_DOWNLOAD_URL,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedLiveAutoRewardMinutes(): Long =
        liveAutoRewardMinutes.let { if (it <= 0L || it == 7L) 60L else it }

    fun resolvedWebsiteShareUrl(): String {
        val raw = websiteShareUrl.trim()
        return if (raw.isBlank() || raw.contains("ais-pre-", ignoreCase = true)) {
            DEFAULT_WEBSITE_SHARE_URL
        } else {
            raw
        }
    }

    fun resolvedApkDownloadUrl(): String {
        val raw = apkDownloadUrl.trim()
        return if (raw.isBlank() || raw.contains("ais-pre-", ignoreCase = true)) {
            DEFAULT_APK_DOWNLOAD_URL
        } else {
            raw
        }
    }
}

@Keep
@IgnoreExtraProperties
data class AdminRecord(
    @DocumentId val id: String = "",
    val adminUid: String = "",
    val displayName: String = "",
    val adminRole: String = "MODERATOR",
    val permissions: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminActivityLog(
    @DocumentId val id: String = "",
    val adminId: String = "",
    val adminName: String = "",
    val action: String = "",
    val targetPath: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PkBattleRecord(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val roomTitle: String = "",
    val roomType: String = "LIVE",
    val pkMode: String = "VIDEO",
    val hostId: String = "",
    val hostName: String = "",
    val hostAvatarUrl: String = "",
    val opponentId: String = "",
    val opponentName: String = "",
    val opponentAvatarUrl: String = "",
    val pkLabel: String = "",
    val leftScore: Long = 0L,
    val rightScore: Long = 0L,
    val winnerId: String = "",
    val winnerName: String = "",
    val loserId: String = "",
    val loserName: String = "",
    val isDraw: Boolean = false,
    val leftTopSenderName: String = "",
    val leftTopSenderPoints: Long = 0L,
    val rightTopSenderName: String = "",
    val rightTopSenderPoints: Long = 0L,
    val rewardCoinsAwarded: Long = 0L,
    val rewardPointsAwarded: Long = 0L,
    val summaryText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class AudioRoomPreset(
    val seats: Int,
    val crownSeats: Int,
    val gridCols: Int,
    val gridRows: Int,
    val label: String,
    val crownLabel: String,
    val categoryHint: String,
    val minLevel: Long = 1L
)

fun requiredLevelForAudioRoomSeats(seats: Int): Long = when {
    seats >= 100 -> 10L
    seats >= 50 -> 5L
    else -> 1L
}

val AUDIO_ROOM_PRESETS = listOf(
    AudioRoomPreset(4, 4, 2, 2, "4 Seats", "4 Crown", "VIP Lounge", 1L),
    AudioRoomPreset(6, 2, 3, 2, "6 Seats", "2 Crown", "Music", 1L),
    AudioRoomPreset(8, 4, 4, 2, "8 Seats", "4 Crown", "Chatting", 1L),
    AudioRoomPreset(10, 4, 5, 2, "10 Seats", "4 Crown", "Make Friends", 1L),
    AudioRoomPreset(15, 5, 5, 3, "15 Seats", "5 Crown", "Singing", 1L),
    AudioRoomPreset(20, 6, 5, 4, "20 Seats", "6 Crown", "Party", 1L),
    AudioRoomPreset(30, 6, 5, 6, "30 Seats", "6 Crown", "Talent", 1L),
    AudioRoomPreset(50, 6, 5, 10, "50 Seats", "6 Crown", "Mega Stage • Lv.5+", 5L),
    AudioRoomPreset(100, 6, 5, 20, "100 Seats", "6 Crown", "Grand Arena • Lv.10+", 10L)
)

fun defaultCrownSeatsForTotal(totalSeats: Int): Int = when {
    totalSeats <= 4 -> totalSeats.coerceAtLeast(1)
    totalSeats <= 6 -> 2
    totalSeats <= 10 -> 4
    totalSeats <= 16 -> 5
    else -> 6
}

fun LiveRoom.resolvedCrownSeats(): Int {
    val total = maxGuestSeats.toInt().coerceAtLeast(1)
    return if (crownSeatCount > 0L) {
        crownSeatCount.toInt().coerceIn(0, total.coerceAtMost(12))
    } else {
        defaultCrownSeatsForTotal(total).coerceIn(0, total)
    }
}

@Keep
@IgnoreExtraProperties
data class ReferralRecord(
    @DocumentId val id: String = "",
    val referrerId: String = "",
    val referrerName: String = "",
    val referrerStarId: String = "",
    val referredUserId: String = "",
    val referredUserName: String = "",
    val referredUserStarId: String = "",
    val rewardUsd: Double = 25.0,
    val requiredMonths: Long = 1L,
    val minMonthlyLiveHours: Long = 30L,
    val completedMonths: Long = 0L,
    val currentMonthLiveMinutes: Long = 0L,
    val status: String = "TRACKING",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CoinGameDefinition(
    val id: String,
    val title: String,
    val subtitle: String,
    val maxMultiplierLabel: String,
    val badgeText: String
)

val COIN_GAME_DEFINITIONS = listOf(
    CoinGameDefinition(
        id = "lucky_wheel",
        title = "Lucky Star Wheel",
        subtitle = "Spin the neon wheel for up to 5x coin multipliers",
        maxMultiplierLabel = "Up to 5x",
        badgeText = "HOT"
    ),
    CoinGameDefinition(
        id = "card_duel",
        title = "High-Low Card Duel",
        subtitle = "Beat the dealer's hidden card for double coins",
        maxMultiplierLabel = "2x / 3x",
        badgeText = "FAST"
    ),
    CoinGameDefinition(
        id = "fruit_slots",
        title = "Mega Fruit 777 Slots",
        subtitle = "Match 3 crowns or sevens to hit the 8x jackpot",
        maxMultiplierLabel = "Up to 8x",
        badgeText = "JACKPOT"
    ),
    CoinGameDefinition(
        id = "dice_arena",
        title = "Dice 7-Up / 7-Down",
        subtitle = "Predict sum Under 7, Lucky 7, or Over 7",
        maxMultiplierLabel = "Up to 4x",
        badgeText = "CLASSIC"
    ),
    CoinGameDefinition(
        id = "treasure_chest",
        title = "Mystery Treasure Chests",
        subtitle = "Pick 1 of 3 Royal Chests for hidden coin multipliers",
        maxMultiplierLabel = "Up to 3x",
        badgeText = "LUCKY"
    )
)

@Keep
@IgnoreExtraProperties
data class LuckyPlayRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val roomId: String = "",
    val roomTitle: String = "",
    val recipientId: String = "",
    val recipientName: String = "",
    val giftId: String = "",
    val giftName: String = "",
    val giftIconKey: String = "crown",
    val quantity: Long = 1L,
    val spentCoins: Long = 0L,
    val returnCoins: Long = 0L,
    val multiplierLabel: String = "",
    val isLuckyPlay: Boolean = true,
    val backGiftId: String = "",
    val backGiftName: String = "",
    val backGiftIconKey: String = "",
    val fromBag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class LuckyPlayResult(
    val giftName: String,
    val giftIconKey: String,
    val quantity: Long,
    val spentCoins: Long,
    val returnCoins: Long,
    val multiplierLabel: String,
    val isLuckyPlay: Boolean,
    val xpGained: Long,
    val newLevel: Long,
    val backGiftId: String = "",
    val backGiftName: String = "",
    val backGiftIconKey: String = "",
    val fromBag: Boolean = false
)

val GIFT_MENU_CATEGORIES = listOf("New", "Gift", "Lucky", "Lucky Play", "Engagement", "Fan Club", "Privilege")

val BUILT_IN_GIFT_CATALOG_ITEMS: List<VirtualGift> = listOf(
    // Lucky Tab (12 items — matches Gift Gallery 0/12)
    VirtualGift(id = "lucky_pop_pass", name = "Pop Pass", category = "Lucky", coinPrice = 100L, diamondValue = 4L, iconKey = "pop_pass", luckyReturnEnabled = true, unlit = false, sortOrder = 1L),
    VirtualGift(id = "lucky_crown", name = "Crown", category = "Lucky", coinPrice = 100L, diamondValue = 50L, iconKey = "crown", luckyReturnEnabled = true, unlit = false, sortOrder = 2L),
    VirtualGift(id = "lucky_hippo", name = "Hi Po", category = "Lucky", coinPrice = 120L, diamondValue = 60L, iconKey = "hippo", luckyReturnEnabled = true, unlit = false, sortOrder = 3L),
    VirtualGift(id = "lucky_bear", name = "Bear", category = "Lucky", coinPrice = 240L, diamondValue = 120L, iconKey = "bear", luckyReturnEnabled = true, unlit = true, sortOrder = 4L),
    VirtualGift(id = "lucky_diamond", name = "Diamond", category = "Lucky", coinPrice = 600L, diamondValue = 300L, iconKey = "diamond", luckyReturnEnabled = true, unlit = false, sortOrder = 5L),
    VirtualGift(id = "lucky_swan", name = "Swan", category = "Lucky", coinPrice = 1200L, diamondValue = 600L, iconKey = "swan", luckyReturnEnabled = true, unlit = true, sortOrder = 6L),
    VirtualGift(id = "lucky_grapes", name = "Grapes", category = "Lucky", coinPrice = 2400L, diamondValue = 1200L, iconKey = "grapes", luckyReturnEnabled = true, unlit = false, sortOrder = 7L),
    VirtualGift(id = "lucky_cherry", name = "Cherry", category = "Lucky", coinPrice = 2400L, diamondValue = 1200L, iconKey = "cherry", luckyReturnEnabled = true, unlit = false, sortOrder = 8L),
    VirtualGift(id = "lucky_kiss", name = "Kiss", category = "Lucky", coinPrice = 500L, diamondValue = 250L, iconKey = "kiss", luckyReturnEnabled = true, unlit = false, sortOrder = 9L),
    VirtualGift(id = "lucky_rose", name = "Rose", category = "Lucky", coinPrice = 10L, diamondValue = 8L, iconKey = "rose", luckyReturnEnabled = true, unlit = false, sortOrder = 10L),
    VirtualGift(id = "lucky_clap", name = "Clap", category = "Lucky", coinPrice = 50L, diamondValue = 40L, iconKey = "clap", luckyReturnEnabled = true, unlit = false, sortOrder = 11L),
    VirtualGift(id = "lucky_lollipop", name = "Lollipop", category = "Lucky", coinPrice = 200L, diamondValue = 160L, iconKey = "lollipop", luckyReturnEnabled = true, unlit = false, sortOrder = 12L),
    // Lucky Play Tab (Dedicated Lucky Play + Back-Gift Award items)
    VirtualGift(id = "lp_clover_pass", name = "Lucky Pass", category = "Lucky Play", coinPrice = 50L, diamondValue = 40L, iconKey = "pop_pass", luckyReturnEnabled = true, unlit = false, sortOrder = 13L),
    VirtualGift(id = "lp_star_rose", name = "Lucky Rose", category = "Lucky Play", coinPrice = 100L, diamondValue = 80L, iconKey = "rose", luckyReturnEnabled = true, unlit = false, sortOrder = 14L),
    VirtualGift(id = "lp_jackpot_crown", name = "Jackpot Crown", category = "Lucky Play", coinPrice = 200L, diamondValue = 160L, iconKey = "crown", luckyReturnEnabled = true, unlit = false, sortOrder = 15L),
    VirtualGift(id = "lp_candy_spin", name = "Spin Pop", category = "Lucky Play", coinPrice = 300L, diamondValue = 240L, iconKey = "lollipop", luckyReturnEnabled = true, unlit = false, sortOrder = 16L),
    VirtualGift(id = "lp_bear_box", name = "Lucky Bear", category = "Lucky Play", coinPrice = 500L, diamondValue = 400L, iconKey = "bear", luckyReturnEnabled = true, unlit = false, sortOrder = 17L),
    VirtualGift(id = "lp_diamond_wheel", name = "Diamond Spin", category = "Lucky Play", coinPrice = 1000L, diamondValue = 800L, iconKey = "diamond", luckyReturnEnabled = true, unlit = false, sortOrder = 18L),
    VirtualGift(id = "lp_rocket_bonus", name = "Mega Rocket", category = "Lucky Play", coinPrice = 2000L, diamondValue = 1600L, iconKey = "rocket", luckyReturnEnabled = true, unlit = false, sortOrder = 19L),
    VirtualGift(id = "lp_royal_chest", name = "Royal Chest", category = "Lucky Play", coinPrice = 5000L, diamondValue = 4000L, iconKey = "castle", luckyReturnEnabled = true, unlit = false, sortOrder = 20L),
    // New Tab (8 items)
    VirtualGift(id = "new_pop_pass", name = "Pop Pass+", category = "New", coinPrice = 100L, diamondValue = 80L, iconKey = "pop_pass", luckyReturnEnabled = true, unlit = false, sortOrder = 21L),
    VirtualGift(id = "new_neon_rocket", name = "Neon Rocket", category = "New", coinPrice = 500L, diamondValue = 400L, iconKey = "rocket", luckyReturnEnabled = false, unlit = false, sortOrder = 22L),
    VirtualGift(id = "new_crystal_swan", name = "Crystal Swan", category = "New", coinPrice = 1200L, diamondValue = 960L, iconKey = "swan", luckyReturnEnabled = true, unlit = true, sortOrder = 23L),
    VirtualGift(id = "new_star_castle", name = "Star Castle", category = "New", coinPrice = 1500L, diamondValue = 1200L, iconKey = "castle", luckyReturnEnabled = false, unlit = true, sortOrder = 24L),
    VirtualGift(id = "new_berry_pop", name = "Cherry Spin", category = "New", coinPrice = 80L, diamondValue = 64L, iconKey = "cherry", luckyReturnEnabled = false, unlit = false, sortOrder = 25L),
    VirtualGift(id = "new_grape_fizz", name = "Grape Soda", category = "New", coinPrice = 150L, diamondValue = 120L, iconKey = "grapes", luckyReturnEnabled = false, unlit = false, sortOrder = 26L),
    VirtualGift(id = "new_glow_heart", name = "Neon Heart", category = "New", coinPrice = 300L, diamondValue = 240L, iconKey = "heart", luckyReturnEnabled = false, unlit = false, sortOrder = 27L),
    VirtualGift(id = "new_gold_coin", name = "Star Coin", category = "New", coinPrice = 999L, diamondValue = 800L, iconKey = "coin", luckyReturnEnabled = true, unlit = false, sortOrder = 28L),
    // Gift Tab (8 items)
    VirtualGift(id = "gift_rose", name = "Star Rose", category = "Gift", coinPrice = 10L, diamondValue = 8L, iconKey = "rose", luckyReturnEnabled = false, unlit = false, sortOrder = 29L),
    VirtualGift(id = "gift_clap", name = "Clap Cheers", category = "Gift", coinPrice = 50L, diamondValue = 40L, iconKey = "clap", luckyReturnEnabled = false, unlit = false, sortOrder = 30L),
    VirtualGift(id = "gift_heart", name = "Love Heart", category = "Gift", coinPrice = 50L, diamondValue = 40L, iconKey = "heart", luckyReturnEnabled = false, unlit = false, sortOrder = 31L),
    VirtualGift(id = "gift_lollipop", name = "Sweet Pop", category = "Gift", coinPrice = 200L, diamondValue = 160L, iconKey = "lollipop", luckyReturnEnabled = false, unlit = false, sortOrder = 32L),
    VirtualGift(id = "gift_kiss", name = "Warm Kiss", category = "Gift", coinPrice = 300L, diamondValue = 240L, iconKey = "kiss", luckyReturnEnabled = false, unlit = false, sortOrder = 33L),
    VirtualGift(id = "gift_bear", name = "Teddy Hug", category = "Gift", coinPrice = 500L, diamondValue = 400L, iconKey = "bear", luckyReturnEnabled = false, unlit = false, sortOrder = 34L),
    VirtualGift(id = "gift_swan", name = "Silver Swan", category = "Gift", coinPrice = 1000L, diamondValue = 800L, iconKey = "swan", luckyReturnEnabled = false, unlit = false, sortOrder = 35L),
    VirtualGift(id = "gift_rocket", name = "Stage Rocket", category = "Gift", coinPrice = 2500L, diamondValue = 2000L, iconKey = "rocket", luckyReturnEnabled = false, unlit = false, sortOrder = 36L),
    // Engagement Tab (8 items)
    VirtualGift(id = "eng_kiss", name = "Blow Kiss", category = "Engagement", coinPrice = 500L, diamondValue = 400L, iconKey = "kiss", luckyReturnEnabled = false, unlit = false, sortOrder = 37L),
    VirtualGift(id = "eng_ring", name = "Promise Ring", category = "Engagement", coinPrice = 999L, diamondValue = 800L, iconKey = "diamond", luckyReturnEnabled = false, unlit = true, sortOrder = 38L),
    VirtualGift(id = "eng_bear", name = "Cuddle Bear", category = "Engagement", coinPrice = 240L, diamondValue = 192L, iconKey = "bear", luckyReturnEnabled = false, unlit = false, sortOrder = 39L),
    VirtualGift(id = "eng_rose_bouquet", name = "Rose Bouquet", category = "Engagement", coinPrice = 520L, diamondValue = 416L, iconKey = "rose", luckyReturnEnabled = false, unlit = false, sortOrder = 40L),
    VirtualGift(id = "eng_couple_heart", name = "Couple Heart", category = "Engagement", coinPrice = 666L, diamondValue = 532L, iconKey = "heart", luckyReturnEnabled = false, unlit = false, sortOrder = 41L),
    VirtualGift(id = "eng_sweet_cherry", name = "Cherry Love", category = "Engagement", coinPrice = 180L, diamondValue = 144L, iconKey = "cherry", luckyReturnEnabled = false, unlit = false, sortOrder = 42L),
    VirtualGift(id = "eng_love_swan", name = "Love Swan", category = "Engagement", coinPrice = 1314L, diamondValue = 1050L, iconKey = "swan", luckyReturnEnabled = false, unlit = false, sortOrder = 43L),
    VirtualGift(id = "eng_dream_castle", name = "Dream Castle", category = "Engagement", coinPrice = 3344L, diamondValue = 2675L, iconKey = "castle", luckyReturnEnabled = false, unlit = true, sortOrder = 44L),
    // Fan Club Tab (8 items)
    VirtualGift(id = "fan_ticket", name = "Fan Pass", category = "Fan Club", coinPrice = 99L, diamondValue = 80L, iconKey = "pop_pass", luckyReturnEnabled = false, unlit = false, sortOrder = 45L),
    VirtualGift(id = "fan_clap", name = "Super Clap", category = "Fan Club", coinPrice = 150L, diamondValue = 120L, iconKey = "clap", luckyReturnEnabled = false, unlit = false, sortOrder = 46L),
    VirtualGift(id = "fan_hippo", name = "Fan Mascot", category = "Fan Club", coinPrice = 300L, diamondValue = 240L, iconKey = "hippo", luckyReturnEnabled = false, unlit = false, sortOrder = 47L),
    VirtualGift(id = "fan_heart", name = "Fan Heart", category = "Fan Club", coinPrice = 500L, diamondValue = 400L, iconKey = "heart", luckyReturnEnabled = false, unlit = false, sortOrder = 48L),
    VirtualGift(id = "fan_lollipop", name = "Fan Candy", category = "Fan Club", coinPrice = 60L, diamondValue = 48L, iconKey = "lollipop", luckyReturnEnabled = false, unlit = false, sortOrder = 49L),
    VirtualGift(id = "fan_grapes", name = "Fan Grapes", category = "Fan Club", coinPrice = 220L, diamondValue = 176L, iconKey = "grapes", luckyReturnEnabled = false, unlit = false, sortOrder = 50L),
    VirtualGift(id = "fan_crown", name = "Captain Crown", category = "Fan Club", coinPrice = 888L, diamondValue = 710L, iconKey = "crown", luckyReturnEnabled = true, unlit = false, sortOrder = 51L),
    VirtualGift(id = "fan_rocket", name = "Fan Rocket", category = "Fan Club", coinPrice = 1800L, diamondValue = 1440L, iconKey = "rocket", luckyReturnEnabled = false, unlit = false, sortOrder = 52L),
    // Privilege Tab (8 items)
    VirtualGift(id = "priv_crown", name = "Royal Crown", category = "Privilege", coinPrice = 1000L, diamondValue = 800L, iconKey = "crown", luckyReturnEnabled = true, unlit = true, sortOrder = 53L),
    VirtualGift(id = "priv_castle", name = "Grand Palace", category = "Privilege", coinPrice = 3000L, diamondValue = 2400L, iconKey = "castle", luckyReturnEnabled = false, unlit = true, sortOrder = 54L),
    VirtualGift(id = "priv_rocket", name = "Galaxy Jet", category = "Privilege", coinPrice = 5000L, diamondValue = 4000L, iconKey = "rocket", luckyReturnEnabled = false, unlit = true, sortOrder = 55L),
    VirtualGift(id = "priv_vip_coin", name = "Emperor Emblem", category = "Privilege", coinPrice = 9999L, diamondValue = 8000L, iconKey = "coin", luckyReturnEnabled = true, unlit = true, sortOrder = 56L),
    VirtualGift(id = "priv_diamond", name = "VIP Diamond", category = "Privilege", coinPrice = 1500L, diamondValue = 1200L, iconKey = "diamond", luckyReturnEnabled = false, unlit = false, sortOrder = 57L),
    VirtualGift(id = "priv_swan", name = "Royal Swan", category = "Privilege", coinPrice = 2500L, diamondValue = 2000L, iconKey = "swan", luckyReturnEnabled = false, unlit = false, sortOrder = 58L),
    VirtualGift(id = "priv_pass", name = "King Pass", category = "Privilege", coinPrice = 800L, diamondValue = 640L, iconKey = "pop_pass", luckyReturnEnabled = true, unlit = false, sortOrder = 59L),
    VirtualGift(id = "priv_kiss", name = "Queen Kiss", category = "Privilege", coinPrice = 2000L, diamondValue = 1600L, iconKey = "kiss", luckyReturnEnabled = false, unlit = false, sortOrder = 60L)
)

data class ShopItem(
    val id: String,
    val name: String,
    val category: String, // "RIDE" or "FRAME"
    val coinPrice: Long,
    val iconKey: String,
    val tagline: String,
    val badgeText: String = ""
)

val BUILT_IN_SHOP_ITEMS: List<ShopItem> = listOf(
    ShopItem(
        id = "ride_lion",
        name = "Royal Lion (Sher)",
        category = "RIDE",
        coinPrice = 50_000L,
        iconKey = "lion",
        tagline = "Roaring golden lion grand room entrance for Hosts & VIPs",
        badgeText = "VIP ENTRY"
    ),
    ShopItem(
        id = "ride_car",
        name = "Luxury Sports Car",
        category = "RIDE",
        coinPrice = 50_000L,
        iconKey = "car",
        tagline = "Neon supercar headlights arrival banner across every room",
        badgeText = "SUPERCAR"
    ),
    ShopItem(
        id = "ride_motorcycle",
        name = "Super Motorcycle",
        category = "RIDE",
        coinPrice = 30_000L,
        iconKey = "motorcycle",
        tagline = "High-speed turbo bike entrance effect when joining any room",
        badgeText = "TURBO"
    ),
    ShopItem(
        id = "ride_cycle",
        name = "Golden Cycle",
        category = "RIDE",
        coinPrice = 20_000L,
        iconKey = "cycle",
        tagline = "Sparkling starlight cycle arrival animation on room entry",
        badgeText = "ENTRY"
    ),
    ShopItem(
        id = "frame_royal_gold",
        name = "Royal Gold Frame",
        category = "FRAME",
        coinPrice = 10_000L,
        iconKey = "royal_gold",
        tagline = "Glowing gold aura ring framing your avatar in rooms & chats",
        badgeText = "HOST FRAME"
    ),
    ShopItem(
        id = "frame_flame_host",
        name = "Flame Host Frame",
        category = "FRAME",
        coinPrice = 10_000L,
        iconKey = "flame_host",
        tagline = "Ruby-gold fire halo ring for star hosts & loyal senders",
        badgeText = "HOT"
    ),
    ShopItem(
        id = "frame_neon_cyber",
        name = "Neon Cyber Frame",
        category = "FRAME",
        coinPrice = 10_000L,
        iconKey = "neon_cyber",
        tagline = "Electric violet-cyan cyber border around your live avatar",
        badgeText = "NEON"
    ),
    ShopItem(
        id = "frame_crown_vip",
        name = "Crown VIP Frame",
        category = "FRAME",
        coinPrice = 10_000L,
        iconKey = "crown_vip",
        tagline = "Diamond & crown crest portrait frame for Hosts & friends",
        badgeText = "CROWN"
    )
)

fun findShopItemById(itemId: String): ShopItem? =
    BUILT_IN_SHOP_ITEMS.firstOrNull { it.id == itemId }

const val DEFAULT_WEBSITE_SHARE_URL = "https://livestar.site.je"
const val DEFAULT_APK_DOWNLOAD_URL = "https://livestar.site.je/LiveStar.apk"

data class SocialShareNetwork(
    val id: String,
    val name: String,
    val subtitle: String,
    val packageName: String,
    val webShareBaseUrl: String,
    val accentHex: Long,
    val shortBadge: String
)

val SOCIAL_SHARE_NETWORKS = listOf(
    SocialShareNetwork(
        id = "facebook",
        name = "Facebook",
        subtitle = "Share website & APK post on Facebook Feed or Groups",
        packageName = "com.facebook.katana",
        webShareBaseUrl = "https://www.facebook.com/sharer/sharer.php?u=",
        accentHex = 0xFF1877F2L,
        shortBadge = "FB"
    ),
    SocialShareNetwork(
        id = "youtube",
        name = "YouTube",
        subtitle = "Share Live Star & APK link in YouTube Community / Bio",
        packageName = "com.google.android.youtube",
        webShareBaseUrl = "https://www.youtube.com/",
        accentHex = 0xFFFF0000L,
        shortBadge = "YT"
    ),
    SocialShareNetwork(
        id = "instagram",
        name = "Instagram",
        subtitle = "Post invite story or Reel link with APK download URL",
        packageName = "com.instagram.android",
        webShareBaseUrl = "https://www.instagram.com/",
        accentHex = 0xFFE1306CL,
        shortBadge = "IG"
    ),
    SocialShareNetwork(
        id = "whatsapp",
        name = "WhatsApp",
        subtitle = "Send direct website + APK download link to friends & groups",
        packageName = "com.whatsapp",
        webShareBaseUrl = "https://wa.me/?text=",
        accentHex = 0xFF25D366L,
        shortBadge = "WA"
    ),
    SocialShareNetwork(
        id = "tiktok",
        name = "TikTok",
        subtitle = "Share creator invite & APK download in TikTok bio or DM",
        packageName = "com.zhiliaoapp.musically",
        webShareBaseUrl = "https://www.tiktok.com/",
        accentHex = 0xFF111111L,
        shortBadge = "TT"
    ),
    SocialShareNetwork(
        id = "x_twitter",
        name = "X (Twitter)",
        subtitle = "Tweet Live Star website link & APK download to followers",
        packageName = "com.twitter.android",
        webShareBaseUrl = "https://twitter.com/intent/tweet?text=",
        accentHex = 0xFF1DA1F2L,
        shortBadge = "X"
    ),
    SocialShareNetwork(
        id = "telegram",
        name = "Telegram",
        subtitle = "Forward website & APK download link to Telegram channels",
        packageName = "org.telegram.messenger",
        webShareBaseUrl = "https://t.me/share/url?url=",
        accentHex = 0xFF229ED9L,
        shortBadge = "TG"
    ),
    SocialShareNetwork(
        id = "snapchat",
        name = "Snapchat",
        subtitle = "Share website link & APK download with Snapchat friends",
        packageName = "com.snapchat.android",
        webShareBaseUrl = "https://www.snapchat.com/",
        accentHex = 0xFFFFFC00L,
        shortBadge = "SC"
    )
)



