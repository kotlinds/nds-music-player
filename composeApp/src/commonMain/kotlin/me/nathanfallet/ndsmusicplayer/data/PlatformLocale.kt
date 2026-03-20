package me.nathanfallet.ndsmusicplayer.data

// Returns the ISO 639-1 language code of the user's preferred locale (e.g. "fr", "en").
internal expect fun getCurrentLocale(): String
