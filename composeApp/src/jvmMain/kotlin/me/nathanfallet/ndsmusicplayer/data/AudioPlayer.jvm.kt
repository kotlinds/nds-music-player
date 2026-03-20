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
            s.loadAllInstruments(soundbank)
        }
        sequencer = MidiSystem.getSequencer(false).also { seq ->
            seq.open()
            seq.transmitter.receiver = synth!!.receiver
            seq.sequence = MidiSystem.getSequence(midiBytes.inputStream())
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
