package me.nathanfallet.ndsmusicplayer.data

import dev.kotlinds.NarcArchive
import dev.kotlinds.NdsRom
import dev.kotlinds.SdatArchive
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.nathanfallet.ndsmusicplayer.domain.model.ConvertedTrack
import me.nathanfallet.ndsmusicplayer.domain.model.NdsRomInfo
import me.nathanfallet.ndsmusicplayer.domain.model.SdatSection
import me.nathanfallet.ndsmusicplayer.domain.model.TrackInfo
import me.nathanfallet.ndsmusicplayer.domain.repository.NdsRepository

class NdsLoaderImpl : NdsRepository {

    private var sdats: List<Pair<String, SdatArchive>> = emptyList()

    override suspend fun loadRom(bytes: ByteArray): NdsRomInfo = withContext(Dispatchers.Default) {
        val rom = NdsRom.parse(bytes)
        val found = mutableListOf<Pair<String, SdatArchive>>()

        for ((path, data) in rom.files) {
            when {
                path.endsWith(".sdat") -> found.add(path to SdatArchive.unpack(data))
                isNarc(data) -> {
                    val narcFiles = NarcArchive.unpackNamed(data)
                    for ((name, inner) in narcFiles) {
                        if (name.endsWith(".sdat")) {
                            found.add("$path/$name" to SdatArchive.unpack(inner))
                        }
                    }
                }
            }
        }

        sdats = found
        NdsRomInfo(gameTitle = rom.gameTitle, gameCode = rom.gameCode)
    }

    override fun getSdats(): List<SdatSection> = sdats.map { (path, archive) ->
        SdatSection(
            path = path,
            tracks = archive.sequences.mapIndexed { index, seq ->
                TrackInfo(index = index, name = seq.name, volume = seq.volume)
            },
        )
    }

    override suspend fun convertTrack(sdatIndex: Int, trackIndex: Int, loopCount: Int): ConvertedTrack =
        withContext(Dispatchers.Default) {
            val (_, archive) = sdats[sdatIndex]
            val seq = archive.sequences[trackIndex]
            ConvertedTrack(
                midiBytes = seq.toMidi(loopCount),
                sf2Bytes = seq.toSf2(archive),
            )
        }

    private fun isNarc(data: ByteArray): Boolean =
        data.size >= 4 &&
            data[0] == 0x4E.toByte() &&
            data[1] == 0x41.toByte() &&
            data[2] == 0x52.toByte() &&
            data[3] == 0x43.toByte()
}
