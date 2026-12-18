package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * Membuat aset sesuai jenis. Urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     * Jumlah atribut salah, angka tidak valid, atau jenis null: IllegalArgumentException.
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }
        if (atribut == null) {
            throw new IllegalArgumentException("Atribut tidak boleh null");
        }
        return switch (jenis) {
            case RUANG -> buatRuang(kode, nama, atribut);
            case LAPTOP -> buatLaptop(kode, nama, atribut);
            case ALAT_LAB -> buatAlatLab(kode, nama, atribut);
        };
    }

    private static Aset buatRuang(String kode, String nama, String[] atribut) {
        if (atribut.length != 1) {
            throw new IllegalArgumentException("Ruang membutuhkan 1 atribut: kapasitas");
        }
        int kapasitas = parseKapasitas(atribut[0]);
        return new Ruang(kode, nama, kapasitas);
    }

    private static Aset buatLaptop(String kode, String nama, String[] atribut) {
        if (atribut.length != 2) {
            throw new IllegalArgumentException("Laptop membutuhkan 2 atribut: spesifikasi, nomorInventaris");
        }
        return new Laptop(kode, nama, atribut[0], atribut[1]);
    }

    private static Aset buatAlatLab(String kode, String nama, String[] atribut) {
        if (atribut.length != 2) {
            throw new IllegalArgumentException("AlatLab membutuhkan 2 atribut: laboratorium, tingkatRisiko");
        }
        TingkatRisiko risiko = parseTingkatRisiko(atribut[1]);
        return new AlatLab(kode, nama, atribut[0], risiko);
    }

    private static int parseKapasitas(String nilai) {
        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException("Kapasitas tidak boleh kosong");
        }
        try {
            return Integer.parseInt(nilai.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Kapasitas harus berupa angka yang valid", e);
        }
    }

    private static TingkatRisiko parseTingkatRisiko(String nilai) {
        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException("Tingkat risiko tidak boleh kosong");
        }
        try {
            return TingkatRisiko.valueOf(nilai.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Tingkat risiko tidak valid: " + nilai, e);
        }
    }
}
