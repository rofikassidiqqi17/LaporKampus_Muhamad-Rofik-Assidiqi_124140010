package com.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Form laporan dengan state hoisted di pemanggil memakai rememberSaveable agar tahan rotasi layar. */
@Composable
fun FormLaporan(modifier: Modifier = Modifier) {
    var judul by rememberSaveable { mutableStateOf("") }
    var lokasi by rememberSaveable { mutableStateOf("") }
    var deskripsi by rememberSaveable { mutableStateOf("") }

    val galatJudul = if (judul.isNotEmpty() && judul.trim().length < 3) "Minimal 3 huruf" else null

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        KolomTeks(
            label = "Judul",
            value = judul,
            onValueChange = { judul = it.take(40) },
            pesanGalat = galatJudul,
        )
        KolomTeks(
            label = "Lokasi",
            value = lokasi,
            onValueChange = { lokasi = it },
        )
        KolomTeks(
            label = "Deskripsi",
            value = deskripsi,
            onValueChange = { deskripsi = it },
        )
        Text("${judul.length} dari 40 karakter")
        Text("Pratinjau: $judul di $lokasi")
        OutlinedButton(
            onClick = {
                judul = ""
                lokasi = ""
                deskripsi = ""
            },
        ) {
            Text("Kosongkan")
        }
    }
}
