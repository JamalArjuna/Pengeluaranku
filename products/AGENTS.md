# AGENTS.md

Catatin: pencatat pengeluaran Android, offline, dengan deteksi notifikasi dan OCR struk.

Baca sebelum bekerja: `PRD.md` (apa yang dibuat), `MILESTONES.md` (urutan dan kriteria selesai), `DESIGN.md` (arah UI).

## 1. Scope (paling penting)
- Kerjakan **hanya satu milestone**, yaitu yang disebut pengguna. Kalau tidak disebut, tanyakan.
- Jangan menyentuh milestone lain, termasuk "sekalian disiapkan".
- Bagian "Jangan kerjakan" di milestone bersifat mengikat.
- Menemukan bug atau ide di luar scope: tulis di laporan, jangan dikerjakan.
- Kalau PRD ambigu, bertentangan, atau butuh keputusan produk: berhenti dan tanya.
- Selesai satu milestone: lapor, lalu **berhenti**. Lanjut hanya setelah pengguna bilang lanjut.

## 2. Skill wajib
- **Ponytail** untuk semua pekerjaan kode.
- **anti-slop** mode `during` untuk semua pekerjaan UI dan teks: `antislop`, `antislop-ui`, `antislop-human`, `antislop-copywriting`. Tutup dengan laporan Delivery Gate. Arah visual dari `DESIGN.md`. Aturan yang khusus web diterapkan sesuai prinsipnya di Compose.
- Di awal sesi, baca `SKILL.md` skill di atas. Jangan hanya mengandalkan pemicu otomatis.
- Kalau skill tidak tersedia, bilang terus terang. Jangan mengaku sudah memakainya.

Ringkasan Ponytail (cadangan kalau skill gagal dimuat), pakai anak tangga pertama yang cukup:
1. Perlu ada? 2. Sudah ada di codebase? 3. Ada di stdlib atau platform Android? 4. Ada di dependensi terpasang? 5. Bisa satu baris yang tetap terbaca? 6. Baru tulis kode minimum.

Tidak boleh dipangkas: validasi input, penanganan error yang mencegah data hilang, keamanan, aksesibilitas, dan apa pun yang diminta pengguna.

## 3. Arsitektur
MVVM + clean architecture ini **permintaan eksplisit**, jadi Ponytail tidak boleh menghapus lapisannya. Di dalam lapisan, tetap seminimal mungkin.

- Satu modul `app`. Package: `ui/`, `domain/`, `data/`, `di/`.
- Arah dependensi: `ui -> domain <- data`. `domain/` Kotlin murni, tanpa `android.*` atau `androidx.*`.
- ViewModel mengekspos `StateFlow` berisi satu UI state. Composable tidak memanggil DAO atau repository.
- Interface repository di `domain/`, implementasi di `data/`.
- Use case hanya jika ada logika nyata (misalnya proses notifikasi). CRUD biasa: ViewModel langsung ke repository.
- Mapper hanya antara entity Room dan model domain.

## 4. Stack
- JDK 21, minSdk 33, target/compileSdk 37, Gradle Kotlin DSL, `libs.versions.toml`.
- AGP 9 sudah memuat Kotlin: jangan pasang plugin `org.jetbrains.kotlin.android` (plugin Compose `org.jetbrains.kotlin.plugin.compose` tetap dipasang).
- Room **3**: artefak `androidx.room3:*`, import `androidx.room3.*`, KSP, DAO `suspend` atau `Flow`. Jangan memakai contoh Room 2 (`androidx.room`).
- Hilt dengan KSP, bukan kapt.
- Cek dokumentasi resmi untuk versi dan API. Jangan menebak.
- Dependensi baru di luar PRD bagian 9: minta izin dulu, sebutkan alasannya.

## 5. Larangan keras
- Menambah izin `INTERNET`, analitik, crash reporter, atau SDK yang mengirim data.
- Menulis isi notifikasi, teks OCR, atau nominal ke log.
- Membaca teks notifikasi dari package yang tidak dicentang.
- `QUERY_ALL_PACKAGES`, izin SMS, izin penyimpanan.
- Commit data pribadi asli, keystore, atau `local.properties`.
- Mengarang format notifikasi bank atau nama package lalu menganggapnya asli. Data buatan diberi label `SINTETIS`.
- Menghapus atau mengubah tes supaya lolos.
- Migrasi database destruktif tanpa persetujuan.

## 6. Verifikasi
```
./gradlew assembleDebug testDebugUnitTest lintDebug
apkanalyzer manifest permissions app/build/outputs/apk/debug/app-debug.apk
```
Logika dengan percabangan, parser, atau uang wajib punya tes. Yang hanya bisa diuji di HP (listener, izin, Photo Picker): tulis langkah ujinya dan tandai **belum diuji** kalau kamu tidak menjalankannya.

## 7. Format laporan
```
Milestone: Mx
Selesai: ...
Kriteria: tiap butir, lolos / gagal / belum diuji, dengan buktinya
File berubah: ...
Dilewati / risiko: ...
Delivery Gate anti-slop: (milestone UI)
```
Jangan commit atau push kecuali diminta.

## 8. Setup Antigravity (dilakukan pengguna)
- `AGENTS.md` ini diletakkan di root workspace, otomatis aktif di setiap sesi.
- Ponytail sudah terpasang.
- anti-slop (butuh Node.js 20.12+), jalankan di root proyek, pilih **Antigravity** dan pasang untuk proyek ini:
```
npx antislop-ai
npx antislop-ai --mode during
```
Skill masuk ke `.agents/skills/`. Installer juga menulis penunjuk ke `AGENTS.md`, jadi cek isi file ini tidak tertimpa.