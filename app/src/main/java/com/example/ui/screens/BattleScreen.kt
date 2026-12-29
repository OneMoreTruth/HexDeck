package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.HexDeckAudioManager
import com.example.config.AppConfig
import com.example.model.BattleHandCard
import com.example.model.BattleMatch
import com.example.model.BattleMode
import com.example.model.BattleRoundResult
import com.example.model.BattleSummary
import com.example.model.BotDifficulty
import com.example.model.DuelTurnPhase
import com.example.model.HorrorCard
import com.example.model.PlayerProfile
import com.example.model.RoundOutcome
import com.example.model.StatCategory
import com.example.ui.BattleStage
import com.example.ui.components.BattleCardFanPicker
import com.example.ui.components.BattleKnockoutArena
import com.example.ui.components.FitButtonText
import com.example.ui.components.HexDeckTokens
import com.example.ui.components.HorrorCardView
import com.example.ui.components.ParticleBurst
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.statColor
import com.example.ui.components.statIcon
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.AshGray
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CryptSurface
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexSurface
import com.example.ui.theme.Obsidian
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.RarityLegendaryGold
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ZincBorder

@Composable
fun BattleScreen(
    player: PlayerProfile,
    catalog: List<HorrorCard>,
    collection: Map<String, Int>,
    selectedDeck: List<String>,
    selectedMode: BattleMode,
    selectedDifficulty: BotDifficulty,
    waitingMatches: List<BattleMatch>,
    stage: BattleStage,
    onSelectMode: (BattleMode) -> Unit,
    onSelectDifficulty: (BotDifficulty) -> Unit,
    onToggleDeckCard: (String) -> Unit,
    onAutoPick: () -> Unit,
    onClearDeck: () -> Unit,
    onStartBattle: () -> Unit,
    onStartQuickMatch: () -> Unit,
    onCreateFriendDuel: () -> Unit,
    onJoinFriendDuel: (String) -> Unit,
    onJoinLobbyMatch: (String) -> Unit,
    onCancelWaitingMatch: () -> Unit,
    onPlayDuelCard: (BattleHandCard) -> Unit,
    onAdvanceRound: () -> Unit,
    onReturnToDeck: (keepDeck: Boolean) -> Unit,
    onGoToPacks: () -> Unit,
    contentBottomPadding: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    if (stage !is BattleStage.DeckSelect) {
        BackHandler {
            if (stage is BattleStage.WaitingOpponent) onCancelWaitingMatch() else onReturnToDeck(true)
        }
    }

    AnimatedContent(
        targetState = stage,
        contentKey = { current ->
            when (current) {
                is BattleStage.DeckSelect -> "deck_select"
                is BattleStage.WaitingOpponent -> "waiting_${current.match.id}"
                is BattleStage.ActiveDuel -> "active_duel_${current.matchId ?: "bot"}"
                is BattleStage.Finished -> "finished"
            }
        },
        transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(200)) },
        label = "battle_stage",
        modifier = modifier.fillMaxSize()
    ) { currentStage ->
        when (currentStage) {
            is BattleStage.DeckSelect -> DeckSelectStage(
                player = player,
                catalog = catalog,
                collection = collection,
                selectedDeck = selectedDeck,
                selectedMode = selectedMode,
                selectedDifficulty = selectedDifficulty,
                waitingMatches = waitingMatches.filter { !it.isMine && it.mode == "PUBLIC" },
                onSelectMode = onSelectMode,
                onSelectDifficulty = onSelectDifficulty,
                onToggleDeckCard = onToggleDeckCard,
                onAutoPick = onAutoPick,
                onClearDeck = onClearDeck,
                onStartBattle = onStartBattle,
                onStartQuickMatch = onStartQuickMatch,
                onCreateFriendDuel = onCreateFriendDuel,
                onJoinFriendDuel = onJoinFriendDuel,
                onJoinLobbyMatch = onJoinLobbyMatch,
                onGoToPacks = onGoToPacks,
                contentBottomPadding = contentBottomPadding
            )
            is BattleStage.WaitingOpponent -> WaitingOpponentStage(
                match = currentStage.match,
                catalog = catalog,
                onCancel = onCancelWaitingMatch,
                contentBottomPadding = contentBottomPadding
            )
            is BattleStage.ActiveDuel -> ActiveDuelStage(
                duel = currentStage,
                onPlayCard = onPlayDuelCard,
                onAdvanceRound = onAdvanceRound,
                contentBottomPadding = contentBottomPadding
            )
            is BattleStage.Finished -> BattleSummaryStage(
                summary = currentStage.summary,
                onPlayAgain = { onReturnToDeck(true) },
                onEditDeck = { onReturnToDeck(false) },
                contentBottomPadding = contentBottomPadding
            )
        }
    }
}

