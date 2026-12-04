# LaporKampus

Aplikasi pelaporan fasilitas kampus berbasis **Kotlin Multiplatform (KMP)** dan **Compose Multiplatform** yang menargetkan **Android**, **Desktop (JVM)**, dan **iOS** dari satu basis kode bersama (`composeApp`).

---

## Tampilan Layar Utama

![Tampilan LayarUtama LaporKampus](docs/screenshots/layar_utama.png)

`LayarUtama` menampilkan judul aplikasi, sapaan pelapor (`Halo, Rofik` dengan parameter opsional pada `SapaanPelapor`), daftar laporan yang belum berstatus `Selesai` dengan urutan terbaru (`id` terbesar) di bagian atas via `LazyColumn`, serta tombol aksi mengambang (`FloatingActionButton`).

---

## Teknologi & Versi

Berdasarkan konfigurasi pada [gradle/libs.versions.toml](gradle/libs.versions.toml) dan [gradle/wrapper/gradle-wrapper.properties](gradle/wrapper/gradle-wrapper.properties):

| Komponen | Versi |
| --- | --- |
| Kotlin | `2.4.21` |
| Compose Multiplatform | `1.13.0` |
| Compose Material Icons Extended | `1.7.3` |
| Android Gradle Plugin (AGP) | `9.3.1` |
| Gradle Wrapper | `9.9.3` |
| `kotlinx-coroutines-core` | `1.10.2` |
| `androidx.activity:activity-compose` | `1.10.1` |
| `androidx.lifecycle:lifecycle-viewmodel-compose` | `2.11.0` |
| `kotlinx-coroutines-swing` | `1.10.2` |
| `org.jetbrains.androidx.navigation:navigation-compose` | `2.10.0` |
| `org.jetbrains.kotlin.plugin.serialization` | `2.4.21` |
| `io.ktor:ktor-client-*` (`core`, `content-negotiation`, `okhttp`, `darwin`, `cio`, `mock`) | `3.6.2` |
| Android SDK | `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37` |
| JVM Target | `11` |

---

## Struktur Proyek

```text
LaporKampus/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
├── docs/screenshots/
│   ├── layar_utama.png
│   ├── layar_daftar_spaced_by.png
│   ├── layar_daftar_space_between.png
│   ├── layar_daftar_center.png
│   ├── baris_lokasi_weight.png
│   ├── foto_laporan_urutan.png
│   ├── contoh_modifier.png
│   ├── kartu_laporan_tiga_cara.png
│   ├── sapaan_pelapor.png
│   ├── kolom_teks_salinan_bug.png
│   ├── form_laporan_fixed.png
│   ├── form_laporan_screen_error.png
│   ├── form_laporan_screen.png
│   ├── app_p4_daftar.png
│   ├── app_p4_form.png
│   ├── handson1_counter.png
│   ├── app_p5_beranda.png
│   ├── app_p5_detail.png
│   ├── app_p5_detail_updated.png
│   ├── app_p5_detail_not_found.png
│   ├── app_p5_asisten.png
│   └── app_p5_profil.png
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── composeApp/
│   ├── build.gradle.kts
│   └── src/
│       ├── commonMain/kotlin/
│       │   ├── App.kt
│       │   ├── Platform.kt
│       │   ├── model/
│       │   │   ├── Laporan.kt
│       │   │   ├── StatusLaporan.kt
│       │   │   └── LaporanExt.kt
│       │   ├── data/
│       │   │   ├── LaporanSumber.kt
│       │   │   ├── Sumber.kt
│       │   │   ├── MuatAman.kt
│       │   │   └── PenyimpananLaporan.kt
│       │   ├── nav/
│       │   │   ├── Rute.kt
│       │   │   ├── Tab.kt
│       │   │   └── PindahTab.kt
│       │   ├── p4/latihan/
│       │   │   └── Handson1Counter.kt
│       │   └── ui/
│       │       ├── Sapaan.kt
│       │       ├── TombolAksi.kt
│       │       ├── BarisLokasi.kt
│       │       ├── LabelStatus.kt
│       │       ├── FotoLaporan.kt
│       │       ├── ContohModifier.kt
│       │       ├── KartuLaporan.kt
│       │       ├── LayarDaftar.kt
│       │       ├── DaftarLaporan.kt
│       │       ├── LayarUtama.kt
│       │       ├── LayarDetail.kt
│       │       ├── LayarAsisten.kt
│       │       ├── LayarProfil.kt
│       │       ├── DetailViewModel.kt
│       │       ├── KolomJudul.kt
│       │       ├── KolomTeks.kt
│       │       ├── FormLaporan.kt
│       │       ├── FormLaporanUiState.kt
│       │       ├── FormLaporanViewModel.kt
│       │       ├── FormLaporanScreen.kt
│       │       └── Ulangi.kt
│       ├── androidMain/
│       │   ├── AndroidManifest.xml
│       │   └── kotlin/
│       │       ├── MainActivity.kt
│       │       └── Platform.android.kt
│       ├── desktopMain/kotlin/
│       │   ├── main.kt
│       │   └── Platform.desktop.kt
│       ├── iosMain/kotlin/
│       │   ├── MainViewController.kt
│       │   └── Platform.ios.kt
│       ├── commonTest/kotlin/
│       │   ├── PlatformTest.kt
│       │   ├── ModelTest.kt
│       │   ├── Pertemuan4Test.kt
│       │   └── Pertemuan5Test.kt
│       └── desktopTest/kotlin/
│           ├── EksperimenTugasTest.kt
│           ├── Pertemuan3UiTest.kt
│           ├── Pertemuan4UiTest.kt
│           └── Pertemuan5UiTest.kt
└── iosApp/
    ├── Configuration/Config.xcconfig
    ├── iosApp/
    │   ├── iOSApp.swift
    │   ├── ContentView.swift
    │   └── Info.plist
    └── iosApp.xcodeproj/project.pbxproj
```

