package me.nathanfallet.ndsmusicplayer.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.nathanfallet.ndsmusicplayer.data.AudioPlayer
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

    fun loadRom(bytes: ByteArray) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = loadRomUseCase(bytes)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        romInfo = result.romInfo,
                        sdats = result.sdats,
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Failed to load ROM") }
            }
        }
    }

    fun selectTrack(sdatIndex: Int, trackIndex: Int) {
        val track = _uiState.value.sdats.getOrNull(sdatIndex)?.tracks?.getOrNull(trackIndex) ?: return
        val loopCount = _uiState.value.loopCount
        audioPlayer.stop()
        _uiState.update {
            it.copy(
                selectedTrack = TrackSelection(sdatIndex, trackIndex, track.name),
                playbackState = PlaybackState.IDLE,
                isLoading = true,
            )
        }
        viewModelScope.launch {
            try {
                val converted = convertTrackUseCase(sdatIndex, trackIndex, loopCount)
                audioPlayer.play(converted.midiBytes, converted.sf2Bytes)
                _uiState.update { it.copy(isLoading = false, playbackState = PlaybackState.PLAYING) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Failed to convert track") }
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
