package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.HexDeckAudioManager
import com.example.config.AppConfig
import com.example.model.BattleMatch
import com.example.model.BattleMode
import com.example.model.BattleSummary
import com.example.model.BotDifficulty
import com.example.model.HorrorCard
import com.example.model.PlayerProfile
import com.example.model.RoundOutcome
import com.example.model.StatCategory
import com.example.ui.BattleStage
import com.example.ui.components.FitButtonText
import com.example.ui.components.FlippableCard
import com.example.ui.components.HorrorCardView
import com.example.ui.components.ParticleBurst
import com.example.ui.components.statColor
import com.example.ui.components.statIcon
import com.example.ui.theme.AshGray
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CryptSurface
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.Obsidian
import com.example.ui.theme.RarityLegendaryGold
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.ZincBorder
import kotlinx.coroutines.delay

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
    onAdvanceRound: () -> Unit,
    onReturnToDeck: (keepDeck: Boolean) -> Unit,
    onGoToPacks: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (stage !is BattleStage.DeckSelect) {
        BackHandler {
            if (stage is BattleStage.WaitingOpponent) onCancelWaitingMatch() else onReturnToDeck(true)
        }
    }

    AnimatedContent(
        targetState = stage,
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
                onGoToPacks = onGoToPacks
            )
            is BattleStage.WaitingOpponent -> WaitingOpponentStage(
                match = currentStage.match,
                catalog = catalog,
                onCancel = onCancelWaitingMatch
            )
            is BattleStage.Clashing -> RoundClashStage(
                summary = currentStage.summary,
                roundIndex = currentStage.currentRoundIndex,
                onAdvance = onAdvanceRound
            )
            is BattleStage.Finished -> BattleSummaryStage(
                summary = currentStage.summary,
                onPlayAgain = { onReturnToDeck(true) },
                onEditDeck = { onReturnToDeck(false) }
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
    onGoToPacks: () -> Unit
) {
    val ownedCards = remember(catalog, collection) {
        catalog.filter { (collection[it.id] ?: 0) > 0 }.sortedByDescending { it.totalPower }
    }
    val totalOwnedCopies = remember(ownedCards, collection) {
        ownedCards.sumOf { collection[it.id] ?: 0 }
    }
    val haptics = LocalHapticFeedback.current

    Column(modifier = Modifier.fillMaxSize()) {
        // Minimalist obsidian arena header (stock background image removed)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(DeepCrimson.copy(alpha = 0.25f), Obsidian))
                )
                .border(0.75.dp, ZincBorder)
                .padding(horizontal = 16.dp, vertical = 14.dp)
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(CryptSurface)
                            .border(1.dp, CrimsonPrimary.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(22.dp))
                    }
                    Column {
                        Text("Battle Arena", style = MaterialTheme.typography.displayMedium)
                        Text(
                            "Bots · Strangers · Friends · ${player.wins}W - ${player.losses}L",
                            style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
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
                        tint = if (soundOn) BoneWhite else AshGray
                    )
                }
            }
        }

        if (catalog.isEmpty() || totalOwnedCopies < AppConfig.BATTLE_DECK_SIZE) {
            Box(
                modifier = Modifier.fillMaxSize().padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.Style, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(44.dp))
                    Text(
                        if (catalog.isEmpty()) "Awaiting Card Catalog" else "Build Your 3-Card Deck",
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        if (catalog.isEmpty()) "No stock cards included. Add your trading cards to unlock battles."
                        else "You need at least 3 cards to enter the arena. Currently owned: $totalOwnedCopies.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = AshGray),
                        textAlign = TextAlign.Center
                    )
                    if (catalog.isNotEmpty()) {
                        Button(
                            onClick = onGoToPacks,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                            modifier = Modifier.height(50.dp).testTag("go_to_packs_from_battle")
                        ) {
                            FitButtonText(text = "OPEN PACKS", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CryptSurface)
                .border(0.75.dp, ZincBorder)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    "DECK: ${selectedDeck.size} / ${AppConfig.BATTLE_DECK_SIZE}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (selectedDeck.size == AppConfig.BATTLE_DECK_SIZE) SuccessEmerald else BoneWhite,
                        fontSize = 12.sp
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (selectedDeck.isNotEmpty()) {
                        OutlinedButton(
                            onClick = onClearDeck,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            FitButtonText(text = "CLEAR", style = MaterialTheme.typography.labelSmall.copy(color = AshGray))
                        }
                    }
                    OutlinedButton(
                        onClick = onAutoPick,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier.height(48.dp).testTag("auto_pick_deck_button")
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(14.dp), tint = CoinGold)
                        Spacer(modifier = Modifier.width(4.dp))
                        FitButtonText(text = "AUTO-PICK", style = MaterialTheme.typography.labelSmall.copy(color = CoinGold))
                    }
                }
            }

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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(ownedCards, key = { it.id }) { card ->
                val ownedQty = collection[card.id] ?: 0
                val pickedCount = selectedDeck.count { it == card.id }
                Box(
                    modifier = Modifier
                        .clickable { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove); onToggleDeckCard(card.id) }
                        .testTag("battle_pick_${card.id}")
                ) {
                    HorrorCardView(
                        card = card,
                        isOwned = true,
                        ownedCount = ownedQty,
                        isCompact = true,
                        isSelected = pickedCount > 0,
                        animateAmbientEffects = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pickedCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .clip(CircleShape)
                                .background(CrimsonPrimary)
                                .border(1.5.dp, BoneWhite, CircleShape)
                                .size(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(pickedCount.toString(), style = MaterialTheme.typography.labelSmall.copy(color = BoneWhite, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundClashStage(summary: BattleSummary, roundIndex: Int, onAdvance: () -> Unit) {
    val round = summary.rounds[roundIndex]
    var revealed by remember(roundIndex) { mutableStateOf(false) }

    LaunchedEffect(roundIndex) {
        if (roundIndex == 0) {
            HexDeckAudioManager.playBattleStart()
        }
        delay(260)
        revealed = true
        HexDeckAudioManager.playClashImpact()
        delay(260)
        HexDeckAudioManager.playRoundOutcome(round.outcome)
    }

    val catColor = statColor(round.statCategory)
    val catIcon = statIcon(round.statCategory)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            summary.modeLabel.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(color = CrimsonPrimary, letterSpacing = 1.6.sp, fontSize = 10.sp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text("VS ${summary.opponentName.uppercase()}", style = MaterialTheme.typography.labelLarge.copy(color = AshGray, letterSpacing = 1.4.sp, fontSize = 11.sp))
        Spacer(modifier = Modifier.height(4.dp))
        Text("Round ${round.roundNumber} of ${summary.rounds.size}", style = MaterialTheme.typography.displayMedium)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(catColor.copy(alpha = 0.16f))
                .border(1.5.dp, catColor, RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(catIcon, contentDescription = round.statCategory.label, tint = catColor, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("CLASH STAT: ${round.statCategory.label.uppercase()}", style = MaterialTheme.typography.labelLarge.copy(color = catColor, fontSize = 12.sp))
        }
        Spacer(modifier = Modifier.height(18.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("YOU", style = MaterialTheme.typography.labelSmall.copy(color = SuccessEmerald))
                Spacer(modifier = Modifier.height(6.dp))
                FlippableCard(round.playerCard, revealed, { revealed = true }, isCompact = true, modifier = Modifier.fillMaxWidth())
            }
            Text("VS", style = MaterialTheme.typography.headlineMedium.copy(fontFamily = CinzelFontFamily, color = CrimsonPrimary))
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("RIVAL", style = MaterialTheme.typography.labelSmall.copy(color = CrimsonPrimary))
                Spacer(modifier = Modifier.height(6.dp))
                FlippableCard(round.aiCard, revealed, { revealed = true }, isCompact = true, modifier = Modifier.fillMaxWidth())
            }
        }
        Spacer(modifier = Modifier.height(18.dp))

        if (revealed) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CryptSurface)
                    .border(1.dp, ZincBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${round.playerStat}", style = MaterialTheme.typography.headlineMedium.copy(color = BoneWhite))
                    val outcomeColor = when (round.outcome) {
                        RoundOutcome.WIN -> SuccessEmerald
                        RoundOutcome.LOSS -> CrimsonPrimary
                        RoundOutcome.DRAW -> CoinGold
                    }
                    val outcomeText = when (round.outcome) {
                        RoundOutcome.WIN -> if (round.wonByRarityTiebreak) "WIN (RARITY)" else "ROUND WON"
                        RoundOutcome.LOSS -> if (round.wonByRarityTiebreak) "LOST (RARITY)" else "ROUND LOST"
                        RoundOutcome.DRAW -> "DEADLOCK"
                    }
                    Text(outcomeText, style = MaterialTheme.typography.labelLarge.copy(color = outcomeColor, fontSize = 12.sp))
                    Text("${round.aiStat}", style = MaterialTheme.typography.headlineMedium.copy(color = AshGray))
                }
                val total = (round.playerStat + round.aiStat).coerceAtLeast(1)
                LinearProgressIndicator(
                    progress = { round.playerStat.toFloat() / total.toFloat() },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = SuccessEmerald,
                    trackColor = CrimsonPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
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
                            .padding(horizontal = 8.dp, vertical = 4.dp),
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
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onAdvance,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("battle_advance_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) {
                FitButtonText(
                    text = if (roundIndex == summary.rounds.lastIndex) "VIEW SPOILS" else "NEXT ROUND",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun BattleSummaryStage(summary: BattleSummary, onPlayAgain: () -> Unit, onEditDeck: () -> Unit) {
    LaunchedEffect(summary) {
        HexDeckAudioManager.playBattleOutcome(summary.isVictory, summary.isDraw)
    }
    val accent = when {
        summary.isVictory -> RarityLegendaryGold
        summary.isDraw -> CoinGold
        else -> CrimsonPrimary
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = accent, modifier = Modifier.size(62.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                summary.modeLabel.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(color = AshGray, letterSpacing = 1.4.sp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                when {
                    summary.isVictory -> "VICTORY"
                    summary.isDraw -> "DRAW"
                    else -> "DEFEATED"
                },
                style = MaterialTheme.typography.displayLarge.copy(fontFamily = CinzelFontFamily, color = accent, letterSpacing = 2.5.sp)
            )
            Text("${summary.playerWins} - ${summary.aiWins} vs ${summary.opponentName}", style = MaterialTheme.typography.bodyMedium.copy(color = AshGray))
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(CoinGold.copy(alpha = 0.14f))
                    .border(1.5.dp, CoinGold, RoundedCornerShape(14.dp))
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = CoinGold, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("+${summary.coinsAwarded} COINS", style = MaterialTheme.typography.titleLarge.copy(color = CoinGold))
            }
            Spacer(modifier = Modifier.height(22.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onEditDeck,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("edit_deck_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    FitButtonText(text = "EDIT DECK", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = onPlayAgain,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.weight(1.2f).height(50.dp).testTag("play_again_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) {
                    FitButtonText(text = "CLASH AGAIN", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        if (summary.isVictory) {
            ParticleBurst(summary.hashCode(), RarityLegendaryGold, CrimsonPrimary, Modifier.fillMaxSize())
        }
    }
}
