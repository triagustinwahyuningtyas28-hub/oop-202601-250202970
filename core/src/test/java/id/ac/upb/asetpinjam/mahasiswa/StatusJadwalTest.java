package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.laptop;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.DIBATALKAN;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.DIPINJAM;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.DISETUJUI;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.DITOLAK;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Keputusan saya (docs/asumsi.md A-02):
 * pengajuan DITOLAK/DIBATALKAN melepas jadwal dan tidak dihitung dalam kuota;
 * pengajuan DIAJUKAN tetap menempati jadwal tetapi tidak dihitung dalam kuota.
 */
@Tag("week9")
class StatusJadwalTest {

    private final int kuota = Varian.aktif().kuotaLaptop;

    private static Peminjaman berstatus(Peminjaman p, id.ac.upb.asetpinjam.model.StatusPeminjaman... langkah) {
        for (var status : langkah) {
            p.ubahStatus(status);
        }
        return p;
    }

    @Test
    void ditolakTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjaman ditolak = berstatus(
                pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11), DITOLAK);
        jadwal.tambah(ditolak);

        assertThatCode(() -> jadwal.ajukan(pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11)))
                .doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    @Test
    void dibatalkanTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjaman dibatalkan = berstatus(
                pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11), DISETUJUI, DIBATALKAN);
        jadwal.tambah(dibatalkan);

        assertThatCode(() -> jadwal.ajukan(pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11)))
                .doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    @Test
    void diajukanTetapMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));

        assertThatThrownBy(() -> jadwal.ajukan(pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11)))
                .isInstanceOf(PeminjamanBentrokException.class);
    }

    @Test
    void diajukanTidakDihitungKuota() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam budi = peminjam("P-BUDI");
        for (int i = 1; i <= kuota; i++) {
            jadwal.tambah(pinjam("k" + i, budi, laptop("L-" + i), 8, 9));
        }

        assertThatCode(() -> jadwal.ajukan(pinjam("baru", budi, laptop("L-BARU"), 10, 11)))
                .doesNotThrowAnyException();
    }

    @Test
    void ditolakDanDibatalkanTidakMenghitungKuota() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam budi = peminjam("P-BUDI");
        for (int i = 1; i <= kuota; i++) {
            jadwal.tambah(berstatus(pinjam("tolak" + i, budi, laptop("LT-" + i), 8, 9), DITOLAK));
        }
        for (int i = 1; i <= kuota; i++) {
            jadwal.tambah(berstatus(
                    pinjam("batal" + i, budi, laptop("LB-" + i), 8, 9), DISETUJUI, DIBATALKAN));
        }

        assertThatCode(() -> jadwal.ajukan(pinjam("baru", budi, laptop("L-BARU"), 10, 11)))
                .doesNotThrowAnyException();
    }

    @Test
    void dipinjamMenghitungKuota() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam budi = peminjam("P-BUDI");
        for (int i = 1; i <= kuota; i++) {
            jadwal.tambah(berstatus(
                    pinjam("k" + i, budi, laptop("L-" + i), 8, 9), DISETUJUI, DIPINJAM));
        }

        assertThatThrownBy(() -> jadwal.ajukan(pinjam("baru", budi, laptop("L-BARU"), 10, 11)))
                .isInstanceOf(KuotaHabisException.class);
    }
}
