package me.nathanfallet.ndsmusicplayer.presentation

import me.nathanfallet.ndsmusicplayer.domain.model.NdsRomInfo
import me.nathanfallet.ndsmusicplayer.domain.model.PlaybackState
import me.nathanfallet.ndsmusicplayer.domain.model.SdatSection
import me.nathanfallet.ndsmusicplayer.domain.model.TrackSelection

data class NdsUiState(
    val romInfo: NdsRomInfo? = null,
    val sdats: List<SdatSection> = emptyList(),
    val selectedTrack: TrackSelection? = null,
    val loopCount: Int = 2,
    val playbackState: PlaybackState = PlaybackState.IDLE,
    val isRomLoading: Boolean = false,
    val isConverting: Boolean = false,
    val error: String? = null,       // fatal ROM-level error — hides track list
    val trackError: String? = null,  // per-track playback error — shown inline
    val mappedGameTitle: String? = null,
    val trackMappings: Map<String, Map<String, String>>? = null,
    val playbackTick: Long = 0,
    val durationTicks: Long = 0,
) {
    // Community-provided title when available, falling back to the ROM header title
    val gameTitle: String get() = mappedGameTitle ?: romInfo?.gameTitle ?: ""
}
