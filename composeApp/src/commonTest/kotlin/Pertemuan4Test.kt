package com.laporkampus

import com.laporkampus.data.PenyimpananLaporan
import com.laporkampus.ui.FormLaporanUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class Pertemuan4Test {
    @Test
    fun cekUiStateValidasiDanBisaKirim() {
        val kosong = FormLaporanUiState()
        assertNull(kosong.galatJudul)
        assertFalse(kosong.bisaKirim)

        val judulPendek = FormLaporanUiState(judul = "AC", lokasi = "GKU 2 R305")
        assertEquals("Minimal 3 huruf", judulPendek.galatJudul)
        assertFalse(judulPendek.bisaKirim)

        val spasiSaja = FormLaporanUiState(judul = "  ", lokasi = "GKU 2 R305")
        assertEquals("Minimal 3 huruf", spasiSaja.galatJudul)
        assertFalse(spasiSaja.bisaKirim)

        val lokasiKosong = FormLaporanUiState(judul = "AC mati", lokasi = "   ")
        assertNull(lokasiKosong.galatJudul)
        assertFalse(lokasiKosong.bisaKirim)

        val valid = FormLaporanUiState(judul = "AC mati", lokasi = "GKU 2 R305")
        assertNull(valid.galatJudul)
        assertTrue(valid.bisaKirim)

        val sedangMengirim = valid.copy(sedangMengirim = true)
        assertFalse(sedangMengirim.bisaKirim)
    }

    @Test
    fun cekPenyimpananLaporanTambahDanReset() {
        PenyimpananLaporan.resetContoh()
        assertEquals(3, PenyimpananLaporan.daftar.value.size)

        PenyimpananLaporan.tambah("AC mati total", "GKU 2 R305")
        val daftarTerbaru = PenyimpananLaporan.daftar.value
        assertEquals(4, daftarTerbaru.size)
        assertEquals(4, daftarTerbaru.last().id)
        assertEquals("AC mati total", daftarTerbaru.last().judul)
        assertEquals("GKU 2 R305", daftarTerbaru.last().lokasi)

        PenyimpananLaporan.resetContoh()
        assertEquals(3, PenyimpananLaporan.daftar.value.size)
    }

    @Test
    fun cekStateFlowDistinctUntilChangedDanUrutanBerbeda() = runBlocking {
        // Urutan asli dari materi: "", "AC", "AC" (diabaikan), "AC mati"
        val hasilAsli = mutableListOf<String>()
        val stateAsli = MutableStateFlow("")
        val job1 = launch { stateAsli.collect { hasilAsli.add("UI menggambar: '$it'") } }
        delay(50); stateAsli.value = "AC"
        delay(50); stateAsli.value = "AC"
        delay(50); stateAsli.value = "AC mati"
        delay(50); job1.cancel()
        println("STATEFLOW_ASLI=$hasilAsli")
        assertEquals(
            listOf(
                "UI menggambar: ''",
                "UI menggambar: 'AC'",
                "UI menggambar: 'AC mati'",
            ),
            hasilAsli,
        )

        // Urutan diubah: "", "AC", "AC mati", "AC", "AC" (duplikat di akhir tetap diabaikan, "AC" setelah "AC mati" tercetak)
        val hasilDiubah = mutableListOf<String>()
        val stateDiubah = MutableStateFlow("")
        val job2 = launch { stateDiubah.collect { hasilDiubah.add("UI menggambar: '$it'") } }
        delay(50); stateDiubah.value = "AC"
        delay(50); stateDiubah.value = "AC mati"
        delay(50); stateDiubah.value = "AC"
        delay(50); stateDiubah.value = "AC"
        delay(50); job2.cancel()
        println("STATEFLOW_DIUBAH=$hasilDiubah")
        assertEquals(
            listOf(
                "UI menggambar: ''",
                "UI menggambar: 'AC'",
                "UI menggambar: 'AC mati'",
                "UI menggambar: 'AC'",
            ),
            hasilDiubah,
        )
    }
}
