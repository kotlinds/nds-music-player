package me.nathanfallet.ndsmusicplayer.data

import java.util.Locale

internal actual fun getCurrentLocale(): String =
    Locale.getDefault().language.substringBefore("-").substringBefore("_")
