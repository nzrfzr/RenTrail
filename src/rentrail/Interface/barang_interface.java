package rentrail.Interface;

import java.sql.SQLException;
import java.util.List;
import rentrail.Entity.barang_entity;

public interface barang_interface {

    barang_entity insert(barang_entity data) throws SQLException;

    void update(barang_entity data) throws SQLException;

    void setAktif(int idBarang, boolean aktif) throws SQLException;

    List<barang_entity> getAll() throws SQLException;

    List<barang_entity> getAktifTersedia() throws SQLException;

    List<barang_entity> search(String keyword) throws SQLException;

    barang_entity getById(int idBarang) throws SQLException;
}
