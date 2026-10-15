package com.example.audioapplication.domain.main.usecases

import com.example.audioapplication.data.service.MusicServiceConnection
import javax.inject.Inject

interface SelectMediaItemUseCase {
    operator fun invoke(position: Int)
}

class SelectMediaItemUseCaseImpl @Inject constructor(
    private val musicServiceConnection: MusicServiceConnection,
): SelectMediaItemUseCase {
    override fun invoke(position: Int) {
        musicServiceConnection.selectMediaItem(position)
    }
}