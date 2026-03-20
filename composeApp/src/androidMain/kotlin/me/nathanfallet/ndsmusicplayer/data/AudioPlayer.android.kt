package me.nathanfallet.ndsmusicplayer.data

actual class AudioPlayer {
    actual fun play(midiBytes: ByteArray, sf2Bytes: ByteArray, onCompletion: () -> Unit) { /* TODO: FluidSynth */ }
    actual fun pause() {}
    actual fun resume() {}
    actual fun stop() {}
    actual fun release() {}
    actual fun updateNowPlaying(trackName: String, artistName: String) {}
    actual fun configureRemoteControls(
        onPlay: () -> Unit,
        onPause: () -> Unit,
        onNext: () -> Unit,
        onPrevious: () -> Unit,
    ) {}
}
