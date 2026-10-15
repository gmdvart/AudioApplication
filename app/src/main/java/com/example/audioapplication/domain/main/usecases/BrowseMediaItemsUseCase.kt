package com.example.audioapplication.domain.main.usecases

import com.example.audioapplication.data.service.MusicServiceConnection
import javax.inject.Inject

interface BrowseMediaItemsUseCase {
    operator fun invoke(parentId: String)
}

class BrowseMediaItemsUseCaseImpl @Inject constructor(
    private val musicServiceConnection: MusicServiceConnection
) : BrowseMediaItemsUseCase {
    override fun invoke(parentId: String) {
        musicServiceConnection.browseMediaItems(parentId)
    }
}