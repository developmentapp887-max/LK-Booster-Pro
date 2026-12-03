package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EqBandUi
import com.example.ui.theme.LocalLkColors
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun VolumeGaugeDial(
    percent: Int,
    maxPercent: Int = 200,
    onPercentChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    dialSize: Dp = 230.dp
) {
    val lk = LocalLkColors.current
    val safeMax = maxPercent.coerceAtLeast(100)
    val fraction = (percent.toFloat() / safeMax.toFloat()).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .size(dialSize)
            .testTag("volume_gauge_dial")
            .pointerInput(safeMax) {
                detectTapGestures { offset ->
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val newFraction = angleToFraction(offset, center)
                    onPercentChange((newFraction * safeMax).roundToInt())
                }
            }
            .pointerInput(safeMax) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val newFraction = angleToFraction(change.position, center)
                    onPercentChange((newFraction * safeMax).roundToInt())
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = size.minDimension / 2f - 10.dp.toPx()
            val innerCircleRadius = outerRadius - 22.dp.toPx()
            val startAngleDeg = 135f
            val sweepTotalDeg = 270f
            val totalTicks = 56
            val activeTicks = (fraction * totalTicks).roundToInt()

            // Inner dark circular pad
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(lk.cardElevated, lk.cardSurface),
                    center = center,
                    radius = innerCircleRadius
                ),
                radius = innerCircleRadius,
                center = center
            )
            drawCircle(
                color = lk.borderSubtle.copy(alpha = 0.7f),
                radius = innerCircleRadius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Radial tick marks
            val tickInnerR = outerRadius - 11.dp.toPx()
            val tickOuterR = outerRadius + 2.dp.toPx()
            for (i in 0..totalTicks) {
                val tickProgress = i.toFloat() / totalTicks
                val angleRad = Math.toRadians((startAngleDeg + tickProgress * sweepTotalDeg).toDouble())
                val cosA = cos(angleRad).toFloat()
                val sinA = sin(angleRad).toFloat()
                val p1 = Offset(center.x + tickInnerR * cosA, center.y + tickInnerR * sinA)
                val p2 = Offset(center.x + tickOuterR * cosA, center.y + tickOuterR * sinA)

                val isActive = i <= activeTicks && percent > 0
                val tickColor = if (isActive) {
                    when {
                        tickProgress <= 0.50f -> lk.accentMint
                        tickProgress <= 0.78f -> lk.accentCyan
                        else -> lk.accentGold
                    }
                } else {
                    lk.meterInactive
                }

                drawLine(
                    color = tickColor,
                    start = p1,
                    end = p2,
                    strokeWidth = if (i % 7 == 0) 3.dp.toPx() else 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Active progress arc ring
            val arcRadius = innerCircleRadius + 8.dp.toPx()
            val arcTopLeft = Offset(center.x - arcRadius, center.y - arcRadius)
            val arcSize = Size(arcRadius * 2f, arcRadius * 2f)

            drawArc(
                color = lk.meterInactive,
                startAngle = startAngleDeg,
                sweepAngle = sweepTotalDeg,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
            )

            if (fraction > 0f) {
                val activeSweep = fraction * sweepTotalDeg
                val arcColor = when {
                    percent <= 100 -> lk.accentMint
                    percent <= 160 -> lk.accentCyan
                    else -> lk.accentGold
                }
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to lk.accentMint,
                        0.5f to lk.accentCyan,
                        1.0f to arcColor,
                        center = center
                    ),
                    startAngle = startAngleDeg,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Interactive knob thumb
            val thumbAngleRad = Math.toRadians((startAngleDeg + fraction * sweepTotalDeg).toDouble())
            val thumbCenter = Offset(
                center.x + arcRadius * cos(thumbAngleRad).toFloat(),
                center.y + arcRadius * sin(thumbAngleRad).toFloat()
            )
            drawCircle(
                color = lk.accentCyan.copy(alpha = 0.35f),
                radius = 12.dp.toPx(),
                center = thumbCenter
            )
            drawCircle(
                color = lk.accentMint,
                radius = 7.dp.toPx(),
                center = thumbCenter
            )
            drawCircle(
                color = Color.White,
                radius = 3.dp.toPx(),
                center = thumbCenter
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (percent >= 200) "MAX" else "$percent%",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = when {
                    percent > 140 -> lk.accentGold
                    percent > 100 -> lk.accentCyan
                    else -> lk.textPrimary
                }
            )
            val statusLabel = when {
                percent == 0 -> "Muted"
                percent <= 100 -> "System Volume"
                else -> "Loudness +${percent - 100}%"
            }
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (percent > 100) lk.accentMint else lk.textSecondary
            )
        }
    }
}

