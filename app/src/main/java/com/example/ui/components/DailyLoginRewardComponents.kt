package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.DailyDayTileStatus
import com.example.model.DailyLoginRewardDay
import com.example.model.DailyLoginSchedule
import com.example.model.DailyLoginStreakState
import com.example.model.formatCount
import com.example.service.DailyBonusOutcome
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.BurgundyContainer
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CoinGold
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexBorderStrong
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.HexSurfaceHigh
import com.example.ui.theme.Obsidian
import com.example.ui.theme.ShardViolet
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Compact 7-day daily login streak card displayed on HomeScreen.
 * Shows the 7-day progress pips, today's exact reward, quick claim CTA, and opens the full calendar on tap.
 */
@Composable
fun DailyLoginHomeCard(
    streakState: DailyLoginStreakState,
    isClaiming: Boolean,
    onOpenCalendar: () -> Unit,
    onClaimNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canClaim = streakState.canClaimToday
    val activeReward = streakState.activeRewardDay
    val pulse = rememberInfiniteTransition(label = "daily_home_pulse")
    val glowAlpha by pulse.animateFloat(
        initialValue = 0.50f,
        targetValue = 0.96f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(HexDeckTokens.PanelCorner))
            .background(
                Brush.horizontalGradient(
                    if (canClaim) listOf(BurgundyContainer.copy(alpha = 0.80f), HexSurface, Color(0xFF21170C))
                    else listOf(HexSurface, HexCharcoal)
                )
            )
            .border(
                width = if (canClaim) 1.25.dp else 1.dp,
                color = if (canClaim) TarnishedGold.copy(alpha = glowAlpha) else HexBorder,
                shape = RoundedCornerShape(HexDeckTokens.PanelCorner)
            )
            .clickable(onClick = onOpenCalendar)
            .padding(14.dp)
            .testTag("home_daily_login_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                    .background(if (canClaim) TarnishedGold.copy(alpha = 0.16f) else HexBackground)
                    .border(
                        1.dp,
                        if (canClaim) TarnishedGold.copy(alpha = 0.65f) else HexBorder,
                        RoundedCornerShape(HexDeckTokens.TileCorner)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (canClaim) Icons.Default.CardGiftcard else Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (canClaim) TarnishedGold else SuccessEmerald,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "7-Day Login Rewards",
                        style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (canClaim) TarnishedGold.copy(alpha = 0.18f) else HexBackground)
                            .border(
                                0.75.dp,
                                if (canClaim) TarnishedGold.copy(alpha = 0.55f) else HexBorder,
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (canClaim) {
                                "DAY ${streakState.claimableDay} / 7"
                            } else {
                                "${streakState.claimedDaysInCycle} / 7"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                color = if (canClaim) TarnishedGold else SuccessEmerald,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp
                            )
                        )
                    }
                }
                Text(
                    text = if (canClaim) {
                        "Day ${activeReward.day}: ${activeReward.summaryLine()}"
                    } else {
                        "Claimed today · Tomorrow: Day ${activeReward.day} (${activeReward.primaryRewardLabel()})"
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (canClaim) TarnishedGold else TextSecondary
                    )
                )
            }

            if (canClaim) {
                PrimaryActionButton(
                    text = if (isClaiming) "..." else "CLAIM",
                    onClick = onClaimNow,
                    enabled = !isClaiming,
                    containerColor = TarnishedGold,
                    contentColor = HexBackground,
                    modifier = Modifier.testTag("home_claim_daily_bonus")
                )
            } else {
                StatusPill(label = "Calendar", color = SuccessEmerald)
            }
        }

        // Compact 7-day progress pips (Days 1..7)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DailyLoginSchedule.DAYS.forEach { rewardDay ->
                val status = streakState.statusForDay(rewardDay.day)
                val isPackDay = rewardDay.grantsFreePack
                val pipBg = when (status) {
                    DailyDayTileStatus.CLAIMED -> SuccessEmerald.copy(alpha = 0.22f)
                    DailyDayTileStatus.CLAIMABLE_TODAY -> TarnishedGold.copy(alpha = 0.24f)
                    DailyDayTileStatus.LOCKED -> if (isPackDay) BurgundyContainer.copy(alpha = 0.45f) else HexBackground
                }
                val pipBorder = when (status) {
                    DailyDayTileStatus.CLAIMED -> SuccessEmerald.copy(alpha = 0.65f)
                    DailyDayTileStatus.CLAIMABLE_TODAY -> TarnishedGold
                    DailyDayTileStatus.LOCKED -> if (isPackDay) TarnishedGold.copy(alpha = 0.40f) else HexBorder
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(pipBg)
                        .border(if (status == DailyDayTileStatus.CLAIMABLE_TODAY) 1.25.dp else 0.75.dp, pipBorder, RoundedCornerShape(8.dp))
                        .padding(vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "D${rewardDay.day}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (status) {
                                DailyDayTileStatus.CLAIMED -> SuccessEmerald
                                DailyDayTileStatus.CLAIMABLE_TODAY -> TarnishedGold
                                DailyDayTileStatus.LOCKED -> if (isPackDay) TarnishedGold.copy(alpha = 0.85f) else TextMuted
                            }
                        )
                    )
                    Icon(
                        imageVector = when {
                            status == DailyDayTileStatus.CLAIMED -> Icons.Default.Check
                            rewardDay.isGrandFinale -> Icons.Default.AutoAwesome
                            rewardDay.grantsFreePack -> Icons.Default.Style
                            rewardDay.shards > 0 -> Icons.Default.Diamond
                            else -> Icons.Default.MonetizationOn
                        },
                        contentDescription = null,
                        tint = when {
                            status == DailyDayTileStatus.CLAIMED -> SuccessEmerald
                            status == DailyDayTileStatus.CLAIMABLE_TODAY -> TarnishedGold
                            rewardDay.isGrandFinale -> BrightCrimson
                            rewardDay.grantsFreePack -> TarnishedGold.copy(alpha = 0.75f)
                            else -> TextSecondary.copy(alpha = 0.7f)
                        },
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

/**
 * Full 7-Day Daily Login Reward Calendar modal dialog.
 * Displays Days 1–6 in a 2x3 gothic grid, Day 7 Grand Covenant finale banner,
 * live claim button, and instant claimed reward celebration banner.
 */
@Composable
fun DailyLoginRewardDialog(
    streakState: DailyLoginStreakState,
    isClaiming: Boolean,
    lastClaimedOutcome: DailyBonusOutcome?,
    onClaim: () -> Unit,
    onDismiss: () -> Unit
) {
    val canClaim = streakState.canClaimToday
    val activeDay = streakState.activeRewardDay
    val pulse = rememberInfiniteTransition(label = "daily_modal_pulse")
    val activeScale by pulse.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(tween(950, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "active_day_scale"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .navigationBarsPadding()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF211014), HexSurface, HexBackground)
                    )
                )
                .border(1.5.dp, TarnishedGold.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                .testTag("daily_login_reward_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(TarnishedGold.copy(alpha = 0.16f))
                                .border(1.dp, TarnishedGold.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = TarnishedGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "7-DAY CRYPT COVENANT",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = CinzelFontFamily,
                                    color = BoneWhite,
                                    letterSpacing = 1.4.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = when {
                                    streakState.streakWasReset -> "Streak reset · Start fresh on Day 1!"
                                    canClaim -> "Day ${activeDay.day} of 7 ready to claim"
                                    streakState.claimedDaysInCycle >= 7 -> "7-Day cycle complete! New cycle starts tomorrow"
                                    else -> "Streak: ${streakState.claimedDaysInCycle} / 7 · Return tomorrow for Day ${streakState.nextDayNumber}"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (canClaim) TarnishedGold else TextSecondary,
                                    fontSize = 11.5.sp
                                )
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("daily_reward_dialog_close")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close 7-day daily rewards",
                            tint = TextSecondary
                        )
                    }
                }

                // Celebration banner right after claiming inside the modal
                AnimatedVisibility(
                    visible = lastClaimedOutcome != null,
                    enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.94f)
                ) {
                    lastClaimedOutcome?.let { claimed ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(SuccessEmerald.copy(alpha = 0.16f))
                                .border(1.dp, SuccessEmerald.copy(alpha = 0.72f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = SuccessEmerald,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "DAY ${claimed.dayNumber} CLAIMED — ${claimed.rewardTitle.uppercase()}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = SuccessEmerald,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    )
                                )
                                val loot = buildList {
                                    if (claimed.freePacksEarned > 0) {
                                        add("+${claimed.freePacksEarned} Free Pack${if (claimed.freePacksEarned > 1) "s" else ""}")
                                    }
                                    if (claimed.coinsEarned > 0) add("+${formatCount(claimed.coinsEarned)} Coins")
                                    if (claimed.shardsEarned > 0) add("+${claimed.shardsEarned} Soul Shards")
                                    add("+${claimed.xpOutcome.xpGained} XP")
                                }.joinToString(" · ")
                                Text(
                                    text = loot,
                                    style = MaterialTheme.typography.bodySmall.copy(color = BoneWhite)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Days 1..3 Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DailyLoginSchedule.DAYS.subList(0, 3).forEach { rewardDay ->
                        DailyRewardDayTile(
                            rewardDay = rewardDay,
                            status = streakState.statusForDay(rewardDay.day),
                            activeScale = activeScale,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Days 4..6 Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DailyLoginSchedule.DAYS.subList(3, 6).forEach { rewardDay ->
                        DailyRewardDayTile(
                            rewardDay = rewardDay,
                            status = streakState.statusForDay(rewardDay.day),
                            activeScale = activeScale,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Day 7 Grand Covenant Finale Banner
                val day7 = DailyLoginSchedule.rewardForDay(7)
                DaySevenGrandBanner(
                    rewardDay = day7,
                    status = streakState.statusForDay(7),
                    activeScale = activeScale,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Primary Claim / Done CTA
                Button(
                    onClick = if (canClaim) onClaim else onDismiss,
                    enabled = !isClaiming,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canClaim) TarnishedGold else HexSurfaceHigh,
                        contentColor = if (canClaim) Obsidian else BoneWhite,
                        disabledContainerColor = HexSurfaceHigh,
                        disabledContentColor = TextMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("daily_reward_modal_claim_button")
                ) {
                    Icon(
                        imageVector = if (canClaim) Icons.Default.CardGiftcard else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (canClaim) Obsidian else SuccessEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FitButtonText(
                        text = when {
                            isClaiming -> "CLAIMING REWARD..."
                            canClaim -> "CLAIM DAY ${activeDay.day} REWARD"
                            else -> "CLAIMED TODAY · RETURN TOMORROW"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (canClaim) Obsidian else BoneWhite,
                            letterSpacing = 1.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Log in each UTC calendar day to climb to Day 7. Missing a day resets the cycle to Day 1.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextMuted,
                        fontSize = 10.sp
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun DailyRewardDayTile(
    rewardDay: DailyLoginRewardDay,
    status: DailyDayTileStatus,
    activeScale: Float,
    modifier: Modifier = Modifier
) {
    val isToday = status == DailyDayTileStatus.CLAIMABLE_TODAY
    val isClaimed = status == DailyDayTileStatus.CLAIMED
    val isMilestonePack = rewardDay.grantsFreePack

    val bgBrush = when {
        isToday -> Brush.verticalGradient(listOf(Color(0xFF3A250B), Color(0xFF1F1215)))
        isClaimed -> Brush.verticalGradient(listOf(Color(0xFF10241A), HexSurface))
        isMilestonePack -> Brush.verticalGradient(listOf(Color(0xFF2B1218), HexSurface))
        else -> Brush.verticalGradient(listOf(HexSurfaceHigh.copy(alpha = 0.72f), HexCharcoal))
    }
    val borderColor = when {
        isToday -> TarnishedGold
        isClaimed -> SuccessEmerald.copy(alpha = 0.65f)
        isMilestonePack -> TarnishedGold.copy(alpha = 0.55f)
        else -> HexBorder
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                if (isToday) {
                    scaleX = activeScale
                    scaleY = activeScale
                }
            }
            .clip(RoundedCornerShape(14.dp))
            .background(bgBrush)
            .border(if (isToday) 1.75.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .testTag("daily_reward_day_${rewardDay.day}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Day pill + status icon
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DAY ${rewardDay.day}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    color = when {
                        isToday -> TarnishedGold
                        isClaimed -> SuccessEmerald
                        else -> TextSecondary
                    }
                )
            )
            when (status) {
                DailyDayTileStatus.CLAIMED -> Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(SuccessEmerald),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Claimed", tint = Obsidian, modifier = Modifier.size(11.dp))
                }
                DailyDayTileStatus.CLAIMABLE_TODAY -> Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(TarnishedGold)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "NOW",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 7.sp,
                            color = Obsidian,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
                DailyDayTileStatus.LOCKED -> Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Upcoming",
                    tint = TextMuted,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        // Center reward icon
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isMilestonePack -> TarnishedGold.copy(alpha = 0.22f)
                        rewardDay.shards > 0 -> ShardViolet.copy(alpha = 0.20f)
                        else -> CoinGold.copy(alpha = 0.16f)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when {
                    isMilestonePack -> Icons.Default.Style
                    rewardDay.shards > 0 -> Icons.Default.Diamond
                    else -> Icons.Default.MonetizationOn
                },
                contentDescription = null,
                tint = when {
                    isMilestonePack -> TarnishedGold
                    rewardDay.shards > 0 -> ShardViolet
                    else -> CoinGold
                },
                modifier = Modifier.size(19.dp)
            )
        }

        // Primary loot label
        Text(
            text = when {
                rewardDay.freePacks > 0 -> "+${rewardDay.freePacks} PACK"
                else -> "+${formatCount(rewardDay.coins)}"
            },
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isClaimed) SuccessEmerald else BoneWhite
            ),
            maxLines = 1
        )

        // Secondary reward line
        Text(
            text = when {
                rewardDay.freePacks > 0 && rewardDay.coins > 0 -> "+${rewardDay.coins} Coins"
                rewardDay.shards > 0 -> "+${rewardDay.shards} Shards"
                else -> "+${rewardDay.xp} XP"
            },
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                color = when {
                    rewardDay.shards > 0 -> ShardViolet
                    rewardDay.freePacks > 0 -> TarnishedGold
                    else -> TextSecondary
                }
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DaySevenGrandBanner(
    rewardDay: DailyLoginRewardDay,
    status: DailyDayTileStatus,
    activeScale: Float,
    modifier: Modifier = Modifier
) {
    val isToday = status == DailyDayTileStatus.CLAIMABLE_TODAY
    val isClaimed = status == DailyDayTileStatus.CLAIMED

    Row(
        modifier = modifier
            .graphicsLayer {
                if (isToday) {
                    scaleX = activeScale
                    scaleY = activeScale
                }
            }
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    colors = when {
                        isClaimed -> listOf(Color(0xFF10241A), HexSurface, Color(0xFF152920))
                        else -> listOf(Color(0xFF3E0A12), Color(0xFF261215), Color(0xFF33230A))
                    }
                )
            )
            .border(
                width = if (isToday) 2.dp else 1.25.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        if (isClaimed) SuccessEmerald else BrightCrimson,
                        if (isClaimed) SuccessEmerald else TarnishedGold
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("daily_reward_day_7"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.radialGradient(
                        listOf(TarnishedGold.copy(alpha = 0.34f), BloodRed.copy(alpha = 0.35f))
                    )
                )
                .border(1.dp, TarnishedGold.copy(alpha = 0.75f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isClaimed) Icons.Default.CheckCircle else Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = if (isClaimed) SuccessEmerald else TarnishedGold,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "DAY 7 · GRAND COVENANT",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = CinzelFontFamily,
                        fontSize = 11.5.sp,
                        letterSpacing = 1.sp,
                        color = if (isClaimed) SuccessEmerald else TarnishedGold,
                        fontWeight = FontWeight.Bold
                    )
                )
                if (isToday) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(TarnishedGold)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "READY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 7.5.sp,
                                color = Obsidian,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }
            }
            Text(
                text = "${rewardDay.freePacks} Free Crypt Packs · ${formatCount(rewardDay.coins)} Coins · ${rewardDay.shards} Shards",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = BoneWhite,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp
                )
            )
            Text(
                text = "+${rewardDay.xp} Collector XP Finale Bonus",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = AntiqueBorder.copy(alpha = 0.95f).let { TarnishedGold.copy(alpha = 0.85f) },
                    fontSize = 9.5.sp
                )
            )
        }
    }
}
