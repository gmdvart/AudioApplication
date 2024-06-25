package com.example.audioapplication

import android.app.Application
import android.content.Context
import com.example.audioapplication.di.ApplicationComponent
import com.example.audioapplication.di.DaggerApplicationComponent


class AudioApplication : Application() {
    lateinit var appComponent: ApplicationComponent

    override fun onCreate() {
        appComponent = DaggerApplicationComponent
            .factory()
            .create(this)
        super.onCreate()
    }
}

val Context.appComponent: ApplicationComponent
    get() = when (val context = this) {
        is AudioApplication -> context.appComponent
        else -> (context.applicationContext as AudioApplication).appComponent
    }


