package com.example.ui.navigation

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.model.NotificationStyleOption
import com.example.ui.components.EdgeLightingOverlay
import com.example.ui.screens.HomeHubScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpeedPitchScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.LocalLkColors
import com.example.viewmodel.LkBoosterViewModel
import kotlinx.coroutines.launch

object LkRoutes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val LIBRARY = "library"
    const val PLAYER = "player"
    const val SPEED_PITCH = "speed_pitch"
    const val PLAYLISTS = "playlists"
    const val SETTINGS = "settings"
}

@Composable
fun LkBoosterRoot(
    viewModel: LkBoosterViewModel
) {
    val lk = LocalLkColors.current
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: LkRoutes.SPLASH

    val allTracks by viewModel.allTracks.collectAsStateWithLifecycle()
    val filteredTracks by viewModel.filteredTracks.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val libraryTab by viewModel.selectedLibraryTab.collectAsStateWithLifecycle()
    val hasPermission by viewModel.hasAudioPermission.collectAsStateWithLifecycle()
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val effectsState by viewModel.effectsState.collectAsStateWithLifecycle()
    val settingsState by viewModel.settingsState.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val recentTracks by viewModel.recentTracks.collectAsStateWithLifecycle()

    fun navigateSingleTop(route: String) {
        scope.launch { drawerState.close() }
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = currentRoute != LkRoutes.SPLASH,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = lk.cardSurface,
                drawerContentColor = lk.textPrimary,
                modifier = Modifier.width(296.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp)
                ) {
                    // Brand Header (matching screenshot 8, with original LK Booster identity)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.lk_booster_icon_1796224702660),
                            contentDescription = "LK Booster Icon",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = lk.textPrimary
                            )
                            Text(
                                text = "Offline Audio Suite",
                                style = MaterialTheme.typography.bodyMedium,
                                color = lk.accentMint
                            )
                        }
                    }

                    HorizontalDivider(color = lk.borderSubtle)
                    Spacer(modifier = Modifier.height(6.dp))

                    DrawerNavItem(
                        icon = Icons.Rounded.GraphicEq,
                        label = stringResource(R.string.nav_home),
                        selected = currentRoute == LkRoutes.HOME,
                        onClick = { navigateSingleTop(LkRoutes.HOME) }
                    )
                    DrawerNavItem(
                        icon = Icons.Rounded.LibraryMusic,
                        label = stringResource(R.string.nav_library),
                        selected = currentRoute == LkRoutes.LIBRARY,
                        onClick = { navigateSingleTop(LkRoutes.LIBRARY) }
                    )
                    DrawerNavItem(
                        icon = Icons.Rounded.PlayCircle,
                        label = stringResource(R.string.nav_player),
                        selected = currentRoute == LkRoutes.PLAYER,
                        onClick = { navigateSingleTop(LkRoutes.PLAYER) }
                    )
                    DrawerNavItem(
                        icon = Icons.Rounded.Speed,
                        label = stringResource(R.string.nav_speed_pitch),
                        selected = currentRoute == LkRoutes.SPEED_PITCH,
                        onClick = { navigateSingleTop(LkRoutes.SPEED_PITCH) }
                    )
                    DrawerNavItem(
                        icon = Icons.AutoMirrored.Rounded.QueueMusic,
                        label = stringResource(R.string.nav_playlists),
                        selected = currentRoute == LkRoutes.PLAYLISTS,
                        onClick = { navigateSingleTop(LkRoutes.PLAYLISTS) }
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = lk.borderSubtle)
                    Spacer(modifier = Modifier.height(6.dp))

                    DrawerSwitchItem(
                        icon = Icons.Rounded.AutoAwesome,
                        label = stringResource(R.string.edge_lighting),
                        checked = settingsState.edgeLightingEnabled,
                        onCheckedChange = viewModel::setEdgeLighting
                    )
                    DrawerSwitchItem(
                        icon = Icons.Rounded.BatteryChargingFull,
                        label = stringResource(R.string.keep_running_bg),
                        checked = settingsState.keepRunningInBackground,
                        onCheckedChange = viewModel::setKeepRunningInBackground
                    )
                    DrawerDetailItem(
                        icon = Icons.Rounded.Palette,
                        label = stringResource(R.string.app_theme),
                        valueText = if (settingsState.darkTheme) "Dark" else "Light",
                        onClick = { viewModel.setDarkTheme(!settingsState.darkTheme) }
                    )
                    DrawerDetailItem(
                        icon = Icons.Rounded.Notifications,
                        label = stringResource(R.string.notification_style),
                        valueText = settingsState.notificationStyle.label,
                        onClick = {
                            val next = if (settingsState.notificationStyle == NotificationStyleOption.EXPANDED) {
                                NotificationStyleOption.COMPACT
                            } else {
                                NotificationStyleOption.EXPANDED
                            }
                            viewModel.setNotificationStyle(next)
                        }
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = lk.borderSubtle)
                    Spacer(modifier = Modifier.height(6.dp))

                    DrawerDetailItem(
                        icon = Icons.Rounded.Settings,
                        label = stringResource(R.string.nav_settings),
                        valueText = "",
                        onClick = { navigateSingleTop(LkRoutes.SETTINGS) }
                    )
                    DrawerNavItem(
                        icon = Icons.AutoMirrored.Rounded.ExitToApp,
                        label = "Exit app",
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            (context as? Activity)?.finish()
                        }
                    )
                }
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = LkRoutes.SPLASH
            ) {
                composable(LkRoutes.SPLASH) {
                    SplashScreen(
                        onSplashComplete = {
                            navController.navigate(LkRoutes.HOME) {
                                popUpTo(LkRoutes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(LkRoutes.HOME) {
                    HomeHubScreen(
                        effectsState = effectsState,
                        playbackState = playbackState,
                        recentTracks = recentTracks,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onOpenLibrary = { navigateSingleTop(LkRoutes.LIBRARY) },
                        onOpenPlayer = { navigateSingleTop(LkRoutes.PLAYER) },
                        onOpenSpeedPitch = { navigateSingleTop(LkRoutes.SPEED_PITCH) },
                        onPlayTrack = { track ->
                            viewModel.playTrack(track, allTracks)
                            navigateSingleTop(LkRoutes.PLAYER)
                        },
                        onTogglePlayPause = viewModel::togglePlayPause,
                        onSkipNext = viewModel::skipNext,
                        onSyncVolume = viewModel::syncVolumeFromDevice,
                        onVolumeBoostChange = viewModel::setVolumeBoost,
                        onMasterEqToggle = viewModel::setMasterEqEnabled,
                        onBassChange = viewModel::setBassStrength,
                        onSurroundChange = viewModel::setSurroundStrength,
                        onDeepBassToggle = viewModel::toggleDeepBass,
                        onBandLevelChange = viewModel::setBandLevel,
                        onApplyPreset = viewModel::applyEqPreset,
                        onResetEq = viewModel::resetEqualizer
                    )
                }

                composable(LkRoutes.LIBRARY) {
                    LibraryScreen(
                        allTracks = allTracks,
                        filteredTracks = filteredTracks,
                        playlists = playlists,
                        favoriteIds = favoriteIds,
                        searchQuery = searchQuery,
                        sortOption = sortOption,
                        selectedTab = libraryTab,
                        hasPermission = hasPermission,
                        isScanning = isScanning,
                        playbackState = playbackState,
                        onBack = { navController.popBackStack() },
                        onPermissionResult = viewModel::onPermissionStatusChanged,
                        onRescan = viewModel::scanLibrary,
                        onSearchQueryChange = viewModel::setSearchQuery,
                        onSortOptionChange = viewModel::setSortOption,
                        onTabSelected = viewModel::setLibraryTab,
                        onPlayTrack = { track, queue ->
                            viewModel.playTrack(track, queue)
                        },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onAddToPlaylist = viewModel::addTrackToPlaylist,
                        onCreatePlaylistAndAdd = { name, trackId ->
                            viewModel.createPlaylist(name, trackId)
                        },
                        onOpenPlayer = { navigateSingleTop(LkRoutes.PLAYER) },
                        onTogglePlayPause = viewModel::togglePlayPause,
                        onSkipNext = viewModel::skipNext,
                        onOpenPlaylistsScreen = { navigateSingleTop(LkRoutes.PLAYLISTS) }
                    )
                }

                composable(LkRoutes.PLAYER) {
                    PlayerScreen(
                        playbackState = playbackState,
                        favoriteIds = favoriteIds,
                        playlists = playlists,
                        onBack = { navController.popBackStack() },
                        onOpenLibrary = { navigateSingleTop(LkRoutes.LIBRARY) },
                        onOpenEqualizer = { navigateSingleTop(LkRoutes.HOME) },
                        onOpenSpeedPitch = { navigateSingleTop(LkRoutes.SPEED_PITCH) },
                        onTogglePlayPause = viewModel::togglePlayPause,
                        onSkipNext = viewModel::skipNext,
                        onSkipPrevious = viewModel::skipPrevious,
                        onSeekTo = viewModel::seekTo,
                        onToggleShuffle = viewModel::toggleShuffle,
                        onCycleRepeat = viewModel::cycleRepeatMode,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onAddToPlaylist = viewModel::addTrackToPlaylist,
                        onCreatePlaylistAndAdd = { name, trackId ->
                            viewModel.createPlaylist(name, trackId)
                        },
                        onJumpToQueueIndex = viewModel::jumpToQueueIndex,
                        onDismissError = viewModel::clearPlaybackError
                    )
                }

                composable(LkRoutes.SPEED_PITCH) {
                    SpeedPitchScreen(
                        playbackState = playbackState,
                        independentPitchSupported = effectsState.capabilities.independentPitchSupported,
                        onBack = { navController.popBackStack() },
                        onSpeedChange = viewModel::setPlaybackSpeed,
                        onPitchChange = viewModel::setPlaybackPitch,
                        onResetSpeed = viewModel::resetSpeed,
                        onResetPitch = viewModel::resetPitch,
                        onOpenLibrary = { navigateSingleTop(LkRoutes.LIBRARY) },
                        onOpenPlayer = { navigateSingleTop(LkRoutes.PLAYER) },
                        onTogglePlayPause = viewModel::togglePlayPause,
                        onSkipNext = viewModel::skipNext
                    )
                }

                composable(LkRoutes.PLAYLISTS) {
                    PlaylistsScreen(
                        allTracks = allTracks,
                        playlists = playlists,
                        favoriteIds = favoriteIds,
                        playbackState = playbackState,
                        onBack = { navController.popBackStack() },
                        onCreatePlaylist = { name -> viewModel.createPlaylist(name) },
                        onRenamePlaylist = viewModel::renamePlaylist,
                        onDeletePlaylist = viewModel::deletePlaylist,
                        onRemoveTrackFromPlaylist = viewModel::removeTrackFromPlaylist,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onPlayTrack = { track, queue ->
                            viewModel.playTrack(track, queue)
                        },
                        onOpenLibrary = { navigateSingleTop(LkRoutes.LIBRARY) },
                        onOpenPlayer = { navigateSingleTop(LkRoutes.PLAYER) },
                        onTogglePlayPause = viewModel::togglePlayPause,
                        onSkipNext = viewModel::skipNext
                    )
                }

                composable(LkRoutes.SETTINGS) {
                    SettingsScreen(
                        settings = settingsState,
                        capabilities = effectsState.capabilities,
                        trackCount = allTracks.size,
                        hasAudioPermission = hasPermission,
                        onBack = { navController.popBackStack() },
                        onSetDarkTheme = viewModel::setDarkTheme,
                        onSetEdgeLighting = viewModel::setEdgeLighting,
                        onSetKeepRunningBg = viewModel::setKeepRunningInBackground,
                        onSetNotificationStyle = viewModel::setNotificationStyle,
                        onSetPauseOnDisconnect = viewModel::setPauseOnHeadsetDisconnect,
                        onRescanLibrary = viewModel::scanLibrary
                    )
                }
            }

            if (currentRoute != LkRoutes.SPLASH) {
                EdgeLightingOverlay(
                    enabled = settingsState.edgeLightingEnabled,
                    isPlaying = playbackState.isPlaying
                )
            }
        }
    }
}

@Composable
private fun DrawerNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val lk = LocalLkColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(if (selected) lk.accentMint.copy(alpha = 0.12f) else lk.cardSurface)
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag("drawer_item_${label.lowercase().replace(" ", "_")}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) lk.accentMint else lk.textSecondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = if (selected) lk.accentMint else lk.textPrimary
        )
    }
}

@Composable
private fun DrawerSwitchItem(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val lk = LocalLkColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = lk.textSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = lk.textPrimary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = lk.bgDeep,
                checkedTrackColor = lk.accentMint
            )
        )
    }
}

@Composable
private fun DrawerDetailItem(
    icon: ImageVector,
    label: String,
    valueText: String,
    onClick: () -> Unit
) {
    val lk = LocalLkColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = lk.textSecondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = lk.textPrimary,
            modifier = Modifier.weight(1f)
        )
        if (valueText.isNotEmpty()) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = lk.accentMint
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = lk.textSecondary
        )
    }
}
