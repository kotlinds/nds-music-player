package me.nathanfallet.ndsmusicplayer.data

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.AVMIDIPlayer
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.create
import platform.Foundation.writeToFile

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
actual class AudioPlayer {

    private var player: AVMIDIPlayer? = null

    actual fun play(midiBytes: ByteArray, sf2Bytes: ByteArray) {
        stop()
        // Use .playback category so audio is heard even with the silent switch on
        // and gets full CPU priority from the audio renderer
        AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryPlayback, error = null)
        val tempDir = NSTemporaryDirectory()
        val midiPath = "${tempDir}nds_track.mid"
        val sf2Path = "${tempDir}nds_bank.sf2"

        midiBytes.usePinned { NSData.create(bytes = it.addressOf(0), length = midiBytes.size.toULong()).writeToFile(midiPath, atomically = true) }
        sf2Bytes.usePinned { NSData.create(bytes = it.addressOf(0), length = sf2Bytes.size.toULong()).writeToFile(sf2Path, atomically = true) }

        val midiUrl = NSURL.fileURLWithPath(midiPath)
        val sf2Url = NSURL.fileURLWithPath(sf2Path)

        memScoped {
            val errorPtr = alloc<ObjCObjectVar<NSError?>>()
            player = AVMIDIPlayer(contentsOfURL = midiUrl, soundBankURL = sf2Url, error = errorPtr.ptr)
        }
        player?.prepareToPlay()
        player?.play(null)
    }

    actual fun pause() {
        player?.stop()
    }

    actual fun resume() {
        player?.play(null)
    }

    actual fun stop() {
        player?.stop()
        player = null
    }

    actual fun release() {
        stop()
    }
}
