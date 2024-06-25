package com.example.audioapplication.data.model

import android.net.Uri

data class TrackItem(
    val id: Long,
    val uri: Uri,
    val artist: String,
    val title: String,
    val duration: Long
)
