# Pengeluaranku

Aplikasi pencatatan keuangan berbasis Android yang bekerja secara Offline-first Application. Aplikasi ini membaca notifikasi transaksi dari aplikasi yang dipilih pengguna, memindai total pengeluaran dan tanggal dari foto struk menggunakan ML Kit, serta menyediakan input manual untuk transaksi tunai.

## Masalah
Mencatat setiap pengeluaran secara manual merupakan hal yang membosankan dan orang orang terkadang lupa untuk mencatat pengeluaran mereka, padahal pengeluaran uang merupakan hal yang penting untuk mengetahui agar tidak terjadi financial leak.

Aplikasi ini memindahkan sebagian besar input menjadi otomatis:
1. Notifikasi transaksi dari aplikasi sumber yang dicentang ditangkap di latar belakang dan disaring dari promo, OTP, serta info saldo.
2. Foto struk dari galeri dipindai di perangkat untuk mengisi nominal total, tanggal, dan nama toko pada form konfirmasi.
3. Semua data tetap berada di penyimpanan lokal perangkat tanpa akun, server, atau sinkronisasi cloud agar menjaga privasi user.

## Tampilan aplikasi (data contoh)

Seluruh nominal, nama toko, dan teks notifikasi pada tangkapan layar di bawah memakai data contoh (`SINTETIS`) 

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


| Bagian | Pilihan dan versi (`gradle/libs.versions.toml`) |
|---|---|
| Bahasa dan SDK | Kotlin 2.4.21, minSdk 33, compileSdk / targetSdk 37 |
| Build | AGP 9.5.3, Gradle Kotlin DSL  |
| UI | Jetpack Compose dan Material 3 |
| DI | Hilt 2.61 dengan KSP 2.3.15 |
| Penyimpanan lokal | Room 3.0.3 (`androidx.room3.*`, SQLite driver) dan SharedPreferences |
| OCR di perangkat | `com.google.mlkit:text-recognition:16.0.1`  |

## Privasi dan izin

- Tidak ada izin `INTERNET` dan `ACCESS_NETWORK_STATE`.
- Backup otomatis dan transfer data cloud dimatikan mengecualikan `database` serta `sharedpref`).
- Memilih foto struk memakai Android Photo Picker (`PickVisualMedia`), tanpa izin baca galeri dan tanpa menyalin foto struk ke direktori aplikasi.
- Daftar aplikasi sumber notifikasi hanya mengambil aplikasi yang sudah disetujui.
- Isi notifikasi dari aplikasi yang tidak dicentang tidak pernah dibaca.
- Aplikasi tidak menulis isi notifikasi, hasil teks OCR, maupun nominal ke dalam Log.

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
