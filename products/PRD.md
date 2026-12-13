# PRD: Catatin (nama sementara)

Versi 0.1 · 13 Desember 2026 · Status: draft

## 1. Masalah
Orang malas mencatat pengeluaran harian. Mencatat manual butuh niat di setiap transaksi, jadi catatannya cepat bolong lalu ditinggalkan.

## 2. Solusi
Aplikasi Android yang mencatat transaksi dengan usaha sekecil mungkin:
1. **Deteksi notifikasi** dari bank, e-money, dan dompet digital.
2. **OCR struk** dari galeri.

Input manual tetap ada untuk transaksi tunai dan untuk mengoreksi hasil otomatis.

Semua data tersimpan di HP. Tidak ada akun, server, atau sinkronisasi.

## 3. Pengguna
Orang yang sering bayar non-tunai (QRIS, transfer, e-wallet), ingin tahu uangnya ke mana, tapi tidak mau mengetik satu per satu.

## 4. Ukuran keberhasilan
Diukur manual di HP penguji, karena aplikasi tidak mengirim analitik.

| Ukuran | Target MVP |
|---|---|
| Notifikasi transaksi dari sumber yang punya parser khusus, tercatat dengan nominal dan jenis benar | minimal 90% dari contoh asli yang dikumpulkan |
| Struk yang jelas, total terbaca benar | minimal 80% dari 20 foto struk |
| Notifikasi promo yang tercatat sebagai transaksi terkonfirmasi | 0 |
| Waktu mengonfirmasi satu transaksi tertunda | maksimal 2 ketukan jika datanya sudah benar |

## 5. Ruang lingkup MVP

### 5.1 Transaksi
- **F-01** Tambah, ubah, hapus transaksi manual.
- **F-02** Daftar transaksi per bulan, terbaru di atas.
- **F-03** Ringkasan bulan berjalan: total keluar, total masuk, total keluar per kategori.
- **F-04** Kategori tetap: Makan, Transportasi, Belanja, Tagihan, Hiburan, Kesehatan, Pendidikan, Lainnya. Belum bisa dibuat sendiri.

### 5.2 Deteksi notifikasi
- **F-10** Layar penjelasan sebelum izin: apa yang dibaca, apa yang disimpan, bahwa data tidak keluar dari HP. Setelah itu buka pengaturan Akses Notifikasi.
- **F-11** Pengguna memilih aplikasi sumber. Hanya notifikasi dari aplikasi yang dicentang yang dibaca isinya.
- **F-12** Parser khusus untuk sumber utama. Kandidat awal: BCA, Livin' by Mandiri, BRImo, BNI, GoPay, DANA, OVO, ShopeePay. Daftar final mengikuti contoh notifikasi asli yang berhasil dikumpulkan.
- **F-13** Aplikasi lain bisa ditambahkan pengguna dan diproses parser umum (cari nominal Rp/IDR dan kata kunci transaksi). Hasilnya selalu **Perlu dicek**.
- **F-14** Notifikasi promo, OTP, dan info saldo tanpa transaksi diabaikan.
- **F-15** Status koneksi listener terlihat di Pengaturan, dengan tombol untuk memperbaiki izin.

### 5.3 OCR struk
- **F-20** Pilih satu gambar lewat Android Photo Picker (tanpa izin penyimpanan).
- **F-21** Ambil total, tanggal, dan nama toko dengan ML Kit Text Recognition versi bundled.
- **F-22** Hasil selalu tampil di form konfirmasi sebelum disimpan. Field yang tidak terbaca dibiarkan kosong, tidak ditebak.
- **F-23** Gambar struk tidak disalin atau disimpan aplikasi.

### 5.4 Keakuratan
- **F-30** Antrean **Perlu dicek**: konfirmasi, ubah, atau buang.
- **F-31** Posting ulang (package, key notifikasi, dan teks sama dalam 2 menit) tidak dicatat lagi.
- **F-32** Nominal dan jenis sama dalam 10 menit (lintas sumber) ditandai **Mungkin dobel**. Aplikasi tidak menghapus otomatis.
- **F-33** Top up e-wallet dan transfer antar rekening sendiri berjenis **Pindah dana** dan tidak dihitung sebagai pengeluaran atau pemasukan. Jika parser ragu, masuk Perlu dicek.

## 6. Di luar MVP
Sinkronisasi cloud, login, anggaran dan pengingat, grafik lanjutan, kategori kustom, ekspor/backup, baca SMS atau email, PDF e-statement, kunci aplikasi, enkripsi database tambahan, multi mata uang, iOS.

Konsekuensi yang perlu diterima: tanpa ekspor/backup, data hilang kalau aplikasi dihapus atau HP rusak. Ekspor CSV adalah kandidat pertama setelah MVP.

## 7. Alur utama

