package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.HexDeckAudioManager
import com.example.config.AppConfig
import com.example.model.AccountProgression
import com.example.model.FriendProfile
import com.example.model.FriendRequest
import com.example.model.HorrorCard
import com.example.model.PlayerProfile
import com.example.model.TradeHistoryEntry
import com.example.model.formatCount
import com.example.ui.components.ChallengesBottomSheet
import com.example.ui.components.GlassAccentButton
import com.example.ui.components.GlassGroupedList
import com.example.ui.components.GlassHeader
import com.example.ui.components.GlassListRow
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlassPreferences
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.GlassSectionHeading
import com.example.ui.components.LiquidSheetDefaults
import com.example.ui.components.LocalGlassTint
import com.example.ui.components.LocalGlassTintSetter
import com.example.ui.components.LocalHazeState
import com.example.ui.components.ProgressRingsPanel
import com.example.ui.components.ProgressionRoadmapSheet
import com.example.ui.components.glass
import com.example.ui.theme.Accent
import com.example.ui.theme.GlassDivider
import com.example.ui.theme.RingCollectionColor
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

private enum class ProfileSubView { OVERVIEW, FRIENDS }
private enum class ProfileSheet { NONE, CHALLENGES, ROADMAP, TRADE_HISTORY, MILESTONES, SIGN_OUT }

