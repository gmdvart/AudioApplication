package com.example.audioapplication.data.service.source

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.example.audioapplication.data.local.mapper.toMediaItem
import com.example.audioapplication.data.local.model.TrackLocal
import com.example.audioapplication.data.service.constants.K
import com.example.audioapplication.data.local.repo.TrackLocalRepository
import javax.inject.Inject

typealias OnReadyListener = (Boolean) -> Unit

interface MediaItemSource {
    val mediaItems: List<MediaItem>

    suspend fun load()
    fun getRootMediaItem(): MediaItem
    fun whenReady(performAction: OnReadyListener): Boolean
    fun refresh()

    sealed class State {
        data object CREATED : State()
        data object INITIALIZED : State()
        data object INITIALIZING : State()
        data object ERROR : State()
    }
}

class DefaultMediaItemSource @Inject constructor(
    private val trackLocalRepository: TrackLocalRepository
) : MediaItemSource {
    private val onReadyListeners = mutableListOf<OnReadyListener>()

    private var state: MediaItemSource.State = MediaItemSource.State.CREATED
        set(value) =
            if (value == MediaItemSource.State.INITIALIZED || value == MediaItemSource.State.ERROR) {
                synchronized(onReadyListeners) {
                    field = value
                    onReadyListeners.forEach { onReadyListener -> onReadyListener.invoke(value == MediaItemSource.State.INITIALIZED) }
                }
            } else {
                field = value
            }

    private var trackLocalList = listOf<TrackLocal>()

    override val mediaItems: List<MediaItem>
        get() = trackLocalList.map { it.toMediaItem(isBrowsable = false, isPlayable = true) }

    override suspend fun load() {
        state = MediaItemSource.State.INITIALIZING
        try {
            trackLocalList = trackLocalRepository.getTrackLocalList()
            state = MediaItemSource.State.INITIALIZED
        } catch (_: Exception) {
            state = MediaItemSource.State.ERROR
        }
    }

    override fun getRootMediaItem(): MediaItem =
        MediaItem.Builder()
            .setMediaId(K.MEDIA_ROOT_ID)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setIsBrowsable(true)
                    .setIsPlayable(false)
                    .build()
            )
            .build()

    override fun whenReady(performAction: OnReadyListener) =
        when (state) {
            MediaItemSource.State.CREATED, MediaItemSource.State.INITIALIZING -> {
                onReadyListeners.add(performAction)
                false
            }

            else -> {
                performAction.invoke(state != MediaItemSource.State.ERROR)
                true
            }
        }

    override fun refresh() {
        onReadyListeners.clear()
        state = MediaItemSource.State.CREATED
    }
}