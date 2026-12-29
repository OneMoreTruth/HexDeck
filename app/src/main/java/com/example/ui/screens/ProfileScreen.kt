package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.HexDeckAudioManager
import com.example.config.AppConfig
import com.example.model.AccountProgression
import com.example.model.ChallengeProgress
import com.example.model.FriendProfile
import com.example.model.FriendRequest
import com.example.model.HorrorCard
import com.example.model.PlayerProfile
import com.example.model.TradeHistoryEntry
import com.example.model.formatCount
import com.example.ui.components.AccountProgressionHeroCard
import com.example.ui.components.ChallengesBottomSheet
import com.example.ui.components.CollectionProgress
import com.example.ui.components.GothicOutlinedListRow
import com.example.ui.components.HexDeckTokens
import com.example.ui.components.LiquidGlassBottomSheet
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.ProgressionRoadmapSheet
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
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
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

private enum class ProfileSubView { OVERVIEW, FRIENDS }
private enum class ProfileSheet { NONE, CHALLENGES, ROADMAP, TRADE_HISTORY, MILESTONES, SIGN_OUT }

@Composable
fun ProfileScreen(
    player: PlayerProfile,
    catalog: List<HorrorCard>,
    collection: Map<String, Int>,
    friends: List<FriendProfile>,
    friendRequests: List<FriendRequest>,
    tradeHistory: List<TradeHistoryEntry>,
    notificationsEnabled: Boolean,
    onToggleNotifications: () -> Unit,
    onSendFriendRequest: (String) -> Unit,
    onRespondFriendRequest: (String, Boolean) -> Unit,
    onBlockFriend: (String) -> Unit,
    onClaimFriendMilestone: () -> Unit,
    onClaimChallenge: (String) -> Unit,
    onOpenTradeTab: () -> Unit,
    onViewFriendBinder: (FriendProfile) -> Unit = {},
    onGiftFriend: (FriendProfile) -> Unit = {},
    onOpenTutorial: () -> Unit,
    onSignOut: () -> Unit,
    contentBottomPadding: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    var subView by remember { mutableStateOf(ProfileSubView.OVERVIEW) }
    var activeSheet by remember { mutableStateOf(ProfileSheet.NONE) }
    val soundEnabled by HexDeckAudioManager.isSoundEnabled.collectAsState()
    val clipboard = LocalClipboardManager.current
    var copiedCode by remember { mutableStateOf(false) }

    if (subView != ProfileSubView.OVERVIEW) {
        BackHandler { subView = ProfileSubView.OVERVIEW }
    }

    when (subView) {
        ProfileSubView.FRIENDS -> {
            Column(modifier = modifier.fillMaxSize()) {
                SubViewHeader(title = "Friends", onBack = { subView = ProfileSubView.OVERVIEW })
                FriendsScreen(
                    ownFriendCode = player.friendCode,
                    friendMilestoneClaimed = player.friendMilestoneClaimed,
                    friends = friends,
                    requests = friendRequests,
                    onSendRequest = onSendFriendRequest,
                    onRespond = onRespondFriendRequest,
                    onBlock = onBlockFriend,
                    onClaimMilestone = onClaimFriendMilestone,
                    onOpenTradeTab = onOpenTradeTab,
                    onViewFriendBinder = onViewFriendBinder,
                    onGiftFriend = onGiftFriend,
                    contentBottomPadding = contentBottomPadding,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        ProfileSubView.OVERVIEW -> {
            val profileBackdrop = rememberLayerBackdrop()
            val ownedUnique = remember(collection, catalog) {
                catalog.count { (collection[it.id] ?: 0) > 0 }
            }
            val totalMatches = player.wins + player.losses
            val winRate = if (totalMatches > 0) ((player.wins * 100f) / totalMatches).toInt() else 0
            val activeFriends = remember(friends) { friends.count { it.status == "ACTIVE" } }
            val canClaimMilestone = activeFriends >= AppConfig.FRIEND_MILESTONE_TARGET && !player.friendMilestoneClaimed
            val catalogById = remember(catalog) { catalog.associateBy { it.id } }
            val progressionSnapshot = remember(player.xp) { player.progression }
            val challenges = remember(player, ownedUnique, activeFriends) {
                AccountProgression.evaluateChallenges(
                    player = player,
                    ownedUniqueCards = ownedUnique,
                    activeFriendsCount = activeFriends
                )
            }
            val claimableChallenges = remember(challenges) { challenges.count { it.isClaimable } }

            val achievements = remember(ownedUnique, player.wins, player.packsOpened, activeFriends, player.friendMilestoneClaimed) {
                listOf(
                    DerivedAchievement("First Pull", "Open 1 booster pack", player.packsOpened >= 1),
                    DerivedAchievement("Vault Keeper", "Collect 15 unique cards", ownedUnique >= 15),
                    DerivedAchievement("Arena Victor", "Win 5 battles", player.wins >= 5),
                    DerivedAchievement(
                        "Inner Circle",
                        "Add ${AppConfig.FRIEND_MILESTONE_TARGET} friends (+${formatCount(AppConfig.FRIEND_MILESTONE_REWARD_COINS)} Coins)",
                        activeFriends >= AppConfig.FRIEND_MILESTONE_TARGET || player.friendMilestoneClaimed
                    )
                )
            }
            val unlockedCount = achievements.count { it.unlocked }

            Box(modifier = modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(profileBackdrop)
                        .testTag("profile_screen"),
                    contentPadding = PaddingValues(
                        start = HexDeckTokens.ScreenHorizontalPadding,
                        end = HexDeckTokens.ScreenHorizontalPadding,
                        top = 12.dp,
                        bottom = 24.dp + contentBottomPadding
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Identity Header Card (matches reference profile top block)
                    item {
                        val headerShape = RoundedCornerShape(HexDeckTokens.PanelCorner)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(headerShape)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(BurgundyContainer.copy(alpha = 0.52f), HexSurface)
                                    )
                                )
                                .border(1.dp, AntiqueBorder.copy(alpha = 0.65f), headerShape)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                                        .background(HexSurfaceHigh)
                                        .border(1.5.dp, TarnishedGold, RoundedCornerShape(HexDeckTokens.TileCorner)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = player.username.firstOrNull()?.uppercase() ?: "H",
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontFamily = PirataOneFontFamily,
                                            color = TextPrimary
                                        )
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = player.username.ifBlank { "Collector" },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFamily = PirataOneFontFamily,
                                            color = TextPrimary,
                                            fontSize = 26.sp
                                        )
                                    )
                                    if (player.email.isNotBlank()) {
                                        Text(
                                            text = player.email,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                        )
                                    }
                                    if (player.friendCode.isNotBlank()) {
                                        Text(
                                            text = "ID · ${player.friendCode}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = TarnishedGold,
                                                letterSpacing = 1.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PrimaryActionButton(
                                    text = if (copiedCode) "CODE COPIED" else "COPY FRIEND ID",
                                    onClick = {
                                        if (player.friendCode.isNotBlank()) {
                                            clipboard.setText(AnnotatedString(player.friendCode))
                                            copiedCode = true
                                        }
                                    },
                                    icon = if (copiedCode) Icons.Default.CheckCircle else Icons.Default.ContentCopy,
                                    containerColor = BloodRed,
                                    height = 48.dp,
                                    modifier = Modifier.weight(1f)
                                )
                                SecondaryActionButton(
                                    text = "FRIENDS ($activeFriends)",
                                    onClick = { subView = ProfileSubView.FRIENDS },
                                    icon = Icons.Default.People,
                                    borderColor = TarnishedGold.copy(alpha = 0.55f),
                                    contentColor = TextPrimary,
                                    height = 48.dp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Account Progression Hero Showcase (Rank, Level, Title, XP bar, Next Level Rewards)
                    item {
                        AccountProgressionHeroCard(
                            snapshot = progressionSnapshot,
                            claimableChallenges = claimableChallenges,
                            onOpenChallenges = { activeSheet = ProfileSheet.CHALLENGES },
                            onOpenRoadmap = { activeSheet = ProfileSheet.ROADMAP }
                        )
                    }

                    // Compact Collector Stats Card
                    item {
                        val panelShape = RoundedCornerShape(HexDeckTokens.PanelCorner)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(panelShape)
                                .background(HexSurface)
                                .border(1.dp, HexBorder, panelShape)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CollectionProgress(
                                ownedUnique = ownedUnique,
                                totalCatalog = catalog.size
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatTile("Packs", player.packsOpened.toString(), Icons.Default.Style, Modifier.weight(1f))
                                StatTile("Wins", player.wins.toString(), Icons.Default.Shield, Modifier.weight(1f))
                                StatTile("Win Rate", "$winRate%", Icons.Default.EmojiEvents, Modifier.weight(1f))
                            }
                        }
                    }

                    if (canClaimMilestone) {
                        item {
                            PrimaryActionButton(
                                text = "CLAIM 5-FRIEND BONUS (+${formatCount(AppConfig.FRIEND_MILESTONE_REWARD_COINS)} COINS)",
                                onClick = onClaimFriendMilestone,
                                icon = Icons.Default.CardGiftcard,
                                containerColor = TarnishedGold,
                                contentColor = HexBackground,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Outlined List Rows (matching reference Profile screen anatomy)
                    item {
                        Spacer(modifier = Modifier.height(2.dp))
                        SectionHeader(title = "Account & Rituals")
                    }

                    item {
                        GothicOutlinedListRow(
                            title = "Friends & Requests",
                            subtitle = "$activeFriends active · ${activeFriends.coerceAtMost(AppConfig.FRIEND_MILESTONE_TARGET)}/${AppConfig.FRIEND_MILESTONE_TARGET} milestone",
                            leadingIcon = Icons.Default.People,
                            leadingTint = TarnishedGold,
                            onClick = { subView = ProfileSubView.FRIENDS },
                            modifier = Modifier.testTag("profile_open_friends_card")
                        ) {
                            if (friendRequests.isNotEmpty()) {
                                StatusPill("${friendRequests.size} Pending", BrightCrimson)
                            } else {
                                Icon(Icons.Default.Add, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    item {
                        GothicOutlinedListRow(
                            title = "Past Trades",
                            subtitle = if (tradeHistory.isEmpty()) "No completed trades yet" else "${tradeHistory.size} trade record${if (tradeHistory.size == 1) "" else "s"}",
                            leadingIcon = Icons.Default.History,
                            leadingTint = TextSecondary,
                            onClick = { activeSheet = ProfileSheet.TRADE_HISTORY },
                            modifier = Modifier.testTag("profile_past_trades_row")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }

                    item {
                        GothicOutlinedListRow(
                            title = "Account Challenges",
                            subtitle = "${challenges.count { it.isClaimed }} / ${challenges.size} claimed · Earn bonus XP",
                            leadingIcon = Icons.Default.EmojiEvents,
                            leadingTint = TarnishedGold,
                            onClick = { activeSheet = ProfileSheet.CHALLENGES },
                            modifier = Modifier.testTag("profile_challenges_row")
                        ) {
                            if (claimableChallenges > 0) {
                                StatusPill("$claimableChallenges Ready", TarnishedGold)
                            } else {
                                Icon(Icons.Default.Add, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    item {
                        GothicOutlinedListRow(
                            title = "Milestones & Honors",
                            subtitle = "$unlockedCount / ${achievements.size} unlocked",
                            leadingIcon = Icons.Default.EmojiEvents,
                            leadingTint = TarnishedGold,
                            onClick = { activeSheet = ProfileSheet.MILESTONES },
                            modifier = Modifier.testTag("profile_milestones_row")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }

                    item {
                        GothicOutlinedListRow(
                            title = "Free Pack Alerts",
                            subtitle = "Notify when the 4-hour free pack is ready",
                            leadingIcon = if (notificationsEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                            leadingTint = if (notificationsEnabled) TarnishedGold else TextSecondary
                        ) {
                            Switch(
                                checked = notificationsEnabled,
                                onCheckedChange = { onToggleNotifications() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = TextPrimary,
                                    checkedTrackColor = BloodRed,
                                    checkedBorderColor = BrightCrimson,
                                    uncheckedThumbColor = TextSecondary,
                                    uncheckedTrackColor = HexBackground,
                                    uncheckedBorderColor = HexBorder
                                ),
                                modifier = Modifier.testTag("settings_notifications_switch")
                            )
                        }
                    }

                    item {
                        GothicOutlinedListRow(
                            title = "Ambience & SFX",
                            subtitle = "Gothic audio and pack-rip effects",
                            leadingIcon = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            leadingTint = if (soundEnabled) TarnishedGold else TextSecondary
                        ) {
                            Switch(
                                checked = soundEnabled,
                                onCheckedChange = { HexDeckAudioManager.setSoundEnabled(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = TextPrimary,
                                    checkedTrackColor = BloodRed,
                                    checkedBorderColor = BrightCrimson,
                                    uncheckedThumbColor = TextSecondary,
                                    uncheckedTrackColor = HexBackground,
                                    uncheckedBorderColor = HexBorder
                                ),
                                modifier = Modifier.testTag("settings_sound_switch")
                            )
                        }
                    }

                    item {
                        GothicOutlinedListRow(
                            title = "How to Play Guide",
                            subtitle = "Replay the HEXDECK onboarding",
                            leadingIcon = Icons.AutoMirrored.Outlined.HelpOutline,
                            leadingTint = TextSecondary,
                            onClick = onOpenTutorial,
                            modifier = Modifier.testTag("settings_replay_tutorial")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }

                    // Bottom centered crimson-tinted Sign Out button (mirrors reference Profile footer)
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            val signOutShape = RoundedCornerShape(HexDeckTokens.ButtonCorner)
                            Row(
                                modifier = Modifier
                                    .clip(signOutShape)
                                    .background(BloodRed.copy(alpha = 0.22f))
                                    .border(1.dp, BrightCrimson.copy(alpha = 0.55f), signOutShape)
                                    .clickable { activeSheet = ProfileSheet.SIGN_OUT }
                                    .padding(horizontal = 28.dp, vertical = 13.dp)
                                    .testTag("settings_sign_out_row"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = null,
                                    tint = BrightCrimson,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Sign Out",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = BrightCrimson,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }
                }

                // Sibling Liquid Glass Bottom Sheets
                when (activeSheet) {
                    ProfileSheet.CHALLENGES -> {
                        ChallengesBottomSheet(
                            backdrop = profileBackdrop,
                            challenges = challenges,
                            onClaimChallenge = onClaimChallenge,
                            onDismiss = { activeSheet = ProfileSheet.NONE }
                        )
                    }

                    ProfileSheet.ROADMAP -> {
                        ProgressionRoadmapSheet(
                            backdrop = profileBackdrop,
                            snapshot = progressionSnapshot,
                            onDismiss = { activeSheet = ProfileSheet.NONE }
                        )
                    }

                    ProfileSheet.TRADE_HISTORY -> {
                        LiquidGlassBottomSheet(
                            backdrop = profileBackdrop,
                            title = "Past Trades",
                            subtitle = "Completed and cancelled friend exchanges",
                            onDismiss = { activeSheet = ProfileSheet.NONE }
                        ) {
                            if (tradeHistory.isEmpty()) {
                                Text(
                                    text = "No trade activity yet. Add friends to begin exchanging cards.",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    tradeHistory.take(6).forEach { entry ->
                                        val wantedName = entry.wantedCardId?.let { catalogById[it]?.name ?: it }
                                        val cardName = if (entry.isCardRequest) {
                                            "Card Request"
                                        } else {
                                            catalogById[entry.offeredCardId]?.name ?: entry.offeredCardId
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                                                .background(HexBackground.copy(alpha = 0.78f))
                                                .border(1.dp, HexBorder, RoundedCornerShape(HexDeckTokens.TileCorner))
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = cardName,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
                                                )
                                                Text(
                                                    text = when {
                                                        entry.isCardRequest -> "Asked for ${wantedName ?: "card"}"
                                                        entry.wantedCoins != null -> "Requested ${formatCount(entry.wantedCoins)} Coins"
                                                        wantedName != null -> "Swap for $wantedName"
                                                        else -> "Friend trade"
                                                    },
                                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                                )
                                            }
                                            StatusPill(
                                                label = entry.outcome,
                                                color = if (entry.outcome == "COMPLETED") SuccessEmerald else TextMuted
                                            )
                                        }
                                    }
                                }
                            }
                            PrimaryActionButton(
                                text = "OPEN TRADE BOARD",
                                onClick = {
                                    activeSheet = ProfileSheet.NONE
                                    onOpenTradeTab()
                                },
                                containerColor = BloodRed,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    ProfileSheet.MILESTONES -> {
                        LiquidGlassBottomSheet(
                            backdrop = profileBackdrop,
                            title = "Milestones",
                            subtitle = "$unlockedCount of ${achievements.size} collector honors unlocked",
                            onDismiss = { activeSheet = ProfileSheet.NONE }
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                achievements.forEach { ach ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                                            .background(HexBackground.copy(alpha = 0.78f))
                                            .border(
                                                1.dp,
                                                if (ach.unlocked) SuccessEmerald.copy(alpha = 0.45f) else HexBorder,
                                                RoundedCornerShape(HexDeckTokens.TileCorner)
                                            )
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (ach.unlocked) Icons.Default.CheckCircle else Icons.Default.EmojiEvents,
                                            contentDescription = null,
                                            tint = if (ach.unlocked) SuccessEmerald else TextMuted,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = ach.title,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    color = if (ach.unlocked) TextPrimary else TextSecondary
                                                )
                                            )
                                            Text(
                                                text = ach.subtitle,
                                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                            )
                                        }
                                        StatusPill(
                                            label = if (ach.unlocked) "Unlocked" else "Locked",
                                            color = if (ach.unlocked) SuccessEmerald else TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    ProfileSheet.SIGN_OUT -> {
                        LiquidGlassBottomSheet(
                            backdrop = profileBackdrop,
                            title = "Sign Out?",
                            subtitle = player.email.ifBlank { player.username },
                            onDismiss = { activeSheet = ProfileSheet.NONE }
                        ) {
                            Text(
                                text = "You will need to sign back in to access your collection, trades, and multiplayer battles.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SecondaryActionButton(
                                    text = "CANCEL",
                                    onClick = { activeSheet = ProfileSheet.NONE },
                                    modifier = Modifier.weight(1f)
                                )
                                PrimaryActionButton(
                                    text = "SIGN OUT",
                                    onClick = {
                                        activeSheet = ProfileSheet.NONE
                                        onSignOut()
                                    },
                                    containerColor = StatusDanger,
                                    modifier = Modifier.weight(1.2f)
                                )
                            }
                        }
                    }

                    ProfileSheet.NONE -> Unit
                }
            }
        }
    }
}

private data class DerivedAchievement(
    val title: String,
    val subtitle: String,
    val unlocked: Boolean
)

@Composable
private fun StatTile(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(HexDeckTokens.TileCorner)
    Column(
        modifier = modifier
            .clip(shape)
            .background(HexBackground)
            .border(1.dp, HexBorder, shape)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = TarnishedGold, modifier = Modifier.size(16.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 9.sp)
        )
    }
}

@Composable
private fun SubViewHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(HexCharcoal)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("profile_subview_back")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to profile", tint = TextPrimary)
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = PirataOneFontFamily,
                color = TextPrimary
            )
        )
    }
    HorizontalDivider(color = HexBorder, thickness = 0.75.dp)
}
