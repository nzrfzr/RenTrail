package rentrail.Interface;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface laporan_interface {

    List<Object[]> getLaporanPeminjaman(LocalDate dari, LocalDate sampai, String status) throws SQLException;

    List<Object[]> getLaporanPengembalian(LocalDate dari, LocalDate sampai) throws SQLException;

    List<Object[]> getLaporanStok(String keyword) throws SQLException;

    List<Object[]> getLaporanPembayaran(LocalDate dari, LocalDate sampai) throws SQLException;

    List<Object[]> getLaporanKeterlambatan() throws SQLException;
}
