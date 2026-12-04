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
import kotlinx.coroutines.launch

/** ViewModel layar daftar yang memuat laporan dari Sumber dan memetakan error ke DaftarUiState. */
class DaftarViewModel(
    private val sumber: Sumber<Laporan> = SumberLaporanPalsu(),
) : ViewModel() {
    private val _uiState = MutableStateFlow<DaftarUiState>(DaftarUiState.Memuat)
    val uiState = _uiState.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            _uiState.value = DaftarUiState.Memuat
            _uiState.value = try {
                val hasil = sumber.semua()
                if (hasil.isEmpty()) DaftarUiState.Kosong
                else DaftarUiState.Berhasil(hasil)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DaftarUiState.Gagal(pesanUntuk(e))
            }
        }
    }
}
