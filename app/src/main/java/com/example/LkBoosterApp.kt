package com.example

import android.app.Application
import com.example.audio.AudioEffectsController
import com.example.data.local.LkDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.repository.MediaStoreRepository
import com.example.data.repository.PlaylistRepository

class LkAppContainer(application: Application) {
    val database: LkDatabase by lazy { LkDatabase.getInstance(application) }
    val settingsDataStore: SettingsDataStore by lazy { SettingsDataStore(application) }
    val mediaStoreRepository: MediaStoreRepository by lazy { MediaStoreRepository(application) }
    val playlistRepository: PlaylistRepository by lazy { PlaylistRepository(database.musicDao()) }
    val audioEffectsController: AudioEffectsController by lazy { AudioEffectsController(application) }
}

class LkBoosterApp : Application() {
    lateinit var container: LkAppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = LkAppContainer(this)
    }

    override fun onTerminate() {
        container.audioEffectsController.shutdown()
        super.onTerminate()
    }
}
