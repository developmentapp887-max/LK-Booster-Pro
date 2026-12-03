package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.navigation.LkBoosterRoot
import com.example.ui.theme.LkBoosterTheme
import com.example.viewmodel.LkBoosterViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LkBoosterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        refreshAudioPermissionState()

        setContent {
            val settings by viewModel.settingsState.collectAsStateWithLifecycle()
            LkBoosterTheme(darkTheme = settings.darkTheme) {
                LkBoosterRoot(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshAudioPermissionState()
        viewModel.syncVolumeFromDevice()
    }

    private fun refreshAudioPermissionState() {
        val perm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        val granted = ContextCompat.checkSelfPermission(this, perm) == PackageManager.PERMISSION_GRANTED
        viewModel.onPermissionStatusChanged(granted)
    }
}
