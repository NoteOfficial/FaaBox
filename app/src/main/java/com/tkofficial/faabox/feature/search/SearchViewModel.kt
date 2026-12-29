package com.tkofficial.faabox.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tkofficial.faabox.core.config.FaaBoxConfig
import com.tkofficial.faabox.data.local.database.SearchHistoryEntity
import com.tkofficial.faabox.data.repository.FaaBoxRepository
import com.tkofficial.faabox.domain.model.MediaItem
import com.tkofficial.faabox.domain.model.SearchSuggestion
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val suggestions: List<SearchSuggestion> = emptyList(),
    val results: List<MediaItem> = emptyList(),
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false,
    val error: String? = null
)

class SearchViewModel(private val repository: FaaBoxRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    val recentSearches: StateFlow<List<SearchHistoryEntity>> = repository.observeSearchHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var searchJob: Job? = null
    private var suggestJob: Job? = null

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery, error = null) }
        suggestJob?.cancel()
        searchJob?.cancel()

        val trimmed = newQuery.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(suggestions = emptyList(), results = emptyList(), isLoading = false, hasSearched = false) }
            return
        }

        if (trimmed.length >= 2) {
            suggestJob = viewModelScope.launch {
                delay(220L)
                val list = repository.suggest(trimmed)
                _uiState.update { it.copy(suggestions = list) }
            }
            searchJob = viewModelScope.launch {
                delay(FaaBoxConfig.SEARCH_DEBOUNCE_MS)
                executeSearch(trimmed, saveHistory = false)
            }
        }
    }

    fun submitQuery(query: String = _uiState.value.query) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        suggestJob?.cancel()
        searchJob?.cancel()
        _uiState.update { it.copy(query = trimmed, suggestions = emptyList()) }
        searchJob = viewModelScope.launch {
            executeSearch(trimmed, saveHistory = true)
        }
    }

    private suspend fun executeSearch(trimmed: String, saveHistory: Boolean) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        if (saveHistory) repository.recordSearch(trimmed)
        repository.search(trimmed, page = 1)
            .onSuccess { res ->
                _uiState.update {
                    it.copy(
                        results = res.items.distinctBy { it.id },
                        isLoading = false,
                        hasSearched = true,
                        error = null
                    )
                }
            }
            .onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        hasSearched = true,
                        error = err.localizedMessage ?: "Search failed"
                    )
                }
            }
    }

    fun clearQuery() = onQueryChange("")

    fun removeRecent(query: String) {
        viewModelScope.launch { repository.deleteSearchQuery(query) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearSearchHistory() }
    }
}
