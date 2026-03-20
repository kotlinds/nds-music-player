package me.nathanfallet.ndsmusicplayer.di

import me.nathanfallet.ndsmusicplayer.data.AudioPlayer
import me.nathanfallet.ndsmusicplayer.data.NdsLoaderImpl
import me.nathanfallet.ndsmusicplayer.data.TrackMappingRepositoryImpl
import me.nathanfallet.ndsmusicplayer.data.createHttpClient
import me.nathanfallet.ndsmusicplayer.domain.repository.NdsRepository
import me.nathanfallet.ndsmusicplayer.domain.repository.TrackMappingRepository
import me.nathanfallet.ndsmusicplayer.domain.usecase.ConvertTrackUseCase
import me.nathanfallet.ndsmusicplayer.domain.usecase.FetchTrackMappingsUseCase
import me.nathanfallet.ndsmusicplayer.domain.usecase.LoadRomUseCase
import me.nathanfallet.ndsmusicplayer.presentation.NdsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<NdsRepository> { NdsLoaderImpl() }
    single { AudioPlayer() }
    single { createHttpClient() }
    single<TrackMappingRepository> { TrackMappingRepositoryImpl(get()) }
    factory { LoadRomUseCase(get()) }
    factory { ConvertTrackUseCase(get()) }
    factory { FetchTrackMappingsUseCase(get()) }
    viewModel { NdsViewModel(get(), get(), get(), get()) }
}
