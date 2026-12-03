package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Piano
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.EqPresetCatalog
import com.example.model.EqPresetDefinition
import com.example.model.EqPresetIcon
import com.example.ui.theme.LocalLkColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresetsBottomSheet(
    selectedPreset: String,
    onSelectPreset: (String) -> Unit,
    onResetToNormal: () -> Unit,
    onDismiss: () -> Unit
) {
    val lk = LocalLkColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = lk.cardSurface,
        contentColor = lk.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.presets_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = lk.textPrimary
                )
                IconButton(
                    onClick = {
                        onResetToNormal()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("presets_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = "Reset preset to Normal",
                        tint = lk.accentMint
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(EqPresetCatalog.allPresets, key = { it.name }) { preset ->
                    PresetGridItem(
                        preset = preset,
                        selected = preset.name == selectedPreset,
                        onClick = {
                            onSelectPreset(preset.name)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetGridItem(
    preset: EqPresetDefinition,
    selected: Boolean,
    onClick: () -> Unit
) {
    val lk = LocalLkColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("preset_card_${preset.name.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) lk.accentMint.copy(alpha = 0.14f) else lk.bgDeep.copy(alpha = 0.65f),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) lk.accentMint else lk.borderSubtle
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = presetIconVector(preset.icon),
                contentDescription = null,
                tint = if (selected) lk.accentMint else lk.textSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = preset.name,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) lk.accentMint else lk.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun presetIconVector(icon: EqPresetIcon): ImageVector {
    return when (icon) {
        EqPresetIcon.FLAT -> Icons.Rounded.Tune
        EqPresetIcon.BASS -> Icons.Rounded.VolumeUp
        EqPresetIcon.SUB -> Icons.Rounded.GraphicEq
        EqPresetIcon.ROCK -> Icons.Rounded.Bolt
        EqPresetIcon.POP -> Icons.Rounded.Favorite
        EqPresetIcon.HIPHOP -> Icons.Rounded.Audiotrack
        EqPresetIcon.JAZZ -> Icons.Rounded.Album
        EqPresetIcon.CLASSICAL -> Icons.Rounded.MusicNote
        EqPresetIcon.PIANO -> Icons.Rounded.Piano
        EqPresetIcon.VOCAL -> Icons.Rounded.Mic
        EqPresetIcon.DANCE -> Icons.Rounded.GraphicEq
        EqPresetIcon.ACOUSTIC -> Icons.Rounded.LibraryMusic
        EqPresetIcon.CUSTOM -> Icons.Rounded.Tune
    }
}
