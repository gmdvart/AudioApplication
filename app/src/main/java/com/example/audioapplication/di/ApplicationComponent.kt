package com.example.audioapplication.di

import android.content.Context
import com.example.audioapplication.data.service.MusicService
import dagger.BindsInstance
import dagger.Component

@Component(modules = [AppModule::class])
interface ApplicationComponent {

    fun inject(musicService: MusicService)

    @Component.Factory
    interface Factory {
        fun create(@BindsInstance context: Context): ApplicationComponent
    }
}