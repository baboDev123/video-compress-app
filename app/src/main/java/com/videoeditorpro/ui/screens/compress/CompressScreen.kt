package com.videoeditorpro.ui.screens.compress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.videoeditorpro.R
import com.videoeditorpro.core.common.util.FormatUtils
import com.videoeditorpro.core.ui.components.VideoPlayerView
import com.videoeditorpro.domain.model.CompressionQuality
import com.videoeditorpro.domain.model.VideoCodec
import com.videoeditorpro.ui.viewmodel.CompressViewModel
import com.videoeditorpro.ui.viewmodel.VideoMetadataViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompressScreen(
    videoUri: String,
    videoName: String,
    onBack: () -> Unit,
    onProcessingStarted: () -> Unit,
    viewModel: CompressViewModel = hiltViewModel(),
    metadataViewModel: VideoMetadataViewModel = hiltViewModel(),
) {
    val config by viewModel.config.collectAsState()
    val estimation by viewModel.estimation.collectAsState()
    val metadata by metadataViewModel.metadata.collectAsState()
    var customBitrate by remember { mutableStateOf("") }
    var customWidth by remember { mutableStateOf("") }
    var customHeight by remember { mutableStateOf("") }
    var customFps by remember { mutableStateOf("") }

    LaunchedEffect(videoUri) {
        metadataViewModel.load(videoUri)
        viewModel.estimateSize(videoUri)
    }
    LaunchedEffect(config) { viewModel.estimateSize(videoUri) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.compress)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            VideoPlayerView(videoUri = videoUri, modifier = Modifier.fillMaxWidth().height(180.dp))

            Text(stringResource(R.string.quality), style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompressionQuality.entries.forEach { quality ->
                    FilterChip(
                        selected = config.quality == quality,
                        onClick = { viewModel.setQuality(quality) },
                        label = { Text(quality.name) },
                    )
                }
            }

            Text(stringResource(R.string.codec), style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(VideoCodec.H264, VideoCodec.H265, VideoCodec.MPEG4).forEach { codec ->
                    FilterChip(
                        selected = config.videoCodec == codec,
                        onClick = { viewModel.updateConfig { it.copy(videoCodec = codec) } },
                        label = { Text(codec.displayName) },
                    )
                }
            }

            OutlinedTextField(
                value = customWidth,
                onValueChange = { customWidth = it; viewModel.updateConfig { c -> c.copy(resolutionWidth = it.toIntOrNull(), quality = CompressionQuality.CUSTOM) } },
                label = { Text(stringResource(R.string.width)) },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = customHeight,
                onValueChange = { customHeight = it; viewModel.updateConfig { c -> c.copy(resolutionHeight = it.toIntOrNull(), quality = CompressionQuality.CUSTOM) } },
                label = { Text(stringResource(R.string.height)) },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = customBitrate,
                onValueChange = { customBitrate = it; viewModel.updateConfig { c -> c.copy(bitrateKbps = it.toIntOrNull(), quality = CompressionQuality.CUSTOM) } },
                label = { Text(stringResource(R.string.bitrate_kbps)) },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = customFps,
                onValueChange = { customFps = it; viewModel.updateConfig { c -> c.copy(frameRate = it.toIntOrNull()) } },
                label = { Text(stringResource(R.string.fps)) },
                modifier = Modifier.fillMaxWidth(),
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.preserve_audio))
                Switch(checked = config.preserveAudio, onCheckedChange = { enabled -> viewModel.updateConfig { it.copy(preserveAudio = enabled) } })
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.hardware_acceleration))
                Switch(checked = config.useHardwareAcceleration, onCheckedChange = { enabled -> viewModel.updateConfig { it.copy(useHardwareAcceleration = enabled) } })
            }

            estimation?.let { est ->
                Text(
                    stringResource(R.string.estimated_size, FormatUtils.formatFileSize(est.estimatedBytes)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                metadata?.let { meta ->
                    Text(
                        stringResource(R.string.original_size, FormatUtils.formatFileSize(meta.sizeBytes)),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { viewModel.compress(videoUri, videoName, onProcessingStarted) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.start_compression))
            }
        }
    }
}
