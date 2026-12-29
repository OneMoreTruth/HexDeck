package com.example.ui.components

import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.GlassCrimsonRim
import com.example.ui.theme.GlassFallbackBottom
import com.example.ui.theme.GlassFallbackTop
import com.example.ui.theme.GlassSmokedBlack
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexSurfaceHigh
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy

/**
 * Shared geometry and motion tokens for HexDeck's gothic Liquid Glass chrome.
 */
object LiquidGlassTokens {
    val ControlVisualSize = 42.dp
    val MinTouchTarget = 48.dp
    val CapsuleGap = 8.dp
    val TopRowHeight = 52.dp
    val FloatingBarHeight = 70.dp
    val FloatingBarHorizontalInset = 12.dp
    val FloatingBarBottomMargin = 10.dp
    val TopEdgeFadeHeight = 96.dp
    val BottomEdgeFadeHeight = 116.dp
}

/**
 * Reusable gothic Liquid Glass container powered by `io.github.kyant0:backdrop:2.0.1`.
 *
 * - On Android 13 (API 33) and above: renders real-time backdrop refraction using
 *   `Modifier.drawBackdrop` with `vibrancy()`, `blur(2.dp)`, `lens(16.dp, 32.dp)`, and a
 *   smoked-black tint (~36% opacity) with a faint crimson rim.
 * - On Android 12 (API 32) and below: gracefully falls back to a higher-opacity smoked-black
 *   translucent surface with crimson rim lighting so `minSdk = 24` stays supported without crashing.
 *
 * IMPORTANT: Must always be placed as a sibling of the composable carrying `Modifier.layerBackdrop(backdrop)`,
 * never as a child inside it.
 */
@Composable
fun LiquidGlassBackdropSurface(
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    surfaceTint: Color = GlassSmokedBlack,
    rimAccent: Color = GlassCrimsonRim,
    blurRadius: Dp = 2.dp,
    refractionHeight: Dp = 16.dp,
    refractionAmount: Dp = 32.dp,
    elevation: Dp = 16.dp,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val supportsLiquidLens = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    val rimBrush = remember(rimAccent) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to rimAccent.copy(alpha = 0.44f),
                0.35f to AntiqueBorder.copy(alpha = 0.55f),
                0.78f to Color.White.copy(alpha = 0.06f),
                1.0f to rimAccent.copy(alpha = 0.24f)
            )
        )
    }

    val surfaceModifier = if (supportsLiquidLens) {
        Modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.65f),
                spotColor = BloodRed.copy(alpha = 0.25f)
            )
            .drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    vibrancy()
                    blur(blurRadius.toPx())
                    lens(refractionHeight.toPx(), refractionAmount.toPx())
                },
                onDrawSurface = {
                    drawRect(surfaceTint)
                }
            )
            .border(width = 1.dp, brush = rimBrush, shape = shape)
    } else {
        // Pre-Android 13 fallback: smoked-black translucent surface (no RuntimeShader lens crash)
        val fallbackBrush = remember {
            Brush.verticalGradient(colors = listOf(GlassFallbackTop, GlassFallbackBottom))
        }
        Modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.65f),
                spotColor = BloodRed.copy(alpha = 0.22f)
            )
            .clip(shape)
            .background(fallbackBrush)
            .border(width = 1.dp, brush = rimBrush, shape = shape)
    }

    Box(
        modifier = modifier.then(surfaceModifier),
        contentAlignment = contentAlignment,
        content = content
    )
}

/**
 * Floating rounded-square (10dp) Liquid Glass button backed by a sibling [Backdrop]
 * for back arrows, search buttons, and top bar actions.
 */
