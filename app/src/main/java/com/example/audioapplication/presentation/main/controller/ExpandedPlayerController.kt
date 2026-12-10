package com.example.audioapplication.presentation.main.controller

import coil.load
import com.example.audioapplication.R
import com.example.audioapplication.databinding.ExpandedPlayerBinding
import com.example.audioapplication.presentation.models.PlaybackInfoItem
import com.example.audioapplication.presentation.models.TrackItem
import com.example.audioapplication.presentation.util.formatTrackDuration
import com.google.android.material.slider.Slider

class ExpandedPlayerController(
    private val binding: ExpandedPlayerBinding,
    private val onPlayPauseClick: () -> Unit,
    private val onNextClick: () -> Unit,
    private val onPreviousClick: () -> Unit,
    private val onSeekTo: (Long) -> Unit,
) {
    private var isUserSeeking: Boolean = false
    private var playbackInfoItem: PlaybackInfoItem? = null
    private var seekingTrackId: String? = null
    private var artworkData: ByteArray? = null

    init {
        with(binding) {
            playPauseImageView.setOnClickListener { onPlayPauseClick() }
            previousImageView.setOnClickListener { onPreviousClick() }
            nextImageView.setOnClickListener { onNextClick() }

            setUpProgressSlider()
        }
    }

    private fun ExpandedPlayerBinding.setUpProgressSlider() {
        progressSlider.addOnSliderTouchListener(OnProgressSliderTouchListener())
        progressSlider.addOnChangeListener(OnProgressSliderValueChangeListener())
    }

    fun updatePlaybackInfo(playbackInfoItem: PlaybackInfoItem) {
        this.playbackInfoItem = playbackInfoItem.also {
            if (this@ExpandedPlayerController.playbackInfoItem?.trackItem != it.trackItem && isUserSeeking)
                seekingTrackId = null

            with(binding) {
                it.trackItem?.let { trackItem -> updateTrackInfo(trackItem) }
                updateTrackProgress(it)
                updateArtworkData(it.artworkData)
                playPauseImageView.isSelected = it.isPlaying
            }
        }
    }

    private fun ExpandedPlayerBinding.updateTrackInfo(trackItem: TrackItem) {
        titleTextView.text = trackItem.title
        artistTextView.text = trackItem.artist
    }

    private fun ExpandedPlayerBinding.updateArtworkData(artworkData: ByteArray?) {
        val oldArtworkData = this@ExpandedPlayerController.artworkData

        if (!artworkData.contentEquals(oldArtworkData)) {
            this@ExpandedPlayerController.artworkData = artworkData

            albumArtImageView.load(artworkData) {
                placeholder(R.drawable.ic_placeholder)
                error(R.drawable.ic_error)
                fallback(R.drawable.ic_placeholder)
            }
        }
    }

    private fun ExpandedPlayerBinding.updateTrackProgress(playbackInfoItem: PlaybackInfoItem) {
        if (!isUserSeeking) {
            progressSlider.value = playbackInfoItem.progress
            currentDurationTextView.text = formatTrackDuration(playbackInfoItem.currentDurationMs)
        }

        totalDurationTextView.text = formatTrackDuration(playbackInfoItem.totalDurationMs)
    }

    inner class OnProgressSliderTouchListener : Slider.OnSliderTouchListener {
        override fun onStartTrackingTouch(slider: Slider) {
            isUserSeeking = true
            seekingTrackId = playbackInfoItem?.trackItem?.id
        }

        override fun onStopTrackingTouch(slider: Slider) {
            isUserSeeking = false

            val info = playbackInfoItem ?: return

            val currentPositionMs = (info.totalDurationMs * slider.value).toLong()
            if (seekingTrackId != null) onSeekTo(currentPositionMs)
        }
    }

    inner class OnProgressSliderValueChangeListener : Slider.OnChangeListener {
        override fun onValueChange(slider: Slider, value: Float, fromUser: Boolean
        ) {
            val info = playbackInfoItem ?: return

            if (fromUser && isUserSeeking && seekingTrackId != null) {
                val currentPositionMs = (info.totalDurationMs * value).toLong()
                binding.currentDurationTextView.text = formatTrackDuration(currentPositionMs)
            }
        }
    }
}