package me.nathanfallet.ndsmusicplayer.data

import dev.kotlinds.NarcArchive
import kotlin.concurrent.Volatile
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

    // Volatile immutable snapshots — replaced atomically so concurrent reads from
    // convertTrack always see a consistent, fully-constructed list/map.
    @Volatile private var sdats: List<Pair<String, SdatArchive>> = emptyList()
    @Volatile private var sf2Cache: Map<Pair<Int, Int>, ByteArray> = emptyMap()

    override fun loadRom(bytes: ByteArray): Flow<LoadProgress> =
        parseRom(bytes).flowOn(Dispatchers.Default)

    override fun loadRomFromPath(path: String): Flow<LoadProgress> = flow {
        val bytes = readFileBytes(path)
        val inner = parseRom(bytes)
        inner.collect { emit(it) }
    }.flowOn(Dispatchers.Default)

    private fun parseRom(bytes: ByteArray): Flow<LoadProgress> = flow {
        // Reset — build a local list and publish immutable snapshots as we go
        val found = mutableListOf<Pair<String, SdatArchive>>()
        sdats = emptyList()
        sf2Cache = emptyMap()

        val rom = NdsRom.parse(bytes)
        emit(LoadProgress.Info(NdsRomInfo(gameTitle = rom.gameTitle, gameCode = rom.gameCode)))

        for ((path, data) in rom.files) {
            when {
                path.endsWith(".sdat") -> {
                    val archive = SdatArchive.unpack(data)
                    found.add(path to archive)
                    sdats = found.toList() // atomic snapshot publish
                    emit(LoadProgress.SdatFound(archive.toSection(path)))
                }
                isNarc(data) -> {
                    val narcFiles = NarcArchive.unpackNamed(data)
                    for ((name, inner) in narcFiles) {
                        if (name.endsWith(".sdat")) {
                            val archive = SdatArchive.unpack(inner)
                            val virtualPath = "$path/$name"
                            found.add(virtualPath to archive)
                            sdats = found.toList() // atomic snapshot publish
                            emit(LoadProgress.SdatFound(archive.toSection(virtualPath)))
                        }
                    }
                }
            }
        }
    }

    override suspend fun convertTrack(sdatIndex: Int, trackIndex: Int, loopCount: Int): ConvertedTrack {
        val snapshot = sdats // local ref — safe even if a new ROM starts loading
        val (_, archive) = snapshot[sdatIndex]
        val seq = archive.sequences[trackIndex]
        val cacheKey = sdatIndex to seq.bank
        val sf2 = sf2Cache[cacheKey] ?: seq.toSf2(archive).also { new ->
            sf2Cache = sf2Cache + (cacheKey to new) // atomic map replace
        }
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
