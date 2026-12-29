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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.AppConfig
import com.example.model.BattleMatch
import com.example.model.BattleMode
import com.example.model.BotDifficulty
import com.example.model.HorrorCard
import com.example.ui.components.FitButtonText
import com.example.ui.components.HexDeckTokens
import com.example.ui.components.HorrorCardView
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexSurface
import com.example.ui.theme.HexSurfaceHigh
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BattleModeSelector(
    selectedMode: BattleMode,
    onSelectMode: (BattleMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val outerShape = RoundedCornerShape(HexDeckTokens.TileCorner)
    val itemShape = RoundedCornerShape(HexDeckTokens.ButtonCorner)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(outerShape)
            .background(HexBackground)
            .border(1.dp, AntiqueBorder.copy(alpha = 0.65f), outerShape)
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
                    .height(44.dp)
                    .minimumInteractiveComponentSize()
                    .clip(itemShape)
                    .background(if (selected) BloodRed else Color.Transparent)
                    .then(
                        if (selected) {
                            Modifier.border(0.9.dp, BrightCrimson.copy(alpha = 0.55f), itemShape)
                        } else {
                            Modifier
                        }
                    )
                    .clickable(role = Role.Tab) { onSelectMode(mode) }
                    .padding(horizontal = 6.dp)
                    .testTag("battle_mode_${mode.name.lowercase()}"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = mode.label,
                    tint = if (selected) TextPrimary else TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                FitButtonText(
                    text = mode.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (selected) TextPrimary else TextSecondary,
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
                    BotDifficulty.HUNTER -> TarnishedGold
                    BotDifficulty.NIGHTMARE -> BrightCrimson
                }
                val shape = RoundedCornerShape(HexDeckTokens.TileCorner)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(shape)
                        .background(if (selected) accent.copy(alpha = 0.16f) else HexBackground)
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) accent else HexBorder,
                            shape = shape
                        )
                        .clickable(role = Role.RadioButton) { onSelectDifficulty(diff) }
                        .padding(horizontal = 6.dp, vertical = 8.dp)
                        .testTag("bot_diff_${diff.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FitButtonText(
                        text = diff.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (selected) accent else TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        minFontSize = 7.5.sp
                    )
                    Text(
                        text = "+${diff.winCoins}c",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSecondary,
                            fontSize = 9.sp
                        )
                    )
                }
            }
        }
        PrimaryActionButton(
            text = if (deckReady) "CLASH VS ${selectedDifficulty.label.uppercase()} BOT"
            else "SELECT $missingCount MORE CARD${if (missingCount == 1) "" else "S"}",
            onClick = onStartBattle,
            enabled = deckReady,
            height = 50.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("start_battle_button")
        )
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
        PrimaryActionButton(
            text = if (deckReady) "FIND ONLINE MATCH (+${AppConfig.BATTLE_PVP_WIN_COINS}c)"
            else "SELECT $missingCount MORE CARD${if (missingCount == 1) "" else "S"}",
            onClick = onQuickMatch,
            enabled = deckReady,
            icon = Icons.Default.Public,
            height = 50.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quick_match_button")
        )
        if (waitingPublicMatches.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                    .background(HexBackground.copy(alpha = 0.7f))
                    .border(1.dp, HexBorder, RoundedCornerShape(HexDeckTokens.TileCorner))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "No open public duels yet. Tap Find Online Match to wait for the next challenger.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp),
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
                        .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                        .background(HexBackground)
                        .border(1.dp, SuccessEmerald.copy(alpha = 0.4f), RoundedCornerShape(HexDeckTokens.TileCorner))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(match.hostName, style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${match.roomCode} · ${AppConfig.BATTLE_DECK_SIZE}-Card · ${AppConfig.BATTLE_ROUNDS}-Round Duel", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 10.sp))
                    }
                    Button(
                        onClick = { onJoinMatch(match.id) },
                        enabled = deckReady,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        shape = RoundedCornerShape(HexDeckTokens.ButtonCorner),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SuccessEmerald,
                            contentColor = HexBackground,
                            disabledContainerColor = HexSurfaceHigh,
                            disabledContentColor = TextMuted
                        ),
                        modifier = Modifier.height(48.dp).testTag("join_lobby_${match.id}")
                    ) {
                        FitButtonText(
                            text = "DUEL",
                            style = MaterialTheme.typography.labelSmall.copy(color = HexBackground, fontWeight = FontWeight.Bold)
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
        PrimaryActionButton(
            text = if (deckReady) "CREATE PRIVATE ROOM (+${AppConfig.BATTLE_PVP_WIN_COINS}c)"
            else "SELECT $missingCount MORE CARD${if (missingCount == 1) "" else "S"}",
            onClick = onCreatePrivateDuel,
            enabled = deckReady,
            icon = Icons.Default.Groups,
            height = 48.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("create_friend_duel_button")
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = roomCodeInput,
                onValueChange = { roomCodeInput = it.uppercase().take(10) },
                placeholder = { Text("Room Code", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp), tint = TextSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(HexDeckTokens.TileCorner),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrightCrimson,
                    unfocusedBorderColor = HexBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = BrightCrimson
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("friend_room_code_input")
            )
            SecondaryActionButton(
                text = "JOIN",
                onClick = { onJoinByCode(roomCodeInput) },
                enabled = deckReady && roomCodeInput.trim().length >= 4,
                borderColor = AntiqueBorder,
                height = 52.dp,
                modifier = Modifier.testTag("join_friend_duel_button")
            )
        }
    }
}

