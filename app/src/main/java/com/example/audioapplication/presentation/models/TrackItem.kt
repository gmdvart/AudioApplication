package com.example.audioapplication.presentation.models

data class TrackItem(
    val id: String,
    val title: String,
    val artist: String,
    val totalDuration: String,
    val isSelected: Boolean = false,
    val isPlaying: Boolean = false
)