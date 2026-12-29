package com.tkofficial.faabox.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tkofficial.faabox.data.repository.FaaBoxRepository
import com.tkofficial.faabox.domain.model.HomeFeed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(
        val feed: HomeFeed,
        val isRefreshing: Boolean = false,
        val selectedGenre: String? = null
    ) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

class HomeViewModel(private val repository: FaaBoxRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        load(forceRefresh = false)
    }

    fun load(forceRefresh: Boolean = true) {
        val current = _uiState.value
        if (forceRefresh && current is HomeUiState.Success) {
            _uiState.value = current.copy(isRefreshing = true)
        } else if (current !is HomeUiState.Success) {
            _uiState.value = HomeUiState.Loading
        }

        viewModelScope.launch {
            repository.loadHomeFeed(forceRefresh)
                .onSuccess { feed ->
                    val prevGenre = (current as? HomeUiState.Success)?.selectedGenre
                    _uiState.value = HomeUiState.Success(
                        feed = feed,
                        isRefreshing = false,
                        selectedGenre = prevGenre?.takeIf { it in feed.availableGenres }
                    )
                }
                .onFailure { err ->
                    _uiState.value = HomeUiState.Error(err.localizedMessage ?: "Failed to load home feed")
                }
        }
    }

    fun selectGenre(genre: String?) {
        val current = _uiState.value
        if (current is HomeUiState.Success) {
            _uiState.value = current.copy(
                selectedGenre = if (current.selectedGenre == genre) null else genre
            )
        }
    }
}
