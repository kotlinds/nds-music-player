package me.nathanfallet.ndsmusicplayer.data

expect class AudioPlayer() {
    fun play(midiBytes: ByteArray, sf2Bytes: ByteArray)
    fun pause()
    fun resume()
    fun stop()
    fun release()
}
