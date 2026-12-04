package com.laporkampus.ui

import com.laporkampus.model.Laporan

/** Empat kemungkinan keadaan layar daftar laporan: memuat, kosong, berhasil, atau gagal. */
sealed interface DaftarUiState {
    data object Memuat : DaftarUiState
    data object Kosong : DaftarUiState
    data class Berhasil(val laporan: List<Laporan>) : DaftarUiState
    data class Gagal(val pesan: String) : DaftarUiState
}
