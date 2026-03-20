package me.nathanfallet.ndsmusicplayer.data

import platform.Foundation.NSLocale
import platform.Foundation.preferredLanguages

internal actual fun getCurrentLocale(): String {
    val first = NSLocale.preferredLanguages().firstOrNull() as? String ?: return "en"
    return first.substringBefore("-").substringBefore("_")
}
