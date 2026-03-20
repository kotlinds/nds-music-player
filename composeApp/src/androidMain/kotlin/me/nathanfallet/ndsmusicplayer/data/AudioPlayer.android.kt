package me.nathanfallet.ndsmusicplayer.data

actual class AudioPlayer {
    actual fun play(midiBytes: ByteArray, sf2Bytes: ByteArray) { /* TODO: FluidSynth */ }
    actual fun pause() {}
    actual fun resume() {}
    actual fun stop() {}
    actual fun release() {}
}
