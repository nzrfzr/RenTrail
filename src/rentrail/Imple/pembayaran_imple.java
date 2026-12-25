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
import rentrail.Entity.pembayaran_entity;
import rentrail.Interface.pembayaran_interface;
import rentrail.Koneksi.rentrail_koneksi;

public class pembayaran_imple implements pembayaran_interface {

    @Override
    public pembayaran_entity insertPembayaran(pembayaran_entity data) throws SQLException {
        validateBasic(data);
        try (Connection conn = rentrail_koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal totalTagihan = lockAndGetTotalTagihan(conn, data.getIdPeminjaman());
                BigDecimal pembayaranBersih = getPembayaranBersihInternal(conn, data.getIdPeminjaman());
                BigDecimal sisaTagihan = totalTagihan.subtract(pembayaranBersih);

                if (data.getJumlah().compareTo(sisaTagihan) > 0) {
                    throw new SQLException("Nominal pembayaran melebihi sisa tagihan (Sisa: Rp "
                            + sisaTagihan.toPlainString() + ").");
                }

                String kode = peminjaman_imple.generateUniqueCode(conn, "pembayaran", "kode_pembayaran", "PAY");
                data.setKodePembayaran(kode);
                data.setJenisTransaksi(pembayaran_entity.JENIS_PEMBAYARAN);
                insertRow(conn, data);
                conn.commit();
                return data;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    @Override
    public pembayaran_entity insertRefund(pembayaran_entity data) throws SQLException {
        validateBasic(data);
        try (Connection conn = rentrail_koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try {
                lockAndGetTotalTagihan(conn, data.getIdPeminjaman());
                BigDecimal pembayaranBersih = getPembayaranBersihInternal(conn, data.getIdPeminjaman());

                if (data.getJumlah().compareTo(pembayaranBersih) > 0) {
                    throw new SQLException("Nominal refund melebihi pembayaran bersih (Maks: Rp "
                            + pembayaranBersih.toPlainString() + ").");
                }

                String kode = peminjaman_imple.generateUniqueCode(conn, "pembayaran", "kode_pembayaran", "RFD");
                data.setKodePembayaran(kode);
                data.setJenisTransaksi(pembayaran_entity.JENIS_REFUND);
                insertRow(conn, data);
                conn.commit();
                return data;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    @Override
    public List<pembayaran_entity> getByPeminjaman(long idPeminjaman) throws SQLException {
        List<pembayaran_entity> list = new ArrayList<>();
        String sql =
                "SELECT pb.id_pembayaran, pb.kode_pembayaran, pb.id_peminjaman, "
                + "p.kode_peminjaman, pm.nama_lengkap AS nama_peminjam, "
                + "pb.tanggal_pembayaran, pb.jenis_transaksi, pb.jumlah, pb.metode_pembayaran, pb.catatan "
                + "FROM pembayaran pb "
                + "JOIN peminjaman p ON p.id_peminjaman = pb.id_peminjaman "
                + "JOIN peminjam pm ON pm.id_peminjam = p.id_peminjam "
                + "WHERE pb.id_peminjaman = ? ORDER BY pb.id_pembayaran DESC";
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pembayaran_entity e = new pembayaran_entity();
                    e.setIdPembayaran(rs.getLong("id_pembayaran"));
                    e.setKodePembayaran(rs.getString("kode_pembayaran"));
                    e.setIdPeminjaman(rs.getLong("id_peminjaman"));
                    e.setKodePeminjaman(rs.getString("kode_peminjaman"));
                    e.setNamaPeminjam(rs.getString("nama_peminjam"));
                    Timestamp ts = rs.getTimestamp("tanggal_pembayaran");
                    if (ts != null) {
                        e.setTanggalPembayaran(ts.toLocalDateTime());
                    }
                    e.setJenisTransaksi(rs.getString("jenis_transaksi"));
                    e.setJumlah(rs.getBigDecimal("jumlah"));
                    e.setMetodePembayaran(rs.getString("metode_pembayaran"));
                    e.setCatatan(rs.getString("catatan"));
                    list.add(e);
                }
            }
        }
        return list;
    }

    @Override
    public BigDecimal getPembayaranBersih(long idPeminjaman) throws SQLException {
        try (Connection conn = rentrail_koneksi.getConnection()) {
            return getPembayaranBersihInternal(conn, idPeminjaman);
        }
    }

    @Override
    public BigDecimal getSisaTagihan(long idPeminjaman) throws SQLException {
        try (Connection conn = rentrail_koneksi.getConnection()) {
            BigDecimal totalTagihan;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT total_tagihan FROM peminjaman WHERE id_peminjaman = ?")) {
                ps.setLong(1, idPeminjaman);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Transaksi tidak ditemukan.");
                    }
                    totalTagihan = rs.getBigDecimal("total_tagihan");
                }
            }
            BigDecimal bersih = getPembayaranBersihInternal(conn, idPeminjaman);
            return totalTagihan.subtract(bersih);
        }
    }

    private BigDecimal lockAndGetTotalTagihan(Connection conn, long idPeminjaman) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT total_tagihan FROM peminjaman WHERE id_peminjaman = ? FOR UPDATE")) {
            ps.setLong(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Transaksi tidak ditemukan.");
                }
                return rs.getBigDecimal("total_tagihan");
            }
        }
    }

    private BigDecimal getPembayaranBersihInternal(Connection conn, long idPeminjaman) throws SQLException {
        String sql = "SELECT COALESCE(SUM(CASE WHEN jenis_transaksi = 'PEMBAYARAN' THEN jumlah ELSE -jumlah END), 0) "
                + "FROM pembayaran WHERE id_peminjaman = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }
        }
        return BigDecimal.ZERO;
    }

    private void insertRow(Connection conn, pembayaran_entity data) throws SQLException {
        String sql = "INSERT INTO pembayaran (kode_pembayaran, id_peminjaman, jenis_transaksi, jumlah, metode_pembayaran, catatan) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, data.getKodePembayaran());
            ps.setLong(2, data.getIdPeminjaman());
            ps.setString(3, data.getJenisTransaksi());
            ps.setBigDecimal(4, data.getJumlah());
            ps.setString(5, data.getMetodePembayaran() == null ? pembayaran_entity.METODE_TUNAI : data.getMetodePembayaran());
            ps.setString(6, blankToNull(data.getCatatan()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    data.setIdPembayaran(rs.getLong(1));
                }
            }
        }
    }

    private void validateBasic(pembayaran_entity data) throws SQLException {
        if (data == null || data.getIdPeminjaman() <= 0) {
            throw new SQLException("Transaksi peminjaman tidak valid.");
        }
        if (data.getJumlah() == null || data.getJumlah().compareTo(BigDecimal.ZERO) <= 0) {
            throw new SQLException("Nominal harus lebih besar dari nol.");
        }
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
