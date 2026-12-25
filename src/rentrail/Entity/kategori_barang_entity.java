package rentrail.Entity;

import java.time.LocalDateTime;

public class kategori_barang_entity {

    private int idKategori;
    private String namaKategori;
    private String deskripsi;
    private boolean statusAktif;
    private LocalDateTime createdAt;

    public kategori_barang_entity() {
        this.statusAktif = true;
    }

    public kategori_barang_entity(int idKategori, String namaKategori, String deskripsi, boolean statusAktif) {
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
        this.deskripsi = deskripsi;
        this.statusAktif = statusAktif;
    }

    public int getIdKategori() {
        return idKategori;
    }

    public void setIdKategori(int idKategori) {
        this.idKategori = idKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public boolean isStatusAktif() {
        return statusAktif;
    }

    public void setStatusAktif(boolean statusAktif) {
        this.statusAktif = statusAktif;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return namaKategori != null ? namaKategori : "";
    }
}
