package com.selim.marinelog.ui.dashboard

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.selim.marinelog.data.repository.SightingRepository
import com.selim.marinelog.model.Sighting
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.YearMonth

data class DashboardUiState(
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false,
    val totalSightings: Int = 0,
    val speciesCount: Int = 0,
    val thisMonthCount: Int = 0,
    val monthlyCounts: List<MonthlyCount> = emptyList(),
    val recentSightings: List<Sighting> = emptyList(),
)

class DashboardViewModel(
    private val repository: SightingRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {

    private val monthlyCounts: Flow<List<MonthlyCount>> = flow {
        val current = YearMonth.now(clock)
        val zone = clock.zone

        emitAll(
            repository.observeObservedAtBetween(
                fromMillis = DashboardStats.windowStartMillis(
                    current, CHART_MONTHS, zone
                ),
                untilMillis = DashboardStats.windowEndMillis(
                    current, zone
                ),
            ).map { times ->
                DashboardStats.monthlyCounts(
                    times, current, CHART_MONTHS, zone
                )
            }
        )
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.observeSightingCount(),
        repository.observeSpeciesCount(),
        monthlyCounts,
        repository.observeRecentSightings(RECENT_LIMIT),
    ) { total, species, months, recent ->
        DashboardUiState(
            isLoading = false,
            totalSightings = total,
            speciesCount = species,
            thisMonthCount = DashboardStats.currentMonthCount(months),
            monthlyCounts = months,
            recentSightings = recent,
        )
    }
        .catch { e ->
            if (e is SQLiteException) {
                emit(
                    DashboardUiState(
                        isLoading = false,
                        loadFailed = true
                    )
                )
            } else {
                throw e
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(
                STOP_TIMEOUT_MILLIS
            ),
            initialValue = DashboardUiState(),
        )

    companion object {
        const val CHART_MONTHS = 6
        const val RECENT_LIMIT = 3
        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}