package me.nathanfallet.ndsmusicplayer.domain.usecase

import kotlinx.coroutines.flow.Flow
import me.nathanfallet.ndsmusicplayer.domain.model.LoadProgress
import me.nathanfallet.ndsmusicplayer.domain.repository.NdsRepository

class LoadRomUseCase(private val repository: NdsRepository) {
    operator fun invoke(bytes: ByteArray): Flow<LoadProgress> = repository.loadRom(bytes)
    fun fromPath(path: String): Flow<LoadProgress> = repository.loadRomFromPath(path)
}
