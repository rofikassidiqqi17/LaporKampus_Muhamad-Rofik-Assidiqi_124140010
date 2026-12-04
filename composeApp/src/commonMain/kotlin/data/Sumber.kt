package com.laporkampus.data

import com.laporkampus.model.Laporan
import com.laporkampus.model.StatusLaporan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface Sumber<T> {
    suspend fun semua(): List<T>
    suspend fun ambil(id: Int): T
    fun pantau(id: Int): Flow<T>
    suspend fun kirim(baru: T): T
}

fun contohLaporan(id: Int) = Laporan(id, "Proyektor mati", "GKU 1 R201", null)

class SumberLaporanPalsu : Sumber<Laporan> {
    override suspend fun semua(): List<Laporan> = PenyimpananLaporan.daftar.value

    override suspend fun ambil(id: Int): Laporan {
        delay(1000)
        return contohLaporan(id)
    }

    override fun pantau(id: Int): Flow<Laporan> = flow {
        val awal = contohLaporan(id)
        emit(awal)
        delay(1500)
        emit(awal.copy(status = StatusLaporan.Diproses("Pak Joko")))
        delay(2000)
        emit(awal.copy(status = StatusLaporan.Selesai("Lampu proyektor diganti")))
    }

    override suspend fun kirim(baru: Laporan): Laporan {
        delay(800)
        PenyimpananLaporan.tambah(baru.judul, baru.lokasi)
        return PenyimpananLaporan.daftar.value.last()
    }
}
