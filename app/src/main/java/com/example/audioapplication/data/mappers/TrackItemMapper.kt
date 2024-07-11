package com.example.audioapplication.data.mappers

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaItem.RequestMetadata
import androidx.media3.common.MediaMetadata
import com.example.audioapplication.data.model.TrackItem
import com.example.audioapplication.data.util.formatTrackDuration
import com.example.audioapplication.domain.model.TrackModel

fun TrackItem.toMediaItem() =
    MediaItem.Builder()
        .setMediaId(id.toString())
        .setRequestMetadata(
            RequestMetadata.Builder()
                .setMediaUri(uri)
                .build()
        )
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setIsBrowsable(false)
                .setIsPlayable(true)
                .setArtist(artist)
                .setTitle(title)
                .build()
        )
        .build()

fun TrackItem.toTrackItemModel() =
    TrackModel(
        id = id.toString(),
        artist = artist,
        title = title,
        duration = formatTrackDuration(duration)
    )

fun MediaItem.toTrackItemModel() =
    TrackModel(
        id = mediaId,
        artist = mediaMetadata.artist.toString(),
        title = mediaMetadata.title.toString(),
        // We don't care to set duration when converting MediaItem to TrackItemModel,
        // because we only need an mediaId to update current playable item in track list on UI layer
        duration = "--:--"
    )