package rentrail.Interface;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import rentrail.Entity.detail_peminjaman_entity;
import rentrail.Entity.peminjaman_entity;

public interface peminjaman_interface {

    peminjaman_entity insertTransaksi(
            peminjaman_entity header,
            List<detail_peminjaman_entity> details,
            BigDecimal pembayaranAwal,
            String metodePembayaran
    ) throws SQLException;

    void updateTransaksi(peminjaman_entity header, List<detail_peminjaman_entity> details) throws SQLException;

    void updateCatatan(long idPeminjaman, String catatan) throws SQLException;

    void batalkan(long idPeminjaman, String metodeRefund, String catatan) throws SQLException;

    List<peminjaman_entity> getAll() throws SQLException;

    List<peminjaman_entity> getBerjalan() throws SQLException;

    List<peminjaman_entity> search(String keyword, String statusFilter) throws SQLException;

    peminjaman_entity getById(long idPeminjaman) throws SQLException;
}
