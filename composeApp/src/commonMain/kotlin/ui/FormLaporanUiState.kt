package com.laporkampus.ui

/** Satu model state terpusat untuk layar form laporan beserta properti validasi turunan. */
data class FormLaporanUiState(
    val judul: String = "",
    val lokasi: String = "",
    val deskripsi: String = "",
    val prioritas: Int = 3,
    val sedangMengirim: Boolean = false,
    val pesan: String? = null,
) {
    val galatJudul: String?
        get() = if (judul.isNotEmpty() && judul.trim().length < 3) "Minimal 3 huruf" else null

    val bisaKirim: Boolean
        get() = !sedangMengirim &&
            judul.trim().length >= 3 &&
            lokasi.isNotBlank()
}
