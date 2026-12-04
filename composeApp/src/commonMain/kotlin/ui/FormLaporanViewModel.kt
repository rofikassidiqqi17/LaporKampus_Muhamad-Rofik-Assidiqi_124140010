package com.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.laporkampus.data.Sumber
import com.laporkampus.data.SumberLaporanPalsu
import com.laporkampus.data.pesanUntuk
import com.laporkampus.model.Laporan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** ViewModel yang mengelola state dan aksi pengiriman form laporan melalui Sumber. */
class FormLaporanViewModel(
    private val sumber: Sumber<Laporan> = SumberLaporanPalsu(),
) : ViewModel() {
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
            _uiState.update { it.copy(sedangMengirim = true, pesan = null) }
            try {
                sumber.kirim(
                    Laporan(
                        id = 0,
                        judul = _uiState.value.judul.trim(),
                        lokasi = _uiState.value.lokasi.trim(),
                        fotoUrl = null,
                    ),
                )
                _uiState.value = FormLaporanUiState(pesan = "Laporan terkirim")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMengirim = false, pesan = pesanUntuk(e)) }
            }
        }
    }
}
