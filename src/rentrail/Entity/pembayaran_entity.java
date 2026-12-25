package rentrail.Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class pembayaran_entity {

    public static final String JENIS_PEMBAYARAN = "PEMBAYARAN";
    public static final String JENIS_REFUND = "PENGEMBALIAN_DANA";

    public static final String METODE_TUNAI = "TUNAI";
    public static final String METODE_TRANSFER = "TRANSFER";
    public static final String METODE_QRIS = "QRIS";
    public static final String METODE_E_WALLET = "E_WALLET";
    public static final String METODE_LAINNYA = "LAINNYA";

    private long idPembayaran;
    private String kodePembayaran;
    private long idPeminjaman;
    private String kodePeminjaman;
    private String namaPeminjam;
    private LocalDateTime tanggalPembayaran;
    private String jenisTransaksi;
    private BigDecimal jumlah;
    private String metodePembayaran;
    private String catatan;

    public pembayaran_entity() {
        this.jumlah = BigDecimal.ZERO;
        this.jenisTransaksi = JENIS_PEMBAYARAN;
        this.metodePembayaran = METODE_TUNAI;
    }

    public long getIdPembayaran() {
        return idPembayaran;
    }

    public void setIdPembayaran(long idPembayaran) {
        this.idPembayaran = idPembayaran;
    }

    public String getKodePembayaran() {
        return kodePembayaran;
    }

    public void setKodePembayaran(String kodePembayaran) {
        this.kodePembayaran = kodePembayaran;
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

    public LocalDateTime getTanggalPembayaran() {
        return tanggalPembayaran;
    }

    public void setTanggalPembayaran(LocalDateTime tanggalPembayaran) {
        this.tanggalPembayaran = tanggalPembayaran;
    }

    public String getJenisTransaksi() {
        return jenisTransaksi;
    }

    public void setJenisTransaksi(String jenisTransaksi) {
        this.jenisTransaksi = jenisTransaksi;
    }

    public BigDecimal getJumlah() {
        return jumlah;
    }

    public void setJumlah(BigDecimal jumlah) {
        this.jumlah = jumlah;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }
}
