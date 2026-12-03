package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalLkColors

@Composable
fun EdgeLightingOverlay(
    enabled: Boolean,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val lk = LocalLkColors.current
    val transition = rememberInfiniteTransition(label = "edge_lighting")
    val alphaAnim by transition.animateFloat(
        initialValue = if (isPlaying) 0.25f else 0.15f,
        targetValue = if (isPlaying) 0.75f else 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isPlaying) 900 else 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "edge_alpha"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val strokeWidth = 4.dp.toPx()
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    lk.accentMint.copy(alpha = alphaAnim),
                    lk.accentCyan.copy(alpha = alphaAnim),
                    lk.accentGold.copy(alpha = alphaAnim * 0.8f),
                    lk.accentMint.copy(alpha = alphaAnim)
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            ),
            topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f),
            size = Size(size.width - strokeWidth, size.height - strokeWidth),
            cornerRadius = CornerRadius(18.dp.toPx()),
            style = Stroke(width = strokeWidth)
        )
    }
}
