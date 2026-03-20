package me.nathanfallet.ndsmusicplayer.data

import javax.sound.midi.MetaEventListener
import javax.sound.midi.MidiSystem
import javax.sound.midi.Sequencer
import javax.sound.midi.Synthesizer

actual class AudioPlayer {

    private var synth: Synthesizer? = null
    private var sequencer: Sequencer? = null

    actual fun play(midiBytes: ByteArray, sf2Bytes: ByteArray, onCompletion: () -> Unit) {
        stop()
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
            // Type 47 = end-of-track meta event
            seq.addMetaEventListener(MetaEventListener { event ->
                if (event.type == 47) onCompletion()
            })
            seq.start()
        }
    }

    actual fun pause() { sequencer?.stop() }
    actual fun resume() { sequencer?.start() }

    actual fun stop() {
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
