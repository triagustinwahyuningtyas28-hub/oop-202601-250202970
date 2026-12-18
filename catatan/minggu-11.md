# Catatan Minggu 11: Persistensi Data: DAO dan JDBC

## Yang saya kerjakan
- Mengimplementasikan `JdbcAsetDAO` untuk operasi `simpan`, `cariByKode`, `semua`, `perbarui`, dan `hapus` dengan `PreparedStatement` serta try-with-resources.
- Mengimplementasikan `JdbcPeminjamanDAO` untuk `simpan`, `cariById`, dan `perbaruiStatus`; aset dimuat lewat `AsetDAO` yang disuntikkan dan peminjam diambil dengan query terpisah.
- Menjalankan database PostgreSQL lokal lewat `docker compose up -d` setelah membuat `.env` dari `.env.example`, lalu menjalankan tes `Minggu11DaoTest` dengan variabel lingkungan `DB_URL`, `DB_USER`, dan `DB_PASSWORD`.
- Mencatat keputusan pemetaan hierarki aset dan penanganan data peminjam di `docs/asumsi.md` (A-03 dan A-04).

## Keputusan desain
- Skema `sql/schema.sql` tidak diubah. Satu tabel `aset` memakai kolom `jenis` sebagai diskriminator dan kolom atribut khusus yang nullable; hanya kolom yang relevan yang diisi. Baris database dikonversi kembali menjadi objek lewat `AsetFactory.buat(...)`. Lihat `docs/asumsi.md` A-03.
- `JdbcPeminjamanDAO.simpan` melakukan upsert peminjam (`ON CONFLICT DO NOTHING`) sebelum memasukkan baris `peminjaman` agar foreign key terpenuhi tanpa menimpa data lama. Lihat `docs/asumsi.md` A-04.
- Setiap `SQLException` dibungkus `DataAksesException`, termasuk pelanggaran primary key saat menyimpan kode aset ganda. Seluruh SQL berada di dalam kelas DAO.

## Kendala
- Docker Desktop belum berjalan pada awalnya, sehingga `docker compose up -d` gagal karena engine tidak tersedia. Saya menjalankan Docker Desktop terlebih dahulu, lalu mengulang perintah dan menunggu `pg_isready` sebelum menjalankan tes.
- Ada kesalahan ketik saat menulis `Timestamp.valueOf(peminjam.getMulai())` (harus `peminjaman`), yang membuat kompilasi gagal. Setelah diperbaiki, seluruh tes minggu 11 lulus.
- `javac` tidak menerima BOM UTF-8 pada file yang ditulis dari PowerShell; untuk file catatan dan kode baru saya menulis ulang tanpa BOM.

## Penggunaan AI
- **Alat yang dipakai:** ChatGPT.
- **Bagian yang dibantu AI:** Memahami instruksi tugas Minggu 11 tentang Persistensi Data menggunakan DAO dan JDBC, membantu implementasi `JdbcAsetDAO` dan `JdbcPeminjamanDAO`, memberikan arahan dalam penyesuaian kode program, membantu penulisan dokumentasi `docs/asumsi.md` bagian A-03/A-04, serta memberikan panduan penggunaan Docker, Maven, dan GitHub untuk pengujian dan pengumpulan tugas.
- **Prompt utama:** "Kerjakan tugas Minggu 11: Persistensi Data: DAO dan JDBC sesuai instruksi yang diberikan. Implementasikan `JdbcAsetDAO` dan `JdbcPeminjamanDAO`, sesuaikan dengan struktur proyek yang sudah ada, pastikan kode dapat dikompilasi dan pengujian Maven berhasil, serta bantu lengkapi dokumentasi dan persiapan commit serta push ke GitHub."
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** Saya memperbaiki kesalahan penulisan nama variabel pada method `simpan` di `JdbcPeminjamanDAO` agar sesuai dengan variabel yang digunakan dalam program. Saya juga menghapus karakter BOM pada file teks agar tidak menimbulkan masalah saat proses pembacaan atau kompilasi. Selain itu, saya tidak mengubah skema database karena struktur tabel bawaan sudah mencukupi kebutuhan penyimpanan berbagai jenis aset dan data peminjaman. Saya tetap menyesuaikan hasil bantuan AI dengan struktur proyek yang ada sebelum melakukan commit dan push ke repository GitHub.
- **Satu hal yang saya pahami lebih baik sekarang:** Saya memahami bahwa DAO (Data Access Object) memisahkan logika bisnis dari proses penyimpanan data. Dengan demikian, logika bisnis tidak perlu mengetahui perintah SQL secara langsung karena seluruh proses akses database ditangani oleh DAO. Saya juga memahami bahwa `PreparedStatement` membantu mencegah SQL Injection dengan memisahkan perintah SQL dari nilai input pengguna.
