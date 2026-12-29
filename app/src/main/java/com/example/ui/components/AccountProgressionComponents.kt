package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import com.example.model.AccountProgressSnapshot
import com.example.model.AccountProgression
import com.example.model.ChallengeMetric
import com.example.model.ChallengeProgress
import com.example.model.XpRewardOutcome
import com.example.model.formatCount
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.BurgundyContainer
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.HexSurfaceHigh
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.kyant.backdrop.Backdrop

/**
 * Full Gothic Account Progression hero showcase for ProfileScreen.
 *
 * Displays:
 * - Rank eyebrow (e.g. CRYPT KEEPER) & LEVEL pill (e.g. LEVEL 12)
 * - Collector title in Pirata One (e.g. The Grave Collector)
 * - Account progression total XP & animated progress bar (Level X · Y XP to Level X+1)
 * - Next level reward panel (Coins + Crypt Pack)
 * - Direct access to XP Challenges & Level Rewards guide
 */
@Composable
fun AccountProgressionHeroCard(
    snapshot: AccountProgressSnapshot,
    claimableChallenges: Int,
    onOpenChallenges: () -> Unit,
    onOpenRoadmap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val panelShape = RoundedCornerShape(HexDeckTokens.PanelCorner)
    val tileShape = RoundedCornerShape(HexDeckTokens.TileCorner)
    val pillShape = RoundedCornerShape(HexDeckTokens.ButtonCorner)
    val animatedProgress by animateFloatAsState(
        targetValue = snapshot.progressFraction,
        animationSpec = tween(durationMillis = 480),
        label = "account_xp_progress"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(panelShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        BurgundyContainer.copy(alpha = 0.62f),
                        HexSurface,
                        HexCharcoal
                    )
                )
            )
            .border(1.dp, TarnishedGold.copy(alpha = 0.55f), panelShape)
            .padding(16.dp)
            .testTag("account_progression_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Eyebrow rank + LEVEL pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = TarnishedGold,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = snapshot.rankBadge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TarnishedGold,
                        letterSpacing = 1.6.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Box(
                modifier = Modifier
                    .clip(pillShape)
                    .background(BloodRed)
                    .border(1.dp, BrightCrimson.copy(alpha = 0.7f), pillShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "LEVEL ${snapshot.level}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextPrimary,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        // Gothic Collector Title
        Text(
            text = snapshot.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = PirataOneFontFamily,
                color = TextPrimary,
                fontSize = 28.sp,
                letterSpacing = 0.4.sp
            )
        )

        // Account progression + total XP
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Account progression",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                )
                Text(
                    text = "${formatCount(snapshot.totalXp)} XP",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TarnishedGold,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.testTag("account_progression_xp_text")
                )
            }

            // Gothic XP progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(HexBackground)
                    .border(0.8.dp, AntiqueBorder.copy(alpha = 0.6f), RoundedCornerShape(5.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceIn(0.02f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(BloodRed, BrightCrimson, TarnishedGold)
                            )
                        )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Level ${snapshot.level}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    text = "${formatCount(snapshot.xpToNextLevel)} XP to Level ${snapshot.level + 1}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }

        // Next level reward panel
        val nextReward = snapshot.nextLevelReward
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(tileShape)
                .background(HexBackground.copy(alpha = 0.85f))
                .border(1.dp, AntiqueBorder.copy(alpha = 0.6f), tileShape)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Next level reward",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    text = "LEVEL ${nextReward.targetLevel}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TarnishedGold,
                        letterSpacing = 0.9.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RewardBadgeChip(
                    icon = Icons.Default.MonetizationOn,
                    label = "${formatCount(nextReward.coins)} Coins",
                    tint = TarnishedGold,
                    modifier = Modifier.weight(1f)
                )
                RewardBadgeChip(
                    icon = Icons.Default.Style,
                    label = "${nextReward.cryptPacks} Crypt ${if (nextReward.cryptPacks == 1) "Pack" else "Packs"}",
                    tint = BrightCrimson,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Action row: Challenges & XP Roadmap
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PrimaryActionButton(
                text = if (claimableChallenges > 0) "CHALLENGES ($claimableChallenges)" else "CHALLENGES",
                onClick = onOpenChallenges,
                icon = Icons.Default.EmojiEvents,
                containerColor = if (claimableChallenges > 0) TarnishedGold else BloodRed,
                contentColor = if (claimableChallenges > 0) HexBackground else TextPrimary,
                height = 48.dp,
                modifier = Modifier
                    .weight(1.25f)
                    .testTag("progression_open_challenges_button")
            )
            SecondaryActionButton(
                text = "XP GUIDE",
                onClick = onOpenRoadmap,
                borderColor = AntiqueBorder,
                height = 48.dp,
                modifier = Modifier
                    .weight(1f)
                    .testTag("progression_open_roadmap_button")
            )
        }
    }
}

