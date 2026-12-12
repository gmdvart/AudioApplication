package com.example.audioapplication.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.audioapplication.databinding.CollapsedPlayerItemBinding
import com.example.audioapplication.presentation.models.PlaybackInfoItem
import com.example.audioapplication.presentation.models.TrackItem

class CollapsedPlayerPagerAdapter(
    private val onPlayPauseClicked: () -> Unit
) : ListAdapter<TrackItem, CollapsedPlayerPagerAdapter.CollapsedPlayerItemViewHolder>(diffCallback) {

    private var playbackInfoItem: PlaybackInfoItem? = null

    inner class CollapsedPlayerItemViewHolder(
        private val binding: CollapsedPlayerItemBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: TrackItem) {
            with(binding) {
                titleTextView.text = item.title
                artistTextView.text = item.artist
                playPauseButton.setOnClickListener { onPlayPauseClicked() }
            }

            bindProgress(item)
            bindPlayPause(item)
        }

        fun bindProgress(item: TrackItem) {
            // Updating progress only on valid track. When track switches visually progress should instantly fall to zero
            val progress =
                if (item.id == playbackInfoItem?.trackItem?.id) (playbackInfoItem!!.progress * 100).toInt()
                else 0

            binding.progressIndicator.setProgressCompat(progress, false)
        }

        fun bindPlayPause(item: TrackItem) {
            binding.playPauseButton.isSelected = item.isPlaying
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CollapsedPlayerItemViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val binding = CollapsedPlayerItemBinding.inflate(layoutInflater, parent, false)
        return CollapsedPlayerItemViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: CollapsedPlayerItemViewHolder,
        position: Int,
    ) {
        holder.bind(getItem(position))
    }

    override fun onBindViewHolder(
        holder: CollapsedPlayerItemViewHolder,
        position: Int,
        payloads: List<Any?>
    ) {
        val item = getItem(position)

        if (payloads.isEmpty()) holder.bind(item)
        if (PROGRESS_CHANGE in payloads) holder.bindProgress(item)
        if (PLAY_STATE_CHANGE in payloads) holder.bindPlayPause(item)
    }

    fun updatePlaybackInfo(playbackInfo: PlaybackInfoItem) {
        playbackInfoItem = playbackInfo

        val itemIndex = currentList.indexOfFirst { trackItem -> trackItem.id == playbackInfo.trackItem?.id }

        if (itemIndex >= 0)
            notifyItemChanged(itemIndex, PROGRESS_CHANGE)
    }

    companion object {
        private val diffCallback = object : DiffUtil.ItemCallback<TrackItem>() {
            override fun areItemsTheSame(oldItem: TrackItem, newItem: TrackItem): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(
                oldItem: TrackItem, newItem: TrackItem
            ): Boolean {
                return oldItem.title == newItem.title
                        && oldItem.artist == newItem.artist
                        && oldItem.isPlaying == newItem.isPlaying
            }

            override fun getChangePayload(oldItem: TrackItem, newItem: TrackItem): Any? {
                return if (oldItem.title == newItem.title
                    && oldItem.artist == newItem.artist
                    && oldItem.isPlaying != newItem.isPlaying
                )
                    PLAY_STATE_CHANGE
                else
                    null
            }
        }

        const val PROGRESS_CHANGE = "progress_change"
        const val PLAY_STATE_CHANGE = "play_state_change"
    }
}