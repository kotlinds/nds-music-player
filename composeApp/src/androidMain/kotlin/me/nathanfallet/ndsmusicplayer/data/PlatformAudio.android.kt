package me.nathanfallet.ndsmusicplayer.data

internal actual fun requestAudioSessionCategoryPlayback() {}
internal actual fun platformUpdateNowPlaying(trackName: String, artistName: String) {}
internal actual fun platformConfigureRemoteControls(
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
) {}
internal actual fun platformWriteTempFile(name: String, bytes: ByteArray): String {
    val file = java.io.File(System.getProperty("java.io.tmpdir"), name)
    file.writeBytes(bytes)
    return file.absolutePath
}
