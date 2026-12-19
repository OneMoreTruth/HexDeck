package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Spark(
    val angle: Float,
    val speed: Float,
    val radius: Float,
    val useSecondary: Boolean
)

@Composable
fun ParticleBurst(
    triggerKey: Any,
    color: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    val progress = remember(triggerKey) { Animatable(0f) }
    val sparks = remember(triggerKey) {
        val rng = Random(triggerKey.hashCode())
        List(22) {
            Spark(
                angle = rng.nextFloat() * (2f * PI.toFloat()),
                speed = 0.25f + rng.nextFloat() * 0.65f,
                radius = 2.5f + rng.nextFloat() * 4.5f,
                useSecondary = rng.nextBoolean()
            )
        }
    }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 850, easing = LinearOutSlowInEasing)
        )
    }

    Canvas(modifier = modifier) {
        val t = progress.value
        if (t <= 0f || t >= 1f) return@Canvas
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxDist = size.minDimension * 0.72f
        val alpha = (1f - t).coerceIn(0f, 1f)

        sparks.forEach { s ->
            val d = maxDist * s.speed * t
            val x = cx + cos(s.angle) * d
            val y = cy + sin(s.angle) * d
            drawCircle(
                color = (if (s.useSecondary) secondaryColor else color).copy(alpha = alpha),
                radius = s.radius * (1f - t * 0.4f),
                center = Offset(x, y)
            )
        }
    }
}
