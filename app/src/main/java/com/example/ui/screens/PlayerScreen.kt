package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AudioTrack
import com.example.model.PlaybackUiState
import com.example.model.PlaylistUi
import com.example.model.RepeatModeOption
import com.example.ui.components.AddToPlaylistBottomSheet
import com.example.ui.components.TrackArtwork
import com.example.ui.components.formatDuration
import com.example.ui.theme.LocalLkColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    playbackState: PlaybackUiState,
    favoriteIds: Set<Long>,
    playlists: List<PlaylistUi>,
    onBack: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSpeedPitch: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddToPlaylist: (Long, Long) -> Unit,
    onCreatePlaylistAndAdd: (String, Long) -> Unit,
    onJumpToQueueIndex: (Int) -> Unit,
    onDismissError: () -> Unit
) {
    val lk = LocalLkColors.current
    val track = playbackState.currentTrack
    var showQueueSheet by remember { mutableStateOf(false) }
    var trackForPlaylistSheet by remember { mutableStateOf<AudioTrack?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(lk.bgDeep)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("player_back_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Minimize player",
                    tint = lk.textPrimary
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "NOW PLAYING",
                    style = MaterialTheme.typography.labelMedium,
                    color = lk.accentMint
                )
                Text(
                    text = track?.album ?: "Offline Audio",
                    style = MaterialTheme.typography.bodyMedium,
                    color = lk.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = { showQueueSheet = true },
                modifier = Modifier.testTag("player_queue_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                    contentDescription = "Playing queue",
                    tint = lk.textPrimary
                )
            }
        }

        if (track == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.LibraryMusic,
                        contentDescription = null,
                        tint = lk.accentMint,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "No Track Loaded",
                        style = MaterialTheme.typography.headlineMedium,
                        color = lk.textPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Select a song from your local Music Library to start playback.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = lk.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = onOpenLibrary,
                        colors = ButtonDefaults.buttonColors(containerColor = lk.accentMint)
                    ) {
                        Text("Open Music Library", color = lk.bgDeep)
                    }
                }
            }
        } else {
            val isFavorite = favoriteIds.contains(track.id)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (playbackState.errorMessage != null) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .clickable(onClick = onDismissError),
                            shape = RoundedCornerShape(12.dp),
                            color = lk.accentDanger.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, lk.accentDanger)
                        ) {
                            Text(
                                text = playbackState.errorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = lk.textPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Large Album Art
                    TrackArtwork(
                        artUri = track.artUri,
                        title = track.title,
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .aspectRatio(1f),
                        cornerRadius = 24.dp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Title, Artist & Favorite
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = lk.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = track.artist,
                                style = MaterialTheme.typography.titleMedium,
                                color = lk.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onToggleFavorite(track.id) },
                            modifier = Modifier.testTag("player_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (isFavorite) "Remove favorite" else "Favorite track",
                                tint = if (isFavorite) lk.accentMint else lk.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Seek bar
                    val totalMs = playbackState.durationMs.coerceAtLeast(1L)
                    val posMs = playbackState.positionMs.coerceIn(0L, totalMs)
                    Slider(
                        value = posMs.toFloat(),
                        onValueChange = { onSeekTo(it.toLong()) },
                        valueRange = 0f..totalMs.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = lk.accentMint,
                            activeTrackColor = lk.accentMint,
                            inactiveTrackColor = lk.meterInactive
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("player_seek_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatDuration(posMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = lk.textSecondary
                        )
                        Text(
                            text = formatDuration(totalMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = lk.textSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Transport Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onToggleShuffle,
                            modifier = Modifier.testTag("player_shuffle_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = "Shuffle",
                                tint = if (playbackState.shuffleEnabled) lk.accentMint else lk.textSecondary
                            )
                        }
                        IconButton(
                            onClick = onSkipPrevious,
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("player_prev_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous track",
                                tint = lk.textPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Surface(
                            modifier = Modifier.size(68.dp),
                            shape = CircleShape,
                            color = lk.accentMint
                        ) {
                            IconButton(
                                onClick = onTogglePlayPause,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("player_play_pause_button")
                            ) {
                                Icon(
                                    imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                                    tint = lk.bgDeep,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onSkipNext,
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("player_next_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Next track",
                                tint = lk.textPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        IconButton(
                            onClick = onCycleRepeat,
                            modifier = Modifier.testTag("player_repeat_button")
                        ) {
                            Icon(
                                imageVector = if (playbackState.repeatMode == RepeatModeOption.ONE) {
                                    Icons.Rounded.RepeatOne
                                } else {
                                    Icons.Rounded.Repeat
                                },
                                contentDescription = "Repeat mode",
                                tint = if (playbackState.repeatMode != RepeatModeOption.OFF) lk.accentMint else lk.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Bottom Tools Bar: Equalizer, Speed & Pitch, Add to Playlist
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PlayerQuickTool(
                            icon = Icons.Rounded.Tune,
                            label = "Equalizer",
                            onClick = onOpenEqualizer,
                            modifier = Modifier.weight(1f)
                        )
                        PlayerQuickTool(
                            icon = Icons.Rounded.Speed,
                            label = String.format("%.2fx", playbackState.speed),
                            onClick = onOpenSpeedPitch,
                            modifier = Modifier.weight(1f)
                        )
                        PlayerQuickTool(
                            icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                            label = "Playlist",
                            onClick = { trackForPlaylistSheet = track },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (showQueueSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQueueSheet = false },
            containerColor = lk.cardSurface,
            contentColor = lk.textPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Up Next Queue (${playbackState.queue.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = lk.textPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (playbackState.queue.isEmpty()) {
                    Text(
                        text = "Queue is empty.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = lk.textSecondary,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(playbackState.queue) { index, item ->
                            val isCurrent = index == playbackState.currentQueueIndex
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onJumpToQueueIndex(index)
                                        showQueueSheet = false
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isCurrent) lk.accentMint.copy(alpha = 0.14f) else lk.cardElevated
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TrackArtwork(
                                        artUri = item.artUri,
                                        title = item.title,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isCurrent) lk.accentMint else lk.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.artist,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = lk.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = formatDuration(item.durationMs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = lk.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    trackForPlaylistSheet?.let { t ->
        AddToPlaylistBottomSheet(
            track = t,
            playlists = playlists,
            onSelectPlaylist = { pid -> onAddToPlaylist(pid, t.id) },
            onCreateAndAdd = { name -> onCreatePlaylistAndAdd(name, t.id) },
            onDismiss = { trackForPlaylistSheet = null }
        )
    }
}

@Composable
private fun PlayerQuickTool(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lk = LocalLkColors.current
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = lk.cardSurface,
        border = BorderStroke(1.dp, lk.borderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = lk.accentMint)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = lk.textPrimary)
        }
    }
}
