package com.example.mediapicker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.mediapicker.model.MediaItem
import com.example.mediapicker.model.MediaType
import com.example.mediapicker.repository.MediaRepository
import kotlinx.coroutines.launch

sealed class MediaUiState {
    object Idle : MediaUiState()
    object Loading : MediaUiState()
    data class Success(val items: List<MediaItem>) : MediaUiState()
    data class Error(val message: String) : MediaUiState()
}

class MediaPickerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MediaRepository(application)

    private val _uiState = MutableLiveData<MediaUiState>(MediaUiState.Idle)
    val uiState: LiveData<MediaUiState> = _uiState

    private val _selectedItems = MutableLiveData<List<MediaItem>>(emptyList())
    val selectedItems: LiveData<List<MediaItem>> = _selectedItems

    private val _currentTab = MutableLiveData<MediaType>(MediaType.IMAGE)
    val currentTab: LiveData<MediaType> = _currentTab

    // Full lists cached after first load
    private var allImages: List<MediaItem> = emptyList()
    private var allVideos: List<MediaItem> = emptyList()

    fun loadImages() {
        if (allImages.isNotEmpty()) {
            _uiState.value = MediaUiState.Success(allImages)
            return
        }
        _currentTab.value = MediaType.IMAGE
        _uiState.value = MediaUiState.Loading
        viewModelScope.launch {
            runCatching { repository.fetchImages() }
                .onSuccess { items ->
                    allImages = items
                    _uiState.value = MediaUiState.Success(items)
                }
                .onFailure { _uiState.value = MediaUiState.Error(it.message ?: "Unknown error") }
        }
    }

    fun loadVideos() {
        if (allVideos.isNotEmpty()) {
            _uiState.value = MediaUiState.Success(allVideos)
            return
        }
        _currentTab.value = MediaType.VIDEO
        _uiState.value = MediaUiState.Loading
        viewModelScope.launch {
            runCatching { repository.fetchVideos() }
                .onSuccess { items ->
                    allVideos = items
                    _uiState.value = MediaUiState.Success(items)
                }
                .onFailure { _uiState.value = MediaUiState.Error(it.message ?: "Unknown error") }
        }
    }

    fun switchTab(type: MediaType) {
        if (_currentTab.value == type) return
        _currentTab.value = type
        if (type == MediaType.IMAGE) loadImages() else loadVideos()
    }

    fun toggleSelection(item: MediaItem) {
        val current = _selectedItems.value.orEmpty().toMutableList()
        if (current.any { it.id == item.id }) current.removeAll { it.id == item.id }
        else current.add(item)
        _selectedItems.value = current
    }

    fun isSelected(item: MediaItem) = _selectedItems.value.orEmpty().any { it.id == item.id }

    fun clearSelection() { _selectedItems.value = emptyList() }
}
