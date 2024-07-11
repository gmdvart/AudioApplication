package com.example.audioapplication.ui.main_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audioapplication.domain.main_screen.MainScreenUseCases
import com.example.audioapplication.domain.util.RepoResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

class MainScreenViewModel(
    private val mainScreenUseCases: MainScreenUseCases
) : ViewModel() {

    private var _state = MutableStateFlow(MainScreenState(isLoading = true))
    val state: StateFlow<MainScreenState>
        get() = _state.asStateFlow()

    init {
        initializeState()
    }

    override fun onCleared() {
        mainScreenUseCases.releaseMediaBrowser()
        super.onCleared()
    }

    private fun initializeState() {
        viewModelScope.launch {
            with(mainScreenUseCases) {
                _state.update { MainScreenState(isLoading = true) }

                getTrackList().collectLatest { repoResult ->
                    when (repoResult) {
                        is RepoResult.Success -> {
                            _state.update { MainScreenState(trackItems = repoResult.data) }
                        }
                        is RepoResult.Error -> {
                            _state.update { MainScreenState(errorMessage = repoResult.message ?: "An unexpected error occurred.") }
                        }
                    }
                }

                getCurrentPlayableItem().collectLatest { item ->
                    _state.update {
                        _state.value.copy(currentPlayableItem = item)
                    }
                }
            }
        }
    }

    fun onEvent(event: MainScreenEvent) {
        when (event) {
            is MainScreenEvent.SelectTrack -> {
                mainScreenUseCases.selectTrack(event.trackPosition)
            }
        }
    }

    class Factory @Inject constructor(
        private val mainScreenUseCases: MainScreenUseCases
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainScreenViewModel::class.java)) {
                return MainScreenViewModel(mainScreenUseCases) as T
            } else {
                throw IllegalArgumentException("An unknown ViewModel class was provided.")
            }
        }
    }
}