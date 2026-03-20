package me.nathanfallet.ndsmusicplayer.presentation.ui

import androidx.compose.runtime.Composable

// File opening is handled by DocumentGroup on iOS — no button needed
@Composable
actual fun RomPickerButton(onRomPicked: (ByteArray) -> Unit) = Unit
