package rentrail.Imple;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import rentrail.Interface.laporan_interface;
import rentrail.Koneksi.rentrail_koneksi;

public class laporan_imple implements laporan_interface {

    @Override
    public List<Object[]> getLaporanPeminjaman(LocalDate dari, LocalDate sampai, String status) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT p.kode_peminjaman, pm.nama_lengkap, p.tanggal_pinjam, p.tanggal_kembali_rencana, "
                + "p.lama_sewa_hari, p.total_sewa, p.total_denda, p.total_tagihan, p.status_transaksi "
                + "FROM peminjaman p "
                + "JOIN peminjam pm ON pm.id_peminjam = p.id_peminjam "
                + "WHERE 1=1 ");
        if (dari != null) {
            sql.append("AND p.tanggal_pinjam >= ? ");
        }
        if (sampai != null) {
            sql.append("AND p.tanggal_pinjam <= ? ");
        }
        String st = (status == null || status.equalsIgnoreCase("SEMUA")) ? "" : status.trim();
        if (!st.isEmpty()) {
            sql.append("AND p.status_transaksi = ? ");
        }
        sql.append("ORDER BY p.tanggal_pinjam DESC, p.id_peminjaman DESC");

        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (dari != null) {
                ps.setDate(idx++, Date.valueOf(dari));
            }
            if (sampai != null) {
                ps.setDate(idx++, Date.valueOf(sampai));
            }
            if (!st.isEmpty()) {
                ps.setString(idx, st);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getString("kode_peminjaman"),
                        rs.getString("nama_lengkap"),
                        rs.getDate("tanggal_pinjam"),
                        rs.getDate("tanggal_kembali_rencana"),
                        rs.getInt("lama_sewa_hari"),
                        rs.getBigDecimal("total_sewa"),
                        rs.getBigDecimal("total_denda"),
                        rs.getBigDecimal("total_tagihan"),
                        rs.getString("status_transaksi")
                    });
                }
            }
        }
        return rows;
    }

    @Override
    public List<Object[]> getLaporanPengembalian(LocalDate dari, LocalDate sampai) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT pg.kode_pengembalian, p.kode_peminjaman, pm.nama_lengkap, pg.tanggal_pengembalian, "
                + "b.nama_barang, dp.jumlah_baik, dp.jumlah_rusak, dp.jumlah_hilang, "
                + "dp.hari_terlambat, dp.denda_keterlambatan "
                + "FROM pengembalian pg "
                + "JOIN peminjaman p ON p.id_peminjaman = pg.id_peminjaman "
                + "JOIN peminjam pm ON pm.id_peminjam = p.id_peminjam "
                + "JOIN detail_pengembalian dp ON dp.id_pengembalian = pg.id_pengembalian "
                + "JOIN detail_peminjaman d ON d.id_detail = dp.id_detail_peminjaman "
                + "JOIN barang b ON b.id_barang = d.id_barang "
                + "WHERE 1=1 ");
        if (dari != null) {
            sql.append("AND pg.tanggal_pengembalian >= ? ");
        }
        if (sampai != null) {
            sql.append("AND pg.tanggal_pengembalian <= ? ");
        }
        sql.append("ORDER BY pg.tanggal_pengembalian DESC, pg.id_pengembalian DESC");

        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (dari != null) {
                ps.setDate(idx++, Date.valueOf(dari));
            }
            if (sampai != null) {
                ps.setDate(idx, Date.valueOf(sampai));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getString("kode_pengembalian"),
                        rs.getString("kode_peminjaman"),
                        rs.getString("nama_lengkap"),
                        rs.getDate("tanggal_pengembalian"),
                        rs.getString("nama_barang"),
                        rs.getInt("jumlah_baik"),
                        rs.getInt("jumlah_rusak"),
                        rs.getInt("jumlah_hilang"),
                        rs.getInt("hari_terlambat"),
                        rs.getBigDecimal("denda_keterlambatan")
                    });
                }
            }
        }
        return rows;
    }

    @Override
    public List<Object[]> getLaporanStok(String keyword) throws SQLException {
        String kw = keyword == null ? "" : keyword.trim();
        StringBuilder sql = new StringBuilder(
                "SELECT kode_barang, nama_barang, stok_total, stok_tersedia, stok_dipinjam, stok_perawatan "
                + "FROM v_stok_barang ");
        if (!kw.isEmpty()) {
            sql.append("WHERE kode_barang LIKE ? OR nama_barang LIKE ? ");
        }
        sql.append("ORDER BY kode_barang ASC");

        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (!kw.isEmpty()) {
                String pattern = "%" + kw + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getString("kode_barang"),
                        rs.getString("nama_barang"),
                        rs.getInt("stok_total"),
                        rs.getInt("stok_tersedia"),
                        rs.getInt("stok_dipinjam"),
                        rs.getInt("stok_perawatan")
                    });
                }
            }
        }
        return rows;
    }

    @Override
    public List<Object[]> getLaporanPembayaran(LocalDate dari, LocalDate sampai) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT p.kode_peminjaman, pm.nama_lengkap, p.tanggal_pinjam, p.total_tagihan, "
                + "COALESCE(bayar.total_bayar, 0) AS total_bayar, "
                + "COALESCE(bayar.total_refund, 0) AS total_refund, "
                + "COALESCE(bayar.total_bayar, 0) - COALESCE(bayar.total_refund, 0) AS pembayaran_bersih, "
                + "p.total_tagihan - (COALESCE(bayar.total_bayar, 0) - COALESCE(bayar.total_refund, 0)) AS sisa_tagihan, "
                + "p.status_transaksi "
                + "FROM peminjaman p "
                + "JOIN peminjam pm ON pm.id_peminjam = p.id_peminjam "
                + "LEFT JOIN ( "
                + "    SELECT id_peminjaman, "
                + "           SUM(CASE WHEN jenis_transaksi = 'PEMBAYARAN' THEN jumlah ELSE 0 END) AS total_bayar, "
                + "           SUM(CASE WHEN jenis_transaksi = 'PENGEMBALIAN_DANA' THEN jumlah ELSE 0 END) AS total_refund "
                + "    FROM pembayaran GROUP BY id_peminjaman "
                + ") bayar ON bayar.id_peminjaman = p.id_peminjaman "
                + "WHERE 1=1 ");
        if (dari != null) {
            sql.append("AND p.tanggal_pinjam >= ? ");
        }
        if (sampai != null) {
            sql.append("AND p.tanggal_pinjam <= ? ");
        }
        sql.append("ORDER BY p.tanggal_pinjam DESC, p.id_peminjaman DESC");

        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (dari != null) {
                ps.setDate(idx++, Date.valueOf(dari));
            }
            if (sampai != null) {
                ps.setDate(idx, Date.valueOf(sampai));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal totalTagihan = rs.getBigDecimal("total_tagihan");
                    BigDecimal bersih = rs.getBigDecimal("pembayaran_bersih");
                    rows.add(new Object[]{
                        rs.getString("kode_peminjaman"),
                        rs.getString("nama_lengkap"),
                        rs.getDate("tanggal_pinjam"),
                        totalTagihan,
                        rs.getBigDecimal("total_bayar"),
                        rs.getBigDecimal("total_refund"),
                        bersih,
                        rs.getBigDecimal("sisa_tagihan"),
                        peminjaman_imple.hitungStatusPembayaran(totalTagihan, bersih)
                    });
                }
            }
        }
        return rows;
    }

    @Override
    public List<Object[]> getLaporanKeterlambatan() throws SQLException {
        String sql =
                "SELECT p.kode_peminjaman, pm.nama_lengkap, p.tanggal_pinjam, p.tanggal_kembali_rencana, "
                + "DATEDIFF(CURDATE(), p.tanggal_kembali_rencana) AS hari_terlambat, "
                + "b.nama_barang, "
                + "(d.jumlah_pinjam - COALESCE(SUM(dp.jumlah_baik + dp.jumlah_rusak + dp.jumlah_hilang), 0)) AS sisa_belum_kembali, "
                + "d.denda_per_hari, "
                + "(d.jumlah_pinjam - COALESCE(SUM(dp.jumlah_baik + dp.jumlah_rusak + dp.jumlah_hilang), 0)) "
                + "  * d.denda_per_hari * GREATEST(0, DATEDIFF(CURDATE(), p.tanggal_kembali_rencana)) AS estimasi_denda "
                + "FROM peminjaman p "
                + "JOIN peminjam pm ON pm.id_peminjam = p.id_peminjam "
                + "JOIN detail_peminjaman d ON d.id_peminjaman = p.id_peminjaman "
                + "JOIN barang b ON b.id_barang = d.id_barang "
                + "LEFT JOIN detail_pengembalian dp ON dp.id_detail_peminjaman = d.id_detail "
                + "WHERE p.status_transaksi = 'BERJALAN' AND CURDATE() > p.tanggal_kembali_rencana "
                + "GROUP BY p.id_peminjaman, p.kode_peminjaman, pm.nama_lengkap, p.tanggal_pinjam, "
                + "p.tanggal_kembali_rencana, d.id_detail, b.nama_barang, d.jumlah_pinjam, d.denda_per_hari "
                + "HAVING sisa_belum_kembali > 0 "
                + "ORDER BY p.tanggal_kembali_rencana ASC";

        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{
                    rs.getString("kode_peminjaman"),
                    rs.getString("nama_lengkap"),
                    rs.getDate("tanggal_pinjam"),
                    rs.getDate("tanggal_kembali_rencana"),
                    rs.getInt("hari_terlambat"),
                    rs.getString("nama_barang"),
                    rs.getInt("sisa_belum_kembali"),
                    rs.getBigDecimal("denda_per_hari"),
                    rs.getBigDecimal("estimasi_denda")
                });
            }
        }
        return rows;
    }
}
