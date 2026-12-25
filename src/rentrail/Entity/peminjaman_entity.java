package rentrail.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class peminjaman_entity {

    public static final String STATUS_BERJALAN = "BERJALAN";
    public static final String STATUS_SELESAI = "SELESAI";
    public static final String STATUS_DIBATALKAN = "DIBATALKAN";

    private long idPeminjaman;
    private String kodePeminjaman;
    private int idPeminjam;
    private String namaPeminjam;
    private LocalDate tanggalPinjam;
    private LocalDate tanggalKembaliRencana;
    private int lamaSewaHari;
    private BigDecimal totalSewa;
    private BigDecimal totalDenda;
    private BigDecimal totalTagihan;
    private BigDecimal pembayaranBersih;
    private BigDecimal sisaTagihan;
    private String statusTransaksi;
    private String statusPembayaran;
    private String catatan;
    private LocalDateTime createdAt;
    private boolean adaPengembalian;
    private List<detail_peminjaman_entity> detailList;

    public peminjaman_entity() {
        this.totalSewa = BigDecimal.ZERO;
        this.totalDenda = BigDecimal.ZERO;
        this.totalTagihan = BigDecimal.ZERO;
        this.pembayaranBersih = BigDecimal.ZERO;
        this.sisaTagihan = BigDecimal.ZERO;
        this.statusTransaksi = STATUS_BERJALAN;
        this.detailList = new ArrayList<>();
    }

    public long getIdPeminjaman() {
        return idPeminjaman;
    }

    public void setIdPeminjaman(long idPeminjaman) {
        this.idPeminjaman = idPeminjaman;
    }

    public String getKodePeminjaman() {
        return kodePeminjaman;
    }

    public void setKodePeminjaman(String kodePeminjaman) {
        this.kodePeminjaman = kodePeminjaman;
    }

    public int getIdPeminjam() {
        return idPeminjam;
    }

    public void setIdPeminjam(int idPeminjam) {
        this.idPeminjam = idPeminjam;
    }

    public String getNamaPeminjam() {
        return namaPeminjam;
    }

    public void setNamaPeminjam(String namaPeminjam) {
        this.namaPeminjam = namaPeminjam;
    }

    public LocalDate getTanggalPinjam() {
        return tanggalPinjam;
    }

    public void setTanggalPinjam(LocalDate tanggalPinjam) {
        this.tanggalPinjam = tanggalPinjam;
    }

    public LocalDate getTanggalKembaliRencana() {
        return tanggalKembaliRencana;
    }

    public void setTanggalKembaliRencana(LocalDate tanggalKembaliRencana) {
        this.tanggalKembaliRencana = tanggalKembaliRencana;
    }

    public int getLamaSewaHari() {
        return lamaSewaHari;
    }

    public void setLamaSewaHari(int lamaSewaHari) {
        this.lamaSewaHari = lamaSewaHari;
    }

    public BigDecimal getTotalSewa() {
        return totalSewa;
    }

    public void setTotalSewa(BigDecimal totalSewa) {
        this.totalSewa = totalSewa;
    }

    public BigDecimal getTotalDenda() {
        return totalDenda;
    }

    public void setTotalDenda(BigDecimal totalDenda) {
        this.totalDenda = totalDenda;
    }

    public BigDecimal getTotalTagihan() {
        return totalTagihan;
    }

    public void setTotalTagihan(BigDecimal totalTagihan) {
        this.totalTagihan = totalTagihan;
    }

    public BigDecimal getPembayaranBersih() {
        return pembayaranBersih;
    }

    public void setPembayaranBersih(BigDecimal pembayaranBersih) {
        this.pembayaranBersih = pembayaranBersih;
    }

    public BigDecimal getSisaTagihan() {
        return sisaTagihan;
    }

    public void setSisaTagihan(BigDecimal sisaTagihan) {
        this.sisaTagihan = sisaTagihan;
    }

    public String getStatusTransaksi() {
        return statusTransaksi;
    }

    public void setStatusTransaksi(String statusTransaksi) {
        this.statusTransaksi = statusTransaksi;
    }

    public String getStatusPembayaran() {
        return statusPembayaran;
    }

    public void setStatusPembayaran(String statusPembayaran) {
        this.statusPembayaran = statusPembayaran;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isAdaPengembalian() {
        return adaPengembalian;
    }

    public void setAdaPengembalian(boolean adaPengembalian) {
        this.adaPengembalian = adaPengembalian;
    }

    public List<detail_peminjaman_entity> getDetailList() {
        return detailList;
    }

    public void setDetailList(List<detail_peminjaman_entity> detailList) {
        this.detailList = detailList;
    }

    @Override
    public String toString() {
        return (kodePeminjaman != null ? kodePeminjaman : "")
                + (namaPeminjam != null ? " - " + namaPeminjam : "");
    }
}
