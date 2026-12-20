package com.example.ui.screens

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.FriendChatMessage
import com.example.model.FriendProfile
import com.example.model.FriendRequest
import com.example.ui.theme.AshGray
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CryptSurface
import com.example.ui.theme.Obsidian
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.ZincBorder

@Composable
fun FriendsScreen(
    ownFriendCode: String,
    friends: List<FriendProfile>,
    requests: List<FriendRequest>,
    onSendRequest: (String) -> Unit,
    onRespond: (String, Boolean) -> Unit,
    onBlock: (String) -> Unit,
    modifier: Modifier = Modifier,
    activeChatFriend: FriendProfile? = null,
    friendMessages: List<FriendChatMessage> = emptyList(),
    onOpenChat: (FriendProfile) -> Unit = {},
    onCloseChat: () -> Unit = {},
    onSendMessage: (String) -> Unit = {},
    onTradeWithFriend: (FriendProfile) -> Unit = {},
    onCopyFriendCode: () -> Unit = {}
) {
    var friendCode by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current
    val activeFriends = remember(friends) { friends.filter { it.status == "ACTIVE" } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Friends", style = MaterialTheme.typography.displayMedium)
        Text(
            "Add friends by code to chat, duel, and send direct card trades.",
            style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CryptSurface)
                .border(1.dp, CoinGold.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("YOUR FRIEND CODE", color = AshGray, fontSize = 11.sp, letterSpacing = 1.sp)
                Text(
                    text = ownFriendCode.ifBlank { "Generating your code..." },
                    color = CoinGold,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text("Share this code so another player can add you.", color = AshGray, fontSize = 12.sp)
            }
            if (ownFriendCode.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(ownFriendCode))
                        onCopyFriendCode()
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy friend code",
                        tint = CoinGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("COPY", color = CoinGold, fontSize = 11.sp)
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = friendCode,
                onValueChange = { friendCode = it.uppercase() },
                label = { Text("Friend code (e.g. CRYPT-1234)") },
                singleLine = true,
                modifier = Modifier.weight(1f),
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
                    onSendRequest(friendCode)
                    friendCode = ""
                },
                enabled = friendCode.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) {
                Text("ADD")
            }
        }

        Text(
            "REQUESTS (${requests.size})",
            style = MaterialTheme.typography.labelSmall.copy(color = AshGray, letterSpacing = 1.sp)
        )
        if (requests.isEmpty()) {
            Text(
                "No pending friend requests.",
                style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
            )
        }
        requests.forEach { request ->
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
                    Text(request.senderName, color = BoneWhite, fontWeight = FontWeight.SemiBold)
                    Text(request.senderCode, color = CoinGold, fontSize = 12.sp)
                }
                Button(
                    onClick = { onRespond(request.id, true) },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("ACCEPT", fontSize = 10.sp)
                }
                OutlinedButton(
                    onClick = { onRespond(request.id, false) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("DECLINE", fontSize = 10.sp)
                }
            }
        }

        Text(
            "YOUR FRIENDS (${activeFriends.size})",
            style = MaterialTheme.typography.labelSmall.copy(color = AshGray, letterSpacing = 1.sp)
        )
        if (activeFriends.isEmpty()) {
            Text(
                "No accepted friends yet.",
                style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
            )
        }
        activeFriends.forEach { friend ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CryptSurface)
                    .border(1.dp, ZincBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(friend.name, color = BoneWhite, fontWeight = FontWeight.SemiBold)
                        Text(friend.friendCode, color = CoinGold, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { onBlock(friend.id) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("BLOCK", color = WarningAmber, fontSize = 10.sp)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onOpenChat(friend) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = "Chat",
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("CHAT", fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = { onTradeWithFriend(friend) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Trade",
                            tint = CoinGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("TRADE", color = CoinGold, fontSize = 11.sp)
                    }
                }
            }
        }
    }

    if (activeChatFriend != null) {
        FriendChatDialog(
            friend = activeChatFriend,
            messages = friendMessages,
            onSendMessage = onSendMessage,
            onDismiss = onCloseChat
        )
    }
}

@Composable
private fun FriendChatDialog(
    friend: FriendProfile,
    messages: List<FriendChatMessage>,
    onSendMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(min = 360.dp, max = 560.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Obsidian)
                .border(1.dp, ZincBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(friend.name, style = MaterialTheme.typography.titleMedium.copy(color = BoneWhite))
                    Text(friend.friendCode, color = CoinGold, fontSize = 11.sp)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close chat", tint = AshGray)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CryptSurface)
                    .border(1.dp, ZincBorder, RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                if (messages.isEmpty()) {
                    Text(
                        "No messages yet. Say hello to ${friend.name}!",
                        color = AshGray,
                        fontSize = 13.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (msg.isMine) Arrangement.End else Arrangement.Start
                            ) {
                                Column(
                                    modifier = Modifier
                                        .widthIn(max = 260.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (msg.isMine) CrimsonPrimary.copy(alpha = 0.85f) else Color(0xFF27272A))
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    if (!msg.isMine) {
                                        Text(
                                            msg.senderName,
                                            color = CoinGold,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                    }
                                    Text(msg.text, color = BoneWhite, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 500) draft = it },
                    placeholder = { Text("Message ${friend.name}...", color = AshGray, fontSize = 13.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonPrimary,
                        unfocusedBorderColor = ZincBorder,
                        focusedTextColor = BoneWhite,
                        unfocusedTextColor = BoneWhite,
                        cursorColor = CrimsonPrimary
                    )
                )
                IconButton(
                    onClick = {
                        val toSend = draft.trim()
                        if (toSend.isNotEmpty()) {
                            onSendMessage(toSend)
                            draft = ""
                        }
                    },
                    enabled = draft.isNotBlank()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send message",
                        tint = if (draft.isNotBlank()) CrimsonPrimary else AshGray
                    )
                }
            }
        }
    }
}
