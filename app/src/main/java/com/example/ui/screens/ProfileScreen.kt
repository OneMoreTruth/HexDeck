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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.HexDeckAudioManager
import com.example.config.AppConfig
import com.example.model.FriendProfile
import com.example.model.FriendRequest
import com.example.model.HorrorCard
import com.example.model.PlayerProfile
import com.example.model.Rarity
import com.example.model.TradeHistoryEntry
import com.example.model.formatCount
import com.example.ui.components.CollectionProgress
import com.example.ui.components.HexDeckTokens
import com.example.ui.components.PlayerProfileHeader
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AgedBrass
import com.example.ui.theme.AntiqueBronze
import com.example.ui.theme.DeepBurgundy
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class ProfileSubView { OVERVIEW, FRIENDS, SETTINGS }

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
    onOpenTradeTab: () -> Unit,
    onOpenTutorial: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var subView by remember { mutableStateOf(ProfileSubView.OVERVIEW) }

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
                    modifier = Modifier.weight(1f)
                )
            }
        }
        ProfileSubView.SETTINGS -> {
            SettingsSubView(
                player = player,
                notificationsEnabled = notificationsEnabled,
                onToggleNotifications = onToggleNotifications,
                onOpenTutorial = onOpenTutorial,
                onSignOut = onSignOut,
                onBack = { subView = ProfileSubView.OVERVIEW },
                modifier = modifier
            )
        }
        ProfileSubView.OVERVIEW -> {
            val ownedUnique = remember(collection, catalog) {
                catalog.count { (collection[it.id] ?: 0) > 0 }
            }
            val totalMatches = player.wins + player.losses
            val winRate = if (totalMatches > 0) ((player.wins * 100f) / totalMatches).toInt() else 0
            val activeFriends = remember(friends) { friends.count { it.status == "ACTIVE" } }
            val catalogById = remember(catalog) { catalog.associateBy { it.id } }

            // Real achievements derived strictly from tracked profile & collection data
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

            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .testTag("profile_screen"),
                contentPadding = PaddingValues(
                    start = HexDeckTokens.ScreenHorizontalPadding,
                    end = HexDeckTokens.ScreenHorizontalPadding,
                    top = 14.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(HexDeckTokens.SectionSpacing)
            ) {
                item {
                    PlayerProfileHeader(
                        username = player.username,
                        email = player.email,
                        friendCode = player.friendCode,
                        onSettingsClick = { subView = ProfileSubView.SETTINGS }
                    )
                }

                // Collection & Battle Statistics
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(HexDeckTokens.LargeCardCorner))
                            .background(HexSurface)
                            .border(1.dp, HexBorder, RoundedCornerShape(HexDeckTokens.LargeCardCorner))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SectionHeader(title = "Collector Stats")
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

                // Friends & 5-Friend Milestone Entry Card
                item {
                    val canClaimMilestone = activeFriends >= AppConfig.FRIEND_MILESTONE_TARGET && !player.friendMilestoneClaimed
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(HexDeckTokens.LargeCardCorner))
                            .background(HexSurface)
                            .border(
                                1.dp,
                                if (canClaimMilestone || friendRequests.isNotEmpty()) AgedBrass.copy(alpha = 0.6f) else HexBorder,
                                RoundedCornerShape(HexDeckTokens.LargeCardCorner)
                            )
                            .clickable { subView = ProfileSubView.FRIENDS }
                            .padding(16.dp)
                            .testTag("profile_open_friends_card"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(AgedBrass.copy(alpha = 0.14f))
                                        .border(0.75.dp, AgedBrass.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.People, contentDescription = null, tint = AgedBrass, modifier = Modifier.size(20.dp))
                                }
                                Column {
                                    Text(
                                        text = "Friends & Trades",
                                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                                    )
                                    Text(
                                        text = "$activeFriends active · ${activeFriends.coerceAtMost(AppConfig.FRIEND_MILESTONE_TARGET)}/${AppConfig.FRIEND_MILESTONE_TARGET} milestone",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                    )
                                }
                            }
                            when {
                                friendRequests.isNotEmpty() -> StatusPill("${friendRequests.size} Pending", AgedBrass)
                                canClaimMilestone -> StatusPill("Claim +1,000", SuccessEmerald)
                                else -> StatusPill("Open", MutedParchment)
                            }
                        }
                        if (canClaimMilestone) {
                            PrimaryActionButton(
                                text = "CLAIM +${formatCount(AppConfig.FRIEND_MILESTONE_REWARD_COINS)} COINS",
                                onClick = onClaimFriendMilestone,
                                icon = Icons.Default.CardGiftcard,
                                containerColor = AntiqueBronze,
                                contentColor = HexBackground,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Derived Milestones / Achievements
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = "Milestones")
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(HexDeckTokens.LargeCardCorner))
                                .background(HexSurface)
                                .border(1.dp, HexBorder, RoundedCornerShape(HexDeckTokens.LargeCardCorner))
                        ) {
                            achievements.forEachIndexed { idx, ach ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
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
                                if (idx < achievements.lastIndex) {
                                    HorizontalDivider(color = HexBorder, modifier = Modifier.padding(horizontal = 14.dp))
                                }
                            }
                        }
                    }
                }

                // Recent Trade Activity
                item {
                    SectionHeader(
                        title = "Recent Activity",
                        subtitle = if (tradeHistory.isEmpty()) "Completed and cancelled friend trades appear here" else "${tradeHistory.size} trade record${if (tradeHistory.size == 1) "" else "s"}",
                        actionLabel = "Trade Board",
                        onAction = onOpenTradeTab
                    )
                }

                if (tradeHistory.isEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(HexDeckTokens.CardCorner))
                                .background(HexSurface)
                                .border(1.dp, HexBorder, RoundedCornerShape(HexDeckTokens.CardCorner))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
                            Text(
                                text = "No trade activity yet. Add friends to begin exchanging cards.",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }
                    }
                } else {
                    items(tradeHistory.take(8), key = { it.id }) { entry ->
                        val wantedName = entry.wantedCardId?.let { catalogById[it]?.name ?: it }
                        val cardName = if (entry.isCardRequest) {
                            "Card Request"
                        } else {
                            catalogById[entry.offeredCardId]?.name ?: entry.offeredCardId
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(HexDeckTokens.CardCorner))
                                .background(HexSurface)
                                .border(1.dp, HexBorder, RoundedCornerShape(HexDeckTokens.CardCorner))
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
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(HexBackground)
            .border(1.dp, HexBorder, RoundedCornerShape(12.dp))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = AgedBrass, modifier = Modifier.size(16.dp))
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
            style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
        )
    }
    HorizontalDivider(color = HexBorder, thickness = 0.75.dp)
}

