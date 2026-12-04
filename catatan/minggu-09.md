# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan

Saya mengisi pesan ketiga exception domain (`PeminjamanBentrokException`,
`KuotaHabisException`, `StatusTidakSahException`) agar menyebut data yang gagal, lalu
mengimplementasikan `Peminjaman.ubahStatus` dan `JadwalPeminjaman.ajukan`. Saya menambahkan
`StatusJadwalTest` di folder `mahasiswa/` untuk membuktikan keputusan saya tentang status
DITOLAK/DIBATALKAN dan perhitungan kuota. Keputusan itu saya catat di `docs/asumsi.md` A-02.
Seluruh tes minggu 1 sampai 9 saya jalankan melalui `.\scripts\uji.ps1 -Minggu 9` dan lulus.

## Keputusan desain

- **`ubahStatus` memvalidasi lebih dulu, baru mengubah field.** Tabel perpindahan sah ditulis
  sebagai `switch` pada status asal. Jika perpindahan tidak ada di tabel (termasuk status yang
  sama, misalnya DIAJUKAN ke DIAJUKAN), `StatusTidakSahException` dilempar sebelum `this.status`
  disentuh, sehingga status lama tetap konsisten. Pesannya berbentuk
  `Perpindahan status tidak sah: ASAL -> TUJUAN`.
- **Exception membawa data, bukan hanya kalimat umum.** `PeminjamanBentrokException` menerima
  kode aset, `KuotaHabisException` menerima id peminjam dan angka kuota, sedangkan
  `StatusTidakSahException` menerima status asal dan tujuan. Dengan begitu pesan selalu memuat
  informasi yang dibutuhkan tanpa bergantung pada pemanggil.
- **`ajukan` memeriksa bentrok lebih dulu, lalu kuota laptop.** Kedua pemeriksaan dilakukan
  sebelum `daftar.add`, sehingga kegagalan apa pun tidak mengubah jadwal. Kuota hanya diperiksa
  jika aset yang diajukan adalah `Laptop`; ruang dan alat lab tidak terpengaruh.
- **Kuota dihitung dari laptop aktif milik peminjam yang sama.** Yang dihitung hanya status
  DISETUJUI dan DIPINJAM. Peminjaman DIAJUKAN, DITOLAK, DIBATALKAN, TERLAMBAT, dan DIKEMBALIKAN
  tidak menambah hitungan kuota.
- **Keputusan A-02: DIAJUKAN tetap menempati jadwal tetapi tidak dihitung kuota; DITOLAK dan
  DIBATALKAN melepas jadwal dan tidak dihitung kuota.** Pengajuan yang belum disetujui perlu
  mengunci slot agar tidak ada dua pengajuan yang sama-sama menunggu persetujuan, tetapi belum
  memakai kuota fisik. Pengajuan yang ditolak/dibatalkan tidak akan pernah menjadi peminjaman
  aktif, jadi slotnya harus bisa dipakai peminjam lain. Implementasinya, `bentrok` melewati
  peminjaman berstatus DITOLAK atau DIBATALKAN.

## Kendala

Kendala utama adalah memisahkan dua makna "aktif": aktif untuk menempati jadwal dan aktif untuk
menghitung kuota. Saya memecahnya menjadi dua aturan terpisah agar tidak ada satu filter status
yang dipakai untuk keduanya. Kendala kedua, `Peminjam` adalah record sehingga akses id memakai
`peminjam.id()`, bukan `getId()`; hal ini terlihat saat kompilasi tes dan langsung saya perbaiki.
Seperti minggu sebelumnya, `minggu-aktif.txt` masih berisi 6, jadi saya menjalankan
`.\scripts\uji.ps1 -Minggu 9` agar tes `week9` ikut dijalankan. Setelah semua tes lulus, perubahan
saya commit dengan format `minggu-09: ringkasan`.

## Penggunaan AI

- Alat yang dipakai: Big Pickle (OpenCode), Java 21, dan Maven.
- Bagian yang dibantu AI: draf konstruktor ketiga exception, `Peminjaman.ubahStatus`,
  `JadwalPeminjaman.ajukan`, `StatusJadwalTest`, serta penyusunan catatan ini.
- Prompt utama:
  1. "Kerjakan tanpa commit Minggu 9: Exception Handling. Isi konstruktor exception, implementasi
     `ubahStatus` dan `ajukan`, tentukan perilaku DIAJUKAN/DITOLAK/DIBATALKAN terhadap kuota dan
     jadwal, lalu buat tesnya di folder mahasiswa."
  2. "Pastikan pesan exception tidak mengandung TODO, status tidak berubah saat perpindahan
     ditolak, dan jadwal tidak berubah saat `ajukan` gagal."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: saya menetapkan sendiri bahwa DITOLAK
  dan DIBATALKAN **melepas** jadwal, bukan tetap mengunci slot, karena pengajuan yang sudah mati
  tidak boleh menghalangi peminjam lain. Saya juga memilih memeriksa bentrok sebelum kuota agar
  pesan kegagalan lebih spesifik ketika kedua masalah muncul bersamaan. Pemeriksaan kuota saya
  batasi dengan `instanceof Laptop`, bukan memakai `getJenis()`, supaya aturan "hanya laptop"
  terlihat langsung di metodenya.
- Satu hal yang saya pahami lebih baik sekarang: menjaga konsistensi objek lebih mudah jika
  validasi dilakukan sebelum mutasi, dan exception yang membawa data (aset/peminjam/status)
  membuat pesan error konsisten tanpa duplikasi format di banyak tempat.
