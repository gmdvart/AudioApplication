package com.example.audioapplication.presentation.mappers.playbackinfo

import android.util.Log
import com.example.audioapplication.domain.main.model.PlaybackInfo
import com.example.audioapplication.presentation.mappers.track.toUiItem
import com.example.audioapplication.presentation.models.PlaybackInfoItem
import com.example.audioapplication.presentation.util.formatTrackDuration

fun PlaybackInfo.toUiItem() =
    PlaybackInfoItem(
        trackItem = track?.toUiItem(),
        isPlaying = isPlaying,
        totalDuration = formatTrackDuration(totalDuration),
        currentDuration = formatTrackDuration(currentDuration),
        progress = if (totalDuration != 0L) currentDuration.toFloat() / totalDuration else 0f,
    )