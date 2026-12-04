package com.laporkampus

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.laporkampus.model.Laporan
import com.laporkampus.model.StatusLaporan
import com.laporkampus.ui.LayarUtama

val contoh = listOf(
    Laporan(1, "Proyektor mati", "GKU 1 R201", null),
    Laporan(2, "AC mati", "GKU 2 R305", null, StatusLaporan.Diproses("Pak Joko")),
    Laporan(3, "Keran bocor", "Perpustakaan", null, StatusLaporan.Selesai("Keran diganti")),
)

@Composable
fun App() = MaterialTheme {
    LayarUtama(contoh)
}
