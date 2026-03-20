package me.nathanfallet.ndsmusicplayer.domain.repository

import me.nathanfallet.ndsmusicplayer.domain.model.ConvertedTrack
import me.nathanfallet.ndsmusicplayer.domain.model.NdsRomInfo
import me.nathanfallet.ndsmusicplayer.domain.model.SdatSection

interface NdsRepository {
    suspend fun loadRom(bytes: ByteArray): NdsRomInfo
    fun getSdats(): List<SdatSection>
    suspend fun convertTrack(sdatIndex: Int, trackIndex: Int, loopCount: Int): ConvertedTrack
}
