package rentrail.Entity;

import java.time.LocalDateTime;

public class peminjam_entity {

    private int idPeminjam;
    private String namaLengkap;
    private String nik;
    private String noHp;
    private String alamat;
    private boolean statusAktif;
    private LocalDateTime createdAt;

    public peminjam_entity() {
        this.statusAktif = true;
    }

    public int getIdPeminjam() {
        return idPeminjam;
    }

    public void setIdPeminjam(int idPeminjam) {
        this.idPeminjam = idPeminjam;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getNik() {
        return nik;
    }

    public void setNik(String nik) {
        this.nik = nik;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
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
        String label = namaLengkap != null ? namaLengkap : "";
        if (noHp != null && !noHp.isBlank()) {
            label += " (" + noHp + ")";
        }
        return label;
    }
}
