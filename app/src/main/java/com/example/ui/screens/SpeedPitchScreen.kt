package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.PlaybackUiState
import com.example.ui.components.BottomTrackBar
import com.example.ui.theme.LocalLkColors
import kotlin.math.ln
import kotlin.math.roundToInt

@Composable
fun SpeedPitchScreen(
    playbackState: PlaybackUiState,
    independentPitchSupported: Boolean,
    onBack: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit,
    onResetSpeed: () -> Unit,
    onResetPitch: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit
) {
    val lk = LocalLkColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(lk.bgDeep)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("speed_pitch_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = lk.textPrimary
                )
            }
            Text(
                text = "Speed & Pitch",
                style = MaterialTheme.typography.titleLarge,
                color = lk.textPrimary
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Playback Speed Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = lk.cardSurface,
                    border = BorderStroke(1.dp, lk.borderSubtle)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Speed,
                                    contentDescription = null,
                                    tint = lk.accentMint
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Playback Speed",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = lk.textPrimary
                                )
                            }
                            Text(
                                text = String.format("%.2fx", playbackState.speed),
                                style = MaterialTheme.typography.titleLarge,
                                color = lk.accentMint
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Slider(
                            value = playbackState.speed,
                            onValueChange = { raw ->
                                val stepped = (raw * 20f).roundToInt() / 20f
                                onSpeedChange(stepped)
                            },
                            valueRange = 0.5f..2.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = lk.accentMint,
                                activeTrackColor = lk.accentMint,
                                inactiveTrackColor = lk.meterInactive
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("speed_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { preset ->
                                val selected = kotlin.math.abs(playbackState.speed - preset) < 0.02f
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onSpeedChange(preset) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) lk.accentMint.copy(alpha = 0.16f) else lk.cardElevated,
                                    border = BorderStroke(1.dp, if (selected) lk.accentMint else lk.borderSubtle)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${preset}x",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) lk.accentMint else lk.textPrimary
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = onResetSpeed,
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("reset_speed_button")
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = lk.accentMint)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset Speed (1.0x)", color = lk.accentMint)
                        }
                    }
                }

                // Independent Pitch Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = lk.cardSurface,
                    border = BorderStroke(1.dp, lk.borderSubtle)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        val semitones = (12.0 * ln(playbackState.pitch.toDouble().coerceAtLeast(0.25)) / ln(2.0)).roundToInt()
                        val stLabel = if (semitones > 0) "+$semitones st" else "$semitones st"

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = lk.accentCyan
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Audio Pitch",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = lk.textPrimary
                                )
                            }
                            Text(
                                text = String.format("%.2fx (%s)", playbackState.pitch, stLabel),
                                style = MaterialTheme.typography.titleMedium,
                                color = lk.accentCyan
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (independentPitchSupported) {
                                "Independent time-stretching pitch control powered by Media3 ExoPlayer SonicAudioProcessor."
                            } else {
                                "Independent pitch shifting is not available on the current playback engine."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = lk.textSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Slider(
                            value = playbackState.pitch,
                            onValueChange = { raw ->
                                val stepped = (raw * 20f).roundToInt() / 20f
                                onPitchChange(stepped)
                            },
                            enabled = independentPitchSupported,
                            valueRange = 0.5f..2.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = lk.accentCyan,
                                activeTrackColor = lk.accentCyan,
                                inactiveTrackColor = lk.meterInactive
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pitch_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                0.79f to "-4 st",
                                1.0f to "Normal",
                                1.26f to "+4 st"
                            ).forEach { (preset, label) ->
                                val selected = kotlin.math.abs(playbackState.pitch - preset) < 0.03f
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(enabled = independentPitchSupported) { onPitchChange(preset) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) lk.accentCyan.copy(alpha = 0.16f) else lk.cardElevated,
                                    border = BorderStroke(1.dp, if (selected) lk.accentCyan else lk.borderSubtle)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) lk.accentCyan else lk.textPrimary
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = onResetPitch,
                            enabled = independentPitchSupported,
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("reset_pitch_button")
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = lk.accentCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset Pitch (1.0x)", color = lk.accentCyan)
                        }
                    }
                }
            }
        }

        BottomTrackBar(
            playbackState = playbackState,
            onOpenLibrary = onOpenLibrary,
            onOpenPlayer = onOpenPlayer,
            onTogglePlayPause = onTogglePlayPause,
            onSkipNext = onSkipNext
        )
    }
}
