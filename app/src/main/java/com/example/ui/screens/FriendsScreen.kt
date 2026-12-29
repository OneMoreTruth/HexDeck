package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.AppConfig
import com.example.model.FriendProfile
import com.example.model.FriendRequest
import com.example.model.formatCount
import com.example.ui.components.HexDeckTokens
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.BurgundyContainer
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexSurface
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@Composable
fun FriendsScreen(
    ownFriendCode: String,
    friendMilestoneClaimed: Boolean,
    friends: List<FriendProfile>,
    requests: List<FriendRequest>,
    onSendRequest: (String) -> Unit,
    onRespond: (String, Boolean) -> Unit,
    onBlock: (String) -> Unit,
    onClaimMilestone: () -> Unit,
    onOpenTradeTab: () -> Unit,
    onViewFriendBinder: (FriendProfile) -> Unit = {},
    onGiftFriend: (FriendProfile) -> Unit = {},
    contentBottomPadding: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    var friendCode by remember { mutableStateOf("") }
    var copiedBanner by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current

    val activeFriends = remember(friends) { friends.filter { it.status == "ACTIVE" } }
    val target = AppConfig.FRIEND_MILESTONE_TARGET
    val rewardCoins = AppConfig.FRIEND_MILESTONE_REWARD_COINS
    val progress = (activeFriends.size.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    val canClaimMilestone = activeFriends.size >= target && !friendMilestoneClaimed

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("friends_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 14.dp,
            bottom = 14.dp + contentBottomPadding
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Inner Circle",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = PirataOneFontFamily,
                        color = TextPrimary,
                        fontSize = 26.sp
                    )
                )
                Text(
                    "Accepted friends can view each other's Vault & Wishlist and send card trades.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }
        }

        // Unique Friend Code panel (16dp panel)
        item {
            val panelShape = RoundedCornerShape(HexDeckTokens.PanelCorner)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(panelShape)
                    .background(HexSurface)
                    .border(1.dp, TarnishedGold.copy(alpha = 0.6f), panelShape)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "YOUR UNIQUE FRIEND CODE",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, letterSpacing = 1.sp)
                    )
                    Text(
                        text = ownFriendCode.ifBlank { "Generating code..." },
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = PirataOneFontFamily,
                            color = TarnishedGold,
                            letterSpacing = 1.5.sp
                        )
                    )
                    Text(
                        if (copiedBanner) "Copied to clipboard!" else "Share this code so friends can add you.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (copiedBanner) SuccessEmerald else TextSecondary
                        )
                    )
                }
                IconButton(
                    onClick = {
                        if (ownFriendCode.isNotBlank()) {
                            clipboard.setText(AnnotatedString(ownFriendCode))
                            copiedBanner = true
                        }
                    },
                    enabled = ownFriendCode.isNotBlank(),
                    modifier = Modifier.testTag("copy_friend_code_button")
                ) {
                    Icon(
                        imageVector = if (copiedBanner) Icons.Default.CheckCircle else Icons.Default.ContentCopy,
                        contentDescription = "Copy friend code",
                        tint = if (copiedBanner) SuccessEmerald else TarnishedGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // 5-Friend Milestone Reward panel
        item {
            val panelShape = RoundedCornerShape(HexDeckTokens.PanelCorner)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(panelShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(BurgundyContainer.copy(alpha = 0.55f), HexSurface)
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = if (canClaimMilestone) TarnishedGold else AntiqueBorder.copy(alpha = 0.6f),
                        shape = panelShape
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = if (friendMilestoneClaimed) Icons.Default.CheckCircle else Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = if (friendMilestoneClaimed) SuccessEmerald else TarnishedGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                "Friend Milestone Reward",
                                style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                "Add $target friends to earn ${formatCount(rewardCoins)} Coins",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }
                    }
                    Text(
                        "${activeFriends.size.coerceAtMost(target)} / $target",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = if (friendMilestoneClaimed) SuccessEmerald else TarnishedGold,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (friendMilestoneClaimed) SuccessEmerald else TarnishedGold,
                    trackColor = HexBackground
                )

                when {
                    friendMilestoneClaimed -> {
                        Text(
                            "Reward claimed: +${formatCount(rewardCoins)} Coins added to your account.",
                            style = MaterialTheme.typography.bodySmall.copy(color = SuccessEmerald, fontWeight = FontWeight.SemiBold)
                        )
                    }
                    canClaimMilestone -> {
                        PrimaryActionButton(
                            text = "CLAIM +${formatCount(rewardCoins)} COINS",
                            onClick = onClaimMilestone,
                            containerColor = TarnishedGold,
                            contentColor = HexBackground,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("claim_friend_milestone_button")
                        )
                    }
                    else -> {
                        val left = (target - activeFriends.size).coerceAtLeast(1)
                        Text(
                            "Add $left more friend${if (left == 1) "" else "s"} to unlock +${formatCount(rewardCoins)} Coins.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TarnishedGold)
                        )
                    }
                }
            }
        }

        // Add Friend by Code
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = friendCode,
                    onValueChange = { friendCode = it.uppercase() },
                    label = { Text("Enter friend code") },
                    placeholder = { Text("CRYPT-XXXXXX") },
                    singleLine = true,
                    shape = RoundedCornerShape(HexDeckTokens.TileCorner),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("friend_code_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrightCrimson,
                        unfocusedBorderColor = HexBorder,
                        focusedContainerColor = HexSurface,
                        unfocusedContainerColor = HexSurface,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = BrightCrimson,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = BrightCrimson
                    )
                )
                PrimaryActionButton(
                    text = "ADD",
                    onClick = {
                        onSendRequest(friendCode.trim())
                        friendCode = ""
                    },
                    enabled = friendCode.isNotBlank(),
                    containerColor = BloodRed,
                    height = 54.dp,
                    modifier = Modifier.testTag("add_friend_button")
                )
            }
        }

        // Pending Requests
        item {
            Text(
                "REQUESTS (${requests.size})",
                style = MaterialTheme.typography.labelSmall.copy(color = TarnishedGold, letterSpacing = 1.2.sp)
            )
        }

        if (requests.isEmpty()) {
            item {
                Text(
                    "No pending friend requests.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }
        } else {
            items(requests, key = { it.id }) { request ->
                val rowShape = RoundedCornerShape(HexDeckTokens.TileCorner)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(rowShape)
                        .background(HexSurface)
                        .border(1.dp, HexBorder, rowShape)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            request.senderName,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
                        )
                        Text(
                            request.senderCode,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall.copy(color = TarnishedGold)
                        )
                    }
                    PrimaryActionButton(
                        text = "ACCEPT",
                        onClick = { onRespond(request.id, true) },
                        containerColor = BloodRed,
                        height = 48.dp
                    )
                    SecondaryActionButton(
                        text = "DECLINE",
                        onClick = { onRespond(request.id, false) },
                        height = 48.dp
                    )
                }
            }
        }

        // Accepted Friends
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "YOUR FRIENDS (${activeFriends.size})",
                style = MaterialTheme.typography.labelSmall.copy(color = TarnishedGold, letterSpacing = 1.2.sp)
            )
        }

        if (activeFriends.isEmpty()) {
            item {
                val emptyShape = RoundedCornerShape(HexDeckTokens.TileCorner)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(emptyShape)
                        .background(HexSurface)
                        .border(1.dp, HexBorder, emptyShape)
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.People, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(30.dp))
                    Text(
                        "No accepted friends yet",
                        style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
                    )
                    Text(
                        "Share your code above or enter a friend's code to unlock trading and earn ${formatCount(rewardCoins)} bonus Coins at $target friends.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
            }
        } else {
            items(activeFriends, key = { it.id }) { friend ->
                val rowShape = RoundedCornerShape(HexDeckTokens.TileCorner)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(rowShape)
                        .background(HexSurface)
                        .border(1.dp, HexBorder, rowShape)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                friend.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
                            )
                            Text(
                                friend.friendCode,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodySmall.copy(color = TarnishedGold)
                            )
                        }
                        SecondaryActionButton(
                            text = "BLOCK",
                            borderColor = WarningAmber.copy(alpha = 0.5f),
                            contentColor = WarningAmber,
                            onClick = { onBlock(friend.id) },
                            height = 48.dp
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PrimaryActionButton(
                            text = "BINDER",
                            icon = Icons.Default.Style,
                            containerColor = BloodRed,
                            onClick = { onViewFriendBinder(friend) },
                            height = 48.dp,
                            modifier = Modifier
                                .weight(1.1f)
                                .testTag("friend_view_binder_${friend.id}")
                        )
                        SecondaryActionButton(
                            text = "GIFT",
                            icon = Icons.Default.CardGiftcard,
                            borderColor = SuccessEmerald.copy(alpha = 0.65f),
                            contentColor = SuccessEmerald,
                            onClick = { onGiftFriend(friend) },
                            height = 48.dp,
                            modifier = Modifier
                                .weight(0.95f)
                                .testTag("friend_gift_${friend.id}")
                        )
                        SecondaryActionButton(
                            text = "TRADE",
                            icon = Icons.Default.SwapHoriz,
                            borderColor = TarnishedGold.copy(alpha = 0.6f),
                            contentColor = TarnishedGold,
                            onClick = onOpenTradeTab,
                            height = 48.dp,
                            modifier = Modifier.weight(0.95f)
                        )
                    }
                }
            }
        }
    }
}
