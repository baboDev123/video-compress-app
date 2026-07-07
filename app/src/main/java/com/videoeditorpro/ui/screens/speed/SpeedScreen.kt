package com.videoeditorpro.ui.screens.speed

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
import com.videoeditorpro.core.ui.components.VideoPlayerView
import com.videoeditorpro.ui.viewmodel.SpeedViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeedScreen(
    videoUri: String,
    videoName: String,
    onBack: () -> Unit,
    onProcessingStarted: () -> Unit,
    viewModel: SpeedViewModel = hiltViewModel(),
) {
    val config by viewModel.config.collectAsState()
    val speeds = listOf(0.25f, 0.5f, 1f, 1.5f, 2f, 3f, 4f)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.speed)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            VideoPlayerView(videoUri = videoUri, modifier = Modifier.fillMaxWidth().height(200.dp))
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                speeds.forEach { speed ->
                    FilterChip(
                        selected = config.speed == speed,
                        onClick = { viewModel.setSpeed(speed) },
                        label = { Text("${speed}x") },
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.maintain_pitch))
                Switch(checked = config.maintainPitch, onCheckedChange = viewModel::setMaintainPitch)
            }
            Spacer(Modifier.height(24.dp))
            Button(onClick = { viewModel.apply(videoUri, videoName, onProcessingStarted) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.apply_speed))
            }
        }
    }
}
