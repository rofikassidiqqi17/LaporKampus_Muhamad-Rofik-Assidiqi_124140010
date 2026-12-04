package com.laporkampus.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laporkampus.model.Laporan
import com.laporkampus.model.StatusLaporan

/** Layar utama LaporKampus yang menampilkan laporan belum selesai dengan urutan terbaru di atas. */
@Composable
fun LayarUtama(
    semua: List<Laporan>,
    namaPelapor: String = "Rofik",
    onPilih: (Laporan) -> Unit = {},
    onBuatLaporan: () -> Unit = {},
) {
    val belumSelesaiTerbaru = semua
        .filter { it.status !is StatusLaporan.Selesai }
        .sortedByDescending { it.id }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onBuatLaporan) {
                Icon(Icons.Default.Add, contentDescription = "Buat laporan")
            }
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
                Text("LaporKampus", fontSize = 28.sp)
                SapaanPelapor(nama = namaPelapor)
            }
            DaftarLaporan(belumSelesaiTerbaru, onPilih = onPilih)
        }
    }
}