@Composable
fun LiquidGlassFloatingIconButton(
    backdrop: Backdrop,
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = TextPrimary,
    showBadgeDot: Boolean = false,
    badgeColor: Color = BrightCrimson,
    iconSize: Dp = 20.dp
) {
    val reduceMotion = rememberReduceMotionEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.94f else 1f,
        animationSpec = if (reduceMotion) tween(0) else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "floating_glass_btn_scale"
    )
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(LiquidGlassTokens.MinTouchTarget)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 24.dp, color = BrightCrimson),
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassBackdropSurface(
            backdrop = backdrop,
            shape = shape,
            elevation = if (pressed) 14.dp else 10.dp,
            refractionHeight = 12.dp,
            refractionAmount = 24.dp,
            modifier = Modifier
                .size(LiquidGlassTokens.ControlVisualSize)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
        ) {
            BadgedBox(
                badge = {
                    if (showBadgeDot) {
                        Badge(
                            containerColor = badgeColor,
                            modifier = Modifier.size(7.dp)
                        )
                    }
                }
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}

/**
 * Smoked-black Liquid Glass search input bar with faint crimson rim and live backdrop refraction.
 * Must be placed as a sibling of the composable carrying `Modifier.layerBackdrop(backdrop)`.
 */
@Composable
fun LiquidGlassSearchField(
    backdrop: Backdrop,
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = "Search cards, lore, rarities...",
    modifier: Modifier = Modifier,
    onSearchAction: (() -> Unit)? = null
) {
    val focusManager = LocalFocusManager.current
    val shape = RoundedCornerShape(10.dp)

    LiquidGlassBackdropSurface(
        backdrop = backdrop,
        shape = shape,
        surfaceTint = Color(0xFF0B0809).copy(alpha = 0.42f),
        rimAccent = if (query.isNotEmpty()) BrightCrimson else GlassCrimsonRim,
        blurRadius = 2.dp,
        refractionHeight = 16.dp,
        refractionAmount = 32.dp,
        elevation = 16.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextSecondary,
                            fontSize = 14.sp
                        ),
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = TextPrimary,
                        fontSize = 14.sp
                    ),
                    cursorBrush = SolidColor(BrightCrimson),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            onSearchAction?.invoke()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("liquid_glass_search_input")
                )
            }

            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.testTag("liquid_glass_search_clear")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(HexSurfaceHigh.copy(alpha = 0.85f))
                            .border(1.dp, BrightCrimson.copy(alpha = 0.45f), RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search",
                            tint = TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            } else {
                IconButton(
                    onClick = {
                        focusManager.clearFocus()
                        onSearchAction?.invoke()
                    },
                    modifier = Modifier.testTag("liquid_glass_search_submit")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(BloodRed.copy(alpha = 0.85f))
                            .border(1.dp, BrightCrimson.copy(alpha = 0.45f), RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = TextPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Live state entry for a [LiquidGlassBottomSheet] hoisted into the app-level [LiquidGlassSheetHost].
 * Using Compose mutable states allows reactive updates (e.g., chip selection, counters) while hoisted.
 */
class LiquidGlassSheetEntry(
    val id: Any,
    title: String,
    subtitle: String?,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    var title by mutableStateOf(title)
    var subtitle by mutableStateOf(subtitle)
    var onDismiss by mutableStateOf(onDismiss)
    var content by mutableStateOf(content)
}

/**
 * Root-level overlay registry for [LiquidGlassBottomSheet] instances so modal sheets always render
 * above floating top bars and the Liquid Glass bottom navigation bar with zero overlap.
 */
class LiquidGlassSheetHostState {
    internal val activeSheets = mutableStateListOf<LiquidGlassSheetEntry>()
    val isShowing: Boolean get() = activeSheets.isNotEmpty()

    internal fun attach(entry: LiquidGlassSheetEntry) {
        if (activeSheets.none { it.id == entry.id }) {
            activeSheets.add(entry)
        }
    }

    internal fun detach(id: Any) {
        activeSheets.removeAll { it.id == id }
    }
}

val LocalLiquidGlassSheetHost = compositionLocalOf<LiquidGlassSheetHostState?> { null }

/**
 * Renders all active hoisted [LiquidGlassBottomSheet] entries above floating chrome as a direct
 * sibling of the root [Backdrop] layer so live Liquid Glass refraction continues to work seamlessly.
 */
@Composable
fun LiquidGlassSheetHost(
    state: LiquidGlassSheetHostState,
    backdrop: Backdrop,
    modifier: Modifier = Modifier
) {
    state.activeSheets.forEach { entry ->
        LiquidGlassBottomSheetOverlay(
            backdrop = backdrop,
            title = entry.title,
            subtitle = entry.subtitle,
            onDismiss = entry.onDismiss,
            modifier = modifier,
            content = entry.content
        )
    }
}

/**
 * Reusable Liquid Glass bottom sheet for short forms & confirmations.
 *
 * When rendered inside [CryptDeckApp] where [LocalLiquidGlassSheetHost] is provided, the sheet
 * automatically portals above the floating top bar and Liquid Glass bottom navigation bar so no
 * navigation chrome can ever overlap its buttons. Inside standalone `Dialog` windows (where the
 * local host is null), it renders inline using the provided sibling [backdrop].
 */
@Composable
fun LiquidGlassBottomSheet(
    backdrop: Backdrop,
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val host = LocalLiquidGlassSheetHost.current
    if (host != null) {
        val entry = remember {
            LiquidGlassSheetEntry(
                id = Any(),
                title = title,
                subtitle = subtitle,
                onDismiss = onDismiss,
                content = content
            )
        }
        SideEffect {
            entry.title = title
            entry.subtitle = subtitle
            entry.onDismiss = onDismiss
            entry.content = content
        }
        DisposableEffect(host, entry) {
            host.attach(entry)
            onDispose { host.detach(entry.id) }
        }
    } else {
        LiquidGlassBottomSheetOverlay(
            backdrop = backdrop,
            title = title,
            subtitle = subtitle,
            onDismiss = onDismiss,
            modifier = modifier,
            content = content
        )
    }
}

@Composable
private fun LiquidGlassBottomSheetOverlay(
    backdrop: Backdrop,
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    BackHandler(onBack = onDismiss)
    val sheetShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .padding(top = 24.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        LiquidGlassBackdropSurface(
            backdrop = backdrop,
            shape = sheetShape,
            surfaceTint = Color(0xFF0B0809).copy(alpha = 0.64f),
            rimAccent = BrightCrimson.copy(alpha = 0.45f),
            blurRadius = 2.dp,
            refractionHeight = 16.dp,
            refractionAmount = 32.dp,
            elevation = 24.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(TextSecondary.copy(alpha = 0.42f))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = PirataOneFontFamily,
                                color = TextPrimary
                            )
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close sheet",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = content
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

enum class ScrollEdgePosition {
    TOP, BOTTOM
}

enum class ScrollEdgeStyle {
    SOFT, HARD
}

/**
 * Respects system animator-duration accessibility setting ("Remove animations" / Reduce Motion).
 */
@Composable
fun rememberReduceMotionEnabled(): Boolean {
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
 * Smoked-black gothic glass surface modifier used when a sibling Backdrop is not in scope.
 */
fun Modifier.liquidGlassSurface(
    shape: Shape = RoundedCornerShape(10.dp),
    accentTint: Color? = null,
    isProminent: Boolean = false,
    pressed: Boolean = false,
    elevation: Dp = 12.dp,
    glassAlpha: Float = 0.72f
): Modifier = composed {
    val fillBrush = remember(accentTint, isProminent, pressed, glassAlpha) {
        val pressLift = if (pressed) 0.10f else 0f
        when {
            accentTint != null && isProminent -> Brush.verticalGradient(
                colors = listOf(
                    accentTint.copy(alpha = (0.85f + pressLift).coerceAtMost(0.96f)),
                    accentTint.copy(alpha = (0.65f + pressLift).coerceAtMost(0.90f))
                )
            )
            accentTint != null -> Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF22171A).copy(alpha = (glassAlpha + 0.10f + pressLift).coerceAtMost(0.92f)),
                    accentTint.copy(alpha = (0.20f + pressLift * 0.5f).coerceAtMost(0.40f)),
                    Color(0xFF0F090B).copy(alpha = (glassAlpha + 0.14f).coerceAtMost(0.92f))
                )
            )
            else -> Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF22171A).copy(alpha = (glassAlpha + 0.08f + pressLift).coerceAtMost(0.90f)),
                    Color(0xFF150E10).copy(alpha = (glassAlpha + pressLift * 0.5f).coerceAtMost(0.88f)),
                    Color(0xFF0B0809).copy(alpha = (glassAlpha + 0.14f).coerceAtMost(0.92f))
                )
            )
        }
    }

    val rimBrush = remember(accentTint, isProminent, pressed) {
        val accentEdge = accentTint ?: BrightCrimson
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to accentEdge.copy(alpha = if (pressed || isProminent) 0.50f else 0.34f),
                0.40f to AntiqueBorder.copy(alpha = 0.52f),
                0.80f to Color.White.copy(alpha = 0.06f),
                1.0f to accentEdge.copy(alpha = 0.22f)
            )
        )
    }

    this
        .shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = Color.Black.copy(alpha = 0.58f),
            spotColor = BloodRed.copy(alpha = 0.24f)
        )
        .clip(shape)
        .background(fillBrush)
        .border(width = 1.dp, brush = rimBrush, shape = shape)
        .drawWithContent {
            drawContent()
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.White.copy(alpha = if (pressed) 0.14f else 0.07f),
                        0.38f to Color.Transparent,
                        1.0f to Color.Transparent
                    )
                )
            )
        }
}

