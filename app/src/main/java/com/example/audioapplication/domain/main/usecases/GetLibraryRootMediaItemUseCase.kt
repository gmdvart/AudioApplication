package com.example.audioapplication.domain.main.usecases

import androidx.media3.common.MediaItem
import com.example.audioapplication.data.service.MusicServiceConnection
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

interface GetLibraryRootMediaItemUseCase {
    operator fun invoke(): StateFlow<MediaItem?>
}

class GetLibraryRootMediaItemUseCaseImpl @Inject constructor(
    private val musicServiceConnection: MusicServiceConnection
) : GetLibraryRootMediaItemUseCase {
    override fun invoke(): StateFlow<MediaItem?> = musicServiceConnection.libraryRootMediaItem
}