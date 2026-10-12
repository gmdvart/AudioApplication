package com.example.audioapplication.data.service.mapper

import androidx.media3.common.MediaItem
import com.example.audioapplication.data.service.constants.K
import com.example.audioapplication.domain.main.model.Track

fun MediaItem.toTrack() =
    Track(
        id = mediaId,
        artist = mediaMetadata.artist.toString(),
        title = mediaMetadata.title.toString(),
        // We don't care to set duration when converting MediaItem to TrackItemModel,
        // because we only need an mediaId to update current playable item in track list on UI layer
        totalDuration = mediaMetadata.extras?.getLong(K.MEDIA_ITEM_TRACK_DURATION_KEY) ?: 0L
    )