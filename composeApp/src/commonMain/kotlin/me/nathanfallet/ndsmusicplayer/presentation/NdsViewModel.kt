package me.nathanfallet.ndsmusicplayer.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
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
import me.nathanfallet.ndsmusicplayer.domain.usecase.LoadRomUseCase

class NdsViewModel(
    private val loadRomUseCase: LoadRomUseCase,
    private val convertTrackUseCase: ConvertTrackUseCase,
    private val audioPlayer: AudioPlayer,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NdsUiState())
    val uiState: StateFlow<NdsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var conversionJob: Job? = null

    fun loadRom(bytes: ByteArray) {
        collectLoadFlow(loadRomUseCase(bytes))
    }

    fun loadRomFromPath(path: String) {
        collectLoadFlow(loadRomUseCase.fromPath(path))
    }

    private fun collectLoadFlow(flow: Flow<LoadProgress>) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isRomLoading = true, error = null, romInfo = null, sdats = emptyList()) }
            try {
                flow.collect { progress ->
                    when (progress) {
                        is LoadProgress.Info -> _uiState.update { it.copy(romInfo = progress.romInfo) }
                        is LoadProgress.SdatFound -> _uiState.update { state ->
                            state.copy(sdats = state.sdats + progress.section)
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to load ROM") }
            } finally {
                _uiState.update { it.copy(isRomLoading = false) }
            }
        }
    }

    fun selectTrack(sdatIndex: Int, trackIndex: Int) {
        val track = _uiState.value.sdats.getOrNull(sdatIndex)?.tracks?.getOrNull(trackIndex) ?: return
        val loopCount = _uiState.value.loopCount
        audioPlayer.stop()
        conversionJob?.cancel()
        _uiState.update {
            it.copy(
                selectedTrack = TrackSelection(sdatIndex, trackIndex, track.name),
                playbackState = PlaybackState.IDLE,
                isConverting = true,
            )
        }
        conversionJob = viewModelScope.launch {
            try {
                val converted = convertTrackUseCase(sdatIndex, trackIndex, loopCount)
                audioPlayer.play(converted.midiBytes, converted.sf2Bytes)
                _uiState.update { it.copy(isConverting = false, playbackState = PlaybackState.PLAYING) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isConverting = false, error = e.message ?: "Failed to convert track") }
            }
        }
    }

    fun setLoopCount(count: Int) {
        _uiState.update { it.copy(loopCount = count.coerceAtLeast(1)) }
    }

    fun pause() {
        audioPlayer.pause()
        _uiState.update { it.copy(playbackState = PlaybackState.PAUSED) }
    }

    fun resume() {
        audioPlayer.resume()
        _uiState.update { it.copy(playbackState = PlaybackState.PLAYING) }
    }

    fun stop() {
        audioPlayer.stop()
        _uiState.update { it.copy(playbackState = PlaybackState.IDLE) }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}
