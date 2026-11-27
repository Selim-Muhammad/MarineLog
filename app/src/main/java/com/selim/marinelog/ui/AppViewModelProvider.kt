package com.selim.marinelog.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.selim.marinelog.MarineLogApplication
import com.selim.marinelog.ui.dashboard.DashboardViewModel
import com.selim.marinelog.ui.journal.JournalViewModel
import com.selim.marinelog.ui.sighting.AddEditSightingViewModel
import com.selim.marinelog.ui.species.SpeciesDetailViewModel
import com.selim.marinelog.ui.species.SpeciesExplorerViewModel

object AppViewModelProvider {

    val Factory: ViewModelProvider.Factory = viewModelFactory {

        initializer {
            DashboardViewModel(
                repository = marineLogApplication()
                    .container.sightingRepository
            )
        }

        initializer {
            JournalViewModel(
                repository = marineLogApplication()
                    .container.sightingRepository
            )
        }

        initializer {
            AddEditSightingViewModel(
                savedStateHandle = createSavedStateHandle(),
                repository = marineLogApplication()
                    .container.sightingRepository,
                locationRepository = marineLogApplication()
                    .container.locationRepository,
            )
        }

        initializer {
            SpeciesExplorerViewModel(
                repository = marineLogApplication()
                    .container.speciesRepository,
            )
        }

        initializer {
            SpeciesDetailViewModel(
                savedStateHandle = createSavedStateHandle(),
                repository = marineLogApplication()
                    .container.speciesRepository,
            )
        }
    }
}

private fun CreationExtras.marineLogApplication(): MarineLogApplication =
    checkNotNull(
        this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
    ) as MarineLogApplication