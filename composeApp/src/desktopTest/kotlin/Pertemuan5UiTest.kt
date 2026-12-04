package com.laporkampus

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Density
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.laporkampus.data.PenyimpananLaporan
import com.laporkampus.model.Laporan
import com.laporkampus.model.StatusLaporan
import com.laporkampus.nav.RuteDetail
import com.laporkampus.ui.DetailUiState
import com.laporkampus.ui.DetailViewModel
import com.laporkampus.ui.LayarDetail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.jetbrains.skia.EncodedImageFormat
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

private class NavSceneHarness(
    val scene: ImageComposeScene,
    private val screenshotsDir: File,
) {
    private var waktuNs: Long = 0L

    fun majukanAnimasi(durasiMs: Long = 350L) {
        val langkah = 7
        val deltaNs = (durasiMs * 1_000_000L) / langkah
        repeat(langkah) {
            waktuNs += deltaNs
            scene.render(waktuNs)
        }
    }

    fun render(namaFile: String? = null): List<SemanticsNode> {
        val image = scene.render(waktuNs)
        if (namaFile != null) {
            val pngBytes = image.encodeToData(EncodedImageFormat.PNG)?.bytes
                ?: error("Gagal encode PNG untuk $namaFile")
            File(screenshotsDir, namaFile).writeBytes(pngBytes)
        }
        val semuaNode = mutableListOf<SemanticsNode>()
        fun telusuri(node: SemanticsNode) {
            semuaNode.add(node)
            node.children.forEach(::telusuri)
        }
        scene.semanticsOwners.forEach { owner ->
            telusuri(owner.unmergedRootSemanticsNode)
        }
        return semuaNode
    }

    fun semuaTeks(): List<String> = render().flatMap { node ->
        val hasil = mutableListOf<String>()
        node.config.getOrNull(SemanticsProperties.Text)?.forEach { hasil.add(it.text) }
        node.config.getOrNull(SemanticsProperties.EditableText)?.let { hasil.add(it.text) }
        hasil
    }

    private fun subtreeMengandungTeks(node: SemanticsNode, teks: String): Boolean {
        if (node.config.getOrNull(SemanticsProperties.Text)?.any { it.text == teks } == true) return true
        return node.children.any { subtreeMengandungTeks(it, teks) }
    }

    fun klikTeks(teks: String) {
        val node = render().lastOrNull {
            it.config.getOrNull(SemanticsActions.OnClick) != null &&
                subtreeMengandungTeks(it, teks)
        } ?: error("Node klik dengan teks '$teks' tidak ditemukan. Teks tersedia: ${semuaTeks()}")
        node.config.getOrNull(SemanticsActions.OnClick)?.action?.invoke()
        majukanAnimasi()
    }

    fun ketikPadaField(label: String, teksBaru: String) {
        val node = render().lastOrNull {
            it.config.getOrNull(SemanticsProperties.EditableText) != null &&
                subtreeMengandungTeks(it, label)
        } ?: error("Field '$label' tidak ditemukan. Teks tersedia: ${semuaTeks()}")
        node.config.getOrNull(SemanticsActions.SetText)?.action?.invoke(AnnotatedString(teksBaru))
        majukanAnimasi()
    }

    fun tutup() {
        scene.close()
    }
}

class Pertemuan5UiTest {
    private val screenshotsDir: File by lazy {
        val cwd = File(System.getProperty("user.dir"))
        val rootDir = if (cwd.name == "composeApp") cwd.parentFile else cwd
        File(rootDir, "docs/screenshots").apply { mkdirs() }
    }

    private fun buatHarness(
        widthPx: Int = 824,
        heightPx: Int = 1400,
        content: @Composable () -> Unit,
    ): NavSceneHarness {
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
        return NavSceneHarness(scene, screenshotsDir)
    }

