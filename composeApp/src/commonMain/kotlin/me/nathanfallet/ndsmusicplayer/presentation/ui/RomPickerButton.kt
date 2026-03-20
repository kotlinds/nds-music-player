package me.nathanfallet.ndsmusicplayer.presentation.ui

import androidx.compose.runtime.Composable

@Composable
expect fun RomPickerButton(onRomPicked: (ByteArray) -> Unit)
