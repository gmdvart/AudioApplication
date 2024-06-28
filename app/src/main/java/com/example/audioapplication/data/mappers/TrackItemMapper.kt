package com.example.audioapplication.data.mappers

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.example.audioapplication.data.model.TrackItem

fun TrackItem.toMediaItem() =
    MediaItem.Builder()
        .setMediaId(id.toString())
        .setUri(uri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setArtist(artist)
                .setTitle(title)
                .build()
        )
        .build()