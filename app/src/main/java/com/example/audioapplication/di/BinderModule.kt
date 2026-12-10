package com.example.audioapplication.di

import com.example.audioapplication.data.local.repo.TrackLocalRepositoryImpl
import com.example.audioapplication.data.service.source.DefaultMediaItemSource
import com.example.audioapplication.data.service.source.MediaItemSource
import com.example.audioapplication.data.local.repo.TrackLocalRepository
import com.example.audioapplication.domain.main.usecases.BrowseMediaItemsUseCase
import com.example.audioapplication.domain.main.usecases.BrowseMediaItemsUseCaseImpl
import com.example.audioapplication.domain.main.usecases.GetCurrentTracksUseCase
import com.example.audioapplication.domain.main.usecases.GetCurrentTracksUseCaseImpl
import com.example.audioapplication.domain.main.usecases.GetLibraryRootMediaItemUseCase
import com.example.audioapplication.domain.main.usecases.GetLibraryRootMediaItemUseCaseImpl
import com.example.audioapplication.domain.main.usecases.GetPlaybackInfoUseCase
import com.example.audioapplication.domain.main.usecases.GetPlaybackInfoUseCaseImpl
import com.example.audioapplication.domain.main.usecases.PlayPauseUseCase
import com.example.audioapplication.domain.main.usecases.PlayPauseUseCaseImpl
import com.example.audioapplication.domain.main.usecases.SeekToUseCase
import com.example.audioapplication.domain.main.usecases.SeekToUseCaseImpl
import com.example.audioapplication.domain.main.usecases.SelectMediaItemUseCase
import com.example.audioapplication.domain.main.usecases.SelectMediaItemUseCaseImpl
import com.example.audioapplication.domain.main.usecases.SkipToNextUseCase
import com.example.audioapplication.domain.main.usecases.SkipToNextUseCaseImpl
import com.example.audioapplication.domain.main.usecases.SkipToPreviousUseCase
import com.example.audioapplication.domain.main.usecases.SkipToPreviousUseCaseImpl
import dagger.Binds
import dagger.Module

@Module
abstract class BinderModule {
    @Binds
    abstract fun bindTrackRepositoryImplToTrackRepository(trackRepositoryImpl: TrackLocalRepositoryImpl): TrackLocalRepository

    @Binds
    abstract fun bindDefaultMediaSourceToMediaSource(defaultMediaSource: DefaultMediaItemSource): MediaItemSource

    @Binds
    abstract fun bindBrowseMediaItemsUseCase(browseMediaItemsUseCaseImpl: BrowseMediaItemsUseCaseImpl): BrowseMediaItemsUseCase

    @Binds
    abstract fun bindGetCurrentTracksUseCase(getCurrentTracksUseCaseImpl: GetCurrentTracksUseCaseImpl): GetCurrentTracksUseCase

    @Binds
    abstract fun bindGetLibraryRooMediaItemUseCase(getLibraryRootMediaItemUseCaseImpl: GetLibraryRootMediaItemUseCaseImpl): GetLibraryRootMediaItemUseCase

    @Binds
    abstract fun bindGetPlaybackInfoUseCase(getPlaybackInfoUseCaseImpl: GetPlaybackInfoUseCaseImpl): GetPlaybackInfoUseCase

    @Binds
    abstract fun bindSelectItemUseCase(selectItemUseCaseImpl: SelectMediaItemUseCaseImpl): SelectMediaItemUseCase

    @Binds
    abstract fun bindSkipToNextUseCase(skipToNextUseCaseImpl: SkipToNextUseCaseImpl): SkipToNextUseCase

    @Binds
    abstract fun bindSkipToPreviousUseCase(skipToPreviousUseCaseImpl: SkipToPreviousUseCaseImpl): SkipToPreviousUseCase

    @Binds
    abstract fun bindPlayPauseUseCase(playPauseUseCaseImpl: PlayPauseUseCaseImpl): PlayPauseUseCase

    @Binds
    abstract fun bindSeekToUseCase(seekToUseCaseImpl: SeekToUseCaseImpl) : SeekToUseCase
}