@Composable
private fun DeckSelectStage(
    player: PlayerProfile,
    catalog: List<HorrorCard>,
    collection: Map<String, Int>,
    selectedDeck: List<String>,
    selectedMode: BattleMode,
    selectedDifficulty: BotDifficulty,
    waitingMatches: List<BattleMatch>,
    onSelectMode: (BattleMode) -> Unit,
    onSelectDifficulty: (BotDifficulty) -> Unit,
    onToggleDeckCard: (String) -> Unit,
    onAutoPick: () -> Unit,
    onClearDeck: () -> Unit,
    onStartBattle: () -> Unit,
    onStartQuickMatch: () -> Unit,
    onCreateFriendDuel: () -> Unit,
    onJoinFriendDuel: (String) -> Unit,
    onJoinLobbyMatch: (String) -> Unit,
    onGoToPacks: () -> Unit,
    contentBottomPadding: Dp = 0.dp
) {
    val ownedCards = remember(catalog, collection) {
        catalog.filter { (collection[it.id] ?: 0) > 0 }.sortedByDescending { it.totalPower }
    }
    val byId = remember(catalog) { catalog.associateBy { it.id } }
    val totalOwnedCopies = remember(ownedCards, collection) {
        ownedCards.sumOf { collection[it.id] ?: 0 }
    }
    val haptics = LocalHapticFeedback.current

    Column(modifier = Modifier.fillMaxSize()) {
        // Gothic arena header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(DeepCrimson.copy(alpha = 0.4f), HexBackground))
                )
                .border(0.75.dp, HexBorder)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                            .background(HexSurface)
                            .border(1.dp, BrightCrimson.copy(alpha = 0.6f), RoundedCornerShape(HexDeckTokens.TileCorner)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = BrightCrimson, modifier = Modifier.size(22.dp))
                    }
                    Column {
                        Text(
                            "Battle Arena",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = PirataOneFontFamily,
                                color = TextPrimary
                            )
                        )
                        Text(
                            "${AppConfig.BATTLE_DECK_SIZE}-Card Hand · ${AppConfig.BATTLE_ROUNDS} Rounds · ${player.wins}W - ${player.losses}L",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                }
                val soundOn by HexDeckAudioManager.isSoundEnabled.collectAsState()
                IconButton(
                    onClick = { HexDeckAudioManager.toggleSound() },
                    modifier = Modifier.testTag("battle_sound_toggle_button")
                ) {
                    Icon(
                        imageVector = if (soundOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = if (soundOn) "Mute sound effects and ambience" else "Unmute sound effects and ambience",
                        tint = if (soundOn) TextPrimary else TextSecondary
                    )
                }
            }
        }

        if (catalog.isEmpty() || totalOwnedCopies < AppConfig.BATTLE_DECK_SIZE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = 28.dp,
                        end = 28.dp,
                        top = 28.dp,
                        bottom = 28.dp + contentBottomPadding
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.Style, contentDescription = null, tint = BrightCrimson, modifier = Modifier.size(44.dp))
                    Text(
                        if (catalog.isEmpty()) "Awaiting Card Catalog" else "Build Your ${AppConfig.BATTLE_DECK_SIZE}-Card Hand",
                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = PirataOneFontFamily, color = TextPrimary),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        if (catalog.isEmpty()) "No stock cards included. Add your trading cards to unlock battles."
                        else "You need at least ${AppConfig.BATTLE_DECK_SIZE} cards to enter the 5-round arena. Currently owned: $totalOwnedCopies.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                        textAlign = TextAlign.Center
                    )
                    if (catalog.isNotEmpty()) {
                        PrimaryActionButton(
                            text = "OPEN PACKS",
                            onClick = onGoToPacks,
                            height = 50.dp,
                            modifier = Modifier.testTag("go_to_packs_from_battle")
                        )
                    }
                }
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(HexSurface)
                .border(0.75.dp, HexBorder)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BattleModeSelector(
                selectedMode = selectedMode,
                onSelectMode = onSelectMode
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "HAND: ${selectedDeck.size} / ${AppConfig.BATTLE_DECK_SIZE} · ${AppConfig.BATTLE_ROUNDS} ROUNDS",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (selectedDeck.size == AppConfig.BATTLE_DECK_SIZE) SuccessEmerald else TextPrimary,
                        fontSize = 11.5.sp
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (selectedDeck.isNotEmpty()) {
                        SecondaryActionButton(
                            text = "CLEAR",
                            onClick = onClearDeck,
                            borderColor = HexBorder,
                            contentColor = TextSecondary
                        )
                    }
                    SecondaryActionButton(
                        text = "AUTO-PICK",
                        onClick = onAutoPick,
                        icon = Icons.Default.Bolt,
                        borderColor = TarnishedGold.copy(alpha = 0.55f),
                        contentColor = TarnishedGold,
                        modifier = Modifier.testTag("auto_pick_deck_button")
                    )
                }
            }

            // 6-slot visual hand tray so the user can inspect and tap-to-remove drafted cards
            SixCardHandTray(
                selectedDeck = selectedDeck,
                byId = byId,
                onRemoveCard = { cardId ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleDeckCard(cardId)
                }
            )

            val deckReady = selectedDeck.size == AppConfig.BATTLE_DECK_SIZE
            val missingCount = (AppConfig.BATTLE_DECK_SIZE - selectedDeck.size).coerceAtLeast(0)

            AnimatedContent(
                targetState = selectedMode,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
                label = "battle_mode_panel"
            ) { mode ->
                when (mode) {
                    BattleMode.BOT -> BotModePanel(
                        selectedDifficulty = selectedDifficulty,
                        deckReady = deckReady,
                        missingCount = missingCount,
                        onSelectDifficulty = onSelectDifficulty,
                        onStartBattle = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onStartBattle()
                        }
                    )
                    BattleMode.STRANGER -> StrangerModePanel(
                        waitingPublicMatches = waitingMatches,
                        deckReady = deckReady,
                        missingCount = missingCount,
                        onQuickMatch = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onStartQuickMatch()
                        },
                        onJoinMatch = { matchId ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onJoinLobbyMatch(matchId)
                        }
                    )
                    BattleMode.FRIEND -> FriendModePanel(
                        deckReady = deckReady,
                        missingCount = missingCount,
                        onCreatePrivateDuel = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCreateFriendDuel()
                        },
                        onJoinByCode = { code ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onJoinFriendDuel(code)
                        }
                    )
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 112.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = 14.dp + contentBottomPadding
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(ownedCards, key = { it.id }) { card ->
                val ownedQty = collection[card.id] ?: 0
                val pickedCount = selectedDeck.count { it == card.id }
                val isPicked = pickedCount > 0
                Box(
                    modifier = Modifier
                        .then(
                            if (isPicked) {
                                Modifier.shadow(
                                    elevation = 14.dp,
                                    shape = RoundedCornerShape(HexDeckTokens.TileCorner),
                                    ambientColor = BrightCrimson.copy(alpha = 0.55f),
                                    spotColor = BrightCrimson.copy(alpha = 0.7f)
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clickable { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove); onToggleDeckCard(card.id) }
                        .testTag("battle_pick_${card.id}")
                ) {
                    HorrorCardView(
                        card = card,
                        isOwned = true,
                        ownedCount = ownedQty,
                        isCompact = true,
                        isSelected = isPicked,
                        animateAmbientEffects = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (isPicked) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .clip(RoundedCornerShape(HexDeckTokens.ButtonCorner))
                                .background(BloodRed)
                                .border(1.25.dp, BrightCrimson, RoundedCornerShape(HexDeckTokens.ButtonCorner))
                                .size(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(pickedCount.toString(), style = MaterialTheme.typography.labelSmall.copy(color = TextPrimary, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SixCardHandTray(
    selectedDeck: List<String>,
    byId: Map<String, HorrorCard>,
    onRemoveCard: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(AppConfig.BATTLE_DECK_SIZE) { index ->
            val card = selectedDeck.getOrNull(index)?.let { byId[it] }
            val slotModifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .height(50.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (card != null) Obsidian else Obsidian.copy(alpha = 0.55f))
                .border(
                    width = if (card != null) 1.25.dp else 1.dp,
                    color = if (card != null) card.rarity.color.copy(alpha = 0.85f) else ZincBorder.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(10.dp)
                )
                .let { base ->
                    if (card != null) base.clickable { onRemoveCard(card.id) } else base
                }
                .testTag("deck_slot_${index + 1}")

            Box(modifier = slotModifier, contentAlignment = Alignment.Center) {
                if (card != null) {
                    val artRes = card.artResId
                    if (artRes != null) {
                        Image(
                            painter = painterResource(id = artRes),
                            contentDescription = "Selected ${card.name}, tap to remove",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Obsidian.copy(alpha = 0.72f))
                                    )
                                )
                        )
                    }
                    Text(
                        text = card.name.split(" ").first(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = BoneWhite,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 3.dp, vertical = 2.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(Obsidian.copy(alpha = 0.82f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove ${card.name}",
                            tint = AshGray,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                } else {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = AshGray.copy(alpha = 0.55f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveDuelStage(
    duel: BattleStage.ActiveDuel,
    onPlayCard: (BattleHandCard) -> Unit,
    onAdvanceRound: () -> Unit,
    contentBottomPadding: Dp = 0.dp
) {
    var clashAnimDone by remember(duel.currentRoundIndex) { mutableStateOf(false) }

    LaunchedEffect(duel.matchId) {
        HexDeckAudioManager.playBattleStart()
    }

    val catColor = statColor(duel.currentCategory)
    val catIcon = statIcon(duel.currentCategory)
    val canPlayNow = !duel.isSubmittingMove &&
        (duel.turnPhase == DuelTurnPhase.YOUR_LEAD || duel.turnPhase == DuelTurnPhase.YOUR_COUNTER)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = 14.dp,
                end = 14.dp,
                top = 8.dp,
                bottom = 8.dp + contentBottomPadding
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Duel HUD: mode, opponent, live score
        val hudShape = RoundedCornerShape(HexDeckTokens.PanelCorner)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(hudShape)
                .background(HexSurface)
                .border(1.dp, AntiqueBorder.copy(alpha = 0.6f), hudShape)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = duel.modeLabel.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = BrightCrimson,
                        letterSpacing = 1.4.sp,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "VS ${duel.opponentName.uppercase()}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = TextPrimary,
                        fontFamily = PirataOneFontFamily,
                        fontSize = 17.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Obsidian)
                    .border(1.dp, ZincBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${duel.playerWins}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = SuccessEmerald,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                Text(
                    text = "-",
                    style = MaterialTheme.typography.labelMedium.copy(color = AshGray)
                )
                Text(
                    text = "${duel.opponentWins}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = CrimsonPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 5-Round Progress Pips (shows W/L/D history + current round + alternating lead badge)
        DuelRoundProgressStrip(duel = duel)

        Spacer(modifier = Modifier.height(8.dp))

        // Active Clash Stat + Turn Role Banner
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(catColor.copy(alpha = 0.16f))
                    .border(1.5.dp, catColor, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(catIcon, contentDescription = duel.currentCategory.label, tint = catColor, modifier = Modifier.size(16.dp))
                Text(
                    text = duel.currentCategory.label.uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = catColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }

            TurnRoleBanner(
                duel = duel,
                clashAnimDone = clashAnimDone,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Face-to-face Knockout Clash Arena
        BattleKnockoutArena(
            roundNumber = duel.currentRoundIndex + 1,
            statCategory = duel.currentCategory,
            playerCard = duel.resolvedCurrentRound?.playerCard ?: duel.pendingPlayerCard?.card,
            opponentCard = duel.resolvedCurrentRound?.aiCard ?: duel.pendingOpponentCard?.card,
            opponentName = duel.opponentName,
            turnPhase = duel.turnPhase,
            resolvedRound = duel.resolvedCurrentRound,
            onClashAnimationFinished = { clashAnimDone = true },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Bottom Interactive Section: Fanned Card Picker OR Clash Tension Bar OR Round Result + Advance
        val resolved = duel.resolvedCurrentRound
        when {
            resolved == null -> {
                BattleCardFanPicker(
                    remainingHand = duel.remainingPlayerHand,
                    activeCategory = duel.currentCategory,
                    revealedOpponentCard = duel.pendingOpponentCard?.card,
                    canPlayNow = canPlayNow,
                    isCounterTurn = duel.turnPhase == DuelTurnPhase.YOUR_COUNTER,
                    onPlayCard = onPlayCard,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            !clashAnimDone -> {
                ClashInProgressBanner(
                    round = resolved,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            else -> {
                RoundResultBreakdownCard(
                    round = resolved,
                    isFinalRound = duel.currentRoundIndex >= duel.totalRounds - 1,
                    onAdvance = onAdvanceRound,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun DuelRoundProgressStrip(duel: BattleStage.ActiveDuel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (idx in 0 until duel.totalRounds) {
            val completed = duel.completedRounds.getOrNull(idx)
            val isCurrent = idx == duel.currentRoundIndex
            val roundCategory = duel.categories.getOrElse(idx) { StatCategory.entries[idx % StatCategory.entries.size] }
            val roundColor = statColor(roundCategory)

            val bgColor = when {
                completed?.outcome == RoundOutcome.WIN -> SuccessEmerald.copy(alpha = 0.22f)
                completed?.outcome == RoundOutcome.LOSS -> CrimsonPrimary.copy(alpha = 0.22f)
                completed?.outcome == RoundOutcome.DRAW -> CoinGold.copy(alpha = 0.22f)
                isCurrent -> roundColor.copy(alpha = 0.2f)
                else -> CryptSurface
            }
            val borderColor = when {
                completed?.outcome == RoundOutcome.WIN -> SuccessEmerald
                completed?.outcome == RoundOutcome.LOSS -> CrimsonPrimary
                completed?.outcome == RoundOutcome.DRAW -> CoinGold
                isCurrent -> roundColor
                else -> ZincBorder
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgColor)
                    .border(if (isCurrent) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(10.dp))
                    .padding(horizontal = 4.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (completed?.outcome) {
                    RoundOutcome.WIN -> {
                        Icon(Icons.Default.Check, contentDescription = "Round ${idx + 1} won", tint = SuccessEmerald, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("R${idx + 1}", style = MaterialTheme.typography.labelSmall.copy(color = SuccessEmerald, fontSize = 9.5.sp, fontWeight = FontWeight.Bold))
                    }
                    RoundOutcome.LOSS -> {
                        Icon(Icons.Default.Close, contentDescription = "Round ${idx + 1} lost", tint = CrimsonPrimary, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("R${idx + 1}", style = MaterialTheme.typography.labelSmall.copy(color = CrimsonPrimary, fontSize = 9.5.sp, fontWeight = FontWeight.Bold))
                    }
                    RoundOutcome.DRAW -> {
                        Text("R${idx + 1} =", style = MaterialTheme.typography.labelSmall.copy(color = CoinGold, fontSize = 9.5.sp, fontWeight = FontWeight.Bold))
                    }
                    null -> {
                        Icon(
                            imageVector = statIcon(roundCategory),
                            contentDescription = "Round ${idx + 1} ${roundCategory.label}",
                            tint = if (isCurrent) roundColor else AshGray.copy(alpha = 0.6f),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "R${idx + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isCurrent) BoneWhite else AshGray,
                                fontSize = 9.5.sp,
                                fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TurnRoleBanner(
    duel: BattleStage.ActiveDuel,
    clashAnimDone: Boolean,
    modifier: Modifier = Modifier
) {
    val (label, accent, showSpinner) = when (duel.turnPhase) {
        DuelTurnPhase.YOUR_LEAD -> Triple("YOU LEAD · PICK FIRST", SuccessEmerald, duel.isSubmittingMove)
        DuelTurnPhase.YOUR_COUNTER -> Triple(
            "COUNTER ${duel.pendingOpponentCard?.card?.name?.split(" ")?.first()?.uppercase() ?: "RIVAL"}!",
            CoinGold,
            duel.isSubmittingMove
        )
        DuelTurnPhase.WAITING_OPPONENT_COUNTER -> Triple("${duel.opponentName.uppercase()} COUNTERING...", CrimsonPrimary, true)
        DuelTurnPhase.WAITING_OPPONENT_LEAD -> Triple("${duel.opponentName.uppercase()} LEADS FIRST...", CrimsonPrimary, true)
        DuelTurnPhase.ROUND_CLASH -> {
            if (!clashAnimDone) {
                Triple("KNOCKOUT CLASH!", CrimsonPrimary, false)
            } else {
                when (duel.resolvedCurrentRound?.outcome) {
                    RoundOutcome.WIN -> Triple("YOU KNOCKED THEM OUT!", SuccessEmerald, false)
                    RoundOutcome.LOSS -> Triple("YOU WERE KNOCKED OUT", CrimsonPrimary, false)
                    else -> Triple("EVEN DEADLOCK", CoinGold, false)
                }
            }
        }
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.14f))
            .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (showSpinner) {
            CircularProgressIndicator(
                color = accent,
                strokeWidth = 2.dp,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        } else {
            Icon(
                imageVector = Icons.Default.SwapHoriz,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = accent,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.5.sp,
                letterSpacing = 0.6.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ClashInProgressBanner(
    round: BattleRoundResult,
    modifier: Modifier = Modifier
) {
    val pulse by rememberInfiniteTransition(label = "clash_banner_pulse").animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "clash_banner_alpha"
    )
    val catColor = statColor(round.statCategory)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CryptSurface)
            .border(1.dp, catColor.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.alpha(pulse)
        ) {
            Icon(Icons.Default.Bolt, contentDescription = null, tint = catColor, modifier = Modifier.size(20.dp))
            Text(
                text = "ROUND ${round.roundNumber} CLASHING...",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PirataOneFontFamily,
                    color = BoneWhite,
                    letterSpacing = 1.6.sp
                )
            )
        }
        Text(
            text = "${round.playerCard.name} vs ${round.aiCard.name} · ${round.statCategory.label}",
            style = MaterialTheme.typography.bodySmall.copy(color = AshGray),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RoundResultBreakdownCard(
    round: BattleRoundResult,
    isFinalRound: Boolean,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val outcomeColor = when (round.outcome) {
        RoundOutcome.WIN -> SuccessEmerald
        RoundOutcome.LOSS -> CrimsonPrimary
        RoundOutcome.DRAW -> CoinGold
    }
    val outcomeText = when (round.outcome) {
        RoundOutcome.WIN -> if (round.wonByRarityTiebreak) "K.O. WIN (RARITY)" else "K.O. VICTORY"
        RoundOutcome.LOSS -> if (round.wonByRarityTiebreak) "K.O. LOSS (RARITY)" else "KNOCKED OUT"
        RoundOutcome.DRAW -> "DEADLOCK"
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CryptSurface)
                .border(1.dp, outcomeColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${round.playerStat}", style = MaterialTheme.typography.headlineMedium.copy(color = BoneWhite))
                Text(outcomeText, style = MaterialTheme.typography.labelLarge.copy(color = outcomeColor, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold))
                Text("${round.aiStat}", style = MaterialTheme.typography.headlineMedium.copy(color = AshGray))
            }
            val total = (round.playerStat + round.aiStat).coerceAtLeast(1)
            LinearProgressIndicator(
                progress = { round.playerStat.toFloat() / total.toFloat() },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = SuccessEmerald,
                trackColor = CrimsonPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            StatCategory.entries.forEach { category ->
                val isActive = category == round.statCategory
                val pVal = round.playerCard.statValue(category)
                val aVal = round.aiCard.statValue(category)
                val cColor = statColor(category)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isActive) cColor.copy(alpha = 0.14f) else Color.Transparent)
                        .border(
                            width = if (isActive) 1.dp else 0.dp,
                            color = if (isActive) cColor.copy(alpha = 0.65f) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        pVal.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (isActive && pVal >= aVal) SuccessEmerald else BoneWhite,
                            fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold
                        ),
                        modifier = Modifier.width(28.dp)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(statIcon(category), contentDescription = category.label, tint = cColor, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            category.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isActive) cColor else AshGray,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                letterSpacing = 0.8.sp
                            )
                        )
                    }
                    Text(
                        aVal.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (isActive && aVal > pVal) CrimsonPrimary else AshGray,
                            fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold
                        ),
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(28.dp)
                    )
                }
            }
        }

        PrimaryActionButton(
            text = if (isFinalRound) "VIEW SPOILS" else "NEXT ROUND (${round.roundNumber + 1}/${AppConfig.BATTLE_ROUNDS})",
            onClick = onAdvance,
            height = 52.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("battle_advance_button")
        )
    }
}

@Composable
private fun BattleSummaryStage(
    summary: BattleSummary,
    onPlayAgain: () -> Unit,
    onEditDeck: () -> Unit,
    contentBottomPadding: Dp = 0.dp
) {
    LaunchedEffect(summary) {
        HexDeckAudioManager.playBattleOutcome(summary.isVictory, summary.isDraw)
    }
    val accent = when {
        summary.isVictory -> TarnishedGold
        summary.isDraw -> TarnishedGold
        else -> BrightCrimson
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 20.dp,
                    bottom = 20.dp + contentBottomPadding
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = accent, modifier = Modifier.size(58.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                summary.modeLabel.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, letterSpacing = 1.4.sp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                when {
                    summary.isVictory -> "VICTORY"
                    summary.isDraw -> "DRAW"
                    else -> "DEFEATED"
                },
                style = MaterialTheme.typography.displayLarge.copy(fontFamily = PirataOneFontFamily, color = accent, letterSpacing = 2.5.sp)
            )
            Text("${summary.playerWins} - ${summary.aiWins} vs ${summary.opponentName}", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                    .background(TarnishedGold.copy(alpha = 0.14f))
                    .border(1.5.dp, TarnishedGold, RoundedCornerShape(HexDeckTokens.TileCorner))
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = TarnishedGold, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("+${summary.coinsAwarded} COINS", style = MaterialTheme.typography.titleLarge.copy(color = TarnishedGold))
            }

            if (summary.rounds.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CryptSurface)
                        .border(1.dp, ZincBorder, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${summary.rounds.size}-ROUND RECAP",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = AshGray,
                            letterSpacing = 1.3.sp,
                            fontSize = 10.sp
                        )
                    )
                    summary.rounds.forEach { round ->
                        val outcomeColor = when (round.outcome) {
                            RoundOutcome.WIN -> SuccessEmerald
                            RoundOutcome.LOSS -> CrimsonPrimary
                            RoundOutcome.DRAW -> CoinGold
                        }
                        val badge = when (round.outcome) {
                            RoundOutcome.WIN -> "WIN"
                            RoundOutcome.LOSS -> "LOSS"
                            RoundOutcome.DRAW -> "DRAW"
                        }
                        val cColor = statColor(round.statCategory)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Obsidian.copy(alpha = 0.72f))
                                .border(0.75.dp, outcomeColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(statIcon(round.statCategory), contentDescription = round.statCategory.label, tint = cColor, modifier = Modifier.size(14.dp))
                                Column {
                                    Text(
                                        text = "R${round.roundNumber} · ${round.statCategory.label}",
                                        style = MaterialTheme.typography.labelSmall.copy(color = cColor, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "${round.playerCard.name} (${round.playerStat}) vs ${round.aiCard.name} (${round.aiStat})",
                                        style = MaterialTheme.typography.bodySmall.copy(color = BoneWhite, fontSize = 10.5.sp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(outcomeColor.copy(alpha = 0.18f))
                                    .border(1.dp, outcomeColor.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = badge,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = outcomeColor,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryActionButton(
                    text = "EDIT HAND",
                    onClick = onEditDeck,
                    borderColor = AntiqueBorder,
                    height = 50.dp,
                    modifier = Modifier.weight(1f).testTag("edit_deck_button")
                )
                PrimaryActionButton(
                    text = "CLASH AGAIN",
                    onClick = onPlayAgain,
                    height = 50.dp,
                    modifier = Modifier.weight(1.2f).testTag("play_again_button")
                )
            }
        }
        if (summary.isVictory) {
            ParticleBurst(summary.hashCode(), RarityLegendaryGold, BrightCrimson, Modifier.fillMaxSize())
        }
    }
}
