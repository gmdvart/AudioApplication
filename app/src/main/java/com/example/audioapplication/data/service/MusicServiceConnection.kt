package com.example.audioapplication.data.service

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaBrowser
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

class MusicServiceConnection @Inject constructor(private val context: Context) {
    private lateinit var browserFuture: ListenableFuture<MediaBrowser>
    private val browser: MediaBrowser?
        get() = if (browserFuture.isDone && !browserFuture.isCancelled) browserFuture.get() else null

    private val _mediaItems = MutableStateFlow<List<MediaItem>>(listOf())
    val mediaItems = _mediaItems.asStateFlow()

    init {
        initializeMediaBrowser()
    }

    private fun initializeMediaBrowser() {
        val sessionToken = SessionToken(context, ComponentName(context, MusicService::class.java))
        browserFuture = MediaBrowser.Builder(context, sessionToken).buildAsync()
        browserFuture.addListener({
            browseContent()
        }, MoreExecutors.directExecutor())
    }

    private fun browseContent() {
        val browser = browser ?: return

        val rootItemFuture = browser.getLibraryRoot(null)
        rootItemFuture.run {
            addListener({
                val parentId = get().value!!.mediaId
                browseMediaItems(browser, parentId)
            }, MoreExecutors.directExecutor())
        }
    }

    private fun browseMediaItems(browser: MediaBrowser, parentId: String) {
        val childrenItemFuture = browser.getChildren(parentId, 0, Int.MAX_VALUE, null)
        childrenItemFuture.run {
            addListener({
                val mediaItems = get().value!!
                _mediaItems.update { mediaItems.toList() }
            }, MoreExecutors.directExecutor())
        }
    }

    fun releaseMediaBrowser() {
        MediaBrowser.releaseFuture(browserFuture)
    }

    fun selectItem(position: Int) {
        val browser = browser ?: return

        if (position == browser.currentMediaItemIndex) {
            if (browser.isPlaying) browser.pause()
            else browser.play()
        }

        with(browser) {
            setMediaItems(_mediaItems.value, position, C.TIME_UNSET)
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
}