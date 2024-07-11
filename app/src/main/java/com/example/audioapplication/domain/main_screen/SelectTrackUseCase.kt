package com.example.audioapplication.domain.main_screen

import com.example.audioapplication.data.service.MusicServiceConnection
import javax.inject.Inject

class SelectTrackUseCase @Inject constructor(
    private val serviceConnection: MusicServiceConnection
) {
    operator fun invoke(position: Int) {
        serviceConnection.selectItem(position)
    }
}