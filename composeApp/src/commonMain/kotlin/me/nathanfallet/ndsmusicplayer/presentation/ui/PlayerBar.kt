package me.nathanfallet.ndsmusicplayer.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.nathanfallet.ndsmusicplayer.domain.model.PlaybackState
import me.nathanfallet.ndsmusicplayer.presentation.NdsUiState
import me.nathanfallet.ndsmusicplayer.presentation.NdsViewModel

@Composable
fun PlayerBar(state: NdsUiState, viewModel: NdsViewModel) {
    var isDragging by remember { mutableStateOf(false) }
    var dragValue by remember { mutableFloatStateOf(0f) }
    val progress = if (state.durationTicks > 0)
        (state.playbackTick.toFloat() / state.durationTicks.toFloat()).coerceIn(0f, 1f)
    else 0f

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
        tonalElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            // Seekable progress bar
            Slider(
                value = if (isDragging) dragValue else progress,
                onValueChange = { isDragging = true; dragValue = it },
                onValueChangeFinished = {
                    viewModel.seekTo((dragValue * state.durationTicks).toLong())
                    isDragging = false
                },
                enabled = state.durationTicks > 0 && !state.isConverting,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .height(24.dp),
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledThumbColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                    disabledActiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                ),
            )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 10.dp),
        ) {
            // Row 1: track info
            val trackDisplayName = state.selectedTrack?.let { sel ->
                val sdatFilename = state.sdats.getOrNull(sel.sdatIndex)?.path?.substringAfterLast("/")
                state.trackMappings?.get(sdatFilename)?.get(sel.name) ?: sel.name
            } ?: ""
            Text(
                text = trackDisplayName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = state.gameTitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            // Row 2: loop (left) | playback controls (center) | stop (right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                // Loop counter — left
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    IconButton(
                        onClick = { viewModel.setLoopCount(state.loopCount - 1) },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Text(
                            "−",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        state.loopCount.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold,
                    )
                    IconButton(
                        onClick = { viewModel.setLoopCount(state.loopCount + 1) },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Text(
                            "+",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Playback controls — center
                Row(
                    modifier = Modifier.weight(2f),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = viewModel::selectPreviousTrack) {
                        Icon(
                            Icons.Filled.SkipPrevious,
                            contentDescription = "Previous",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    when {
                        state.isConverting -> CircularProgressIndicator(
                            modifier = Modifier.size(36.dp).padding(4.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                        )

                        state.playbackState == PlaybackState.PLAYING -> IconButton(onClick = viewModel::pause) {
                            Icon(
                                Icons.Filled.PauseCircle,
                                contentDescription = "Pause",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp),
                            )
                        }

                        else -> IconButton(
                            onClick = viewModel::resume,
                            enabled = state.playbackState == PlaybackState.PAUSED,
                        ) {
                            Icon(
                                Icons.Filled.PlayCircle,
                                contentDescription = "Play",
                                tint = if (state.playbackState == PlaybackState.PAUSED)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp),
                            )
                        }
                    }
                    IconButton(onClick = viewModel::selectNextTrack) {
                        Icon(
                            Icons.Filled.SkipNext,
                            contentDescription = "Next",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }

                // Stop — right
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    IconButton(
                        onClick = viewModel::stop,
                        enabled = state.playbackState != PlaybackState.IDLE || state.isConverting,
                    ) {
                        Icon(
                            Icons.Filled.StopCircle,
                            contentDescription = "Stop",
                            tint = if (state.playbackState != PlaybackState.IDLE || state.isConverting)
                                MaterialTheme.colorScheme.onSurface
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }
        }
        }
    }
}