@Composable
fun RotaryEffectKnob(
    label: String,
    percent: Int,
    supported: Boolean,
    enabled: Boolean,
    onPercentChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    knobSize: Dp = 118.dp
) {
    val lk = LocalLkColors.current
    val effectiveFraction = if (supported && enabled) (percent / 100f).coerceIn(0f, 1f) else 0f

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(knobSize)
                .testTag("rotary_knob_${label.lowercase()}")
                .pointerInput(supported, enabled) {
                    if (!supported) return@pointerInput
                    detectTapGestures { offset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val f = angleToFraction(offset, center)
                        onPercentChange((f * 100f).roundToInt())
                    }
                }
                .pointerInput(supported, enabled) {
                    if (!supported) return@pointerInput
                    detectDragGestures { change, _ ->
                        change.consume()
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val f = angleToFraction(change.position, center)
                        onPercentChange((f * 100f).roundToInt())
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerR = size.minDimension / 2f - 6.dp.toPx()
                val innerR = outerR - 14.dp.toPx()
                val startAngle = 135f
                val sweepTotal = 270f
                val ticks = 36
                val activeTicks = (effectiveFraction * ticks).roundToInt()

                drawCircle(
                    color = lk.cardSurface,
                    radius = innerR,
                    center = center
                )
                drawCircle(
                    color = lk.borderSubtle,
                    radius = innerR,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )

                for (i in 0..ticks) {
                    val prog = i.toFloat() / ticks
                    val rad = Math.toRadians((startAngle + prog * sweepTotal).toDouble())
                    val cosA = cos(rad).toFloat()
                    val sinA = sin(rad).toFloat()
                    val p1 = Offset(center.x + (innerR + 3.dp.toPx()) * cosA, center.y + (innerR + 3.dp.toPx()) * sinA)
                    val p2 = Offset(center.x + outerR * cosA, center.y + outerR * sinA)
                    val tickActive = i <= activeTicks && percent > 0 && supported && enabled
                    drawLine(
                        color = if (tickActive) {
                            if (prog < 0.5f) lk.accentMint else lk.accentCyan
                        } else {
                            lk.meterInactive
                        },
                        start = p1,
                        end = p2,
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                if (supported) {
                    val thumbRad = Math.toRadians((startAngle + effectiveFraction * sweepTotal).toDouble())
                    val thumbPos = Offset(
                        center.x + (innerR + 1.dp.toPx()) * cos(thumbRad).toFloat(),
                        center.y + (innerR + 1.dp.toPx()) * sin(thumbRad).toFloat()
                    )
                    drawCircle(
                        color = (if (enabled) lk.accentCyan else lk.textSecondary).copy(alpha = 0.35f),
                        radius = 8.dp.toPx(),
                        center = thumbPos
                    )
                    drawCircle(
                        color = if (enabled) lk.accentMint else lk.textSecondary,
                        radius = 4.5.dp.toPx(),
                        center = thumbPos
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (!supported) "N/A" else "+$percent%",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                    color = if (supported && enabled) lk.textPrimary else lk.textSecondary
                )
                Text(
                    text = if (!supported) "Unsupported" else label,
                    style = MaterialTheme.typography.labelSmall,
                    color = lk.textSecondary
                )
            }
        }
    }
}

@Composable
fun SegmentedLevelMeter(
    levelFraction: Float,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    segmentCount: Int = 14
) {
    val lk = LocalLkColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "vu_meter")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "vu_pulse"
    )

    val effectiveLevel = if (isPlaying) {
        (levelFraction * pulse).coerceIn(0.08f, 1f)
    } else {
        levelFraction.coerceIn(0f, 1f)
    }
    val litCount = (effectiveLevel * segmentCount).roundToInt()

    Column(
        modifier = modifier
            .width(18.dp)
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.Bottom),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (idx in (segmentCount - 1) downTo 0) {
            val isLit = idx < litCount
            val segFraction = idx.toFloat() / segmentCount.toFloat()
            val color = when {
                !isLit -> lk.meterInactive
                segFraction < 0.55f -> lk.accentMint
                segFraction < 0.85f -> lk.accentCyan
                else -> lk.accentGold
            }
            Box(
                modifier = Modifier
                    .width(16.dp)
                    .height(6.dp)
                    .background(color = color, shape = RoundedCornerShape(2.dp))
            )
        }
    }
}

