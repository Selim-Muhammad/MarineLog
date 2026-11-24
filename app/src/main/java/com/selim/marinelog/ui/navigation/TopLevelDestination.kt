package com.selim.marinelog.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.selim.marinelog.R

enum class TopLevelDestination(
    val route: Any,
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val iconRes: Int,
) {
    DASHBOARD(
        DashboardRoute,
        R.string.nav_home,
        R.drawable.ic_home
    ),
    JOURNAL(
        JournalRoute,
        R.string.nav_journal,
        R.drawable.ic_journal
    ),
    EXPLORE(
        ExplorerRoute,
        R.string.nav_explore,
        R.drawable.ic_explore
    ),
    SETTINGS(
        SettingsRoute,
        R.string.nav_settings,
        R.drawable.ic_settings
    ),
}