---

## Ringkasan Modul & Fitur

### 1. Shared Platform (`expect` / `actual`)
- `Platform.kt` mendeklarasikan `expect fun namaPlatform(): String` dan `fun sapaan(): String`.
- Implementasi per platform:
  - **Android** (`Platform.android.kt`): `"Android ${Build.VERSION.SDK_INT}"`
  - **Desktop** (`Platform.desktop.kt`): `"Desktop JVM"`
  - **iOS** (`Platform.ios.kt`): `UIDevice.currentDevice.systemName()`

### 2. Model Domain (`com.laporkampus.model`)
- `Laporan`: `data class` berisi `id: Int`, `judul: String`, `lokasi: String`, `fotoUrl: String?`, dan `status: StatusLaporan = StatusLaporan.Baru`.
- `StatusLaporan`: `sealed class` dengan status `Baru`, `Diproses(petugas)`, `Selesai(catatan)`, dan `Ditolak(alasan)`, beserta fungsi `warna(s: StatusLaporan)`.
- `LaporanExt.kt`: extension function `StatusLaporan.label()`, `Laporan.ringkas()`, dan `Laporan.adaFoto()` (null-safe menggunakan `!fotoUrl.isNullOrBlank()`).

### 3. Layer Data, Coroutines & Flow (`com.laporkampus.data`)
- `LaporanSumber.kt`:
  - `ambilLaporan(id)` (`delay(1000)`) dan `ambilRiwayat(id)` (`delay(1500)`) sebagai fungsi `suspend`.
  - `muatDetail(id)` menjalankan pengambilan laporan pada `Dispatchers.IO` menggunakan `withContext`.
  - `pantauStatus(id)` mengembalikan *cold* `Flow<StatusLaporan>` secara bertahap (`Baru` → `Diproses` → `Selesai`).
- `Sumber.kt`: interface generik `Sumber<T>` beserta implementasi `SumberLaporanPalsu` yang memancarkan pembaruan `Laporan` memakai `copy(status = ...)`.
- `MuatAman.kt`: `muatAman(id)` membungkus pemanggilan `sumber.ambil(id)` dengan penanganan error yang tetap melempar ulang `CancellationException` agar pembatalan coroutine tidak tertelan.

