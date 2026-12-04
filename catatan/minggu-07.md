# Catatan Minggu 07: Koleksi

## Yang saya kerjakan

Saya melengkapi empat method di `JadwalPeminjaman`, yaitu `bentrok`, `semuaUrutMulai`,
`perAset`, dan `hapus`. Saya juga mengganti tes contoh di
`core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/BatasBentrokTest.java` dengan lima tes
yang membuktikan keputusan saya tentang batas waktu. Keputusan itu saya catat di
`docs/asumsi.md` A-01. Setelah itu saya menjalankan seluruh tes minggu 1 sampai 7 melalui
`.\scripts\uji.ps1 -Minggu 7` (minggu aktif masih 6, jadi nomor minggu saya sebutkan eksplisit).

## Keputusan desain

- **Struktur data internal: satu `List<Peminjaman>` sebagai sumber kebenaran.** `tambah`,
  `hapus`, dan `semuaUrutMulai` bekerja pada daftar yang sama, sehingga tidak ada dua struktur
  yang harus disinkronkan. `List` saya pilih karena koleksi ini perlu mempertahankan urutan
  pemasukan, mengizinkan objek dengan id berbeda, dan tidak membutuhkan pencarian berdasarkan
  kunci saat menambah.
- **`Map` hanya dibentuk saat `perAset()` dipanggil.** Hasilnya
  `Map<String, List<Peminjaman>>` dengan `TreeMap`, sehingga kunci kode aset selalu terurut dan
  hasilnya mudah diprediksi. Saya tidak menyimpan `Map` sebagai field karena data bisa berubah
  lewat `tambah`/`hapus`; membentuknya ulang dari `List` lebih sederhana dan tidak pernah basi.
- **Tidak memakai `Set`.** Belum ada kebutuhan menjamin id unik atau mengecek keanggotaan dengan
  cepat. Menambah `Set<String>` untuk id justru menuntut sinkronisasi tambahan dengan `List`,
  sementara `hapus` cukup memakai `removeIf`. Kalau nanti id dijamin unik dan `hapus` sering
  dipanggil, `Set` bisa ditambahkan sebagai indeks.
- **`semuaUrutMulai` memakai `Comparator.comparing(Peminjaman::getMulai)` pada salinan
  `ArrayList`.** Daftar asli tidak ikut terurut, jadi urutan internal tetap sesuai pemasukan.
  Saya tidak menambahkan pembanding kedua berdasarkan id karena `List.sort` bersifat stabil:
  peminjaman dengan waktu mulai sama tetap mengikuti urutan pemasukan.
- **Batas waktu: interval setengah terbuka `[mulai, selesai)`.** Peminjaman 09:00-11:00 dan
  11:00-13:00 pada aset yang sama tidak bentrok karena tidak ada durasi yang benar-benar
  bertumpang tindih. Implementasinya memakai perbandingan ketat
  `baru.mulai < existing.selesai && existing.mulai < baru.selesai`. Alasan lengkap ada di
  `docs/asumsi.md` A-01.
- **Bentrok membandingkan kode aset, bukan identitas objek.** Dua objek `Ruang` berbeda dengan
  kode yang sama dianggap aset yang sama. Peminjaman yang sedang diperiksa juga dilewati bila
  objeknya sudah ada di daftar, supaya tidak dianggap bentrok dengan dirinya sendiri.

## Kendala

Kendala utama adalah menentukan arti "bentrok" tepat di detik ketika satu peminjaman selesai dan
peminjaman lain mulai. Saya memilih interval setengah terbuka karena pada saat itu aset sudah
bebas, lalu saya menuliskannya sebagai tes agar keputusan tidak hanya menjadi asumsi di kepala.
Kendala kedua adalah `minggu-aktif.txt` masih berisi 6, sehingga `.\scripts\uji.ps1` tanpa
argumen belum menjalankan `week7`; saya menjalankannya dengan `-Minggu 7` agar tes minggu ini ikut
diperiksa. Sesuai permintaan, semua perubahan dibiarkan belum di-commit.

## Penggunaan AI

- Alat yang dipakai: claude, Java 21, dan Maven.
- Bagian yang dibantu AI: draf implementasi `bentrok`.
- Prompt utama:
  1. "bantu saya pahami minggu-07: Koleksi. Implementasikan `bentrok`, `semuaUrutMulai`,
     `perAset`, `hapus`, tentukan perilaku batas waktu dan tulis tesnya di
     `mahasiswa/BatasBentrokTest.java`, lalu jelaskan struktur data internal di catatan."
  2. "Periksa `Minggu07JadwalTest`, `TestSupport`, dan model `Peminjaman`; pastikan implementasi
     sesuai aturan pasti dan jalankan tes minggu 7."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: saya menetapkan sendiri bahwa batas
  waktu yang bersentuhan tidak bentrok dan meminta implementasi mengikuti keputusan itu,
  bukan membiarkan AI memilih diam-diam. Saya juga menolak menyimpan `Map` atau `Set` permanen
  sebagai field karena akan menduplikasi data dan menyulitkan `tambah`/`hapus`; cukup `List`
  sebagai sumber kebenaran. Pengurutan sekunder berdasarkan id juga saya tolak agar urutan
  peminjaman dengan waktu mulai sama tetap stabil sesuai urutan pemasukan.
- Satu hal yang saya pahami lebih baik sekarang: `List.sort` yang stabil membuat pengurutan
  berdasarkan satu kunci tetap aman untuk data yang kuncinya sama, dan interval setengah terbuka
  lebih tepat daripada membandingkan "selesai <= mulai" tanpa memikirkan arah pemeriksaan.
