package com.videoeditorpro.ui.screens.crop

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
import com.videoeditorpro.core.ui.components.VideoPlayerView
import com.videoeditorpro.domain.model.CropAspectRatio
import com.videoeditorpro.ui.viewmodel.CropViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropScreen(
    videoUri: String,
    videoName: String,
    onBack: () -> Unit,
    onProcessingStarted: () -> Unit,
    viewModel: CropViewModel = hiltViewModel(),
) {
    val config by viewModel.config.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.crop)) },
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
        ) {
            VideoPlayerView(videoUri = videoUri, modifier = Modifier.fillMaxWidth().height(200.dp))
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.aspect_ratio), style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                CropAspectRatio.entries.forEach { ratio ->
                    FilterChip(
                        selected = config.aspectRatio == ratio,
                        onClick = { viewModel.setAspectRatio(ratio) },
                        label = { Text(ratio.label) },
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.rotate_90))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 90, 180, 270).forEach { deg ->
                        FilterChip(
                            selected = config.rotationDegrees == deg,
                            onClick = { viewModel.updateConfig { it.copy(rotationDegrees = deg) } },
                            label = { Text("${deg}°") },
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.flip_horizontal))
                Switch(checked = config.flipHorizontal, onCheckedChange = { enabled -> viewModel.updateConfig { it.copy(flipHorizontal = enabled) } })
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.flip_vertical))
                Switch(checked = config.flipVertical, onCheckedChange = { enabled -> viewModel.updateConfig { it.copy(flipVertical = enabled) } })
            }
            Spacer(Modifier.height(24.dp))
            Button(onClick = { viewModel.crop(videoUri, videoName, onProcessingStarted) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.apply_crop))
            }
        }
    }
}
