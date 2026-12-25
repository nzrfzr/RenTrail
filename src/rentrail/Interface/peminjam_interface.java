package rentrail.Interface;

import java.sql.SQLException;
import java.util.List;
import rentrail.Entity.peminjam_entity;

public interface peminjam_interface {

    peminjam_entity insert(peminjam_entity data) throws SQLException;

    void update(peminjam_entity data) throws SQLException;

    void setAktif(int idPeminjam, boolean aktif) throws SQLException;

    List<peminjam_entity> getAll() throws SQLException;

    List<peminjam_entity> getAktif() throws SQLException;

    List<peminjam_entity> search(String keyword) throws SQLException;
}
