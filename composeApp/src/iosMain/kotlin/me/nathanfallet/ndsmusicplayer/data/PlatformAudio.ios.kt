package me.nathanfallet.ndsmusicplayer.data

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.usePinned
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.create
import platform.Foundation.writeToFile
import platform.MediaPlayer.MPMediaItemPropertyArtist
import platform.MediaPlayer.MPMediaItemPropertyTitle
import platform.MediaPlayer.MPNowPlayingInfoCenter
import platform.MediaPlayer.MPNowPlayingInfoPropertyPlaybackRate
import platform.MediaPlayer.MPRemoteCommandCenter
import platform.MediaPlayer.MPRemoteCommandHandlerStatusSuccess

@OptIn(ExperimentalForeignApi::class)
internal actual fun requestAudioSessionCategoryPlayback() {
    AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryPlayback, error = null)
}

internal actual fun platformUpdateNowPlaying(trackName: String, artistName: String) {
    MPNowPlayingInfoCenter.defaultCenter().nowPlayingInfo = mapOf(
        MPMediaItemPropertyTitle to trackName,
        MPMediaItemPropertyArtist to artistName,
        MPNowPlayingInfoPropertyPlaybackRate to 1.0,
    )
}

internal actual fun platformConfigureRemoteControls(
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
) {
    val center = MPRemoteCommandCenter.sharedCommandCenter()
    center.playCommand.addTargetWithHandler { _ ->
        NSOperationQueue.mainQueue.addOperationWithBlock { onPlay() }
        MPRemoteCommandHandlerStatusSuccess
    }
    center.pauseCommand.addTargetWithHandler { _ ->
        NSOperationQueue.mainQueue.addOperationWithBlock { onPause() }
        MPRemoteCommandHandlerStatusSuccess
    }
    center.nextTrackCommand.addTargetWithHandler { _ ->
        NSOperationQueue.mainQueue.addOperationWithBlock { onNext() }
        MPRemoteCommandHandlerStatusSuccess
    }
    center.previousTrackCommand.addTargetWithHandler { _ ->
        NSOperationQueue.mainQueue.addOperationWithBlock { onPrevious() }
        MPRemoteCommandHandlerStatusSuccess
    }
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal actual fun platformWriteTempFile(name: String, bytes: ByteArray): String {
    val path = "${NSTemporaryDirectory()}$name"
    bytes.usePinned {
        NSData.create(bytes = it.addressOf(0), length = bytes.size.toULong())
            .writeToFile(path, atomically = true)
    }
    return path
}
