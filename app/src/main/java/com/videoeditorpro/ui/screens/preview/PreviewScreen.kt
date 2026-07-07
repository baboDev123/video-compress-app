package com.videoeditorpro.ui.screens.preview

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.videoeditorpro.core.common.util.FormatUtils
import com.videoeditorpro.core.ui.components.VideoPlayerView
import com.videoeditorpro.ui.viewmodel.VideoMetadataViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewScreen(
    videoUri: String,
    onBack: () -> Unit,
    metadataViewModel: VideoMetadataViewModel = hiltViewModel(),
) {
    val metadata by metadataViewModel.metadata.collectAsState()

    LaunchedEffect(videoUri) { metadataViewModel.load(videoUri) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.preview)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            VideoPlayerView(videoUri = videoUri, autoPlay = true, modifier = Modifier.fillMaxWidth().height(280.dp))
            Spacer(Modifier.height(16.dp))
            metadata?.let { meta ->
                Text("${meta.width} x ${meta.height} @ ${meta.frameRate.toInt()}fps")
                Text(FormatUtils.formatDuration(meta.durationMs))
                Text(FormatUtils.formatFileSize(meta.sizeBytes))
                Text("Video: ${meta.videoCodec} | Audio: ${meta.audioCodec}")
            }
        }
    }
}
