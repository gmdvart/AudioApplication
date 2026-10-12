package com.example.audioapplication.di

import android.content.Context
import com.example.audioapplication.data.service.MusicService
import com.example.audioapplication.presentation.main.MainActivity
import dagger.BindsInstance
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [AppModule::class])
interface ApplicationComponent {

    fun inject(mainActivity: MainActivity)
    fun inject(musicService: MusicService)

    @Component.Factory
    interface Factory {
        fun create(@BindsInstance context: Context): ApplicationComponent
    }
}