package rentrail.Entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class pengembalian_entity {

    private long idPengembalian;
    private String kodePengembalian;
    private long idPeminjaman;
    private String kodePeminjaman;
    private String namaPeminjam;
    private LocalDate tanggalPengembalian;
    private String catatan;
    private LocalDateTime createdAt;
    private List<detail_pengembalian_entity> detailList;

    public pengembalian_entity() {
        this.detailList = new ArrayList<>();
    }

    public long getIdPengembalian() {
        return idPengembalian;
    }

    public void setIdPengembalian(long idPengembalian) {
        this.idPengembalian = idPengembalian;
    }

    public String getKodePengembalian() {
        return kodePengembalian;
    }

    public void setKodePengembalian(String kodePengembalian) {
        this.kodePengembalian = kodePengembalian;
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

    public String getNamaPeminjam() {
        return namaPeminjam;
    }

    public void setNamaPeminjam(String namaPeminjam) {
        this.namaPeminjam = namaPeminjam;
    }

    public LocalDate getTanggalPengembalian() {
        return tanggalPengembalian;
    }

    public void setTanggalPengembalian(LocalDate tanggalPengembalian) {
        this.tanggalPengembalian = tanggalPengembalian;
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

    public List<detail_pengembalian_entity> getDetailList() {
        return detailList;
    }

    public void setDetailList(List<detail_pengembalian_entity> detailList) {
        this.detailList = detailList;
    }
}
