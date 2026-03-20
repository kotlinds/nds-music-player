package me.nathanfallet.ndsmusicplayer.data

import kotlin.concurrent.Volatile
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
import platform.AVFAudio.AVMIDIPlayer
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.create
import platform.Foundation.writeToFile
import platform.MediaPlayer.MPMediaItemPropertyArtist
import platform.MediaPlayer.MPMediaItemPropertyTitle
import platform.MediaPlayer.MPNowPlayingInfoCenter
import platform.MediaPlayer.MPNowPlayingInfoPropertyPlaybackRate
import platform.MediaPlayer.MPRemoteCommandCenter
import platform.MediaPlayer.MPRemoteCommandHandlerStatusSuccess

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
actual class AudioPlayer {

    private enum class State { IDLE, PLAYING, PAUSED }

    private var player: AVMIDIPlayer? = null
    // Completion block fires on both natural end AND explicit stop() — use a 3-state
    // guard so pause() (which also calls player.stop()) doesn't trigger onCompletion.
    @Volatile private var state = State.IDLE
    // Incremented each play() so the SF2 temp file gets a unique name, avoiding
    // conflicts when the previous AVMIDIPlayer hasn't been fully released yet.
    private var sessionCounter = 0

    actual fun play(midiBytes: ByteArray, sf2Bytes: ByteArray, onCompletion: () -> Unit) {
        stop()
        state = State.PLAYING
        AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryPlayback, error = null)

        val session = ++sessionCounter
        val sf2Path = "${NSTemporaryDirectory()}nds_bank_$session.sf2"

        sf2Bytes.usePinned {
            NSData.create(bytes = it.addressOf(0), length = sf2Bytes.size.toULong())
                .writeToFile(sf2Path, atomically = true)
        }

        val sf2Url = NSURL.fileURLWithPath(sf2Path)
        val midiData = midiBytes.usePinned {
            NSData.create(bytes = it.addressOf(0), length = midiBytes.size.toULong())
        }

        memScoped {
            val errorPtr = alloc<ObjCObjectVar<NSError?>>()
            // Use data: initializer for MIDI so no temp file is needed for it.
            // If init returns nil (invalid MIDI data), Kotlin/Native throws NPE which
            // propagates up to the ViewModel's catch block and shows a trackError.
            player = AVMIDIPlayer(data = midiData, soundBankURL = sf2Url, error = errorPtr.ptr)
        }
        player?.prepareToPlay()
        player?.play {
            // Only fire onCompletion on natural end (PLAYING), not after pause/stop
            if (state == State.PLAYING) {
                state = State.IDLE
                NSOperationQueue.mainQueue.addOperationWithBlock {
                    onCompletion()
                }
            }
        }
    }

    actual fun pause() {
        state = State.PAUSED  // set BEFORE stop() so the completion block sees PAUSED
        player?.stop()
        MPNowPlayingInfoCenter.defaultCenter().nowPlayingInfo =
            MPNowPlayingInfoCenter.defaultCenter().nowPlayingInfo?.toMutableMap()?.apply {
                set(MPNowPlayingInfoPropertyPlaybackRate, 0.0)
            }
    }

    actual fun resume() {
        state = State.PLAYING  // set BEFORE play() so completion fires correctly after natural end
        player?.play(null)
        MPNowPlayingInfoCenter.defaultCenter().nowPlayingInfo =
            MPNowPlayingInfoCenter.defaultCenter().nowPlayingInfo?.toMutableMap()?.apply {
                set(MPNowPlayingInfoPropertyPlaybackRate, 1.0)
            }
    }

    actual fun stop() {
        state = State.IDLE  // set BEFORE stop() so the completion block sees IDLE
        player?.stop()
        player = null
        MPNowPlayingInfoCenter.defaultCenter().nowPlayingInfo = null
    }

    actual fun release() {
        stop()
    }

    actual fun updateNowPlaying(trackName: String, artistName: String) {
        MPNowPlayingInfoCenter.defaultCenter().nowPlayingInfo = mapOf(
            MPMediaItemPropertyTitle to trackName,
            MPMediaItemPropertyArtist to artistName,
            MPNowPlayingInfoPropertyPlaybackRate to 1.0,
        )
    }

    actual fun configureRemoteControls(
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
}
