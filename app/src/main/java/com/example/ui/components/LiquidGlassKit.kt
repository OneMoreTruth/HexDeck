package com.example.ui.components

import android.content.Context
import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HorrorCard
import com.example.model.PlayerProfile
import com.example.model.formatCount
import com.example.ui.theme.Accent
import com.example.ui.theme.GlassButtonTextDark
import com.example.ui.theme.GlassCanvas
import com.example.ui.theme.GlassDivider
import com.example.ui.theme.GlassFallback
import com.example.ui.theme.GlassSheetContainer
import com.example.ui.theme.RingCollectionColor
import com.example.ui.theme.RingLevelColor
import com.example.ui.theme.RingWinRateColor
import com.example.ui.theme.TextSecondary
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

val LocalHazeState = compositionLocalOf<HazeState> {
    error("LocalHazeState not provided")
}

val LocalGlassTint = compositionLocalOf { 0.12f }

val LocalGlassTintSetter = compositionLocalOf<(Float) -> Unit> { {} }

val LocalReduceMotion = compositionLocalOf { false }

val LocalBackdropOverride = compositionLocalOf<(Int?) -> Unit> { {} }

object GlassPreferences {
    private const val PREFS_NAME = "hexdeck_prefs"
    private const val KEY_GLASS_TINT = "glass_tint_alpha"
    const val DEFAULT_TINT = 0.12f
    const val MIN_TINT = 0.04f
    const val MAX_TINT = 0.40f

    fun loadTint(context: Context): Float {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getFloat(KEY_GLASS_TINT, DEFAULT_TINT).coerceIn(MIN_TINT, MAX_TINT)
    }

    fun saveTint(context: Context, tint: Float) {
        val clamped = tint.coerceIn(MIN_TINT, MAX_TINT)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_GLASS_TINT, clamped)
            .apply()
    }
}

@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }
}

/**
 * Full-screen blurred and saturated key-art backdrop.
 * Must be placed as a sibling behind screen content (never wrapping screen content).
 */
@Composable
fun Backdrop(
    art: Painter,
    haze: HazeState,
    reduceMotion: Boolean = LocalReduceMotion.current,
    modifier: Modifier = Modifier
) {
    val saturationFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(2.2f) })
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .hazeSource(haze)
            .background(GlassCanvas)
    ) {
        Crossfade(
            targetState = art,
            animationSpec = if (reduceMotion) snap() else tween(500),
            label = "backdrop_art"
        ) { painter ->
            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(55.dp),
                contentScale = ContentScale.Crop,
                colorFilter = saturationFilter
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f))
        )
    }
}

/**
 * Full-screen pre-blurred and saturated key-art backdrop.
 * Uses DrawableBitmapCache to decode & blur a tiny 72px texture once off-thread,
 * rendering a single cached quad (<0.2ms/frame) instead of live 55dp RenderEffect blur.
 */
