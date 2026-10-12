package com.example.audioapplication.domain.main.usecases

import com.example.audioapplication.data.service.MusicServiceConnection
import com.example.audioapplication.domain.main.model.PlaybackInfo
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

interface GetPlaybackInfoUseCase {
    operator fun invoke(): StateFlow<PlaybackInfo?>
}

class GetPlaybackInfoUseCaseImpl @Inject constructor(
    private val musicServiceConnection: MusicServiceConnection
) : GetPlaybackInfoUseCase {
    override fun invoke(): StateFlow<PlaybackInfo?> = musicServiceConnection.playbackInfo
}