/**
 * Compact Account Progression card for HomeScreen so players see their rank,
 * live XP progress, next reward, and ready challenges on every visit.
 */
@Composable
fun HomeProgressionCard(
    snapshot: AccountProgressSnapshot,
    claimableChallenges: Int,
    onOpenChallenges: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val panelShape = RoundedCornerShape(HexDeckTokens.PanelCorner)
    val pillShape = RoundedCornerShape(HexDeckTokens.ButtonCorner)
    val animatedProgress by animateFloatAsState(
        targetValue = snapshot.progressFraction,
        animationSpec = tween(durationMillis = 420),
        label = "home_xp_progress"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(panelShape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(BurgundyContainer.copy(alpha = 0.56f), HexSurface)
                )
            )
            .border(
                1.dp,
                if (claimableChallenges > 0) TarnishedGold.copy(alpha = 0.7f) else AntiqueBorder.copy(alpha = 0.65f),
                panelShape
            )
            .clickable(onClick = onOpenProfile)
            .padding(14.dp)
            .testTag("home_progression_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "${snapshot.rankBadge} · LEVEL ${snapshot.level}",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TarnishedGold,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = snapshot.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PirataOneFontFamily,
                        color = TextPrimary,
                        fontSize = 22.sp
                    )
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "${formatCount(snapshot.totalXp)} XP",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = TarnishedGold,
                        fontWeight = FontWeight.Bold
                    )
                )
                if (claimableChallenges > 0) {
                    Box(
                        modifier = Modifier
                            .clip(pillShape)
                            .background(TarnishedGold)
                            .clickable(onClick = onOpenChallenges)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "$claimableChallenges READY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = HexBackground,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        // Progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(HexBackground)
                .border(0.75.dp, HexBorder, RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress.coerceIn(0.02f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        Brush.horizontalGradient(listOf(BloodRed, BrightCrimson, TarnishedGold))
                    )
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${formatCount(snapshot.xpToNextLevel)} XP to Lv.${snapshot.level + 1}",
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
            )
            Text(
                text = "Next: ${formatCount(snapshot.nextLevelReward.coins)} Coins · ${snapshot.nextLevelReward.cryptPacks} Pack",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TarnishedGold,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }

        if (claimableChallenges > 0) {
            PrimaryActionButton(
                text = "CLAIM $claimableChallenges CHALLENGE REWARD${if (claimableChallenges == 1) "" else "S"}",
                onClick = onOpenChallenges,
                icon = Icons.Default.EmojiEvents,
                containerColor = TarnishedGold,
                contentColor = HexBackground,
                height = 48.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_claim_challenges_button")
            )
        }
    }
}

@Composable
fun ChallengesBottomSheet(
    backdrop: Backdrop? = null,
    challenges: List<ChallengeProgress>,
    onClaimChallenge: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val claimableCount = challenges.count { it.isClaimable }
    val claimedCount = challenges.count { it.isClaimed }

    LiquidGlassBottomSheet(
        backdrop = backdrop,
        title = "Account Challenges",
        subtitle = if (claimableCount > 0) {
            "$claimableCount ready to claim · $claimedCount/${challenges.size} completed"
        } else {
            "Complete rituals across packs, battles & trades for bonus XP ($claimedCount/${challenges.size})"
        },
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            challenges.forEach { item ->
                ChallengeRowCard(
                    item = item,
                    onClaim = { onClaimChallenge(item.challenge.id) }
                )
            }
        }
    }
}

