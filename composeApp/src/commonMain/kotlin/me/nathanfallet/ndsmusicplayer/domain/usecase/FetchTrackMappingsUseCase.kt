package me.nathanfallet.ndsmusicplayer.domain.usecase

import me.nathanfallet.ndsmusicplayer.data.getCurrentLocale
import me.nathanfallet.ndsmusicplayer.domain.repository.TrackMappingRepository

data class TrackMappingResult(
    val gameTitle: String,
    val trackMappings: Map<String, Map<String, String>>,
)

// Returns community metadata for a game, or null if no mapping exists for this game code.
// Locale priority: user locale → "en" → first available in the file.
class FetchTrackMappingsUseCase(private val repository: TrackMappingRepository) {
    suspend operator fun invoke(gameCode: String): TrackMappingResult? {
        val entry = repository.fetchIndex()[gameCode] ?: return null
        val raw = repository.fetchMappings(entry.mappings)
        val userLocale = getCurrentLocale()
        val trackMappings = raw.mapValues { (_, locales) ->
            locales[userLocale] ?: locales["en"] ?: locales.values.firstOrNull() ?: emptyMap()
        }
        return TrackMappingResult(gameTitle = entry.name, trackMappings = trackMappings)
    }
}
