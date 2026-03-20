package me.nathanfallet.ndsmusicplayer.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import me.nathanfallet.ndsmusicplayer.domain.model.TrackMappingIndexEntry
import me.nathanfallet.ndsmusicplayer.domain.repository.TrackMappingRepository

private const val BASE_URL =
    "https://raw.githubusercontent.com/kotlinds/nds-music-player/refs/heads/main/tracks"

class TrackMappingRepositoryImpl(private val client: HttpClient) : TrackMappingRepository {
    override suspend fun fetchIndex(): Map<String, TrackMappingIndexEntry> =
        client.get("$BASE_URL/index.json").body()

    // Returns the raw file: Map<sdatFilename, Map<locale, Map<internalName, displayName>>>
    override suspend fun fetchMappings(filename: String): Map<String, Map<String, Map<String, String>>> =
        client.get("$BASE_URL/$filename").body()
}
