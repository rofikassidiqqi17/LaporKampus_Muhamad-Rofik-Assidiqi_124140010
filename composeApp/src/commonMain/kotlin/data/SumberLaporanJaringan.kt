package com.laporkampus.data

import com.laporkampus.model.Laporan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** Implementasi Sumber<Laporan> yang mengambil dan mengirim data melalui LaporanApi. */
class SumberLaporanJaringan(private val api: LaporanApi) : Sumber<Laporan> {
    override suspend fun semua(): List<Laporan> = api.semua().map { it.keLaporan() }

    override suspend fun ambil(id: Int): Laporan = api.ambil(id).keLaporan()

    override fun pantau(id: Int): Flow<Laporan> = flow { emit(ambil(id)) }

    override suspend fun kirim(baru: Laporan): Laporan =
        api.kirim(LaporanBaruDto(baru.judul, baru.lokasi)).keLaporan()
}

/** Membuat SumberLaporanJaringan dengan satu HttpClient standar aplikasi. */
fun buatSumberJaringan(): Sumber<Laporan> =
    SumberLaporanJaringan(LaporanApi(buatClient()))
