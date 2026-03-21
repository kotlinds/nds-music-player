package me.nathanfallet.ndsmusicplayer.data

import dev.kotlinds.fluidsynthkmp.AudioConfig
import dev.kotlinds.fluidsynthkmp.Interpolation
import dev.kotlinds.fluidsynthkmp.MidiFilePlayer
import kotlin.concurrent.Volatile

class AudioPlayer {
    private enum class State { IDLE, PLAYING, PAUSED }

    @Volatile
    private var state = State.IDLE
    private var player: MidiFilePlayer? = null
    private var sessionCounter = 0

    private val config = AudioConfig(
        sampleRate = 32000, // Matching the NDS's sample rate for authenticity.
        interpolation = Interpolation.HIGH, // Higher interpolation for better audio quality.
        periodSize = 128,
        periods = 3,
    )

    fun play(midiBytes: ByteArray, sf2Bytes: ByteArray, onCompletion: () -> Unit) {
        stop()
        state = State.PLAYING
        requestAudioSessionCategoryPlayback()

        val session = ++sessionCounter
        val sf2Path = platformWriteTempFile("nds_bank_$session.sf2", sf2Bytes)
        val midiPath = platformWriteTempFile("nds_track_$session.mid", midiBytes)

        player = MidiFilePlayer(soundFontPath = sf2Path, midiPath = midiPath, config = config)
        player?.play {
            if (state == State.PLAYING) {
                state = State.IDLE
                onCompletion()
            }
        }
    }

    fun pause() {
        state = State.PAUSED
        player?.pause()
    }

    fun resume() {
        state = State.PLAYING
        player?.play()
    }

    fun stop() {
        state = State.IDLE
        player?.stop()
        player?.close()
        player = null
    }

    val currentTick: Long get() = player?.currentTick ?: 0
    val durationTicks: Long get() = player?.durationTicks ?: 0

    fun seekTo(tick: Long) { player?.seekTo(tick) }

    fun release() {
        stop()
    }

    fun updateNowPlaying(trackName: String, artistName: String) =
        platformUpdateNowPlaying(trackName, artistName)

    fun configureRemoteControls(
        onPlay: () -> Unit,
        onPause: () -> Unit,
        onNext: () -> Unit,
        onPrevious: () -> Unit,
    ) = platformConfigureRemoteControls(onPlay, onPause, onNext, onPrevious)
}
