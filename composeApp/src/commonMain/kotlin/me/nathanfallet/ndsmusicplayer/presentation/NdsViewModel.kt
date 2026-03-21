package me.nathanfallet.ndsmusicplayer.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.nathanfallet.ndsmusicplayer.data.AudioPlayer
import me.nathanfallet.ndsmusicplayer.domain.model.LoadProgress
import me.nathanfallet.ndsmusicplayer.domain.model.PlaybackState
import me.nathanfallet.ndsmusicplayer.domain.model.TrackSelection
import me.nathanfallet.ndsmusicplayer.domain.usecase.ConvertTrackUseCase
import me.nathanfallet.ndsmusicplayer.domain.usecase.FetchTrackMappingsUseCase
import me.nathanfallet.ndsmusicplayer.domain.usecase.LoadRomUseCase

class NdsViewModel(
    private val loadRomUseCase: LoadRomUseCase,
    private val convertTrackUseCase: ConvertTrackUseCase,
    private val audioPlayer: AudioPlayer,
    private val fetchTrackMappingsUseCase: FetchTrackMappingsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NdsUiState())
    val uiState: StateFlow<NdsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var conversionJob: Job? = null
    private var progressJob: Job? = null

    init {
        audioPlayer.configureRemoteControls(
            onPlay = ::resume,
            onPause = ::pause,
            onNext = ::selectNextTrack,
            onPrevious = ::selectPreviousTrack,
        )
    }

    fun loadRom(bytes: ByteArray) {
        collectLoadFlow(loadRomUseCase(bytes))
    }

    fun loadRomFromPath(path: String) {
        collectLoadFlow(loadRomUseCase.fromPath(path))
    }

    private fun collectLoadFlow(flow: Flow<LoadProgress>) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isRomLoading = true, error = null, romInfo = null, sdats = emptyList(), trackMappings = null) }
            var gameCode: String? = null
            try {
                flow.collect { progress ->
                    when (progress) {
                        is LoadProgress.Info -> {
                            _uiState.update { it.copy(romInfo = progress.romInfo) }
                            gameCode = progress.romInfo.gameCode
                        }
                        is LoadProgress.SdatFound -> _uiState.update { state ->
                            state.copy(sdats = state.sdats + progress.section)
                        }
                    }
                }
            } catch (e: Throwable) {
                _uiState.update { it.copy(error = e.message ?: "Failed to load ROM") }
            } finally {
                _uiState.update { it.copy(isRomLoading = false) }
            }
            gameCode?.let { code ->
                viewModelScope.launch {
                    try {
                        val result = fetchTrackMappingsUseCase(code)
                        _uiState.update { it.copy(mappedGameTitle = result?.gameTitle, trackMappings = result?.trackMappings) }
                    } catch (_: Throwable) {
                        // Mappings are optional — silently ignore fetch errors
                    }
                }
            }
        }
    }

    // Public: called from UI / lock screen controls — shows error on failure
    fun selectTrack(sdatIndex: Int, trackIndex: Int) {
        doSelectTrack(sdatIndex, trackIndex, autoSkipsLeft = 0)
    }

    // Called when a track finishes naturally — skips invalid tracks automatically
    private fun onTrackCompleted() {
        val state = _uiState.value
        val current = state.selectedTrack ?: return
        val totalTracks = state.sdats.sumOf { it.tracks.size }
        adjacentTrack(state, current.sdatIndex, current.trackIndex, forward = true)
            ?.let { (s, t) -> doSelectTrack(s, t, autoSkipsLeft = totalTracks) }
    }

    private fun doSelectTrack(sdatIndex: Int, trackIndex: Int, autoSkipsLeft: Int) {
        val state = _uiState.value
        val track = state.sdats.getOrNull(sdatIndex)?.tracks?.getOrNull(trackIndex) ?: return
        val loopCount = state.loopCount
        progressJob?.cancel()
        audioPlayer.stop()
        conversionJob?.cancel()
        _uiState.update {
            it.copy(
                selectedTrack = TrackSelection(sdatIndex, trackIndex, track.name),
                playbackState = PlaybackState.IDLE,
                isConverting = true,
                trackError = null,
            )
        }
        conversionJob = viewModelScope.launch {
            try {
                val converted = convertTrackUseCase(sdatIndex, trackIndex, loopCount)
                val currentState = _uiState.value
                val romTitle = currentState.gameTitle
                val sdatFilename = currentState.sdats.getOrNull(sdatIndex)?.path?.substringAfterLast("/")
                val displayName = currentState.trackMappings?.get(sdatFilename)?.get(track.name) ?: track.name
                audioPlayer.play(converted.midiBytes, converted.sf2Bytes) {
                    onTrackCompleted()
                }
                audioPlayer.updateNowPlaying(displayName, romTitle)
                _uiState.update { it.copy(isConverting = false, playbackState = PlaybackState.PLAYING) }
                startProgressPolling()
            } catch (e: Throwable) {
                if (autoSkipsLeft > 0) {
                    // Auto-advance: silently skip to the next track
                    val current = _uiState.value
                    adjacentTrack(current, sdatIndex, trackIndex, forward = true)
                        ?.let { (s, t) -> doSelectTrack(s, t, autoSkipsLeft - 1) }
                        ?: _uiState.update { it.copy(isConverting = false, playbackState = PlaybackState.IDLE) }
                } else {
                    _uiState.update {
                        it.copy(
                            isConverting = false,
                            playbackState = PlaybackState.IDLE,
                            trackError = e.message ?: "Failed to play track",
                        )
                    }
                }
            }
        }
    }

    fun selectNextTrack() {
        val state = _uiState.value
        val current = state.selectedTrack ?: return
        val totalTracks = state.sdats.sumOf { it.tracks.size }
        adjacentTrack(state, current.sdatIndex, current.trackIndex, forward = true)
            ?.let { (s, t) -> doSelectTrack(s, t, autoSkipsLeft = totalTracks) }
    }

    fun selectPreviousTrack() {
        val state = _uiState.value
        val current = state.selectedTrack ?: return
        val totalTracks = state.sdats.sumOf { it.tracks.size }
        adjacentTrack(state, current.sdatIndex, current.trackIndex, forward = false)
            ?.let { (s, t) -> doSelectTrack(s, t, autoSkipsLeft = totalTracks) }
    }

    private fun adjacentTrack(
        state: NdsUiState,
        sdatIndex: Int,
        trackIndex: Int,
        forward: Boolean,
    ): Pair<Int, Int>? {
        var s = sdatIndex
        var t = trackIndex + if (forward) 1 else -1
        while (s in state.sdats.indices) {
            val tracks = state.sdats[s].tracks
            if (t in tracks.indices) return s to t
            if (forward) { s++; t = 0 } else { s--; t = state.sdats.getOrNull(s)?.tracks?.lastIndex ?: -1 }
        }
        return null
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (isActive) {
                _uiState.update {
                    it.copy(
                        playbackTick = audioPlayer.currentTick,
                        durationTicks = audioPlayer.durationTicks,
                    )
                }
                delay(200)
            }
        }
    }

    fun seekTo(tick: Long) {
        audioPlayer.seekTo(tick)
        _uiState.update { it.copy(playbackTick = tick) }
    }

    fun setLoopCount(count: Int) {
        _uiState.update { it.copy(loopCount = count.coerceAtLeast(1)) }
    }

    fun pause() {
        progressJob?.cancel()
        audioPlayer.pause()
        _uiState.update { it.copy(playbackState = PlaybackState.PAUSED) }
    }

    fun resume() {
        audioPlayer.resume()
        _uiState.update { it.copy(playbackState = PlaybackState.PLAYING) }
        startProgressPolling()
    }

    fun stop() {
        progressJob?.cancel()
        audioPlayer.stop()
        _uiState.update { it.copy(playbackState = PlaybackState.IDLE, playbackTick = 0, durationTicks = 0) }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}
