# Milestone

Aturan: satu sesi agen mengerjakan **satu** milestone. Selesai berarti semua kriteria lolos dan ada buktinya. Status hanya diubah setelah kamu menyetujui.

| # | Milestone | Bergantung pada | Status |
|---|---|---|---|
| M0 | Fondasi proyek | - | [ ] |
| M1 | Data dan domain | M0 | [ ] |
| M2 | Transaksi manual dan ringkasan | M1 | [ ] |
| M3 | Parser notifikasi | M1 + contoh asli | [ ] |
| M4 | Listener dan pilihan sumber | M2, M3 | [ ] |
| M5 | Antrean Perlu dicek dan duplikat | M4 | [ ] |
| M6 | OCR struk | M2 | [ ] |
| M7 | Uji di HP asli dan rilis portofolio | M5, M6 | [ ] |

## Tugas kamu sebelum M3
Kumpulkan notifikasi asli ke `samples/notifications.md`. Ganti nama, nomor rekening, dan saldo dengan data palsu, tapi **jangan ubah susunan kalimat dan format angkanya**. Jangan commit teks yang belum disamarkan.

```
app: (nama aplikasi)
package: (cek dengan: adb shell pm list packages)
judul:
isi:
harapan: nominal=25000, jenis=EXPENSE
```

Minimal per sumber: 1 uang keluar, 1 uang masuk (jika ada), dan 1 promo. Untuk M6, siapkan 20 foto struk.

---

## M0. Fondasi proyek
**Kerjakan**
- Proyek Compose, package `id.jamalarjuna.catatin`, minSdk 33, target/compileSdk 37.
- `libs.versions.toml` dengan versi stabil terbaru; Hilt, KSP, Room 3 plugin.
- Folder `ui/ domain/ data/ di/`, tema terang dan gelap dari `DESIGN.md`.
- Izin jaringan dihapus di manifest, backup dimatikan (N-01, N-02).

**Jangan kerjakan:** entity, layar fitur, listener, ML Kit.

**Selesai jika**
- `./gradlew assembleDebug testDebugUnitTest lintDebug` lolos.
- Aplikasi terbuka menampilkan satu layar kosong bertema.
- `apkanalyzer manifest permissions app/build/outputs/apk/debug/app-debug.apk` tidak memuat `INTERNET`.

## M1. Data dan domain
**Kerjakan:** model domain, interface `TransactionRepository`, entity, DAO, database, implementasi repository, modul Hilt (PRD bagian 8). Ekspor skema Room.

**Jangan kerjakan:** UI, parser.

**Selesai jika**
- Tes lolos untuk: simpan, ubah, hapus, total bulanan mengabaikan TRANSFER, PENDING, dan DISCARDED, fingerprint sama dalam 2 menit dikenali sebagai posting ulang.
- Tidak ada `import android` atau `import androidx` di `domain/`.

## M2. Transaksi manual dan ringkasan (F-01 s.d. F-04)
**Kerjakan:** Beranda (ringkasan + daftar per bulan), form tambah/ubah, hapus dengan konfirmasi, keadaan kosong.

**Jangan kerjakan:** grafik, notifikasi, OCR.

**Selesai jika**
- CRUD berjalan dan data bertahan setelah aplikasi ditutup paksa.
- Nominal kosong atau 0 ditolak dengan pesan jelas.
- Layar tetap terpakai pada ukuran font 200% dan mode gelap.
- Laporan Delivery Gate anti-slop dilampirkan.

## M3. Parser notifikasi (F-12 s.d. F-14, F-33)
**Kerjakan:** fungsi Kotlin murni di `domain/` yang menerima package, judul, isi dan mengembalikan hasil parse atau `null`. Parser khusus hanya untuk sumber yang ada contohnya, plus parser umum.

**Jangan kerjakan:** service Android, penyimpanan, UI.

**Selesai jika**
- Setiap contoh di `samples/notifications.md` punya tes, dan semua lolos.
- Tes format nominal: `Rp25.000`, `Rp 25.000,00`, `IDR 25,000.00`, `Rp1.250.000`.
- Tes negatif: promo "Diskon s.d. Rp50.000", OTP, info saldo menghasilkan `null`.
- Data buatan diberi label `SINTETIS` dan tidak dihitung sebagai bukti dukungan suatu bank.

## M4. Listener dan pilihan sumber (F-10, F-11, F-13, F-15, F-31, N-04)
**Kerjakan**
- `NotificationListenerService` dengan `@AndroidEntryPoint`; cek package **sebelum** membaca teks.
- Abaikan group summary dan notifikasi ongoing. Baca title, text, big text.
- Use case: parse, buat fingerprint, simpan.
- Layar penjelasan izin, daftar sumber, status listener. Daftar aplikasi lain lewat `<queries>` intent launcher, **tanpa** `QUERY_ALL_PACKAGES`.

**Jangan kerjakan:** layar Perlu dicek, deteksi dobel lintas sumber.

**Selesai jika**
- Di build debug, `adb shell "cmd notification post -S bigtext -t 'Uji' uji1 'Pembayaran Rp25.000 berhasil'"` menghasilkan satu transaksi PENDING (package `com.android.shell` hanya diizinkan di debug).
- Memposting ulang notifikasi yang sama dalam 2 menit tidak menambah baris.
- Aplikasi yang tidak dicentang tidak menghasilkan apa pun.
- Listener tetap jalan setelah HP di-restart.

## M5. Antrean Perlu dicek dan duplikat (F-30, F-32, F-33)
**Kerjakan:** daftar PENDING di Beranda, konfirmasi/ubah/buang, penanda Mungkin dobel, penghapusan `rawText` setelah konfirmasi.

**Jangan kerjakan:** OCR, notifikasi balasan dari aplikasi.

**Selesai jika**
- Transaksi lengkap bisa dikonfirmasi maksimal 2 ketukan.
- Tes: dua sumber dengan nominal dan jenis sama berjarak 9 menit ditandai; 11 menit tidak.
- Yang dibuang tidak muncul lagi saat notifikasinya diposting ulang dalam 2 menit.

## M6. OCR struk (F-20 s.d. F-23)
**Kerjakan:** Photo Picker, ML Kit bundled di `data/`, penyusunan baris dari bounding box, parser struk di `domain/`, form konfirmasi (pakai ulang form M2).

**Jangan kerjakan:** kamera di dalam aplikasi, baca item satu per satu, PDF.

**Selesai jika**
- Tes parser: memilih `TOTAL`/`GRAND TOTAL`/`TOTAL BAYAR`, bukan `SUBTOTAL`, `TUNAI`, atau `KEMBALI`.
- Akurasi total pada 20 struk dicatat apa adanya (target minimal 80%).
- Mode pesawat: OCR jalan sejak pemakaian pertama.
- APK tetap tanpa izin `INTERNET` setelah ML Kit ditambahkan.

## M7. Uji di HP asli dan rilis portofolio
**Kerjakan:** uji listener 24 jam di HP fisik, build release dengan R8, perbaikan bug yang ditemukan, `README.md` (masalah, arsitektur, screenshot dengan data contoh, batasan, panduan izin).

**Jangan kerjakan:** fitur baru.

**Selesai jika**
- APK release terpasang dan alur M2, M4, M5, M6 lolos.
- Tabel keberhasilan di PRD bagian 4 diisi dengan hasil nyata, termasuk yang tidak tercapai.
- Tidak ada data transaksi di Logcat (N-03).
