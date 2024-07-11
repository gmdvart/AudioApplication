package com.example.audioapplication.domain.main_screen

import com.example.audioapplication.data.mappers.toTrackItemModel
import com.example.audioapplication.data.service.MusicServiceConnection
import com.example.audioapplication.domain.model.TrackModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.transform
import javax.inject.Inject

class GetCurrentPlayableItemUseCase @Inject constructor(
    private val musicServiceConnection: MusicServiceConnection
) {
    operator fun invoke(): Flow<TrackModel?> = musicServiceConnection.currentPlayableMediaItem.transform {
        emit(it?.toTrackItemModel())
    }
}