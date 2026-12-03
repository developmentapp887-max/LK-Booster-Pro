package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.AppSettingsState
import com.example.model.AudioEffectsCapabilities
import com.example.model.NotificationStyleOption
import com.example.ui.theme.LocalLkColors

@Composable
fun SettingsScreen(
    settings: AppSettingsState,
    capabilities: AudioEffectsCapabilities,
    trackCount: Int,
    hasAudioPermission: Boolean,
    onBack: () -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetEdgeLighting: (Boolean) -> Unit,
    onSetKeepRunningBg: (Boolean) -> Unit,
    onSetNotificationStyle: (NotificationStyleOption) -> Unit,
    onSetPauseOnDisconnect: (Boolean) -> Unit,
    onRescanLibrary: () -> Unit
) {
    val lk = LocalLkColors.current
    val context = LocalContext.current
    val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(lk.bgDeep)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = lk.textPrimary
                )
            }
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleLarge,
                color = lk.textPrimary
            )
        }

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
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Appearance / Theme
                SettingsCard(title = "Appearance") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemeOptionTile(
                            label = "Dark",
                            icon = Icons.Rounded.DarkMode,
                            selected = settings.darkTheme,
                            onClick = { onSetDarkTheme(true) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_dark_option")
                        )
                        ThemeOptionTile(
                            label = "Light",
                            icon = Icons.Rounded.LightMode,
                            selected = !settings.darkTheme,
                            onClick = { onSetDarkTheme(false) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_light_option")
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsSwitchRow(
                        title = "Edge lighting",
                        subtitle = "Subtle animated neon border while playing music",
                        checked = settings.edgeLightingEnabled,
                        onCheckedChange = onSetEdgeLighting
                    )
                }

                // Library & Playback
                SettingsCard(title = "Library & Playback") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Local Audio Library",
                                style = MaterialTheme.typography.titleMedium,
                                color = lk.textPrimary
                            )
                            Text(
                                text = "$trackCount audio tracks indexed on device",
                                style = MaterialTheme.typography.bodyMedium,
                                color = lk.textSecondary
                            )
                        }
                        Button(
                            onClick = onRescanLibrary,
                            enabled = hasAudioPermission,
                            colors = ButtonDefaults.buttonColors(containerColor = lk.accentMint),
                            modifier = Modifier.testTag("settings_rescan_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = lk.bgDeep)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Rescan", color = lk.bgDeep)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    SettingsSwitchRow(
                        title = "Keep running in background",
                        subtitle = "Maintain foreground playback service & media controls",
                        checked = settings.keepRunningInBackground,
                        onCheckedChange = onSetKeepRunningBg
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingsSwitchRow(
                        title = "Pause on headset disconnect",
                        subtitle = "Automatically pause when wired/Bluetooth audio disconnects",
                        checked = settings.pauseOnHeadsetDisconnect,
                        onCheckedChange = onSetPauseOnDisconnect
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Notifications, contentDescription = null, tint = lk.accentCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Notification style", style = MaterialTheme.typography.bodyLarge, color = lk.textPrimary)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NotificationStyleOption.entries.forEach { style ->
                                val selected = settings.notificationStyle == style
                                Surface(
                                    modifier = Modifier.clickable { onSetNotificationStyle(style) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) lk.accentMint.copy(alpha = 0.16f) else lk.cardElevated,
                                    border = BorderStroke(1.dp, if (selected) lk.accentMint else lk.borderSubtle)
                                ) {
                                    Text(
                                        text = style.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) lk.accentMint else lk.textPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Hardware Audio Effects Capability Diagnostics
                SettingsCard(title = "Device Audio Engine Capabilities") {
                    CapabilityRow("Playback Speed & Independent Pitch", true)
                    CapabilityRow("Hardware Equalizer (${capabilities.equalizerBandCount} bands)", capabilities.equalizerSupported)
                    CapabilityRow("Bass Boost DSP", capabilities.bassBoostSupported)
                    CapabilityRow("Surround Virtualizer DSP", capabilities.virtualizerSupported)
                    CapabilityRow("Loudness Enhancer Gain", capabilities.loudnessEnhancerSupported)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = capabilities.statusNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = lk.textSecondary
                    )
                }

                // Permissions Status
                SettingsCard(title = "Permissions Status") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = if (hasAudioPermission) lk.accentMint else lk.accentGold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Local Audio Access", style = MaterialTheme.typography.titleMedium, color = lk.textPrimary)
                                Text(
                                    text = if (hasAudioPermission) "Granted" else "Not granted",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (hasAudioPermission) lk.accentMint else lk.accentGold
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null)
                                )
                                context.startActivity(intent)
                            }
                        ) {
                            Text("Manage", color = lk.textPrimary)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    CapabilityRow("Playback Notifications", notifGranted)
                }

                // Privacy & App Info
                SettingsCard(title = "Privacy & App Information") {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.PrivacyTip, contentDescription = null, tint = lk.accentMint)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "LK Booster operates 100% offline on your device. No accounts, no internet connection, no analytics tracking, and no audio uploads.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = lk.textSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = lk.accentCyan)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "LK Booster • Version 1.0 • Native Media3 + Android AudioFX",
                            style = MaterialTheme.typography.bodyMedium,
                            color = lk.textPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    val lk = LocalLkColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = lk.cardSurface,
        border = BorderStroke(1.dp, lk.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = lk.accentMint
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ThemeOptionTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lk = LocalLkColors.current
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) lk.accentMint.copy(alpha = 0.14f) else lk.cardElevated,
        border = BorderStroke(1.dp, if (selected) lk.accentMint else lk.borderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = if (selected) lk.accentMint else lk.textSecondary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = label, style = MaterialTheme.typography.titleMedium, color = lk.textPrimary)
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val lk = LocalLkColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = lk.textPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = lk.textSecondary)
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
private fun CapabilityRow(label: String, supported: Boolean) {
    val lk = LocalLkColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = lk.textPrimary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (supported) lk.accentMint else lk.textSecondary.copy(alpha = 0.5f),
                modifier = Modifier.padding(end = 4.dp)
            )
            Text(
                text = if (supported) "Supported" else "Awaiting / N/A",
                style = MaterialTheme.typography.labelSmall,
                color = if (supported) lk.accentMint else lk.textSecondary
            )
        }
    }
}
