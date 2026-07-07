package com.videoeditorpro.ui.screens.files

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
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
import com.videoeditorpro.core.ui.components.EmptyStateView
import com.videoeditorpro.core.ui.components.FeatureCard
import com.videoeditorpro.ui.viewmodel.FilesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilesScreen(
    onBack: () -> Unit,
    onVideoSelected: (String, String) -> Unit,
    viewModel: FilesViewModel = hiltViewModel(),
) {
    val videos by viewModel.videos.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadVideos() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.file_manager)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        if (videos.isEmpty()) {
            EmptyStateView(
                title = stringResource(R.string.no_videos),
                message = stringResource(R.string.no_videos_desc),
                modifier = Modifier.fillMaxSize().padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(videos) { video ->
                    FeatureCard(
                        title = video.displayName,
                        subtitle = "${FormatUtils.formatDuration(video.durationMs)} • ${FormatUtils.formatFileSize(video.sizeBytes)}",
                        icon = Icons.Default.Share,
                        onClick = { onVideoSelected(video.uri, video.displayName) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
