package com.laporkampus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.laporkampus.model.Laporan
import com.laporkampus.ui.BarisLokasi
import com.laporkampus.ui.ContohModifier
import com.laporkampus.ui.DaftarLaporan
import com.laporkampus.ui.FotoLaporan
import com.laporkampus.ui.KartuLaporan
import com.laporkampus.ui.LayarDaftar
import com.laporkampus.ui.LayarUtama
import com.laporkampus.ui.SapaanPelapor
import com.laporkampus.ui.TombolAksi
import org.jetbrains.skia.EncodedImageFormat
import java.io.File
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private data class TeksBounds(
    val teks: String,
    val bounds: Rect,
)

class Pertemuan3UiTest {
    private val screenshotsDir: File by lazy {
        val cwd = File(System.getProperty("user.dir"))
        val rootDir = if (cwd.name == "composeApp") cwd.parentFile else cwd
        File(rootDir, "docs/screenshots").apply { mkdirs() }
    }

    private fun renderDanKumpulkan(
        namaFile: String? = null,
        widthPx: Int = 824,
        heightPx: Int = 1600,
        content: @Composable () -> Unit,
    ): List<TeksBounds> {
        val scene = ImageComposeScene(
            width = widthPx,
            height = heightPx,
            density = Density(2f),
        ) {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White,
                ) {
                    content()
                }
            }
        }
        try {
            val image = scene.render()
            if (namaFile != null) {
                val pngBytes = image.encodeToData(EncodedImageFormat.PNG)?.bytes
                    ?: error("Gagal encode PNG untuk $namaFile")
                File(screenshotsDir, namaFile).writeBytes(pngBytes)
            }
            val hasil = mutableListOf<TeksBounds>()
            fun telusuri(node: SemanticsNode) {
                val teksList = node.config.getOrNull(SemanticsProperties.Text)
                if (!teksList.isNullOrEmpty()) {
                    val gabung = teksList.joinToString("") { it.text }
                    hasil.add(TeksBounds(gabung, node.boundsInRoot))
                }
                node.children.forEach(::telusuri)
            }
            scene.semanticsOwners.forEach { owner ->
                telusuri(owner.unmergedRootSemanticsNode)
            }
            return hasil
        } finally {
            scene.close()
        }
    }

    @Test
    fun verifikasiKomponenDanRenderScreenshot() {
        // Bagian 1 #1: SapaanPelapor opsional default "Rofik" & bisa diubah
        val sapaanDefault = renderDanKumpulkan(
            namaFile = "sapaan_pelapor.png",
            heightPx = 320,
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SapaanPelapor()
                SapaanPelapor(nama = "Budi")
            }
        }
        assertTrue(sapaanDefault.any { it.teks == "Halo, Rofik" })
        assertTrue(sapaanDefault.any { it.teks == "Halo, Budi" })

        // Bagian 1 #3: TombolAksi berisi Button, OutlinedButton, TextButton
        val tombol = renderDanKumpulkan(heightPx = 500) {
            Box(Modifier.padding(16.dp)) { TombolAksi() }
        }
        assertEquals(
            setOf("Kirim laporan", "Simpan draf", "Batal"),
            tombol.map { it.teks }.toSet(),
        )

        // Bagian 2 #1: LayarDaftar dengan spacedBy, SpaceBetween, dan Center
        renderDanKumpulkan("layar_daftar_spaced_by.png") {
            LayarDaftar(contoh, Arrangement.spacedBy(12.dp))
        }
        renderDanKumpulkan("layar_daftar_space_between.png") {
            LayarDaftar(contoh, Arrangement.SpaceBetween)
        }
        renderDanKumpulkan("layar_daftar_center.png") {
            LayarDaftar(contoh, Arrangement.Center)
        }

        // Bagian 2 #2: BarisLokasi dengan weight(2f) pada lokasi dan weight(1f) pada waktu
        val barisBobot = renderDanKumpulkan(
            namaFile = "baris_lokasi_weight.png",
            heightPx = 320,
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Default (lokasi weight 1f):")
                BarisLokasi("GKU 1 R201", "08.10")
                Text("Proporsi 2:1 (lokasi 2f, waktu 1f):")
                BarisLokasi("GKU 1 R201", "08.10", bobotWaktu = 1f)
            }
        }
        val lokasi2f = barisBobot.last { it.teks == "GKU 1 R201" }
        val waktu1f = barisBobot.last { it.teks == "08.10" }
        val rasio = lokasi2f.bounds.width / waktu1f.bounds.width
        println("BARIS_LOKASI_RATIO=$rasio (lokasi=${lokasi2f.bounds.width}, waktu=${waktu1f.bounds.width})")
        assertTrue(abs(rasio - 2f) < 0.05f, "Rasio lebar lokasi:waktu harus ~2:1, aktual=$rasio")

        // Bagian 2 #3: FotoLaporan normal vs urutan anak Box ditukar
        val contohLaporan = contoh.first()
        renderDanKumpulkan(
            namaFile = "foto_laporan_urutan.png",
            heightPx = 900,
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Normal (FotoAtauKosong lalu LabelStatus):")
                FotoLaporan(contohLaporan, labelDiDepan = true)
                Text("Ditukar (LabelStatus lalu FotoAtauKosong):")
                FotoLaporan(contohLaporan, labelDiDepan = false)
            }
        }

        // Bagian 2 #4: ContohModifier padding -> background -> padding
        renderDanKumpulkan(
            namaFile = "contoh_modifier.png",
            widthPx = 420,
            heightPx = 220,
        ) {
            Box { ContohModifier() }
        }

        // Bagian 3 #1: KartuLaporan dipakai dengan tiga cara
        val ringkasNodes = renderDanKumpulkan(
            namaFile = "kartu_laporan_tiga_cara.png",
            heightPx = 760,
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                KartuLaporan(contohLaporan)
                KartuLaporan(contohLaporan, ringkas = true)
                KartuLaporan(contohLaporan, onKlik = { println("Dipilih #${contohLaporan.id}") })
            }
        }
        assertEquals(3, ringkasNodes.count { it.teks == "Proyektor mati" })
        assertEquals(2, ringkasNodes.count { it.teks == "GKU 1 R201" })

        // Bagian 3 #2: LayarUtama menampilkan belum Selesai, terbaru di atas
        val utamaNodes = renderDanKumpulkan("layar_utama.png") {
            LayarUtama(contoh)
        }
        val acMati = utamaNodes.first { it.teks == "AC mati" }
        val proyektorMati = utamaNodes.first { it.teks == "Proyektor mati" }
        assertTrue(utamaNodes.any { it.teks == "Halo, Rofik" })
        assertFalse(utamaNodes.any { it.teks == "Keran bocor" })
        assertTrue(acMati.bounds.top < proyektorMati.bounds.top, "ID terbaru (AC mati #2) harus di atas #1")

        // Bagian 3 #3: DaftarLaporan (LazyColumn) vs Column + forEach untuk 200 laporan
        val banyak = List(200) { i ->
            Laporan(i, "Laporan ke-$i", "GKU ${i % 3 + 1}", null)
        }
        val waktuColumn = kotlin.system.measureTimeMillis {
            val columnNodes = renderDanKumpulkan {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
                    banyak.forEach { KartuLaporan(it) }
                }
            }
            val jumlahColumn = columnNodes.count { it.teks.startsWith("Laporan ke-") }
            println("COLUMN_FOREACH_RENDERED_ITEMS=$jumlahColumn")
            assertEquals(200, jumlahColumn)
        }
        val waktuLazy = kotlin.system.measureTimeMillis {
            val lazyNodes = renderDanKumpulkan {
                DaftarLaporan(banyak, onPilih = {})
            }
            val jumlahJudulTerlihat = lazyNodes.count { it.teks.startsWith("Laporan ke-") }
            println("LAZY_COLUMN_VISIBLE_ITEMS=$jumlahJudulTerlihat")
            assertTrue(jumlahJudulTerlihat in 1..20, "LazyColumn harus merender sebagian item saja, bukan 200")
        }
        println("COMPARE_200_ITEMS: Column=${waktuColumn}ms, LazyColumn=${waktuLazy}ms")
    }
}
