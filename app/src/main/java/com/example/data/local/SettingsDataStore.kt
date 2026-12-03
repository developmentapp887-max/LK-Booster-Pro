package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppSettingsState
import com.example.model.NotificationStyleOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lkDataStore: DataStore<Preferences> by preferencesDataStore(name = "lk_booster_prefs")

data class PersistedAudioProfile(
    val masterEnabled: Boolean = true,
    val presetName: String = "Normal",
    val bassPercent: Int = 0,
    val surroundPercent: Int = 0,
    val deepBassEnabled: Boolean = false,
    val volumeBoostPercent: Int = 100,
    val customBandLevels: List<Int> = emptyList()
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val EDGE_LIGHTING = booleanPreferencesKey("edge_lighting")
        val KEEP_RUNNING_BG = booleanPreferencesKey("keep_running_bg")
        val NOTIFICATION_STYLE = stringPreferencesKey("notification_style")
        val PAUSE_ON_DISCONNECT = booleanPreferencesKey("pause_on_disconnect")

        val EQ_MASTER = booleanPreferencesKey("eq_master")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val EQ_BASS = intPreferencesKey("eq_bass")
        val EQ_SURROUND = intPreferencesKey("eq_surround")
        val EQ_DEEP_BASS = booleanPreferencesKey("eq_deep_bass")
        val VOLUME_BOOST = intPreferencesKey("volume_boost")
        val EQ_BANDS_CSV = stringPreferencesKey("eq_bands_csv")
    }

    val settingsFlow: Flow<AppSettingsState> = context.lkDataStore.data.map { prefs ->
        val notifStyle = runCatching {
            NotificationStyleOption.valueOf(
                prefs[Keys.NOTIFICATION_STYLE] ?: NotificationStyleOption.EXPANDED.name
            )
        }.getOrDefault(NotificationStyleOption.EXPANDED)

        AppSettingsState(
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            edgeLightingEnabled = prefs[Keys.EDGE_LIGHTING] ?: false,
            keepRunningInBackground = prefs[Keys.KEEP_RUNNING_BG] ?: true,
            notificationStyle = notifStyle,
            pauseOnHeadsetDisconnect = prefs[Keys.PAUSE_ON_DISCONNECT] ?: true
        )
    }

    val audioProfileFlow: Flow<PersistedAudioProfile> = context.lkDataStore.data.map { prefs ->
        val csv = prefs[Keys.EQ_BANDS_CSV].orEmpty()
        val bandList = if (csv.isBlank()) {
            emptyList()
        } else {
            csv.split(",").mapNotNull { it.trim().toIntOrNull() }
        }
        PersistedAudioProfile(
            masterEnabled = prefs[Keys.EQ_MASTER] ?: true,
            presetName = prefs[Keys.EQ_PRESET] ?: "Normal",
            bassPercent = prefs[Keys.EQ_BASS] ?: 0,
            surroundPercent = prefs[Keys.EQ_SURROUND] ?: 0,
            deepBassEnabled = prefs[Keys.EQ_DEEP_BASS] ?: false,
            volumeBoostPercent = prefs[Keys.VOLUME_BOOST] ?: 100,
            customBandLevels = bandList
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.lkDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setEdgeLighting(enabled: Boolean) {
        context.lkDataStore.edit { it[Keys.EDGE_LIGHTING] = enabled }
    }

    suspend fun setKeepRunningInBackground(enabled: Boolean) {
        context.lkDataStore.edit { it[Keys.KEEP_RUNNING_BG] = enabled }
    }

    suspend fun setNotificationStyle(style: NotificationStyleOption) {
        context.lkDataStore.edit { it[Keys.NOTIFICATION_STYLE] = style.name }
    }

    suspend fun setPauseOnHeadsetDisconnect(enabled: Boolean) {
        context.lkDataStore.edit { it[Keys.PAUSE_ON_DISCONNECT] = enabled }
    }

    suspend fun saveAudioProfile(profile: PersistedAudioProfile) {
        context.lkDataStore.edit { prefs ->
            prefs[Keys.EQ_MASTER] = profile.masterEnabled
            prefs[Keys.EQ_PRESET] = profile.presetName
            prefs[Keys.EQ_BASS] = profile.bassPercent
            prefs[Keys.EQ_SURROUND] = profile.surroundPercent
            prefs[Keys.EQ_DEEP_BASS] = profile.deepBassEnabled
            prefs[Keys.VOLUME_BOOST] = profile.volumeBoostPercent
            prefs[Keys.EQ_BANDS_CSV] = profile.customBandLevels.joinToString(",")
        }
    }
}
