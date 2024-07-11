package com.example.audioapplication.data.service

import android.content.ComponentName
import android.content.Context
import android.util.Log
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaBrowser
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicServiceConnection @Inject constructor(private val context: Context) {
    private lateinit var browserFuture: ListenableFuture<MediaBrowser>
    private val browser: MediaBrowser?
        get() = if (browserFuture.isDone && !browserFuture.isCancelled) browserFuture.get() else null

    private val _mediaItemsInPlay = MutableStateFlow<List<MediaItem>>(listOf())
    val mediaItemsInPlay: StateFlow<List<MediaItem>>
        get() = _mediaItemsInPlay.asStateFlow()

    private val _currentPlayableMediaItem = MutableStateFlow<MediaItem?>(null)
    val currentPlayableMediaItem: StateFlow<MediaItem?>
        get() = _currentPlayableMediaItem.asStateFlow()

    private val _isPlayingAudio = MutableStateFlow<Boolean>(false)
    val isPlayingAudio: StateFlow<Boolean>
        get() = _isPlayingAudio.asStateFlow()

    init {
        initializeMediaBrowser()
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
                val parentId = get().value!!.mediaId
                browseMediaItems(parentId)
            }, MoreExecutors.directExecutor())
        }
    }

    private fun browseMediaItems(parentId: String) {
        val browser = browser ?: return
        val childrenItemFuture = browser.getChildren(parentId, 0, Int.MAX_VALUE, null)
        childrenItemFuture.run {
            addListener({
                val mediaItems = get().value!!
                _mediaItemsInPlay.update { mediaItems.toList() }
            }, MoreExecutors.directExecutor())
        }
    }

    fun releaseMediaBrowser() {
        MediaBrowser.releaseFuture(browserFuture)
    }

    fun selectItem(position: Int) {
        val browser = browser ?: return

        if (position == browser.currentMediaItemIndex && browser.mediaItemCount != 0) {
            if (browser.isPlaying) browser.pause()
            else browser.play()
            return
        }

        with(browser) {
            setMediaItems(_mediaItemsInPlay.value, position, C.TIME_UNSET)
            shuffleModeEnabled = false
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

    inner class ServiceConnectionPlayerListener : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            if (events.contains(Player.EVENT_IS_PLAYING_CHANGED)) _isPlayingAudio.update { player.isPlaying }
            if (events.contains(Player.EVENT_MEDIA_METADATA_CHANGED)) _currentPlayableMediaItem.update { player.currentMediaItem }
        }
    }
}