    @Test
    fun verifikasiAlurNavigasiDetailFormDanKembali(): Unit = runBlocking(Dispatchers.Main) {
        PenyimpananLaporan.resetContoh()
        // Tambah hingga id 7 tersedia untuk menguji alur Daftar -> Detail 7 -> Kembali
        repeat(4) { idx ->
            PenyimpananLaporan.tambah("Laporan uji #${4 + idx}", "Gedung ${idx + 1}")
        }

        lateinit var navRef: NavHostController
        val h = buatHarness {
            navRef = rememberNavController()
            LaporKampusApp(nav = navRef)
        }
        try {
            h.render("app_p5_beranda.png")
            assertTrue(h.semuaTeks().contains("Laporan uji #7"))

            // 1. Daftar -> Detail 7 -> ubah status saat detail terbuka -> Kembali ke Daftar
            h.klikTeks("Laporan uji #7")
            h.majukanAnimasi()
            h.render("app_p5_detail.png")
            assertTrue(h.semuaTeks().contains("Laporan uji #7"))
            assertTrue(h.semuaTeks().contains("Baru"))

            h.klikTeks("Selesai")
            h.majukanAnimasi()
            h.render("app_p5_detail_updated.png")
            assertTrue(h.semuaTeks().contains("Selesai"))

            h.klikTeks("Kembali")
            assertTrue(h.semuaTeks().contains("+ Lapor"))
            assertTrue(h.semuaTeks().contains("Proyektor mati"))

            // 2. Uji id yang tidak ada -> "Laporan tidak ditemukan"
            navRef.navigate(RuteDetail(999))
            h.majukanAnimasi()
            h.render("app_p5_detail_not_found.png")
            assertTrue(h.semuaTeks().contains("Laporan tidak ditemukan"))
            h.klikTeks("Kembali")

            // 3. Reset ke 3 contoh awal, buka form via "+ Lapor", kirim laporan -> otomatis kembali lewat LaunchedEffect
            PenyimpananLaporan.resetContoh()
            h.majukanAnimasi()
            h.klikTeks("+ Lapor")
            assertTrue(h.semuaTeks().contains("Kirim"))
            h.ketikPadaField("Judul", "Pintu macet")
            h.ketikPadaField("Lokasi", "GKU 2 R305")
            h.klikTeks("Kirim")

            delay(1000)
            h.majukanAnimasi()
            assertTrue(h.semuaTeks().contains("Pintu macet"))
            assertTrue(h.semuaTeks().contains("+ Lapor"))
        } finally {
            h.tutup()
            PenyimpananLaporan.resetContoh()
        }
    }

    @Test
    fun bandingkanNavigatePolosVsPindahTabDanSimpanStateTab(): Unit = runBlocking(Dispatchers.Main) {
        PenyimpananLaporan.resetContoh()

        // A. Tanpa pindahTab (navigate polos): tumpukan back stack menumpuk
        lateinit var navPolos: NavHostController
        val hPolos = buatHarness {
            navPolos = rememberNavController()
            LaporKampusApp(nav = navPolos, gunakanPindahTab = false)
        }
        val jumlahBackPolos: Int
        try {
            hPolos.render()
            hPolos.klikTeks("Asisten")
            hPolos.klikTeks("Profil")
            hPolos.klikTeks("Beranda")
            hPolos.klikTeks("Asisten")
            hPolos.klikTeks("Profil")

            var hitung = 0
            while (navPolos.popBackStack()) {
                hitung++
            }
            jumlahBackPolos = hitung
            println("BACK_STACK_NAVIGATE_POLOS=$jumlahBackPolos")
            assertEquals(5, jumlahBackPolos)
        } finally {
            hPolos.tutup()
        }

        // B. Dengan pindahTab: back stack tetap dangkal + state tab Asisten tersimpan saat pindah tab
        lateinit var navTab: NavHostController
        val hTab = buatHarness {
            navTab = rememberNavController()
            LaporKampusApp(nav = navTab, gunakanPindahTab = true)
        }
        val jumlahBackPindahTab: Int
        try {
            hTab.render()
            hTab.klikTeks("Asisten")
            hTab.ketikPadaField("Tanya Asisten", "Cek status AC")
            hTab.render("app_p5_asisten.png")

            hTab.klikTeks("Profil")
            hTab.render("app_p5_profil.png")
            assertTrue(hTab.semuaTeks().contains("Muhamad Rofik Assidiqi · 124140010"))

            hTab.klikTeks("Beranda")
            hTab.klikTeks("Asisten")
            // State pada tab Asisten tetap pulih berkat saveState + restoreState
            assertTrue(hTab.semuaTeks().contains("Cek status AC"))

            hTab.klikTeks("Profil")
            var hitung = 0
            while (navTab.popBackStack()) {
                hitung++
            }
            jumlahBackPindahTab = hitung
            println("BACK_STACK_PINDAH_TAB=$jumlahBackPindahTab")
            assertEquals(1, jumlahBackPindahTab)
        } finally {
            hTab.tutup()
        }

        // C. Tanpa restoreState = true: isi tab Asisten hilang saat dibuka lagi
        lateinit var navTanpaRestore: NavHostController
        val hTanpaRestore = buatHarness {
            navTanpaRestore = rememberNavController()
            LaporKampusApp(nav = navTanpaRestore, gunakanPindahTab = true, pulihkanStateTab = false)
        }
        try {
            hTanpaRestore.render()
            hTanpaRestore.klikTeks("Asisten")
            hTanpaRestore.ketikPadaField("Tanya Asisten", "Cek status AC")
            hTanpaRestore.klikTeks("Profil")
            hTanpaRestore.klikTeks("Asisten")
            assertFalse(hTanpaRestore.semuaTeks().contains("Cek status AC"))
        } finally {
            hTanpaRestore.tutup()
        }
    }

