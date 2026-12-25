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
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import rentrail.Entity.detail_peminjaman_entity;
import rentrail.Entity.pembayaran_entity;
import rentrail.Entity.peminjaman_entity;
import rentrail.Interface.peminjaman_interface;
import rentrail.Koneksi.rentrail_koneksi;

public class peminjaman_imple implements peminjaman_interface {

    private static final DateTimeFormatter CODE_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private static final String BASE_LIST_SQL =
            "SELECT p.id_peminjaman, p.kode_peminjaman, p.id_peminjam, pm.nama_lengkap AS nama_peminjam, "
            + "p.tanggal_pinjam, p.tanggal_kembali_rencana, p.lama_sewa_hari, "
            + "p.total_sewa, p.total_denda, p.total_tagihan, p.status_transaksi, p.catatan, p.created_at, "
            + "COALESCE(bayar.pembayaran_bersih, 0) AS pembayaran_bersih, "
            + "EXISTS(SELECT 1 FROM pengembalian pg WHERE pg.id_peminjaman = p.id_peminjaman) AS ada_pengembalian "
            + "FROM peminjaman p "
            + "JOIN peminjam pm ON pm.id_peminjam = p.id_peminjam "
            + "LEFT JOIN ( "
            + "    SELECT id_peminjaman, "
            + "           SUM(CASE WHEN jenis_transaksi = 'PEMBAYARAN' THEN jumlah ELSE -jumlah END) AS pembayaran_bersih "
            + "    FROM pembayaran GROUP BY id_peminjaman "
            + ") bayar ON bayar.id_peminjaman = p.id_peminjaman ";

