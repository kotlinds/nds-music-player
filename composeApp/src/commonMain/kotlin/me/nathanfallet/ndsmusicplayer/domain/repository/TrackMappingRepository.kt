package me.nathanfallet.ndsmusicplayer.domain.repository

import me.nathanfallet.ndsmusicplayer.domain.model.TrackMappingIndexEntry

interface TrackMappingRepository {
    suspend fun fetchIndex(): Map<String, TrackMappingIndexEntry>

    // Returns the raw file: Map<sdatFilename, Map<locale, Map<internalName, displayName>>>
    suspend fun fetchMappings(filename: String): Map<String, Map<String, Map<String, String>>>
}
