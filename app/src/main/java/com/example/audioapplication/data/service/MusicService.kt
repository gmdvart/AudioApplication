package com.example.audioapplication.data.service

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import com.example.audioapplication.appComponent
import com.example.audioapplication.data.service.constants.K
import com.example.audioapplication.ui.MainActivity
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import kotlinx.coroutines.*
import javax.inject.Inject


class MusicService : MediaLibraryService() {
    private lateinit var mediaLibrarySession: MediaLibrarySession

    @Inject
    lateinit var exoPlayer: ExoPlayer

    @Inject
    lateinit var mediaSource: MediaSource

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        application.appComponent.inject(this)

        serviceScope.launch {
            mediaSource.load()
        }

        mediaLibrarySession = MediaLibrarySession.Builder(this, exoPlayer, DefaultMediaLibrarySessionCallback())
            .setSessionActivity(getSingleTopActivity())
            .build()
    }

    private fun getSingleTopActivity(): PendingIntent {
        return PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    @OptIn(UnstableApi::class)
    override fun onDestroy() {
        serviceScope.cancel()
        mediaLibrarySession.release()
        mediaLibrarySession.player.release()
        super.onDestroy()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession = mediaLibrarySession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaLibrarySession.player
        if (!player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    inner class DefaultMediaLibrarySessionCallback : MediaLibrarySession.Callback {
        override fun onGetLibraryRoot(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            params: LibraryParams?
        ): ListenableFuture<LibraryResult<MediaItem>> {
            return Futures.immediateFuture(LibraryResult.ofItem(mediaSource.getRootItem(), params))
        }

        override fun onGetChildren(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            parentId: String,
            page: Int,
            pageSize: Int,
            params: LibraryParams?
        ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
            val listenableFuture = SettableFuture.create<LibraryResult<ImmutableList<MediaItem>>>()

            when (parentId) {
                K.MEDIA_ROOT_ID -> {
                    mediaSource.whenReady { isInitialized ->
                        if (isInitialized) {
                            listenableFuture.set(
                                LibraryResult.ofItemList(mediaSource.mediaItems, params)
                            )
                        } else {
                            listenableFuture.set(
                                LibraryResult.ofItemList(emptyList(), params)
                            )
                        }
                    }
                }
                else -> {
                    listenableFuture.set(
                        LibraryResult.ofError(LibraryResult.RESULT_ERROR_PERMISSION_DENIED)
                    )
                }
            }

            return listenableFuture
        }

        @UnstableApi
        override fun onSetMediaItems(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
            mediaItems: MutableList<MediaItem>,
            startIndex: Int,
            startPositionMs: Long
        ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> {
            val newMediaItems = mediaItems.map { mediaItem ->
                mediaItem.buildUpon()
                    .setUri(mediaItem.requestMetadata.mediaUri)
                    .build()
            }
            return Futures.immediateFuture(MediaSession.MediaItemsWithStartPosition(newMediaItems, startIndex, startPositionMs))
        }
    }
}