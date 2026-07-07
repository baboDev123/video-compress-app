package com.videoeditorpro

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.videoeditorpro.core.ui.theme.VideoEditorTheme
import com.videoeditorpro.navigation.VideoEditorNavHost
import com.videoeditorpro.ui.viewmodel.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VideoEditorAppContent()
        }
    }
}

@Composable
fun VideoEditorAppContent(settingsViewModel: SettingsViewModel = hiltViewModel()) {
    val prefs by settingsViewModel.preferences.collectAsState()
    val darkTheme = prefs.darkMode ?: androidx.compose.foundation.isSystemInDarkTheme()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { }

    val permissions = buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.READ_MEDIA_VIDEO)
            add(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val needsPermission = permissions.any {
        ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
    }
    if (needsPermission) {
        permissionLauncher.launch(permissions.toTypedArray())
    }

    VideoEditorTheme(darkTheme = darkTheme) {
        val navController = rememberNavController()
        Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
            VideoEditorNavHost(
                navController = navController,
                modifier = Modifier.fillMaxSize().padding(padding),
            )
        }
    }
}