@Composable
fun BackdropResource(
    @DrawableRes artResId: Int,
    haze: HazeState,
    reduceMotion: Boolean = LocalReduceMotion.current,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val initial = remember(artResId) { DrawableBitmapCache.getCachedBackdrop(artResId) }
    val blurredBitmap by produceState(initialValue = initial, key1 = artResId) {
        val cached = DrawableBitmapCache.getCachedBackdrop(artResId)
        if (cached != null) {
            value = cached
        } else {
            val loaded = DrawableBitmapCache.loadBlurredBackdrop(context, artResId)
            if (loaded != null) {
                value = loaded
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GlassCanvas)
    ) {
        Crossfade(
            targetState = blurredBitmap,
            animationSpec = if (reduceMotion) snap() else tween(380),
            label = "backdrop_res_art"
        ) { bmp ->
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.Medium,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

private val DefaultGlassBorderBrush = Brush.verticalGradient(
    listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.08f))
)

private val GlassFillBrushCache = ConcurrentHashMap<Long, Brush>()
private val GlassBaseDark = Color(0xFF1A1018)

private fun cachedGlassFillBrush(tint: Float, tintColor: Color): Brush {
    val quantizedTint = (tint * 100f).roundToInt().coerceIn(0, 100)
    val cacheKey = (tintColor.value.toLong() shl 8) xor quantizedTint.toLong()
    return GlassFillBrushCache.getOrPut(cacheKey) {
        val isCustomDarkTint = tintColor != Color.White
        val base = GlassBaseDark.copy(alpha = if (isCustomDarkTint) 0.18f else 0.24f)
        if (isCustomDarkTint) {
            Brush.verticalGradient(
                colors = listOf(
                    tintColor.copy(alpha = (tint * 1.05f).coerceIn(0f, 0.94f)).compositeOver(base),
                    tintColor.copy(alpha = (tint * 0.92f).coerceIn(0f, 0.90f)).compositeOver(base)
                )
            )
        } else {
            val topAlpha = (tint * 1.32f).coerceIn(0.05f, 0.52f)
            val midAlpha = tint.coerceIn(0.04f, 0.42f)
            val bottomAlpha = (tint * 0.78f).coerceIn(0.03f, 0.36f)
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = topAlpha).compositeOver(base),
                    Color.White.copy(alpha = midAlpha).compositeOver(base),
                    Color.White.copy(alpha = bottomAlpha).compositeOver(base)
                )
            )
        }
    }
}

/**
 * High-performance Liquid Glass surface modifier.
 * Because the screen backdrop behind all content is already pre-blurred, rendering a
 * single pre-composited frosted gradient + bright top-edge border preserves the exact
 * Liquid Glass look & live tint slider (4%-40%) with ZERO per-frame RenderEffect blur
 * overdraw and zero per-recomposition Brush allocations.
 */
fun Modifier.glass(
    haze: HazeState,
    shape: Shape = RoundedCornerShape(28.dp),
    tint: Float = 0.12f,
    tintColor: Color = Color.White,
    borderBrush: Brush = DefaultGlassBorderBrush
): Modifier {
    val fillBrush = cachedGlassFillBrush(tint, tintColor)
    return clip(shape)
        .background(fillBrush, shape)
        .border(1.dp, borderBrush, shape)
}

/**
 * Composable helper that reads LocalHazeState and LocalGlassTint automatically.
 */
@Composable
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(28.dp),
    tintOverride: Float? = null,
    tintColor: Color = Color.White,
    borderBrush: Brush = DefaultGlassBorderBrush
): Modifier {
    val haze = LocalHazeState.current
    val tint = tintOverride ?: LocalGlassTint.current
    return this.glass(
        haze = haze,
        shape = shape,
        tint = tint,
        tintColor = tintColor,
        borderBrush = borderBrush
    )
}

data class Tab(
    val label: String,
    val icon: ImageVector,
    val badgeCount: Int = 0,
    val testTag: String = ""
)

