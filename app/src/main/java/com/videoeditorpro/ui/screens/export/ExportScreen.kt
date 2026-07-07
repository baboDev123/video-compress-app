package com.videoeditorpro.ui.screens.export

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import com.videoeditorpro.domain.model.ExportFormat
import com.videoeditorpro.domain.model.VideoCodec
import com.videoeditorpro.ui.viewmodel.ExportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(
    videoUri: String,
    videoName: String,
    onBack: () -> Unit,
    onProcessingStarted: () -> Unit,
    viewModel: ExportViewModel = hiltViewModel(),
) {
    val config by viewModel.config.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.export)) },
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
            OutlinedTextField(
                value = config.fileName,
                onValueChange = { name -> viewModel.updateConfig { it.copy(fileName = name) } },
                label = { Text(stringResource(R.string.filename)) },
                modifier = Modifier.fillMaxWidth(),
            )

            Text(stringResource(R.string.format))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExportFormat.entries.forEach { format ->
                    FilterChip(
                        selected = config.format == format,
                        onClick = { viewModel.updateConfig { c -> c.copy(format = format) } },
                        label = { Text(format.name) },
                    )
                }
            }

            Text(stringResource(R.string.codec))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(VideoCodec.H264, VideoCodec.H265, VideoCodec.VP9).forEach { codec ->
                    FilterChip(
                        selected = config.videoCodec == codec,
                        onClick = { viewModel.updateConfig { c -> c.copy(videoCodec = codec) } },
                        label = { Text(codec.displayName) },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Button(onClick = { viewModel.export(videoUri, videoName, onProcessingStarted) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.start_export))
            }
        }
    }
}
