package me.nathanfallet.ndsmusicplayer.data

expect class AudioPlayer() {
    fun play(midiBytes: ByteArray, sf2Bytes: ByteArray, onCompletion: () -> Unit)
    fun pause()
    fun resume()
    fun stop()
    fun release()
    fun updateNowPlaying(trackName: String, artistName: String)
    fun configureRemoteControls(
        onPlay: () -> Unit,
        onPause: () -> Unit,
        onNext: () -> Unit,
        onPrevious: () -> Unit,
    )
}
