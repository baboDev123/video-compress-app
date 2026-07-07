package com.videoeditorpro.ui.screens.watermark

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.videoeditorpro.R
import com.videoeditorpro.core.ui.components.VideoPlayerView
import com.videoeditorpro.domain.model.WatermarkType
import com.videoeditorpro.ui.viewmodel.WatermarkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatermarkScreen(
    videoUri: String,
    videoName: String,
    onBack: () -> Unit,
    onProcessingStarted: () -> Unit,
    viewModel: WatermarkViewModel = hiltViewModel(),
) {
    val config by viewModel.config.collectAsState()

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { viewModel.updateConfig { c -> c.copy(imageUri = it.toString(), type = WatermarkType.IMAGE) } }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.watermark)) },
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

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WatermarkType.entries.forEach { type ->
                    FilterChip(
                        selected = config.type == type,
                        onClick = { viewModel.updateConfig { it.copy(type = type) } },
                        label = { Text(type.name) },
                    )
                }
            }

            if (config.type == WatermarkType.TEXT) {
                OutlinedTextField(
                    value = config.text,
                    onValueChange = { viewModel.updateConfig { c -> c.copy(text = it) } },
                    label = { Text(stringResource(R.string.watermark_text)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Button(onClick = { imagePicker.launch("image/*") }) {
                    Text(stringResource(R.string.pick_image))
                }
            }

            Text(stringResource(R.string.opacity))
            Slider(
                value = config.opacity,
                onValueChange = { viewModel.updateConfig { c -> c.copy(opacity = it) } },
                valueRange = 0.1f..1f,
            )
            Text(stringResource(R.string.size))
            Slider(
                value = config.size,
                onValueChange = { viewModel.updateConfig { c -> c.copy(size = it) } },
                valueRange = 0.05f..0.5f,
            )
            Text(stringResource(R.string.rotation))
            Slider(
                value = config.rotation,
                onValueChange = { viewModel.updateConfig { c -> c.copy(rotation = it) } },
                valueRange = -180f..180f,
            )
            Text(stringResource(R.string.position_x))
            Slider(
                value = config.positionX,
                onValueChange = { viewModel.updateConfig { c -> c.copy(positionX = it) } },
                valueRange = 0f..1f,
            )
            Text(stringResource(R.string.position_y))
            Slider(
                value = config.positionY,
                onValueChange = { viewModel.updateConfig { c -> c.copy(positionY = it) } },
                valueRange = 0f..1f,
            )

            Spacer(Modifier.height(8.dp))
            Button(onClick = { viewModel.apply(videoUri, videoName, onProcessingStarted) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.apply_watermark))
            }
        }
    }
}
