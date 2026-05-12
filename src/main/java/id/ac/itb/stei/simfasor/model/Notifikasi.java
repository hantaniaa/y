package id.ac.itb.stei.simfasor.model;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Entity yang merepresentasikan notifikasi pengingat jadwal reservasi. */
public class Notifikasi {
    public static final String STATUS_TERJADWAL = "Terjadwal";
    public static final String STATUS_TERKIRIM = "Terkirim";
    public static final String STATUS_DIBACA = "Dibaca";
    public static final String STATUS_DIBATALKAN = "Dibatalkan";

    public static final String TIPE_MULAI_H_1 = "MULAI_H_1";
    public static final String TIPE_MULAI_NOW = "MULAI_NOW";
    public static final String TIPE_SELESAI_H_1 = "SELESAI_H_1";
    public static final String TIPE_SELESAI_NOW = "SELESAI_NOW";

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private String idNotifikasi;
    private Reservasi reservasi;
    private LocalDateTime waktuKirim;
    private String isiPesan;
    private boolean statusTerkirim;
    private boolean dibaca;
    private String tipeNotifikasi;
    private String statusNotifikasi;
    private Timestamp createdAt;
    private String idReservasi;
    private Timestamp updatedAt;

    public Notifikasi() {
        this.statusNotifikasi = STATUS_TERJADWAL;
        this.createdAt = new Timestamp(System.currentTimeMillis());
        this.updatedAt = new Timestamp(System.currentTimeMillis());
    }

    public Notifikasi(String idNotifikasi, Reservasi reservasi, LocalDateTime waktuKirim,
            String isiPesan, String tipeNotifikasi) {
        this();
        this.idNotifikasi = idNotifikasi;
        this.reservasi = reservasi;
        this.waktuKirim = waktuKirim;
        this.isiPesan = isiPesan;
        this.tipeNotifikasi = tipeNotifikasi;
    }

    public String getIdNotifikasi() {
        return idNotifikasi;
    }

    public void setIdNotifikasi(String idNotifikasi) {
        this.idNotifikasi = idNotifikasi;
        touch();
    }

    public Reservasi getReservasi() {
        return reservasi;
    }

    public void setReservasi(Reservasi reservasi) {
        this.reservasi = reservasi;
        touch();
    }

    public LocalDateTime getWaktuKirim() {
        return waktuKirim;
    }

    public void setWaktuKirim(LocalDateTime waktuKirim) {
        this.waktuKirim = waktuKirim;
        touch();
    }

    public String getIsiPesan() {
        return isiPesan;
    }

    public void setIsiPesan(String isiPesan) {
        this.isiPesan = isiPesan;
        touch();
    }

    public boolean isStatusTerkirim() {
        return statusTerkirim;
    }

    public boolean isDibaca() {
        return dibaca;
    }

    public String getTipeNotifikasi() {
        return tipeNotifikasi;
    }

    public void setTipeNotifikasi(String tipeNotifikasi) {
        this.tipeNotifikasi = tipeNotifikasi;
        touch();
    }

    public String getStatusNotifikasi() {
        return statusNotifikasi;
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

    public void setStatusTerkirim(boolean statusTerkirim) {
        this.statusTerkirim = statusTerkirim;
        if (statusTerkirim && STATUS_TERJADWAL.equals(statusNotifikasi)) {
            statusNotifikasi = STATUS_TERKIRIM;
        }
        touch();
    }

    public void setDibaca(boolean dibaca) {
        this.dibaca = dibaca;
        if (dibaca) {
            this.statusTerkirim = true;
            this.statusNotifikasi = STATUS_DIBACA;
        }
        touch();
    }

    public void setStatusNotifikasi(String statusNotifikasi) {
        this.statusNotifikasi = statusNotifikasi;
        if (STATUS_DIBACA.equals(statusNotifikasi)) {
            dibaca = true;
            statusTerkirim = true;
        } else if (STATUS_TERKIRIM.equals(statusNotifikasi)) {
            statusTerkirim = true;
        } else if (STATUS_TERJADWAL.equals(statusNotifikasi)) {
            statusTerkirim = false;
            dibaca = false;
        }
        touch();
    }

    public void ubahStatusTerkirim(boolean status) {
        setStatusTerkirim(status);
    }

    public boolean isSiapDikirim(LocalDateTime now) {
        return waktuKirim != null && now != null && !statusTerkirim
                && !STATUS_DIBATALKAN.equals(statusNotifikasi)
                && !waktuKirim.isAfter(now);
    }

    public String getWaktuKirimFormatted() {
        return waktuKirim == null ? "-" : FMT.format(waktuKirim);
    }

    public String getKodeReservasi() {
        return reservasi == null || reservasi.getIdReservasi() == null ? "-" : reservasi.getIdReservasi();
    }

    public String getNamaPenyewa() {
        return reservasi == null || reservasi.getPenyewa() == null ? "-" : reservasi.getPenyewa().getNamaLengkap();
    }

    public String getNamaLapangan() {
        return reservasi == null || reservasi.getLapangan() == null ? "-" : reservasi.getLapangan().getNamaLapangan();
    }

    public String getRingkasanReservasi() {
        if (reservasi == null) return "-";

        String mulai = reservasi.getJamMulai() == null ? "-" : reservasi.getJamMulai().toString();
        String selesai = reservasi.getJamSelesai() == null ? "-" : reservasi.getJamSelesai().toString();

        return getKodeReservasi() + " | " + getNamaPenyewa() + " | " + getNamaLapangan()
                + " | " + reservasi.getTanggal() + " " + mulai + "-" + selesai;
    }

    private void touch() {
        updatedAt = new Timestamp(System.currentTimeMillis());
    }

    @Override
    public String toString() {
        return "Notifikasi{id='" + idNotifikasi + "', reservasi='" + getKodeReservasi()
                + "', waktuKirim=" + waktuKirim + ", status='" + statusNotifikasi + "'}";
    }

    public void setIdNotifikasi(int idNotifikasi) {
        this.idNotifikasi = String.valueOf(idNotifikasi);
        touch();
    }

    public String getIdReservasi() {
        if (reservasi != null && reservasi.getIdReservasi() != null) {
            return reservasi.getIdReservasi();
        }
        return idReservasi;
    }

    public void setIdReservasi(String idReservasi) {
        this.idReservasi = idReservasi;
        touch();
    }

    public LocalDateTime getWaktuTerjadwal() {
        return waktuKirim;
    }

    public void setWaktuTerjadwal(LocalDateTime waktuTerjadwal) {
        this.waktuKirim = waktuTerjadwal;
        touch();
    }
}
