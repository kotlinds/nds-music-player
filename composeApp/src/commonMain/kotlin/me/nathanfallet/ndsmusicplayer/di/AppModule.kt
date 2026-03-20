package me.nathanfallet.ndsmusicplayer.di

import me.nathanfallet.ndsmusicplayer.data.AudioPlayer
import me.nathanfallet.ndsmusicplayer.data.NdsLoaderImpl
import me.nathanfallet.ndsmusicplayer.domain.repository.NdsRepository
import me.nathanfallet.ndsmusicplayer.domain.usecase.ConvertTrackUseCase
import me.nathanfallet.ndsmusicplayer.domain.usecase.LoadRomUseCase
import me.nathanfallet.ndsmusicplayer.presentation.NdsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<NdsRepository> { NdsLoaderImpl() }
    single { AudioPlayer() }
    factory { LoadRomUseCase(get()) }
    factory { ConvertTrackUseCase(get()) }
    viewModel { NdsViewModel(get(), get(), get()) }
}
