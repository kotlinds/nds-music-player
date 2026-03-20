package me.nathanfallet.ndsmusicplayer

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "NDS Music Player",
    ) {
        App()
    }
}
