package me.nathanfallet.ndsmusicplayer

import androidx.compose.ui.window.ComposeUIViewController

fun MainViewController(romData: ByteArray) = ComposeUIViewController { App(initialRomBytes = romData) }
