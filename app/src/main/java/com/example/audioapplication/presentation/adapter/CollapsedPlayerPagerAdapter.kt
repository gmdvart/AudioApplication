package com.example.audioapplication.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.audioapplication.databinding.CollapsedPlayerItemBinding
import com.example.audioapplication.presentation.models.TrackItem

class CollapsedPlayerPagerAdapter(
    private val onPlayPauseClicked: () -> Unit
) : ListAdapter<TrackItem, CollapsedPlayerPagerAdapter.CollapsedPlayerItemViewHolder>(diffCallback) {

    inner class CollapsedPlayerItemViewHolder(
        private val binding: CollapsedPlayerItemBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: TrackItem) {
            with(binding) {
                titleTextView.text = item.title
                artistTextView.text = item.artist
                playPauseImageView.setOnClickListener { onPlayPauseClicked() }
            }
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
        position: Int
    ) {
        holder.bind(getItem(position))
    }

    companion object {
        private val diffCallback = object : DiffUtil.ItemCallback<TrackItem>() {
            override fun areItemsTheSame(oldItem: TrackItem, newItem: TrackItem): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(
                oldItem: TrackItem, newItem: TrackItem
            ): Boolean {
                return oldItem.title == newItem.title && oldItem.artist == newItem.artist
            }
        }
    }
}