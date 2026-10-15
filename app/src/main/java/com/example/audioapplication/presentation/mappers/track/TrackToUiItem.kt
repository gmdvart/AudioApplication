package com.example.audioapplication.presentation.mappers.track

import com.example.audioapplication.domain.main.model.Track
import com.example.audioapplication.presentation.models.TrackItem
import com.example.audioapplication.presentation.util.formatTrackDuration

fun Track.toUiItem(isSelected: Boolean = false, isPlaying: Boolean = false): TrackItem =
    TrackItem(
        id = this.id,
        title = this.title,
        artist = this.artist,
        totalDuration = formatTrackDuration(totalDuration),
        isSelected = isSelected,
        isPlaying = isPlaying,
    )