package rentrail.Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class barang_entity {

    private int idBarang;
    private String kodeBarang;
    private String namaBarang;
    private int idKategori;
    private String namaKategori;
    private BigDecimal hargaSewaPerHari;
    private BigDecimal dendaPerHari;
    private int stokTotal;
    private int stokTersedia;
    private int stokPerawatan;
    private String deskripsi;
    private boolean statusAktif;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public barang_entity() {
        this.hargaSewaPerHari = BigDecimal.ZERO;
        this.dendaPerHari = BigDecimal.ZERO;
        this.statusAktif = true;
    }

    public int getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(int idBarang) {
        this.idBarang = idBarang;
    }

    public String getKodeBarang() {
        return kodeBarang;
    }

    public void setKodeBarang(String kodeBarang) {
        this.kodeBarang = kodeBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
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

    public BigDecimal getHargaSewaPerHari() {
        return hargaSewaPerHari;
    }

    public void setHargaSewaPerHari(BigDecimal hargaSewaPerHari) {
        this.hargaSewaPerHari = hargaSewaPerHari;
    }

    public BigDecimal getDendaPerHari() {
        return dendaPerHari;
    }

    public void setDendaPerHari(BigDecimal dendaPerHari) {
        this.dendaPerHari = dendaPerHari;
    }

    public int getStokTotal() {
        return stokTotal;
    }

    public void setStokTotal(int stokTotal) {
        this.stokTotal = stokTotal;
    }

    public int getStokTersedia() {
        return stokTersedia;
    }

    public void setStokTersedia(int stokTersedia) {
        this.stokTersedia = stokTersedia;
    }

    public int getStokPerawatan() {
        return stokPerawatan;
    }

    public void setStokPerawatan(int stokPerawatan) {
        this.stokPerawatan = stokPerawatan;
    }

    public int getStokDipinjam() {
        return stokTotal - stokTersedia - stokPerawatan;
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

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return (kodeBarang != null ? kodeBarang + " - " : "")
                + (namaBarang != null ? namaBarang : "")
                + " (Stok: " + stokTersedia + ")";
    }
}
