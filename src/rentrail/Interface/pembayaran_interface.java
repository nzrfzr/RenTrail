package rentrail.Interface;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import rentrail.Entity.pembayaran_entity;

public interface pembayaran_interface {

    pembayaran_entity insertPembayaran(pembayaran_entity data) throws SQLException;

    pembayaran_entity insertRefund(pembayaran_entity data) throws SQLException;

    List<pembayaran_entity> getByPeminjaman(long idPeminjaman) throws SQLException;

    BigDecimal getPembayaranBersih(long idPeminjaman) throws SQLException;

    BigDecimal getSisaTagihan(long idPeminjaman) throws SQLException;
}
