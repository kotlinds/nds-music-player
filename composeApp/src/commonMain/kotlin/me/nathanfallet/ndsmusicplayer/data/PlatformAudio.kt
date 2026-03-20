package me.nathanfallet.ndsmusicplayer.data

internal expect fun requestAudioSessionCategoryPlayback()
internal expect fun platformUpdateNowPlaying(trackName: String, artistName: String)
internal expect fun platformConfigureRemoteControls(
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
)
internal expect fun platformWriteTempFile(name: String, bytes: ByteArray): String
