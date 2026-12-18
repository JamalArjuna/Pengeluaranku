# Pengeluaranku (Catatin)

Aplikasi pencatat pengeluaran Android yang bekerja sepenuhnya offline. Aplikasi membaca notifikasi transaksi dari aplikasi yang dipilih pengguna, memindai total dan tanggal dari foto struk menggunakan ML Kit versi bundled, serta menyediakan input manual untuk transaksi tunai.

## Masalah

Mencatat setiap pengeluaran secara manual membutuhkan konsistensi tinggi, sehingga pencatatan harian sering terhenti setelah beberapa hari. Banyak transaksi sebenarnya sudah menghasilkan notifikasi dari bank atau dompet digital, atau meninggalkan struk belanja.

Aplikasi ini memindahkan sebagian besar input ke alur otomatis di perangkat:
1. Notifikasi transaksi dari aplikasi sumber yang dicentang ditangkap di latar belakang dan disaring dari promo, OTP, serta info saldo.
2. Foto struk dari galeri dipindai di perangkat untuk mengisi nominal total, tanggal, dan nama toko pada form konfirmasi.
3. Semua data tetap berada di penyimpanan lokal perangkat tanpa akun, server, atau sinkronisasi cloud.

## Tampilan aplikasi (data contoh)

Seluruh nominal, nama toko, dan teks notifikasi pada tangkapan layar di bawah memakai data contoh (`SINTETIS`) di perangkat fisik Android 13 (CPH2343).

| Beranda | Antrean Perlu dicek |
|---|---|
| ![Beranda dengan ringkasan bulanan dan banner perlu dicek](docs/screenshots/beranda.png) | ![Antrean perlu dicek dengan teks asli dan aksi simpan ubah buang](docs/screenshots/perlu-dicek.png) |

| Konfirmasi struk (OCR) | Pengaturan dan sumber notifikasi |
|---|---|
| ![Form konfirmasi struk hasil pembacaan ML Kit](docs/screenshots/konfirmasi-struk.png) | ![Layar pengaturan dengan status pendengar aktif dan pilihan aplikasi sumber](docs/screenshots/pengaturan.png) |

## Arsitektur dan stack teknis

Proyek ini memakai satu modul `app` dengan arsitektur MVVM + clean architecture dan arah dependensi `ui -> domain <- data`:

```text
app/src/main/java/id/jamalarjuna/pengeluaranku/
├── ui/       Screen Jetpack Compose, theme, formatter, dan ViewModel (StateFlow)
├── domain/   Model, interface repository, parser notifikasi/struk, dan use case (Kotlin murni)
├── data/     Entity dan DAO Room 3, repository, NotificationListenerService, dan ML Kit OCR
└── di/       Modul Hilt untuk wiring database, listener, dan OCR
```

Lapisan `domain/` tidak mengimpor kelas `android.*`, `androidx.*`, atau `javax.inject.*`, sehingga seluruh logika parser rupiah, parser notifikasi, penyusun baris bounding box, dan parser struk dapat diuji sebagai unit test JVM biasa.

| Bagian | Pilihan dan versi (`gradle/libs.versions.toml`) |
|---|---|
| Bahasa dan SDK | Kotlin 2.4.21, minSdk 33, compileSdk / targetSdk 37 |
| Build | AGP 9.5.3, Gradle Kotlin DSL, R8 full mode (`isMinifyEnabled = true`, `isShrinkResources = true`) |
| UI | Jetpack Compose BOM 2026.09.00, Material 3, palet tetap terang dan gelap dari `DESIGN.md` |
| DI | Hilt 2.61 dengan KSP 2.3.15 |
| Penyimpanan lokal | Room 3.0.3 (`androidx.room3.*`, SQLite driver) dan SharedPreferences |
| OCR di perangkat | `com.google.mlkit:text-recognition:16.0.1` (model Latin bundled, tanpa unduhan jaringan) |

## Privasi dan izin

Hasil pemeriksaan manifest APK debug dan release (`apkanalyzer manifest permissions`) tidak memuat izin jaringan, penyimpanan, kamera, SMS, maupun daftar seluruh paket:

- Tidak ada izin `INTERNET` dan `ACCESS_NETWORK_STATE` (dihapus eksplisit dengan `tools:node="remove"`, termasuk izin bawaan dependensi ML Kit).
- Backup otomatis dan transfer data cloud dimatikan (`android:allowBackup="false"` dan `data_extraction_rules.xml` mengecualikan `database` serta `sharedpref`).
- Memilih foto struk memakai Android Photo Picker (`PickVisualMedia`), tanpa izin baca galeri dan tanpa menyalin foto struk ke direktori aplikasi.
- Daftar aplikasi sumber hanya mengambil aplikasi peluncur lewat `<queries>` intent `MAIN` / `LAUNCHER`, tanpa `QUERY_ALL_PACKAGES`.
- Isi notifikasi dari aplikasi yang tidak dicentang tidak pernah dibaca; `rawText` hanya disimpan saat transaksi berstatus `PENDING` dan langsung dihapus setelah dikonfirmasi atau dibuang.
- Aplikasi tidak menulis isi notifikasi, hasil teks OCR, maupun nominal ke Logcat.

## Panduan izin akses notifikasi (Android 13+)

Agar deteksi notifikasi berjalan:

1. Buka **Pengaturan** di kanan atas Beranda, lalu ketuk **Atur izin notifikasi** untuk membaca ringkasan data yang diakses.
2. Ketuk **Buka Akses Notifikasi** dan aktifkan izin untuk **Pembaca Notifikasi Pengeluaranku**.
3. Jika izin tampil terkunci atau abu-abu pada Android 13+ karena APK dipasang di luar Play Store (sideload):
   - Kembali ke layar penjelasan izin, ketuk **Buka Info Aplikasi** (atau buka Setelan Android > Aplikasi > Pengeluaranku).
   - Ketuk menu titik tiga di pojok kanan atas layar Info Aplikasi, lalu pilih **Izinkan setelan terbatas**.
   - Kembali ke menu **Akses Notifikasi** dan aktifkan izin listener.
