package com.example.audioapplication.di

import com.example.audioapplication.data.repository.TrackRepositoryImpl
import com.example.audioapplication.data.service.DefaultMediaSource
import com.example.audioapplication.data.service.MediaSource
import com.example.audioapplication.domain.repository.TrackRepository
import dagger.Binds
import dagger.Module

@Module
abstract class BinderModule {
    @Binds
    abstract fun bindTrackRepositoryImplToTrackRepository(trackRepositoryImpl: TrackRepositoryImpl): TrackRepository

    @Binds
    abstract fun bindDefaultMediaSourceToMediaSource(defaultMediaSource: DefaultMediaSource): MediaSource
}