package com.laporkampus.data

import com.laporkampus.model.Laporan
import com.laporkampus.model.StatusLaporan
import kotlinx.serialization.Serializable

/** Representasi JSON laporan dari server untuk deserialisasi aman di layer jaringan. */
@Serializable
data class LaporanDto(
    val id: Int,
    val judul: String,
    val lokasi: String,
    val status: String,
    val petugas: String? = null,
    val catatan: String? = null,
)

/** Payload JSON saat mengirim laporan baru ke server (tanpa id dan status). */
@Serializable
data class LaporanBaruDto(val judul: String, val lokasi: String)

/** Mengonversi DTO server ke model domain Laporan dengan fallback aman untuk status baru. */
fun LaporanDto.keLaporan() = Laporan(
    id = id,
    judul = judul,
    lokasi = lokasi,
    fotoUrl = null,
    status = when (status) {
        "Diproses" -> StatusLaporan.Diproses(petugas.orEmpty())
        "Selesai" -> StatusLaporan.Selesai(catatan.orEmpty())
        else -> StatusLaporan.Baru
    },
)
