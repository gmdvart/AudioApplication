package com.example.audioapplication.data.local.mapper

import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaItem.RequestMetadata
import androidx.media3.common.MediaMetadata
import com.example.audioapplication.data.local.model.TrackLocal
import com.example.audioapplication.data.service.constants.K

fun TrackLocal.toMediaItem(isBrowsable: Boolean = false, isPlayable: Boolean = true) =
    MediaItem.Builder()
        .setMediaId(id.toString())
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setIsBrowsable(isBrowsable)
                .setIsPlayable(isPlayable)
                .setArtist(artist)
                .setTitle(title)
                .setExtras(
                    Bundle().apply { putLong(K.MEDIA_ITEM_TRACK_DURATION_KEY, duration) }
                )
                .build()
        )
        .setRequestMetadata(
            RequestMetadata.Builder()
                .setMediaUri(uri)
                .build()
        )
        .build()