package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan (melempar exception).
 * tambah() DISEDIAKAN dan sengaja TIDAK memeriksa apa pun.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah apa adanya tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * TODO minggu 7: true jika {@code baru} bentrok dengan peminjaman yang sudah ada untuk ASET YANG SAMA.
     * Definisi "bentrok" di batas waktu (selesai sama dengan mulai) adalah KEPUTUSAN ANDA (docs/asumsi.md).
     */
    public boolean bentrok(Peminjaman baru) {
        String kodeAsetBaru = baru.getAset().getKode();
        for (Peminjaman existing : daftar) {
            if (existing == baru) {
                continue; // peminjaman tidak dianggap bentrok dengan dirinya sendiri
            }
            if (existing.getStatus() == StatusPeminjaman.DITOLAK
                    || existing.getStatus() == StatusPeminjaman.DIBATALKAN) {
                continue; // keputusan A-02: pengajuan yang ditolak/dibatalkan melepas jadwal
            }
            if (!existing.getAset().getKode().equals(kodeAsetBaru)) {
                continue;
            }
            // Overlap if (start1 < end2 && start2 < end1)
            boolean overlap = baru.getMulai().isBefore(existing.getSelesai())
                    && existing.getMulai().isBefore(baru.getSelesai());
            if (overlap) {
                return true;
            }
        }
        return false;
    }

    /** TODO minggu 7: semua peminjaman, diurutkan menurut waktu mulai (gunakan Comparator). */
    public List<Peminjaman> semuaUrutMulai() {
        List<Peminjaman> sorted = new ArrayList<>(daftar);
        sorted.sort(Comparator.comparing(Peminjaman::getMulai));
        return sorted;
    }

    /** TODO minggu 7: peminjaman dikelompokkan menurut kode aset. */
    public Map<String, List<Peminjaman>> perAset() {
        return daftar.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getAset().getKode(),
                        TreeMap::new,
                        Collectors.toList()));
    }

    /** TODO minggu 7: hapus peminjaman berdasarkan id. True jika ada yang terhapus. */
    public boolean hapus(String id) {
        return daftar.removeIf(p -> p.getId().equals(id));
    }

    /**
     * Periksa lalu tambahkan. Pesanan pemeriksaan: bentrok lebih dulu, kemudian kuota laptop.
     *
     * <p>Bentrok: {@link PeminjamanBentrokException}. Peminjam sudah memegang {@link #kuotaLaptop()}
     * laptop aktif (status DISETUJUI atau DIPINJAM) dan mengajukan laptop lagi:
     * {@link KuotaHabisException}. Jika salah satu gagal, jadwal tidak berubah.
     */
    public void ajukan(Peminjaman baru) {
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(baru.getAset().getKode());
        }
        if (baru.getAset() instanceof Laptop && laptopAktifMilik(baru) >= kuotaLaptop) {
            throw new KuotaHabisException(baru.getPeminjam().id(), kuotaLaptop);
        }
        daftar.add(baru);
    }

    private long laptopAktifMilik(Peminjaman calon) {
        return daftar.stream()
                .filter(p -> p != calon)
                .filter(p -> p.getPeminjam().id().equals(calon.getPeminjam().id()))
                .filter(p -> p.getAset() instanceof Laptop)
                .filter(p -> p.getStatus() == StatusPeminjaman.DISETUJUI
                        || p.getStatus() == StatusPeminjaman.DIPINJAM)
                .count();
    }
}
