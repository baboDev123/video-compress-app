package com.videoeditorpro.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.videoeditorpro.ui.screens.audio.AudioExtractScreen
import com.videoeditorpro.ui.screens.compress.CompressScreen
import com.videoeditorpro.ui.screens.crop.CropScreen
import com.videoeditorpro.ui.screens.editor.EditorHubScreen
import com.videoeditorpro.ui.screens.export.ExportScreen
import com.videoeditorpro.ui.screens.files.FilesScreen
import com.videoeditorpro.ui.screens.history.HistoryScreen
import com.videoeditorpro.ui.screens.home.HomeScreen
import com.videoeditorpro.ui.screens.preview.PreviewScreen
import com.videoeditorpro.ui.screens.processing.ProcessingScreen
import com.videoeditorpro.ui.screens.settings.SettingsScreen
import com.videoeditorpro.ui.screens.speed.SpeedScreen
import com.videoeditorpro.ui.screens.trim.TrimScreen
import com.videoeditorpro.ui.screens.watermark.WatermarkScreen

@Composable
fun VideoEditorNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val videoUriArg = navArgument("videoUri") { type = NavType.StringType }
    val videoNameArg = navArgument("videoName") { type = NavType.StringType }

    NavHost(navController = navController, startDestination = Routes.HOME, modifier = modifier) {
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToEditor = { uri, name -> navController.navigate(Routes.editor(uri, name)) },
                onNavigateToFiles = { navController.navigate(Routes.FILES) },
                onNavigateToHistory = { navController.navigate(Routes.HISTORY) },
                onNavigateToProcessing = { navController.navigate(Routes.PROCESSING) },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.FILES) {
            FilesScreen(
                onBack = { navController.popBackStack() },
                onVideoSelected = { uri, name -> navController.navigate(Routes.editor(uri, name)) },
            )
        }
        composable(Routes.HISTORY) {
            HistoryScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.PROCESSING) {
            ProcessingScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.EDITOR, arguments = listOf(videoUriArg, videoNameArg)) { entry ->
            val uri = Routes.decode(entry.arguments?.getString("videoUri").orEmpty())
            val name = Routes.decode(entry.arguments?.getString("videoName").orEmpty())
            EditorHubScreen(
                videoUri = uri,
                videoName = name,
                onBack = { navController.popBackStack() },
                onFeatureSelected = { feature ->
                    when (feature) {
                        EditorFeature.COMPRESS -> navController.navigate(Routes.compress(uri, name))
                        EditorFeature.TRIM -> navController.navigate(Routes.trim(uri, name))
                        EditorFeature.CROP -> navController.navigate(Routes.crop(uri, name))
                        EditorFeature.WATERMARK -> navController.navigate(Routes.watermark(uri, name))
                        EditorFeature.SPEED -> navController.navigate(Routes.speed(uri, name))
                        EditorFeature.AUDIO -> navController.navigate(Routes.audio(uri, name))
                        EditorFeature.EXPORT -> navController.navigate(Routes.export(uri, name))
                    }
                },
                onPreview = { navController.navigate(Routes.preview(uri)) },
            )
        }
        composable(Routes.COMPRESS, arguments = listOf(videoUriArg, videoNameArg)) { entry ->
            CompressScreen(
                videoUri = Routes.decode(entry.arguments?.getString("videoUri").orEmpty()),
                videoName = Routes.decode(entry.arguments?.getString("videoName").orEmpty()),
                onBack = { navController.popBackStack() },
                onProcessingStarted = { navController.navigate(Routes.PROCESSING) },
            )
        }
        composable(Routes.TRIM, arguments = listOf(videoUriArg, videoNameArg)) { entry ->
            TrimScreen(
                videoUri = Routes.decode(entry.arguments?.getString("videoUri").orEmpty()),
                videoName = Routes.decode(entry.arguments?.getString("videoName").orEmpty()),
                onBack = { navController.popBackStack() },
                onProcessingStarted = { navController.navigate(Routes.PROCESSING) },
            )
        }
        composable(Routes.CROP, arguments = listOf(videoUriArg, videoNameArg)) { entry ->
            CropScreen(
                videoUri = Routes.decode(entry.arguments?.getString("videoUri").orEmpty()),
                videoName = Routes.decode(entry.arguments?.getString("videoName").orEmpty()),
                onBack = { navController.popBackStack() },
                onProcessingStarted = { navController.navigate(Routes.PROCESSING) },
            )
        }
        composable(Routes.WATERMARK, arguments = listOf(videoUriArg, videoNameArg)) { entry ->
            WatermarkScreen(
                videoUri = Routes.decode(entry.arguments?.getString("videoUri").orEmpty()),
                videoName = Routes.decode(entry.arguments?.getString("videoName").orEmpty()),
                onBack = { navController.popBackStack() },
                onProcessingStarted = { navController.navigate(Routes.PROCESSING) },
            )
        }
        composable(Routes.SPEED, arguments = listOf(videoUriArg, videoNameArg)) { entry ->
            SpeedScreen(
                videoUri = Routes.decode(entry.arguments?.getString("videoUri").orEmpty()),
                videoName = Routes.decode(entry.arguments?.getString("videoName").orEmpty()),
                onBack = { navController.popBackStack() },
                onProcessingStarted = { navController.navigate(Routes.PROCESSING) },
            )
        }
        composable(Routes.AUDIO, arguments = listOf(videoUriArg, videoNameArg)) { entry ->
            AudioExtractScreen(
                videoUri = Routes.decode(entry.arguments?.getString("videoUri").orEmpty()),
                videoName = Routes.decode(entry.arguments?.getString("videoName").orEmpty()),
                onBack = { navController.popBackStack() },
                onProcessingStarted = { navController.navigate(Routes.PROCESSING) },
            )
        }
        composable(Routes.EXPORT, arguments = listOf(videoUriArg, videoNameArg)) { entry ->
            ExportScreen(
                videoUri = Routes.decode(entry.arguments?.getString("videoUri").orEmpty()),
                videoName = Routes.decode(entry.arguments?.getString("videoName").orEmpty()),
                onBack = { navController.popBackStack() },
                onProcessingStarted = { navController.navigate(Routes.PROCESSING) },
            )
        }
        composable(Routes.PREVIEW, arguments = listOf(navArgument("videoUri") { type = NavType.StringType })) { entry ->
            PreviewScreen(
                videoUri = Routes.decode(entry.arguments?.getString("videoUri").orEmpty()),
                onBack = { navController.popBackStack() },
            )
        }
    }
}
