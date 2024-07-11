package com.example.audioapplication.domain.main_screen

import com.example.audioapplication.data.mappers.toTrackItemModel
import com.example.audioapplication.domain.model.TrackModel
import com.example.audioapplication.domain.repository.TrackRepository
import com.example.audioapplication.domain.util.RepoResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GetTrackListUseCase @Inject constructor (
    private val trackRepository: TrackRepository
) {
    operator fun invoke(): Flow<RepoResult<List<TrackModel>>> = flow {
        try {
            val trackListItems = trackRepository.getTrackItems().map { it.toTrackItemModel() }
            emit(RepoResult.Success(data = trackListItems))
        } catch (e: Exception) {
            emit(RepoResult.Error(message = e.message))
        }
    }
}