package com.example.model

import android.net.Uri

data class AudioTrack(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val uri: Uri,
    val artUri: Uri?,
    val folderName: String,
    val folderPath: String,
    val dateAddedSec: Long,
    val sizeBytes: Long,
    val mimeType: String
)

enum class LibraryTab(val label: String) {
    SONGS("Songs"),
    ALBUMS("Albums"),
    ARTISTS("Artists"),
    FOLDERS("Folders"),
    PLAYLISTS("Playlists")
}

enum class SortOption(val label: String) {
    TITLE("Title (A-Z)"),
    ARTIST("Artist"),
    RECENTLY_ADDED("Recently Added"),
    DURATION("Duration")
}

enum class AudioOutputRoute(val label: String) {
    SPEAKER("Speaker"),
    WIRED("Wired"),
    BLUETOOTH("Bluetooth")
}

enum class RepeatModeOption {
    OFF,
    ALL,
    ONE
}

enum class NotificationStyleOption(val label: String) {
    COMPACT("Compact"),
    EXPANDED("Detailed")
}

data class EqBandUi(
    val index: Int,
    val centerFreqHz: Int,
    val label: String,
    val levelMb: Int,
    val minMb: Int,
    val maxMb: Int
)

data class AudioEffectsCapabilities(
    val sessionId: Int = 0,
    val equalizerSupported: Boolean = false,
    val equalizerBandCount: Int = 0,
    val bassBoostSupported: Boolean = false,
    val virtualizerSupported: Boolean = false,
    val loudnessEnhancerSupported: Boolean = false,
    val independentPitchSupported: Boolean = true,
    val statusNote: String = "Play or select a track to bind hardware audio effects."
)

data class AudioEffectsState(
    val masterEnabled: Boolean = true,
    val volumeBoostPercent: Int = 100, // 0..100 system volume, 101..200 loudness enhancer
    val deviceVolumePercent: Int = 50,
    val bassStrengthPercent: Int = 0, // 0..100
    val surroundStrengthPercent: Int = 0, // 0..100
    val deepBassEnabled: Boolean = false,
    val selectedPresetName: String = "Normal",
    val bands: List<EqBandUi> = emptyList(),
    val activeRoute: AudioOutputRoute = AudioOutputRoute.SPEAKER,
    val connectedRoutes: Set<AudioOutputRoute> = setOf(AudioOutputRoute.SPEAKER),
    val capabilities: AudioEffectsCapabilities = AudioEffectsCapabilities()
)

data class PlaybackUiState(
    val currentTrack: AudioTrack? = null,
    val queue: List<AudioTrack> = emptyList(),
    val currentQueueIndex: Int = -1,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatModeOption = RepeatModeOption.OFF,
    val speed: Float = 1.0f,
    val pitch: Float = 1.0f,
    val errorMessage: String? = null
)

data class AppSettingsState(
    val darkTheme: Boolean = true,
    val edgeLightingEnabled: Boolean = false,
    val keepRunningInBackground: Boolean = true,
    val notificationStyle: NotificationStyleOption = NotificationStyleOption.EXPANDED,
    val pauseOnHeadsetDisconnect: Boolean = true
)

data class PlaylistUi(
    val id: Long,
    val name: String,
    val trackIds: List<Long>,
    val createdAt: Long
)