4. Centang aplikasi keuangan atau sumber notifikasi yang ingin dibaca di bagian **Aplikasi sumber**.
5. Pada perangkat dengan penghemat baterai ketat (seperti ColorOS, MIUI, atau OneUI), kecualikan aplikasi dari penghentian latar belakang agar sistem tidak memutus layanan `NotificationListenerService`.

## Hasil pengujian dan ketercapaian target MVP

Evaluasi di bawah mencatat hasil nyata dari pengujian otomatis, 5 struk asli yang tersedia, dan pengujian APK release R8 di perangkat fisik CPH2343 (Android 13):

| Ukuran keberhasilan | Target MVP | Hasil nyata |
|---|---|---|
| Notifikasi transaksi dengan parser khusus | Minimal 90% dari contoh asli yang dikumpulkan | Belum tercapai. Belum ada contoh notifikasi asli yang dikumpulkan di `products/notifications.md`, sehingga parser khusus bank atau e-wallet belum dibuat. Parser umum teruji 8/8 pada contoh `SINTETIS` dan uji debug `com.android.shell`. |
| Struk yang jelas, total terbaca benar | Minimal 80% dari 20 foto struk | 4/5 (80%) pada 5 foto struk asli (`struk2`, `struk3`, `struk4`, `struk 5`); target sampel 20 foto belum tercapai. Satu foto resolusi rendah (`struk1`, 30 KB) terbaca `Rp38.0U` oleh ML Kit dan aman dikembalikan `null` untuk input manual; tanggal terbaca tepat pada 5/5 struk. |
| Notifikasi promo tercatat sebagai transaksi terkonfirmasi | 0 | 0 pada seluruh uji unit dan uji perangkat. Promo, OTP, dan info saldo diabaikan parser, dan hasil parser umum selalu berstatus `PENDING`. |
| Konfirmasi satu transaksi tertunda | Maksimal 2 ketukan jika data sudah benar | Tercapai (2 ketukan): ketukan 1 membuka antrean dari banner Beranda, ketukan 2 mengetuk tombol **Simpan**. |
| Uji APK release (R8) di HP fisik | Alur M2, M4, M5, M6 berjalan dan 0 kebocoran Logcat | Lolos untuk M2 (CRUD + tahan `force-stop`), M4 (status listener aktif, shell debug diblokir di release), M6 (Photo Picker + ML Kit OCR offline di bawah R8), dan audit Logcat N-03. Uji ketahanan listener 24 jam pemakaian harian masih perlu dijalankan penguji di HP fisik. |

Catatan R8 release: pengujian awal di APK release menemukan bahwa R8 full mode pada AGP 9.5.3 menghapus konstruktor tanpa argumen milik `ComponentRegistrar` ML Kit, yang membuat OCR gagal di build release meski lulus di debug. Penambahan aturan `-keepclassmembers` di `app/proguard-rules.pro` memperbaiki masalah ini dan sudah diverifikasi ulang di perangkat.

## Batasan yang diketahui

- **Tanpa ekspor atau backup**: data transaksi berada hanya di database lokal; menghapus aplikasi akan menghapus catatan transaksi.
- **Semua aplikasi sumber masuk Perlu dicek**: karena belum ada contoh notifikasi asli terverifikasi, semua notifikasi transaksi saat ini diproses oleh parser umum dan masuk antrean **Perlu dicek** sebelum dihitung ke ringkasan.
- **Pembatasan sistem Android 15+ dan penghemat baterai OEM**: Android 15+ dapat menyembunyikan isi notifikasi sensitif dari listener pihak ketiga, dan sistem hemat baterai pabrikan dapat menunda atau memutus pengikatan ulang listener.
- **Akurasi OCR**: ML Kit berjalan offline pada baris teks dan bounding box untuk mencari total, tanggal, serta nama toko. Foto beresolusi terlalu rendah atau buram dapat menghasilkan total kosong, dan aplikasi belum membaca rincian item satu per satu.
- **Deteksi posting ulang 2 menit**: dua transaksi asli terpisah dengan package, key notifikasi, dan teks yang persis sama dalam rentang 2 menit hanya dicatat satu kali.

## Build dan verifikasi

Persyaratan: JDK 21 dan Android SDK (compileSdk 37).

Menjalankan build debug, seluruh unit test JVM, dan lint:

```bash
./gradlew assembleDebug testDebugUnitTest lintDebug
```

Menjalankan instrumented test pada perangkat terhubung:

```bash
./gradlew connectedDebugAndroidTest
```

Membangun APK release dengan R8 aktif (secara default memakai debug signing jika konfigurasi release tidak disetel agar mudah diuji lokal):

```bash
./gradlew assembleRelease
```

Untuk menandatangani build release dengan keystore sendiri tanpa menaruh rahasia di git, isi variabel berikut di `local.properties` atau environment variables (`local.properties`, `*.jks`, dan `*.keystore` diabaikan oleh `.gitignore`):

```properties
RELEASE_STORE_FILE=path/ke/keystore.jks
RELEASE_STORE_PASSWORD=password_keystore
RELEASE_KEY_ALIAS=alias_key
RELEASE_KEY_PASSWORD=password_key
```

Memeriksa izin manifest akhir dan status `debuggable` APK release:

```bash
apkanalyzer manifest permissions app/build/outputs/apk/release/app-release.apk
apkanalyzer manifest debuggable app/build/outputs/apk/release/app-release.apk
```
