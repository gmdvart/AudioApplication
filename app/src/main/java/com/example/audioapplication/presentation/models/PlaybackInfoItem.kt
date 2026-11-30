package com.example.audioapplication.presentation.models

data class PlaybackInfoItem(
    val trackItem: TrackItem?,
    val isPlaying: Boolean,
    val totalDuration: String,
    val currentDuration: String,
    val progress: Float,
)