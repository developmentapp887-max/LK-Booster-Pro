package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AudioEffectsState
import com.example.model.AudioOutputRoute
import com.example.model.AudioTrack
import com.example.model.PlaybackUiState
import com.example.ui.components.BottomTrackBar
import com.example.ui.components.PresetsBottomSheet
import com.example.ui.components.RotaryEffectKnob
import com.example.ui.components.SegmentedLevelMeter
import com.example.ui.components.TrackArtwork
import com.example.ui.components.VerticalEqSlider
import com.example.ui.components.VolumeGaugeDial
import com.example.ui.theme.LocalLkColors

enum class HomeTab {
    BOOST,
    EQUALIZER
}

@Composable
fun HomeHubScreen(
    effectsState: AudioEffectsState,
    playbackState: PlaybackUiState,
    recentTracks: List<AudioTrack>,
    onOpenDrawer: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenPlayer: () -> Unit,
    onOpenSpeedPitch: () -> Unit,
    onPlayTrack: (AudioTrack) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSyncVolume: () -> Unit,
    onVolumeBoostChange: (Int) -> Unit,
    onMasterEqToggle: (Boolean) -> Unit,
    onBassChange: (Int) -> Unit,
    onSurroundChange: (Int) -> Unit,
    onDeepBassToggle: () -> Unit,
    onBandLevelChange: (Int, Int) -> Unit,
    onApplyPreset: (String) -> Unit,
    onResetEq: () -> Unit
) {
    val lk = LocalLkColors.current
    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.BOOST) }
    var showPresetsSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onSyncVolume()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(lk.bgDeep)
            .statusBarsPadding()
    ) {
        // Top App Bar (Clean header with Menu, Boost | Equalizer tabs, Library button - NO crown icon)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.testTag("home_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = "Open navigation menu",
                    tint = lk.textPrimary
                )
            }

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopTabItem(
                    label = stringResource(R.string.tab_boost),
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    selected = selectedTab == HomeTab.BOOST,
                    onClick = { selectedTab = HomeTab.BOOST },
                    modifier = Modifier.testTag("tab_boost")
                )
                Spacer(modifier = Modifier.width(24.dp))
                TopTabItem(
                    label = stringResource(R.string.tab_equalizer),
                    icon = Icons.Rounded.Tune,
                    selected = selectedTab == HomeTab.EQUALIZER,
                    onClick = { selectedTab = HomeTab.EQUALIZER },
                    modifier = Modifier.testTag("tab_equalizer")
                )
            }

            IconButton(
                onClick = onOpenLibrary,
                modifier = Modifier.testTag("home_library_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.LibraryMusic,
                    contentDescription = "Open Music Library",
                    tint = lk.accentMint
                )
            }
        }

        HorizontalDivider(color = lk.borderSubtle.copy(alpha = 0.6f))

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
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                if (selectedTab == HomeTab.BOOST) {
                    BoostTabContent(
                        effectsState = effectsState,
                        playbackState = playbackState,
                        recentTracks = recentTracks,
                        onVolumeBoostChange = onVolumeBoostChange,
                        onPlayTrack = onPlayTrack,
                        onOpenLibrary = onOpenLibrary,
                        onOpenSpeedPitch = onOpenSpeedPitch
                    )
                } else {
                    EqualizerTabContent(
                        effectsState = effectsState,
                        isPlaying = playbackState.isPlaying,
                        onOpenPresets = { showPresetsSheet = true },
                        onMasterEqToggle = onMasterEqToggle,
                        onBassChange = onBassChange,
                        onSurroundChange = onSurroundChange,
                        onDeepBassToggle = onDeepBassToggle,
                        onBandLevelChange = onBandLevelChange,
                        onResetEq = onResetEq,
                        onOpenLibrary = onOpenLibrary
                    )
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

    if (showPresetsSheet) {
        PresetsBottomSheet(
            selectedPreset = effectsState.selectedPresetName,
            onSelectPreset = onApplyPreset,
            onResetToNormal = onResetEq,
            onDismiss = { showPresetsSheet = false }
        )
    }
}

@Composable
private fun TopTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lk = LocalLkColors.current
    val contentColor = if (selected) lk.accentMint else lk.textSecondary
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .width(72.dp)
                .height(2.5.dp)
                .background(
                    color = if (selected) lk.accentMint else lk.bgDeep,
                    shape = RoundedCornerShape(2.dp)
                )
        )
    }
}