    @Test
    fun verifikasiTigaKeadaanLayarDetailLangsung() {
        val hMemuat = buatHarness(heightPx = 500) {
            LayarDetail(DetailUiState.Memuat, kembali = {})
        }
        try {
            assertTrue(hMemuat.semuaTeks().contains("Kembali"))
            assertFalse(hMemuat.semuaTeks().contains("Laporan tidak ditemukan"))
        } finally {
            hMemuat.tutup()
        }

        val hAda = buatHarness(heightPx = 500) {
            LayarDetail(
                state = DetailUiState.Ada(
                    Laporan(5, "AC bocor", "Lab Multimedia", null, StatusLaporan.Baru),
                ),
                kembali = {},
            )
        }
        try {
            assertTrue(hAda.semuaTeks().contains("AC bocor"))
            assertTrue(hAda.semuaTeks().contains("Lab Multimedia"))
            assertTrue(hAda.semuaTeks().contains("Baru"))
        } finally {
            hAda.tutup()
        }

        val hKosong = buatHarness(heightPx = 500) {
            LayarDetail(DetailUiState.TidakDitemukan, kembali = {})
        }
        try {
            assertTrue(hKosong.semuaTeks().contains("Laporan tidak ditemukan"))
        } finally {
            hKosong.tutup()
        }
    }

    @Test
    fun cekDetailViewModelTigaKeadaanDanPembaruanStatus(): Unit = runBlocking(Dispatchers.Main) {
        PenyimpananLaporan.resetContoh()

        val vmAda = DetailViewModel(2)
        val kolektor = launch { vmAda.uiState.collect {} }
        try {
            val awal = withTimeout(2000) {
                vmAda.uiState.first { it is DetailUiState.Ada }
            }
            assertIs<DetailUiState.Ada>(awal)
            assertEquals("AC mati", awal.laporan.judul)
            assertIs<StatusLaporan.Diproses>(awal.laporan.status)

            PenyimpananLaporan.ubahStatus(2, StatusLaporan.Selesai("Freon diisi ulang"))
            val sesudah = withTimeout(2000) {
                vmAda.uiState.first {
                    it is DetailUiState.Ada && it.laporan.status is StatusLaporan.Selesai
                }
            }
            assertIs<DetailUiState.Ada>(sesudah)
            assertIs<StatusLaporan.Selesai>(sesudah.laporan.status)
        } finally {
            kolektor.cancel()
            PenyimpananLaporan.resetContoh()
        }

        val vmKosong = DetailViewModel(999)
        val kolektorKosong = launch { vmKosong.uiState.collect {} }
        try {
            val tidakAda = withTimeout(2000) {
                vmKosong.uiState.first { it is DetailUiState.TidakDitemukan }
            }
            assertIs<DetailUiState.TidakDitemukan>(tidakAda)
        } finally {
            kolektorKosong.cancel()
        }
    }
}
