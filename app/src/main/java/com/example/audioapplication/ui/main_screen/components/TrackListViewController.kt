package com.example.audioapplication.ui.main_screen.components

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.audioapplication.domain.model.TrackModel

class TrackListViewController(
    recyclerView: RecyclerView,
    onItemClick: (Int) -> Unit
) {
    private var adapter: TrackListItemAdapter

    init {
        val context = recyclerView.context
        recyclerView.layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)

        adapter = TrackListItemAdapter(onItemClick)
        recyclerView.adapter = adapter
    }

    fun updateTrackList(tracks: List<TrackModel>) {
        adapter.submitList(tracks)
    }
}