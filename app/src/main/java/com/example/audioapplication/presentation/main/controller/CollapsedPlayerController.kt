package com.example.audioapplication.presentation.main.controller

import androidx.viewpager2.widget.ViewPager2
import com.example.audioapplication.presentation.adapter.CollapsedPlayerPagerAdapter
import com.example.audioapplication.presentation.models.PlaybackInfoItem
import com.example.audioapplication.presentation.models.TrackItem

class CollapsedPlayerController(
    private val viewPager: ViewPager2,
    private val onPlayPauseClicked: () -> Unit,
    private val onSkipToNextClicked: () -> Unit,
    private val onSkipToPreviousClicked: () -> Unit,
) {
    private var adapter: CollapsedPlayerPagerAdapter = CollapsedPlayerPagerAdapter(onPlayPauseClicked)
    // This index refers to user intention to seek track by swiping track card
    // on collapsed player. This field updates only when user fully scrolls item
    // on ViewPager
    private var intendedItemIndex: Int = -1

    init {
        viewPager.adapter = adapter
        viewPager.registerOnPageChangeCallback(CollapsedPlayerPagerOnPageChangeCallback())
    }

    fun submitTracks(trackItems: List<TrackItem>) {
        adapter.submitList(trackItems) {
            // Selected index based on media source
            val selectedItemIndex = adapter.currentList.indexOfFirst { it.isSelected }

            when {
                // When user intended selection and media source selection are synchronized then reset intention selection
                intendedItemIndex == selectedItemIndex -> { intendedItemIndex = -1 }
                // First priority is to display user intention on swiped track
                intendedItemIndex >= 0 -> { viewPager.setCurrentItem(intendedItemIndex, false) }
                // Syncing selection with media source
                selectedItemIndex >= 0 -> { viewPager.setCurrentItem(selectedItemIndex, false) }
            }
        }
    }

    fun updatePlaybackInfo(playbackInfoItem: PlaybackInfoItem) {
        adapter.updatePlaybackInfo(playbackInfoItem)
    }

    inner class CollapsedPlayerPagerOnPageChangeCallback() : ViewPager2.OnPageChangeCallback() {
        private var currentItem: Int = -1

        override fun onPageScrollStateChanged(state: Int) {
            when (state) {
                ViewPager2.SCROLL_STATE_DRAGGING -> {
                    currentItem = viewPager.currentItem
                }
                ViewPager2.SCROLL_STATE_IDLE -> {
                    val start = if (currentItem != -1) currentItem else return

                    currentItem = -1

                    val end = viewPager.currentItem

                    if (end > start) onSkipToNextClicked()
                    if (end < start) onSkipToPreviousClicked()

                    if (end != start) intendedItemIndex = end
                }
                else -> {  }
            }
        }
    }
}