package rentrail.Imple;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import rentrail.Entity.peminjam_entity;
import rentrail.Interface.peminjam_interface;
import rentrail.Koneksi.rentrail_koneksi;

public class peminjam_imple implements peminjam_interface {

    @Override
    public peminjam_entity insert(peminjam_entity data) throws SQLException {
        validate(data, false);
        String sql = "INSERT INTO peminjam (nama_lengkap, nik, no_hp, alamat, status_aktif) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, data.getNamaLengkap().trim());
            ps.setString(2, blankToNull(data.getNik()));
            ps.setString(3, blankToNull(data.getNoHp()));
            ps.setString(4, blankToNull(data.getAlamat()));
            ps.setBoolean(5, data.isStatusAktif());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    data.setIdPeminjam(rs.getInt(1));
                }
            }
            return data;
        }
    }

    @Override
    public void update(peminjam_entity data) throws SQLException {
        validate(data, true);
        String sql = "UPDATE peminjam SET nama_lengkap = ?, nik = ?, no_hp = ?, alamat = ?, status_aktif = ? "
                + "WHERE id_peminjam = ?";
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, data.getNamaLengkap().trim());
            ps.setString(2, blankToNull(data.getNik()));
            ps.setString(3, blankToNull(data.getNoHp()));
            ps.setString(4, blankToNull(data.getAlamat()));
            ps.setBoolean(5, data.isStatusAktif());
            ps.setInt(6, data.getIdPeminjam());
            ps.executeUpdate();
        }
    }

    @Override
    public void setAktif(int idPeminjam, boolean aktif) throws SQLException {
        String sql = "UPDATE peminjam SET status_aktif = ? WHERE id_peminjam = ?";
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, aktif);
            ps.setInt(2, idPeminjam);
            ps.executeUpdate();
        }
    }

    @Override
    public List<peminjam_entity> getAll() throws SQLException {
        String sql = "SELECT id_peminjam, nama_lengkap, nik, no_hp, alamat, status_aktif, created_at "
                + "FROM peminjam ORDER BY nama_lengkap ASC";
        return queryList(sql, null);
    }

    @Override
    public List<peminjam_entity> getAktif() throws SQLException {
        String sql = "SELECT id_peminjam, nama_lengkap, nik, no_hp, alamat, status_aktif, created_at "
                + "FROM peminjam WHERE status_aktif = TRUE ORDER BY nama_lengkap ASC";
        return queryList(sql, null);
    }

    @Override
    public List<peminjam_entity> search(String keyword) throws SQLException {
        String kw = keyword == null ? "" : keyword.trim();
        if (kw.isEmpty()) {
            return getAll();
        }
        String sql = "SELECT id_peminjam, nama_lengkap, nik, no_hp, alamat, status_aktif, created_at "
                + "FROM peminjam WHERE nama_lengkap LIKE ? OR nik LIKE ? OR no_hp LIKE ? "
                + "ORDER BY nama_lengkap ASC";
        return queryList(sql, "%" + kw + "%");
    }

    private List<peminjam_entity> queryList(String sql, String pattern) throws SQLException {
        List<peminjam_entity> list = new ArrayList<>();
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (pattern != null) {
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    peminjam_entity e = new peminjam_entity();
                    e.setIdPeminjam(rs.getInt("id_peminjam"));
                    e.setNamaLengkap(rs.getString("nama_lengkap"));
                    e.setNik(rs.getString("nik"));
                    e.setNoHp(rs.getString("no_hp"));
                    e.setAlamat(rs.getString("alamat"));
                    e.setStatusAktif(rs.getBoolean("status_aktif"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) {
                        e.setCreatedAt(ts.toLocalDateTime());
                    }
                    list.add(e);
                }
            }
        }
        return list;
    }

    private void validate(peminjam_entity data, boolean isUpdate) throws SQLException {
        if (data == null) {
            throw new SQLException("Data peminjam tidak valid.");
        }
        if (isUpdate && data.getIdPeminjam() <= 0) {
            throw new SQLException("ID peminjam tidak valid.");
        }
        if (data.getNamaLengkap() == null || data.getNamaLengkap().isBlank()) {
            throw new SQLException("Nama lengkap peminjam wajib diisi.");
        }
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
