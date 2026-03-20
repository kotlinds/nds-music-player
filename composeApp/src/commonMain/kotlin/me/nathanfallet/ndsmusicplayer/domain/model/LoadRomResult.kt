package me.nathanfallet.ndsmusicplayer.domain.model

data class LoadRomResult(
    val romInfo: NdsRomInfo,
    val sdats: List<SdatSection>,
)
