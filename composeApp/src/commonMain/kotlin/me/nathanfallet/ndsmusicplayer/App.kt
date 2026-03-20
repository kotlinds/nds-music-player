package me.nathanfallet.ndsmusicplayer

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import me.nathanfallet.ndsmusicplayer.di.appModule
import me.nathanfallet.ndsmusicplayer.presentation.NdsViewModel
import me.nathanfallet.ndsmusicplayer.presentation.ui.HomeScreen
import me.nathanfallet.ndsmusicplayer.presentation.ui.TrackListScreen
import org.koin.compose.KoinApplication
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App(initialFilePath: String? = null) {
    KoinApplication(application = { modules(appModule) }) {
        val viewModel = koinViewModel<NdsViewModel>()
        if (initialFilePath != null) {
            LaunchedEffect(Unit) {
                viewModel.loadRomFromPath(initialFilePath)
            }
        }
        MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
            AppContent(viewModel)
        }
    }
}

@Composable
private fun AppContent(viewModel: NdsViewModel) {
    val state by viewModel.uiState.collectAsState()
    when {
        state.error != null -> Box(
            modifier = Modifier.fillMaxSize().safeContentPadding(),
            contentAlignment = Alignment.Center,
        ) {
            Text("Error: ${state.error}")
        }
        // Show track list as soon as romInfo is available, even while still loading more SDATs
        state.romInfo != null -> TrackListScreen(state, viewModel)
        // Show full-screen spinner only on initial ROM load before any data arrives
        state.isRomLoading -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        else -> HomeScreen(viewModel)
    }
}