@OptIn(ExperimentalMaterial3Api::class)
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
    onNavigateMarket: () -> Unit = onOpenTradeTab,
    onNavigateBattles: () -> Unit = {},
    contentBottomPadding: Dp = 120.dp,
    modifier: Modifier = Modifier
) {
    val haze = LocalHazeState.current
    val glassTint = LocalGlassTint.current
    val setGlassTint = LocalGlassTintSetter.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var subView by remember { mutableStateOf(ProfileSubView.OVERVIEW) }
    var activeSheet by remember { mutableStateOf(ProfileSheet.NONE) }
    var copiedFriendId by remember { mutableStateOf(false) }
    var copiedFeedbackEmail by remember { mutableStateOf(false) }

    LaunchedEffect(copiedFriendId) {
        if (copiedFriendId) {
            delay(1800L)
            copiedFriendId = false
        }
    }

    LaunchedEffect(copiedFeedbackEmail) {
        if (copiedFeedbackEmail) {
            delay(1800L)
            copiedFeedbackEmail = false
        }
    }

    if (subView != ProfileSubView.OVERVIEW) {
        BackHandler { subView = ProfileSubView.OVERVIEW }
    }

    val soundEnabled by HexDeckAudioManager.isSoundEnabled.collectAsState()
    val ownedUniqueCount = remember(collection, catalog) {
        catalog.count { (collection[it.id] ?: 0) > 0 }
    }
    val activeFriendsCount = remember(friends) {
        friends.count { it.status == "ACTIVE" }
    }
    val progression = player.progression
    val challenges = remember(player, ownedUniqueCount, activeFriendsCount) {
        AccountProgression.evaluateChallenges(
            player = player,
            ownedUniqueCards = ownedUniqueCount,
            activeFriendsCount = activeFriendsCount
        )
    }
    val claimableChallengeCount = remember(challenges) {
        challenges.count { it.isClaimable }
    }
    val canClaimFriendMilestone = activeFriendsCount >= AppConfig.FRIEND_MILESTONE_TARGET && !player.friendMilestoneClaimed

    if (subView == ProfileSubView.FRIENDS) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .testTag("profile_friends_subview")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .glass(haze = haze, shape = CircleShape, tint = glassTint)
                        .clickable(role = Role.Button) { subView = ProfileSubView.OVERVIEW }
                        .testTag("friends_back_to_profile"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Back to Profile",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Text(
                    text = "Friends",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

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
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 0.dp,
            bottom = contentBottomPadding
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "profile_header") {
            GlassHeader(
                title = "Profile",
                coins = player.coins,
                shards = player.shards,
                username = player.username,
                profileBadgeCount = friendRequests.size + claimableChallengeCount,
                onProfileClick = {}
            )
        }

        // Centered Name Panel — STRICTLY NO EMAIL SHOWN ON THIS SCREEN
        item(key = "profile_name_panel") {
            GlassPanel(
                haze = haze,
                tint = glassTint,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                modifier = Modifier.testTag("profile_name_panel")
            ) {
                Text(
                    text = player.username.ifBlank { "Collector" },
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${progression.title}, level ${progression.level}",
                    color = TextSecondary,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Three Progress Rings: Level, Collection, Win Rate
        item(key = "profile_rings") {
            ProgressRingsPanel(
                player = player,
                ownedUniqueCount = ownedUniqueCount,
                totalCatalogCount = catalog.size,
                haze = haze,
                tint = glassTint
            )
        }

        // Account grouped glass list
        item(key = "profile_account_section") {
            Column {
                GlassSectionHeading(title = "Account")
                GlassGroupedList(haze = haze, tint = glassTint) {
                    GlassListRow(
                        title = "Friend ID",
                        trailingText = when {
                            copiedFriendId -> "Copied"
                            player.friendCode.isNotBlank() -> player.friendCode
                            else -> "Loading..."
                        },
                        accentTextColor = if (copiedFriendId) RingCollectionColor else TextSecondary,
                        showDividerAbove = false,
                        onClick = {
                            if (player.friendCode.isNotBlank()) {
                                clipboard.setText(AnnotatedString(player.friendCode))
                                copiedFriendId = true
                            }
                        },
                        modifier = Modifier.testTag("profile_copy_friend_id")
                    )

                    GlassListRow(
                        title = "Packs opened",
                        trailingText = formatCount(player.packsOpened),
                        showDividerAbove = true,
                        onClick = onNavigateMarket,
                        modifier = Modifier.testTag("profile_packs_opened")
                    )

                    GlassListRow(
                        title = "Battles won",
                        trailingText = formatCount(player.wins),
                        showDividerAbove = true,
                        onClick = onNavigateBattles,
                        modifier = Modifier.testTag("profile_battles_won")
                    )

                    GlassListRow(
                        title = "Friends & requests",
                        trailingText = "$activeFriendsCount active",
                        badgeCount = friendRequests.size,
                        showDividerAbove = true,
                        onClick = { subView = ProfileSubView.FRIENDS },
                        modifier = Modifier.testTag("profile_friends_row")
                    )

                    if (canClaimFriendMilestone) {
                        GlassListRow(
                            title = "${AppConfig.FRIEND_MILESTONE_TARGET}-Friend milestone",
                            trailingText = "Claim +${formatCount(AppConfig.FRIEND_MILESTONE_REWARD_COINS)} coins",
                            accentTextColor = RingCollectionColor,
                            showDividerAbove = true,
                            onClick = onClaimFriendMilestone,
                            modifier = Modifier.testTag("profile_claim_friend_milestone")
                        )
                    }

                    GlassListRow(
                        title = "Collector challenges",
                        trailingText = if (claimableChallengeCount > 0) "Claim XP" else "View",
                        badgeCount = claimableChallengeCount,
                        accentTextColor = if (claimableChallengeCount > 0) RingCollectionColor else TextSecondary,
                        showDividerAbove = true,
                        onClick = { activeSheet = ProfileSheet.CHALLENGES },
                        modifier = Modifier.testTag("profile_challenges_row")
                    )

                    GlassListRow(
                        title = "XP & level guide",
                        trailingText = "${formatCount(player.xp)} XP",
                        showDividerAbove = true,
                        onClick = { activeSheet = ProfileSheet.ROADMAP },
                        modifier = Modifier.testTag("profile_roadmap_row")
                    )

                    GlassListRow(
                        title = "Past trades",
                        trailingText = "${tradeHistory.size}",
                        showDividerAbove = true,
                        onClick = { activeSheet = ProfileSheet.TRADE_HISTORY },
                        modifier = Modifier.testTag("profile_trade_history_row")
                    )

                    GlassListRow(
                        title = "Milestones & honors",
                        trailingText = progression.rankBadge,
                        showDividerAbove = true,
                        onClick = { activeSheet = ProfileSheet.MILESTONES },
                        modifier = Modifier.testTag("profile_milestones_row")
                    )
                }
            }
        }

        // Glass customization slider ("Clear to tinted", 4%-40%, persisted)
        item(key = "profile_glass_section") {
            Column {
                GlassSectionHeading(title = "Glass")
                GlassPanel(
                    haze = haze,
                    tint = glassTint,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Clear to tinted",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${(glassTint * 100f).toInt()}%",
                            color = TextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Slider(
                        value = glassTint,
                        onValueChange = setGlassTint,
                        valueRange = GlassPreferences.MIN_TINT..GlassPreferences.MAX_TINT,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = Color.White,
                            inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = "Glass tint clear to tinted" }
                            .testTag("profile_glass_slider")
                    )
                }
            }
        }

        // Preferences grouped glass list
        item(key = "profile_preferences_section") {
            Column {
                GlassSectionHeading(title = "Preferences")
                GlassGroupedList(haze = haze, tint = glassTint) {
                    GlassListRow(
                        title = "Free pack alerts",
                        subtitle = "Notify when 4-hour pack or trades arrive",
                        showDividerAbove = false,
                        showChevron = false,
                        onClick = onToggleNotifications,
                        trailingContent = {
                            Switch(
                                checked = notificationsEnabled,
                                onCheckedChange = { onToggleNotifications() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Accent,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = Color.White.copy(alpha = 0.20f)
                                ),
                                modifier = Modifier.testTag("profile_notifications_switch")
                            )
                        }
                    )

                    GlassListRow(
                        title = "Ambience & SFX",
                        subtitle = "Audio feedback in battles and packs",
                        showDividerAbove = true,
                        showChevron = false,
                        onClick = { HexDeckAudioManager.toggleSound() },
                        trailingContent = {
                            Switch(
                                checked = soundEnabled,
                                onCheckedChange = { HexDeckAudioManager.toggleSound() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Accent,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = Color.White.copy(alpha = 0.20f)
                                ),
                                modifier = Modifier.testTag("profile_sound_switch")
                            )
                        }
                    )

                    GlassListRow(
                        title = "How to play guide",
                        trailingText = "Replay",
                        showDividerAbove = true,
                        onClick = onOpenTutorial,
                        modifier = Modifier.testTag("profile_tutorial_row")
                    )

                    GlassListRow(
                        title = "Email me your ideas or feedback!",
                        subtitle = "Hexdeck.admin@gmail.com",
                        trailingText = if (copiedFeedbackEmail) "Copied" else "Email",
                        accentTextColor = if (copiedFeedbackEmail) RingCollectionColor else TextSecondary,
                        showDividerAbove = true,
                        onClick = {
                            val feedbackEmail = "Hexdeck.admin@gmail.com"
                            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse(
                                    "mailto:$feedbackEmail?subject=${Uri.encode("HexDeck Ideas & Feedback")}"
                                )
                            }
                            val launched = runCatching {
                                context.startActivity(emailIntent)
                            }.isSuccess
                            if (!launched) {
                                clipboard.setText(AnnotatedString(feedbackEmail))
                                copiedFeedbackEmail = true
                            }
                        },
                        modifier = Modifier.testTag("profile_feedback_email_row")
                    )

                    GlassListRow(
                        title = "Sign out",
                        trailingText = "",
                        accentTextColor = Accent,
                        showDividerAbove = true,
                        onClick = { activeSheet = ProfileSheet.SIGN_OUT },
                        modifier = Modifier.testTag("profile_sign_out_row")
                    )
                }
            }
        }
    }

    when (activeSheet) {
        ProfileSheet.NONE -> Unit

        ProfileSheet.CHALLENGES -> ChallengesBottomSheet(
            challenges = challenges,
            onClaimChallenge = onClaimChallenge,
            onDismiss = { activeSheet = ProfileSheet.NONE }
        )

        ProfileSheet.ROADMAP -> ProgressionRoadmapSheet(
            snapshot = progression,
            onDismiss = { activeSheet = ProfileSheet.NONE }
        )

        ProfileSheet.TRADE_HISTORY -> {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            val catalogById = remember(catalog) { catalog.associateBy { it.id } }
            ModalBottomSheet(
                onDismissRequest = { activeSheet = ProfileSheet.NONE },
                sheetState = sheetState,
                shape = LiquidSheetDefaults.Shape,
                containerColor = LiquidSheetDefaults.ContainerColor,
                contentColor = Color.White,
                dragHandle = { SheetDragPill() }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Past trades",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (tradeHistory.isEmpty()) {
                        Text(
                            text = "No completed trades yet. Trade duplicate cards with friends in Market.",
                            color = TextSecondary,
                            fontSize = 15.sp
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 360.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            items(tradeHistory, key = { it.id }) { entry ->
                                val offeredName = if (entry.isCardRequest) {
                                    "Card Request"
                                } else {
                                    catalogById[entry.offeredCardId]?.name ?: entry.offeredCardId
                                }
                                val wantedName = entry.wantedCardId?.let { catalogById[it]?.name ?: it }
                                    ?: entry.wantedCoins?.let { "${formatCount(it)} coins" }
                                    ?: "Direct exchange"
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "$offeredName ↔ $wantedName",
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = entry.outcome.lowercase().replaceFirstChar { it.uppercase() },
                                            color = TextSecondary,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                                HorizontalDivider(color = GlassDivider)
                            }
                        }
                    }
                    GlassPrimaryButton(
                        text = "Done",
                        onClick = { activeSheet = ProfileSheet.NONE },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        ProfileSheet.MILESTONES -> {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { activeSheet = ProfileSheet.NONE },
                sheetState = sheetState,
                shape = LiquidSheetDefaults.Shape,
                containerColor = LiquidSheetDefaults.ContainerColor,
                contentColor = Color.White,
                dragHandle = { SheetDragPill() }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Milestones & honors",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        GlassListRow(
                            title = "Collector rank",
                            trailingText = progression.title,
                            showChevron = false,
                            showDividerAbove = false
                        )
                        GlassListRow(
                            title = "Unique cards",
                            trailingText = "$ownedUniqueCount / ${catalog.size}",
                            showChevron = false,
                            showDividerAbove = true
                        )
                        GlassListRow(
                            title = "Battle record",
                            trailingText = "${player.wins}W - ${player.losses}L",
                            showChevron = false,
                            showDividerAbove = true
                        )
                        GlassListRow(
                            title = "Packs ripped",
                            trailingText = formatCount(player.packsOpened),
                            showChevron = false,
                            showDividerAbove = true
                        )
                        GlassListRow(
                            title = "Duplicates burned",
                            trailingText = formatCount(player.cardsBurned),
                            showChevron = false,
                            showDividerAbove = true
                        )
                        GlassListRow(
                            title = "Trades completed",
                            trailingText = formatCount(player.tradesCompleted),
                            showChevron = false,
                            showDividerAbove = true
                        )
                    }
                    GlassPrimaryButton(
                        text = "Done",
                        onClick = { activeSheet = ProfileSheet.NONE },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        ProfileSheet.SIGN_OUT -> {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { activeSheet = ProfileSheet.NONE },
                sheetState = sheetState,
                shape = LiquidSheetDefaults.Shape,
                containerColor = LiquidSheetDefaults.ContainerColor,
                contentColor = Color.White,
                dragHandle = { SheetDragPill() }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp)
                        .padding(bottom = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Sign out?",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Your vault, coins, and level progress for ${player.username.ifBlank { "your account" }} stay safely synced in the cloud.",
                        color = TextSecondary,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )
                    GlassAccentButton(
                        text = "Sign out",
                        onClick = {
                            activeSheet = ProfileSheet.NONE
                            onSignOut()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("confirm_sign_out_button")
                    )
                    GlassPrimaryButton(
                        text = "Cancel",
                        onClick = { activeSheet = ProfileSheet.NONE },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun SheetDragPill() {
    Box(
        modifier = Modifier
            .padding(top = 12.dp, bottom = 8.dp)
            .size(width = 40.dp, height = 5.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.4f))
    )
}
