package rentrail.Interface;

import java.sql.SQLException;
import java.util.List;
import rentrail.Entity.kategori_barang_entity;

public interface kategori_barang_interface {

    kategori_barang_entity insert(kategori_barang_entity data) throws SQLException;

    void update(kategori_barang_entity data) throws SQLException;

    void setAktif(int idKategori, boolean aktif) throws SQLException;

    List<kategori_barang_entity> getAll() throws SQLException;

    List<kategori_barang_entity> getAktif() throws SQLException;

    List<kategori_barang_entity> search(String keyword) throws SQLException;
}
