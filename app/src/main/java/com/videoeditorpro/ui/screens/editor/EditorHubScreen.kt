package com.videoeditorpro.ui.screens.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.videoeditorpro.core.ui.components.FeatureCard
import com.videoeditorpro.core.ui.components.VideoPlayerView
import com.videoeditorpro.navigation.EditorFeature
import com.videoeditorpro.ui.viewmodel.VideoMetadataViewModel

private data class EditorFeatureItem(
    val feature: EditorFeature,
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorHubScreen(
    videoUri: String,
    videoName: String,
    onBack: () -> Unit,
    onFeatureSelected: (EditorFeature) -> Unit,
    onPreview: () -> Unit,
    metadataViewModel: VideoMetadataViewModel = hiltViewModel(),
) {
    val metadata by metadataViewModel.metadata.collectAsState()

    LaunchedEffect(videoUri) { metadataViewModel.load(videoUri) }

    val features = listOf(
        EditorFeatureItem(EditorFeature.COMPRESS, stringResource(R.string.compress), stringResource(R.string.compress_desc), Icons.Default.Compress),
        EditorFeatureItem(EditorFeature.TRIM, stringResource(R.string.trim), stringResource(R.string.trim_desc), Icons.Default.ContentCut),
        EditorFeatureItem(EditorFeature.CROP, stringResource(R.string.crop), stringResource(R.string.crop_desc), Icons.Default.Crop),
        EditorFeatureItem(EditorFeature.WATERMARK, stringResource(R.string.watermark), stringResource(R.string.watermark_desc), Icons.Default.WaterDrop),
        EditorFeatureItem(EditorFeature.SPEED, stringResource(R.string.speed), stringResource(R.string.speed_desc), Icons.Default.Speed),
        EditorFeatureItem(EditorFeature.AUDIO, stringResource(R.string.audio_extract), stringResource(R.string.audio_extract_desc), Icons.Default.Audiotrack),
        EditorFeatureItem(EditorFeature.EXPORT, stringResource(R.string.export), stringResource(R.string.export_desc), Icons.Default.SaveAlt),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Column { Text(videoName, maxLines = 1); metadata?.let { Text("${it.width}x${it.height}", style = MaterialTheme.typography.labelSmall) } } },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    IconButton(onClick = onPreview) {
                        Icon(Icons.Default.PlayArrow, contentDescription = stringResource(R.string.preview))
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            VideoPlayerView(videoUri = videoUri, modifier = Modifier.fillMaxWidth().height(220.dp))
            Spacer(Modifier.height(8.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(features) { item ->
                    FeatureCard(
                        title = item.title,
                        subtitle = item.subtitle,
                        icon = item.icon,
                        onClick = { onFeatureSelected(item.feature) },
                    )
                }
            }
        }
    }
}
