package com.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Layar daftar yang menampilkan indikator muat, kosong, daftar laporan, atau pesan gagal. */
@Composable
fun DaftarScreen(vm: DaftarViewModel, bukaDetail: (Int) -> Unit, bukaForm: () -> Unit) {
    val state by vm.uiState.collectAsState()
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (val s = state) {
            DaftarUiState.Memuat -> CircularProgressIndicator()
            DaftarUiState.Kosong -> PesanKosong(bukaForm)
            is DaftarUiState.Berhasil -> LayarDaftar(s.laporan, bukaDetail, bukaForm)
            is DaftarUiState.Gagal -> PesanGagal(s.pesan, vm::muat)
        }
    }
}

/** Tampilan ketika daftar laporan masih kosong. */
@Composable
fun PesanKosong(bukaForm: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Belum ada laporan.")
        Button(onClick = bukaForm) { Text("+ Lapor") }
    }
}

/** Tampilan kesalahan jaringan beserta tombol Coba lagi. */
@Composable
fun PesanGagal(pesan: String, onCobaLagi: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(pesan)
        Button(onClick = onCobaLagi) { Text("Coba lagi") }
    }
}
