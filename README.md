# LaporKampus

Aplikasi pelaporan fasilitas kampus berbasis **Kotlin Multiplatform (KMP)** dan **Compose Multiplatform** yang menargetkan **Android**, **Desktop (JVM)**, dan **iOS** dari satu basis kode bersama (`composeApp`).

---

## Teknologi & Versi

Berdasarkan konfigurasi pada [gradle/libs.versions.toml](gradle/libs.versions.toml) dan [gradle/wrapper/gradle-wrapper.properties](gradle/wrapper/gradle-wrapper.properties):

| Komponen | Versi |
| --- | --- |
| Kotlin | `2.4.21` |
| Compose Multiplatform | `1.13.0` |
| Android Gradle Plugin (AGP) | `9.3.1` |
| Gradle Wrapper | `9.9.3` |
| `kotlinx-coroutines-core` | `1.10.2` |
| `androidx.activity:activity-compose` | `1.10.1` |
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
│       │   └── data/
│       │       ├── LaporanSumber.kt
│       │       ├── Sumber.kt
│       │       └── MuatAman.kt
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
│       │   └── ModelTest.kt
│       └── desktopTest/kotlin/
│           └── EksperimenTugasTest.kt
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

### 1. Shared UI & `expect` / `actual` Platform
- `Platform.kt` mendeklarasikan `expect fun namaPlatform(): String` dan `fun sapaan(): String`.
- Implementasi per platform:
  - **Android** (`Platform.android.kt`): `"Android ${Build.VERSION.SDK_INT}"`
  - **Desktop** (`Platform.desktop.kt`): `"Desktop JVM"`
  - **iOS** (`Platform.ios.kt`): `UIDevice.currentDevice.systemName()`
- `App.kt` menyediakan `@Composable fun App()` berbasis Material 3 dengan tombol **Cek platform** dan `AnimatedVisibility` untuk menampilkan hasil `sapaan()`.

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

### Menjalankan Unit Test & Eksperimen
```powershell
# Unit test & eksperimen Coroutines/Flow pada Desktop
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
