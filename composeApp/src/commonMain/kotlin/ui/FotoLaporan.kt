package com.laporkampus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.laporkampus.model.Laporan

/** Placeholder foto laporan yang menampilkan status ketersediaan URL foto. */
@Composable
fun FotoAtauKosong(url: String?) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF1EDE1)),
        contentAlignment = Alignment.Center,
    ) {
        val teks = if (url == null) "Belum ada foto" else "Foto tersedia"
        Text(teks, color = Color.Gray)
    }
}

/** Menampilkan area foto laporan bertumpuk dengan badge status di pojok kanan atas. */
@Composable
fun FotoLaporan(
    laporan: Laporan,
    labelDiDepan: Boolean = true,
) {
    Box(
        modifier = Modifier.fillMaxWidth().height(160.dp),
        contentAlignment = Alignment.TopEnd,
    ) {
        if (labelDiDepan) {
            FotoAtauKosong(laporan.fotoUrl)
            LabelStatus(laporan.status)
        } else {
            LabelStatus(laporan.status)
            FotoAtauKosong(laporan.fotoUrl)
        }
    }
}
