package com.laporkampus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.laporkampus.data.PenyimpananLaporan
import com.laporkampus.p4.latihan.Handson1Screen
import com.laporkampus.ui.FormLaporan
import com.laporkampus.ui.FormLaporanScreen
import com.laporkampus.ui.FormLaporanViewModel
import com.laporkampus.ui.KolomTeks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.jetbrains.skia.EncodedImageFormat
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class SceneTestHarness(
    val scene: ImageComposeScene,
    private val screenshotsDir: File,
) {
    private var waktuNs: Long = 0L

    private fun majukanAnimasi(durasiMs: Long = 300L) {
        val langkah = 6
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

    fun temukanTombol(teksTombol: String): SemanticsNode =
        render().lastOrNull { node ->
            node.config.getOrNull(SemanticsActions.OnClick) != null &&
                subtreeMengandungTeks(node, teksTombol)
        } ?: error("Tombol dengan teks '$teksTombol' tidak ditemukan. Teks tersedia: ${semuaTeks()}")

    fun temukanFieldDenganLabel(label: String): SemanticsNode =
        render().lastOrNull { node ->
            node.config.getOrNull(SemanticsProperties.EditableText) != null &&
                subtreeMengandungTeks(node, label)
        } ?: error("Field berlabel '$label' tidak ditemukan. Teks tersedia: ${semuaTeks()}")

    fun klikTombol(teksTombol: String) {
        val node = temukanTombol(teksTombol)
        val aksiKlik = node.config.getOrNull(SemanticsActions.OnClick)
            ?: error("Tombol '$teksTombol' tidak memiliki aksi OnClick")
        aksiKlik.action?.invoke()
        majukanAnimasi()
    }

    fun ketikPadaField(label: String, teksBaru: String) {
        val node = temukanFieldDenganLabel(label)
        val aksiSet = node.config.getOrNull(SemanticsActions.SetText)
            ?: error("Field '$label' tidak memiliki aksi SetText")
        aksiSet.action?.invoke(AnnotatedString(teksBaru))
        majukanAnimasi()
    }

    fun tutup() {
        scene.close()
    }
}

class Pertemuan4UiTest {
    private val screenshotsDir: File by lazy {
        val cwd = File(System.getProperty("user.dir"))
        val rootDir = if (cwd.name == "composeApp") cwd.parentFile else cwd
        File(rootDir, "docs/screenshots").apply { mkdirs() }
    }

    private fun buatHarness(
        widthPx: Int = 824,
        heightPx: Int = 1400,
        content: @Composable () -> Unit,
    ): SceneTestHarness {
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
        return SceneTestHarness(scene, screenshotsDir)
    }

    @Test
    fun eksperimenBagian1StateDanRememberVsSaveable() {
        // 1. Variabel biasa: perubahan nilai di onValueChange tidak memicu recomposition
        val logVariabelBiasa = mutableListOf<String>()
        val hBiasa = buatHarness(heightPx = 500) {
            var judul = ""
            Column(Modifier.padding(16.dp)) {
                TextField(
                    value = judul,
                    onValueChange = {
                        logVariabelBiasa.add(it)
                        judul = it
                    },
                    label = { Text("Judul") },
                )
                Text("${judul.length} dari 40 karakter")
            }
        }
        try {
            hBiasa.ketikPadaField("Judul", "A")
            hBiasa.ketikPadaField("Judul", "C")
            println("BAGIAN1_VAR_BIASA_LOG=$logVariabelBiasa")
            assertEquals(listOf("A", "C"), logVariabelBiasa)
            assertTrue(hBiasa.semuaTeks().contains("0 dari 40 karakter"))
        } finally {
            hBiasa.tutup()
        }

        // 2. mutableStateOf tanpa remember: setiap recomposition membuat ulang state ""
        val logTanpaRemember = mutableListOf<String>()
        val hTanpaRemember = buatHarness(heightPx = 500) {
            var judul by mutableStateOf("")
            Column(Modifier.padding(16.dp)) {
                TextField(
                    value = judul,
                    onValueChange = {
                        logTanpaRemember.add(it)
                        judul = it
                    },
                    label = { Text("Judul") },
                )
                Text("${judul.length} dari 40 karakter")
            }
        }
        try {
            hTanpaRemember.ketikPadaField("Judul", "A")
            hTanpaRemember.ketikPadaField("Judul", "C")
            println("BAGIAN1_TANPA_REMEMBER_TEKS=${hTanpaRemember.semuaTeks()}")
            assertEquals(listOf("A", "C"), logTanpaRemember)
            assertTrue(hTanpaRemember.semuaTeks().contains("0 dari 40 karakter"))
        } finally {
            hTanpaRemember.tutup()
        }

        // 3. Uji rotasi/rekreasi (SaveableStateRegistry): remember hilang, rememberSaveable bertahan
        fun buatHarnessUjiRotasi(registry: SaveableStateRegistry): SceneTestHarness =
            buatHarness(heightPx = 600) {
                CompositionLocalProvider(LocalSaveableStateRegistry provides registry) {
                    var judulRemember by remember { mutableStateOf("") }
                    var judulSaveable by rememberSaveable { mutableStateOf("") }
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        KolomTeks("JudulRemember", judulRemember, { judulRemember = it })
                        KolomTeks("JudulSaveable", judulSaveable, { judulSaveable = it })
                        Text("R:$judulRemember|S:$judulSaveable")
                    }
                }
            }

        val registryAwal = SaveableStateRegistry(null) { true }
        val hSebelumRotasi = buatHarnessUjiRotasi(registryAwal)
        val stateTersimpan: Map<String, List<Any?>>
        try {
            hSebelumRotasi.ketikPadaField("JudulRemember", "AC mati")
            hSebelumRotasi.ketikPadaField("JudulSaveable", "GKU 2 R305")
            assertTrue(hSebelumRotasi.semuaTeks().contains("R:AC mati|S:GKU 2 R305"))
            stateTersimpan = registryAwal.performSave()
        } finally {
            hSebelumRotasi.tutup()
        }

        val registrySetelahRotasi = SaveableStateRegistry(stateTersimpan) { true }
        val hSetelahRotasi = buatHarnessUjiRotasi(registrySetelahRotasi)
        try {
            assertTrue(hSetelahRotasi.semuaTeks().contains("R:|S:GKU 2 R305"))
        } finally {
            hSetelahRotasi.tutup()
        }

        // 4. Tiga gaya penulisan state
        val hTigaGaya = buatHarness(heightPx = 600) {
            var gaya1 by remember { mutableStateOf("") }
            val gaya2 = remember { mutableStateOf("") }
            val (gaya3, setGaya3) = remember { mutableStateOf("") }
            Column(Modifier.padding(16.dp)) {
                KolomTeks("Gaya1", gaya1, { gaya1 = it })
                KolomTeks("Gaya2", gaya2.value, { gaya2.value = it })
                KolomTeks("Gaya3", gaya3, setGaya3)
                Text("Hasil:$gaya1-${gaya2.value}-$gaya3")
            }
        }
        try {
            hTigaGaya.ketikPadaField("Gaya1", "A")
            hTigaGaya.ketikPadaField("Gaya2", "B")
            hTigaGaya.ketikPadaField("Gaya3", "C")
            assertTrue(hTigaGaya.semuaTeks().contains("Hasil:A-B-C"))
        } finally {
            hTigaGaya.tutup()
        }
    }

    @Test
    fun eksperimenBagian2BugSalinanDanFormStatelessFixed() {
        // Reproduksi bug umum: komponen anak menyimpan salinan state sendiri (Slide 14)
        val hBug = buatHarness(heightPx = 920) {
            var judul by remember { mutableStateOf("") }
            var lokasi by remember { mutableStateOf("") }

            @Composable
            fun KolomTeksBerSalinan(label: String, value: String, onValueChange: (String) -> Unit) {
                var isi by remember { mutableStateOf(value) }
                OutlinedTextField(
                    value = isi,
                    onValueChange = {
                        isi = it
                        onValueChange(it)
                    },
                    label = { Text(label) },
                )
            }

            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Bug salinan state di anak (setelah klik Kosongkan):")
                KolomTeksBerSalinan("Judul", judul) { judul = it }
                KolomTeksBerSalinan("Lokasi", lokasi) { lokasi = it }
                Text("Pratinjau: $judul di $lokasi")
                OutlinedButton(onClick = { judul = ""; lokasi = "" }) {
                    Text("Kosongkan")
                }
            }
        }
        try {
            hBug.ketikPadaField("Judul", "AC mati")
            hBug.ketikPadaField("Lokasi", "GKU 2 R305")
            assertTrue(hBug.semuaTeks().contains("Pratinjau: AC mati di GKU 2 R305"))

            hBug.klikTombol("Kosongkan")
            hBug.render("kolom_teks_salinan_bug.png")

            // Pratinjau parent kosong, namun kedua field anak tetap menyimpan "AC mati" dan "GKU 2 R305"
            assertTrue(hBug.semuaTeks().contains("Pratinjau:  di "))
            assertEquals("AC mati", hBug.temukanFieldDenganLabel("Judul").config.getOrNull(SemanticsProperties.EditableText)?.text)
            assertEquals("GKU 2 R305", hBug.temukanFieldDenganLabel("Lokasi").config.getOrNull(SemanticsProperties.EditableText)?.text)
        } finally {
            hBug.tutup()
        }

        // Versi perbaikan: FormLaporan memakai KolomTeks stateless + judul, lokasi, deskripsi + tombol Kosongkan
        val hFixed = buatHarness(heightPx = 1000) {
            FormLaporan()
        }
        try {
            hFixed.ketikPadaField("Judul", "AC mati")
            hFixed.ketikPadaField("Lokasi", "GKU 2 R305")
            hFixed.ketikPadaField("Deskripsi", "Unit tidak dingin sejak pagi")
            hFixed.render("form_laporan_fixed.png")
            assertTrue(hFixed.semuaTeks().contains("Pratinjau: AC mati di GKU 2 R305"))
            assertTrue(hFixed.semuaTeks().contains("7 dari 40 karakter"))

            hFixed.klikTombol("Kosongkan")
            assertTrue(hFixed.semuaTeks().contains("Pratinjau:  di "))
            assertEquals("", hFixed.temukanFieldDenganLabel("Judul").config.getOrNull(SemanticsProperties.EditableText)?.text)
            assertEquals("", hFixed.temukanFieldDenganLabel("Lokasi").config.getOrNull(SemanticsProperties.EditableText)?.text)
            assertEquals("", hFixed.temukanFieldDenganLabel("Deskripsi").config.getOrNull(SemanticsProperties.EditableText)?.text)
        } finally {
            hFixed.tutup()
        }
    }

    @Test
    fun verifikasiViewModelAppDanHandson1Counter(): Unit = runBlocking(Dispatchers.Main) {
        PenyimpananLaporan.resetContoh()
        val vm = FormLaporanViewModel()
        val hForm = buatHarness(heightPx = 1000) {
            FormLaporanScreen(vm = vm)
        }
        try {
            // Uji aturan minimal 3 huruf & pesan galat
            hForm.ketikPadaField("Judul", "AC")
            hForm.ketikPadaField("Lokasi", "GKU 2 R305")
            hForm.render("form_laporan_screen_error.png")
            assertTrue(hForm.semuaTeks().contains("Minimal 3 huruf"))
            assertFalse(vm.uiState.value.bisaKirim)

            // Uji validasi lolos dan pengiriman laporan via ViewModel -> PenyimpananLaporan
            hForm.ketikPadaField("Judul", "AC mati total")
            hForm.ketikPadaField("Deskripsi", "Mati sejak jam 08.00")
            hForm.render("form_laporan_screen.png")
            assertNull(vm.uiState.value.galatJudul)
            assertTrue(vm.uiState.value.bisaKirim)

            hForm.klikTombol("Kirim")
            assertTrue(vm.uiState.value.sedangMengirim)
            assertTrue(hForm.semuaTeks().contains("Mengirim"))

            delay(1000)
            hForm.render()
            assertEquals("Laporan terkirim", vm.uiState.value.pesan)
            assertEquals(4, PenyimpananLaporan.daftar.value.size)
            assertEquals("AC mati total", PenyimpananLaporan.daftar.value.last().judul)
        } finally {
            hForm.tutup()
        }

        // Uji App() menampilkan daftar dari PenyimpananLaporan lalu berpindah ke form
        val hApp = buatHarness(heightPx = 1200) {
            App()
        }
        try {
            hApp.render("app_p4_daftar.png")
            assertTrue(hApp.semuaTeks().contains("+ Lapor"))
            assertTrue(hApp.semuaTeks().contains("AC mati total"))

            hApp.klikTombol("+ Lapor")
            hApp.render("app_p4_form.png")
            assertTrue(hApp.semuaTeks().contains("Kirim"))
            assertTrue(hApp.semuaTeks().contains("Judul"))
        } finally {
            hApp.tutup()
            PenyimpananLaporan.resetContoh()
        }

        // Uji Handson1Screen: tombol "-" nonaktif saat count == 0, aktif saat > 0, reset kembali 0
        val hCounter = buatHarness(heightPx = 800) {
            Box(Modifier.fillMaxSize()) { Handson1Screen() }
        }
        try {
            assertTrue(hCounter.semuaTeks().contains("Count: 0"))
            val tombolKurangAwal = hCounter.temukanTombol("-")
            assertTrue(tombolKurangAwal.config.getOrNull(SemanticsProperties.Disabled) != null)

            hCounter.klikTombol("+")
            hCounter.klikTombol("+")
            hCounter.render("handson1_counter.png")
            assertTrue(hCounter.semuaTeks().contains("Count: 2"))
            assertNull(hCounter.temukanTombol("-").config.getOrNull(SemanticsProperties.Disabled))

            hCounter.klikTombol("-")
            assertTrue(hCounter.semuaTeks().contains("Count: 1"))

            hCounter.klikTombol("Reset")
            assertTrue(hCounter.semuaTeks().contains("Count: 0"))
        } finally {
            hCounter.tutup()
        }
    }
}