    @Override
    public peminjaman_entity insertTransaksi(
            peminjaman_entity header,
            List<detail_peminjaman_entity> details,
            BigDecimal pembayaranAwal,
            String metodePembayaran
    ) throws SQLException {
        if (header == null || header.getIdPeminjam() <= 0) {
            throw new SQLException("Pilih peminjam terlebih dahulu.");
        }
        if (header.getTanggalPinjam() == null || header.getTanggalKembaliRencana() == null) {
            throw new SQLException("Tanggal pinjam dan tanggal kembali rencana wajib diisi.");
        }
        long lamaHari = ChronoUnit.DAYS.between(header.getTanggalPinjam(), header.getTanggalKembaliRencana());
        if (lamaHari < 1) {
            throw new SQLException("Tanggal kembali harus setelah tanggal pinjam.");
        }
        if (details == null || details.isEmpty()) {
            throw new SQLException("Tambahkan minimal satu barang.");
        }
        if (pembayaranAwal != null && pembayaranAwal.compareTo(BigDecimal.ZERO) < 0) {
            throw new SQLException("Nominal pembayaran awal tidak boleh negatif.");
        }

        // Gabungkan item duplikat jika ada
        Map<Integer, Integer> qtyByBarang = new HashMap<>();
        for (detail_peminjaman_entity d : details) {
            if (d.getJumlahPinjam() <= 0) {
                throw new SQLException("Jumlah sewa harus lebih dari nol.");
            }
            qtyByBarang.merge(d.getIdBarang(), d.getJumlahPinjam(), Integer::sum);
        }

        try (Connection conn = rentrail_koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Validasi peminjam aktif
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT status_aktif FROM peminjam WHERE id_peminjam = ?")) {
                    ps.setInt(1, header.getIdPeminjam());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Data peminjam tidak ditemukan.");
                        }
                        if (!rs.getBoolean("status_aktif")) {
                            throw new SQLException("Peminjam tidak aktif dan tidak dapat melakukan transaksi baru.");
                        }
                    }
                }

                // Lock stok & buat snapshot tarif
                List<detail_peminjaman_entity> preparedDetails = new ArrayList<>();
                BigDecimal totalSewa = BigDecimal.ZERO;
                String lockBarangSql =
                        "SELECT id_barang, kode_barang, nama_barang, harga_sewa_per_hari, denda_per_hari, "
                        + "stok_tersedia, status_aktif FROM barang WHERE id_barang = ? FOR UPDATE";

                for (Map.Entry<Integer, Integer> entry : qtyByBarang.entrySet()) {
                    int idBarang = entry.getKey();
                    int jumlah = entry.getValue();
                    try (PreparedStatement ps = conn.prepareStatement(lockBarangSql)) {
                        ps.setInt(1, idBarang);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Barang tidak ditemukan (ID: " + idBarang + ").");
                            }
                            if (!rs.getBoolean("status_aktif")) {
                                throw new SQLException("Barang '" + rs.getString("nama_barang") + "' tidak aktif.");
                            }
                            int stokTersedia = rs.getInt("stok_tersedia");
                            if (jumlah > stokTersedia) {
                                throw new SQLException("Jumlah sewa melebihi stok tersedia untuk barang '"
                                        + rs.getString("nama_barang") + "' (Tersedia: " + stokTersedia + ").");
                            }
                            BigDecimal hargaSnapshot = rs.getBigDecimal("harga_sewa_per_hari");
                            BigDecimal dendaSnapshot = rs.getBigDecimal("denda_per_hari");
                            BigDecimal subtotal = hargaSnapshot
                                    .multiply(BigDecimal.valueOf(jumlah))
                                    .multiply(BigDecimal.valueOf(lamaHari));

                            detail_peminjaman_entity d = new detail_peminjaman_entity();
                            d.setIdBarang(idBarang);
                            d.setKodeBarang(rs.getString("kode_barang"));
                            d.setNamaBarang(rs.getString("nama_barang"));
                            d.setJumlahPinjam(jumlah);
                            d.setHargaSewaPerHari(hargaSnapshot);
                            d.setDendaPerHari(dendaSnapshot);
                            d.setSubtotalSewa(subtotal);
                            preparedDetails.add(d);

                            totalSewa = totalSewa.add(subtotal);
                        }
                    }
                }

                if (pembayaranAwal != null && pembayaranAwal.compareTo(totalSewa) > 0) {
                    throw new SQLException("Nominal pembayaran awal melebihi total tagihan.");
                }

                String kodeTransaksi = generateUniqueCode(conn, "peminjaman", "kode_peminjaman", "TRX");
                header.setKodePeminjaman(kodeTransaksi);
                header.setLamaSewaHari((int) lamaHari);
                header.setTotalSewa(totalSewa);
                header.setTotalDenda(BigDecimal.ZERO);
                header.setTotalTagihan(totalSewa);
                header.setStatusTransaksi(peminjaman_entity.STATUS_BERJALAN);

                String insertHeaderSql =
                        "INSERT INTO peminjaman (kode_peminjaman, id_peminjam, tanggal_pinjam, tanggal_kembali_rencana, "
                        + "lama_sewa_hari, total_sewa, total_denda, total_tagihan, status_transaksi, catatan) "
                        + "VALUES (?, ?, ?, ?, ?, ?, 0.00, ?, 'BERJALAN', ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertHeaderSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, kodeTransaksi);
                    ps.setInt(2, header.getIdPeminjam());
                    ps.setDate(3, Date.valueOf(header.getTanggalPinjam()));
                    ps.setDate(4, Date.valueOf(header.getTanggalKembaliRencana()));
                    ps.setInt(5, (int) lamaHari);
                    ps.setBigDecimal(6, totalSewa);
                    ps.setBigDecimal(7, totalSewa);
                    ps.setString(8, blankToNull(header.getCatatan()));
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            header.setIdPeminjaman(rs.getLong(1));
                        }
                    }
                }

                String insertDetailSql =
                        "INSERT INTO detail_peminjaman (id_peminjaman, id_barang, jumlah_pinjam, "
                        + "harga_sewa_per_hari, denda_per_hari, subtotal_sewa) VALUES (?, ?, ?, ?, ?, ?)";
                String updateStokSql =
                        "UPDATE barang SET stok_tersedia = stok_tersedia - ? WHERE id_barang = ?";
                try (PreparedStatement psDetail = conn.prepareStatement(insertDetailSql, Statement.RETURN_GENERATED_KEYS);
                     PreparedStatement psStok = conn.prepareStatement(updateStokSql)) {
                    for (detail_peminjaman_entity d : preparedDetails) {
                        d.setIdPeminjaman(header.getIdPeminjaman());
                        psDetail.setLong(1, header.getIdPeminjaman());
                        psDetail.setInt(2, d.getIdBarang());
                        psDetail.setInt(3, d.getJumlahPinjam());
                        psDetail.setBigDecimal(4, d.getHargaSewaPerHari());
                        psDetail.setBigDecimal(5, d.getDendaPerHari());
                        psDetail.setBigDecimal(6, d.getSubtotalSewa());
                        psDetail.executeUpdate();
                        try (ResultSet rs = psDetail.getGeneratedKeys()) {
                            if (rs.next()) {
                                d.setIdDetail(rs.getLong(1));
                            }
                        }

                        psStok.setInt(1, d.getJumlahPinjam());
                        psStok.setInt(2, d.getIdBarang());
                        psStok.executeUpdate();
                    }
                }

                // Pembayaran awal opsional
                if (pembayaranAwal != null && pembayaranAwal.compareTo(BigDecimal.ZERO) > 0) {
                    String kodeBayar = generateUniqueCode(conn, "pembayaran", "kode_pembayaran", "PAY");
                    String metode = (metodePembayaran == null || metodePembayaran.isBlank())
                            ? pembayaran_entity.METODE_TUNAI : metodePembayaran;
                    String insertBayarSql =
                            "INSERT INTO pembayaran (kode_pembayaran, id_peminjaman, jenis_transaksi, jumlah, metode_pembayaran, catatan) "
                            + "VALUES (?, ?, 'PEMBAYARAN', ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(insertBayarSql)) {
                        ps.setString(1, kodeBayar);
                        ps.setLong(2, header.getIdPeminjaman());
                        ps.setBigDecimal(3, pembayaranAwal);
                        ps.setString(4, metode);
                        ps.setString(5, "Pembayaran awal saat transaksi dibuat");
                        ps.executeUpdate();
                    }
                }

                header.setDetailList(preparedDetails);
                conn.commit();
                return header;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    @Override
    public void updateTransaksi(peminjaman_entity header, List<detail_peminjaman_entity> newDetails) throws SQLException {
        if (header == null || header.getIdPeminjaman() <= 0) {
            throw new SQLException("Data transaksi tidak valid.");
        }
        if (header.getTanggalPinjam() == null || header.getTanggalKembaliRencana() == null) {
            throw new SQLException("Tanggal pinjam dan tanggal kembali rencana wajib diisi.");
        }
        long lamaHari = ChronoUnit.DAYS.between(header.getTanggalPinjam(), header.getTanggalKembaliRencana());
        if (lamaHari < 1) {
            throw new SQLException("Tanggal kembali harus setelah tanggal pinjam.");
        }
        if (newDetails == null || newDetails.isEmpty()) {
            throw new SQLException("Tambahkan minimal satu barang.");
        }

        try (Connection conn = rentrail_koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Lock header
                String status;
                BigDecimal totalDenda;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT status_transaksi, total_denda FROM peminjaman WHERE id_peminjaman = ? FOR UPDATE")) {
                    ps.setLong(1, header.getIdPeminjaman());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Transaksi tidak ditemukan.");
                        }
                        status = rs.getString("status_transaksi");
                        totalDenda = rs.getBigDecimal("total_denda");
                    }
                }
                if (!peminjaman_entity.STATUS_BERJALAN.equals(status)) {
                    throw new SQLException("Hanya transaksi BERJALAN yang dapat diedit.");
                }
                if (hasPengembalian(conn, header.getIdPeminjaman())) {
                    throw new SQLException("Transaksi sudah memiliki pengembalian; hanya catatan yang dapat diedit.");
                }

                // Ambil detail lama
                Map<Integer, detail_peminjaman_entity> oldByBarang = new HashMap<>();
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_detail, id_barang, jumlah_pinjam, harga_sewa_per_hari, denda_per_hari "
                        + "FROM detail_peminjaman WHERE id_peminjaman = ?")) {
                    ps.setLong(1, header.getIdPeminjaman());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            detail_peminjaman_entity d = new detail_peminjaman_entity();
                            d.setIdDetail(rs.getLong("id_detail"));
                            d.setIdBarang(rs.getInt("id_barang"));
                            d.setJumlahPinjam(rs.getInt("jumlah_pinjam"));
                            d.setHargaSewaPerHari(rs.getBigDecimal("harga_sewa_per_hari"));
                            d.setDendaPerHari(rs.getBigDecimal("denda_per_hari"));
                            oldByBarang.put(d.getIdBarang(), d);
                        }
                    }
                }

                // Gabungkan detail baru
                Map<Integer, Integer> newQtyByBarang = new HashMap<>();
                for (detail_peminjaman_entity d : newDetails) {
                    if (d.getJumlahPinjam() <= 0) {
                        throw new SQLException("Jumlah sewa harus lebih dari nol.");
                    }
                    newQtyByBarang.merge(d.getIdBarang(), d.getJumlahPinjam(), Integer::sum);
                }

                // Kembalikan stok item yang dihapus
                for (detail_peminjaman_entity old : oldByBarang.values()) {
                    if (!newQtyByBarang.containsKey(old.getIdBarang())) {
                        try (PreparedStatement ps = conn.prepareStatement(
                                "UPDATE barang SET stok_tersedia = stok_tersedia + ? WHERE id_barang = ?")) {
                            ps.setInt(1, old.getJumlahPinjam());
                            ps.setInt(2, old.getIdBarang());
                            ps.executeUpdate();
                        }
                        try (PreparedStatement ps = conn.prepareStatement(
                                "DELETE FROM detail_peminjaman WHERE id_detail = ?")) {
                            ps.setLong(1, old.getIdDetail());
                            ps.executeUpdate();
                        }
                    }
                }

                BigDecimal totalSewa = BigDecimal.ZERO;
                for (Map.Entry<Integer, Integer> entry : newQtyByBarang.entrySet()) {
                    int idBarang = entry.getKey();
                    int newQty = entry.getValue();
                    detail_peminjaman_entity old = oldByBarang.get(idBarang);

                    // Lock barang
                    int stokTersedia;
                    BigDecimal hargaMaster;
                    BigDecimal dendaMaster;
                    String namaBarang;
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT nama_barang, stok_tersedia, harga_sewa_per_hari, denda_per_hari "
                            + "FROM barang WHERE id_barang = ? FOR UPDATE")) {
                        ps.setInt(1, idBarang);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Barang tidak ditemukan.");
                            }
                            namaBarang = rs.getString("nama_barang");
                            stokTersedia = rs.getInt("stok_tersedia");
                            hargaMaster = rs.getBigDecimal("harga_sewa_per_hari");
                            dendaMaster = rs.getBigDecimal("denda_per_hari");
                        }
                    }

                    int delta = (old == null) ? newQty : (newQty - old.getJumlahPinjam());
                    if (delta > stokTersedia) {
                        throw new SQLException("Stok tidak mencukupi untuk barang '" + namaBarang
                                + "' (Tersedia tambahan: " + stokTersedia + ").");
                    }

                    BigDecimal hargaSnapshot = (old != null) ? old.getHargaSewaPerHari() : hargaMaster;
                    BigDecimal dendaSnapshot = (old != null) ? old.getDendaPerHari() : dendaMaster;
                    BigDecimal subtotal = hargaSnapshot
                            .multiply(BigDecimal.valueOf(newQty))
                            .multiply(BigDecimal.valueOf(lamaHari));
                    totalSewa = totalSewa.add(subtotal);

                    if (delta != 0) {
                        try (PreparedStatement ps = conn.prepareStatement(
                                "UPDATE barang SET stok_tersedia = stok_tersedia - ? WHERE id_barang = ?")) {
                            ps.setInt(1, delta);
                            ps.setInt(2, idBarang);
                            ps.executeUpdate();
                        }
                    }

                    if (old == null) {
                        try (PreparedStatement ps = conn.prepareStatement(
                                "INSERT INTO detail_peminjaman (id_peminjaman, id_barang, jumlah_pinjam, "
                                + "harga_sewa_per_hari, denda_per_hari, subtotal_sewa) VALUES (?, ?, ?, ?, ?, ?)")) {
                            ps.setLong(1, header.getIdPeminjaman());
                            ps.setInt(2, idBarang);
                            ps.setInt(3, newQty);
                            ps.setBigDecimal(4, hargaSnapshot);
                            ps.setBigDecimal(5, dendaSnapshot);
                            ps.setBigDecimal(6, subtotal);
                            ps.executeUpdate();
                        }
                    } else {
                        try (PreparedStatement ps = conn.prepareStatement(
                                "UPDATE detail_peminjaman SET jumlah_pinjam = ?, subtotal_sewa = ? WHERE id_detail = ?")) {
                            ps.setInt(1, newQty);
                            ps.setBigDecimal(2, subtotal);
                            ps.setLong(3, old.getIdDetail());
                            ps.executeUpdate();
                        }
                    }
                }

                BigDecimal totalTagihan = totalSewa.add(totalDenda);
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE peminjaman SET id_peminjam = ?, tanggal_pinjam = ?, tanggal_kembali_rencana = ?, "
                        + "lama_sewa_hari = ?, total_sewa = ?, total_tagihan = ?, catatan = ? WHERE id_peminjaman = ?")) {
                    ps.setInt(1, header.getIdPeminjam());
                    ps.setDate(2, Date.valueOf(header.getTanggalPinjam()));
                    ps.setDate(3, Date.valueOf(header.getTanggalKembaliRencana()));
                    ps.setInt(4, (int) lamaHari);
                    ps.setBigDecimal(5, totalSewa);
                    ps.setBigDecimal(6, totalTagihan);
                    ps.setString(7, blankToNull(header.getCatatan()));
                    ps.setLong(8, header.getIdPeminjaman());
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
    public void updateCatatan(long idPeminjaman, String catatan) throws SQLException {
        String sql = "UPDATE peminjaman SET catatan = ? WHERE id_peminjaman = ?";
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, blankToNull(catatan));
            ps.setLong(2, idPeminjaman);
            ps.executeUpdate();
        }
    }

    @Override
    public void batalkan(long idPeminjaman, String metodeRefund, String catatan) throws SQLException {
        try (Connection conn = rentrail_koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String status;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT status_transaksi FROM peminjaman WHERE id_peminjaman = ? FOR UPDATE")) {
                    ps.setLong(1, idPeminjaman);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Transaksi tidak ditemukan.");
                        }
                        status = rs.getString("status_transaksi");
                    }
                }
                if (!peminjaman_entity.STATUS_BERJALAN.equals(status)) {
                    throw new SQLException("Hanya transaksi BERJALAN yang dapat dibatalkan.");
                }
                if (hasPengembalian(conn, idPeminjaman)) {
                    throw new SQLException("Transaksi tidak dapat dibatalkan karena sudah ada pengembalian.");
                }

                // Kembalikan stok seluruh item
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_barang, jumlah_pinjam FROM detail_peminjaman WHERE id_peminjaman = ?")) {
                    ps.setLong(1, idPeminjaman);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            try (PreparedStatement upd = conn.prepareStatement(
                                    "UPDATE barang SET stok_tersedia = stok_tersedia + ? WHERE id_barang = ?")) {
                                upd.setInt(1, rs.getInt("jumlah_pinjam"));
                                upd.setInt(2, rs.getInt("id_barang"));
                                upd.executeUpdate();
                            }
                        }
                    }
                }

                // Refund jika ada pembayaran bersih > 0
                BigDecimal pembayaranBersih = getPembayaranBersihInternal(conn, idPeminjaman);
                if (pembayaranBersih.compareTo(BigDecimal.ZERO) > 0) {
                    String kodeRefund = generateUniqueCode(conn, "pembayaran", "kode_pembayaran", "RFD");
                    String metode = (metodeRefund == null || metodeRefund.isBlank())
                            ? pembayaran_entity.METODE_TUNAI : metodeRefund;
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO pembayaran (kode_pembayaran, id_peminjaman, jenis_transaksi, jumlah, metode_pembayaran, catatan) "
                            + "VALUES (?, ?, 'PENGEMBALIAN_DANA', ?, ?, ?)")) {
                        ps.setString(1, kodeRefund);
                        ps.setLong(2, idPeminjaman);
                        ps.setBigDecimal(3, pembayaranBersih);
                        ps.setString(4, metode);
                        ps.setString(5, catatan != null && !catatan.isBlank()
                                ? catatan.trim() : "Pengembalian dana pembatalan transaksi");
                        ps.executeUpdate();
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE peminjaman SET status_transaksi = 'DIBATALKAN', catatan = CONCAT(COALESCE(catatan, ''), ?) "
                        + "WHERE id_peminjaman = ?")) {
                    String note = (catatan == null || catatan.isBlank()) ? "" : "\n[Dibatalkan] " + catatan.trim();
                    ps.setString(1, note);
                    ps.setLong(2, idPeminjaman);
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
    public List<peminjaman_entity> getAll() throws SQLException {
        return queryList(BASE_LIST_SQL + "ORDER BY p.id_peminjaman DESC", null, null);
    }

    @Override
    public List<peminjaman_entity> getBerjalan() throws SQLException {
        return queryList(BASE_LIST_SQL + "WHERE p.status_transaksi = 'BERJALAN' ORDER BY p.id_peminjaman DESC", null, null);
    }

    @Override
    public List<peminjaman_entity> search(String keyword, String statusFilter) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_LIST_SQL).append("WHERE 1=1 ");
        String kw = keyword == null ? "" : keyword.trim();
        String st = (statusFilter == null || statusFilter.equalsIgnoreCase("SEMUA")) ? "" : statusFilter.trim();
        if (!kw.isEmpty()) {
            sql.append("AND (p.kode_peminjaman LIKE ? OR pm.nama_lengkap LIKE ?) ");
        }
        if (!st.isEmpty()) {
            sql.append("AND p.status_transaksi = ? ");
        }
        sql.append("ORDER BY p.id_peminjaman DESC");
        return queryList(sql.toString(), kw.isEmpty() ? null : "%" + kw + "%", st.isEmpty() ? null : st);
    }

    @Override
    public peminjaman_entity getById(long idPeminjaman) throws SQLException {
        String sql = BASE_LIST_SQL + "WHERE p.id_peminjaman = ?";
        try (Connection conn = rentrail_koneksi.getConnection()) {
            peminjaman_entity header = null;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, idPeminjaman);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        header = mapHeader(rs);
                    }
                }
            }
            if (header == null) {
                return null;
            }

            String detailSql =
                    "SELECT d.id_detail, d.id_peminjaman, d.id_barang, b.kode_barang, b.nama_barang, "
                    + "b.stok_tersedia, d.jumlah_pinjam, d.harga_sewa_per_hari, d.denda_per_hari, d.subtotal_sewa, "
                    + "COALESCE(SUM(dp.jumlah_baik + dp.jumlah_rusak + dp.jumlah_hilang), 0) AS jumlah_diselesaikan "
                    + "FROM detail_peminjaman d "
                    + "JOIN barang b ON b.id_barang = d.id_barang "
                    + "LEFT JOIN detail_pengembalian dp ON dp.id_detail_peminjaman = d.id_detail "
                    + "WHERE d.id_peminjaman = ? "
                    + "GROUP BY d.id_detail, d.id_peminjaman, d.id_barang, b.kode_barang, b.nama_barang, "
                    + "b.stok_tersedia, d.jumlah_pinjam, d.harga_sewa_per_hari, d.denda_per_hari, d.subtotal_sewa "
                    + "ORDER BY d.id_detail ASC";
            List<detail_peminjaman_entity> details = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(detailSql)) {
                ps.setLong(1, idPeminjaman);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        detail_peminjaman_entity d = new detail_peminjaman_entity();
                        d.setIdDetail(rs.getLong("id_detail"));
                        d.setIdPeminjaman(rs.getLong("id_peminjaman"));
                        d.setIdBarang(rs.getInt("id_barang"));
                        d.setKodeBarang(rs.getString("kode_barang"));
                        d.setNamaBarang(rs.getString("nama_barang"));
                        d.setStokTersedia(rs.getInt("stok_tersedia"));
                        d.setJumlahPinjam(rs.getInt("jumlah_pinjam"));
                        d.setJumlahDiselesaikan(rs.getInt("jumlah_diselesaikan"));
                        d.setHargaSewaPerHari(rs.getBigDecimal("harga_sewa_per_hari"));
                        d.setDendaPerHari(rs.getBigDecimal("denda_per_hari"));
                        d.setSubtotalSewa(rs.getBigDecimal("subtotal_sewa"));
                        details.add(d);
                    }
                }
            }
            header.setDetailList(details);
            return header;
        }
    }

    private List<peminjaman_entity> queryList(String sql, String pattern, String status) throws SQLException {
        List<peminjaman_entity> list = new ArrayList<>();
        try (Connection conn = rentrail_koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            if (pattern != null) {
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
            }
            if (status != null) {
                ps.setString(idx, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapHeader(rs));
                }
            }
        }
        return list;
    }

    private peminjaman_entity mapHeader(ResultSet rs) throws SQLException {
        peminjaman_entity e = new peminjaman_entity();
        e.setIdPeminjaman(rs.getLong("id_peminjaman"));
        e.setKodePeminjaman(rs.getString("kode_peminjaman"));
        e.setIdPeminjam(rs.getInt("id_peminjam"));
        e.setNamaPeminjam(rs.getString("nama_peminjam"));
        Date tPinjam = rs.getDate("tanggal_pinjam");
        if (tPinjam != null) {
            e.setTanggalPinjam(tPinjam.toLocalDate());
        }
        Date tKembali = rs.getDate("tanggal_kembali_rencana");
        if (tKembali != null) {
            e.setTanggalKembaliRencana(tKembali.toLocalDate());
        }
        e.setLamaSewaHari(rs.getInt("lama_sewa_hari"));
        BigDecimal totalSewa = rs.getBigDecimal("total_sewa");
        BigDecimal totalDenda = rs.getBigDecimal("total_denda");
        BigDecimal totalTagihan = rs.getBigDecimal("total_tagihan");
        BigDecimal bayarBersih = rs.getBigDecimal("pembayaran_bersih");
        if (bayarBersih == null) {
            bayarBersih = BigDecimal.ZERO;
        }
        BigDecimal sisa = totalTagihan.subtract(bayarBersih);
        e.setTotalSewa(totalSewa);
        e.setTotalDenda(totalDenda);
        e.setTotalTagihan(totalTagihan);
        e.setPembayaranBersih(bayarBersih);
        e.setSisaTagihan(sisa);
        e.setStatusTransaksi(rs.getString("status_transaksi"));
        e.setStatusPembayaran(hitungStatusPembayaran(totalTagihan, bayarBersih));
        e.setCatatan(rs.getString("catatan"));
        e.setAdaPengembalian(rs.getBoolean("ada_pengembalian"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            e.setCreatedAt(ts.toLocalDateTime());
        }
        return e;
    }

    static String hitungStatusPembayaran(BigDecimal totalTagihan, BigDecimal pembayaranBersih) {
        if (totalTagihan.compareTo(BigDecimal.ZERO) > 0 && pembayaranBersih.compareTo(BigDecimal.ZERO) <= 0) {
            return "BELUM_BAYAR";
        }
        if (pembayaranBersih.compareTo(totalTagihan) >= 0) {
            return "LUNAS";
        }
        return "DP";
    }

    private boolean hasPengembalian(Connection conn, long idPeminjaman) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM pengembalian WHERE id_peminjaman = ? LIMIT 1")) {
            ps.setLong(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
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

    static String generateUniqueCode(Connection conn, String table, String column, String prefix) throws SQLException {
        String datePart = LocalDate.now().format(CODE_DATE);
        for (int i = 0; i < 10; i++) {
            String suffix = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
            String code = prefix + "-" + datePart + "-" + suffix;
            String checkSql = "SELECT 1 FROM " + table + " WHERE " + column + " = ? LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setString(1, code);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return code;
                    }
                }
            }
        }
        throw new SQLException("Gagal menghasilkan kode unik untuk " + prefix + ".");
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
