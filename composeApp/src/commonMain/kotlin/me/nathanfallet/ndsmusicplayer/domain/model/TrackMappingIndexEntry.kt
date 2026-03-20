package me.nathanfallet.ndsmusicplayer.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class TrackMappingIndexEntry(val name: String, val mappings: String)
