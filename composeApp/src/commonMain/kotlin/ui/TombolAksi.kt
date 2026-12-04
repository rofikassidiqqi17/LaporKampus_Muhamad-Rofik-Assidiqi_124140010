package com.laporkampus.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.laporkampus.model.Laporan

/** Kumpulan tiga variasi tombol aksi utama, sekunder, dan ringan. */
@Composable
fun TombolAksi(
    onKirim: () -> Unit = {},
    onSimpanDraf: () -> Unit = {},
    onBatal: () -> Unit = {},
) {
    Column {
        Button(onClick = onKirim) { Text("Kirim laporan") }
        OutlinedButton(onClick = onSimpanDraf) { Text("Simpan draf") }
        TextButton(onClick = onBatal) { Text("Batal") }
    }
}

/** Contoh tampilan komponen judul laporan, tombol aksi, dan ikon prioritas tinggi. */
@Composable
fun ContohKomponen(laporan: Laporan) {
    Column {
        Text(
            text = laporan.judul,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        TombolAksi()
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = "Prioritas tinggi",
            tint = Color(0xFF8C1515),
        )
    }
}
