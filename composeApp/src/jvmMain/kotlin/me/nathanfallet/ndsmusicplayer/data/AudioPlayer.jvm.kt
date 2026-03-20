package me.nathanfallet.ndsmusicplayer.data

import javax.sound.midi.MidiSystem
import javax.sound.midi.Sequencer
import javax.sound.midi.Synthesizer

actual class AudioPlayer {

    private var synth: Synthesizer? = null
    private var sequencer: Sequencer? = null

    actual fun play(midiBytes: ByteArray, sf2Bytes: ByteArray) {
        stop()
        val soundbank = MidiSystem.getSoundbank(sf2Bytes.inputStream())
        synth = MidiSystem.getSynthesizer().also { s ->
            s.open()
            // Release any previously loaded samples before loading new ones
            // to avoid memory bloat and priority contention in the audio thread
            s.loadedInstruments.forEach { s.unloadInstrument(it) }
            s.loadAllInstruments(soundbank)
        }
        sequencer = MidiSystem.getSequencer(false).also { seq ->
            seq.open()
            seq.transmitter.receiver = synth!!.receiver
            seq.sequence = MidiSystem.getSequence(midiBytes.inputStream())
            // Flush the synth render pipeline before the sequencer starts
            // to reduce the chance of initial buffer underrun / crackling
            synth!!.channels.forEach { it.allSoundOff() }
            seq.start()
        }
    }

    actual fun pause() {
        sequencer?.stop()
    }

    actual fun resume() {
        sequencer?.start()
    }

    actual fun stop() {
        sequencer?.stop()
        sequencer?.close()
        sequencer = null
        synth?.close()
        synth = null
    }

    actual fun release() {
        stop()
    }
}
