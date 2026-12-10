package com.example.audioapplication.domain.main.model

data class PlaybackInfo(
    val track: Track? = null,
    val isPlaying: Boolean = false,
    val totalDuration: Long = 0,
    val currentDuration: Long = 0,
    val artworkData: ByteArray? = null,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as PlaybackInfo

        if (isPlaying != other.isPlaying) return false
        if (totalDuration != other.totalDuration) return false
        if (currentDuration != other.currentDuration) return false
        if (track != other.track) return false
        if (!artworkData.contentEquals(other.artworkData)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = isPlaying.hashCode()
        result = 31 * result + totalDuration.hashCode()
        result = 31 * result + currentDuration.hashCode()
        result = 31 * result + track.hashCode()
        result = 31 * result + (artworkData?.contentHashCode() ?: 0)
        return result
    }
}