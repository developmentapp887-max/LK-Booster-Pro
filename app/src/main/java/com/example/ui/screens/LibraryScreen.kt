package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.AudioTrack
import com.example.model.LibraryTab
import com.example.model.PlaybackUiState
import com.example.model.PlaylistUi
import com.example.model.SortOption
import com.example.ui.components.AddToPlaylistBottomSheet
import com.example.ui.components.BottomTrackBar
import com.example.ui.components.TrackArtwork
import com.example.ui.components.TrackListRow
import com.example.ui.theme.LocalLkColors

@Composable
fun LibraryScreen(
    allTracks: List<AudioTrack>,
    filteredTracks: List<AudioTrack>,
    playlists: List<PlaylistUi>,
    favoriteIds: Set<Long>,
    searchQuery: String,
    sortOption: SortOption,
    selectedTab: LibraryTab,
    hasPermission: Boolean,
    isScanning: Boolean,
    playbackState: PlaybackUiState,
    onBack: () -> Unit,
    onPermissionResult: (Boolean) -> Unit,
    onRescan: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSortOptionChange: (SortOption) -> Unit,
    onTabSelected: (LibraryTab) -> Unit,
    onPlayTrack: (AudioTrack, List<AudioTrack>) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddToPlaylist: (Long, Long) -> Unit,
    onCreatePlaylistAndAdd: (String, Long) -> Unit,
    onOpenPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onOpenPlaylistsScreen: () -> Unit
) {
    val lk = LocalLkColors.current
    val context = LocalContext.current

    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    var sortMenuExpanded by remember { mutableStateOf(false) }
    var trackForPlaylistSheet by remember { mutableStateOf<AudioTrack?>(null) }
    var drillTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var drillKey by rememberSaveable { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val audioGranted = grants[audioPermission] == true ||
            ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED
        onPermissionResult(audioGranted)
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED
        onPermissionResult(granted)
    }

    BackHandler(enabled = drillKey != null) {
        drillKey = null
        drillTitle = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(lk.bgDeep)
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (drillKey != null) {
                        drillKey = null
                        drillTitle = null
                    } else {
                        onBack()
                    }
                },
                modifier = Modifier.testTag("library_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = lk.textPrimary
                )
            }
            Text(
                text = drillTitle ?: "Music Library",
                style = MaterialTheme.typography.titleLarge,
                color = lk.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box {
                IconButton(
                    onClick = { sortMenuExpanded = true },
                    modifier = Modifier.testTag("library_sort_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                        contentDescription = "Sort tracks",
                        tint = lk.textPrimary
                    )
                }
                DropdownMenu(
                    expanded = sortMenuExpanded,
                    onDismissRequest = { sortMenuExpanded = false }
                ) {
                    SortOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = option.label,
                                    color = if (option == sortOption) lk.accentMint else lk.textPrimary
                                )
                            },
                            onClick = {
                                onSortOptionChange(option)
                                sortMenuExpanded = false
                            }
                        )
                    }
                }
            }
            IconButton(
                onClick = onRescan,
                modifier = Modifier.testTag("library_rescan_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.rescan_library),
                    tint = lk.accentMint
                )
            }
        }

        if (!hasPermission) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.widthIn(max = 460.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = lk.cardSurface,
                    border = BorderStroke(1.dp, lk.borderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LibraryMusic,
                            contentDescription = null,
                            tint = lk.accentMint,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = stringResource(R.string.permission_audio_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = lk.textPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.permission_audio_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = lk.textSecondary
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = {
                                val perms = buildList {
                                    add(audioPermission)
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        add(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                }.toTypedArray()
                                permissionLauncher.launch(perms)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = lk.accentMint),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("grant_audio_permission_button")
                        ) {
                            Text(stringResource(R.string.grant_permission), color = lk.bgDeep)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null)
                                )
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.open_settings), color = lk.textPrimary)
                        }
                    }
                }
            }
        } else {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search songs, artists, albums...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = lk.accentMint,
                    unfocusedBorderColor = lk.borderSubtle,
                    focusedContainerColor = lk.cardSurface,
                    unfocusedContainerColor = lk.cardSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("library_search_input")
            )

            if (drillKey == null) {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab.ordinal,
                    containerColor = lk.bgDeep,
                    contentColor = lk.accentMint,
                    edgePadding = 12.dp,
                    indicator = { tabPositions ->
                        if (selectedTab.ordinal < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab.ordinal]),
                                color = lk.accentMint
                            )
                        }
                    }
                ) {
                    LibraryTab.entries.forEach { tab ->
                        Tab(
                            selected = selectedTab == tab,
                            onClick = { onTabSelected(tab) },
                            text = {
                                Text(
                                    text = tab.label,
                                    color = if (selectedTab == tab) lk.accentMint else lk.textSecondary
                                )
                            }
                        )
                    }
                }
            } else {
                HorizontalDivider(color = lk.borderSubtle)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                if (isScanning) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = lk.accentMint)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Scanning device audio...", color = lk.textSecondary)
                        }
                    }
                } else if (allTracks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.LibraryMusic,
                                contentDescription = null,
                                tint = lk.textSecondary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.no_tracks_found),
                                style = MaterialTheme.typography.titleMedium,
                                color = lk.textPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(onClick = onRescan) {
                                Text(stringResource(R.string.rescan_library), color = lk.accentMint)
                            }
                        }
                    }
                } else {
                    val activeTracks: List<AudioTrack> = when {
                        drillKey != null -> {
                            when (selectedTab) {
                                LibraryTab.ALBUMS -> filteredTracks.filter { it.album == drillKey }
                                LibraryTab.ARTISTS -> filteredTracks.filter { it.artist == drillKey }
                                LibraryTab.FOLDERS -> filteredTracks.filter { it.folderPath.ifBlank { it.folderName } == drillKey }
                                LibraryTab.PLAYLISTS -> {
                                    val pid = drillKey?.toLongOrNull()
                                    val ids = playlists.firstOrNull { it.id == pid }?.trackIds.orEmpty()
                                    val map = allTracks.associateBy { it.id }
                                    ids.mapNotNull { map[it] }
                                }
                                LibraryTab.SONGS -> filteredTracks
                            }
                        }
                        else -> filteredTracks
                    }

                    if (drillKey != null || selectedTab == LibraryTab.SONGS) {
                        LazyColumn(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(activeTracks, key = { it.id }) { track ->
                                TrackListRow(
                                    track = track,
                                    isCurrentTrack = playbackState.currentTrack?.id == track.id,
                                    isPlaying = playbackState.isPlaying,
                                    isFavorite = favoriteIds.contains(track.id),
                                    onPlayClick = { onPlayTrack(track, activeTracks) },
                                    onFavoriteClick = { onToggleFavorite(track.id) },
                                    onAddToPlaylistClick = { trackForPlaylistSheet = track }
                                )
                            }
                        }
                    } else {
                        when (selectedTab) {
                            LibraryTab.ALBUMS -> {
                                val albums = filteredTracks.groupBy { it.album }.entries.toList()
                                LazyColumn(
                                    modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(albums, key = { it.key }) { (albumName, tracks) ->
                                        GroupCardRow(
                                            title = albumName,
                                            subtitle = "${tracks.size} tracks • ${tracks.firstOrNull()?.artist.orEmpty()}",
                                            artUri = tracks.firstOrNull()?.artUri,
                                            fallbackIcon = Icons.Rounded.Album,
                                            onClick = {
                                                drillKey = albumName
                                                drillTitle = albumName
                                            },
                                            onQuickPlay = { tracks.firstOrNull()?.let { onPlayTrack(it, tracks) } }
                                        )
                                    }
                                }
                            }
                            LibraryTab.ARTISTS -> {
                                val artists = filteredTracks.groupBy { it.artist }.entries.toList()
                                LazyColumn(
                                    modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(artists, key = { it.key }) { (artistName, tracks) ->
                                        GroupCardRow(
                                            title = artistName,
                                            subtitle = "${tracks.size} tracks",
                                            artUri = null,
                                            fallbackIcon = Icons.Rounded.Person,
                                            onClick = {
                                                drillKey = artistName
                                                drillTitle = artistName
                                            },
                                            onQuickPlay = { tracks.firstOrNull()?.let { onPlayTrack(it, tracks) } }
                                        )
                                    }
                                }
                            }
                            LibraryTab.FOLDERS -> {
                                val folders = filteredTracks.groupBy { it.folderPath.ifBlank { it.folderName } }.entries.toList()
                                LazyColumn(
                                    modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(folders, key = { it.key }) { (path, tracks) ->
                                        val folderTitle = tracks.firstOrNull()?.folderName ?: path
                                        GroupCardRow(
                                            title = folderTitle,
                                            subtitle = "${tracks.size} tracks • $path",
                                            artUri = null,
                                            fallbackIcon = Icons.Rounded.Folder,
                                            onClick = {
                                                drillKey = path
                                                drillTitle = folderTitle
                                            },
                                            onQuickPlay = { tracks.firstOrNull()?.let { onPlayTrack(it, tracks) } }
                                        )
                                    }
                                }
                            }
                            LibraryTab.PLAYLISTS -> {
                                LazyColumn(
                                    modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    item {
                                        OutlinedButton(
                                            onClick = onOpenPlaylistsScreen,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Manage Playlists & Favorites", color = lk.accentMint)
                                        }
                                    }
                                    items(playlists, key = { it.id }) { pl ->
                                        GroupCardRow(
                                            title = pl.name,
                                            subtitle = "${pl.trackIds.size} tracks",
                                            artUri = null,
                                            fallbackIcon = Icons.AutoMirrored.Rounded.QueueMusic,
                                            onClick = {
                                                drillKey = pl.id.toString()
                                                drillTitle = pl.name
                                            },
                                            onQuickPlay = {
                                                val map = allTracks.associateBy { it.id }
                                                val list = pl.trackIds.mapNotNull { map[it] }
                                                list.firstOrNull()?.let { onPlayTrack(it, list) }
                                            }
                                        )
                                    }
                                }
                            }
                            LibraryTab.SONGS -> Unit
                        }
                    }
                }
            }
        }

        BottomTrackBar(
            playbackState = playbackState,
            onOpenLibrary = {},
            onOpenPlayer = onOpenPlayer,
            onTogglePlayPause = onTogglePlayPause,
            onSkipNext = onSkipNext
        )
    }

    trackForPlaylistSheet?.let { track ->
        AddToPlaylistBottomSheet(
            track = track,
            playlists = playlists,
            onSelectPlaylist = { pid -> onAddToPlaylist(pid, track.id) },
            onCreateAndAdd = { name -> onCreatePlaylistAndAdd(name, track.id) },
            onDismiss = { trackForPlaylistSheet = null }
        )
    }
}

@Composable
private fun GroupCardRow(
    title: String,
    subtitle: String,
    artUri: Uri?,
    fallbackIcon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    onQuickPlay: () -> Unit
) {
    val lk = LocalLkColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = lk.cardSurface,
        border = BorderStroke(1.dp, lk.borderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (artUri != null) {
                TrackArtwork(artUri = artUri, title = title, modifier = Modifier.size(46.dp))
            } else {
                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = lk.cardElevated
                ) {
                    Icon(
                        imageVector = fallbackIcon,
                        contentDescription = null,
                        tint = lk.accentMint,
                        modifier = Modifier.padding(11.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = lk.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = lk.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onQuickPlay) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Play $title",
                    tint = lk.accentMint
                )
            }
        }
    }
}
