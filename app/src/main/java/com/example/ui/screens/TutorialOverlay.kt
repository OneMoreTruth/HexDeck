package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.example.ui.components.FastDrawableImage
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.config.AppConfig
import com.example.model.BottomTab
import com.example.model.formatCount
import com.example.ui.components.HexDeckTokens
import com.example.ui.components.LiquidGlassBackdropSurface
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.GlassCrimsonRim
import com.example.ui.theme.GlassSmokedBlack
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexSurface
import com.example.ui.theme.HexSurfaceHigh
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private data class OnboardingPageData(
    val headline: String,
    val description: String,
    val highlightIcon: ImageVector,
    val highlightText: String,
    val targetTab: BottomTab?
)

/**
 * Gothic onboarding overlay matching the reference layout:
 * - Tilted grid of real HexDeck trading cards fading into near-black #0B0809
 * - Floating Liquid Glass Skip pill (sibling of backdrop layer)
 * - Page dots, Pirata One headline, Instrument Sans copy
 * - Interactive Slide-to-Start button at the bottom
 */
@Composable
fun TutorialOverlay(
    onFinish: (navigateToTab: BottomTab?) -> Unit,
    modifier: Modifier = Modifier
) {
    val pages = remember {
        listOf(
            OnboardingPageData(
                headline = "Collect Cursed Nightmares",
                description = "Build your dark gothic vault across 131 horror cards—from folklore haunts to 1-in-3,000 Cursed pulls.",
                highlightIcon = Icons.Default.CardGiftcard,
                highlightText = "${AppConfig.STARTING_FREE_PACKS} Free Starter Packs · ${formatCount(AppConfig.STARTING_COINS)} Coins",
                targetTab = BottomTab.HOME
            ),
            OnboardingPageData(
                headline = "Rip Open Sealed Packs",
                description = "Swipe across the foil seam to tear open packs, claim a free Standard Crypt every ${AppConfig.FREE_PACK_COOLDOWN_HOURS} hours, and burn duplicates for Soul Shards.",
                highlightIcon = Icons.Default.Style,
                highlightText = "7 Illustrated Booster Packs in Market",
                targetTab = BottomTab.MARKET
            ),
            OnboardingPageData(
                headline = "Clash in 5-Round Duels",
                description = "Draft 6 cards and face bots, strangers, or friends. Alternate leading first so the defender can counter each round.",
                highlightIcon = Icons.Default.Shield,
                highlightText = "Win Coins in Bots, Quick Match & Friend Duels",
                targetTab = BottomTab.BATTLES
            ),
            OnboardingPageData(
                headline = "Trade Rare Pulls",
                description = "Exchange duplicates directly with accepted friends and track your missing archive entries inside your Vault.",
                highlightIcon = Icons.Default.SwapHoriz,
                highlightText = "Add ${AppConfig.FRIEND_MILESTONE_TARGET} Friends for +${formatCount(AppConfig.FRIEND_MILESTONE_REWARD_COINS)} Bonus Coins",
                targetTab = BottomTab.HOME
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage
    val backdrop = rememberLayerBackdrop()

    BackHandler {
        if (currentPage > 0) {
            scope.launch { pagerState.animateScrollToPage(currentPage - 1) }
        } else {
            onFinish(null)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(HexBackground)
            .testTag("tutorial_overlay")
    ) {
        // Backdrop source layer: tilted gothic card grid fading cleanly into #0B0809
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
        ) {
            TiltedHorrorCardGrid(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.62f)
                    .align(Alignment.TopCenter)
            )

            // Smooth fade from tilted cards into near-black #0B0809
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to HexBackground.copy(alpha = 0.25f),
                                0.30f to HexBackground.copy(alpha = 0.14f),
                                0.48f to HexBackground.copy(alpha = 0.88f),
                                0.58f to HexBackground,
                                1.0f to HexBackground
                            )
                        )
                    )
            )
        }

        // Top-right floating Liquid Glass Skip button (sibling of backdrop)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            LiquidGlassBackdropSurface(
                backdrop = backdrop,
                shape = RoundedCornerShape(HexDeckTokens.ButtonCorner),
                surfaceTint = GlassSmokedBlack,
                rimAccent = GlassCrimsonRim,
                refractionHeight = 12.dp,
                refractionAmount = 24.dp,
                elevation = 12.dp,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(role = Role.Button) { onFinish(null) }
                    .testTag("tutorial_skip_button")
            ) {
                Text(
                    text = "Skip",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp
                    ),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }

        // Bottom content: page dots, headline, subtitle, highlight chip, and Slide-to-Start button
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Page dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pages.size) { idx ->
                    val active = idx == currentPage
                    val dotWidth by animateDpAsState(
                        targetValue = if (active) 22.dp else 8.dp,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                        label = "onboard_dot_w_$idx"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (active) BrightCrimson else TextSecondary.copy(alpha = 0.40f),
                        animationSpec = tween(220),
                        label = "onboard_dot_c_$idx"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(dotColor)
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            }
                    )
                }
            }

            // Copy pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            ) { index ->
                val page = pages[index]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
                ) {
                    Text(
                        text = page.headline,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = PirataOneFontFamily,
                            fontSize = 34.sp,
                            lineHeight = 38.sp,
                            color = TextPrimary,
                            letterSpacing = 0.6.sp
                        )
                    )
                    Text(
                        text = page.description,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextSecondary,
                            lineHeight = 20.sp
                        ),
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(HexDeckTokens.ButtonCorner))
                            .background(HexSurface)
                            .border(1.dp, TarnishedGold.copy(alpha = 0.45f), RoundedCornerShape(HexDeckTokens.ButtonCorner))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = page.highlightIcon,
                            contentDescription = null,
                            tint = TarnishedGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = page.highlightText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TarnishedGold,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.3.sp
                            )
                        )
                    }
                }
            }

            // Interactive Slide-to-Start gothic control matching the reference onboarding button
            SlideToStartButton(
                label = if (currentPage == pages.lastIndex) "Slide to Enter the Vault" else "Slide to Begin Hunting",
                onCompleted = { onFinish(pages[currentPage].targetTab ?: BottomTab.HOME) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tutorial_start_button")
            )

            // Secondary tap affordance to step through slides cleanly
            if (currentPage < pages.lastIndex) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(HexDeckTokens.ButtonCorner))
                        .clickable {
                            scope.launch { pagerState.animateScrollToPage(currentPage + 1) }
                        }
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("tutorial_next_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Next Tip (${currentPage + 1}/${pages.size})",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = TextSecondary,
                            letterSpacing = 0.5.sp
                        )
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun TiltedHorrorCardGrid(modifier: Modifier = Modifier) {
    val rows = remember {
        listOf(
            listOf(
                R.drawable.card_carmilla_of_karnstein,
                R.drawable.card_count_dracula,
                R.drawable.card_nosferatu,
                R.drawable.card_cthulhu
            ),
            listOf(
                R.drawable.card_headless_horseman,
                R.drawable.card_black_shuck,
                R.drawable.card_kelpie_of_loch_dubh,
                R.drawable.card_plague_doctor
            ),
            listOf(
                R.drawable.card_yurei_of_the_well,
                R.drawable.card_skinwalker_of_the_mesa,
                R.drawable.card_draugr_of_the_barrow,
                R.drawable.card_redcap_of_the_keep
            )
        )
    }

    Box(
        modifier = modifier.clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(1.28f)
                .rotate(-9.5f)
                .offset(y = (-14).dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            rows.forEachIndexed { rowIdx, cardIds ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(x = if (rowIdx % 2 == 0) (-12).dp else 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    cardIds.forEach { resId ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.72f)
                                .shadow(
                                    elevation = 10.dp,
                                    shape = RoundedCornerShape(HexDeckTokens.TileCorner),
                                    ambientColor = Color.Black,
                                    spotColor = BloodRed.copy(alpha = 0.45f)
                                )
                                .clip(RoundedCornerShape(HexDeckTokens.TileCorner))
                                .background(HexSurface)
                                .border(1.dp, AntiqueBorder.copy(alpha = 0.7f), RoundedCornerShape(HexDeckTokens.TileCorner))
                        ) {
                            FastDrawableImage(
                                resId = resId,
                                contentDescription = null,
                                maxWidthPx = 320,
                                preferRgb565 = true,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlideToStartButton(
    label: String,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val thumbSize = 50.dp
    val trackPadding = 5.dp
    val trackHeight = 60.dp
    val trackShape = RoundedCornerShape(HexDeckTokens.TileCorner)
    val thumbShape = RoundedCornerShape(HexDeckTokens.ButtonCorner)

    BoxWithConstraints(
        modifier = modifier
            .height(trackHeight)
            .clip(trackShape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(HexSurface, Color(0xFF280B10), HexSurfaceHigh)
                )
            )
            .border(1.dp, BrightCrimson.copy(alpha = 0.55f), trackShape)
            .clickable(role = Role.Button, onClick = onCompleted)
            .padding(trackPadding)
    ) {
        val maxDragPx = with(density) {
            (maxWidth - thumbSize).toPx().coerceAtLeast(1f)
        }
        val dragOffset = remember { Animatable(0f) }
        val progress = (dragOffset.value / maxDragPx).coerceIn(0f, 1f)

        // Blood-red fill trail behind the dragged thumb
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth((progress + 0.16f).coerceIn(0.16f, 1f))
                .clip(thumbShape)
                .background(BloodRed.copy(alpha = 0.35f + progress * 0.45f))
        )

        // Centered prompt text fading out as thumb approaches the end
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.4.sp
            ),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(start = 42.dp, end = 12.dp)
                .alpha(1f - progress * 0.75f)
        )

        // Draggable blood-red handle with triple chevron
        Row(
            modifier = Modifier
                .offset { IntOffset(dragOffset.value.roundToInt(), 0) }
                .size(thumbSize)
                .shadow(
                    elevation = 10.dp,
                    shape = thumbShape,
                    ambientColor = BrightCrimson.copy(alpha = 0.45f),
                    spotColor = BrightCrimson.copy(alpha = 0.65f)
                )
                .clip(thumbShape)
                .background(BloodRed)
                .border(1.dp, BrightCrimson.copy(alpha = 0.85f), thumbShape)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        scope.launch {
                            val next = (dragOffset.value + delta).coerceIn(0f, maxDragPx)
                            dragOffset.snapTo(next)
                        }
                    },
                    onDragStopped = {
                        scope.launch {
                            if (dragOffset.value >= maxDragPx * 0.68f) {
                                dragOffset.animateTo(maxDragPx, tween(140))
                                onCompleted()
                            } else {
                                dragOffset.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = 420f))
                            }
                        }
                    }
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextPrimary.copy(alpha = 0.55f),
                modifier = Modifier.size(16.dp).offset(x = 5.dp)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextPrimary.copy(alpha = 0.82f),
                modifier = Modifier.size(18.dp)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(20.dp).offset(x = (-5).dp)
            )
        }
    }
}