@Composable
private fun SettingsSubView(
    player: PlayerProfile,
    notificationsEnabled: Boolean,
    onToggleNotifications: () -> Unit,
    onOpenTutorial: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val soundEnabled by HexDeckAudioManager.isSoundEnabled.collectAsState()
    var showSignOutConfirm by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize().testTag("settings_screen")) {
        SubViewHeader(title = "Settings", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(title = "Preferences")
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(HexDeckTokens.LargeCardCorner))
                        .background(HexSurface)
                        .border(1.dp, HexBorder, RoundedCornerShape(HexDeckTokens.LargeCardCorner))
                ) {
                    SettingsToggleRow(
                        icon = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        title = "Ambience & SFX",
                        subtitle = "Atmospheric audio and pack-opening cues",
                        checked = soundEnabled,
                        onCheckedChange = { HexDeckAudioManager.setSoundEnabled(it) },
                        testTag = "settings_sound_switch"
                    )
                    HorizontalDivider(color = HexBorder, modifier = Modifier.padding(horizontal = 14.dp))
                    SettingsToggleRow(
                        icon = if (notificationsEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                        title = "Free Pack Alerts",
                        subtitle = "Notify when the 4-hour free pack is ready",
                        checked = notificationsEnabled,
                        onCheckedChange = { onToggleNotifications() },
                        testTag = "settings_notifications_switch"
                    )
                }
            }

            item {
                SectionHeader(title = "Support & Account")
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(HexDeckTokens.LargeCardCorner))
                        .background(HexSurface)
                        .border(1.dp, HexBorder, RoundedCornerShape(HexDeckTokens.LargeCardCorner))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenTutorial)
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                            .testTag("settings_replay_tutorial"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = null, tint = AgedBrass, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("How to Play Tutorial", style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary))
                            Text("Revisit the HEXDECK collector guide", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                        }
                    }
                    HorizontalDivider(color = HexBorder, modifier = Modifier.padding(horizontal = 14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showSignOutConfirm = true }
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                            .testTag("settings_sign_out_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sign Out", style = MaterialTheme.typography.titleSmall.copy(color = StatusDanger))
                            Text(player.email.ifBlank { player.username }, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                        }
                    }
                }
            }

            item {
                Text(
                    text = "HEXDECK Archive · Authenticated via Firebase",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            containerColor = HexSurface,
            title = { Text("Sign Out?", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Text(
                    "You will need to sign back in to access your collection, trades, and multiplayer battles.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutConfirm = false
                        onSignOut()
                    }
                ) {
                    Text("SIGN OUT", color = StatusDanger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) {
                    Text("CANCEL", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (checked) AgedBrass else TextMuted, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary))
            Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextPrimary,
                checkedTrackColor = DeepBurgundy,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = HexBackground
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