### 4. Antarmuka Compose Multiplatform (`com.laporkampus.ui`)
- `Sapaan.kt`: `SapaanPelapor(nama: String = "Rofik")` dengan parameter opsional yang default-nya menampilkan `"Halo, Rofik"`.
- `TombolAksi.kt`: `TombolAksi` (`Button`, `OutlinedButton`, `TextButton`) dan `ContohKomponen` dengan `Icon(Icons.Default.Warning, contentDescription = "Prioritas tinggi")`.
- `BarisLokasi.kt`: `BarisLokasi` berbasis `Row` dengan `Modifier.weight(...)` untuk lokasi dan waktu.
- `LabelStatus.kt` & `FotoLaporan.kt`: badge status berlatar kapsul (`RoundedCornerShape(50)`) untuk semua cabang `StatusLaporan` serta `Box` berlapis pada `FotoLaporan`.
- `ContohModifier.kt`: demonstrasi urutan modifier `padding(16.dp).background(...).padding(8.dp).clickable { ... }`.
- `KartuLaporan.kt`: komponen kartu laporan reusable dengan parameter opsional `ringkas: Boolean = false` dan `onKlik: () -> Unit = {}`.
- `LayarDaftar.kt`, `DaftarLaporan.kt`, & `LayarUtama.kt`: layar daftar sederhana (`Column`), daftar efisien (`LazyColumn` dengan `key = { it.id }`), dan layar utama dengan `Scaffold`, `FloatingActionButton`, filter laporan yang belum `Selesai`, serta pengurutan terbaru di atas.
- `Ulangi.kt`: fungsi tingkat tinggi `ulangi(kali: Int, aksi: (Int) -> Unit)`.

### 5. State, State Hoisting & MVVM (Pertemuan 4)
- `KolomJudul.kt` & `KolomTeks.kt`: perbandingan input *stateful* vs input *stateless* (`KolomTeks` menerima `value`, `onValueChange`, `pesanGalat`, dan `label`).
- `FormLaporan.kt`: form dengan *state hoisting* memakai `rememberSaveable` untuk `judul` (maksimal 40 karakter), `lokasi`, dan `deskripsi`, validasi `Minimal 3 huruf`, pratinjau langsung, serta tombol **Kosongkan**.
- `FormLaporanUiState.kt`: satu *data class* terpusat berisi `judul`, `lokasi`, `deskripsi`, `prioritas`, `sedangMengirim`, `pesan`, serta properti turunan `galatJudul` dan `bisaKirim`.
- `FormLaporanViewModel.kt` & `FormLaporanScreen.kt`: pengelolaan event (`ubahJudul`, `ubahLokasi`, `ubahDeskripsi`, `kirim`) lewat `MutableStateFlow` dan `viewModelScope`, serta penyimpanan laporan baru ke `PenyimpananLaporan`.
- `PenyimpananLaporan.kt` & `App.kt`: penghubung *in-memory* berbasis `StateFlow` antara `FormLaporanScreen` dan `DaftarLaporan` dengan navigasi `rememberSaveable` pada `App()`.
- `Handson1Counter.kt`: latihan counter sederhana (`+`, `-` nonaktif saat `0`, dan `Reset`).

#### Diagram Aliran Data: State Turun, Event Naik
```mermaid
flowchart TD
    Repo["PenyimpananLaporan (StateFlow daftar)"]
    VM["FormLaporanViewModel (uiState: FormLaporanUiState)"]
    Screen["FormLaporanScreen (collectAsState)"]
    FieldJudul["KolomTeks (Judul)"]
    FieldLokasi["KolomTeks (Lokasi)"]
    FieldDesc["KolomTeks (Deskripsi)"]
    Tombol["Button (Kirim)"]

    VM -- "State turun: uiState (judul, galatJudul, lokasi, deskripsi, bisaKirim, sedangMengirim, pesan)" --> Screen
    Screen -- "State turun: value, pesanGalat" --> FieldJudul
    Screen -- "State turun: value" --> FieldLokasi
    Screen -- "State turun: value" --> FieldDesc
    Screen -- "State turun: enabled = bisaKirim" --> Tombol

    FieldJudul -- "Event naik: onValueChange" --> Screen
    FieldLokasi -- "Event naik: onValueChange" --> Screen
    FieldDesc -- "Event naik: onValueChange" --> Screen
    Tombol -- "Event naik: onClick" --> Screen
    Screen -- "Event naik: ubahJudul / ubahLokasi / ubahDeskripsi / kirim" --> VM
    VM -- "Tambah laporan baru" --> Repo
```

