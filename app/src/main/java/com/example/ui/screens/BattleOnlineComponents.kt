package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.AppConfig
import com.example.model.BattleMatch
import com.example.model.BattleMode
import com.example.model.BotDifficulty
import com.example.model.HorrorCard
import com.example.ui.components.FitButtonText
import com.example.ui.components.HorrorCardView
import com.example.ui.theme.AshGray
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CryptSurface
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.ZincBorder

@Composable
fun BattleModeSelector(
    selectedMode: BattleMode,
    onSelectMode: (BattleMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Obsidian)
            .border(1.dp, ZincBorder, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        BattleMode.entries.forEach { mode ->
            val selected = mode == selectedMode
            val icon = when (mode) {
                BattleMode.BOT -> Icons.Default.SmartToy
                BattleMode.STRANGER -> Icons.Default.Public
                BattleMode.FRIEND -> Icons.Default.Groups
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) CrimsonPrimary else Color.Transparent)
                    .clickable { onSelectMode(mode) }
                    .padding(horizontal = 6.dp)
                    .testTag("battle_mode_${mode.name.lowercase()}"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = mode.label,
                    tint = if (selected) BoneWhite else AshGray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                FitButtonText(
                    text = mode.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (selected) BoneWhite else AshGray,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp
                    ),
                    minFontSize = 7.5.sp
                )
            }
        }
    }
}

