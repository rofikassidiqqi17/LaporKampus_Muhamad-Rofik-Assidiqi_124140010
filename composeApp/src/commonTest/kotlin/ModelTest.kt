package com.laporkampus

import com.laporkampus.model.Laporan
import com.laporkampus.model.StatusLaporan
import com.laporkampus.model.adaFoto
import com.laporkampus.model.label
import com.laporkampus.model.ringkas
import com.laporkampus.model.warna
import com.laporkampus.ui.ulangi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ModelTest {
    @Test
    fun cekModelDanExtension() {
        val a = Laporan(7, "Proyektor mati", "GKU 1 R201", null)
        val b = a.copy(id = 8, fotoUrl = "https://kampus.ac.id/foto.jpg", status = StatusLaporan.Diproses("Pak Joko"))
        val c = a.copy(status = StatusLaporan.Ditolak("Laporan duplikat"))

        assertEquals("#7 Proyektor mati, GKU 1 R201", a.ringkas())
        assertFalse(a.adaFoto())
        assertTrue(b.adaFoto())
        assertEquals("Menunggu petugas", a.status.label())
        assertEquals("Ditangani Pak Joko", b.status.label())
        assertEquals("Ditolak: Laporan duplikat", c.status.label())
        assertEquals("merah", warna(c.status))
    }

    @Test
    fun cekUlangiLambda() {
        val hasil = mutableListOf<String>()
        ulangi(3) { hasil.add("Laporan ke-$it") }
        assertEquals(listOf("Laporan ke-1", "Laporan ke-2", "Laporan ke-3"), hasil)
    }
}
