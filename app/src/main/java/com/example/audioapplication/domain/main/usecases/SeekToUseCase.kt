package com.example.audioapplication.domain.main.usecases

import com.example.audioapplication.data.service.MusicServiceConnection
import javax.inject.Inject

interface SeekToUseCase {
    operator fun invoke(positionMs: Long)
}

class SeekToUseCaseImpl @Inject constructor(
    private val musicServiceConnection: MusicServiceConnection
) : SeekToUseCase {
    override fun invoke(positionMs: Long) {
        musicServiceConnection.seekTo(positionMs)
    }
}