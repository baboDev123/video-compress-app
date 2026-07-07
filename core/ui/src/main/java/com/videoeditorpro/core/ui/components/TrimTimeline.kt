package com.videoeditorpro.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.videoeditorpro.core.common.util.FormatUtils

@Composable
fun TrimTimeline(
    durationMs: Long,
    startMs: Long,
    endMs: Long,
    currentPositionMs: Long,
    onRangeChange: (startMs: Long, endMs: Long) -> Unit,
    onSeek: (positionMs: Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    var dragTarget by remember { mutableStateOf<DragTarget?>(null) }
    var localStart by remember(startMs) { mutableFloatStateOf(startMs.toFloat() / durationMs.coerceAtLeast(1)) }
    var localEnd by remember(endMs) { mutableFloatStateOf(endMs.toFloat() / durationMs.coerceAtLeast(1)) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .pointerInput(durationMs) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val fraction = offset.x / size.width
                        dragTarget = when {
                            kotlin.math.abs(fraction - localStart) < 0.05f -> DragTarget.START
                            kotlin.math.abs(fraction - localEnd) < 0.05f -> DragTarget.END
                            else -> DragTarget.PLAYHEAD
                        }
                    },
                    onDrag = { change, _ ->
                        val fraction = (change.position.x / size.width).coerceIn(0f, 1f)
                        when (dragTarget) {
                            DragTarget.START -> {
                                localStart = fraction.coerceAtMost(localEnd - 0.01f)
                                onRangeChange((localStart * durationMs).toLong(), (localEnd * durationMs).toLong())
                            }
                            DragTarget.END -> {
                                localEnd = fraction.coerceAtLeast(localStart + 0.01f)
                                onRangeChange((localStart * durationMs).toLong(), (localEnd * durationMs).toLong())
                            }
                            DragTarget.PLAYHEAD -> onSeek((fraction * durationMs).toLong())
                            null -> Unit
                        }
                    },
                    onDragEnd = { dragTarget = null },
                )
            },
    ) {
        val trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
        val selectedColor = MaterialTheme.colorScheme.primary
        Box(
            Modifier
                .fillMaxWidth(localEnd - localStart)
                .height(56.dp)
                .background(selectedColor.copy(alpha = 0.5f)),
        )
    }
}

private enum class DragTarget { START, END, PLAYHEAD }

@Composable
fun TimelineLabel(startMs: Long, endMs: Long) {
    androidx.compose.material3.Text(
        text = "${FormatUtils.formatDuration(startMs)} — ${FormatUtils.formatDuration(endMs)}",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
