package com.example.audioapplication.data.service

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.example.audioapplication.data.mappers.toMediaItem
import com.example.audioapplication.data.model.TrackItem
import com.example.audioapplication.data.service.constants.K
import com.example.audioapplication.domain.repository.TrackRepository
import javax.inject.Inject

typealias OnReadyListener = (Boolean) -> Unit

interface MediaSource {
    val mediaItems: List<MediaItem>

    suspend fun load()
    fun getRootItem(): MediaItem
    fun whenReady(performAction: OnReadyListener): Boolean
    fun refresh()

    sealed class State {
        data object CREATED : State()
        data object INITIALIZED : State()
        data object INITIALIZING : State()
        data object ERROR : State()
    }
}

class DefaultMediaSource @Inject constructor(
    private val trackRepository: TrackRepository
) : MediaSource {
    private val onReadyListeners = mutableListOf<OnReadyListener>()

    private var state: MediaSource.State = MediaSource.State.CREATED
        set(value) =
            if (value == MediaSource.State.INITIALIZED || value == MediaSource.State.ERROR) {
                synchronized(onReadyListeners) {
                    field = value
                    onReadyListeners.forEach { onReadyListener ->
                        onReadyListener.invoke(value == MediaSource.State.INITIALIZED)
                    }
                }
            } else {
                field = value
            }

    private var trackItems = listOf<TrackItem>()

    override val mediaItems: List<MediaItem>
        get() = trackItems.map { it.toMediaItem() }

    override suspend fun load() {
        state = MediaSource.State.INITIALIZING
        try {
            trackItems = trackRepository.getTrackItems()
            state = MediaSource.State.INITIALIZED
        } catch (e: Exception) {
            state = MediaSource.State.ERROR
        }
    }

    override fun getRootItem(): MediaItem =
        MediaItem.Builder()
            .setMediaId(K.MEDIA_ROOT_ID)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setIsBrowsable(false)
                    .setIsPlayable(false)
                    .build()
            )
            .build()

    override fun whenReady(performAction: OnReadyListener) =
        when (state) {
            MediaSource.State.CREATED, MediaSource.State.INITIALIZING -> {
                onReadyListeners.add(performAction)
                false
            }

            else -> {
                performAction.invoke(state != MediaSource.State.ERROR)
                true
            }
        }

    override fun refresh() {
        onReadyListeners.clear()
        state = MediaSource.State.CREATED
    }
}