@Composable
fun WaitingOpponentStage(
    match: BattleMatch,
    catalog: List<HorrorCard>,
    onCancel: () -> Unit,
    contentBottomPadding: Dp = 0.dp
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
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = 22.dp,
                bottom = 22.dp + contentBottomPadding
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .alpha(pulse)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(BloodRed.copy(alpha = 0.45f), Color.Transparent)))
                .border(1.5.dp, BrightCrimson.copy(alpha = 0.75f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isFriendRoom) Icons.Default.Groups else Icons.Default.Radar,
                contentDescription = "Waiting for opponent",
                tint = BrightCrimson,
                modifier = Modifier.size(38.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (isFriendRoom) "Private Duel Ready" else "Searching Arena...",
            style = MaterialTheme.typography.displayMedium.copy(
                fontFamily = PirataOneFontFamily,
                color = TextPrimary
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isFriendRoom) {
                "Share this room code with a friend. The battle begins automatically when they join."
            } else {
                "Your ${AppConfig.BATTLE_DECK_SIZE}-card hand is live in the Public Lobby. Waiting for a challenger..."
            },
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(HexDeckTokens.PanelCorner))
                .background(HexSurface)
                .border(1.25.dp, BrightCrimson.copy(alpha = 0.5f), RoundedCornerShape(HexDeckTokens.PanelCorner))
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Text("ROOM CODE", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 9.sp, letterSpacing = 1.4.sp))
                Text(
                    match.roomCode,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = PirataOneFontFamily,
                        color = TextPrimary,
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
                    tint = if (copied) SuccessEmerald else TarnishedGold
                )
            }
        }
        if (copied) {
            Spacer(modifier = Modifier.height(4.dp))
            Text("Room code copied!", style = MaterialTheme.typography.labelSmall.copy(color = SuccessEmerald))
        }

        Spacer(modifier = Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CircularProgressIndicator(color = BrightCrimson, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
            Text("Live Sync Active · +${AppConfig.BATTLE_PVP_WIN_COINS} Coins on Win", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
        }

        if (myCards.isNotEmpty()) {
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                "YOUR LOCKED ${AppConfig.BATTLE_DECK_SIZE}-CARD HAND",
                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, letterSpacing = 1.4.sp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                myCards.chunked(3).forEach { rowCards ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowCards.forEach { card ->
                            HorrorCardView(
                                card = card,
                                isOwned = true,
                                isCompact = true,
                                animateAmbientEffects = false,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - rowCards.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        SecondaryActionButton(
            text = "CANCEL & RETURN",
            onClick = onCancel,
            borderColor = AntiqueBorder,
            height = 50.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cancel_waiting_match_button")
        )
    }
}
