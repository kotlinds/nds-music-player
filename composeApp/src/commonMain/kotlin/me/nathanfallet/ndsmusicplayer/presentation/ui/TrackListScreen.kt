package me.nathanfallet.ndsmusicplayer.presentation.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.nathanfallet.ndsmusicplayer.presentation.NdsUiState
import me.nathanfallet.ndsmusicplayer.presentation.NdsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackListScreen(state: NdsUiState, viewModel: NdsViewModel) {
    val expanded = remember {
        mutableStateMapOf<Int, Boolean>().apply {
            state.sdats.indices.forEach { put(it, true) }
        }
    }
    // Keep expanded map in sync as new SDATs arrive during progressive loading
    state.sdats.indices.forEach { i -> if (!expanded.containsKey(i)) expanded[i] = true }

    var query by remember { mutableStateOf("") }
    // Flat list of (sdatIndex, trackIndex) matching the query
    val searchResults = remember(query, state.sdats) {
        if (query.isBlank()) emptyList()
        else state.sdats.flatMapIndexed { sdatIndex, sdat ->
            sdat.tracks
                .filter { it.name.contains(query, ignoreCase = true) }
                .map { track -> Triple(sdatIndex, track.index, track) }
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(title = {
                    Column {
                        Text(state.romInfo?.gameTitle ?: "")
                        if (state.romInfo?.gameCode?.isNotEmpty() == true) {
                            Text(state.romInfo.gameCode, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                })
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search tracks…") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                )
                if (state.isRomLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        },
        bottomBar = {
            if (state.selectedTrack != null) {
                PlayerBar(state, viewModel)
            }
        },
    ) { padding ->
        LazyColumn(contentPadding = padding) {
            if (query.isNotBlank()) {
                itemsIndexed(searchResults, key = { _, item -> "search_${item.first}_${item.second}" }) { _, item ->
                    val (sdatIndex, trackIndex, track) = item
                    val isSelected = state.selectedTrack?.sdatIndex == sdatIndex &&
                        state.selectedTrack.trackIndex == trackIndex
                    val isConverting = isSelected && state.isConverting
                    ListItem(
                        headlineContent = { Text(track.name) },
                        supportingContent = { Text(state.sdats[sdatIndex].path) },
                        trailingContent = {
                            if (isConverting) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Text("#${track.index}")
                            }
                        },
                        colors = if (isSelected)
                            ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        else
                            ListItemDefaults.colors(),
                        modifier = Modifier.clickable { viewModel.selectTrack(sdatIndex, trackIndex) },
                    )
                    HorizontalDivider()
                }
            } else {
                state.sdats.forEachIndexed { sdatIndex, sdat ->
                    item(key = "header_$sdatIndex") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expanded[sdatIndex] = !(expanded[sdatIndex] ?: true) }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = sdat.path,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = if (expanded[sdatIndex] != false) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                            )
                        }
                        HorizontalDivider()
                    }

                    if (expanded[sdatIndex] != false) {
                        itemsIndexed(sdat.tracks, key = { trackIndex, _ -> "track_${sdatIndex}_$trackIndex" }) { trackIndex, track ->
                            val isSelected = state.selectedTrack?.sdatIndex == sdatIndex &&
                                state.selectedTrack.trackIndex == trackIndex
                            val isConverting = isSelected && state.isConverting
                            ListItem(
                                headlineContent = { Text(track.name) },
                                supportingContent = { Text("Vol: ${track.volume}") },
                                trailingContent = {
                                    if (isConverting) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    } else {
                                        Text("#${track.index}")
                                    }
                                },
                                colors = if (isSelected)
                                    ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                                else
                                    ListItemDefaults.colors(),
                                modifier = Modifier.clickable { viewModel.selectTrack(sdatIndex, trackIndex) },
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}
