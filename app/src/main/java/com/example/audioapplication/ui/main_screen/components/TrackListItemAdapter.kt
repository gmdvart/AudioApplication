package com.example.audioapplication.ui.main_screen.components

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.audioapplication.databinding.TrackListItemBinding
import com.example.audioapplication.domain.model.TrackModel

class TrackListItemAdapter(
    private val onItemClick: (Int) -> Unit
) : ListAdapter<TrackModel, TrackListItemAdapter.TrackListItemViewHolder>(diffCallback) {

    override fun onCreateViewHolder(viewGroup: ViewGroup, position: Int): TrackListItemViewHolder {
        val layoutInflater = LayoutInflater.from(viewGroup.context)
        val binding = TrackListItemBinding.inflate(layoutInflater, viewGroup, false)
        return TrackListItemViewHolder(binding)
    }

    override fun onBindViewHolder(viewHolder: TrackListItemViewHolder, position: Int) {
        val trackModel = getItem(position)
        viewHolder.bind(trackModel, position)
    }

    inner class TrackListItemViewHolder(
        private val binding: TrackListItemBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(trackModel: TrackModel, position: Int) {
            itemView.setOnClickListener { onItemClick(position) }
            with(binding) {
                songTitle.text = trackModel.title
                songArtist.text = trackModel.artist
                songDuration.text = trackModel.duration
            }
        }
    }

    companion object {
        private val diffCallback = object : DiffUtil.ItemCallback<TrackModel>() {
            override fun areItemsTheSame(trackModel0: TrackModel, trackModel1: TrackModel): Boolean {
                return trackModel0.id == trackModel1.id
            }

            override fun areContentsTheSame(trackModel0: TrackModel, trackModel1: TrackModel): Boolean {
                return trackModel0 == trackModel1
            }
        }
    }
}