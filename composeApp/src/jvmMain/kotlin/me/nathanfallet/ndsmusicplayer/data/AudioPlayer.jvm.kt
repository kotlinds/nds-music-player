package me.nathanfallet.ndsmusicplayer.data

import kotlin.concurrent.Volatile
import javax.sound.midi.MetaEventListener
import javax.sound.midi.MidiSystem
import javax.sound.midi.Sequencer
import javax.sound.midi.Synthesizer

actual class AudioPlayer {

    private var synth: Synthesizer? = null
    private var sequencer: Sequencer? = null
    // Guards against the completion callback firing on explicit stop/pause
    @Volatile private var isActive = false

    actual fun play(midiBytes: ByteArray, sf2Bytes: ByteArray, onCompletion: () -> Unit) {
        stop()
        isActive = true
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
            // Type 47 = end-of-track meta event; guard with isActive so stop/pause don't trigger it
            seq.addMetaEventListener(MetaEventListener { event ->
                if (event.type == 47 && isActive) {
                    isActive = false
                    onCompletion()
                }
            })
            seq.start()
        }
    }

    actual fun pause() { sequencer?.stop() }
    actual fun resume() { sequencer?.start() }

    actual fun stop() {
        isActive = false  // clear before stopping so MetaEventListener won't fire onCompletion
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
