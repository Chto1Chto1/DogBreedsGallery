package com.example.dogbreedsgallery.ui.list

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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BreedListViewModel(
    private val repository: BreedRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<UiState<List<BreedEntity>>> = combine(
        repository.breeds,
        _searchQuery,
        _isRefreshing,
        _errorMessage
    ) { breeds, query, isRefreshing, errorMessage ->
        val filtered = if (query.isBlank()) {
            breeds
        } else {
            breeds.filter { it.name.contains(query.trim(), ignoreCase = true) }
        }
        when {
            filtered.isNotEmpty() -> UiState.Success(filtered)
            breeds.isNotEmpty() -> UiState.Empty
            isRefreshing -> UiState.Loading
            errorMessage != null -> UiState.Error(errorMessage)
            else -> UiState.Empty
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState.Loading
    )

    init {
        refresh()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _errorMessage.value = null
            val result = repository.refreshBreeds()
            if (result.isFailure) {
                if (repository.hasCachedBreeds()) {
                    _events.emit("Нет подключения к интернету. Показаны сохранённые данные")
                } else {
                    _errorMessage.value =
                        "Не удалось загрузить породы. Проверьте подключение к интернету."
                }
            }
            _isRefreshing.value = false
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                BreedListViewModel(AppDependencies.breedRepository)
            }
        }
    }
}