@Composable
fun GlassTabBar(
    tabs: List<Tab>,
    selected: Int,
    haze: HazeState,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    tint: Float = LocalGlassTint.current,
    reduceMotion: Boolean = LocalReduceMotion.current
) {
    BoxWithConstraints(
        modifier = modifier
            .navigationBarsPadding()
            .padding(12.dp)
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .height(66.dp)
            .glass(haze = haze, shape = CircleShape, tint = tint)
            .padding(5.dp)
            .testTag("glass_tab_bar")
    ) {
        val w = maxWidth / tabs.size.coerceAtLeast(1)
        if (selected in tabs.indices) {
            val targetX = w * selected
            val x by animateDpAsState(
                targetValue = targetX,
                animationSpec = if (reduceMotion) snap() else spring(
                    dampingRatio = 0.7f,
                    stiffness = 380f
                ),
                label = "glass_tab_lens"
            )
            Box(
                modifier = Modifier
                    .offset(x = x)
                    .width(w)
                    .fillMaxHeight()
                    .background(Color.White.copy(alpha = 0.18f), CircleShape)
                    .border(
                        width = 0.75.dp,
                        brush = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.12f))
                        ),
                        shape = CircleShape
                    )
            )
        }
        Row(Modifier.fillMaxSize()) {
            tabs.forEachIndexed { i, t ->
                val isSelected = i == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .selectable(
                            selected = isSelected,
                            role = Role.Tab,
                            onClick = { onSelect(i) }
                        )
                        .then(if (t.testTag.isNotEmpty()) Modifier.testTag(t.testTag) else Modifier),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box {
                            Icon(
                                imageVector = t.icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.78f),
                                modifier = Modifier.size(22.dp)
                            )
                            if (t.badgeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 7.dp, y = (-3).dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Accent)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = t.label,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.78f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

fun formatCompactCurrency(amount: Int): String = when {
    amount >= 1_000_000 -> String.format(Locale.US, "%.1fM", amount / 1_000_000f)
    amount >= 10_000 -> String.format(Locale.US, "%.1fK", amount / 1_000f)
    else -> formatCount(amount)
}

/**
 * Standard Liquid Glass screen header:
 * Large 34sp bold title on the left; coins/shards glass capsule + round glass avatar (opens Profile) on the right.
 * No back buttons on tab screens.
 */
@Composable
fun GlassHeader(
    title: String,
    coins: Int,
    shards: Int,
    username: String,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    profileBadgeCount: Int = 0,
    onCurrencyClick: (() -> Unit)? = null,
    haze: HazeState = LocalHazeState.current,
    tint: Float = LocalGlassTint.current
) {
    val initial = remember(username) {
        username.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "H"
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.85).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .glass(haze = haze, shape = CircleShape, tint = tint)
                    .then(
                        if (onCurrencyClick != null) {
                            Modifier.clickable(
                                role = Role.Button,
                                onClick = onCurrencyClick
                            )
                        } else Modifier
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .semantics {
                        contentDescription = "$coins coins, $shards soul shards"
                    }
                    .testTag("header_currency_capsule"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(RingCollectionColor)
                    )
                    Text(
                        text = formatCompactCurrency(coins),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "◆",
                        color = Color(0xFFA678C8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = formatCompactCurrency(shards),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .glass(haze = haze, shape = CircleShape, tint = tint)
                    .clickable(
                        role = Role.Button,
                        onClick = onProfileClick
                    )
                    .semantics {
                        contentDescription = if (profileBadgeCount > 0) {
                            "Profile, $profileBadgeCount alerts"
                        } else {
                            "Profile"
                        }
                    }
                    .testTag("header_profile_avatar"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                if (profileBadgeCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Accent)
                    )
                }
            }
        }
    }
}

@Composable
fun Segmented(
    options: List<String>,
    selected: String,
    haze: HazeState = LocalHazeState.current,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    tint: Float = LocalGlassTint.current
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .glass(haze = haze, shape = CircleShape, tint = tint)
            .padding(3.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color.White.copy(alpha = 0.22f) else Color.Transparent)
                    .then(
                        if (isSelected) {
                            Modifier.border(
                                0.75.dp,
                                Color.White.copy(alpha = 0.35f),
                                CircleShape
                            )
                        } else Modifier
                    )
                    .selectable(
                        selected = isSelected,
                        role = Role.Tab,
                        onClick = { onSelect(option) }
                    )
                    .testTag("segmented_${option.lowercase().replace(" ", "_")}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.78f),
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun Ring(
    progress: Float,
    color: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    Column(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "$value $label"
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(76.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                progress = { clamped },
                modifier = Modifier.fillMaxSize(),
                color = color,
                strokeWidth = 9.dp,
                trackColor = Color.White.copy(alpha = 0.14f),
                strokeCap = StrokeCap.Round
            )
            Text(
                text = value,
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ProgressRingsPanel(
    player: PlayerProfile,
    ownedUniqueCount: Int,
    totalCatalogCount: Int,
    modifier: Modifier = Modifier,
    haze: HazeState = LocalHazeState.current,
    tint: Float = LocalGlassTint.current
) {
    val progress = player.progression
    val xpRemaining = if (progress.xpToNextLevel <= 0) {
        "Max level"
    } else {
        "${formatCount(progress.xpToNextLevel)} XP to go"
    }
    val collectionFraction = if (totalCatalogCount > 0) {
        ownedUniqueCount.toFloat() / totalCatalogCount.toFloat()
    } else 0f
    val totalMatches = player.wins + player.losses
    val winRateFloat = if (totalMatches > 0) player.wins.toFloat() / totalMatches.toFloat() else 0f
    val winRatePercent = (winRateFloat * 100f).toInt()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .glass(haze = haze, shape = RoundedCornerShape(28.dp), tint = tint)
            .padding(horizontal = 12.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.Top
    ) {
        Ring(
            progress = progress.progressFraction,
            color = RingLevelColor,
            value = "${progress.level}",
            label = xpRemaining,
            modifier = Modifier.weight(1f)
        )
        Ring(
            progress = collectionFraction,
            color = RingCollectionColor,
            value = "$ownedUniqueCount",
            label = "of $totalCatalogCount cards",
            modifier = Modifier.weight(1f)
        )
        Ring(
            progress = winRateFloat,
            color = RingWinRateColor,
            value = "$winRatePercent%",
            label = "win rate",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun GlassSectionHeading(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 24.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.2).sp
        )
        trailing?.invoke()
    }
}

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    haze: HazeState = LocalHazeState.current,
    tint: Float = LocalGlassTint.current,
    tintColor: Color = Color.White,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .glass(haze = haze, shape = shape, tint = tint, tintColor = tintColor)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun GlassGroupedList(
    modifier: Modifier = Modifier,
    haze: HazeState = LocalHazeState.current,
    tint: Float = LocalGlassTint.current,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .glass(haze = haze, shape = RoundedCornerShape(28.dp), tint = tint)
            .padding(horizontal = 18.dp, vertical = 4.dp),
        content = content
    )
}

@Composable
fun GlassListRow(
    title: String,
    trailingText: String? = null,
    subtitle: String? = null,
    showDividerAbove: Boolean = false,
    showChevron: Boolean = true,
    accentTextColor: Color = TextSecondary,
    leadingIcon: ImageVector? = null,
    leadingTint: Color = Color.White,
    badgeCount: Int = 0,
    onClick: (() -> Unit)? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (showDividerAbove) {
        HorizontalDivider(color = GlassDivider, thickness = 1.dp)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        role = Role.Button,
                        onClick = onClick
                    )
                } else Modifier
            )
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = leadingTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = TextSecondary,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Accent)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$badgeCount",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (trailingContent != null) {
                trailingContent()
            } else {
                if (!trailingText.isNullOrBlank()) {
                    Text(
                        text = trailingText,
                        color = accentTextColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (showChevron && onClick != null) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Primary Liquid Glass button: crisp white pill with #111111 text, 48dp min height.
 */
@Composable
fun GlassPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reduceMotion && pressed && enabled) 0.96f else 1f,
        animationSpec = tween(90),
        label = "primary_btn_scale"
    )
    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (enabled) 1f else 0.45f)
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = GlassButtonTextDark),
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 22.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = GlassButtonTextDark,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            color = GlassButtonTextDark,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Accent Liquid Glass button: #E3263F tinted capsule with bright top edge and white text.
 */
@Composable
fun GlassAccentButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reduceMotion && pressed && enabled) 0.96f else 1f,
        animationSpec = tween(90),
        label = "accent_btn_scale"
    )
    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (enabled) 1f else 0.45f)
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(Accent.copy(alpha = 0.85f))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.14f))
                ),
                shape = CircleShape
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 22.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Translucent glass capsule button / chip with 48dp minimum touch height.
 */