/**
 * Rounded-square gothic glass icon button (guaranteed 48dp touch target).
 */
@Composable
fun LiquidGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = TextPrimary,
    accentGlassTint: Color? = null,
    isProminent: Boolean = false,
    showBadgeDot: Boolean = false,
    badgeColor: Color = BrightCrimson,
    iconSize: Dp = 20.dp
) {
    val reduceMotion = rememberReduceMotionEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.94f else 1f,
        animationSpec = if (reduceMotion) tween(0) else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glass_icon_scale"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(LiquidGlassTokens.MinTouchTarget)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 24.dp, color = accentGlassTint ?: BrightCrimson),
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(LiquidGlassTokens.ControlVisualSize)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .liquidGlassSurface(
                    shape = RoundedCornerShape(10.dp),
                    accentTint = accentGlassTint,
                    isProminent = isProminent,
                    pressed = pressed,
                    elevation = if (pressed) 14.dp else 10.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            BadgedBox(
                badge = {
                    if (showBadgeDot) {
                        Badge(
                            containerColor = badgeColor,
                            modifier = Modifier.size(7.dp)
                        )
                    }
                }
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}

@Composable
fun LiquidGlassCapsuleGroup(
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 6.dp,
    backdrop: Backdrop? = null,
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    if (backdrop != null) {
        LiquidGlassBackdropSurface(
            backdrop = backdrop,
            shape = shape,
            refractionHeight = 12.dp,
            refractionAmount = 24.dp,
            elevation = 10.dp,
            modifier = modifier.height(LiquidGlassTokens.ControlVisualSize)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = horizontalPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    } else {
        Row(
            modifier = modifier
                .height(LiquidGlassTokens.ControlVisualSize)
                .liquidGlassSurface(shape = shape, elevation = 10.dp)
                .padding(horizontal = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content
        )
    }
}

@Composable
fun LiquidGlassCapsuleDivider(
    modifier: Modifier = Modifier,
    height: Dp = 18.dp
) {
    Box(
        modifier = modifier
            .width(1.dp)
            .height(height)
            .background(GlassCrimsonRim.copy(alpha = 0.28f))
    )
}

@Composable
fun ScrollEdgeEffect(
    edge: ScrollEdgePosition,
    modifier: Modifier = Modifier,
    height: Dp = if (edge == ScrollEdgePosition.TOP) LiquidGlassTokens.TopEdgeFadeHeight else LiquidGlassTokens.BottomEdgeFadeHeight,
    style: ScrollEdgeStyle = ScrollEdgeStyle.SOFT,
    baseColor: Color = HexBackground
) {
    val brush = remember(edge, style, baseColor) {
        val stops = if (style == ScrollEdgeStyle.SOFT) {
            if (edge == ScrollEdgePosition.TOP) {
                arrayOf(
                    0.0f to baseColor.copy(alpha = 0.86f),
                    0.42f to baseColor.copy(alpha = 0.52f),
                    0.76f to baseColor.copy(alpha = 0.16f),
                    1.0f to Color.Transparent
                )
            } else {
                arrayOf(
                    0.0f to Color.Transparent,
                    0.35f to baseColor.copy(alpha = 0.22f),
                    0.72f to baseColor.copy(alpha = 0.65f),
                    1.0f to baseColor.copy(alpha = 0.90f)
                )
            }
        } else {
            if (edge == ScrollEdgePosition.TOP) {
                arrayOf(
                    0.0f to baseColor.copy(alpha = 0.94f),
                    0.65f to baseColor.copy(alpha = 0.68f),
                    1.0f to Color.Transparent
                )
            } else {
                arrayOf(
                    0.0f to Color.Transparent,
                    0.35f to baseColor.copy(alpha = 0.72f),
                    1.0f to baseColor.copy(alpha = 0.95f)
                )
            }
        }
        Brush.verticalGradient(colorStops = stops)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(brush)
    )
}
