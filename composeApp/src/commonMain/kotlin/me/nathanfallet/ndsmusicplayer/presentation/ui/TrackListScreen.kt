package me.nathanfallet.ndsmusicplayer.presentation.ui

import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.nathanfallet.ndsmusicplayer.presentation.NdsUiState
import me.nathanfallet.ndsmusicplayer.presentation.NdsViewModel
import me.nathanfallet.ndsmusicplayer.presentation.ui.components.SearchField
import me.nathanfallet.ndsmusicplayer.presentation.ui.components.SdatSectionHeader
import me.nathanfallet.ndsmusicplayer.presentation.ui.components.TrackRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackListScreen(state: NdsUiState, viewModel: NdsViewModel) {
    val expanded = remember { mutableStateMapOf<Int, Boolean>() }
    state.sdats.indices.forEach { i -> if (!expanded.containsKey(i)) expanded[i] = true }

    var query by remember { mutableStateOf("") }
    val searchResults = remember(query, state.sdats, state.trackMappings) {
        if (query.isBlank()) emptyList()
        else state.sdats.flatMapIndexed { sdatIndex, sdat ->
            val sdatKey = sdat.path.substringAfterLast("/")
            sdat.tracks
                .filter { track ->
                    val displayName = state.trackMappings?.get(sdatKey)?.get(track.name)
                    track.name.contains(query, ignoreCase = true) ||
                        displayName?.contains(query, ignoreCase = true) == true
                }
                .map { track -> Triple(sdatIndex, track.index, track) }
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(state.gameTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (state.romInfo?.gameCode?.isNotEmpty() == true) {
                                Text(
                                    state.romInfo.gameCode,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                )
                SearchField(
                    query = query,
                    onQueryChange = { query = it },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                if (state.isRomLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
            }
        },
        bottomBar = {
            Column {
                if (state.trackError != null) {
                    Surface(color = MaterialTheme.colorScheme.errorContainer) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = state.trackError,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                    }
                }
                if (state.selectedTrack != null) {
                    PlayerBar(state, viewModel)
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        LazyColumn(contentPadding = padding) {
            if (query.isNotBlank()) {
                itemsIndexed(
                    searchResults,
                    key = { _, item -> "search_${item.first}_${item.second}" },
                ) { _, item ->
                    val (sdatIndex, trackIndex, track) = item
                    val isSelected = state.selectedTrack?.sdatIndex == sdatIndex &&
                        state.selectedTrack.trackIndex == trackIndex
                    val sdatKey = state.sdats[sdatIndex].path.substringAfterLast("/")
                    TrackRow(
                        track = track,
                        isSelected = isSelected,
                        isConverting = isSelected && state.isConverting,
                        displayName = state.trackMappings?.get(sdatKey)?.get(track.name),
                        subtitle = sdatKey,
                        onClick = { viewModel.selectTrack(sdatIndex, trackIndex) },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            } else {
                state.sdats.forEachIndexed { sdatIndex, sdat ->
                    item(key = "header_$sdatIndex") {
                        SdatSectionHeader(
                            path = sdat.path,
                            trackCount = sdat.tracks.size,
                            expanded = expanded[sdatIndex] != false,
                            onClick = { expanded[sdatIndex] = !(expanded[sdatIndex] ?: true) },
                        )
                    }
                    if (expanded[sdatIndex] != false) {
                        itemsIndexed(
                            sdat.tracks,
                            key = { trackIndex, _ -> "track_${sdatIndex}_$trackIndex" },
                        ) { trackIndex, track ->
                            val isSelected = state.selectedTrack?.sdatIndex == sdatIndex &&
                                state.selectedTrack.trackIndex == trackIndex
                            TrackRow(
                                track = track,
                                isSelected = isSelected,
                                isConverting = isSelected && state.isConverting,
                                displayName = state.trackMappings?.get(sdat.path.substringAfterLast("/"))?.get(track.name),
                                onClick = { viewModel.selectTrack(sdatIndex, trackIndex) },
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }
}
