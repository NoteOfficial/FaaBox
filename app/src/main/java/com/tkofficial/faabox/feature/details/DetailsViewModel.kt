package com.tkofficial.faabox.feature.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tkofficial.faabox.data.repository.FaaBoxRepository
import com.tkofficial.faabox.domain.model.MediaItem
import com.tkofficial.faabox.domain.model.StaffDetail
import com.tkofficial.faabox.domain.model.StreamVerification
import com.tkofficial.faabox.domain.model.TitleDetail
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailsUiState(
    val isLoading: Boolean = true,
    val detail: TitleDetail? = null,
    val related: List<MediaItem> = emptyList(),
    val selectedSeason: Int = 1,
    val selectedEpisode: Int = 1,
    val streamVerification: StreamVerification? = null,
    val isCheckingStream: Boolean = false,
    val error: String? = null,
    val activeStaffSheet: StaffDetail? = null,
    val isLoadingStaff: Boolean = false
)

class DetailsViewModel(
    private val titleId: String,
    private val repository: FaaBoxRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailsUiState())
    val uiState: StateFlow<DetailsUiState> = _uiState.asStateFlow()

    val isFavorite: StateFlow<Boolean> = repository.observeIsFavorite(titleId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        load()
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            coroutineScope {
                val detailDef = async { repository.getTitleDetail(titleId) }
                val relatedDef = async { repository.getRelated(titleId) }
                val detailRes = detailDef.await()
                val relatedList = relatedDef.await()

                detailRes.onSuccess { detail ->
                    val firstSeason = detail.seasons.firstOrNull()?.seasonNumber ?: 0
                    val firstEp = detail.seasons.firstOrNull()?.episodes?.firstOrNull() ?: 0
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            detail = detail,
                            related = relatedList,
                            selectedSeason = firstSeason,
                            selectedEpisode = firstEp,
                            error = null
                        )
                    }
                    verifyStream(firstSeason, firstEp)
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = err.localizedMessage ?: "Failed to load details"
                        )
                    }
                }
            }
        }
    }

    fun selectSeason(seasonNumber: Int) {
        val detail = _uiState.value.detail ?: return
        val ep = detail.seasons.firstOrNull { it.seasonNumber == seasonNumber }?.episodes?.firstOrNull() ?: 1
        _uiState.update { it.copy(selectedSeason = seasonNumber, selectedEpisode = ep) }
        verifyStream(seasonNumber, ep)
    }

    fun selectEpisode(episodeNumber: Int) {
        val season = _uiState.value.selectedSeason
        _uiState.update { it.copy(selectedEpisode = episodeNumber) }
        verifyStream(season, episodeNumber)
    }

    fun verifyStream(season: Int = _uiState.value.selectedSeason, episode: Int = _uiState.value.selectedEpisode) {
        _uiState.update { it.copy(isCheckingStream = true) }
        viewModelScope.launch {
            val result = repository.verifyStream(titleId, season, episode).getOrNull()
            _uiState.update {
                it.copy(
                    isCheckingStream = false,
                    streamVerification = result
                )
            }
        }
    }

    fun toggleFavorite() {
        val item = _uiState.value.detail?.media ?: return
        viewModelScope.launch {
            repository.toggleFavorite(item, isFavorite.value)
        }
    }

    fun openStaff(staffId: String) {
        _uiState.update { it.copy(isLoadingStaff = true, activeStaffSheet = null) }
        viewModelScope.launch {
            val staff = repository.getStaffDetail(staffId).getOrNull()
            _uiState.update { it.copy(isLoadingStaff = false, activeStaffSheet = staff) }
        }
    }

    fun closeStaffSheet() {
        _uiState.update { it.copy(activeStaffSheet = null, isLoadingStaff = false) }
    }
}
