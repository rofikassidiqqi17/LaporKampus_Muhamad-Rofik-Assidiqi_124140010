package com.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.laporkampus.data.PenyimpananLaporan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** ViewModel yang mengelola state dan aksi pengiriman form laporan. */
class FormLaporanViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FormLaporanUiState())
    val uiState = _uiState.asStateFlow()

    fun ubahJudul(teks: String) =
        _uiState.update { it.copy(judul = teks.take(40), pesan = null) }

    fun ubahLokasi(teks: String) =
        _uiState.update { it.copy(lokasi = teks, pesan = null) }

    fun ubahDeskripsi(teks: String) =
        _uiState.update { it.copy(deskripsi = teks, pesan = null) }

    fun kirim() {
        if (!_uiState.value.bisaKirim) return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengirim = true) }
            delay(800) // Pertemuan 6: diganti panggilan server
            PenyimpananLaporan.tambah(
                judul = _uiState.value.judul.trim(),
                lokasi = _uiState.value.lokasi.trim(),
            )
            _uiState.value = FormLaporanUiState(pesan = "Laporan terkirim")
        }
    }
}
