package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AudioTrack
import com.example.model.PlaybackUiState
import com.example.model.PlaylistUi
import com.example.ui.components.BottomTrackBar
import com.example.ui.components.PlaylistNameDialog
import com.example.ui.components.TrackArtwork
import com.example.ui.components.formatDuration
import com.example.ui.theme.LocalLkColors

@Composable
fun PlaylistsScreen(
    allTracks: List<AudioTrack>,
    playlists: List<PlaylistUi>,
    favoriteIds: Set<Long>,
    playbackState: PlaybackUiState,
    onBack: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onRenamePlaylist: (Long, String) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onRemoveTrackFromPlaylist: (Long, Long) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onPlayTrack: (AudioTrack, List<AudioTrack>) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit
) {
    val lk = LocalLkColors.current
    val tracksById = remember(allTracks) { allTracks.associateBy { it.id } }
    val favoriteTracks = remember(allTracks, favoriteIds) {
        allTracks.filter { favoriteIds.contains(it.id) }
    }

    var selectedPlaylistId by rememberSaveable { mutableStateOf<Long?>(null) }
    var viewingFavorites by rememberSaveable { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var playlistToRename by remember { mutableStateOf<PlaylistUi?>(null) }

    val activePlaylist = playlists.firstOrNull { it.id == selectedPlaylistId }

    BackHandler(enabled = selectedPlaylistId != null || viewingFavorites) {
        selectedPlaylistId = null
        viewingFavorites = false
    }

    Scaffold(
        containerColor = lk.bgDeep,
        floatingActionButton = {
            if (!viewingFavorites && selectedPlaylistId == null) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = lk.accentMint,
                    contentColor = lk.bgDeep,
                    modifier = Modifier.testTag("create_playlist_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Create playlist")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        when {
                            viewingFavorites -> viewingFavorites = false
                            selectedPlaylistId != null -> selectedPlaylistId = null
                            else -> onBack()
                        }
                    },
                    modifier = Modifier.testTag("playlists_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = lk.textPrimary
                    )
                }
                Text(
                    text = when {
                        viewingFavorites -> "Favorites"
                        activePlaylist != null -> activePlaylist.name
                        else -> "Playlists & Favorites"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = lk.textPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                when {
                    viewingFavorites -> {
                        if (favoriteTracks.isEmpty()) {
                            EmptyCollectionNotice(
                                title = "No Favorite Tracks Yet",
                                subtitle = "Tap the heart icon on any track in your Library or Player to save it here."
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(favoriteTracks, key = { it.id }) { track ->
                                    CollectionTrackRow(
                                        track = track,
                                        isCurrent = playbackState.currentTrack?.id == track.id,
                                        actionIcon = Icons.Rounded.Favorite,
                                        actionDesc = "Remove from favorites",
                                        onPlay = { onPlayTrack(track, favoriteTracks) },
                                        onAction = { onToggleFavorite(track.id) }
                                    )
                                }
                            }
                        }
                    }

                    activePlaylist != null -> {
                        val listTracks = activePlaylist.trackIds.mapNotNull { tracksById[it] }
                        if (listTracks.isEmpty()) {
                            EmptyCollectionNotice(
                                title = "Playlist is Empty",
                                subtitle = "Open your Music Library and tap the playlist icon on any song to add tracks."
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(listTracks, key = { it.id }) { track ->
                                    CollectionTrackRow(
                                        track = track,
                                        isCurrent = playbackState.currentTrack?.id == track.id,
                                        actionIcon = Icons.Rounded.RemoveCircleOutline,
                                        actionDesc = "Remove from playlist",
                                        onPlay = { onPlayTrack(track, listTracks) },
                                        onAction = { onRemoveTrackFromPlaylist(activePlaylist.id, track.id) }
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewingFavorites = true }
                                        .testTag("favorites_card"),
                                    shape = RoundedCornerShape(16.dp),
                                    color = lk.accentMint.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, lk.accentMint)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Favorite,
                                            contentDescription = null,
                                            tint = lk.accentMint,
                                            modifier = Modifier.size(30.dp)
                                        )
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Favorite Tracks",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = lk.textPrimary
                                            )
                                            Text(
                                                text = "${favoriteTracks.size} saved songs",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = lk.textSecondary
                                            )
                                        }
                                        if (favoriteTracks.isNotEmpty()) {
                                            IconButton(
                                                onClick = { onPlayTrack(favoriteTracks.first(), favoriteTracks) }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PlayArrow,
                                                    contentDescription = "Play favorites",
                                                    tint = lk.accentMint
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (playlists.isEmpty()) {
                                item {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = lk.cardSurface,
                                        border = BorderStroke(1.dp, lk.borderSubtle)
                                    ) {
                                        Column(modifier = Modifier.padding(20.dp)) {
                                            Text(
                                                text = "No Custom Playlists",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = lk.textPrimary
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Tap the + button to create an offline playlist stored locally on your device.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = lk.textSecondary
                                            )
                                        }
                                    }
                                }
                            } else {
                                items(playlists, key = { it.id }) { pl ->
                                    val plTracks = pl.trackIds.mapNotNull { tracksById[it] }
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedPlaylistId = pl.id }
                                            .testTag("playlist_item_${pl.id}"),
                                        shape = RoundedCornerShape(14.dp),
                                        color = lk.cardSurface,
                                        border = BorderStroke(1.dp, lk.borderSubtle)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                                                contentDescription = null,
                                                tint = lk.accentCyan
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = pl.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = lk.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${plTracks.size} tracks",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = lk.textSecondary
                                                )
                                            }
                                            if (plTracks.isNotEmpty()) {
                                                IconButton(onClick = { onPlayTrack(plTracks.first(), plTracks) }) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.PlayArrow,
                                                        contentDescription = "Play playlist",
                                                        tint = lk.accentMint
                                                    )
                                                }
                                            }
                                            IconButton(onClick = { playlistToRename = pl }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = "Rename playlist",
                                                    tint = lk.textSecondary
                                                )
                                            }
                                            IconButton(onClick = { onDeletePlaylist(pl.id) }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Delete,
                                                    contentDescription = "Delete playlist",
                                                    tint = lk.accentDanger
                                                )
                                            }
                                        }
                                    }
                                }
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

    if (showCreateDialog) {
        PlaylistNameDialog(
            title = "Create Playlist",
            initialName = "",
            confirmLabel = "Create",
            onConfirm = { name ->
                onCreatePlaylist(name)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    playlistToRename?.let { pl ->
        PlaylistNameDialog(
            title = "Rename Playlist",
            initialName = pl.name,
            confirmLabel = "Save",
            onConfirm = { newName ->
                onRenamePlaylist(pl.id, newName)
                playlistToRename = null
            },
            onDismiss = { playlistToRename = null }
        )
    }
}

@Composable
private fun CollectionTrackRow(
    track: AudioTrack,
    isCurrent: Boolean,
    actionIcon: androidx.compose.ui.graphics.vector.ImageVector,
    actionDesc: String,
    onPlay: () -> Unit,
    onAction: () -> Unit
) {
    val lk = LocalLkColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlay),
        shape = RoundedCornerShape(14.dp),
        color = if (isCurrent) lk.accentMint.copy(alpha = 0.12f) else lk.cardSurface,
        border = BorderStroke(1.dp, if (isCurrent) lk.accentMint else lk.borderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrackArtwork(artUri = track.artUri, title = track.title, modifier = Modifier.size(44.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isCurrent) lk.accentMint else lk.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${track.artist} • ${formatDuration(track.durationMs)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = lk.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onAction) {
                Icon(imageVector = actionIcon, contentDescription = actionDesc, tint = lk.accentMint)
            }
        }
    }
}

@Composable
private fun EmptyCollectionNotice(title: String, subtitle: String) {
    val lk = LocalLkColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = lk.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = lk.textSecondary)
        }
    }
}
