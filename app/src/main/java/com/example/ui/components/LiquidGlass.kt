package com.example.ui.components

import android.provider.Settings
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AgedBrass
import com.example.ui.theme.HexBackground
import com.example.ui.theme.TextPrimary

/**
 * Shared geometry and motion tokens for HexDeck's iOS 26-inspired Liquid Glass navigation chrome.
 */
object LiquidGlassTokens {
    val ControlVisualSize = 42.dp
    val MinTouchTarget = 48.dp
    val CapsuleGap = 8.dp
    val TopRowHeight = 52.dp
    val FloatingBarHeight = 62.dp
    val FloatingBarHorizontalInset = 12.dp
    val FloatingBarBottomMargin = 10.dp
    val TopEdgeFadeHeight = 106.dp
    val BottomEdgeFadeHeight = 112.dp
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
 * Translucent Liquid Glass surface with:
 * - soft floating drop shadow for lift
 * - refractive multi-stop obsidian glass fill (or optional accent-tinted prominent fill)
 * - inner top specular highlight sheen + subtle bottom lens return
 * - thin gradient rim-light stroke brightest along the top edge
 */
fun Modifier.liquidGlassSurface(
    shape: Shape = CircleShape,
    accentTint: Color? = null,
    isProminent: Boolean = false,
    pressed: Boolean = false,
    elevation: Dp = 12.dp,
    glassAlpha: Float = 0.62f
): Modifier = composed {
    val fillBrush = remember(accentTint, isProminent, pressed, glassAlpha) {
        val pressLift = if (pressed) 0.12f else 0f
        when {
            accentTint != null && isProminent -> Brush.verticalGradient(
                colors = listOf(
                    accentTint.copy(alpha = (0.78f + pressLift).coerceAtMost(0.96f)),
                    accentTint.copy(alpha = (0.52f + pressLift).coerceAtMost(0.85f))
                )
            )
            accentTint != null -> Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF282423).copy(alpha = (glassAlpha + 0.10f + pressLift).coerceAtMost(0.90f)),
                    accentTint.copy(alpha = (0.20f + pressLift * 0.5f).coerceAtMost(0.38f)),
                    Color(0xFF141212).copy(alpha = (glassAlpha + 0.14f).coerceAtMost(0.88f))
                )
            )
            else -> Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF2D2A29).copy(alpha = (glassAlpha + 0.08f + pressLift).coerceAtMost(0.88f)),
                    Color(0xFF191717).copy(alpha = (glassAlpha + pressLift * 0.5f).coerceAtMost(0.84f)),
                    Color(0xFF111010).copy(alpha = (glassAlpha + 0.12f).coerceAtMost(0.88f))
                )
            )
        }
    }

    val rimBrush = remember(accentTint, isProminent, pressed) {
        val topAlpha = if (pressed) 0.46f else 0.30f
        val accentEdge = accentTint ?: AgedBrass
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = if (isProminent) 0.52f else topAlpha),
                0.35f to accentEdge.copy(alpha = if (isProminent) 0.38f else 0.16f),
                0.78f to Color.White.copy(alpha = 0.06f),
                1.0f to Color.White.copy(alpha = if (pressed) 0.22f else 0.14f)
            )
        )
    }

    this
        .shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = Color.Black.copy(alpha = 0.48f),
            spotColor = Color.Black.copy(alpha = 0.52f)
        )
        .clip(shape)
        .background(fillBrush)
        .border(width = 0.85.dp, brush = rimBrush, shape = shape)
        .drawWithContent {
            drawContent()
            // Top-edge specular sheen simulating curved glass refraction
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.White.copy(alpha = if (pressed) 0.18f else 0.11f),
                        0.38f to Color.White.copy(alpha = if (pressed) 0.06f else 0.025f),
                        0.6f to Color.Transparent
                    )
                )
            )
            // Subtle bottom rim bounce light
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.72f to Color.Transparent,
                        1.0f to Color.White.copy(alpha = if (pressed) 0.09f else 0.045f)
                    )
                )
            )
            // Press shimmer sweep
            if (pressed) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.25f),
                        radius = size.maxDimension * 0.72f
                    )
                )
            }
        }
}

/**
 * Circular Liquid Glass icon control with a guaranteed 48dp touch target,
 * gentle spring press scale, optional badge dot, and monochrome contrast.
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
    badgeColor: Color = AgedBrass,
    iconSize: Dp = 20.dp
) {
    val reduceMotion = rememberReduceMotionEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 1.07f else 1f,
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
                indication = ripple(bounded = false, radius = 24.dp, color = accentGlassTint ?: AgedBrass),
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
                    shape = CircleShape,
                    accentTint = accentGlassTint,
                    isProminent = isProminent,
                    pressed = pressed,
                    elevation = if (pressed) 16.dp else 10.dp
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

/**
 * Shared Liquid Glass capsule container for grouping related navigation bar controls.
 */
@Composable
fun LiquidGlassCapsuleGroup(
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 4.dp,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .height(LiquidGlassTokens.ControlVisualSize)
            .liquidGlassSurface(shape = CircleShape, elevation = 10.dp)
            .padding(horizontal = horizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        content = content
    )
}

/**
 * Faint vertical hairline separating grouped icons inside a shared Liquid Glass capsule.
 */
@Composable
fun LiquidGlassCapsuleDivider(
    modifier: Modifier = Modifier,
    height: Dp = 18.dp
) {
    Box(
        modifier = modifier
            .width(0.75.dp)
            .height(height)
            .background(Color.White.copy(alpha = 0.14f))
    )
}

/**
 * Soft or hard scroll-edge fade gradient placed behind floating glass navigation controls
 * so scrolled artwork dissolves smoothly beneath plain titles and glass buttons.
 * Not a solid header bar and has no hairline divider.
 */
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
                    0.0f to baseColor.copy(alpha = 0.88f),
                    0.38f to baseColor.copy(alpha = 0.62f),
                    0.72f to baseColor.copy(alpha = 0.22f),
                    1.0f to Color.Transparent
                )
            } else {
                arrayOf(
                    0.0f to Color.Transparent,
                    0.30f to baseColor.copy(alpha = 0.26f),
                    0.68f to baseColor.copy(alpha = 0.70f),
                    1.0f to baseColor.copy(alpha = 0.92f)
                )
            }
        } else {
            if (edge == ScrollEdgePosition.TOP) {
                arrayOf(
                    0.0f to baseColor.copy(alpha = 0.94f),
                    0.65f to baseColor.copy(alpha = 0.72f),
                    1.0f to Color.Transparent
                )
            } else {
                arrayOf(
                    0.0f to Color.Transparent,
                    0.35f to baseColor.copy(alpha = 0.74f),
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
