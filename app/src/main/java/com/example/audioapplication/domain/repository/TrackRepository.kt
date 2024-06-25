package com.example.audioapplication.domain.repository

import com.example.audioapplication.data.model.TrackItem

interface TrackRepository {
    suspend fun getTrackItems(): List<TrackItem>
}