@Composable
fun GlassCapsuleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    accentColor: Color? = null,
    textColor: Color = Color.White,
    leadingIcon: ImageVector? = null,
    haze: HazeState = LocalHazeState.current,
    tint: Float = LocalGlassTint.current
) {
    val bgTint = when {
        selected && accentColor != null -> accentColor.copy(alpha = 0.34f)
        selected -> Color.White.copy(alpha = 0.24f)
        else -> Color.Transparent
    }
    val borderBrush = when {
        selected && accentColor != null -> Brush.verticalGradient(
            listOf(accentColor.copy(alpha = 0.9f), accentColor.copy(alpha = 0.45f))
        )
        selected -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.72f), Color.White.copy(alpha = 0.25f))
        )
        else -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.08f))
        )
    }
    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .heightIn(min = 48.dp)
            .glass(haze = haze, shape = CircleShape, tint = tint, borderBrush = borderBrush)
            .background(bgTint, CircleShape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (selected && accentColor != null) accentColor else textColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            color = textColor,
            fontSize = 14.sp,
            fontWeight = if (selected || textColor != Color.White) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private val GlassCardShape = RoundedCornerShape(16.dp)
private val GlassCardBottomScrim = Brush.verticalGradient(
    listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f))
)

/**
 * Liquid Glass 5:7 trading card tile:
 * - 16dp rounded corners
 * - 1.5dp rarity-colored outline
 * - Missing cards rendered at 35% opacity
 * - Picked cards (Battle) highlighted with a crisp 3dp white outline
 * - Decodes downsampled RGB_565 bitmaps off-thread via FastDrawableImage for 60/120fps scrolling
 */
