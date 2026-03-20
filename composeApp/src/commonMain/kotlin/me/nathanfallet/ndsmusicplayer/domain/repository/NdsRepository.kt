package me.nathanfallet.ndsmusicplayer.domain.repository

import kotlinx.coroutines.flow.Flow
import me.nathanfallet.ndsmusicplayer.domain.model.ConvertedTrack
import me.nathanfallet.ndsmusicplayer.domain.model.LoadProgress

interface NdsRepository {
    fun loadRom(bytes: ByteArray): Flow<LoadProgress>
    fun loadRomFromPath(path: String): Flow<LoadProgress>
    suspend fun convertTrack(sdatIndex: Int, trackIndex: Int, loopCount: Int): ConvertedTrack
}
