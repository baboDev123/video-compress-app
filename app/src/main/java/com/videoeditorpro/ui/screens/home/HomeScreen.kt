package com.videoeditorpro.ui.screens.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.videoeditorpro.R
import com.videoeditorpro.core.common.util.FormatUtils
import com.videoeditorpro.core.ui.components.EmptyStateView
import com.videoeditorpro.core.ui.components.FeatureCard
import com.videoeditorpro.core.ui.components.LoadingOverlay
import com.videoeditorpro.core.ui.components.ProcessingProgressCard
import com.videoeditorpro.domain.model.ProcessingStatus
import com.videoeditorpro.ui.viewmodel.HomeViewModel
import androidx.compose.material.icons.filled.Add

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToEditor: (String, String) -> Unit,
    onNavigateToFiles: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToProcessing: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val videos by viewModel.videos.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val activeJobs by viewModel.activeJobs.collectAsState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val context = LocalContext.current

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        uri?.let {
            context.contentResolver.takePersistableUriPermission(
                it,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
            val name = context.contentResolver.query(it, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && nameIndex >= 0) cursor.getString(nameIndex) else "video"
            } ?: "video"
            onNavigateToEditor(it.toString(), name)
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onNavigateToProcessing) {
                        Icon(Icons.Default.Sync, contentDescription = stringResource(R.string.processing))
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings))
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { pickerLauncher.launch(arrayOf("video/*")) }) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.pick_video))
            }
        },
    ) { padding ->
        if (isLoading) {
            LoadingOverlay(modifier = Modifier.padding(padding))
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val runningJobs = activeJobs.filter {
                it.status == ProcessingStatus.RUNNING || it.status == ProcessingStatus.QUEUED
            }
            if (runningJobs.isNotEmpty()) {
                item {
                    Text(stringResource(R.string.active_jobs), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                }
                items(runningJobs) { job ->
                    ProcessingProgressCard(
                        title = job.inputName,
                        progress = job.progress,
                        remainingSeconds = job.estimatedRemainingSeconds,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            item {
                Text(stringResource(R.string.quick_actions), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
            }
            item {
                FeatureCard(
                    title = stringResource(R.string.file_manager),
                    subtitle = stringResource(R.string.file_manager_desc),
                    icon = Icons.Default.Folder,
                    onClick = onNavigateToFiles,
                )
            }
            item {
                FeatureCard(
                    title = stringResource(R.string.history),
                    subtitle = stringResource(R.string.history_desc),
                    icon = Icons.Default.History,
                    onClick = onNavigateToHistory,
                )
            }

            item {
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.recent_videos), style = MaterialTheme.typography.titleMedium)
            }

            if (videos.isEmpty()) {
                item {
                    EmptyStateView(
                        title = stringResource(R.string.no_videos),
                        message = stringResource(R.string.no_videos_desc),
                        icon = Icons.Default.VideoCall,
                        modifier = Modifier.height(240.dp),
                    )
                }
            } else {
                items(videos) { video ->
                    FeatureCard(
                        title = video.displayName,
                        subtitle = "${FormatUtils.formatDuration(video.durationMs)} • ${FormatUtils.formatFileSize(video.sizeBytes)}",
                        icon = Icons.Default.Compress,
                        onClick = { onNavigateToEditor(video.uri, video.displayName) },
                    )
                }
            }
        }
    }
}
