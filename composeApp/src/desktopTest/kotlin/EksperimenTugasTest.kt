package com.laporkampus

import com.laporkampus.data.SumberLaporanPalsu
import com.laporkampus.data.ambilLaporan
import com.laporkampus.data.ambilRiwayat
import com.laporkampus.data.muatAman
import com.laporkampus.data.muatDetail
import com.laporkampus.data.pantauStatus
import com.laporkampus.model.StatusLaporan
import com.laporkampus.model.label
import com.laporkampus.model.ringkas
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlin.system.measureTimeMillis
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EksperimenTugasTest {
    @Test
    fun bagian2Dan3Eksperimen() = runBlocking {
        // Bagian 2 #1: delay(1500) di ambilRiwayat, ukur bersamaan vs berurutan
        val waktuBersamaan = measureTimeMillis {
            val a = async { ambilLaporan(7) }
            val b = async { ambilRiwayat(7) }
            a.await()
            b.await()
        }
        val waktuBerurutan = measureTimeMillis {
            ambilLaporan(7)
            ambilRiwayat(7)
        }
        println("B2_1_BERSAMAAN=$waktuBersamaan ms")
        println("B2_1_BERURUTAN=$waktuBerurutan ms")
        assertTrue(waktuBersamaan < waktuBerurutan)

        // Bagian 2 #2: async { }.await() satu baris (kembali berurutan)
        val waktuSatuBaris = measureTimeMillis {
            val a = async { ambilLaporan(7) }.await()
            val b = async { ambilRiwayat(7) }.await()
            assertEquals("Proyektor mati", a.judul)
            assertEquals(2, b.size)
        }
        println("B2_2_SATU_BARIS=$waktuSatuBaris ms")
        assertTrue(waktuSatuBaris >= 2400)

        // Bagian 2 #3: muatDetail dengan withContext(Dispatchers.IO)
        val detail = muatDetail(7)
        assertEquals("Proyektor mati", detail.judul)

        // Bagian 3 #1: panggil aliran.collect {} dua kali berturut-turut
        val aliran = pantauStatus(7)
        val keluar1 = mutableListOf<String>()
        val keluar2 = mutableListOf<String>()
        val waktuCollectDuaKali = measureTimeMillis {
            aliran.collect { keluar1.add(it.label()) }
            aliran.collect { keluar2.add(it.label()) }
        }
        println("B3_1_COLLECT1=$keluar1")
        println("B3_1_COLLECT2=$keluar2")
        println("B3_1_TOTAL_WAKTU=$waktuCollectDuaKali ms")
        assertEquals(keluar1, keluar2)
        assertEquals(3, keluar1.size)

        // Bagian 3 #2: filter setelah map (sudah bertipe String)
        val notifikasi = mutableListOf<String>()
        pantauStatus(7)
            .map { it.label() }
            .filter { it != StatusLaporan.Baru.label() }
            .collect { notifikasi.add("Notifikasi: $it") }
        println("B3_2_NOTIFIKASI=$notifikasi")
        assertEquals(
            listOf("Notifikasi: Ditangani Pak Joko", "Notifikasi: Selesai: Lampu proyektor diganti"),
            notifikasi,
        )

        // Bagian 3 #3: SumberLaporanPalsu.pantau memancarkan 3 status via copy(status = ...)
        val daftarLaporan = SumberLaporanPalsu().pantau(7).toList()
        println("B3_3_STATUS=${daftarLaporan.map { "${it.ringkas()} -> ${it.status.label()}" }}")
        assertEquals(3, daftarLaporan.size)
        assertTrue(daftarLaporan[0].status is StatusLaporan.Baru)
        assertTrue(daftarLaporan[1].status is StatusLaporan.Diproses)
        assertTrue(daftarLaporan[2].status is StatusLaporan.Selesai)

        // MuatAman & catch Flow
        assertEquals("#7 Proyektor mati, GKU 1 R201", muatAman(7))
        assertEquals("Gagal memuat laporan #0", muatAman(0))
        val hasilCatch = pantauStatus(7)
            .onEach { if (it is StatusLaporan.Selesai) error("koneksi putus") }
            .map { it.label() }
            .catch { emit("Status tidak bisa dimuat") }
            .toList()
        assertEquals(
            listOf("Menunggu petugas", "Ditangani Pak Joko", "Status tidak bisa dimuat"),
            hasilCatch,
        )
    }
}
