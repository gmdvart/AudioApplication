package com.example.audioapplication.domain.main.usecases

import com.example.audioapplication.data.service.MusicServiceConnection
import javax.inject.Inject

interface SkipToNextUseCase {
    operator fun invoke()
}

class SkipToNextUseCaseImpl @Inject constructor(
    private val musicServiceConnection: MusicServiceConnection
) : SkipToNextUseCase {
    override fun invoke() {
        musicServiceConnection.skipToNext()
    }
}