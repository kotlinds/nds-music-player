package me.nathanfallet.ndsmusicplayer.domain.usecase

import me.nathanfallet.ndsmusicplayer.domain.model.LoadRomResult
import me.nathanfallet.ndsmusicplayer.domain.repository.NdsRepository

class LoadRomUseCase(private val repository: NdsRepository) {
    suspend operator fun invoke(bytes: ByteArray): LoadRomResult {
        val romInfo = repository.loadRom(bytes)
        return LoadRomResult(romInfo, repository.getSdats())
    }
}
