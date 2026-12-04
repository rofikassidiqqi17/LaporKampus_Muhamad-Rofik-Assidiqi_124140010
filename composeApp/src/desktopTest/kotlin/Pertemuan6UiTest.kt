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
import com.laporkampus.data.Sumber
import com.laporkampus.model.Laporan
import com.laporkampus.model.StatusLaporan
import com.laporkampus.ui.DaftarScreen
import com.laporkampus.ui.DaftarUiState
import com.laporkampus.ui.DaftarViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.jetbrains.skia.EncodedImageFormat
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

private class P6SceneHarness(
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
        } ?: error("Node klik '$teks' tidak ditemukan. Teks tersedia: ${semuaTeks()}")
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

private class SumberUjiTerkontrol : Sumber<Laporan> {
    var modeSemua: () -> List<Laporan> = { emptyList() }
    var penundaSemua: CompletableDeferred<Unit>? = null
    var harusGagalKirim: Boolean = false
    val data = mutableListOf(
        Laporan(1, "Proyektor mati", "GKU 1 R201", null),
        Laporan(2, "AC mati", "GKU 2 R305", null, StatusLaporan.Diproses("Pak Joko")),
    )

    override suspend fun semua(): List<Laporan> {
        penundaSemua?.await()
        return modeSemua()
    }

    override suspend fun ambil(id: Int): Laporan = data.first { it.id == id }

    override fun pantau(id: Int): Flow<Laporan> = flowOf(data.first { it.id == id })

    override suspend fun kirim(baru: Laporan): Laporan {
        delay(50)
        if (harusGagalKirim) error("offline")
        val dibuat = baru.copy(id = (data.maxOfOrNull { it.id } ?: 0) + 1)
        data.add(dibuat)
        return dibuat
    }
}

class Pertemuan6UiTest {
    private val screenshotsDir: File by lazy {
        val cwd = File(System.getProperty("user.dir"))
        val rootDir = if (cwd.name == "composeApp") cwd.parentFile else cwd
        File(rootDir, "docs/screenshots").apply { mkdirs() }
    }

    private fun buatHarness(content: @Composable () -> Unit): P6SceneHarness {
        val scene = ImageComposeScene(
            width = 824,
            height = 1400,
            density = Density(2f),
        ) {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
                    content()
                }
            }
        }
        return P6SceneHarness(scene, screenshotsDir)
    }

    @Test
    fun verifikasiEmpatKeadaanDaftarScreenDanCobaLagi(): Unit = runBlocking(Dispatchers.Main) {
        val sumber = SumberUjiTerkontrol()
        val gerbang = CompletableDeferred<Unit>()
        sumber.penundaSemua = gerbang
        sumber.modeSemua = { throw RuntimeException("mode pesawat") }

        val vm = DaftarViewModel(sumber)
        val h = buatHarness {
            DaftarScreen(vm = vm, bukaDetail = {}, bukaForm = {})
        }
        try {
            // 1. Memuat
            assertIs<DaftarUiState.Memuat>(vm.uiState.value)
            h.render("app_p6_memuat.png")

            // 2. Gagal -> PesanGagal + tombol Coba lagi
            gerbang.complete(Unit)
            delay(50)
            h.majukanAnimasi()
            assertIs<DaftarUiState.Gagal>(vm.uiState.value)
            h.render("app_p6_gagal.png")
            assertTrue(h.semuaTeks().contains("Tidak bisa terhubung. Periksa internet."))
            assertTrue(h.semuaTeks().contains("Coba lagi"))

            // 3. Klik Coba lagi saat data kosong -> Kosong
            sumber.penundaSemua = null
            sumber.modeSemua = { emptyList() }
            h.klikTeks("Coba lagi")
            delay(50)
            h.majukanAnimasi()
            assertIs<DaftarUiState.Kosong>(vm.uiState.value)
            h.render("app_p6_kosong.png")
            assertTrue(h.semuaTeks().contains("Belum ada laporan."))

            // 4. Muat ulang saat data ada -> Berhasil
            sumber.modeSemua = { sumber.data.toList() }
            vm.muat()
            delay(50)
            h.majukanAnimasi()
            assertIs<DaftarUiState.Berhasil>(vm.uiState.value)
            h.render("app_p6_berhasil.png")
            assertTrue(h.semuaTeks().contains("Proyektor mati"))
        } finally {
            h.tutup()
        }
    }

    @Test
    fun verifikasiFormKirimGagalTetapDiFormDanBerhasilKembali(): Unit = runBlocking(Dispatchers.Main) {
        val sumber = SumberUjiTerkontrol()
        sumber.modeSemua = { sumber.data.toList() }
        sumber.harusGagalKirim = true

        lateinit var navRef: NavHostController
        val h = buatHarness {
            navRef = rememberNavController()
            LaporKampusApp(nav = navRef, sumber = sumber)
        }
        try {
            h.render()
            h.klikTeks("+ Lapor")
            assertTrue(h.semuaTeks().contains("Kirim"))

            h.ketikPadaField("Judul", "Kabel putus")
            h.ketikPadaField("Lokasi", "Lab Jarkom")

            // Saat kirim gagal: pesan error muncul dan form TIDAK pop back
            h.klikTeks("Kirim")
            delay(150)
            h.majukanAnimasi()
            h.render("app_p6_form_gagal.png")
            assertTrue(h.semuaTeks().contains("Tidak bisa terhubung. Periksa internet."))
            assertTrue(h.semuaTeks().contains("Kirim"))

            // Saat kirim berhasil: pesan "Laporan terkirim" memicu kembali ke Beranda dan memuat item baru
            sumber.harusGagalKirim = false
            h.klikTeks("Kirim")
            delay(150)
            h.majukanAnimasi()
            assertTrue(h.semuaTeks().contains("Kabel putus"))
            assertTrue(h.semuaTeks().contains("+ Lapor"))
            assertEquals(3, sumber.data.size)
        } finally {
            h.tutup()
        }
    }
}
