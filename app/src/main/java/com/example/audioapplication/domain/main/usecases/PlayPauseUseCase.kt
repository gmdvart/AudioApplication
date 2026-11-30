package com.example.audioapplication.domain.main.usecases

import com.example.audioapplication.data.service.MusicServiceConnection
import javax.inject.Inject

interface PlayPauseUseCase {
    operator fun invoke()
}

class PlayPauseUseCaseImpl @Inject constructor(
    private val musicServiceConnection: MusicServiceConnection
) : PlayPauseUseCase {
    override fun invoke() {
        musicServiceConnection.playPause()
    }
}