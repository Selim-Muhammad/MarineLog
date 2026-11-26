package com.selim.marinelog.ui.species

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.selim.marinelog.data.repository.ApiResult
import com.selim.marinelog.data.repository.SpeciesRepository
import com.selim.marinelog.model.SpeciesGroup
import com.selim.marinelog.model.SpeciesSummary
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ExplorerContent {
    data object Idle : ExplorerContent
    data object Loading : ExplorerContent

    data class Results(
        val query: String,
        val all: List<SpeciesSummary>
    ) : ExplorerContent

    data class Empty(
        val query: String
    ) : ExplorerContent

    data class Error(
        val failure: ApiResult.Failure
    ) : ExplorerContent
}

data class ExplorerUiState(
    val content: ExplorerContent = ExplorerContent.Idle,
    val selectedGroup: SpeciesGroup? = null,
) {
    private val allResults: List<SpeciesSummary>
        get() = (content as? ExplorerContent.Results)
            ?.all.orEmpty()

    val availableGroups: List<SpeciesGroup>
        get() = allResults.map { it.group }
            .distinct()
            .sortedBy { it.ordinal }

    val visibleResults: List<SpeciesSummary>
        get() = allResults.filter {
            selectedGroup == null || it.group == selectedGroup
        }

    val totalResults: Int
        get() = allResults.size
}

class SpeciesExplorerViewModel(
    private val repository: SpeciesRepository,
) : ViewModel() {

    var query by mutableStateOf("")
        private set

    private val _uiState = MutableStateFlow(ExplorerUiState())

    val uiState: StateFlow<ExplorerUiState> =
        _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var lastQuery: String? = null

    fun onQueryChange(value: String) {
        query = value.take(MAX_QUERY_LENGTH)
    }

    fun search() {
        val trimmed = query.trim()

        if (trimmed.isEmpty()) return

        runSearch(trimmed)
    }

    fun retry() {
        lastQuery?.let(::runSearch)
    }

    fun onGroupSelected(group: SpeciesGroup?) {
        _uiState.update {
            it.copy(selectedGroup = group)
        }
    }

    private fun runSearch(searchQuery: String) {
        lastQuery = searchQuery
        searchJob?.cancel()

        _uiState.update {
            it.copy(
                content = ExplorerContent.Loading,
                selectedGroup = null
            )
        }

        searchJob = viewModelScope.launch {
            val content = when (
                val result = repository.searchByCommonName(searchQuery)
            ) {
                is ApiResult.Success ->
                    if (result.value.isEmpty()) {
                        ExplorerContent.Empty(searchQuery)
                    } else {
                        ExplorerContent.Results(
                            searchQuery,
                            result.value
                        )
                    }

                is ApiResult.Failure ->
                    ExplorerContent.Error(result)
            }

            _uiState.update {
                it.copy(content = content)
            }
        }
    }

    private companion object {
        const val MAX_QUERY_LENGTH = 50
    }
}