@Composable
fun BotModePanel(
    selectedDifficulty: BotDifficulty,
    deckReady: Boolean,
    missingCount: Int,
    onSelectDifficulty: (BotDifficulty) -> Unit,
    onStartBattle: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BotDifficulty.entries.forEach { diff ->
                val selected = diff == selectedDifficulty
                val accent = when (diff) {
                    BotDifficulty.NOVICE -> SuccessEmerald
                    BotDifficulty.HUNTER -> CoinGold
                    BotDifficulty.NIGHTMARE -> CrimsonPrimary
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) accent.copy(alpha = 0.16f) else Obsidian)
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) accent else ZincBorder,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectDifficulty(diff) }
                        .padding(horizontal = 6.dp, vertical = 8.dp)
                        .testTag("bot_diff_${diff.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FitButtonText(
                        text = diff.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (selected) accent else BoneWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        minFontSize = 7.5.sp
                    )
                    Text(
                        text = "+${diff.winCoins}c",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = AshGray,
                            fontSize = 9.sp
                        )
                    )
                }
            }
        }
        Button(
            onClick = onStartBattle,
            enabled = deckReady,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("start_battle_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CrimsonPrimary,
                disabledContainerColor = Color(0xFF27272A)
            )
        ) {
            FitButtonText(
                text = if (deckReady) "CLASH VS ${selectedDifficulty.label.uppercase()} BOT"
                else "SELECT $missingCount MORE CARD${if (missingCount == 1) "" else "S"}",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
fun StrangerModePanel(
    waitingPublicMatches: List<BattleMatch>,
    deckReady: Boolean,
    missingCount: Int,
    onQuickMatch: () -> Unit,
    onJoinMatch: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = onQuickMatch,
            enabled = deckReady,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("quick_match_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CrimsonPrimary,
                disabledContainerColor = Color(0xFF27272A)
            )
        ) {
            Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            FitButtonText(
                text = if (deckReady) "FIND ONLINE MATCH (+${AppConfig.BATTLE_PVP_WIN_COINS}c)"
                else "SELECT $missingCount MORE CARD${if (missingCount == 1) "" else "S"}",
                style = MaterialTheme.typography.labelLarge
            )
        }
        if (waitingPublicMatches.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Obsidian.copy(alpha = 0.7f))
                    .border(1.dp, ZincBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "No open public duels yet. Tap Find Online Match to wait for the next challenger.",
                    style = MaterialTheme.typography.bodySmall.copy(color = AshGray, fontSize = 11.sp),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Text(
                text = "OPEN CHALLENGERS (${waitingPublicMatches.size})",
                style = MaterialTheme.typography.labelSmall.copy(color = SuccessEmerald, fontSize = 10.sp, letterSpacing = 1.sp)
            )
            waitingPublicMatches.take(3).forEach { match ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Obsidian)
                        .border(1.dp, SuccessEmerald.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(match.hostName, style = MaterialTheme.typography.titleSmall.copy(color = BoneWhite), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${match.roomCode} · 3-Card Duel", style = MaterialTheme.typography.bodySmall.copy(color = AshGray, fontSize = 10.sp))
                    }
                    Button(
                        onClick = { onJoinMatch(match.id) },
                        enabled = deckReady,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald, contentColor = Obsidian),
                        modifier = Modifier.height(48.dp).testTag("join_lobby_${match.id}")
                    ) {
                        FitButtonText(
                            text = "DUEL",
                            style = MaterialTheme.typography.labelSmall.copy(color = Obsidian, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FriendModePanel(
    deckReady: Boolean,
    missingCount: Int,
    onCreatePrivateDuel: () -> Unit,
    onJoinByCode: (String) -> Unit
) {
    var roomCodeInput by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = onCreatePrivateDuel,
            enabled = deckReady,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("create_friend_duel_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CrimsonPrimary,
                disabledContainerColor = Color(0xFF27272A)
            )
        ) {
            Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            FitButtonText(
                text = if (deckReady) "CREATE PRIVATE ROOM (+${AppConfig.BATTLE_PVP_WIN_COINS}c)"
                else "SELECT $missingCount MORE CARD${if (missingCount == 1) "" else "S"}",
                style = MaterialTheme.typography.labelLarge
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = roomCodeInput,
                onValueChange = { roomCodeInput = it.uppercase().take(10) },
                placeholder = { Text("Room Code", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp), tint = AshGray) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CrimsonPrimary,
                    unfocusedBorderColor = ZincBorder,
                    focusedTextColor = BoneWhite,
                    unfocusedTextColor = BoneWhite
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("friend_room_code_input")
            )
            OutlinedButton(
                onClick = { onJoinByCode(roomCodeInput) },
                enabled = deckReady && roomCodeInput.trim().length >= 4,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(52.dp).testTag("join_friend_duel_button")
            ) {
                FitButtonText(
                    text = "JOIN",
                    style = MaterialTheme.typography.labelLarge.copy(color = if (deckReady && roomCodeInput.trim().length >= 4) BoneWhite else AshGray)
                )
            }
        }
    }
}

@Composable
fun WaitingOpponentStage(
    match: BattleMatch,
    catalog: List<HorrorCard>,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    val pulse by rememberInfiniteTransition(label = "waiting_pulse").animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "waiting_alpha"
    )
    val byId = remember(catalog) { catalog.associateBy { it.id } }
    val myCards = remember(match.hostDeck, byId) { match.hostDeck.mapNotNull { byId[it] } }
    val isFriendRoom = match.mode == "FRIEND"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .alpha(pulse)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(CrimsonPrimary.copy(alpha = 0.35f), Color.Transparent)))
                .border(1.5.dp, CrimsonPrimary.copy(alpha = 0.8f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isFriendRoom) Icons.Default.Groups else Icons.Default.Radar,
                contentDescription = "Waiting for opponent",
                tint = CrimsonPrimary,
                modifier = Modifier.size(38.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (isFriendRoom) "Private Duel Ready" else "Searching Arena...",
            style = MaterialTheme.typography.displayMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isFriendRoom) {
                "Share this room code with a friend. The battle begins automatically when they join."
            } else {
                "Your 3-card deck is live in the Public Lobby. Waiting for a challenger..."
            },
            style = MaterialTheme.typography.bodyMedium.copy(color = AshGray),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(CryptSurface)
                .border(1.5.dp, DeepCrimson, RoundedCornerShape(16.dp))
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Text("ROOM CODE", style = MaterialTheme.typography.labelSmall.copy(color = AshGray, fontSize = 9.sp, letterSpacing = 1.4.sp))
                Text(
                    match.roomCode,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = CinzelFontFamily,
                        color = BoneWhite,
                        letterSpacing = 3.sp
                    )
                )
            }
            IconButton(
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText("HexDeck Room Code", match.roomCode))
                    copied = true
                },
                modifier = Modifier.testTag("copy_room_code_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy room code",
                    tint = if (copied) SuccessEmerald else CoinGold
                )
            }
        }
        if (copied) {
            Spacer(modifier = Modifier.height(4.dp))
            Text("Room code copied!", style = MaterialTheme.typography.labelSmall.copy(color = SuccessEmerald))
        }

        Spacer(modifier = Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CircularProgressIndicator(color = CrimsonPrimary, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
            Text("Live Sync Active · +${AppConfig.BATTLE_PVP_WIN_COINS} Coins on Win", style = MaterialTheme.typography.bodySmall.copy(color = AshGray))
        }

        if (myCards.isNotEmpty()) {
            Spacer(modifier = Modifier.height(18.dp))
            Text("YOUR LOCKED DECK", style = MaterialTheme.typography.labelSmall.copy(color = AshGray, letterSpacing = 1.4.sp))
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                myCards.forEach { card ->
                    HorrorCardView(card = card, isOwned = true, isCompact = true, modifier = Modifier.weight(1f))
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        OutlinedButton(
            onClick = onCancel,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("cancel_waiting_match_button")
        ) {
            FitButtonText(
                text = "CANCEL & RETURN",
                style = MaterialTheme.typography.labelLarge.copy(color = AshGray)
            )
        }
    }
}
