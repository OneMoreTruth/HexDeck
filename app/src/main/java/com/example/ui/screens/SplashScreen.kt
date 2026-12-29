package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.example.ui.components.FastDrawableImage
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.HeroGradientMid
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexSurface
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Animated gothic launch splash screen showcasing the HEXDECK crest.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val logoScale = remember { Animatable(0.86f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, tween(durationMillis = 500, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(1f, tween(durationMillis = 700, easing = FastOutSlowInEasing))
        }
        delay(260)
        textAlpha.animateTo(1f, tween(durationMillis = 460, easing = FastOutSlowInEasing))
        delay(1000)
        onFinished()
    }

    val medallionShape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        HeroGradientMid.copy(alpha = 0.72f),
                        Color(0xFF1A070A),
                        HexBackground
                    )
                )
            )
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(204.dp)
                    .graphicsLayer {
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                        alpha = logoAlpha.value
                    }
                    .shadow(
                        elevation = 24.dp,
                        shape = medallionShape,
                        ambientColor = BloodRed,
                        spotColor = BrightCrimson
                    )
                    .clip(medallionShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(TextPrimary, Color(0xFFDAD0C0))
                        )
                    )
                    .border(
                        width = 2.dp,
                        brush = Brush.verticalGradient(listOf(TarnishedGold, BrightCrimson)),
                        shape = medallionShape
                    )
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                FastDrawableImage(
                    resId = R.drawable.hexdeck_logo,
                    contentDescription = "HEXDECK Logo",
                    maxWidthPx = 512,
                    preferRgb565 = false,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { alpha = textAlpha.value }
            ) {
                Text(
                    text = "HEXDECK",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = PirataOneFontFamily,
                        fontSize = 44.sp,
                        letterSpacing = 3.sp,
                        color = TextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(HexSurface.copy(alpha = 0.85f))
                        .border(1.dp, TarnishedGold.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "HORROR TRADING CARD GAME",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TarnishedGold,
                            letterSpacing = 2.2.sp,
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}
