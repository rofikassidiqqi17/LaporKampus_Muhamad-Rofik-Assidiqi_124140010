package com.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laporkampus.model.Laporan

/** Layar daftar sederhana menggunakan Column dengan susunan vertikal yang dapat diatur. */
@Composable
fun LayarDaftar(
    semua: List<Laporan>,
    susunanVertikal: Arrangement.Vertical = Arrangement.spacedBy(12.dp),
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = susunanVertikal,
    ) {
        Text("LaporKampus", fontSize = 28.sp)
        Text("${semua.size} laporan aktif", color = Color.Gray)
        semua.take(3).forEach { KartuLaporan(it) }
    }
}