@Composable
fun VerticalEqSlider(
    band: EqBandUi,
    enabled: Boolean,
    onLevelChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val lk = LocalLkColors.current
    val range = (band.maxMb - band.minMb).coerceAtLeast(1)
    val fraction = ((band.levelMb - band.minMb).toFloat() / range.toFloat()).coerceIn(0f, 1f)
    val dbValue = band.levelMb / 100f

    Column(
        modifier = modifier.width(44.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (dbValue >= 0f) "+${dbValue.roundToInt()}" else "${dbValue.roundToInt()}",
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled && band.levelMb != 0) lk.accentMint else lk.textSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(175.dp)
                .testTag("eq_band_slider_${band.index}")
                .pointerInput(band.minMb, band.maxMb, enabled) {
                    if (!enabled) return@pointerInput
                    detectTapGestures { offset ->
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        val newFrac = (1f - (offset.y / h)).coerceIn(0f, 1f)
                        val level = (band.minMb + newFrac * range).roundToInt()
                        onLevelChange(level)
                    }
                }
                .pointerInput(band.minMb, band.maxMb, enabled) {
                    if (!enabled) return@pointerInput
                    detectDragGestures { change, _ ->
                        change.consume()
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        val newFrac = (1f - (change.position.y / h)).coerceIn(0f, 1f)
                        val level = (band.minMb + newFrac * range).roundToInt()
                        onLevelChange(level)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val trackWidth = 4.dp.toPx()
                val centerX = size.width / 2f
                val topPad = 10.dp.toPx()
                val bottomPad = size.height - 10.dp.toPx()
                val usableHeight = (bottomPad - topPad).coerceAtLeast(1f)
                val zeroY = topPad + usableHeight * 0.5f
                val thumbY = bottomPad - (fraction * usableHeight)

                // Track background
                drawRoundRect(
                    color = lk.meterInactive,
                    topLeft = Offset(centerX - trackWidth / 2f, topPad),
                    size = Size(trackWidth, usableHeight),
                    cornerRadius = CornerRadius(trackWidth / 2f)
                )

                // Center 0dB marker
                drawLine(
                    color = lk.borderSubtle,
                    start = Offset(centerX - 8.dp.toPx(), zeroY),
                    end = Offset(centerX + 8.dp.toPx(), zeroY),
                    strokeWidth = 1.dp.toPx()
                )

                // Active bar from zeroY to thumbY
                val activeTop = minOf(zeroY, thumbY)
                val activeHeight = kotlin.math.abs(zeroY - thumbY)
                if (activeHeight > 1f) {
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = if (enabled) listOf(lk.accentMint, lk.accentCyan) else listOf(lk.textSecondary, lk.textSecondary)
                        ),
                        topLeft = Offset(centerX - trackWidth / 2f, activeTop),
                        size = Size(trackWidth, activeHeight),
                        cornerRadius = CornerRadius(trackWidth / 2f)
                    )
                }

                // Thumb glow + circle
                drawCircle(
                    color = (if (enabled) lk.accentMint else lk.textSecondary).copy(alpha = 0.28f),
                    radius = 12.dp.toPx(),
                    center = Offset(centerX, thumbY)
                )
                drawCircle(
                    color = if (enabled) lk.accentMint else lk.textSecondary,
                    radius = 8.dp.toPx(),
                    center = Offset(centerX, thumbY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 5.dp.toPx(),
                    center = Offset(centerX, thumbY)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = band.label,
            style = MaterialTheme.typography.labelSmall,
            color = lk.textSecondary
        )
    }
}

private fun angleToFraction(touch: Offset, center: Offset): Float {
    val dx = touch.x - center.x
    val dy = touch.y - center.y
    var deg = (atan2(dy, dx) * 180.0 / PI).toFloat()
    if (deg < 0f) deg += 360f
    // Map [135..360] -> [0..225] and [0..45] -> [225..270]
    val relative = when {
        deg >= 135f -> deg - 135f
        deg <= 45f -> deg + 225f
        // Dead zone at bottom (45..135): snap to nearest endpoint
        deg < 90f -> 270f
        else -> 0f
    }
    return (relative / 270f).coerceIn(0f, 1f)
}
