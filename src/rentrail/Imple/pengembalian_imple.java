package rentrail.Imple;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import rentrail.Entity.detail_pengembalian_entity;
import rentrail.Entity.peminjaman_entity;
import rentrail.Entity.pengembalian_entity;
import rentrail.Interface.pengembalian_interface;
import rentrail.Koneksi.rentrail_koneksi;

public class pengembalian_imple implements pengembalian_interface {

    @Override
    public pengembalian_entity insertPengembalian(
            pengembalian_entity header,
            List<detail_pengembalian_entity> details
    ) throws SQLException {
        if (header == null || header.getIdPeminjaman() <= 0) {
            throw new SQLException("Pilih transaksi peminjaman terlebih dahulu.");
        }
        if (header.getTanggalPengembalian() == null) {
            throw new SQLException("Tanggal pengembalian wajib diisi.");
        }
        if (details == null || details.isEmpty()) {
            throw new SQLException("Masukkan minimal satu unit barang yang dikembalikan.");
        }

        List<detail_pengembalian_entity> validItems = new ArrayList<>();
        for (detail_pengembalian_entity d : details) {
            if (d.getJumlahBaik() < 0 || d.getJumlahRusak() < 0 || d.getJumlahHilang() < 0) {
                throw new SQLException("Jumlah kondisi barang tidak boleh negatif.");
            }
            if (d.getJumlahDiselesaikan() > 0) {
                validItems.add(d);
            }
        }
        if (validItems.isEmpty()) {
            throw new SQLException("Masukkan minimal satu unit barang yang dikembalikan.");
        }

        try (Connection conn = rentrail_koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try {
                LocalDate tanggalPinjam;
                LocalDate tanggalKembaliRencana;
                BigDecimal totalSewa;
                String statusTransaksi;

                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT tanggal_pinjam, tanggal_kembali_rencana, total_sewa, status_transaksi "
                        + "FROM peminjaman WHERE id_peminjaman = ? FOR UPDATE")) {
                    ps.setLong(1, header.getIdPeminjaman());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Transaksi peminjaman tidak ditemukan.");
                        }
                        tanggalPinjam = rs.getDate("tanggal_pinjam").toLocalDate();
                        tanggalKembaliRencana = rs.getDate("tanggal_kembali_rencana").toLocalDate();
                        totalSewa = rs.getBigDecimal("total_sewa");
                        statusTransaksi = rs.getString("status_transaksi");
                    }
                }

                if (!peminjaman_entity.STATUS_BERJALAN.equals(statusTransaksi)) {
                    throw new SQLException("Transaksi tidak berstatus BERJALAN.");
                }
                if (header.getTanggalPengembalian().isBefore(tanggalPinjam)) {
                    throw new SQLException("Tanggal pengembalian tidak boleh sebelum tanggal pinjam.");
                }

                long hariTerlambatLong = ChronoUnit.DAYS.between(tanggalKembaliRencana, header.getTanggalPengembalian());
                int hariTerlambat = (int) Math.max(0, hariTerlambatLong);

                String kodePengembalian = peminjaman_imple.generateUniqueCode(
                        conn, "pengembalian", "kode_pengembalian", "RET");
                header.setKodePengembalian(kodePengembalian);

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO pengembalian (kode_pengembalian, id_peminjaman, tanggal_pengembalian, catatan) "
                        + "VALUES (?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, kodePengembalian);
                    ps.setLong(2, header.getIdPeminjaman());
                    ps.setDate(3, Date.valueOf(header.getTanggalPengembalian()));
                    ps.setString(4, blankToNull(header.getCatatan()));
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            header.setIdPengembalian(rs.getLong(1));
                        }
                    }
                }

                String cekDetailSql =
                        "SELECT d.id_barang, b.nama_barang, d.jumlah_pinjam, d.denda_per_hari, "
                        + "COALESCE(SUM(dp.jumlah_baik + dp.jumlah_rusak + dp.jumlah_hilang), 0) AS sudah_selesai "
                        + "FROM detail_peminjaman d "
                        + "JOIN barang b ON b.id_barang = d.id_barang "
                        + "LEFT JOIN detail_pengembalian dp ON dp.id_detail_peminjaman = d.id_detail "
                        + "WHERE d.id_detail = ? AND d.id_peminjaman = ? "
                        + "GROUP BY d.id_barang, b.nama_barang, d.jumlah_pinjam, d.denda_per_hari";

                String insertDetailSql =
                        "INSERT INTO detail_pengembalian (id_pengembalian, id_detail_peminjaman, jumlah_baik, "
                        + "jumlah_rusak, jumlah_hilang, hari_terlambat, denda_keterlambatan, catatan) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

                String updateStokSql =
                        "UPDATE barang SET stok_tersedia = stok_tersedia + ?, "
                        + "stok_perawatan = stok_perawatan + ?, "
                        + "stok_total = stok_total - ? "
                        + "WHERE id_barang = ?";

                for (detail_pengembalian_entity d : validItems) {
                    int idBarang;
                    String namaBarang;
                    int jumlahPinjam;
                    int sudahSelesai;
                    BigDecimal dendaSnapshot;

                    try (PreparedStatement ps = conn.prepareStatement(cekDetailSql)) {
                        ps.setLong(1, d.getIdDetailPeminjaman());
                        ps.setLong(2, header.getIdPeminjaman());
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Detail peminjaman tidak ditemukan.");
                            }
                            idBarang = rs.getInt("id_barang");
                            namaBarang = rs.getString("nama_barang");
                            jumlahPinjam = rs.getInt("jumlah_pinjam");
                            sudahSelesai = rs.getInt("sudah_selesai");
                            dendaSnapshot = rs.getBigDecimal("denda_per_hari");
                        }
                    }

                    int sisa = jumlahPinjam - sudahSelesai;
                    int diselesaikan = d.getJumlahDiselesaikan();
                    if (diselesaikan > sisa) {
                        throw new SQLException("Jumlah pengembalian melebihi sisa barang yang dipinjam untuk '"
                                + namaBarang + "' (Sisa: " + sisa + ").");
                    }

                    BigDecimal dendaItem = dendaSnapshot
                            .multiply(BigDecimal.valueOf(diselesaikan))
                            .multiply(BigDecimal.valueOf(hariTerlambat));
                    d.setHariTerlambat(hariTerlambat);
                    d.setDendaKeterlambatan(dendaItem);
                    d.setIdPengembalian(header.getIdPengembalian());

                    // Lock baris barang sebelum update stok
                    try (PreparedStatement psLock = conn.prepareStatement(
                            "SELECT id_barang FROM barang WHERE id_barang = ? FOR UPDATE")) {
                        psLock.setInt(1, idBarang);
                        psLock.executeQuery();
                    }

                    try (PreparedStatement ps = conn.prepareStatement(insertDetailSql)) {
                        ps.setLong(1, header.getIdPengembalian());
                        ps.setLong(2, d.getIdDetailPeminjaman());
                        ps.setInt(3, d.getJumlahBaik());
                        ps.setInt(4, d.getJumlahRusak());
                        ps.setInt(5, d.getJumlahHilang());
                        ps.setInt(6, hariTerlambat);
                        ps.setBigDecimal(7, dendaItem);
                        ps.setString(8, blankToNull(d.getCatatan()));
                        ps.executeUpdate();
                    }

                    try (PreparedStatement ps = conn.prepareStatement(updateStokSql)) {
                        ps.setInt(1, d.getJumlahBaik());
                        ps.setInt(2, d.getJumlahRusak());
                        ps.setInt(3, d.getJumlahHilang());
                        ps.setInt(4, idBarang);
                        ps.executeUpdate();
                    }
                }

                // Hitung ulang total denda dari seluruh detail_pengembalian transaksi ini
                BigDecimal totalDenda = BigDecimal.ZERO;
                String sumDendaSql =
                        "SELECT COALESCE(SUM(dp.denda_keterlambatan), 0) "
                        + "FROM detail_pengembalian dp "
                        + "JOIN pengembalian pg ON pg.id_pengembalian = dp.id_pengembalian "
                        + "WHERE pg.id_peminjaman = ?";
                try (PreparedStatement ps = conn.prepareStatement(sumDendaSql)) {
                    ps.setLong(1, header.getIdPeminjaman());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            totalDenda = rs.getBigDecimal(1);
                        }
                    }
                }

                // Cek apakah seluruh item sudah selesai
                boolean semuaSelesai = true;
                String cekSisaSql =
                        "SELECT d.jumlah_pinjam - COALESCE(SUM(dp.jumlah_baik + dp.jumlah_rusak + dp.jumlah_hilang), 0) AS sisa "
                        + "FROM detail_peminjaman d "
                        + "LEFT JOIN detail_pengembalian dp ON dp.id_detail_peminjaman = d.id_detail "
                        + "WHERE d.id_peminjaman = ? "
                        + "GROUP BY d.id_detail, d.jumlah_pinjam";
                try (PreparedStatement ps = conn.prepareStatement(cekSisaSql)) {
                    ps.setLong(1, header.getIdPeminjaman());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            if (rs.getInt("sisa") > 0) {
                                semuaSelesai = false;
                                break;
                            }
                        }
                    }
                }

                String statusBaru = semuaSelesai
                        ? peminjaman_entity.STATUS_SELESAI
                        : peminjaman_entity.STATUS_BERJALAN;
                BigDecimal totalTagihanBaru = totalSewa.add(totalDenda);

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE peminjaman SET total_denda = ?, total_tagihan = ?, status_transaksi = ? "
                        + "WHERE id_peminjaman = ?")) {
                    ps.setBigDecimal(1, totalDenda);
                    ps.setBigDecimal(2, totalTagihanBaru);
                    ps.setString(3, statusBaru);
                    ps.setLong(4, header.getIdPeminjaman());
                    ps.executeUpdate();
                }

                header.setDetailList(validItems);
                conn.commit();
                return header;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    @Override
    public List<pengembalian_entity> getByPeminjaman(long idPeminjaman) throws SQLException {
        String sql =
                "SELECT pg.id_pengembalian, pg.kode_pengembalian, pg.id_peminjaman, "
                + "p.kode_peminjaman, pm.nama_lengkap AS nama_peminjam, "
                + "pg.tanggal_pengembalian, pg.catatan, pg.created_at "
                + "FROM pengembalian pg "
                + "JOIN peminjaman p ON p.id_peminjaman = pg.id_peminjaman "
                + "JOIN peminjam pm ON pm.id_peminjam = p.id_peminjam "
                + "WHERE pg.id_peminjaman = ? ORDER BY pg.id_pengembalian DESC";
        return queryList(sql, idPeminjaman);
    }

    @Override
    public List<pengembalian_entity> getAll() throws SQLException {
        String sql =
                "SELECT pg.id_pengembalian, pg.kode_pengembalian, pg.id_peminjaman, "
                + "p.kode_peminjaman, pm.nama_lengkap AS nama_peminjam, "
                + "pg.tanggal_pengembalian, pg.catatan, pg.created_at "
                + "FROM pengembalian pg "
                + "JOIN peminjaman p ON p.id_peminjaman = pg.id_peminjaman "
                + "JOIN peminjam pm ON pm.id_peminjam = p.id_peminjam "
                + "ORDER BY pg.id_pengembalian DESC";
        return queryList(sql, null);
    }

    private List<pengembalian_entity> queryList(String sql, Long idPeminjaman) throws SQLException {
        List<pengembalian_entity> list = new ArrayList<>();
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (idPeminjaman != null) {
                ps.setLong(1, idPeminjaman);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pengembalian_entity e = new pengembalian_entity();
                    e.setIdPengembalian(rs.getLong("id_pengembalian"));
                    e.setKodePengembalian(rs.getString("kode_pengembalian"));
                    e.setIdPeminjaman(rs.getLong("id_peminjaman"));
                    e.setKodePeminjaman(rs.getString("kode_peminjaman"));
                    e.setNamaPeminjam(rs.getString("nama_peminjam"));
                    Date d = rs.getDate("tanggal_pengembalian");
                    if (d != null) {
                        e.setTanggalPengembalian(d.toLocalDate());
                    }
                    e.setCatatan(rs.getString("catatan"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) {
                        e.setCreatedAt(ts.toLocalDateTime());
                    }
                    e.setDetailList(loadDetails(conn, e.getIdPengembalian()));
                    list.add(e);
                }
            }
        }
        return list;
    }

    private List<detail_pengembalian_entity> loadDetails(Connection conn, long idPengembalian) throws SQLException {
        List<detail_pengembalian_entity> details = new ArrayList<>();
        String sql =
                "SELECT dp.id_detail_pengembalian, dp.id_pengembalian, dp.id_detail_peminjaman, "
                + "d.id_barang, b.kode_barang, b.nama_barang, dp.jumlah_baik, dp.jumlah_rusak, "
                + "dp.jumlah_hilang, dp.hari_terlambat, dp.denda_keterlambatan, dp.catatan "
                + "FROM detail_pengembalian dp "
                + "JOIN detail_peminjaman d ON d.id_detail = dp.id_detail_peminjaman "
                + "JOIN barang b ON b.id_barang = d.id_barang "
                + "WHERE dp.id_pengembalian = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idPengembalian);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    detail_pengembalian_entity d = new detail_pengembalian_entity();
                    d.setIdDetailPengembalian(rs.getLong("id_detail_pengembalian"));
                    d.setIdPengembalian(rs.getLong("id_pengembalian"));
                    d.setIdDetailPeminjaman(rs.getLong("id_detail_peminjaman"));
                    d.setIdBarang(rs.getInt("id_barang"));
                    d.setKodeBarang(rs.getString("kode_barang"));
                    d.setNamaBarang(rs.getString("nama_barang"));
                    d.setJumlahBaik(rs.getInt("jumlah_baik"));
                    d.setJumlahRusak(rs.getInt("jumlah_rusak"));
                    d.setJumlahHilang(rs.getInt("jumlah_hilang"));
                    d.setHariTerlambat(rs.getInt("hari_terlambat"));
                    d.setDendaKeterlambatan(rs.getBigDecimal("denda_keterlambatan"));
                    d.setCatatan(rs.getString("catatan"));
                    details.add(d);
                }
            }
        }
        return details;
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
