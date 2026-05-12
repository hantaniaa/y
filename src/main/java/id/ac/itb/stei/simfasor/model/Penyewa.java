package id.ac.itb.stei.simfasor.model;

import java.sql.Timestamp;

/**
 * Entity class Penyewa sesuai spesifikasi.
 */
public class Penyewa {

    private int idPenyewa;
    private String namaDepan;
    private String namaBelakang;
    private String email;
    private String noHp;
    private String alamat;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Penyewa() {
        this.createdAt = new Timestamp(System.currentTimeMillis());
        this.updatedAt = new Timestamp(System.currentTimeMillis());
    }

    public Penyewa(int idPenyewa, String namaDepan, String namaBelakang, String email, String noHp, String alamat) {
        this.idPenyewa = idPenyewa;
        this.namaDepan = namaDepan;
        this.namaBelakang = namaBelakang;
        this.email = email;
        this.noHp = noHp;
        this.alamat = alamat;
        this.createdAt = new Timestamp(System.currentTimeMillis());
        this.updatedAt = new Timestamp(System.currentTimeMillis());
    }

    public int getIdPenyewa() {
        return idPenyewa;
    }

    public void setIdPenyewa(int idPenyewa) {
        this.idPenyewa = idPenyewa;
    }

    public String getNamaDepan() {
        return namaDepan;
    }

    public void setNamaDepan(String namaDepan) {
        this.namaDepan = namaDepan;
    }

    public String getNamaBelakang() {
        return namaBelakang;
    }

    public void setNamaBelakang(String namaBelakang) {
        this.namaBelakang = namaBelakang;
    }

    public String getNamaLengkap() {
        if (namaBelakang == null || namaBelakang.isBlank()) return namaDepan;
        return namaDepan + " " + namaBelakang;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setData(Penyewa data) {
        if (data == null) return;
        this.namaDepan = data.namaDepan;
        this.namaBelakang = data.namaBelakang;
        this.email = data.email;
        this.noHp = data.noHp;
        this.alamat = data.alamat;
        this.updatedAt = new Timestamp(System.currentTimeMillis());
    }

    @Override
    public String toString() {
        return "Penyewa{" +
                "id=" + idPenyewa +
                ", nama='" + getNamaLengkap() + '\'' +
                ", noHp='" + noHp + '\'' +
                ", email='" + email + '\'' +
                ", alamat='" + alamat + '\'' +
                '}';
    }
}
