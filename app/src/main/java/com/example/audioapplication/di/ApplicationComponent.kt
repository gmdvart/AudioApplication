package com.example.audioapplication.di

import android.content.Context
import com.example.audioapplication.data.service.MusicService
import com.example.audioapplication.ui.main_screen.MainScreenFragment
import dagger.BindsInstance
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [AppModule::class])
interface ApplicationComponent {

    fun inject(musicService: MusicService)
    fun inject(mainScreenFragment: MainScreenFragment)

    @Component.Factory
    interface Factory {
        fun create(@BindsInstance context: Context): ApplicationComponent
    }
}