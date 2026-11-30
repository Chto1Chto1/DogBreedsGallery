package com.example.dogbreedsgallery.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dogbreedsgallery.AppDependencies
import com.example.dogbreedsgallery.data.BreedRepository
import com.example.dogbreedsgallery.data.local.BreedEntity
import com.example.dogbreedsgallery.ui.state.UiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val repository: BreedRepository
) : ViewModel() {

    val uiState: StateFlow<UiState<List<BreedEntity>>> = repository.favoriteBreeds
        .map { favorites ->
            if (favorites.isEmpty()) UiState.Empty else UiState.Success(favorites)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading
        )

    fun removeFromFavorites(breedId: Int) {
        viewModelScope.launch {
            repository.setFavorite(breedId, false)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                FavoritesViewModel(AppDependencies.breedRepository)
            }
        }
    }
}