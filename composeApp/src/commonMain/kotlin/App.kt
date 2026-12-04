package com.laporkampus

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.laporkampus.data.Sumber
import com.laporkampus.data.SumberLaporanPalsu
import com.laporkampus.model.Laporan
import com.laporkampus.model.StatusLaporan
import com.laporkampus.nav.RuteAsisten
import com.laporkampus.nav.RuteBeranda
import com.laporkampus.nav.RuteDetail
import com.laporkampus.nav.RuteForm
import com.laporkampus.nav.RuteProfil
import com.laporkampus.nav.TAB
import com.laporkampus.nav.pindahTab
import com.laporkampus.ui.DaftarScreen
import com.laporkampus.ui.DaftarViewModel
import com.laporkampus.ui.DetailViewModel
import com.laporkampus.ui.FormLaporanScreen
import com.laporkampus.ui.FormLaporanViewModel
import com.laporkampus.ui.LayarAsisten
import com.laporkampus.ui.LayarDetail
import com.laporkampus.ui.LayarProfil

val contoh = listOf(
    Laporan(1, "Proyektor mati", "GKU 1 R201", null),
    Laporan(2, "AC mati", "GKU 2 R305", null, StatusLaporan.Diproses("Pak Joko")),
    Laporan(3, "Keran bocor", "Perpustakaan", null, StatusLaporan.Selesai("Keran diganti")),
)

/** Titik masuk utama aplikasi dengan NavHost bertipe dan NavigationBar tiga tab. */
@Composable
fun LaporKampusApp(
    nav: NavHostController = rememberNavController(),
    sumber: Sumber<Laporan> = SumberLaporanPalsu(),
    gunakanPindahTab: Boolean = true,
    pulihkanStateTab: Boolean = true,
) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                val entry by nav.currentBackStackEntryAsState()
                TAB.forEach { tab ->
                    NavigationBarItem(
                        selected = entry?.destination?.hasRoute(tab.rute::class) == true,
                        onClick = {
                            if (gunakanPindahTab) pindahTab(nav, tab.rute, pulihkanState = pulihkanStateTab)
                            else nav.navigate(tab.rute)
                        },
                        icon = { Icon(tab.ikon, contentDescription = null) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = RuteBeranda,
            modifier = Modifier.padding(padding),
        ) {
            composable<RuteBeranda> { entry ->
                val vm = viewModel { DaftarViewModel(sumber) }
                val perluMuat by entry.savedStateHandle.getStateFlow("perlu_muat", false).collectAsState()
                LaunchedEffect(perluMuat) {
                    if (perluMuat) {
                        vm.muat()
                        entry.savedStateHandle["perlu_muat"] = false
                    }
                }
                DaftarScreen(
                    vm = vm,
                    bukaDetail = { id -> nav.navigate(RuteDetail(id)) },
                    bukaForm = { nav.navigate(RuteForm) },
                )
            }
            composable<RuteDetail> { entry ->
                val id = entry.toRoute<RuteDetail>().id
                val vm = viewModel { DetailViewModel(id) }
                val state by vm.uiState.collectAsState()
                LayarDetail(
                    state = state,
                    kembali = { nav.popBackStack() },
                    onUbahStatus = { statusBaru ->
                        vm.ubahStatus(statusBaru)
                        nav.previousBackStackEntry?.savedStateHandle?.set("perlu_muat", true)
                    },
                )
            }
            composable<RuteForm> {
                val vm = viewModel { FormLaporanViewModel(sumber) }
                FormLaporanScreen(
                    selesai = {
                        nav.previousBackStackEntry?.savedStateHandle?.set("perlu_muat", true)
                        nav.popBackStack()
                    },
                    vm = vm,
                )
            }
            composable<RuteAsisten> {
                LayarAsisten()
            }
            composable<RuteProfil> {
                LayarProfil()
            }
        }
    }
}

@Composable
fun App() = MaterialTheme {
    LaporKampusApp()
}