@Composable
fun ProgressionRoadmapSheet(
    backdrop: Backdrop? = null,
    snapshot: AccountProgressSnapshot,
    onDismiss: () -> Unit
) {
    val upcoming = AccountProgression.upcomingRewards(snapshot.level, count = 5)
    val tileShape = RoundedCornerShape(HexDeckTokens.TileCorner)

    LiquidGlassBottomSheet(
        backdrop = backdrop,
        title = "XP & Level Rewards",
        subtitle = "Level ${snapshot.level} · ${snapshot.rankBadge} (${formatCount(snapshot.totalXp)} XP)",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 430.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "HOW TO EARN XP",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TarnishedGold,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(tileShape)
                    .background(HexBackground.copy(alpha = 0.8f))
                    .border(1.dp, HexBorder, tileShape)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                XpSourceLine(Icons.Default.Style, "Open any pack", "+${AccountProgression.XP_PACK_OPENED} XP + rarity bonus")
                XpSourceLine(Icons.Default.CollectionsBookmark, "Collect a new unique card", "+${AccountProgression.XP_NEW_CARD_DISCOVERED} XP")
                XpSourceLine(Icons.Default.Shield, "Win an Arena battle", "+${AccountProgression.XP_BATTLE_WIN} XP (+${AccountProgression.XP_BATTLE_LOSS} XP played)")
                XpSourceLine(Icons.Default.SwapHoriz, "Complete a friend trade", "+${AccountProgression.XP_TRADE_COMPLETED} XP (+${AccountProgression.XP_TRADE_LISTED} XP sent)")
                XpSourceLine(Icons.Default.EmojiEvents, "Claim account challenges", "+100 to +750 XP")
                XpSourceLine(Icons.Default.CardGiftcard, "Claim Daily Crypt Tribute", "+${AccountProgression.XP_DAILY_TRIBUTE} XP")
            }

            Text(
                text = "UPCOMING LEVEL REWARDS",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TarnishedGold,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                upcoming.forEach { reward ->
                    val isMilestone = reward.targetLevel % 5 == 0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(tileShape)
                            .background(HexBackground.copy(alpha = 0.82f))
                            .border(
                                1.dp,
                                if (isMilestone) TarnishedGold.copy(alpha = 0.6f) else HexBorder,
                                tileShape
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Level ${reward.targetLevel}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = if (isMilestone) TarnishedGold else TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = AccountProgression.titleForLevel(reward.targetLevel),
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                            )
                        }
                        Text(
                            text = "${formatCount(reward.coins)} Coins · ${reward.cryptPacks} Pack${if (reward.cryptPacks == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = TarnishedGold,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }
}

private data class LevelUpEmber(
    val xFraction: Float,
    val startYOffset: Float,
    val speed: Float,
    val radiusDp: Float,
    val isGold: Boolean,
    val driftAmplitude: Float,
    val phase: Float
)

/**
 * Full-screen animated gothic Level-Up celebration pop-up.
 * Features pulsing crimson-gold arcane rings, rising ember particles, spring-animated
 * rank crest and level transition, and staggered reward reveal.
 */
@Composable
fun LevelUpCelebrationSheet(
    backdrop: Backdrop? = null,
    outcome: XpRewardOutcome,
    onDismiss: () -> Unit
) {
    val snapshot = remember(outcome.newTotalXp) { AccountProgression.snapshotFromXp(outcome.newTotalXp) }
    val haptics = LocalHapticFeedback.current
    val panelShape = RoundedCornerShape(HexDeckTokens.PanelCorner)
    val tileShape = RoundedCornerShape(HexDeckTokens.TileCorner)

    // Staggered entrance animation stages
    val crestScale = remember(outcome) { Animatable(0.32f) }
    val burstProgress = remember(outcome) { Animatable(0f) }
    var showTitle by remember(outcome) { mutableStateOf(false) }
    var showRewards by remember(outcome) { mutableStateOf(false) }
    var showAction by remember(outcome) { mutableStateOf(false) }

    LaunchedEffect(outcome) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        crestScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }
    LaunchedEffect(outcome) {
        burstProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
        )
    }
    LaunchedEffect(outcome) {
        delay(140L)
        showTitle = true
        delay(220L)
        showRewards = true
        delay(200L)
        showAction = true
    }

    val infiniteTransition = rememberInfiniteTransition(label = "level_up_fx")
    val emberClock by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ember_clock"
    )
    val sigilRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sigil_rotation"
    )
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_glow"
    )

    val embers = remember {
        List(28) { i ->
            val seed = (i * 37 + 13) % 100
            LevelUpEmber(
                xFraction = ((i * 29 + 11) % 96 + 2) / 100f,
                startYOffset = ((i * 43 + 7) % 100) / 100f,
                speed = 0.65f + (seed % 5) * 0.2f,
                radiusDp = 1.6f + (i % 4) * 0.9f,
                isGold = i % 2 == 0,
                driftAmplitude = 10f + (i % 5) * 5f,
                phase = (i * 0.7f)
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0A0406),
                            Color(0xFF1D070C),
                            Color(0xFF090405)
                        )
                    )
                )
                .testTag("level_up_fullscreen_dialog"),
            contentAlignment = Alignment.Center
        ) {
            // Full-screen Canvas: radiating crimson-gold spotlight, burst shockwaves, arcane rays & rising embers
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.34f)
                val maxR = size.minDimension * 0.68f

                // Pulsing radial aura behind the crest
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BrightCrimson.copy(alpha = 0.38f * pulseGlow),
                            TarnishedGold.copy(alpha = 0.14f * pulseGlow),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxR * (0.85f + 0.12f * pulseGlow)
                    ),
                    radius = maxR,
                    center = center
                )

                // Expanding shockwave burst rings on entrance
                val burst = burstProgress.value
                if (burst < 1f) {
                    val ringAlpha = (1f - burst).coerceIn(0f, 1f)
                    drawCircle(
                        color = TarnishedGold.copy(alpha = ringAlpha * 0.7f),
                        radius = maxR * 0.15f + maxR * 0.85f * burst,
                        center = center,
                        style = Stroke(width = 3.5.dp.toPx() * (1f - burst * 0.6f))
                    )
                    drawCircle(
                        color = BrightCrimson.copy(alpha = ringAlpha * 0.55f),
                        radius = maxR * 0.1f + maxR * 0.65f * burst,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                // Rotating gothic sigil rays
                val rayCount = 12
                val rayInner = 64.dp.toPx()
                val rayOuter = 132.dp.toPx()
                for (i in 0 until rayCount) {
                    val deg = sigilRotation + i * (360f / rayCount)
                    val rad = deg * (PI / 180.0)
                    val sx = center.x + (cos(rad) * rayInner).toFloat()
                    val sy = center.y + (sin(rad) * rayInner).toFloat()
                    val ex = center.x + (cos(rad) * rayOuter).toFloat()
                    val ey = center.y + (sin(rad) * rayOuter).toFloat()
                    drawLine(
                        color = if (i % 2 == 0) TarnishedGold.copy(alpha = 0.28f * pulseGlow)
                        else BrightCrimson.copy(alpha = 0.25f * pulseGlow),
                        start = Offset(sx, sy),
                        end = Offset(ex, ey),
                        strokeWidth = if (i % 2 == 0) 2.dp.toPx() else 1.2.dp.toPx()
                    )
                }

                // Outer decorative compass halo rings
                drawCircle(
                    color = TarnishedGold.copy(alpha = 0.30f),
                    radius = 96.dp.toPx(),
                    center = center,
                    style = Stroke(width = 1.2.dp.toPx())
                )
                drawCircle(
                    color = BrightCrimson.copy(alpha = 0.28f),
                    radius = 112.dp.toPx(),
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )

                // Rising crimson & gold embers across the full screen
                embers.forEach { ember ->
                    val progress = (ember.startYOffset + emberClock * ember.speed) % 1f
                    val y = size.height * (1.05f - progress * 1.15f)
                    val drift = sin((progress * 6.28f + ember.phase).toDouble()).toFloat() * ember.driftAmplitude.dp.toPx()
                    val x = size.width * ember.xFraction + drift
                    val alpha = (sin(progress * PI).toFloat().coerceIn(0f, 1f)) * 0.85f
                    drawCircle(
                        color = (if (ember.isGold) TarnishedGold else BrightCrimson).copy(alpha = alpha),
                        radius = ember.radiusDp.dp.toPx(),
                        center = Offset(x, y)
                    )
                }
            }

            // Foreground Celebration Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Eyebrow Banner
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(BloodRed.copy(alpha = 0.45f))
                        .border(1.dp, TarnishedGold.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "ASCENSION COMPLETE · LVL ${outcome.previousLevel} → LVL ${outcome.newLevel}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TarnishedGold,
                            letterSpacing = 1.6.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                // Spring-animated Gothic Level Crest
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .graphicsLayer {
                            scaleX = crestScale.value
                            scaleY = crestScale.value
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(BurgundyContainer, Color(0xFF140709))
                            )
                        )
                        .border(3.dp, TarnishedGold, CircleShape)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .border(1.2.dp, BrightCrimson.copy(alpha = 0.8f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = TarnishedGold,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "${outcome.newLevel}",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = PirataOneFontFamily,
                                fontSize = 54.sp,
                                lineHeight = 56.sp,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = "LEVEL",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TarnishedGold,
                                letterSpacing = 2.sp,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        )
                    }
                }

                // Animated Headline & Rank Title
                AnimatedVisibility(
                    visible = showTitle,
                    enter = fadeIn(tween(320)) + scaleIn(initialScale = 0.88f, animationSpec = tween(320))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Level Up!",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = PirataOneFontFamily,
                                color = TextPrimary,
                                fontSize = 40.sp
                            )
                        )
                        Text(
                            text = snapshot.rankBadge,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = TarnishedGold,
                                letterSpacing = 2.2.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = snapshot.title,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextSecondary
                            )
                        )
                    }
                }

                // Staggered Rewards Panel
                AnimatedVisibility(
                    visible = showRewards,
                    enter = fadeIn(tween(360)) + slideInVertically(tween(360)) { it / 3 }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(panelShape)
                            .background(HexSurface.copy(alpha = 0.94f))
                            .border(1.2.dp, TarnishedGold.copy(alpha = 0.72f), panelShape)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "REWARDS ADDED TO YOUR VAULT",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TarnishedGold,
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (outcome.levelUpCoinsEarned > 0) {
                                RewardBadgeChip(
                                    icon = Icons.Default.MonetizationOn,
                                    label = "+${formatCount(outcome.levelUpCoinsEarned)} Coins",
                                    tint = TarnishedGold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (outcome.levelUpPacksEarned > 0) {
                                RewardBadgeChip(
                                    icon = Icons.Default.Style,
                                    label = "+${outcome.levelUpPacksEarned} Crypt ${if (outcome.levelUpPacksEarned == 1) "Pack" else "Packs"}",
                                    tint = BrightCrimson,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Progress toward next level
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(tileShape)
                                .background(HexBackground.copy(alpha = 0.8f))
                                .border(0.8.dp, AntiqueBorder.copy(alpha = 0.5f), tileShape)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${formatCount(snapshot.totalXp)} Total XP",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = "${formatCount(snapshot.xpToNextLevel)} XP to Level ${snapshot.level + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TarnishedGold)
                                )
                            }
                            val animatedBar by animateFloatAsState(
                                targetValue = snapshot.progressFraction.coerceIn(0.03f, 1f),
                                animationSpec = tween(700),
                                label = "levelup_next_bar"
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(HexSurfaceHigh)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedBar)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Brush.horizontalGradient(listOf(BloodRed, BrightCrimson, TarnishedGold)))
                                )
                            }
                        }
                    }
                }

                // Staggered CTA Button
                AnimatedVisibility(
                    visible = showAction,
                    enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 2 }
                ) {
                    PrimaryActionButton(
                        text = "CLAIM & CONTINUE",
                        onClick = onDismiss,
                        containerColor = TarnishedGold,
                        contentColor = HexBackground,
                        height = 52.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("level_up_continue_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun ChallengeRowCard(
    item: ChallengeProgress,
    onClaim: () -> Unit
) {
    val tileShape = RoundedCornerShape(HexDeckTokens.TileCorner)
    val icon = when (item.challenge.metric) {
        ChallengeMetric.PACKS_OPENED -> Icons.Default.Style
        ChallengeMetric.UNIQUE_CARDS -> Icons.Default.CollectionsBookmark
        ChallengeMetric.BATTLE_WINS -> Icons.Default.Shield
        ChallengeMetric.TRADES_COMPLETED -> Icons.Default.SwapHoriz
        ChallengeMetric.CARDS_BURNED -> Icons.Default.LocalFireDepartment
        ChallengeMetric.ACTIVE_FRIENDS -> Icons.Default.People
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(tileShape)
            .background(HexBackground.copy(alpha = 0.86f))
            .border(
                width = 1.dp,
                color = when {
                    item.isClaimable -> TarnishedGold.copy(alpha = 0.75f)
                    item.isClaimed -> SuccessEmerald.copy(alpha = 0.45f)
                    else -> HexBorder
                },
                shape = tileShape
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        when {
                            item.isClaimable -> TarnishedGold.copy(alpha = 0.16f)
                            item.isClaimed -> SuccessEmerald.copy(alpha = 0.15f)
                            else -> HexSurfaceHigh
                        }
                    )
                    .border(
                        0.8.dp,
                        when {
                            item.isClaimable -> TarnishedGold.copy(alpha = 0.6f)
                            item.isClaimed -> SuccessEmerald.copy(alpha = 0.5f)
                            else -> HexBorder
                        },
                        RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.isClaimed) Icons.Default.CheckCircle else icon,
                    contentDescription = null,
                    tint = when {
                        item.isClaimable -> TarnishedGold
                        item.isClaimed -> SuccessEmerald
                        else -> TextSecondary
                    },
                    modifier = Modifier.size(19.dp)
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.challenge.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
                )
                Text(
                    text = item.challenge.description,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                )
            }

            StatusPill(
                label = "+${item.challenge.xpReward} XP",
                color = if (item.isClaimed) SuccessEmerald else TarnishedGold
            )
        }

        // Progress track + count
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(HexSurfaceHigh)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(item.fraction.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            when {
                                item.isClaimed -> SuccessEmerald
                                item.isClaimable -> TarnishedGold
                                else -> BrightCrimson
                            }
                        )
                )
            }
            Text(
                text = "${item.clampedValue}/${item.challenge.target}",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (item.isCompleted) TarnishedGold else TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }

        if (item.isClaimable) {
            PrimaryActionButton(
                text = "CLAIM +${item.challenge.xpReward} XP",
                onClick = onClaim,
                containerColor = TarnishedGold,
                contentColor = HexBackground,
                height = 48.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("claim_challenge_${item.challenge.id}")
            )
        } else if (item.isClaimed) {
            Text(
                text = "Claimed",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = SuccessEmerald,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

@Composable
private fun RewardBadgeChip(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(HexDeckTokens.ButtonCorner)
    Row(
        modifier = modifier
            .clip(shape)
            .background(HexSurface)
            .border(0.8.dp, tint.copy(alpha = 0.45f), shape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelMedium.copy(
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
private fun XpSourceLine(
    icon: ImageVector,
    label: String,
    xpText: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TarnishedGold,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
        )
        Text(
            text = xpText,
            style = MaterialTheme.typography.labelSmall.copy(
                color = TarnishedGold,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}
