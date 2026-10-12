package com.example.audioapplication.domain.main.model

data class PlaybackInfo(
    val track: Track? = null,
    val isPlaying: Boolean = false,
    val totalDuration: Long = 0,
    val currentDuration: Long = 0,
)