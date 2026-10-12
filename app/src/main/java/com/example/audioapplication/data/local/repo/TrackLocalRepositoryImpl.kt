package com.example.audioapplication.data.local.repo

import com.example.audioapplication.data.local.source.TrackLocalSource
import com.example.audioapplication.data.local.model.TrackLocal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class TrackLocalRepositoryImpl @Inject constructor (private val trackLocalSource: TrackLocalSource) : TrackLocalRepository {
    override suspend fun getTrackLocalList(): List<TrackLocal> = withContext(Dispatchers.IO) {
        trackLocalSource.resolve()
    }
}