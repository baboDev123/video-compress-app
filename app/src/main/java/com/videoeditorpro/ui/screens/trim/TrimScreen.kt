package com.videoeditorpro.ui.screens.trim

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.videoeditorpro.R
import com.videoeditorpro.core.ui.components.TimelineLabel
import com.videoeditorpro.core.ui.components.TrimTimeline
import com.videoeditorpro.core.ui.components.VideoPlayerView
import com.videoeditorpro.ui.viewmodel.TrimViewModel
import com.videoeditorpro.ui.viewmodel.VideoMetadataViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrimScreen(
    videoUri: String,
    videoName: String,
    onBack: () -> Unit,
    onProcessingStarted: () -> Unit,
    viewModel: TrimViewModel = hiltViewModel(),
    metadataViewModel: VideoMetadataViewModel = hiltViewModel(),
) {
    val startMs by viewModel.startMs.collectAsState()
    val endMs by viewModel.endMs.collectAsState()
    val metadata by metadataViewModel.metadata.collectAsState()
    val duration = metadata?.durationMs ?: 1L

    LaunchedEffect(videoUri) { metadataViewModel.load(videoUri) }
    LaunchedEffect(duration) { viewModel.initDuration(duration) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.trim)) },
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
            TrimTimeline(
                durationMs = duration,
                startMs = startMs,
                endMs = endMs,
                currentPositionMs = startMs,
                onRangeChange = { s, e -> viewModel.setRange(s, e) },
                onSeek = { },
            )
            Spacer(Modifier.height(8.dp))
            TimelineLabel(startMs, endMs)
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { viewModel.trim(videoUri, videoName, onProcessingStarted) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.export_trimmed))
            }
        }
    }
}
