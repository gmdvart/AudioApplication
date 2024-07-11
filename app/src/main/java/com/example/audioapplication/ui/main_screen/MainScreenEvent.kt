package com.example.audioapplication.ui.main_screen

sealed class MainScreenEvent {
    data class SelectTrack(val trackPosition: Int) : MainScreenEvent()
}