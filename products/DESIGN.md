# DESIGN.md

Arah UI Catatin. Ini usulan awal, silakan diubah. anti-slop menyaring, file ini yang memberi arah.

## Karakter
Seperti buku kas yang rapi: tenang, padat, mudah dipindai. Angka adalah isi utama. Bukan dashboard fintech yang ramai.

## Warna
Palet tetap (tanpa dynamic color). Kontras teks terhadap latar minimal 4.5:1.

| Peran | Terang | Gelap |
|---|---|---|
| background / surface | #FAFAF7 | #121412 |
| teks utama | #1B1C1A | #E6E8E3 |
| teks sekunder | #575A54 | #A9ADA4 |
| primary (aksi) | #0B6B53 | #6FCFAE |
| onPrimary | #FFFFFF | #00382A |
| pengeluaran / error | #A63A2B | #F0917F |
| perlu dicek | #8A5A00 | #E5B567 |

Pemasukan memakai primary. Arti tidak boleh hanya lewat warna: selalu sertakan tanda `+` / `-` atau label.

## Tipografi
Font sistem. Total bulanan `headlineLarge`, baris transaksi `bodyLarge`, keterangan `bodySmall`. Semua nominal memakai angka tabular (`fontFeatureSettings = "tnum"`), rata kanan. Format `Rp25.000`.

## Bentuk dan jarak
- Kelipatan 4dp; margin layar 16dp.
- Sudut 8dp.
- Daftar dipisah garis tipis dan judul tanggal. Jangan membungkus tiap baris dengan card.
- Tanpa gradien, glassmorphism, ilustrasi dekoratif, atau emoji sebagai ikon.
- Target sentuh minimal 48dp.

## Layar
1. **Beranda:** total keluar bulan ini, total masuk, baris "3 perlu dicek" (hanya jika ada), daftar transaksi, tombol Tambah.
2. **Form transaksi:** nominal paling atas dengan keyboard angka. Dipakai juga untuk hasil struk.
3. **Perlu dicek:** nominal, sumber, teks asli, tombol Simpan / Ubah / Buang.
4. **Pengaturan:** status akses notifikasi, daftar sumber, penjelasan privasi.

Navigasi cukup dari Beranda; belum perlu bottom bar.

## Teks
Bahasa Indonesia sehari-hari, pendek, tanpa hiperbola.
- Kosong: "Belum ada transaksi bulan ini. Tambah manual atau pilih foto struk."
- Izin: "Catatin membaca notifikasi dari aplikasi yang kamu pilih untuk mencatat transaksi. Datanya disimpan di HP ini dan tidak dikirim ke mana pun."
- Struk gagal: "Total tidak terbaca. Isi nominalnya di bawah."

Setiap layar punya keadaan kosong, memuat, dan gagal jika relevan.
