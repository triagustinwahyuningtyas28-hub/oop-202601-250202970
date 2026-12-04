package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.jam;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjaman;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Keputusan saya (docs/asumsi.md A-01): rentang diperlakukan sebagai [mulai, selesai).
 * Jadi peminjaman yang selesai tepat saat peminjaman lain mulai TIDAK bentrok.
 */
@Tag("week7")
class BatasBentrokTest {

    private JadwalPeminjaman jadwal;

    @BeforeEach
    void siapkan() {
        jadwal = new JadwalPeminjaman(2);
    }

    @Test
    void selesaiSamaDenganMulaiTidakBentrok() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman berikutnya = pinjam("2", peminjam("P2"), ruang("R-1"), 11, 13);
        assertThat(jadwal.bentrok(berikutnya)).isFalse();
    }

    @Test
    void selesaiSamaDenganMulaiTerbalikTidakBentrok() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 11, 13));
        Peminjaman sebelumnya = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(sebelumnya)).isFalse();
    }

    @Test
    void selisihSatuMenitTetapBentrok() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman berikutnya = new Peminjaman("2", peminjam("P2"), ruang("R-1"),
                jam(10).plusMinutes(59), jam(12));
        assertThat(jadwal.bentrok(berikutnya)).isTrue();
    }

    @Test
    void bersentuhanPadaAsetBerbedaTidakBentrok() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman berikutnya = pinjam("2", peminjam("P2"), ruang("R-2"), 11, 13);
        assertThat(jadwal.bentrok(berikutnya)).isFalse();
    }

    @Test
    void peminjamanTidakBentrokDenganDirinyaSendiri() {
        Peminjaman p = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        jadwal.tambah(p);
        assertThat(jadwal.bentrok(p)).isFalse();
    }
}