@Composable
private fun BoostTabContent(
    effectsState: AudioEffectsState,
    playbackState: PlaybackUiState,
    recentTracks: List<AudioTrack>,
    onVolumeBoostChange: (Int) -> Unit,
    onPlayTrack: (AudioTrack) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenSpeedPitch: () -> Unit
) {
    val lk = LocalLkColors.current
    val maxBoost = if (effectsState.capabilities.loudnessEnhancerSupported || effectsState.capabilities.sessionId == 0) 200 else 100

    // Output route pills (Speaker | Wired | Bluetooth)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutputRoutePill(
            route = AudioOutputRoute.SPEAKER,
            icon = Icons.Rounded.Speaker,
            isActive = effectsState.activeRoute == AudioOutputRoute.SPEAKER,
            isConnected = true,
            modifier = Modifier.weight(1f)
        )
        OutputRoutePill(
            route = AudioOutputRoute.WIRED,
            icon = Icons.Rounded.Headphones,
            isActive = effectsState.activeRoute == AudioOutputRoute.WIRED,
            isConnected = effectsState.connectedRoutes.contains(AudioOutputRoute.WIRED),
            modifier = Modifier.weight(1f)
        )
        OutputRoutePill(
            route = AudioOutputRoute.BLUETOOTH,
            icon = Icons.Rounded.BluetoothAudio,
            isActive = effectsState.activeRoute == AudioOutputRoute.BLUETOOTH,
            isConnected = effectsState.connectedRoutes.contains(AudioOutputRoute.BLUETOOTH),
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(modifier = Modifier.height(14.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.total_volume),
            style = MaterialTheme.typography.labelMedium,
            color = lk.textSecondary
        )
        Surface(
            modifier = Modifier
                .clickable(onClick = onOpenSpeedPitch)
                .testTag("boost_speed_pitch_chip"),
            shape = RoundedCornerShape(20.dp),
            color = lk.cardSurface,
            border = BorderStroke(1.dp, lk.borderSubtle)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Speed,
                    contentDescription = null,
                    tint = lk.accentCyan,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = String.format("%.2fx • %.2fx", playbackState.speed, playbackState.pitch),
                    style = MaterialTheme.typography.labelSmall,
                    color = lk.textPrimary
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Center hero gauge flanked by dual vertical LED level meters
    val meterLevel = (effectsState.volumeBoostPercent / 200f).coerceIn(0.05f, 1f)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        SegmentedLevelMeter(
            levelFraction = meterLevel,
            isPlaying = playbackState.isPlaying,
            modifier = Modifier.height(190.dp)
        )
        VolumeGaugeDial(
            percent = effectsState.volumeBoostPercent,
            maxPercent = maxBoost,
            onPercentChange = onVolumeBoostChange
        )
        SegmentedLevelMeter(
            levelFraction = (meterLevel * 0.96f),
            isPlaying = playbackState.isPlaying,
            modifier = Modifier.height(190.dp)
        )
    }

    if (effectsState.volumeBoostPercent > 120) {
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = lk.accentGold.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, lk.accentGold.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = lk.accentGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.safe_listening_warning),
                    style = MaterialTheme.typography.bodyMedium,
                    color = lk.textPrimary
                )
            }
        }
    }

    if (effectsState.capabilities.sessionId > 0 && !effectsState.capabilities.loudnessEnhancerSupported) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Hardware LoudnessEnhancer is unsupported on this device; volume is capped at 100% system output.",
            style = MaterialTheme.typography.bodyMedium,
            color = lk.textSecondary
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Fine Volume Slider
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = "Volume level",
            tint = lk.accentMint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Slider(
            value = effectsState.volumeBoostPercent.toFloat(),
            onValueChange = { onVolumeBoostChange(it.toInt()) },
            valueRange = 0f..maxBoost.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = lk.accentMint,
                activeTrackColor = lk.accentMint,
                inactiveTrackColor = lk.meterInactive
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("volume_linear_slider")
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "${effectsState.volumeBoostPercent}%",
            style = MaterialTheme.typography.labelMedium,
            color = lk.textSecondary
        )
    }

    Spacer(modifier = Modifier.height(10.dp))

    Text(
        text = stringResource(R.string.quick_levels),
        style = MaterialTheme.typography.labelMedium,
        color = lk.textSecondary
    )
    Spacer(modifier = Modifier.height(10.dp))

    // 2x3 Quick Levels Grid (0%, 40%, 80%, 120%, 160%, MAX)
    val row1 = listOf(0 to "0%", 40 to "40%", 80 to "80%")
    val row2 = listOf(120 to "120%", 160 to "160%", maxBoost to "MAX")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        row1.forEach { (value, label) ->
            QuickLevelButton(
                label = label,
                selected = effectsState.volumeBoostPercent == value,
                onClick = { onVolumeBoostChange(value) },
                modifier = Modifier.weight(1f)
            )
        }
    }
    Spacer(modifier = Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        row2.forEach { (value, label) ->
            QuickLevelButton(
                label = label,
                selected = effectsState.volumeBoostPercent == value,
                onClick = { onVolumeBoostChange(value) },
                modifier = Modifier.weight(1f)
            )
        }
    }

    // Recently Played section (when user has played tracks locally)
    Spacer(modifier = Modifier.height(18.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "RECENTLY PLAYED",
            style = MaterialTheme.typography.labelMedium,
            color = lk.textSecondary
        )
        TextButton(onClick = onOpenLibrary) {
            Text("Browse All", color = lk.accentMint)
        }
    }

    if (recentTracks.isEmpty()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenLibrary),
            shape = RoundedCornerShape(14.dp),
            color = lk.cardSurface,
            border = BorderStroke(1.dp, lk.borderSubtle)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.LibraryMusic,
                    contentDescription = null,
                    tint = lk.accentMint
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "No recent playback yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = lk.textPrimary
                    )
                    Text(
                        text = "Tap to scan and play offline audio files on your device",
                        style = MaterialTheme.typography.bodyMedium,
                        color = lk.textSecondary
                    )
                }
            }
        }
    } else {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(recentTracks.take(10), key = { it.id }) { track ->
                Surface(
                    modifier = Modifier
                        .width(142.dp)
                        .clickable { onPlayTrack(track) },
                    shape = RoundedCornerShape(14.dp),
                    color = lk.cardSurface,
                    border = BorderStroke(1.dp, lk.borderSubtle)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        TrackArtwork(
                            artUri = track.artUri,
                            title = track.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp),
                            cornerRadius = 10.dp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = lk.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.bodyMedium,
                            color = lk.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(10.dp))
}

@Composable
private fun OutputRoutePill(
    route: AudioOutputRoute,
    icon: ImageVector,
    isActive: Boolean,
    isConnected: Boolean,
    modifier: Modifier = Modifier
) {
    val lk = LocalLkColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (isActive) lk.accentMint.copy(alpha = 0.12f) else lk.cardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) lk.accentMint else lk.borderSubtle
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = when {
                    isActive -> lk.accentMint
                    isConnected -> lk.textPrimary
                    else -> lk.textSecondary.copy(alpha = 0.55f)
                },
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = route.label,
                style = MaterialTheme.typography.labelLarge,
                color = if (isActive) lk.textPrimary else lk.textSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuickLevelButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lk = LocalLkColors.current
    Surface(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("quick_level_$label"),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) lk.accentMint.copy(alpha = 0.18f) else lk.cardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) lk.accentMint else lk.borderSubtle
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) lk.accentMint else lk.textPrimary
            )
        }
    }
}

