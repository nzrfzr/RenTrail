package rentrail.Interface;

import java.sql.SQLException;
import java.util.List;
import rentrail.Entity.detail_pengembalian_entity;
import rentrail.Entity.pengembalian_entity;

public interface pengembalian_interface {

    pengembalian_entity insertPengembalian(
            pengembalian_entity header,
            List<detail_pengembalian_entity> details
    ) throws SQLException;

    List<pengembalian_entity> getByPeminjaman(long idPeminjaman) throws SQLException;

    List<pengembalian_entity> getAll() throws SQLException;
}
