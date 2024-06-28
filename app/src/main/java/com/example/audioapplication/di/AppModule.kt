package com.example.audioapplication.di

import dagger.Module

@Module(includes = [BinderModule::class, MediaModule::class])
class AppModule