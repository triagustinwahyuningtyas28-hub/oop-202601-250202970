# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
- Mengimplementasikan `AsetFactory.buat(...)` agar membuat `Ruang`, `Laptop`, atau `AlatLab` sesuai `JenisAset`, termasuk validasi jenis null, jumlah atribut, dan format kapasitas/tingkat risiko.
- Memastikan `LayananDenda` menerima `AturanDenda` lewat konstruktor dan menolak strategi null (sudah sesuai pola Strategy).
- Menambah 8 tes buatan sendiri di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/FactoryDanStrategiTest.java` untuk memverifikasi perilaku factory dan injeksi strategi.

## Keputusan desain
- Factory memakai validasi jumlah atribut per jenis sebelum membuat objek, lalu meneruskan pembuatan ke konstruktor model agar aturan domain (mis. kapasitas > 0, field tidak kosong) tetap terpusat di kelas model.
- Parsing kapasitas dan `TingkatRisiko` dibungkus agar input tidak valid menghasilkan `IllegalArgumentException` sesuai kontrak tugas.
- Tes buatan sendiri mencakup kasus batas/invalid pada factory dan pembuktian bahwa `LayananDenda` memakai strategi yang disuntikkan; keputusan bentrok batas waktu tetap tercakup oleh `BatasBentrokTest` (rujuk `docs/asumsi.md` A-01).

## Kendala
- Saat membuat file tes baru lewat PowerShell, file tersimpan dengan BOM UTF-8 sehingga `javac` gagal kompilasi (`illegal character: '\ufeff'`). Saya memperbaikinya dengan menulis ulang file tanpa BOM, lalu tes week10 lulus.

## Penggunaan AI
- Alat yang dipakai: chatgpt
- Bagian yang dibantu AI: implementasi `AsetFactory.buat`, pembuatan `FactoryDanStrategiTest`, dan pengecekan dengan Maven test.
- Prompt utama: "apa yang harus saya kerjakan di # Minggu 10: Design Pattern dan Testing ..." (instruksi tugas lengkap).
- Yang saya ubah atau tolak dari saran AI, dan alasannya: tidak ada perubahan kecil saya memperbaiki masalah teknis BOM pada file tes agar bisa dikompilasi.
- Satu hal yang saya pahami lebih baik sekarang: Factory memusatkan pembuatan objek dan validasi input, sedangkan Strategy membuat perilaku (aturan denda) bisa diganti lewat injeksi tanpa mengubah kelas `LayananDenda`.
