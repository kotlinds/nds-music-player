package me.nathanfallet.ndsmusicplayer.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.nathanfallet.ndsmusicplayer.domain.model.PlaybackState
import me.nathanfallet.ndsmusicplayer.presentation.NdsUiState
import me.nathanfallet.ndsmusicplayer.presentation.NdsViewModel

@Composable
fun PlayerBar(state: NdsUiState, viewModel: NdsViewModel) {
    BottomAppBar {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.selectedTrack?.name ?: "",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Loops: ${state.loopCount}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.setLoopCount(state.loopCount - 1) }) {
                    Text("−")
                }
                Text("${state.loopCount}", modifier = Modifier.padding(horizontal = 4.dp))
                IconButton(onClick = { viewModel.setLoopCount(state.loopCount + 1) }) {
                    Text("+")
                }
            }

            Row {
                when {
                    state.isConverting -> CircularProgressIndicator(modifier = Modifier.size(24.dp).padding(4.dp), strokeWidth = 2.dp)
                    state.playbackState == PlaybackState.PLAYING -> IconButton(onClick = viewModel::pause) {
                        Icon(Icons.Default.Pause, contentDescription = "Pause")
                    }
                    state.playbackState == PlaybackState.PAUSED -> IconButton(onClick = viewModel::resume) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Resume")
                    }
                    else -> {}
                }
                IconButton(
                    onClick = viewModel::stop,
                    enabled = state.playbackState != PlaybackState.IDLE || state.isConverting,
                ) {
                    Icon(Icons.Default.Stop, contentDescription = "Stop")
                }
            }
        }
    }
}
