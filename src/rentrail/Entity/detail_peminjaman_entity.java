package rentrail.Entity;

import java.math.BigDecimal;

public class detail_peminjaman_entity {

    private long idDetail;
    private long idPeminjaman;
    private int idBarang;
    private String kodeBarang;
    private String namaBarang;
    private int stokTersedia;
    private int jumlahPinjam;
    private int jumlahDiselesaikan;
    private BigDecimal hargaSewaPerHari;
    private BigDecimal dendaPerHari;
    private BigDecimal subtotalSewa;

    public detail_peminjaman_entity() {
        this.hargaSewaPerHari = BigDecimal.ZERO;
        this.dendaPerHari = BigDecimal.ZERO;
        this.subtotalSewa = BigDecimal.ZERO;
    }

    public long getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(long idDetail) {
        this.idDetail = idDetail;
    }

    public long getIdPeminjaman() {
        return idPeminjaman;
    }

    public void setIdPeminjaman(long idPeminjaman) {
        this.idPeminjaman = idPeminjaman;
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

    public int getStokTersedia() {
        return stokTersedia;
    }

    public void setStokTersedia(int stokTersedia) {
        this.stokTersedia = stokTersedia;
    }

    public int getJumlahPinjam() {
        return jumlahPinjam;
    }

    public void setJumlahPinjam(int jumlahPinjam) {
        this.jumlahPinjam = jumlahPinjam;
    }

    public int getJumlahDiselesaikan() {
        return jumlahDiselesaikan;
    }

    public void setJumlahDiselesaikan(int jumlahDiselesaikan) {
        this.jumlahDiselesaikan = jumlahDiselesaikan;
    }

    public int getSisaBelumDiselesaikan() {
        return Math.max(0, jumlahPinjam - jumlahDiselesaikan);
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

    public BigDecimal getSubtotalSewa() {
        return subtotalSewa;
    }

    public void setSubtotalSewa(BigDecimal subtotalSewa) {
        this.subtotalSewa = subtotalSewa;
    }
}
