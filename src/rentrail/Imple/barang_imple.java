package rentrail.Imple;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import rentrail.Entity.barang_entity;
import rentrail.Interface.barang_interface;
import rentrail.Koneksi.rentrail_koneksi;

public class barang_imple implements barang_interface {

    private static final String BASE_SELECT =
            "SELECT b.id_barang, b.kode_barang, b.nama_barang, b.id_kategori, k.nama_kategori, "
            + "b.harga_sewa_per_hari, b.denda_per_hari, b.stok_total, b.stok_tersedia, "
            + "b.stok_perawatan, b.deskripsi, b.status_aktif, b.created_at, b.updated_at "
            + "FROM barang b JOIN kategori_barang k ON k.id_kategori = b.id_kategori ";

    @Override
    public barang_entity insert(barang_entity data) throws SQLException {
        validate(data, false);
        String sql = "INSERT INTO barang (kode_barang, nama_barang, id_kategori, harga_sewa_per_hari, "
                + "denda_per_hari, stok_total, stok_tersedia, stok_perawatan, deskripsi, status_aktif) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, data.getKodeBarang().trim());
            ps.setString(2, data.getNamaBarang().trim());
            ps.setInt(3, data.getIdKategori());
            ps.setBigDecimal(4, data.getHargaSewaPerHari());
            ps.setBigDecimal(5, data.getDendaPerHari());
            ps.setInt(6, data.getStokTotal());
            ps.setInt(7, data.getStokTersedia());
            ps.setInt(8, data.getStokPerawatan());
            ps.setString(9, blankToNull(data.getDeskripsi()));
            ps.setBoolean(10, data.isStatusAktif());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    data.setIdBarang(rs.getInt(1));
                }
            }
            return data;
        }
    }

    @Override
    public void update(barang_entity data) throws SQLException {
        validate(data, true);
        String lockSql = "SELECT stok_total, stok_tersedia, stok_perawatan FROM barang WHERE id_barang = ? FOR UPDATE";
        String updateSql = "UPDATE barang SET kode_barang = ?, nama_barang = ?, id_kategori = ?, "
                + "harga_sewa_per_hari = ?, denda_per_hari = ?, stok_total = ?, stok_tersedia = ?, "
                + "stok_perawatan = ?, deskripsi = ?, status_aktif = ? WHERE id_barang = ?";
        try (Connection conn = rentrail_koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int stokDipinjam;
                try (PreparedStatement lockPs = conn.prepareStatement(lockSql)) {
                    lockPs.setInt(1, data.getIdBarang());
                    try (ResultSet rs = lockPs.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Barang tidak ditemukan.");
                        }
                        stokDipinjam = rs.getInt("stok_total")
                                - rs.getInt("stok_tersedia")
                                - rs.getInt("stok_perawatan");
                    }
                }
                if (data.getStokTotal() < stokDipinjam + data.getStokPerawatan()) {
                    throw new SQLException(
                            "Stok total tidak boleh lebih kecil dari stok sedang dipinjam ("
                            + stokDipinjam + ") + stok perawatan (" + data.getStokPerawatan() + ")."
                    );
                }
                int newStokTersedia = data.getStokTotal() - stokDipinjam - data.getStokPerawatan();
                data.setStokTersedia(newStokTersedia);

                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setString(1, data.getKodeBarang().trim());
                    ps.setString(2, data.getNamaBarang().trim());
                    ps.setInt(3, data.getIdKategori());
                    ps.setBigDecimal(4, data.getHargaSewaPerHari());
                    ps.setBigDecimal(5, data.getDendaPerHari());
                    ps.setInt(6, data.getStokTotal());
                    ps.setInt(7, data.getStokTersedia());
                    ps.setInt(8, data.getStokPerawatan());
                    ps.setString(9, blankToNull(data.getDeskripsi()));
                    ps.setBoolean(10, data.isStatusAktif());
                    ps.setInt(11, data.getIdBarang());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    @Override
    public void setAktif(int idBarang, boolean aktif) throws SQLException {
        String sql = "UPDATE barang SET status_aktif = ? WHERE id_barang = ?";
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, aktif);
            ps.setInt(2, idBarang);
            ps.executeUpdate();
        }
    }

    @Override
    public List<barang_entity> getAll() throws SQLException {
        return queryList(BASE_SELECT + "ORDER BY b.kode_barang ASC", null);
    }

    @Override
    public List<barang_entity> getAktifTersedia() throws SQLException {
        return queryList(BASE_SELECT + "WHERE b.status_aktif = TRUE AND b.stok_tersedia > 0 ORDER BY b.nama_barang ASC", null);
    }

    @Override
    public List<barang_entity> search(String keyword) throws SQLException {
        String kw = keyword == null ? "" : keyword.trim();
        if (kw.isEmpty()) {
            return getAll();
        }
        String sql = BASE_SELECT
                + "WHERE b.kode_barang LIKE ? OR b.nama_barang LIKE ? OR k.nama_kategori LIKE ? "
                + "ORDER BY b.kode_barang ASC";
        return queryList(sql, "%" + kw + "%");
    }

    @Override
    public barang_entity getById(int idBarang) throws SQLException {
        String sql = BASE_SELECT + "WHERE b.id_barang = ?";
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBarang);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    private List<barang_entity> queryList(String sql, String pattern) throws SQLException {
        List<barang_entity> list = new ArrayList<>();
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (pattern != null) {
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private barang_entity mapRow(ResultSet rs) throws SQLException {
        barang_entity e = new barang_entity();
        e.setIdBarang(rs.getInt("id_barang"));
        e.setKodeBarang(rs.getString("kode_barang"));
        e.setNamaBarang(rs.getString("nama_barang"));
        e.setIdKategori(rs.getInt("id_kategori"));
        e.setNamaKategori(rs.getString("nama_kategori"));
        e.setHargaSewaPerHari(rs.getBigDecimal("harga_sewa_per_hari"));
        e.setDendaPerHari(rs.getBigDecimal("denda_per_hari"));
        e.setStokTotal(rs.getInt("stok_total"));
        e.setStokTersedia(rs.getInt("stok_tersedia"));
        e.setStokPerawatan(rs.getInt("stok_perawatan"));
        e.setDeskripsi(rs.getString("deskripsi"));
        e.setStatusAktif(rs.getBoolean("status_aktif"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            e.setCreatedAt(created.toLocalDateTime());
        }
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            e.setUpdatedAt(updated.toLocalDateTime());
        }
        return e;
    }

    private void validate(barang_entity data, boolean isUpdate) throws SQLException {
        if (data == null) {
            throw new SQLException("Data barang tidak valid.");
        }
        if (isUpdate && data.getIdBarang() <= 0) {
            throw new SQLException("ID barang tidak valid.");
        }
        if (data.getKodeBarang() == null || data.getKodeBarang().isBlank()) {
            throw new SQLException("Kode barang wajib diisi.");
        }
        if (data.getNamaBarang() == null || data.getNamaBarang().isBlank()) {
            throw new SQLException("Nama barang wajib diisi.");
        }
        if (data.getIdKategori() <= 0) {
            throw new SQLException("Kategori barang wajib dipilih.");
        }
        if (data.getHargaSewaPerHari() == null || data.getHargaSewaPerHari().compareTo(BigDecimal.ZERO) < 0) {
            throw new SQLException("Harga sewa per hari tidak boleh negatif.");
        }
        if (data.getDendaPerHari() == null || data.getDendaPerHari().compareTo(BigDecimal.ZERO) < 0) {
            throw new SQLException("Denda per hari tidak boleh negatif.");
        }
        if (data.getStokTotal() < 0 || data.getStokTersedia() < 0 || data.getStokPerawatan() < 0) {
            throw new SQLException("Stok tidak boleh negatif.");
        }
        if (!isUpdate && data.getStokTotal() < data.getStokTersedia() + data.getStokPerawatan()) {
            throw new SQLException("Stok tersedia + stok perawatan tidak boleh melebihi stok total.");
        }
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
