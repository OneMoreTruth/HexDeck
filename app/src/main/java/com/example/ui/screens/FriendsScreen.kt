package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    modifier: Modifier = Modifier
) {
    var friendCode by remember { mutableStateOf("") }
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Friends", style = androidx.compose.material3.MaterialTheme.typography.displayMedium)
        Text("Only accepted friends can send or receive trades.", style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(color = AshGray))
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(CryptSurface)
                .border(1.dp, CoinGold.copy(alpha = 0.65f), RoundedCornerShape(12.dp)).padding(14.dp)
        ) {
            Text("YOUR FRIEND CODE", color = AshGray, fontSize = 11.sp, letterSpacing = 1.sp)
            Text(
                text = ownFriendCode.ifBlank { "Generating your code..." },
                color = CoinGold,
                fontSize = 22.sp,
                letterSpacing = 1.5.sp
            )
            Text("Share this code so another player can add you.", color = AshGray, fontSize = 12.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = friendCode,
                onValueChange = { friendCode = it.uppercase() },
                label = { Text("Friend code") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonPrimary, unfocusedBorderColor = ZincBorder, focusedTextColor = BoneWhite, unfocusedTextColor = BoneWhite, focusedLabelColor = CrimsonPrimary, unfocusedLabelColor = AshGray, cursorColor = CrimsonPrimary)
            )
            Button(onClick = { onSendRequest(friendCode); friendCode = "" }, enabled = friendCode.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)) { Text("ADD") }
        }
        Text("REQUESTS", style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(color = AshGray, letterSpacing = 1.sp))
        if (requests.isEmpty()) Text("No pending friend requests.", style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(color = AshGray))
        requests.forEach { request ->
            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(CryptSurface).border(1.dp, ZincBorder, RoundedCornerShape(12.dp)).padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.weight(1f)) { Text(request.senderName, color = BoneWhite); Text(request.senderCode, color = CoinGold, fontSize = 12.sp) }
                Button(onClick = { onRespond(request.id, true) }, colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)) { Text("ACCEPT", fontSize = 10.sp) }
                OutlinedButton(onClick = { onRespond(request.id, false) }) { Text("DECLINE", fontSize = 10.sp) }
            }
        }
        Text("YOUR FRIENDS", style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(color = AshGray, letterSpacing = 1.sp))
        if (friends.none { it.status == "ACTIVE" }) Text("No accepted friends yet.", style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(color = AshGray))
        friends.filter { it.status == "ACTIVE" }.forEach { friend ->
            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(CryptSurface).border(1.dp, ZincBorder, RoundedCornerShape(12.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) { Text(friend.name, color = BoneWhite); Text(friend.friendCode, color = CoinGold, fontSize = 12.sp) }
                OutlinedButton(onClick = { onBlock(friend.id) }) { Text("BLOCK", color = WarningAmber, fontSize = 10.sp) }
            }
        }
    }
}
