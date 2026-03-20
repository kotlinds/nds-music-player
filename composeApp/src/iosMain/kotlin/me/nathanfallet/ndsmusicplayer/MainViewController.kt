package me.nathanfallet.ndsmusicplayer

import androidx.compose.ui.window.ComposeUIViewController

fun MainViewController(fileUrl: String) = ComposeUIViewController { App(initialFilePath = fileUrl) }
