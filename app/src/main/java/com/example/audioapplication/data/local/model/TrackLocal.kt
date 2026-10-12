package com.example.audioapplication.data.local.model

import android.net.Uri

data class TrackLocal(
    val id: Long,
    val artist: String,
    val title: String,
    val duration: Long,
    val uri: Uri
)
