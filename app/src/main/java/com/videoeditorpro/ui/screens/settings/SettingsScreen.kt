package com.videoeditorpro.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.videoeditorpro.R
import com.videoeditorpro.domain.model.CompressionQuality
import com.videoeditorpro.domain.model.ExportFormat
import com.videoeditorpro.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val prefs by viewModel.preferences.collectAsState()
    val isDark = prefs.darkMode ?: androidx.compose.foundation.isSystemInDarkTheme()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.dark_mode))
                Switch(checked = isDark, onCheckedChange = { viewModel.setDarkMode(it) })
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.hardware_acceleration))
                Switch(
                    checked = prefs.useHardwareAcceleration,
                    onCheckedChange = { enabled -> viewModel.updatePreferences { it.copy(useHardwareAcceleration = enabled) } },
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.show_size_estimation))
                Switch(
                    checked = prefs.showSizeEstimation,
                    onCheckedChange = { enabled -> viewModel.updatePreferences { it.copy(showSizeEstimation = enabled) } },
                )
            }
            Text(stringResource(R.string.default_export_format), style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExportFormat.entries.forEach { format ->
                    FilterChip(
                        selected = prefs.defaultExportFormat == format,
                        onClick = { viewModel.updatePreferences { it.copy(defaultExportFormat = format) } },
                        label = { Text(format.name) },
                    )
                }
            }
            Text(stringResource(R.string.default_compression), style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompressionQuality.entries.filter { it != CompressionQuality.CUSTOM }.forEach { quality ->
                    FilterChip(
                        selected = prefs.defaultCompressionQuality == quality,
                        onClick = { viewModel.updatePreferences { it.copy(defaultCompressionQuality = quality) } },
                        label = { Text(quality.name) },
                    )
                }
            }
        }
    }
}
