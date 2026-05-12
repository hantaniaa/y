package id.ac.itb.stei.simfasor.model;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Entity Class yang merepresentasikan data transaksi reservasi lapangan
 * olahraga.
 *
 * @author Team Reservasi — IF2050 K01-G07
 * @version 1.0
 * @see id.ac.itb.stei.simfasor.controller.ReservasiController
 */
public class Reservasi {

    // Konstanta Status Pembayaran

    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_LUNAS = "Lunas";
    public static final String STATUS_BATAL = "Batal";

    // Konstanta Status Reservasi
    public static final String STATUS_RESERVASI_AKTIF = "Aktif";
    public static final String STATUS_RESERVASI_SELESAI = "Selesai";

    // Atribut
    private String idReservasi;
    private Penyewa penyewa;
    private Lapangan lapangan;
    private LocalDate tanggal;
    private LocalTime jamMulai;
    private int durasi;
    private double totalBiaya;
    private String statusPembayaran;
    private String statusReservasi;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Konstruktor
    public Reservasi() {
        this.statusPembayaran = STATUS_PENDING;
        this.statusReservasi = STATUS_RESERVASI_AKTIF;
        this.createdAt = new Timestamp(System.currentTimeMillis());
        this.updatedAt = new Timestamp(System.currentTimeMillis());
    }

    public Reservasi(String idReservasi, Penyewa penyewa, Lapangan lapangan,
            LocalDate tanggal, LocalTime jamMulai, int durasi,
            double totalBiaya, String statusPembayaran) {
        this.idReservasi = idReservasi;
        this.penyewa = penyewa;
        this.lapangan = lapangan;
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;
        this.durasi = durasi;
        this.totalBiaya = totalBiaya;
        this.statusPembayaran = statusPembayaran;
        this.statusReservasi = STATUS_RESERVASI_AKTIF;
        this.createdAt = new Timestamp(System.currentTimeMillis());
        this.updatedAt = new Timestamp(System.currentTimeMillis());
    }

    // Getter & Setter
    public String getIdReservasi() {
        return idReservasi;
    }

    public void setIdReservasi(String idReservasi) {
        this.idReservasi = idReservasi;
    }

    public Penyewa getPenyewa() {
        return penyewa;
    }

    public void setPenyewa(Penyewa penyewa) {
        this.penyewa = penyewa;
    }

    public Lapangan getLapangan() {
        return lapangan;
    }

    public void setLapangan(Lapangan lapangan) {
        this.lapangan = lapangan;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public LocalTime getJamMulai() {
        return jamMulai;
    }

    public void setJamMulai(LocalTime jamMulai) {
        this.jamMulai = jamMulai;
    }

    public int getDurasi() {
        return durasi;
    }

    public void setDurasi(int durasi) {
        this.durasi = durasi;
    }

    public double getTotalBiaya() {
        return totalBiaya;
    }

    public void setTotalBiaya(double totalBiaya) {
        this.totalBiaya = totalBiaya;
    }

    public String getStatusPembayaran() {
        return statusPembayaran;
    }

    public void setStatusPembayaran(String statusPembayaran) {
        this.statusPembayaran = statusPembayaran;
        this.updatedAt = new Timestamp(System.currentTimeMillis());
    }

    public String getStatusReservasi() {
        return statusReservasi;
    }

    public void setStatusReservasi(String statusReservasi) {
        this.statusReservasi = statusReservasi;
        this.updatedAt = new Timestamp(System.currentTimeMillis());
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

    // Utility
    public static double hitungTotalBiaya(double tarifPerJam, int durasi) {
        return tarifPerJam * durasi;
    }

    public LocalTime getJamSelesai() {
        if (jamMulai == null)
            return null;
        return jamMulai.plusHours(durasi);
    }

    public boolean isBisaDibatalkan() {
        return STATUS_PENDING.equals(statusPembayaran);
    }

    @Override
    public String toString() {
        return "Reservasi{"
                + "id='" + idReservasi + '\''
                + ", penyewa=" + (penyewa != null ? penyewa.getNamaLengkap() : "null")
                + ", lapangan=" + (lapangan != null ? lapangan.getNamaLapangan() : "null")
                + ", tanggal=" + tanggal
                + ", jam=" + jamMulai
                + ", durasi=" + durasi + "j"
                + ", total=" + totalBiaya
                + ", status=" + statusPembayaran
                + '}';
    }
}
