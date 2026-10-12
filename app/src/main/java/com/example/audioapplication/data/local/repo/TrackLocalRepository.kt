package com.example.audioapplication.data.local.repo

import com.example.audioapplication.data.local.model.TrackLocal

interface TrackLocalRepository {
    suspend fun getTrackLocalList(): List<TrackLocal>
}