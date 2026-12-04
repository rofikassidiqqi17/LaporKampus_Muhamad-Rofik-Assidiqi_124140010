package com.laporkampus.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp

/** Menampilkan sapaan kepada pelapor dengan nama opsional yang default-nya "Rofik". */
@Composable
fun SapaanPelapor(nama: String = "Rofik") {
    Text(
        text = "Halo, $nama",
        fontSize = 24.sp,
    )
}
