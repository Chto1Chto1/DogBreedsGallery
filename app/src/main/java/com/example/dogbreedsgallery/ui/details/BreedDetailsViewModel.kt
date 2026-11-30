package com.example.dogbreedsgallery.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dogbreedsgallery.AppDependencies
import com.example.dogbreedsgallery.data.BreedRepository
import com.example.dogbreedsgallery.data.local.BreedEntity
import com.example.dogbreedsgallery.ui.state.UiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BreedDetailsViewModel(
    private val breedId: Int,
    private val repository: BreedRepository
) : ViewModel() {

    val uiState: StateFlow<UiState<BreedEntity>> = repository.getBreed(breedId)
        .map { breed ->
            if (breed != null) UiState.Success(breed)
            else UiState.Error("Порода не найдена")
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading
        )

    private val _galleryImages = MutableStateFlow<List<String>>(emptyList())
    val galleryImages: StateFlow<List<String>> = _galleryImages.asStateFlow()

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    init {
        loadGallery()
    }

    private fun loadGallery() {
        viewModelScope.launch {
            repository.getBreedImages(breedId).onSuccess { urls ->
                _galleryImages.value = urls
            }
        }
    }

    fun toggleFavorite() {
        val breed = (uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val newValue = !breed.isFavorite
            repository.setFavorite(breed.id, newValue)
            _events.emit(
                if (newValue) "«${breed.name}» добавлена в избранное"
                else "«${breed.name}» удалена из избранного"
            )
        }
    }

    companion object {
        fun factory(breedId: Int) = viewModelFactory {
            initializer {
                BreedDetailsViewModel(breedId, AppDependencies.breedRepository)
            }
        }
    }
}