**Notifikasi**
`notifikasi masuk -> sumber dicentang? -> parser -> bukan transaksi: abaikan`
`-> cek duplikat -> parser khusus, lengkap, tidak mungkin dobel: Terkonfirmasi`
`-> selain itu: Perlu dicek`

**Struk**
`pilih gambar -> OCR -> susun per baris -> ambil total/tanggal/toko -> form konfirmasi -> simpan`

## 8. Model data

`Transaction`

| Field | Tipe | Catatan |
|---|---|---|
| id | Long | auto |
| amount | Long? | rupiah utuh, tanpa desimal; wajib > 0 saat Terkonfirmasi |
| type | EXPENSE, INCOME, TRANSFER | |
| status | PENDING, CONFIRMED, DISCARDED | DISCARDED tidak tampil dan tidak dihitung |
| source | MANUAL, OCR, NOTIFICATION | |
| merchant | String? | |
| category | String | default "Lainnya" |
| occurredAt | Long | epoch millis |
| sourcePackage | String? | khusus notifikasi |
| fingerprint | String? | hash dari package, key notifikasi, dan teks; tidak unik |
| rawText | String? | hanya selama PENDING, dikosongkan setelah dikonfirmasi |
| duplicateOfId | Long? | penanda Mungkin dobel |

Membuang atau menghapus transaksi dari notifikasi mengubah statusnya ke `DISCARDED` (`rawText` dikosongkan), supaya posting ulang tetap dikenali. Batas yang diketahui: dua transaksi asli dengan key dan teks persis sama dalam 2 menit hanya tercatat satu.

Daftar aplikasi sumber yang dicentang cukup disimpan di SharedPreferences.

## 9. Teknis

| Bagian | Pilihan |
|---|---|
| Bahasa | Kotlin, coroutines, Flow |
| JDK | Zulu 21.0.4 |
| SDK | minSdk 33, compileSdk dan targetSdk 37 |
| Build | Gradle Kotlin DSL, version catalog, AGP 9.x (Kotlin built-in) |
| UI | Jetpack Compose, Material 3 |
| Arsitektur | MVVM + clean architecture, satu modul |
| DI | Hilt (KSP) |
| Database | Room 3 (`androidx.room3`, KSP, DAO suspend/Flow) |
| OCR | `com.google.mlkit:text-recognition` (bundled) |

Versi persis ditentukan di M0 dari rilis stabil terbaru di halaman resmi, lalu dikunci di `libs.versions.toml`.

Lapisan:

```
ui/      Compose screen + ViewModel  ->  domain
domain/  model, interface repository, parser, use case (Kotlin murni)
data/    Room, implementasi repository, listener notifikasi, OCR  ->  domain
di/      modul Hilt
```

## 10. Privasi dan keamanan
- **N-01** APK tidak boleh punya izin `INTERNET`. ML Kit mengirim data diagnostik dan pemakaian ke Google ([pernyataan resmi](https://developers.google.com/ml-kit/android-data-disclosure?hl=id)), jadi `INTERNET` dan `ACCESS_NETWORK_STATE` dihapus lewat `tools:node="remove"`. OCR wajib diuji tetap jalan setelahnya.
- **N-02** Backup otomatis dimatikan untuk database dan preferensi (`allowBackup=false` dan `dataExtractionRules`).
- **N-03** Isi notifikasi, hasil OCR, dan nominal tidak boleh ditulis ke Logcat.
- **N-04** Notifikasi dari aplikasi yang tidak dicentang tidak dibaca dan tidak disimpan.

## 11. Risiko

| Risiko | Penanganan |
|---|---|
| Format notifikasi tiap aplikasi berbeda dan bisa berubah | Parser per sumber + tes dengan contoh asli + cadangan Perlu dicek |
| Tidak semua bank mengirim push notification untuk tiap transaksi | Cek dulu di akun sendiri sebelum menjanjikan sumber itu; sisanya lewat struk atau manual |
| APK sideload di Android 13+ tertahan "setelan terbatas" saat minta akses notifikasi | Beri panduan: Info aplikasi > menu titik tiga > Izinkan setelan terbatas (letaknya bisa beda per merek) |
| Android 15+ menyembunyikan isi notifikasi yang dianggap sensitif (misalnya berisi OTP) dari listener pihak ketiga | Terima sebagai batasan; catat sebagai Perlu dicek hanya jika nominal masih ada |
| Sistem HP mematikan listener untuk hemat baterai | `requestRebind`, status di Pengaturan, uji 24 jam di HP asli |
| Kolom struk terbaca terpisah (label "TOTAL" jauh dari angkanya) | Susun baris dari posisi bounding box sebelum parsing |
| Publikasi ke Play Store | Akses notifikasi perlu pengungkapan yang jelas dan persetujuan; cek kebijakan terbaru sebelum rilis |
