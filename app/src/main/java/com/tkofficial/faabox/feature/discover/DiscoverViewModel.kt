package com.tkofficial.faabox.feature.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tkofficial.faabox.data.repository.FaaBoxRepository
import com.tkofficial.faabox.domain.model.BrowseFilters
import com.tkofficial.faabox.domain.model.MediaItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DiscoverUiState(
    val filters: BrowseFilters = BrowseFilters(),
    val items: List<MediaItem> = emptyList(),
    val page: Int = 1,
    val total: Int = 0,
    val hasMore: Boolean = false,
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val error: String? = null
)

class DiscoverViewModel(private val repository: FaaBoxRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(DiscoverUiState())
    val uiState: StateFlow<DiscoverUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    init {
        fetchPage(page = 1, append = false)
    }

    fun setGenre(genre: String?) {
        _uiState.update { it.copy(filters = it.filters.copy(genre = genre)) }
        fetchPage(1, append = false)
    }

    fun setCountry(country: String?) {
        _uiState.update { it.copy(filters = it.filters.copy(country = country)) }
        fetchPage(1, append = false)
    }

    fun setYear(year: String?) {
        _uiState.update { it.copy(filters = it.filters.copy(year = year)) }
        fetchPage(1, append = false)
    }

    fun setSort(sort: String) {
        _uiState.update { it.copy(filters = it.filters.copy(sort = sort)) }
        fetchPage(1, append = false)
    }

    fun resetFilters() {
        _uiState.update { it.copy(filters = BrowseFilters()) }
        fetchPage(1, append = false)
    }

    fun loadNextPage() {
        val st = _uiState.value
        if (st.isLoading || st.isLoadingMore || !st.hasMore) return
        fetchPage(st.page + 1, append = true)
    }

    fun retry() {
        fetchPage(1, append = false)
    }

    private fun fetchPage(page: Int, append: Boolean) {
        fetchJob?.cancel()
        val filters = _uiState.value.filters
        _uiState.update {
            it.copy(
                isLoading = !append,
                isLoadingMore = append,
                error = null
            )
        }

        fetchJob = viewModelScope.launch {
            repository.browse(filters, page)
                .onSuccess { result ->
                    _uiState.update { prev ->
                        val merged = if (append) {
                            (prev.items + result.items).distinctBy { it.id }
                        } else {
                            result.items.distinctBy { it.id }
                        }
                        prev.copy(
                            items = merged,
                            page = result.pageInfo.page,
                            total = result.pageInfo.total,
                            hasMore = result.pageInfo.hasMore,
                            isLoading = false,
                            isLoadingMore = false,
                            error = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            error = err.localizedMessage ?: "Failed to browse catalog"
                        )
                    }
                }
        }
    }
}
