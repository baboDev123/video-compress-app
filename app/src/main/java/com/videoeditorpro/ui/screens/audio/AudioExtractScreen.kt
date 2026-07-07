package com.videoeditorpro.ui.screens.audio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.videoeditorpro.domain.model.AudioExportFormat
import com.videoeditorpro.ui.viewmodel.AudioExtractViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioExtractScreen(
    videoUri: String,
    videoName: String,
    onBack: () -> Unit,
    onProcessingStarted: () -> Unit,
    viewModel: AudioExtractViewModel = hiltViewModel(),
) {
    val config by viewModel.config.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.audio_extract)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.format))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AudioExportFormat.entries.forEach { format ->
                    FilterChip(
                        selected = config.format == format,
                        onClick = { viewModel.setFormat(format) },
                        label = { Text(format.name) },
                    )
                }
            }
            Text(stringResource(R.string.bitrate))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(128, 192, 256, 320).forEach { kbps ->
                    FilterChip(
                        selected = config.bitrateKbps == kbps,
                        onClick = { viewModel.setBitrate(kbps) },
                        label = { Text("${kbps}k") },
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.high_quality))
                Switch(checked = config.highQuality, onCheckedChange = viewModel::setHighQuality)
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = { viewModel.extract(videoUri, videoName, onProcessingStarted) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.extract_audio))
            }
        }
    }
}
