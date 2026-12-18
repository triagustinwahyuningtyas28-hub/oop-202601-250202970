package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Implementasi JDBC dari {@link PeminjamanDAO}. Aturan sama seperti JdbcAsetDAO:
 * PreparedStatement, try-with-resources, dan SQLException dibungkus DataAksesException.
 * Aset dimuat lewat AsetDAO yang disuntikkan; peminjam diambil dengan query terpisah.
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private static final String SQL_SIMPAN_PEMINJAM =
            "INSERT INTO peminjam (id, nama) VALUES (?, ?) ON CONFLICT (id) DO NOTHING";
    private static final String SQL_SIMPAN =
            "INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_CARI =
            "SELECT id, peminjam_id, aset_kode, mulai, selesai, status FROM peminjaman WHERE id = ?";
    private static final String SQL_CARI_PEMINJAM =
            "SELECT id, nama FROM peminjam WHERE id = ?";
    private static final String SQL_PERBARUI_STATUS =
            "UPDATE peminjaman SET status = ? WHERE id = ?";

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        try (Connection koneksi = sumberKoneksi.get();
             PreparedStatement psPeminjam = koneksi.prepareStatement(SQL_SIMPAN_PEMINJAM);
             PreparedStatement ps = koneksi.prepareStatement(SQL_SIMPAN)) {
            psPeminjam.setString(1, peminjaman.getPeminjam().id());
            psPeminjam.setString(2, peminjaman.getPeminjam().nama());
            psPeminjam.executeUpdate();

            ps.setString(1, peminjaman.getId());
            ps.setString(2, peminjaman.getPeminjam().id());
            ps.setString(3, peminjaman.getAset().getKode());
            ps.setTimestamp(4, Timestamp.valueOf(peminjaman.getMulai()));
            ps.setTimestamp(5, Timestamp.valueOf(peminjaman.getSelesai()));
            ps.setString(6, peminjaman.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman " + peminjaman.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        try (Connection koneksi = sumberKoneksi.get();
             PreparedStatement ps = koneksi.prepareStatement(SQL_CARI)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Aset aset = asetDao.cariByKode(rs.getString("aset_kode")).orElseThrow();
                Peminjam peminjam = cariPeminjam(koneksi, rs.getString("peminjam_id"));
                Peminjaman hasil = new Peminjaman(
                        rs.getString("id"),
                        peminjam,
                        aset,
                        rs.getTimestamp("mulai").toLocalDateTime(),
                        rs.getTimestamp("selesai").toLocalDateTime());
                hasil.setStatusDariPenyimpanan(StatusPeminjaman.valueOf(rs.getString("status")));
                return Optional.of(hasil);
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman " + id, e);
        }
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        try (Connection koneksi = sumberKoneksi.get();
             PreparedStatement ps = koneksi.prepareStatement(SQL_PERBARUI_STATUS)) {
            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman " + id, e);
        }
    }

    private static Peminjam cariPeminjam(Connection koneksi, String id) throws SQLException {
        try (PreparedStatement ps = koneksi.prepareStatement(SQL_CARI_PEMINJAM)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Peminjam " + id + " tidak ditemukan");
                }
                return new Peminjam(rs.getString("id"), rs.getString("nama"));
            }
        }
    }
}
