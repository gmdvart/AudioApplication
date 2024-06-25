package com.example.audioapplication.data.repository

import com.example.audioapplication.data.content.TrackResolverHelper
import com.example.audioapplication.data.model.TrackItem
import com.example.audioapplication.domain.repository.TrackRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class TrackRepositoryImpl @Inject constructor (private val trackResolverHelper: TrackResolverHelper) : TrackRepository {
    override suspend fun getTrackItems(): List<TrackItem> = withContext(Dispatchers.IO) {
        trackResolverHelper.resolveTracks()
    }
}