package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AshGray
import com.example.ui.theme.Obsidian
import com.example.ui.theme.ZincBorder

/**
 * Clean artwork placeholder slot inside each card.
 * Stock generated illustrations have been removed so custom card artwork can be dropped in cleanly.
 */
@Composable
fun CardArtworkPlaceholder(
    accentColor: Color,
    isLocked: Boolean = false,
    isCompact: Boolean = false,
    assetHint: String? = null,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isLocked) ZincBorder else accentColor.copy(alpha = 0.35f)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Obsidian.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .border(1.dp, borderColor, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = borderColor.copy(alpha = 0.25f)
            drawLine(stroke, Offset(0f, 0f), Offset(size.width, size.height), strokeWidth = 1f)
            drawLine(stroke, Offset(size.width, 0f), Offset(0f, size.height), strokeWidth = 1f)
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isLocked) Icons.Outlined.Lock else Icons.Outlined.Image,
                contentDescription = if (isLocked) "Locked card slot" else "Card artwork slot",
                tint = if (isLocked) Color(0xFF52525B) else accentColor.copy(alpha = 0.7f),
                modifier = Modifier.size(if (isCompact) 22.dp else 36.dp)
            )
            if (!isCompact && !isLocked) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "ART SLOT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = AshGray.copy(alpha = 0.75f),
                        fontSize = 9.sp,
                        letterSpacing = 1.6.sp
                    )
                )
                if (!assetHint.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = assetHint,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = AshGray.copy(alpha = 0.48f),
                            fontSize = 8.sp
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}
