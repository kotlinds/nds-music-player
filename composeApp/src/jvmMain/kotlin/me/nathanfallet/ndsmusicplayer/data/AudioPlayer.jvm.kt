package me.nathanfallet.ndsmusicplayer.data

import kotlin.concurrent.Volatile
import javax.sound.midi.MetaEventListener
import javax.sound.midi.MidiSystem
import javax.sound.midi.Sequencer
import javax.sound.midi.Synthesizer

actual class AudioPlayer {

    private enum class State { IDLE, PLAYING, PAUSED }

    private var synth: Synthesizer? = null
    private var sequencer: Sequencer? = null
    @Volatile private var state = State.IDLE

    actual fun play(midiBytes: ByteArray, sf2Bytes: ByteArray, onCompletion: () -> Unit) {
        stop()
        state = State.PLAYING
        val soundbank = MidiSystem.getSoundbank(sf2Bytes.inputStream())
        synth = MidiSystem.getSynthesizer().also { s ->
            s.open()
            s.loadedInstruments.forEach { s.unloadInstrument(it) }
            s.loadAllInstruments(soundbank)
        }
        sequencer = MidiSystem.getSequencer(false).also { seq ->
            seq.open()
            seq.transmitter.receiver = synth!!.receiver
            seq.sequence = MidiSystem.getSequence(midiBytes.inputStream())
            synth!!.channels.forEach { it.allSoundOff() }
            // Type 47 = end-of-track; only fire onCompletion on natural end (PLAYING), not after pause/stop
            seq.addMetaEventListener(MetaEventListener { event ->
                if (event.type == 47 && state == State.PLAYING) {
                    state = State.IDLE
                    onCompletion()
                }
            })
            seq.start()
        }
    }

    actual fun pause() {
        state = State.PAUSED  // set BEFORE stop() so the listener sees PAUSED
        sequencer?.stop()
    }
    actual fun resume() {
        state = State.PLAYING  // set BEFORE start() so completion fires correctly after natural end
        sequencer?.start()
    }

    actual fun stop() {
        state = State.IDLE  // set BEFORE stop() so the listener sees IDLE
        sequencer?.stop()
        sequencer?.close()
        sequencer = null
        synth?.close()
        synth = null
    }

    actual fun release() { stop() }
    actual fun updateNowPlaying(trackName: String, artistName: String) {}
    actual fun configureRemoteControls(
        onPlay: () -> Unit,
        onPause: () -> Unit,
        onNext: () -> Unit,
        onPrevious: () -> Unit,
    ) {}
}