@Composable
private fun EqualizerTabContent(
    effectsState: AudioEffectsState,
    isPlaying: Boolean,
    onOpenPresets: () -> Unit,
    onMasterEqToggle: (Boolean) -> Unit,
    onBassChange: (Int) -> Unit,
    onSurroundChange: (Int) -> Unit,
    onDeepBassToggle: () -> Unit,
    onBandLevelChange: (Int, Int) -> Unit,
    onResetEq: () -> Unit,
    onOpenLibrary: () -> Unit
) {
    val lk = LocalLkColors.current
    val caps = effectsState.capabilities

    // Top Preset Dropdown + Reset + Master Switch
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onOpenPresets)
                .testTag("eq_preset_selector"),
            shape = RoundedCornerShape(12.dp),
            color = lk.cardSurface,
            border = BorderStroke(1.dp, lk.borderSubtle)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = lk.accentMint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = effectsState.selectedPresetName,
                    style = MaterialTheme.typography.titleMedium,
                    color = lk.textPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Choose preset",
                    tint = lk.textSecondary
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = lk.cardSurface,
            border = BorderStroke(1.dp, lk.borderSubtle)
        ) {
            IconButton(
                onClick = onResetEq,
                modifier = Modifier.testTag("eq_reset_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = "Reset Equalizer",
                    tint = lk.textPrimary
                )
            }
        }

        Switch(
            checked = effectsState.masterEnabled,
            onCheckedChange = onMasterEqToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = lk.bgDeep,
                checkedTrackColor = lk.accentMint,
                uncheckedThumbColor = lk.textSecondary,
                uncheckedTrackColor = lk.cardElevated
            ),
            modifier = Modifier.testTag("eq_master_switch")
        )
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Honest device DSP status banner
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = lk.cardSurface,
        border = BorderStroke(1.dp, lk.borderSubtle.copy(alpha = 0.7f))
    ) {
        Text(
            text = caps.statusNote,
            style = MaterialTheme.typography.bodyMedium,
            color = lk.textSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Dual Rotary Knobs (Bass & Surround) flanked by LED meters
    val eqEnergy = ((effectsState.bassStrengthPercent + effectsState.surroundStrengthPercent) / 200f).coerceIn(0.15f, 1f)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        SegmentedLevelMeter(
            levelFraction = if (effectsState.masterEnabled) eqEnergy else 0f,
            isPlaying = isPlaying && effectsState.masterEnabled,
            modifier = Modifier.height(110.dp),
            segmentCount = 9
        )
        RotaryEffectKnob(
            label = "Bass",
            percent = effectsState.bassStrengthPercent,
            supported = caps.bassBoostSupported,
            enabled = effectsState.masterEnabled,
            onPercentChange = onBassChange
        )
        RotaryEffectKnob(
            label = "Surround",
            percent = effectsState.surroundStrengthPercent,
            supported = caps.virtualizerSupported,
            enabled = effectsState.masterEnabled,
            onPercentChange = onSurroundChange
        )
        SegmentedLevelMeter(
            levelFraction = if (effectsState.masterEnabled) eqEnergy * 0.92f else 0f,
            isPlaying = isPlaying && effectsState.masterEnabled,
            modifier = Modifier.height(110.dp),
            segmentCount = 9
        )
    }

    Spacer(modifier = Modifier.height(22.dp))

    // Real Hardware Equalizer Band Sliders
    if (effectsState.bands.isEmpty() || !caps.equalizerSupported) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenLibrary),
            shape = RoundedCornerShape(16.dp),
            color = lk.cardSurface,
            border = BorderStroke(1.dp, lk.borderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = lk.accentMint,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (caps.sessionId == 0) "Start Audio Playback to Bind Equalizer" else "Hardware Equalizer Unavailable",
                    style = MaterialTheme.typography.titleMedium,
                    color = lk.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (caps.sessionId == 0) {
                        "Pick a local audio file from your Library so LK Booster can read and attach your device's real EQ frequency bands."
                    } else {
                        "This device's audio driver did not expose hardware Equalizer bands."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = lk.textSecondary
                )
            }
        }
    } else {
        var bandPage by rememberSaveable { mutableIntStateOf(0) }
        val pageSize = 7
        val totalPages = ((effectsState.bands.size - 1) / pageSize) + 1
        val safePage = bandPage.coerceIn(0, (totalPages - 1).coerceAtLeast(0))
        val visibleBands = effectsState.bands.drop(safePage * pageSize).take(pageSize)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            if (totalPages > 1 && safePage > 0) {
                IconButton(onClick = { bandPage = safePage - 1 }) {
                    Text("<", style = MaterialTheme.typography.titleLarge, color = lk.accentMint)
                }
            }
            visibleBands.forEach { band ->
                VerticalEqSlider(
                    band = band,
                    enabled = effectsState.masterEnabled,
                    onLevelChange = { level -> onBandLevelChange(band.index, level) }
                )
            }
            if (totalPages > 1 && safePage < totalPages - 1) {
                IconButton(onClick = { bandPage = safePage + 1 }) {
                    Text(">", style = MaterialTheme.typography.titleLarge, color = lk.accentMint)
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // DEEP BASS pill button
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .width(180.dp)
                .clickable(enabled = effectsState.masterEnabled && caps.equalizerSupported) {
                    onDeepBassToggle()
                }
                .testTag("eq_deep_bass_button"),
            shape = RoundedCornerShape(24.dp),
            color = if (effectsState.deepBassEnabled && effectsState.masterEnabled) {
                lk.accentMint.copy(alpha = 0.18f)
            } else {
                lk.cardSurface
            },
            border = BorderStroke(
                width = 1.dp,
                color = if (effectsState.deepBassEnabled && effectsState.masterEnabled) lk.accentMint else lk.borderSubtle
            )
        ) {
            Box(
                modifier = Modifier.padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.deep_bass),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (effectsState.deepBassEnabled && effectsState.masterEnabled) lk.accentMint else lk.textPrimary
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
}
