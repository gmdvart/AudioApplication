package com.example.audioapplication.presentation.main

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audioapplication.domain.main.usecases.BrowseMediaItemsUseCase
import com.example.audioapplication.domain.main.usecases.GetCurrentTracksUseCase
import com.example.audioapplication.domain.main.usecases.GetLibraryRootMediaItemUseCase
import com.example.audioapplication.domain.main.usecases.GetPlaybackInfoUseCase
import com.example.audioapplication.domain.main.usecases.SelectMediaItemUseCase
import com.example.audioapplication.domain.main.usecases.SkipToNextUseCase
import com.example.audioapplication.domain.main.usecases.SkipToPreviousUseCase
import com.example.audioapplication.presentation.mappers.playbackinfo.toUiItem
import com.example.audioapplication.presentation.mappers.track.toUiItem
import com.example.audioapplication.presentation.models.PlaybackInfoItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

class MainActivityViewModel(
    private val getLibraryRootMediaItemUseCase: GetLibraryRootMediaItemUseCase,
    private val browseMediaItemsUseCase: BrowseMediaItemsUseCase,
    private val getCurrentTracksUseCase: GetCurrentTracksUseCase,
    private val selectMediaItemUseCase: SelectMediaItemUseCase,
    private val getPlaybackInfoUseCase: GetPlaybackInfoUseCase,
    private val skipToNextUseCase: SkipToNextUseCase,
    private val skipToPreviousUseCase: SkipToPreviousUseCase
) : ViewModel() {

    val playbackInfoItem = getPlaybackInfoUseCase()
        .map { it.toUiItem() }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000L),
            null
        )

    val trackItems = combine(getCurrentTracksUseCase(), getPlaybackInfoUseCase()) {
        currentTracks, playbackInfo ->
        currentTracks.map { track ->
            val isSelected = playbackInfo.track?.id == track.id
            track.toUiItem(
                isSelected = isSelected,
                isPlaying = isSelected && playbackInfo.isPlaying
            )
        }
    }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000L),
            emptyList()
        )

    init {
        viewModelScope.launch {
            getLibraryRootMediaItemUseCase().collectLatest {
                it?.let { browseMediaItemsUseCase(it.mediaId) }
            }
        }
    }

    fun selectTrack(position: Int) {
        selectMediaItemUseCase(position)
    }

    fun skipToNext() {
        skipToNextUseCase()
    }

    fun skipToPrevious() {
        skipToPreviousUseCase()
    }

    class Factory @Inject constructor(
        private val getLibraryRootMediaItemUseCase: GetLibraryRootMediaItemUseCase,
        private val browseMediaItemsUseCase: BrowseMediaItemsUseCase,
        private val getCurrentTracksUseCase: GetCurrentTracksUseCase,
        private val selectMediaItemUseCase: SelectMediaItemUseCase,
        private val getPlaybackInfoUseCase: GetPlaybackInfoUseCase,
        private val skipToNextUseCase: SkipToNextUseCase,
        private val skipToPreviousUseCase: SkipToPreviousUseCase,
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainActivityViewModel::class.java))
                return MainActivityViewModel(
                    getLibraryRootMediaItemUseCase,
                    browseMediaItemsUseCase,
                    getCurrentTracksUseCase,
                    selectMediaItemUseCase,
                    getPlaybackInfoUseCase,
                    skipToNextUseCase,
                    skipToPreviousUseCase,
                ) as T
            throw IllegalArgumentException("Unknown ViewModel was provided for ${this::class.java.simpleName}")
        }
    }
}