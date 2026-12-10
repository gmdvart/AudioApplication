package com.example.audioapplication.presentation.models

data class PlaybackInfoItem(
    val trackItem: TrackItem?,
    val isPlaying: Boolean,
    val totalDurationMs: Long,
    val currentDurationMs: Long,
    val artworkData: ByteArray?
) {
    val progress: Float
        get() = if (totalDurationMs != 0L) (currentDurationMs.toFloat() / totalDurationMs).coerceIn(0f, 1f) else 0f

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as PlaybackInfoItem

        if (isPlaying != other.isPlaying) return false
        if (totalDurationMs != other.totalDurationMs) return false
        if (currentDurationMs != other.currentDurationMs) return false
        if (trackItem != other.trackItem) return false
        if (!artworkData.contentEquals(other.artworkData)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = isPlaying.hashCode()
        result = 31 * result + totalDurationMs.hashCode()
        result = 31 * result + currentDurationMs.hashCode()
        result = 31 * result + trackItem.hashCode()
        result = 31 * result + (artworkData?.contentHashCode() ?: 0)

        return result
    }
}