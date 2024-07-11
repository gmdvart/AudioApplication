package com.example.audioapplication.domain.main_screen

import javax.inject.Inject

data class MainScreenUseCases @Inject constructor (
    val getTrackList: GetTrackListUseCase,
    val getCurrentPlayableItem: GetCurrentPlayableItemUseCase,
    val selectTrack: SelectTrackUseCase,
    val releaseMediaBrowser: ReleaseMediaBrowserUseCase
)
