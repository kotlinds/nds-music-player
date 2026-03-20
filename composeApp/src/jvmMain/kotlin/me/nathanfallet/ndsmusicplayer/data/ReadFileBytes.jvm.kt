package me.nathanfallet.ndsmusicplayer.data

import java.io.File

internal actual fun readFileBytes(path: String): ByteArray = File(path).readBytes()
