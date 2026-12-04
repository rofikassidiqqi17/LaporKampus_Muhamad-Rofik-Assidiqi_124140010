package com.laporkampus.data

import com.laporkampus.model.Laporan
import com.laporkampus.model.ringkas
import kotlinx.coroutines.CancellationException

val sumber: Sumber<Laporan> = SumberLaporanPalsu()

suspend fun muatAman(id: Int): String =
    try {
        require(id > 0) { "id harus positif" }
        sumber.ambil(id).ringkas()
    } catch (e: CancellationException) {
        throw e // pembatalan jangan ditelan
    } catch (e: Exception) {
        "Gagal memuat laporan #$id"
    }
