package id.ac.itb.stei.simfasor.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Model untuk data notifikasi yang dijadwalkan.
 */
public class Notifikasi {
    private int idNotifikasi;
    private String idReservasi;
    private String tipeNotifikasi;
    private String isiPesan;
    private LocalDateTime waktuTerjadwal;
    private boolean statusTerkirim;

    public Notifikasi() {
    }

    public Notifikasi(int idNotifikasi, String idReservasi, String tipeNotifikasi, 
                     String isiPesan, LocalDateTime waktuTerjadwal, boolean statusTerkirim) {
        this.idNotifikasi = idNotifikasi;
        this.idReservasi = idReservasi;
        this.tipeNotifikasi = tipeNotifikasi;
        this.isiPesan = isiPesan;
        this.waktuTerjadwal = waktuTerjadwal;
        this.statusTerkirim = statusTerkirim;
    }

    public int getIdNotifikasi() {
        return idNotifikasi;
    }

    public void setIdNotifikasi(int idNotifikasi) {
        this.idNotifikasi = idNotifikasi;
    }

    public String getIdReservasi() {
        return idReservasi;
    }

    public void setIdReservasi(String idReservasi) {
        this.idReservasi = idReservasi;
    }

    public String getTipeNotifikasi() {
        return tipeNotifikasi;
    }

    public void setTipeNotifikasi(String tipeNotifikasi) {
        this.tipeNotifikasi = tipeNotifikasi;
    }

    public String getIsiPesan() {
        return isiPesan;
    }

    public void setIsiPesan(String isiPesan) {
        this.isiPesan = isiPesan;
    }

    public LocalDateTime getWaktuTerjadwal() {
        return waktuTerjadwal;
    }

    public void setWaktuTerjadwal(LocalDateTime waktuTerjadwal) {
        this.waktuTerjadwal = waktuTerjadwal;
    }

    public boolean isStatusTerkirim() {
        return statusTerkirim;
    }

    public void setStatusTerkirim(boolean statusTerkirim) {
        this.statusTerkirim = statusTerkirim;
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return "Notifikasi{"
                + "id=" + idNotifikasi
                + ", res='" + idReservasi + '\''
                + ", tipe='" + tipeNotifikasi + '\''
                + ", waktu=" + (waktuTerjadwal != null ? waktuTerjadwal.format(fmt) : "null")
                + ", sent=" + statusTerkirim
                + '}';
    }
}

