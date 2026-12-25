package rentrail.Imple;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import rentrail.Entity.kategori_barang_entity;
import rentrail.Interface.kategori_barang_interface;
import rentrail.Koneksi.rentrail_koneksi;

public class kategori_barang_imple implements kategori_barang_interface {

    @Override
    public kategori_barang_entity insert(kategori_barang_entity data) throws SQLException {
        if (data == null || data.getNamaKategori() == null || data.getNamaKategori().isBlank()) {
            throw new SQLException("Nama kategori wajib diisi.");
        }
        String sql = "INSERT INTO kategori_barang (nama_kategori, deskripsi, status_aktif) VALUES (?, ?, ?)";
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, data.getNamaKategori().trim());
            ps.setString(2, blankToNull(data.getDeskripsi()));
            ps.setBoolean(3, data.isStatusAktif());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    data.setIdKategori(rs.getInt(1));
                }
            }
            return data;
        }
    }

    @Override
    public void update(kategori_barang_entity data) throws SQLException {
        if (data == null || data.getIdKategori() <= 0) {
            throw new SQLException("Data kategori tidak valid.");
        }
        if (data.getNamaKategori() == null || data.getNamaKategori().isBlank()) {
            throw new SQLException("Nama kategori wajib diisi.");
        }
        String sql = "UPDATE kategori_barang SET nama_kategori = ?, deskripsi = ?, status_aktif = ? WHERE id_kategori = ?";
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, data.getNamaKategori().trim());
            ps.setString(2, blankToNull(data.getDeskripsi()));
            ps.setBoolean(3, data.isStatusAktif());
            ps.setInt(4, data.getIdKategori());
            ps.executeUpdate();
        }
    }

    @Override
    public void setAktif(int idKategori, boolean aktif) throws SQLException {
        String sql = "UPDATE kategori_barang SET status_aktif = ? WHERE id_kategori = ?";
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, aktif);
            ps.setInt(2, idKategori);
            ps.executeUpdate();
        }
    }

    @Override
    public List<kategori_barang_entity> getAll() throws SQLException {
        String sql = "SELECT id_kategori, nama_kategori, deskripsi, status_aktif, created_at "
                + "FROM kategori_barang ORDER BY nama_kategori ASC";
        return queryList(sql, null);
    }

    @Override
    public List<kategori_barang_entity> getAktif() throws SQLException {
        String sql = "SELECT id_kategori, nama_kategori, deskripsi, status_aktif, created_at "
                + "FROM kategori_barang WHERE status_aktif = TRUE ORDER BY nama_kategori ASC";
        return queryList(sql, null);
    }

    @Override
    public List<kategori_barang_entity> search(String keyword) throws SQLException {
        String kw = keyword == null ? "" : keyword.trim();
        if (kw.isEmpty()) {
            return getAll();
        }
        String sql = "SELECT id_kategori, nama_kategori, deskripsi, status_aktif, created_at "
                + "FROM kategori_barang WHERE nama_kategori LIKE ? OR deskripsi LIKE ? "
                + "ORDER BY nama_kategori ASC";
        return queryList(sql, "%" + kw + "%");
    }

    private List<kategori_barang_entity> queryList(String sql, String pattern) throws SQLException {
        List<kategori_barang_entity> list = new ArrayList<>();
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (pattern != null) {
                ps.setString(1, pattern);
                ps.setString(2, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    kategori_barang_entity e = new kategori_barang_entity();
                    e.setIdKategori(rs.getInt("id_kategori"));
                    e.setNamaKategori(rs.getString("nama_kategori"));
                    e.setDeskripsi(rs.getString("deskripsi"));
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

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
