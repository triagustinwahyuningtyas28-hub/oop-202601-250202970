package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.StatusAset;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Implementasi JDBC dari {@link AsetDAO}. Semua SQL tetap di kelas DAO ini.
 * Setiap pernyataan memakai PreparedStatement dan try-with-resources; SQLException
 * dibungkus menjadi DataAksesException. Objek hasil dibuat lewat AsetFactory.
 */
public class JdbcAsetDAO implements AsetDAO {

    private static final String SQL_SIMPAN =
            "INSERT INTO aset (kode, nama, jenis, status, kondisi, kapasitas, "
            + "spesifikasi, nomor_inventaris, laboratorium, tingkat_risiko) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_CARI =
            "SELECT kode, nama, jenis, status, kondisi, kapasitas, "
            + "spesifikasi, nomor_inventaris, laboratorium, tingkat_risiko FROM aset WHERE kode = ?";
    private static final String SQL_SEMUA =
            "SELECT kode, nama, jenis, status, kondisi, kapasitas, "
            + "spesifikasi, nomor_inventaris, laboratorium, tingkat_risiko FROM aset";
    private static final String SQL_PERBARUI =
            "UPDATE aset SET nama = ?, status = ?, kondisi = ? WHERE kode = ?";
    private static final String SQL_HAPUS = "DELETE FROM aset WHERE kode = ?";

    private final Supplier<Connection> sumberKoneksi;

    public JdbcAsetDAO(Supplier<Connection> sumberKoneksi) {
        this.sumberKoneksi = sumberKoneksi;
    }

    @Override
    public void simpan(Aset aset) {
        try (Connection koneksi = sumberKoneksi.get();
             PreparedStatement ps = koneksi.prepareStatement(SQL_SIMPAN)) {
            ps.setString(1, aset.getKode());
            ps.setString(2, aset.getNama());
            ps.setString(3, aset.getJenis().name());
            ps.setString(4, aset.getStatus().name());
            ps.setString(5, aset.getKondisi().name());
            isiAtributKhusus(ps, aset);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan aset " + aset.getKode(), e);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        try (Connection koneksi = sumberKoneksi.get();
             PreparedStatement ps = koneksi.prepareStatement(SQL_CARI)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(dariBaris(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari aset " + kode, e);
        }
    }

    @Override
    public List<Aset> semua() {
        List<Aset> hasil = new ArrayList<>();
        try (Connection koneksi = sumberKoneksi.get();
             PreparedStatement ps = koneksi.prepareStatement(SQL_SEMUA);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(dariBaris(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca semua aset", e);
        }
    }

    @Override
    public void perbarui(Aset aset) {
        try (Connection koneksi = sumberKoneksi.get();
             PreparedStatement ps = koneksi.prepareStatement(SQL_PERBARUI)) {
            ps.setString(1, aset.getNama());
            ps.setString(2, aset.getStatus().name());
            ps.setString(3, aset.getKondisi().name());
            ps.setString(4, aset.getKode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui aset " + aset.getKode(), e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        try (Connection koneksi = sumberKoneksi.get();
             PreparedStatement ps = koneksi.prepareStatement(SQL_HAPUS)) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus aset " + kode, e);
        }
    }

    /** Kolom khusus diisi sesuai jenis; kolom yang tidak dipakai dibiarkan NULL. */
    private static void isiAtributKhusus(PreparedStatement ps, Aset aset) throws SQLException {
        ps.setNull(6, Types.INTEGER);
        ps.setNull(7, Types.VARCHAR);
        ps.setNull(8, Types.VARCHAR);
        ps.setNull(9, Types.VARCHAR);
        ps.setNull(10, Types.VARCHAR);
        switch (aset.getJenis()) {
            case RUANG -> ps.setInt(6, ((Ruang) aset).getKapasitas());
            case LAPTOP -> {
                Laptop laptop = (Laptop) aset;
                ps.setString(7, laptop.getSpesifikasi());
                ps.setString(8, laptop.getNomorInventaris());
            }
            case ALAT_LAB -> {
                AlatLab alat = (AlatLab) aset;
                ps.setString(9, alat.getLaboratorium());
                ps.setString(10, alat.getTingkatRisiko().name());
            }
        }
    }

    /** Memetakan satu baris menjadi objek domain lewat AsetFactory (pola Factory). */
    private static Aset dariBaris(ResultSet rs) throws SQLException {
        JenisAset jenis = JenisAset.valueOf(rs.getString("jenis"));
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        Aset aset = switch (jenis) {
            case RUANG -> AsetFactory.buat(jenis, kode, nama, rs.getString("kapasitas"));
            case LAPTOP -> AsetFactory.buat(jenis, kode, nama,
                    rs.getString("spesifikasi"), rs.getString("nomor_inventaris"));
            case ALAT_LAB -> AsetFactory.buat(jenis, kode, nama,
                    rs.getString("laboratorium"), rs.getString("tingkat_risiko"));
        };
        aset.setStatus(StatusAset.valueOf(rs.getString("status")));
        aset.setKondisi(Kondisi.valueOf(rs.getString("kondisi")));
        return aset;
    }
}
