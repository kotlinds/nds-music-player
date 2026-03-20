package me.nathanfallet.ndsmusicplayer.domain.model

sealed class LoadProgress {
    data class Info(val romInfo: NdsRomInfo) : LoadProgress()
    data class SdatFound(val section: SdatSection) : LoadProgress()
}
