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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.AppConfig
import com.example.model.FriendProfile
import com.example.model.FriendRequest
import com.example.model.formatCount
import com.example.ui.components.FitButtonText
import com.example.ui.theme.AshGray
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CryptSurface
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.ZincBorder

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
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Friends", style = MaterialTheme.typography.displayMedium)
                Text(
                    "Only accepted friends can send or receive card trades.",
                    style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
                )
            }
        }

        // Unique Friend Code card with Copy button
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CryptSurface)
                    .border(1.dp, CoinGold.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "YOUR UNIQUE FRIEND CODE",
                        style = MaterialTheme.typography.labelSmall.copy(color = AshGray, letterSpacing = 1.sp)
                    )
                    Text(
                        text = ownFriendCode.ifBlank { "Generating code..." },
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = CoinGold,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                    )
                    Text(
                        if (copiedBanner) "Copied to clipboard!" else "Share this code so friends can add you.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (copiedBanner) SuccessEmerald else AshGray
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
                        tint = if (copiedBanner) SuccessEmerald else CoinGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // 5-Friend Milestone Reward card (+1,000 Coins)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF2B2112), CryptSurface)
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = if (canClaimMilestone) CoinGold else CoinGold.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(14.dp)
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
                            tint = if (friendMilestoneClaimed) SuccessEmerald else CoinGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                "Friend Milestone Reward",
                                style = MaterialTheme.typography.titleMedium.copy(color = BoneWhite, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                "Add $target friends to earn ${formatCount(rewardCoins)} Coins",
                                style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
                            )
                        }
                    }
                    Text(
                        "${activeFriends.size.coerceAtMost(target)} / $target",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = if (friendMilestoneClaimed) SuccessEmerald else CoinGold,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (friendMilestoneClaimed) SuccessEmerald else CoinGold,
                    trackColor = Obsidian
                )

                when {
                    friendMilestoneClaimed -> {
                        Text(
                            "Reward claimed: +${formatCount(rewardCoins)} Coins added to your account.",
                            style = MaterialTheme.typography.bodySmall.copy(color = SuccessEmerald, fontWeight = FontWeight.SemiBold)
                        )
                    }
                    canClaimMilestone -> {
                        Button(
                            onClick = onClaimMilestone,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("claim_friend_milestone_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CoinGold, contentColor = Obsidian)
                        ) {
                            FitButtonText(
                                text = "CLAIM +${formatCount(rewardCoins)} COINS",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = Obsidian,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                    else -> {
                        val left = (target - activeFriends.size).coerceAtLeast(1)
                        Text(
                            "Add $left more friend${if (left == 1) "" else "s"} to unlock +${formatCount(rewardCoins)} Coins.",
                            style = MaterialTheme.typography.bodySmall.copy(color = CoinGold)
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
                    modifier = Modifier
                        .weight(1f)
                        .testTag("friend_code_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonPrimary,
                        unfocusedBorderColor = ZincBorder,
                        focusedTextColor = BoneWhite,
                        unfocusedTextColor = BoneWhite,
                        focusedLabelColor = CrimsonPrimary,
                        unfocusedLabelColor = AshGray,
                        cursorColor = CrimsonPrimary
                    )
                )
                Button(
                    onClick = {
                        onSendRequest(friendCode.trim())
                        friendCode = ""
                    },
                    enabled = friendCode.isNotBlank(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("add_friend_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) {
                    FitButtonText(
                        text = "ADD",
                        style = MaterialTheme.typography.labelLarge.copy(color = BoneWhite)
                    )
                }
            }
        }

        // Pending Requests
        item {
            Text(
                "REQUESTS (${requests.size})",
                style = MaterialTheme.typography.labelSmall.copy(color = AshGray, letterSpacing = 1.sp)
            )
        }

        if (requests.isEmpty()) {
            item {
                Text(
                    "No pending friend requests.",
                    style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
                )
            }
        } else {
            items(requests, key = { it.id }) { request ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CryptSurface)
                        .border(1.dp, ZincBorder, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            request.senderName,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite)
                        )
                        Text(
                            request.senderCode,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall.copy(color = CoinGold)
                        )
                    }
                    Button(
                        onClick = { onRespond(request.id, true) },
                        modifier = Modifier.height(48.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                    ) {
                        FitButtonText(
                            text = "ACCEPT",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = BoneWhite),
                            minFontSize = 8.5.sp
                        )
                    }
                    OutlinedButton(
                        onClick = { onRespond(request.id, false) },
                        modifier = Modifier.height(48.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                    ) {
                        FitButtonText(
                            text = "DECLINE",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = BoneWhite),
                            minFontSize = 8.5.sp
                        )
                    }
                }
            }
        }

        // Accepted Friends
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "YOUR FRIENDS (${activeFriends.size})",
                style = MaterialTheme.typography.labelSmall.copy(color = AshGray, letterSpacing = 1.sp)
            )
        }

        if (activeFriends.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CryptSurface)
                        .border(1.dp, ZincBorder, RoundedCornerShape(12.dp))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.People, contentDescription = null, tint = AshGray, modifier = Modifier.size(30.dp))
                    Text(
                        "No accepted friends yet",
                        style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite)
                    )
                    Text(
                        "Share your code above or enter a friend's code to unlock trading and earn ${formatCount(rewardCoins)} bonus Coins at $target friends.",
                        style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
                    )
                }
            }
        } else {
            items(activeFriends, key = { it.id }) { friend ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CryptSurface)
                        .border(1.dp, ZincBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            friend.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite)
                        )
                        Text(
                            friend.friendCode,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall.copy(color = CoinGold)
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenTradeTab,
                        modifier = Modifier.height(48.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp), tint = CoinGold)
                        Spacer(modifier = Modifier.width(4.dp))
                        FitButtonText(
                            text = "TRADE",
                            style = MaterialTheme.typography.labelLarge.copy(color = CoinGold, fontSize = 10.5.sp),
                            minFontSize = 8.5.sp
                        )
                    }
                    OutlinedButton(
                        onClick = { onBlock(friend.id) },
                        modifier = Modifier.height(48.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                    ) {
                        FitButtonText(
                            text = "BLOCK",
                            style = MaterialTheme.typography.labelLarge.copy(color = WarningAmber, fontSize = 10.5.sp),
                            minFontSize = 8.5.sp
                        )
                    }
                }
            }
        }
    }
}
