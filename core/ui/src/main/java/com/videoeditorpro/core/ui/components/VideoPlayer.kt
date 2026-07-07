package com.videoeditorpro.core.ui.components

import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

@Composable
fun VideoPlayerView(
    videoUri: String,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = false,
    onPlayerReady: (ExoPlayer) -> Unit = {},
) {
    val context = LocalContext.current
    val exoPlayer = remember(videoUri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse(videoUri)))
            prepare()
            playWhenReady = autoPlay
        }
    }

    DisposableEffect(exoPlayer) {
        onPlayerReady(exoPlayer)
        onDispose {
            exoPlayer.release()
        }
    }

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                )
                useController = true
            }
        },
    )
}

@Composable
fun rememberExoPlayerSeekHandler(player: ExoPlayer?): (Long) -> Unit {
    return remember(player) {
        { positionMs: Long ->
            player?.seekTo(positionMs)
        }
    }
}

fun ExoPlayer.seekToMs(positionMs: Long) {
    seekTo(positionMs.coerceAtLeast(0))
}

fun ExoPlayer.currentPositionMs(): Long = currentPosition

fun ExoPlayer.setPlaybackSpeed(speed: Float) {
    setPlaybackSpeed(speed.coerceIn(0.25f, 4f))
}
