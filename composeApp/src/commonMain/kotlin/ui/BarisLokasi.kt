package com.laporkampus.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/** Menampilkan baris ikon tempat, lokasi, dan waktu laporan dengan pembagian bobot opsional. */
@Composable
fun BarisLokasi(
    lokasi: String,
    waktu: String,
    bobotWaktu: Float? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Default.Place, contentDescription = null)
        Text(
            text = lokasi,
            modifier = Modifier.weight(if (bobotWaktu != null) 2f else 1f),
        )
        Text(
            text = waktu,
            color = Color.Gray,
            modifier = if (bobotWaktu != null) Modifier.weight(bobotWaktu) else Modifier,
        )
    }
}
