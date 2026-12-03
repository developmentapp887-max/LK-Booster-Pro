package com.example.viewmodel

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.LkBoosterApp
import com.example.data.local.PersistedAudioProfile
import com.example.model.AppSettingsState
import com.example.model.AudioEffectsState
import com.example.model.AudioTrack
import com.example.model.LibraryTab
import com.example.model.NotificationStyleOption
import com.example.model.PlaybackUiState
import com.example.model.PlaylistUi
import com.example.model.RepeatModeOption
import com.example.model.SortOption
import com.example.service.LkPlaybackService
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LkBoosterViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as LkBoosterApp
    private val container = app.container
    private val effectsController = container.audioEffectsController
    private val mediaStoreRepository = container.mediaStoreRepository
    private val playlistRepository = container.playlistRepository
    private val settingsDataStore = container.settingsDataStore

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    private val _allTracks = MutableStateFlow<List<AudioTrack>>(emptyList())
    val allTracks: StateFlow<List<AudioTrack>> = _allTracks.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.TITLE)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private val _selectedLibraryTab = MutableStateFlow(LibraryTab.SONGS)
    val selectedLibraryTab: StateFlow<LibraryTab> = _selectedLibraryTab.asStateFlow()

    private val _hasAudioPermission = MutableStateFlow(false)
    val hasAudioPermission: StateFlow<Boolean> = _hasAudioPermission.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _playbackState = MutableStateFlow(PlaybackUiState())
    val playbackState: StateFlow<PlaybackUiState> = _playbackState.asStateFlow()

    val effectsState: StateFlow<AudioEffectsState> = effectsController.effectsState

    val settingsState: StateFlow<AppSettingsState> = settingsDataStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettingsState())

    val favoriteIds: StateFlow<Set<Long>> = playlistRepository.favoriteIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val playlists: StateFlow<List<PlaylistUi>> = playlistRepository.playlistsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentTracks: StateFlow<List<AudioTrack>> = combine(
        playlistRepository.recentTrackIdsFlow,
        _allTracks
    ) { recentIds, tracks ->
        val byId = tracks.associateBy { it.id }
        recentIds.mapNotNull { byId[it] }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredTracks: StateFlow<List<AudioTrack>> = combine(
        _allTracks,
        _searchQuery,
        _sortOption
    ) { tracks, query, sort ->
        val q = query.trim().lowercase()
        val matched = if (q.isEmpty()) {
            tracks
        } else {
            tracks.filter {
                it.title.lowercase().contains(q) ||
                    it.artist.lowercase().contains(q) ||
                    it.album.lowercase().contains(q) ||
                    it.folderName.lowercase().contains(q)
            }
        }
        when (sort) {
            SortOption.TITLE -> matched.sortedBy { it.title.lowercase() }
            SortOption.ARTIST -> matched.sortedBy { it.artist.lowercase() }
            SortOption.RECENTLY_ADDED -> matched.sortedByDescending { it.dateAddedSec }
            SortOption.DURATION -> matched.sortedByDescending { it.durationMs }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncPlaybackFromController()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            syncPlaybackFromController()
            val trackId = mediaItem?.mediaId?.toLongOrNull()
            if (trackId != null) {
                viewModelScope.launch {
                    playlistRepository.recordRecentPlay(trackId)
                }
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            syncPlaybackFromController()
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            syncPlaybackFromController()
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            syncPlaybackFromController()
        }

        override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {
            _playbackState.update {
                it.copy(speed = playbackParameters.speed, pitch = playbackParameters.pitch)
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            _playbackState.update {
                it.copy(
                    isPlaying = false,
                    errorMessage = "Unable to play this audio file (${error.errorCodeName}). The file may be missing or unsupported."
                )
            }
        }
    }

    init {
        connectToPlaybackService()
        startPositionTicker()
    }

    private fun connectToPlaybackService() {
        val sessionToken = SessionToken(app, ComponentName(app, LkPlaybackService::class.java))
        val future = MediaController.Builder(app, sessionToken).buildAsync()
        controllerFuture = future
        future.addListener({
            runCatching {
                val controller = future.get()
                mediaController = controller
                controller.addListener(playerListener)
                syncPlaybackFromController()
            }
        }, ContextCompat.getMainExecutor(app))
    }

    private fun startPositionTicker() {
        viewModelScope.launch {
            while (true) {
                val controller = mediaController
                if (controller != null && (controller.isPlaying || controller.playbackState == Player.STATE_READY)) {
                    _playbackState.update { state ->
                        val dur = controller.duration.takeIf { it > 0L } ?: state.currentTrack?.durationMs ?: 0L
                        state.copy(
                            positionMs = controller.currentPosition.coerceAtLeast(0L),
                            durationMs = dur,
                            isPlaying = controller.isPlaying
                        )
                    }
                }
                delay(250L)
            }
        }
    }

    private fun syncPlaybackFromController() {
        val controller = mediaController ?: return
        val currentId = controller.currentMediaItem?.mediaId?.toLongOrNull()
        val tracksById = _allTracks.value.associateBy { it.id }
        val resolvedTrack = currentId?.let { tracksById[it] } ?: _playbackState.value.currentTrack
        val repeat = when (controller.repeatMode) {
            Player.REPEAT_MODE_ALL -> RepeatModeOption.ALL
            Player.REPEAT_MODE_ONE -> RepeatModeOption.ONE
            else -> RepeatModeOption.OFF
        }
        val dur = controller.duration.takeIf { it > 0L } ?: resolvedTrack?.durationMs ?: 0L

        _playbackState.update { state ->
            state.copy(
                currentTrack = resolvedTrack,
                currentQueueIndex = controller.currentMediaItemIndex,
                isPlaying = controller.isPlaying,
                positionMs = controller.currentPosition.coerceAtLeast(0L),
                durationMs = dur,
                shuffleEnabled = controller.shuffleModeEnabled,
                repeatMode = repeat,
                speed = controller.playbackParameters.speed,
                pitch = controller.playbackParameters.pitch
            )
        }
    }

    fun onPermissionStatusChanged(granted: Boolean) {
        val changed = _hasAudioPermission.value != granted
        _hasAudioPermission.value = granted
        if (granted && (_allTracks.value.isEmpty() || changed)) {
            scanLibrary()
        }
    }

    fun scanLibrary() {
        if (!_hasAudioPermission.value || _isScanning.value) return
        viewModelScope.launch {
            _isScanning.value = true
            val scanned = mediaStoreRepository.scanLocalAudioTracks()
            _allTracks.value = scanned
            _isScanning.value = false
            syncPlaybackFromController()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
    }

    fun setLibraryTab(tab: LibraryTab) {
        _selectedLibraryTab.value = tab
    }

    fun playTrack(track: AudioTrack, queue: List<AudioTrack> = _allTracks.value) {
        val effectiveQueue = if (queue.any { it.id == track.id }) queue else listOf(track)
        val startIndex = effectiveQueue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)

        runCatching {
            val intent = Intent(app, LkPlaybackService::class.java)
            app.startService(intent)
        }

        val controller = mediaController
        if (controller != null) {
            val mediaItems = effectiveQueue.map { item ->
                MediaItem.Builder()
                    .setMediaId(item.id.toString())
                    .setUri(item.uri)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(item.title)
                            .setArtist(item.artist)
                            .setAlbumTitle(item.album)
                            .setArtworkUri(item.artUri)
                            .build()
                    )
                    .build()
            }
            controller.setMediaItems(mediaItems, startIndex, 0L)
            controller.prepare()
            controller.play()
        }

        _playbackState.update {
            it.copy(
                currentTrack = track,
                queue = effectiveQueue,
                currentQueueIndex = startIndex,
                durationMs = track.durationMs,
                positionMs = 0L,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            playlistRepository.recordRecentPlay(track.id)
        }
    }

    fun jumpToQueueIndex(index: Int) {
        val controller = mediaController ?: return
        if (index in 0 until controller.mediaItemCount) {
            controller.seekToDefaultPosition(index)
            controller.play()
        }
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.isPlaying) {
            controller.pause()
        } else {
            if (controller.mediaItemCount == 0 && _allTracks.value.isNotEmpty()) {
                playTrack(_allTracks.value.first(), _allTracks.value)
            } else {
                controller.play()
            }
        }
    }

    fun skipNext() {
        val controller = mediaController ?: return
        if (controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
            controller.play()
        }
    }

    fun skipPrevious() {
        val controller = mediaController ?: return
        if (controller.currentPosition > 3000L) {
            controller.seekTo(0L)
        } else if (controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
            controller.play()
        } else {
            controller.seekTo(0L)
        }
    }

    fun seekTo(positionMs: Long) {
        mediaController?.seekTo(positionMs.coerceAtLeast(0L))
        _playbackState.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
    }

    fun toggleShuffle() {
        val controller = mediaController ?: return
        controller.shuffleModeEnabled = !controller.shuffleModeEnabled
        syncPlaybackFromController()
    }

    fun cycleRepeatMode() {
        val controller = mediaController ?: return
        val next = when (controller.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        controller.repeatMode = next
        syncPlaybackFromController()
    }

    fun clearPlaybackError() {
        _playbackState.update { it.copy(errorMessage = null) }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        val pitch = _playbackState.value.pitch
        mediaController?.setPlaybackParameters(PlaybackParameters(clamped, pitch))
        _playbackState.update { it.copy(speed = clamped) }
    }

    fun setPlaybackPitch(pitch: Float) {
        val clamped = pitch.coerceIn(0.5f, 2.0f)
        val speed = _playbackState.value.speed
        mediaController?.setPlaybackParameters(PlaybackParameters(speed, clamped))
        _playbackState.update { it.copy(pitch = clamped) }
    }

    fun resetSpeed() = setPlaybackSpeed(1.0f)

    fun resetPitch() = setPlaybackPitch(1.0f)

    // Audio Effects Actions
    fun setVolumeBoost(percent: Int) {
        effectsController.setVolumeBoostPercent(percent)
        persistEffectsProfile()
    }

    fun syncVolumeFromDevice() {
        effectsController.syncSystemVolumeFromDevice()
    }

    fun setMasterEqEnabled(enabled: Boolean) {
        effectsController.setMasterEnabled(enabled)
        persistEffectsProfile()
    }

    fun setBassStrength(percent: Int) {
        effectsController.setBassStrengthPercent(percent)
        persistEffectsProfile()
    }

    fun setSurroundStrength(percent: Int) {
        effectsController.setSurroundStrengthPercent(percent)
        persistEffectsProfile()
    }

    fun toggleDeepBass() {
        effectsController.toggleDeepBass()
        persistEffectsProfile()
    }

    fun setBandLevel(bandIndex: Int, levelMb: Int) {
        effectsController.setBandLevel(bandIndex, levelMb)
        persistEffectsProfile()
    }

    fun applyEqPreset(presetName: String) {
        effectsController.applyPreset(presetName)
        persistEffectsProfile()
    }

    fun resetEqualizer() {
        effectsController.resetEqualizer()
        persistEffectsProfile()
    }

    private fun persistEffectsProfile() {
        val s = effectsController.effectsState.value
        viewModelScope.launch {
            settingsDataStore.saveAudioProfile(
                PersistedAudioProfile(
                    masterEnabled = s.masterEnabled,
                    presetName = s.selectedPresetName,
                    bassPercent = s.bassStrengthPercent,
                    surroundPercent = s.surroundStrengthPercent,
                    deepBassEnabled = s.deepBassEnabled,
                    volumeBoostPercent = s.volumeBoostPercent,
                    customBandLevels = s.bands.map { it.levelMb }
                )
            )
        }
    }

    // Playlists & Favorites Actions
    fun toggleFavorite(trackId: Long) {
        val currentlyFav = favoriteIds.value.contains(trackId)
        viewModelScope.launch {
            playlistRepository.toggleFavorite(trackId, currentlyFav)
        }
    }

    fun createPlaylist(name: String, initialTrackId: Long? = null) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val id = playlistRepository.createPlaylist(name)
            if (initialTrackId != null) {
                playlistRepository.addTrackToPlaylist(id, initialTrackId)
            }
        }
    }

    fun renamePlaylist(playlistId: Long, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            playlistRepository.renamePlaylist(playlistId, newName)
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            playlistRepository.deletePlaylist(playlistId)
        }
    }

    fun addTrackToPlaylist(playlistId: Long, trackId: Long) {
        viewModelScope.launch {
            playlistRepository.addTrackToPlaylist(playlistId, trackId)
        }
    }

    fun removeTrackFromPlaylist(playlistId: Long, trackId: Long) {
        viewModelScope.launch {
            playlistRepository.removeTrackFromPlaylist(playlistId, trackId)
        }
    }

    // Settings Actions
    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setDarkTheme(enabled) }
    }

    fun setEdgeLighting(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setEdgeLighting(enabled) }
    }

    fun setKeepRunningInBackground(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setKeepRunningInBackground(enabled) }
    }

    fun setNotificationStyle(style: NotificationStyleOption) {
        viewModelScope.launch { settingsDataStore.setNotificationStyle(style) }
    }

    fun setPauseOnHeadsetDisconnect(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setPauseOnHeadsetDisconnect(enabled) }
    }

    override fun onCleared() {
        mediaController?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onCleared()
    }
}
