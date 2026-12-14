package com.example.audioapplication.presentation.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.audioapplication.databinding.TrackListItemBinding
import com.example.audioapplication.presentation.models.TrackItem

class TrackListItemAdapter(
    private val onItemClickIndexed: (Int, TrackItem) -> Unit
) : ListAdapter<TrackItem, TrackListItemAdapter.TrackListItemViewHolder>(diffCallback) {

    override fun onCreateViewHolder(viewGroup: ViewGroup, position: Int): TrackListItemViewHolder {
        val layoutInflater = LayoutInflater.from(viewGroup.context)
        val binding = TrackListItemBinding.inflate(layoutInflater, viewGroup, false)
        return TrackListItemViewHolder(binding)
    }

    override fun onBindViewHolder(viewHolder: TrackListItemViewHolder, position: Int) {
        val trackModel = getItem(position)
        viewHolder.bind(position, trackModel)
    }

    inner class TrackListItemViewHolder(
        private val binding: TrackListItemBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(position: Int, trackItem: TrackItem) {
            itemView.setOnClickListener { onItemClickIndexed(position, trackItem) }

            itemView.isSelected = trackItem.isSelected

            with(binding) {
                songTitle.text = trackItem.title
                songArtist.text = trackItem.artist

                playingIndicator.visibility = if (trackItem.isPlaying) View.VISIBLE else View.INVISIBLE
            }
        }
    }

    companion object {
        private val diffCallback = object : DiffUtil.ItemCallback<TrackItem>() {
            override fun areItemsTheSame(trackItem0: TrackItem, trackItem1: TrackItem): Boolean {
                return trackItem0.id == trackItem1.id
            }

            override fun areContentsTheSame(trackItem0: TrackItem, trackItem1: TrackItem): Boolean {
                return trackItem0.isSelected == trackItem1.isSelected &&
                        trackItem0.isPlaying == trackItem1.isPlaying &&
                        trackItem0.title == trackItem1.title &&
                        trackItem0.artist == trackItem1.artist
            }
        }
    }
}