package com.selim.marinelog.ui.journal

import android.database.sqlite.SQLiteException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.selim.marinelog.data.repository.SightingRepository
import com.selim.marinelog.model.Sighting
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate

enum class JournalFilter {
    ALL,
    THIS_MONTH,
    WITH_LOCATION
}

data class JournalUiState(
    val filter: JournalFilter = JournalFilter.ALL,
    val sightings: List<Sighting> = emptyList(),
    val isLoading: Boolean = true,
    val pendingDelete: Sighting? = null,
)

sealed interface JournalEvent {
    data class Deleted(val sighting: Sighting) : JournalEvent
    data object DeleteFailed : JournalEvent
    data object RestoreFailed : JournalEvent
}

class JournalViewModel(
    private val repository: SightingRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {

    var query by mutableStateOf("")
        private set

    private val filter = MutableStateFlow(JournalFilter.ALL)
    private val pendingDelete = MutableStateFlow<Sighting?>(null)

    private val _events =
        Channel<JournalEvent>(Channel.BUFFERED)

    val events: Flow<JournalEvent> =
        _events.receiveAsFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val sightings: Flow<List<Sighting>> =
        combine(
            snapshotFlow { query.trim() },
            filter
        ) { q, f -> q to f }
            .distinctUntilChanged()
            .flatMapLatest { (q, f) ->
                repository.observeSightings(
                    query = q,
                    fromMillis = startMillisFor(f),
                    withLocationOnly =
                        f == JournalFilter.WITH_LOCATION,
                )
            }

    val uiState: StateFlow<JournalUiState> =
        combine(
            filter,
            sightings,
            pendingDelete
        ) { f, list, pending ->
            JournalUiState(
                filter = f,
                sightings = list,
                isLoading = false,
                pendingDelete = pending
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = JournalUiState(),
        )

    fun onQueryChange(value: String) {
        query = value
    }

    fun onFilterSelected(value: JournalFilter) {
        filter.value = value
    }

    fun onDeleteRequested(sighting: Sighting) {
        pendingDelete.value = sighting
    }

    fun onDeleteDismissed() {
        pendingDelete.value = null
    }

    fun onDeleteConfirmed() {
        val sighting = pendingDelete.value ?: return
        pendingDelete.value = null

        viewModelScope.launch {
            try {
                if (repository.deleteSighting(sighting)) {
                    _events.send(
                        JournalEvent.Deleted(sighting)
                    )
                } else {
                    _events.send(JournalEvent.DeleteFailed)
                }
            } catch (e: SQLiteException) {
                _events.send(JournalEvent.DeleteFailed)
            }
        }
    }

    fun onUndoDelete(sighting: Sighting) {
        viewModelScope.launch {
            try {
                repository.restoreSighting(sighting)
            } catch (e: SQLiteException) {
                _events.send(JournalEvent.RestoreFailed)
            }
        }
    }

    private fun startMillisFor(
        filter: JournalFilter
    ): Long = when (filter) {

        JournalFilter.THIS_MONTH ->
            LocalDate.now(clock)
                .withDayOfMonth(1)
                .atStartOfDay(clock.zone)
                .toInstant()
                .toEpochMilli()

        JournalFilter.ALL,
        JournalFilter.WITH_LOCATION -> Long.MIN_VALUE
    }
}