### 6. Navigasi Bertipe, Back Stack & Detail Reaktif (Pertemuan 5)
- `nav/Rute.kt`: lima rute bertipe `@Serializable` (`RuteBeranda`, `RuteForm`, `RuteDetail(val id: Int)`, `RuteAsisten`, `RuteProfil`).
- `nav/Tab.kt` & `nav/PindahTab.kt`: tiga tab menu bawah (`Beranda`, `Asisten`, `Profil`) serta `pindahTab(nav, rute)` menggunakan `popUpTo(nav.graph.findStartDestination().id) { saveState = true }`, `launchSingleTop = true`, dan `restoreState = true` untuk mencegah tumpukan *back stack* berulang dan menjaga state tiap tab.
- `App.kt` (`LaporKampusApp`): mengganti navigasi `when` manual dengan `Scaffold` (`NavigationBar`) dan `NavHost` bertipe; `FormLaporanScreen` memakai `LaunchedEffect(state.pesan)` untuk memanggil `selesai()` (`nav.popBackStack()`) otomatis setelah laporan terkirim.
- `DetailViewModel.kt` & `LayarDetail.kt`: mengubah aliran `PenyimpananLaporan.daftar` menjadi `DetailUiState` (`Memuat`, `Ada`, `TidakDitemukan`) dengan `.map` dan `.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DetailUiState.Memuat)`, sehingga pembaruan status via `PenyimpananLaporan.ubahStatus` langsung terlihat saat layar detail terbuka.

### 7. HTTP, REST, DTO, Ktor Client & Tiga/Empat Keadaan Layar (Pertemuan 6)
- `data/ArtiStatus.kt`: `artiStatus(kode)` memetakan kelompok status HTTP (`2xx`, `3xx`, `4xx`, `5xx`, lainnya).
- `data/LaporanDto.kt`: `@Serializable data class LaporanDto` (dengan field opsional `petugas`, `catatan`), `LaporanBaruDto`, serta `LaporanDto.keLaporan()` dengan fallback `StatusLaporan.Baru` untuk status yang tidak dikenal.
- `data/Jaringan.kt`, `data/LaporanApi.kt`, & `data/Pesan.kt`: `buatClient()` dengan `ContentNegotiation` (`ignoreUnknownKeys = true`), `HttpTimeout` (`10_000 ms`), `expectSuccess = true`; `LaporanApi` untuk `GET /laporan`, `GET /laporan/{id}`, dan `POST /laporan`; serta `pesanUntuk(e)` untuk memetakan timeout, `404`, `4xx`, `5xx`, dan kegagalan koneksi menjadi pesan ramah pengguna.
- `data/Sumber.kt` & `data/SumberLaporanJaringan.kt`: memperluas `Sumber<T>` dengan `semua()` dan `kirim(baru)`, mengimplementasikan `SumberLaporanJaringan(api)`, serta menambahkan izin `android.permission.INTERNET` di `AndroidManifest.xml`.
- `ui/DaftarUiState.kt`, `ui/DaftarViewModel.kt`, `ui/DaftarScreen.kt`, `ui/FormLaporanViewModel.kt`, & `ui/FormLaporanScreen.kt`: menampilkan 4 keadaan layar daftar (`Memuat`, `Kosong`, `Berhasil`, `Gagal` + tombol `Coba lagi`) dan mengirim form melalui `sumber.kirim(...)` agar hanya kembali (`selesai()`) saat pesan `"Laporan terkirim"`.

---

## Cara Menjalankan & Menguji

Jalankan perintah dari direktori root `LaporKampus/` (di Windows gunakan `.\gradlew.bat`, di macOS/Linux gunakan `./gradlew`).

### Menjalankan Aplikasi Desktop
```powershell
.\gradlew.bat :composeApp:run
```

### Build Paket Android & Desktop
```powershell
# Build APK Debug Android
.\gradlew.bat :composeApp:assembleDebug

# Build JAR Desktop
.\gradlew.bat :composeApp:desktopJar
```
APK debug akan dihasilkan di `composeApp/build/outputs/apk/debug/composeApp-debug.apk`.

### Menjalankan Unit Test, UI Test & Eksperimen
```powershell
# Unit test, eksperimen Coroutines/Flow, serta verifikasi UI & rendering screenshot Desktop
.\gradlew.bat :composeApp:desktopTest

# Unit test Android (Debug)
.\gradlew.bat :composeApp:testDebugUnitTest
```

### Menjalankan Target iOS (macOS)
Kompilasi dan eksekusi target iOS memerlukan **macOS** dan **Xcode**. Buka `iosApp/iosApp.xcodeproj` menggunakan Xcode, pilih simulator atau perangkat iOS, lalu jalankan aplikasi.

---

## Catatan Konfigurasi Build (AGP 9.3.1)

File [gradle.properties](gradle.properties) menyertakan properti berikut:
```properties
android.builtInKotlin=false
android.newDsl=false
```
Konfigurasi ini digunakan agar struktur modul tunggal `:composeApp` dengan `androidTarget()` dan `com.android.application` tetap kompatibel saat dikompilasi menggunakan Android Gradle Plugin `9.3.1`.
