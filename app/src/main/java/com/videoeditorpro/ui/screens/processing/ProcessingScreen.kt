package com.videoeditorpro.ui.screens.processing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.videoeditorpro.core.common.util.FormatUtils
import com.videoeditorpro.core.ui.components.EmptyStateView
import com.videoeditorpro.domain.model.ProcessingStatus
import com.videoeditorpro.ui.viewmodel.ProcessingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProcessingScreen(
    onBack: () -> Unit,
    viewModel: ProcessingViewModel = hiltViewModel(),
) {
    val jobs by viewModel.jobs.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.processing)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        if (jobs.isEmpty()) {
            EmptyStateView(
                title = stringResource(R.string.no_jobs),
                message = stringResource(R.string.no_jobs_desc),
                modifier = Modifier.fillMaxSize().padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(jobs) { job ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                                Text(job.inputName, style = MaterialTheme.typography.titleMedium)
                                Text(job.type.name, style = MaterialTheme.typography.labelMedium)
                                if (job.status == ProcessingStatus.RUNNING || job.status == ProcessingStatus.QUEUED) {
                                    LinearProgressIndicator(
                                        progress = { job.progress / 100f },
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    )
                                    Text(
                                        "${job.progress}% • ${FormatUtils.formatRemainingTime(job.estimatedRemainingSeconds)}",
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                } else {
                                    Text(job.status.name, style = MaterialTheme.typography.labelMedium)
                                    job.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                                }
                            }
                            when (job.status) {
                                ProcessingStatus.RUNNING -> {
                                    IconButton(onClick = { viewModel.pause(job.id) }) {
                                        Icon(Icons.Default.Pause, contentDescription = stringResource(R.string.pause))
                                    }
                                    IconButton(onClick = { viewModel.cancel(job.id) }) {
                                        Icon(Icons.Default.Cancel, contentDescription = stringResource(R.string.cancel))
                                    }
                                }
                                ProcessingStatus.PAUSED -> {
                                    IconButton(onClick = { viewModel.resume(job.id) }) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = stringResource(R.string.resume))
                                    }
                                    IconButton(onClick = { viewModel.cancel(job.id) }) {
                                        Icon(Icons.Default.Cancel, contentDescription = stringResource(R.string.cancel))
                                    }
                                }
                                ProcessingStatus.FAILED -> {
                                    IconButton(onClick = { viewModel.retry(job.id) }) {
                                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.retry))
                                    }
                                }
                                else -> Unit
                            }
                        }
                    }
                }
            }
        }
    }
}
