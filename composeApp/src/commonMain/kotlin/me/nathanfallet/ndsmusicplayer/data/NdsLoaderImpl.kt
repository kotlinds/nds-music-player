package me.nathanfallet.ndsmusicplayer.data

import dev.kotlinds.NarcArchive
import dev.kotlinds.NdsRom
import dev.kotlinds.SdatArchive
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import me.nathanfallet.ndsmusicplayer.domain.model.ConvertedTrack
import me.nathanfallet.ndsmusicplayer.domain.model.LoadProgress
import me.nathanfallet.ndsmusicplayer.domain.model.NdsRomInfo
import me.nathanfallet.ndsmusicplayer.domain.model.SdatSection
import me.nathanfallet.ndsmusicplayer.domain.model.TrackInfo
import me.nathanfallet.ndsmusicplayer.domain.repository.NdsRepository

class NdsLoaderImpl : NdsRepository {

    private val sdats = mutableListOf<Pair<String, SdatArchive>>()
    // SF2 is per-bank — cache by (sdatIndex, bankIndex) so it is only computed once
    private val sf2Cache = mutableMapOf<Pair<Int, Int>, ByteArray>()

    override fun loadRom(bytes: ByteArray): Flow<LoadProgress> =
        parseRom(bytes).flowOn(Dispatchers.Default)

    override fun loadRomFromPath(path: String): Flow<LoadProgress> = flow {
        val bytes = readFileBytes(path)
        val inner = parseRom(bytes)
        inner.collect { emit(it) }
    }.flowOn(Dispatchers.Default)

    private fun parseRom(bytes: ByteArray): Flow<LoadProgress> = flow {
        sdats.clear()
        sf2Cache.clear()

        val rom = NdsRom.parse(bytes)
        emit(LoadProgress.Info(NdsRomInfo(gameTitle = rom.gameTitle, gameCode = rom.gameCode)))

        for ((path, data) in rom.files) {
            when {
                path.endsWith(".sdat") -> {
                    val archive = SdatArchive.unpack(data)
                    sdats.add(path to archive)
                    emit(LoadProgress.SdatFound(archive.toSection(path)))
                }
                isNarc(data) -> {
                    val narcFiles = NarcArchive.unpackNamed(data)
                    for ((name, inner) in narcFiles) {
                        if (name.endsWith(".sdat")) {
                            val archive = SdatArchive.unpack(inner)
                            val virtualPath = "$path/$name"
                            sdats.add(virtualPath to archive)
                            emit(LoadProgress.SdatFound(archive.toSection(virtualPath)))
                        }
                    }
                }
            }
        }
    }

    override suspend fun convertTrack(sdatIndex: Int, trackIndex: Int, loopCount: Int): ConvertedTrack {
        val (_, archive) = sdats[sdatIndex]
        val seq = archive.sequences[trackIndex]
        val sf2 = sf2Cache.getOrPut(sdatIndex to seq.bank) { seq.toSf2(archive) }
        return ConvertedTrack(
            midiBytes = seq.toMidi(loopCount),
            sf2Bytes = sf2,
        )
    }

    private fun SdatArchive.toSection(path: String) = SdatSection(
        path = path,
        tracks = sequences.mapIndexed { index, seq ->
            TrackInfo(index = index, name = seq.name, volume = seq.volume)
        },
    )

    private fun isNarc(data: ByteArray): Boolean =
        data.size >= 4 &&
            data[0] == 0x4E.toByte() &&
            data[1] == 0x41.toByte() &&
            data[2] == 0x52.toByte() &&
            data[3] == 0x43.toByte()
}
