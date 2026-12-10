package com.example.audioapplication.presentation.mappers.playbackinfo

import com.example.audioapplication.domain.main.model.PlaybackInfo
import com.example.audioapplication.presentation.mappers.track.toUiItem
import com.example.audioapplication.presentation.models.PlaybackInfoItem

fun PlaybackInfo.toUiItem() =
    PlaybackInfoItem(
        trackItem = track?.toUiItem(),
        isPlaying = isPlaying,
        totalDurationMs = totalDuration,
        currentDurationMs = currentDuration,
        artworkData = artworkData
    )