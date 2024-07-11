package com.example.audioapplication.ui.main_screen

import com.example.audioapplication.domain.model.TrackModel

data class MainScreenState(
    val currentPlayableItem: TrackModel? = null,
    val trackItems: List<TrackModel> = listOf(),
    val isLoading: Boolean = false,
    val errorMessage: String = ""
)