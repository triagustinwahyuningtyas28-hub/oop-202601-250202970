# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Tidak bentrok. Rentang waktu diperlakukan sebagai interval setengah terbuka `[mulai, selesai)`, sehingga peminjaman berikutnya boleh mulai tepat saat peminjaman sebelumnya selesai.
- Alasan: Pada saat 11:00 peminjaman pertama sudah berakhir dan aset kembali tersedia, jadi tidak ada waktu pemakaian yang benar-benar bertumpang tindih. Aturan ini juga memungkinkan peminjaman berurutan (back-to-back) tanpa jeda buatan, dan sesuai dengan cara umum sistem penjadwalan memperlakukan interval waktu.
- Dampak ke kode: `JadwalPeminjaman.bentrok(Peminjaman)` memakai perbandingan ketat `baru.mulai < existing.selesai && existing.mulai < baru.selesai`; peminjaman yang sama dengan dirinya sendiri dilewati.
- Tes yang membuktikan: `BatasBentrokTest.selesaiSamaDenganMulaiTidakBentrok`, `BatasBentrokTest.selesaiSamaDenganMulaiTerbalikTidakBentrok`, `BatasBentrokTest.selisihSatuMenitTetapBentrok`, `BatasBentrokTest.bersentuhanPadaAsetBerbedaTidakBentrok`, dan `BatasBentrokTest.peminjamanTidakBentrokDenganDirinyaSendiri` di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/`.

## A-02: status DITOLAK/DIBATALKAN dan perhitungan kuota
- Pertanyaan: Apakah pengajuan DIAJUKAN dihitung dalam kuota? Apakah DITOLAK/DIBATALKAN masih menempati jadwal?
- Keputusan: DIAJUKAN **tidak** dihitung dalam kuota tetapi **tetap** menempati jadwal. DITOLAK dan DIBATALKAN **tidak** menempati jadwal dan **tidak** dihitung dalam kuota. Kuota hanya menghitung laptop berstatus DISETUJUI atau DIPINJAM, sesuai aturan pasti.
- Alasan: Pengajuan yang masih DIAJUKAN belum disetujui, sehingga belum memakai kuota fisik; namun slotnya perlu dikunci agar dua pengajuan untuk aset dan waktu yang sama tidak sama-sama menunggu persetujuan. Sebaliknya, pengajuan yang sudah ditolak atau dibatalkan tidak akan pernah menjadi peminjaman aktif, jadi slotnya harus dilepas agar aset bisa diajukan peminjam lain.
- Dampak ke kode: `JadwalPeminjaman.bentrok(Peminjaman)` melewati peminjaman berstatus DITOLAK/DIBATALKAN. `JadwalPeminjaman.ajukan(Peminjaman)` menghitung kuota hanya dari laptop milik peminjam yang sama dengan status DISETUJUI atau DIPINJAM.
- Tes yang membuktikan: `StatusJadwalTest.ditolakTidakMenempatiJadwal`, `StatusJadwalTest.dibatalkanTidakMenempatiJadwal`, `StatusJadwalTest.diajukanTetapMenempatiJadwal`, `StatusJadwalTest.diajukanTidakDihitungKuota`, `StatusJadwalTest.ditolakDanDibatalkanTidakMenghitungKuota`, dan `StatusJadwalTest.dipinjamMenghitungKuota` di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/`.

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.

## A-01: rumus denda progresif

- Pertanyaan: Bagaimana denda progresif dihitung sehingga selalu lebih berat daripada denda flat?
- Keputusan: `DendaProgresif` memakai rumus `flat + (flat x hariTerlambat) / 20`, yaitu denda flat ditambah 5% dari denda flat untuk setiap hari keterlambatan. Pembagian dilakukan dengan pembulatan ke bawah.
- Alasan: Rumus ini sederhana, tidak memerlukan parameter baru, dan pasti tidak lebih murah dari denda flat. Setiap hari tambahan tidak pernah menurunkan nilai denda, dan pada hari ke-30 totalnya menjadi 2,5 kali denda flat sehingga keterlambatan panjang benar-benar lebih berat.
- Dampak ke kode: `DendaProgresif.hitung(Aset, int)`. `DendaFlat` tetap sama dengan `aset.hitungDenda(hari)`.
- Tes yang membuktikan: `DendaProgresifTest` di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/` dan `Minggu05AbstraksiTest.dendaProgresifMemenuhiSyaratMinimal`.

## A-03: pemetaan hierarki aset ke satu tabel
- Pertanyaan: Bagaimana hierarki `Ruang`, `Laptop`, dan `AlatLab` disimpan dalam satu tabel `aset`?
- Keputusan: Memakai skema yang sudah disediakan tanpa mengubahnya: satu tabel `aset` dengan kolom `jenis` sebagai diskriminator dan kolom atribut khusus yang nullable (`kapasitas`, `spesifikasi`, `nomor_inventaris`, `laboratorium`, `tingkat_risiko`). Hanya kolom yang relevan dengan jenis yang diisi; sisanya dibiarkan `NULL`. Saat membaca, nilai `jenis` beserta atributnya dikirim ke `AsetFactory.buat(...)`.
- Alasan: Skema yang ada sudah menampung semua subkelas tanpa perlu tabel turunan atau join tambahan, sehingga query tetap sederhana. Kolom NULL tidak mengganggu karena tiap jenis hanya membaca kolomnya sendiri. Memakai `AsetFactory` saat memetakan baris menjaga konsistensi dengan pembuatan objek di memori (minggu 10) dan menghindari duplikasi logika konstruksi di DAO.
- Dampak ke kode: `JdbcAsetDAO.isiAtributKhusus` mengisi kolom sesuai `Aset.getJenis()`; `JdbcAsetDAO.dariBaris` memanggil `AsetFactory.buat(jenis, kode, nama, atribut...)` lalu menerapkan `status` dan `kondisi`.
- Tes yang membuktikan: `Minggu11DaoTest.simpanLaluCariRuang`, `Minggu11DaoTest.simpanLaluCariLaptop`, `Minggu11DaoTest.semuaMengembalikanSemuaAset`, dan `Minggu11DaoTest.perbaruiMengubahNamaStatusDanKondisi`.

## A-04: peminjam pada penyimpanan peminjaman
- Pertanyaan: Apakah `JdbcPeminjamanDAO.simpan` boleh menggagal bila data `Peminjam` belum ada di tabel `peminjam`?
- Keputusan: Tidak. Sebelum menyisipkan baris `peminjaman`, DAO menjalankan `INSERT INTO peminjam (id, nama) VALUES (?, ?) ON CONFLICT (id) DO NOTHING`. Data lama tidak ditimpa; baris baru hanya dibuat bila belum ada.
- Alasan: Kontrak antarmuka hanya menjamin objek `Peminjaman` berisi data peminjam yang valid, bukan bahwa barisnya sudah ada di database. Upsert membuat foreign key selalu terpenuhi tanpa memaksa pemanggil melakukan dua operasi terpisah.
- Dampak ke kode: `JdbcPeminjamanDAO.simpan` dan konstanta `SQL_SIMPAN_PEMINJAM`.
- Tes yang membuktikan: `Minggu11DaoTest.peminjamanDisimpanDanDibacaKembali` dan `Minggu11DaoTest.perbaruiStatusPeminjaman`.
