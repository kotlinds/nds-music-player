package me.nathanfallet.ndsmusicplayer.domain.model

data class SdatSection(
    val path: String,
    val tracks: List<TrackInfo>,
)
