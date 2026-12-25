package rentrail.Entity;

import java.math.BigDecimal;

public class detail_pengembalian_entity {

    private long idDetailPengembalian;
    private long idPengembalian;
    private long idDetailPeminjaman;
    private int idBarang;
    private String kodeBarang;
    private String namaBarang;
    private int jumlahBaik;
    private int jumlahRusak;
    private int jumlahHilang;
    private int hariTerlambat;
    private BigDecimal dendaKeterlambatan;
    private String catatan;

    public detail_pengembalian_entity() {
        this.dendaKeterlambatan = BigDecimal.ZERO;
    }

    public long getIdDetailPengembalian() {
        return idDetailPengembalian;
    }

    public void setIdDetailPengembalian(long idDetailPengembalian) {
        this.idDetailPengembalian = idDetailPengembalian;
    }

    public long getIdPengembalian() {
        return idPengembalian;
    }

    public void setIdPengembalian(long idPengembalian) {
        this.idPengembalian = idPengembalian;
    }

    public long getIdDetailPeminjaman() {
        return idDetailPeminjaman;
    }

    public void setIdDetailPeminjaman(long idDetailPeminjaman) {
        this.idDetailPeminjaman = idDetailPeminjaman;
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

    public int getJumlahBaik() {
        return jumlahBaik;
    }

    public void setJumlahBaik(int jumlahBaik) {
        this.jumlahBaik = jumlahBaik;
    }

    public int getJumlahRusak() {
        return jumlahRusak;
    }

    public void setJumlahRusak(int jumlahRusak) {
        this.jumlahRusak = jumlahRusak;
    }

    public int getJumlahHilang() {
        return jumlahHilang;
    }

    public void setJumlahHilang(int jumlahHilang) {
        this.jumlahHilang = jumlahHilang;
    }

    public int getJumlahDiselesaikan() {
        return jumlahBaik + jumlahRusak + jumlahHilang;
    }

    public int getHariTerlambat() {
        return hariTerlambat;
    }

    public void setHariTerlambat(int hariTerlambat) {
        this.hariTerlambat = hariTerlambat;
    }

    public BigDecimal getDendaKeterlambatan() {
        return dendaKeterlambatan;
    }

    public void setDendaKeterlambatan(BigDecimal dendaKeterlambatan) {
        this.dendaKeterlambatan = dendaKeterlambatan;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }
}
