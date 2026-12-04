package com.laporkampus.data

import com.laporkampus.contoh
import com.laporkampus.model.Laporan
import com.laporkampus.model.StatusLaporan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Penyimpanan laporan in-memory berbasis StateFlow yang dibaca form dan layar daftar. */
object PenyimpananLaporan {
    private val _daftar = MutableStateFlow(contoh)
    val daftar: StateFlow<List<Laporan>> = _daftar.asStateFlow()

    fun tambah(judul: String, lokasi: String) = _daftar.update { lama ->
        val idBaru = (lama.maxOfOrNull { it.id } ?: 0) + 1
        lama + Laporan(idBaru, judul, lokasi, null)
    }

    /** Memperbarui status laporan berdasarkan id agar perubahan langsung teramati di UI. */
    fun ubahStatus(id: Int, statusBaru: StatusLaporan) = _daftar.update { lama ->
        lama.map { item -> if (item.id == id) item.copy(status = statusBaru) else item }
    }

    /** Mengembalikan isi daftar ke data contoh awal (untuk kebutuhan pengujian). */
    fun resetContoh() {
        _daftar.value = contoh
    }
}
