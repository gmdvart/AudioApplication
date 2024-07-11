package com.example.audioapplication.domain.main_screen

import com.example.audioapplication.data.service.MusicServiceConnection
import javax.inject.Inject

class ReleaseMediaBrowserUseCase @Inject constructor (
    private val musicServiceConnection: MusicServiceConnection
) {
    operator fun invoke() {
        musicServiceConnection.releaseMediaBrowser()
    }
}