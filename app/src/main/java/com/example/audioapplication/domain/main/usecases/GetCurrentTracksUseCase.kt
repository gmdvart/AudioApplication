package com.example.audioapplication.domain.main.usecases

import com.example.audioapplication.data.service.MusicServiceConnection
import com.example.audioapplication.domain.main.model.Track
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

interface GetCurrentTracksUseCase {
    operator fun invoke(): StateFlow<List<Track>>
}

class GetCurrentTracksUseCaseImpl @Inject constructor(
    private val musicServiceConnection: MusicServiceConnection
) : GetCurrentTracksUseCase {
    override fun invoke(): StateFlow<List<Track>> = musicServiceConnection.currentTracks
}