package com.example.audioapplication.domain.main.usecases

import com.example.audioapplication.data.service.MusicServiceConnection
import javax.inject.Inject

interface SkipToPreviousUseCase {
    operator fun invoke()
}

class SkipToPreviousUseCaseImpl @Inject constructor(
    private val musicServiceConnection: MusicServiceConnection
) : SkipToPreviousUseCase {
    override fun invoke() {
        musicServiceConnection.skipToPrevious()
    }
}