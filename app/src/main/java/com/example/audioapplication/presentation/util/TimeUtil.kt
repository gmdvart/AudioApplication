package com.example.audioapplication.presentation.util

fun formatTrackDuration(milliseconds: Long): String {
    if (milliseconds <= 0) return "00:00"

    val minutes = milliseconds / (60 * 1000)
    val seconds = (milliseconds / 1000) % 60

    var result = if (minutes / 10 > 0) "$minutes:" else "0$minutes:"
    result += if (seconds / 10 > 0) "$seconds" else "0$seconds"

    return result
}