package com.tkofficial.faabox.feature.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tkofficial.faabox.core.theme.ThemePreset
import com.tkofficial.faabox.data.local.database.DownloadTaskEntity
import com.tkofficial.faabox.data.local.database.WatchHistoryEntity
import com.tkofficial.faabox.data.local.preferences.UserPreferences
import com.tkofficial.faabox.data.local.preferences.UserPreferencesRepository
import com.tkofficial.faabox.data.repository.FaaBoxRepository
import com.tkofficial.faabox.domain.model.ApiHealth
import com.tkofficial.faabox.domain.model.MediaItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppStateViewModel(
    private val preferencesRepo: UserPreferencesRepository,
    private val repository: FaaBoxRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    val favorites: StateFlow<List<MediaItem>> = repository.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteCount: StateFlow<Int> = repository.observeFavoriteCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val watchHistory: StateFlow<List<WatchHistoryEntity>> = repository.observeWatchHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val historyCount: StateFlow<Int> = repository.observeHistoryCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val downloads: StateFlow<List<DownloadTaskEntity>> = repository.observeDownloads()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completedDownloadsCount: StateFlow<Int> = repository.observeCompletedDownloadsCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _apiHealth = MutableStateFlow<ApiHealth?>(null)
    val apiHealth: StateFlow<ApiHealth?> = _apiHealth.asStateFlow()

    private val _isCheckingHealth = MutableStateFlow(false)
    val isCheckingHealth: StateFlow<Boolean> = _isCheckingHealth.asStateFlow()

    private val _cacheSizeBytes = MutableStateFlow(0L)
    val cacheSizeBytes: StateFlow<Long> = _cacheSizeBytes.asStateFlow()

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    init {
        refreshHealth()
        refreshCacheSize()
    }

    fun markUnlocked() {
        _isUnlocked.value = true
    }

    fun refreshHealth() {
        viewModelScope.launch {
            _isCheckingHealth.value = true
            _apiHealth.value = repository.checkHealth()
            _isCheckingHealth.value = false
        }
    }

    fun refreshCacheSize() {
        viewModelScope.launch {
            _cacheSizeBytes.value = repository.estimateCacheBytes()
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            repository.clearAllCache()
            refreshCacheSize()
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch { preferencesRepo.setOnboardingCompleted(true) }
    }

    fun setDisplayName(name: String) {
        viewModelScope.launch { preferencesRepo.setDisplayName(name) }
    }

    fun saveAvatarFromPicker(uri: Uri) {
        viewModelScope.launch {
            val saved = repository.saveLocalAvatar(uri)
            if (saved != null) preferencesRepo.setAvatarUri(saved)
        }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch { preferencesRepo.setLanguage(code) }
    }

    fun setThemePreset(preset: ThemePreset) {
        viewModelScope.launch { preferencesRepo.setThemePreset(preset) }
    }

    fun setUseCustomAccent(enabled: Boolean) {
        viewModelScope.launch { preferencesRepo.setUseCustomAccent(enabled) }
    }

    fun setCustomAccentColor(argb: Long) {
        viewModelScope.launch { preferencesRepo.setCustomAccentColor(argb) }
    }

    fun setReducedEffects(reduced: Boolean) {
        viewModelScope.launch { preferencesRepo.setReducedEffects(reduced) }
    }

    fun setAnimFlag(key: String, value: Boolean) {
        viewModelScope.launch { preferencesRepo.setAnimFlag(key, value) }
    }

    fun setPreferredQuality(q: String) {
        viewModelScope.launch { preferencesRepo.setPreferredQuality(q) }
    }

    fun setAutoplayNext(enabled: Boolean) {
        viewModelScope.launch { preferencesRepo.setAutoplayNext(enabled) }
    }

    fun setSubtitlesEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepo.setSubtitlesEnabled(enabled) }
    }

    fun setWifiOnlyDownloads(enabled: Boolean) {
        viewModelScope.launch { preferencesRepo.setWifiOnlyDownloads(enabled) }
    }

    fun setMaxConcurrentDownloads(count: Int) {
        viewModelScope.launch { preferencesRepo.setMaxConcurrentDownloads(count) }
    }

    fun setPin(pin: String) {
        viewModelScope.launch {
            preferencesRepo.setPin(pin)
            _isUnlocked.value = true
        }
    }

    fun removePin() {
        viewModelScope.launch { preferencesRepo.clearPin() }
    }

    fun removeFavorite(id: String) {
        viewModelScope.launch { repository.removeFavorite(id) }
    }

    fun removeHistoryItem(id: String) {
        viewModelScope.launch { repository.removeHistoryItem(id) }
    }

    fun clearWatchHistory() {
        viewModelScope.launch { repository.clearWatchHistory() }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { repository.clearSearchHistory() }
    }
}
