package me.nathanfallet.ndsmusicplayer.domain.usecase

import me.nathanfallet.ndsmusicplayer.domain.model.ConvertedTrack
import me.nathanfallet.ndsmusicplayer.domain.repository.NdsRepository

class ConvertTrackUseCase(private val repository: NdsRepository) {
    suspend operator fun invoke(sdatIndex: Int, trackIndex: Int, loopCount: Int): ConvertedTrack =
        repository.convertTrack(sdatIndex, trackIndex, loopCount)
}
