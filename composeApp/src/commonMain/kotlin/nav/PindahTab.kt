package com.laporkampus.nav

import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

/** Berpindah antar-tab dengan menjaga back stack tetap dangkal serta menyimpan dan memulihkan state tab. */
fun pindahTab(
    nav: NavController,
    rute: Any,
    pulihkanState: Boolean = true,
) {
    nav.navigate(rute) {
        popUpTo(nav.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = pulihkanState
    }
}
