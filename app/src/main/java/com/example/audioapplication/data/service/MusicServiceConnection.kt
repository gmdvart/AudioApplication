package com.example.audioapplication.data.service

import android.content.ComponentName
import android.content.Context
import android.util.Log
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaBrowser
import androidx.media3.session.SessionToken
import com.example.audioapplication.data.service.constants.K
import com.example.audioapplication.data.service.mapper.toTrack
import com.example.audioapplication.domain.main.model.PlaybackInfo
import com.example.audioapplication.domain.main.model.Track
import com.example.audioapplication.presentation.main.controller.ExpandedPlayerController
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicServiceConnection @Inject constructor(private val context: Context) {
    private lateinit var browserFuture: ListenableFuture<MediaBrowser>
    private val browser: MediaBrowser?
        get() = if (browserFuture.isDone && !browserFuture.isCancelled) browserFuture.get() else null

    private var isDurationTimerActive = false
    private var durationTimerCoroutineScope: CoroutineScope? = null

    private val _libraryRootMediaItem = MutableStateFlow<MediaItem?>(null)
    val libraryRootMediaItem: StateFlow<MediaItem?>
        get() = _libraryRootMediaItem.asStateFlow()

    private var mediaItemsParentId: String? = null
    private val _currentTracks = MutableStateFlow<List<Track>>(listOf())
    val currentTracks: StateFlow<List<Track>>
        get() = _currentTracks.asStateFlow()

    private val _playbackInfo = MutableStateFlow(PlaybackInfo())
    val playbackInfo: StateFlow<PlaybackInfo>
        get() = _playbackInfo.asStateFlow()

    init {
        initializeMediaBrowser()
        startCurrentDurationTimer()
    }

    private fun startCurrentDurationTimer() {
        isDurationTimerActive = true

        durationTimerCoroutineScope = CoroutineScope(Dispatchers.Main)
        durationTimerCoroutineScope?.launch {
            while (isDurationTimerActive) {
                _playbackInfo.update { it.copy(currentDuration = browser?.currentPosition ?: 0) }
                delay(K.UPDATE_INTERVAL)
            }
        }
    }

    private fun stopCurrentDurationTimer() {
        isDurationTimerActive = false

        durationTimerCoroutineScope?.cancel()
    }

    private fun initializeMediaBrowser() {
        val sessionToken = SessionToken(context, ComponentName(context, MusicService::class.java))
        browserFuture = MediaBrowser.Builder(context, sessionToken).buildAsync()
        browserFuture.run {
            addListener({
                val readyBrowser = get()
                readyBrowser.addListener(ServiceConnectionPlayerListener())
                browseContent()
            }, MoreExecutors.directExecutor())
        }
    }

    private fun browseContent() {
        val browser = browser ?: return
        val rootItemFuture = browser.getLibraryRoot(null)
        rootItemFuture.run {
            addListener({
                val libraryRoot = get().value
                _libraryRootMediaItem.update { libraryRoot }
            }, MoreExecutors.directExecutor())
        }
    }

    fun browseMediaItems(parentId: String) {
        val browser = browser ?: return

        if (mediaItemsParentId != parentId) mediaItemsParentId = parentId
        else return

        val childrenItemFuture = browser.getChildren(parentId, 0, Int.MAX_VALUE, null)
        childrenItemFuture.run {
            addListener({
                val mediaItems = get().value!!
                browser.setMediaItems(mediaItems)
                _currentTracks.update { mediaItems.map { it.toTrack() } }
            }, MoreExecutors.directExecutor())
        }
    }

    fun releaseMediaBrowser() {
        stopCurrentDurationTimer()
        MediaBrowser.releaseFuture(browserFuture)
    }

    fun selectMediaItem(position: Int) {
        val browser = browser ?: return

        if (position == browser.currentMediaItemIndex && browser.mediaItemCount != 0) {
            playPause()
            return
        }

        with(browser) {
            seekToDefaultPosition(position)
            prepare()
            play()
        }
    }

    fun skipToNext() {
        browser?.seekToNextMediaItem()
    }

    fun skipToPrevious() {
        browser?.seekToPreviousMediaItem()
    }

    fun playPause() {
        browser?.let { if (it.isPlaying) it.pause() else it.play() }
    }

    fun seekTo(positionMs: Long) {
        browser?.seekTo(positionMs)
    }

    inner class ServiceConnectionPlayerListener : Player.Listener {

        override fun onEvents(player: Player, events: Player.Events) {
            if (events.contains(Player.EVENT_IS_PLAYING_CHANGED)) {
                _playbackInfo.update { it.copy(isPlaying = player.isPlaying) }
            }
            if (events.containsAny(Player.EVENT_MEDIA_ITEM_TRANSITION, Player.EVENT_TIMELINE_CHANGED)) {
                val playerDuration = player.duration
                if (playerDuration != C.TIME_UNSET) {
                    _playbackInfo.update {
                        PlaybackInfo(
                            track = player.currentMediaItem?.toTrack(),
                            isPlaying = player.isPlaying,
                            totalDuration = playerDuration,
                            currentDuration = player.currentPosition,
                            artworkData = player.mediaMetadata.artworkData
                        )
                    }
                }
            }
            if (events.contains(Player.EVENT_POSITION_DISCONTINUITY)) {
                _playbackInfo.update { it.copy(currentDuration = player.currentPosition) }
            }
            if (events.contains(Player.EVENT_MEDIA_METADATA_CHANGED)) {
                _playbackInfo.update { it.copy(artworkData = player.mediaMetadata.artworkData) }
            }
        }
    }
}