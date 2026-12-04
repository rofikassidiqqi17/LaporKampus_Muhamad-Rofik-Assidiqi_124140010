package com.laporkampus

import com.laporkampus.data.PenyimpananLaporan
import com.laporkampus.model.StatusLaporan
import com.laporkampus.nav.RuteAsisten
import com.laporkampus.nav.RuteBeranda
import com.laporkampus.nav.RuteDetail
import com.laporkampus.nav.RuteForm
import com.laporkampus.nav.RuteProfil
import com.laporkampus.nav.TAB
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class Pertemuan5Test {
    @Test
    fun cekPenyimpananLaporanUbahStatus() {
        PenyimpananLaporan.resetContoh()
        PenyimpananLaporan.ubahStatus(2, StatusLaporan.Selesai("Freon diisi ulang"))

        val laporan2 = PenyimpananLaporan.daftar.value.first { it.id == 2 }
        assertIs<StatusLaporan.Selesai>(laporan2.status)
        assertEquals("Freon diisi ulang", (laporan2.status as StatusLaporan.Selesai).catatan)

        PenyimpananLaporan.resetContoh()
        val laporan2Reset = PenyimpananLaporan.daftar.value.first { it.id == 2 }
        assertIs<StatusLaporan.Diproses>(laporan2Reset.status)
    }

    @Test
    fun cekLimaRuteDanTigaTab() {
        val detail = RuteDetail(7)
        assertEquals(7, detail.id)
        assertEquals(RuteBeranda, RuteBeranda)
        assertEquals(RuteForm, RuteForm)
        assertEquals(RuteAsisten, RuteAsisten)
        assertEquals(RuteProfil, RuteProfil)
        assertEquals(listOf("Beranda", "Asisten", "Profil"), TAB.map { it.label })
    }
}
