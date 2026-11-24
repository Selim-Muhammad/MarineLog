package com.selim.marinelog.ui.navigation

import kotlinx.serialization.Serializable

const val NEW_SIGHTING_ID: Long = -1L

// Top-level destinations

@Serializable
data object DashboardRoute

@Serializable
data object JournalRoute

@Serializable
data object ExplorerRoute

@Serializable
data object SettingsRoute

// Child destinations

@Serializable
data class AddEditSightingRoute(
    val sightingId: Long = NEW_SIGHTING_ID,
    val speciesName: String? = null,
)

@Serializable
data class SpeciesDetailRoute(
    val aphiaId: Int,
)