@Composable
fun GlassCardTile(
    card: HorrorCard,
    isOwned: Boolean,
    ownedCount: Int = 0,
    isPicked: Boolean = false,
    isWishlisted: Boolean = false,
    isNew: Boolean = false,
    badgeText: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rarityColor = card.rarity.color
    val artRes = card.artResId
    val contentAlpha = if (isOwned) 1f else 0.35f
    val fallbackBrush = remember(rarityColor, isOwned) {
        Brush.linearGradient(
            colors = listOf(
                rarityColor.copy(alpha = 0.65f * contentAlpha),
                Color(0xFF120A12).copy(alpha = contentAlpha)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(5f / 7f)
            .then(
                if (isPicked) {
                    Modifier.border(3.dp, Color.White, GlassCardShape)
                } else {
                    Modifier.border(1.5.dp, rarityColor.copy(alpha = contentAlpha), GlassCardShape)
                }
            )
            .clip(GlassCardShape)
            .background(fallbackBrush)
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .semantics {
                contentDescription = buildString {
                    append(card.name)
                    append(", ")
                    append(card.rarity.displayName)
                    if (isOwned) {
                        if (ownedCount > 1) append(", owned $ownedCount")
                        else append(", owned")
                    } else {
                        append(", not collected")
                    }
                    if (isPicked) append(", selected for battle")
                }
            }
            .testTag("glass_card_${card.id}")
    ) {
        if (artRes != null) {
            FastDrawableImage(
                resId = artRes,
                contentDescription = null,
                maxWidthPx = 320,
                preferRgb565 = true,
                alpha = contentAlpha,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Text(
                    text = card.name,
                    color = Color.White.copy(alpha = contentAlpha),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (ownedCount > 1) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.72f))
                    .border(0.75.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "x$ownedCount",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else if (isNew) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(Accent)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "NEW",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (isWishlisted) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Bookmark,
                    contentDescription = "Wishlisted",
                    tint = RingCollectionColor,
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        if (!badgeText.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(GlassCardBottomScrim)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeText,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Interactive 3D-tilting art frame for Card and Pack detail sheets.
 * Tilts up to 12 degrees along X/Y axes while dragged, respecting "Remove animations".
 */
@Composable
fun TiltArt(
    art: Painter,
    description: String,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 5f / 7f,
    contentScale: ContentScale = ContentScale.Fit,
    reduceMotion: Boolean = LocalReduceMotion.current
) {
    var tilt by remember { mutableStateOf(Offset.Zero) }
    val animX by animateFloatAsState(
        targetValue = if (reduceMotion) 0f else tilt.x * 24f,
        animationSpec = if (reduceMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tilt_y"
    )
    val animY by animateFloatAsState(
        targetValue = if (reduceMotion) 0f else -tilt.y * 24f,
        animationSpec = if (reduceMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tilt_x"
    )

    Image(
        painter = art,
        contentDescription = description,
        contentScale = contentScale,
        modifier = modifier
            .fillMaxWidth(0.70f)
            .aspectRatio(aspectRatio)
            .pointerInput(reduceMotion) {
                if (!reduceMotion) {
                    detectDragGestures(
                        onDragEnd = { tilt = Offset.Zero },
                        onDragCancel = { tilt = Offset.Zero }
                    ) { change, _ ->
                        change.consume()
                        tilt = Offset(
                            x = (change.position.x / size.width - 0.5f).coerceIn(-0.5f, 0.5f),
                            y = (change.position.y / size.height - 0.5f).coerceIn(-0.5f, 0.5f)
                        )
                    }
                }
            }
            .graphicsLayer {
                rotationY = animX
                rotationX = animY
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(18.dp))
    )
}

/**
 * Async-decoded TiltArt overload so detail sheets open immediately without main-thread JPEG stalls.
 */
@Composable
fun TiltArtResource(
    @DrawableRes resId: Int,
    description: String,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 5f / 7f,
    contentScale: ContentScale = ContentScale.Fit,
    preferRgb565: Boolean = false,
    reduceMotion: Boolean = LocalReduceMotion.current
) {
    var tilt by remember { mutableStateOf(Offset.Zero) }
    val animX by animateFloatAsState(
        targetValue = if (reduceMotion) 0f else tilt.x * 24f,
        animationSpec = if (reduceMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tilt_res_y"
    )
    val animY by animateFloatAsState(
        targetValue = if (reduceMotion) 0f else -tilt.y * 24f,
        animationSpec = if (reduceMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tilt_res_x"
    )

    FastDrawableImage(
        resId = resId,
        contentDescription = description,
        maxWidthPx = 800,
        preferRgb565 = preferRgb565,
        contentScale = contentScale,
        modifier = modifier
            .fillMaxWidth(0.70f)
            .aspectRatio(aspectRatio)
            .pointerInput(reduceMotion) {
                if (!reduceMotion) {
                    detectDragGestures(
                        onDragEnd = { tilt = Offset.Zero },
                        onDragCancel = { tilt = Offset.Zero }
                    ) { change, _ ->
                        change.consume()
                        tilt = Offset(
                            x = (change.position.x / size.width - 0.5f).coerceIn(-0.5f, 0.5f),
                            y = (change.position.y / size.height - 0.5f).coerceIn(-0.5f, 0.5f)
                        )
                    }
                }
            }
            .graphicsLayer {
                rotationY = animX
                rotationX = animY
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(18.dp))
    )
}

/**
 * Sheet container color & shape constants matching the Liquid Glass spec.
 */
object LiquidSheetDefaults {
    val ContainerColor: Color = GlassSheetContainer
    val Shape: Shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
}

/**
 * Helper provider for previews or root shell.
 */
@Composable
fun ProvideLiquidGlassLocals(
    hazeState: HazeState,
    glassTint: Float,
    reduceMotion: Boolean,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalHazeState provides hazeState,
        LocalGlassTint provides glassTint,
        LocalReduceMotion provides reduceMotion,
        content = content
    )
}
