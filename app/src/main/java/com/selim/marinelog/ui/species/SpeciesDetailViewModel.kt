package com.selim.marinelog.ui.species

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.selim.marinelog.data.repository.ApiResult
import com.selim.marinelog.data.repository.SpeciesRepository
import com.selim.marinelog.model.SpeciesDetail
import com.selim.marinelog.ui.navigation.SpeciesDetailRoute
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    data object Loading : DetailUiState

    data class Success(
        val detail: SpeciesDetail
    ) : DetailUiState

    data class Error(
        val failure: ApiResult.Failure
    ) : DetailUiState
}

class SpeciesDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: SpeciesRepository,
) : ViewModel() {

    private val aphiaId =
        savedStateHandle.toRoute<SpeciesDetailRoute>().aphiaId

    private val _uiState =
        MutableStateFlow<DetailUiState>(DetailUiState.Loading)

    val uiState: StateFlow<DetailUiState> =
        _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun retry() = load()

    private fun load() {
        loadJob?.cancel()

        _uiState.value = DetailUiState.Loading

        loadJob = viewModelScope.launch {
            _uiState.value = when (
                val result = repository.getSpeciesDetail(aphiaId)
            ) {
                is ApiResult.Success ->
                    DetailUiState.Success(result.value)

                is ApiResult.Failure ->
                    DetailUiState.Error(result)
            }
        }
    }
}