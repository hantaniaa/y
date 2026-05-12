package id.ac.itb.stei.simfasor.model;

import java.sql.Timestamp;

/**
 * Entity Class yang merepresentasikan data fasilitas lapangan olahraga.
 * <p>
 * Kelas ini menyimpan informasi
 * lapangan meliputi identitas, tarif per jam, status ketersediaan, serta
 * metadata audit (created_at, updated_at).
 * </p>
 *
 * @author  Nisrina Zakiyah
 * @version 1.0
 * @see     id.ac.itb.stei.simfasor.controller.LapanganController
 */
public class Lapangan {

    // -------------------------------------------------------------------------
    // Const of Lapangan State
    // -------------------------------------------------------------------------

    /** Status lapangan siap digunakan. */
    public static final String STATUS_TERSEDIA  = "Tersedia";

    /** Status lapangan sedang dalam perbaikan/maintenance. */
    public static final String STATUS_PERBAIKAN = "Perbaikan";

    /** Status lapangan sudah dipesan / tidak bisa direservasi baru. */
    public static final String STATUS_DIPESAN   = "Dipesan";

    // -------------------------------------------------------------------------
    // Attribute
    // -------------------------------------------------------------------------

    /** Identitas unik lapangan, format: LAP001, LAP002, dst. */
    private String    idLapangan;

    /** Nama deskriptif lapangan (mis. "Lapangan Futsal A"). */
    private String    namaLapangan;

    /** Deskripsi tambahan fasilitas lapangan. */
    private String    deskripsi;

    /** Tarif sewa per jam dalam satuan Rupiah. */
    private double    tarifPerJam;

    /** Status operasional lapangan: Tersedia / Perbaikan / Dipesan. */
    private String    statusLapangan;

    /** Waktu data pertama kali dibuat. */
    private Timestamp createdAt;

    /** Waktu data terakhir diperbarui. */
    private Timestamp updatedAt;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Konstruktor default, diperlukan untuk inisialisasi objek kosong
     * sebelum diisi via setter (mis. saat membaca dari database).
     */
    public Lapangan() {
        this.createdAt = new Timestamp(System.currentTimeMillis());
        this.updatedAt = new Timestamp(System.currentTimeMillis());
    }

    /**
     * Konstruktor lengkap untuk membuat objek Lapangan baru secara langsung.
     *
     * @param idLapangan     ID unik lapangan
     * @param namaLapangan   Nama lapangan
     * @param deskripsi      Deskripsi fasilitas
     * @param tarifPerJam    Tarif sewa per jam (Rupiah)
     * @param statusLapangan Status operasional lapangan
     */
    public Lapangan(String idLapangan, String namaLapangan, String deskripsi,
                    double tarifPerJam, String statusLapangan) {
        this.idLapangan     = idLapangan;
        this.namaLapangan   = namaLapangan;
        this.deskripsi      = deskripsi;
        this.tarifPerJam    = tarifPerJam;
        this.statusLapangan = statusLapangan;
        this.createdAt      = new Timestamp(System.currentTimeMillis());
        this.updatedAt      = new Timestamp(System.currentTimeMillis());
    }

    // -------------------------------------------------------------------------
    // Getter & Setter
    // -------------------------------------------------------------------------

    /**
     * Mengembalikan ID unik lapangan.
     *
     * @return ID lapangan
     */
    public String getIdLapangan() {
        return idLapangan;
    }

    /**
     * Menetapkan ID unik lapangan.
     *
     * @param idLapangan ID lapangan baru
     */
    public void setIdLapangan(String idLapangan) {
        this.idLapangan = idLapangan;
    }

    /**
     * Mengembalikan nama lapangan.
     *
     * @return Nama lapangan
     */
    public String getNamaLapangan() {
        return namaLapangan;
    }

    /**
     * Menetapkan nama lapangan.
     *
     * @param namaLapangan Nama lapangan baru
     */
    public void setNamaLapangan(String namaLapangan) {
        this.namaLapangan = namaLapangan;
    }

    /**
     * Mengembalikan deskripsi lapangan.
     *
     * @return Deskripsi lapangan
     */
    public String getDeskripsi() {
        return deskripsi;
    }

    /**
     * Menetapkan deskripsi lapangan.
     *
     * @param deskripsi Deskripsi baru
     */
    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    /**
     * Mengambil biaya tarif per jam.
     *
     * @return Tarif per jam dalam Rupiah
     */
    public double getTarifPerJam() {
        return tarifPerJam;
    }

    /**
     * Menetapkan tarif sewa per jam.
     *
     * @param tarifPerJam Nilai tarif baru (harus > 0)
     */
    public void setTarifPerJam(double tarifPerJam) {
        this.tarifPerJam = tarifPerJam;
    }

    /**
     * Mengecek dan mengembalikan status kondisi lapangan.
     *
     * @return Status lapangan saat ini
     */
    public String getStatus() {
        return statusLapangan;
    }

    /**
     * Memperbarui ketersediaan lapangan (mis. saat maintenance).
     * Secara otomatis memperbarui timestamp {@code updatedAt}.
     *
     * @param status Status baru (gunakan konstanta STATUS_*)
     */
    public void setStatus(String status) {
        this.statusLapangan = status;
        this.updatedAt      = new Timestamp(System.currentTimeMillis());
    }

    /**
     * Mengembalikan waktu pembuatan data lapangan.
     *
     * @return Timestamp createdAt
     */
    public Timestamp getCreatedAt() {
        return createdAt;
    }

    /**
     * Menetapkan waktu pembuatan data (digunakan saat memuat dari DB).
     *
     * @param createdAt Timestamp pembuatan
     */
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Mengembalikan waktu terakhir data diperbarui.
     *
     * @return Timestamp updatedAt
     */
    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Menetapkan waktu pembaruan data (digunakan saat memuat dari DB).
     *
     * @param updatedAt Timestamp pembaruan
     */
    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    // -------------------------------------------------------------------------
    // Utility
    // -------------------------------------------------------------------------

    /**
     * Memeriksa apakah lapangan tersedia untuk direservasi.
     *
     * @return {@code true} jika status adalah {@link #STATUS_TERSEDIA}
     */
    public boolean isTersedia() {
        return STATUS_TERSEDIA.equalsIgnoreCase(statusLapangan);
    }

    /**
     * Representasi string lapangan, berguna untuk debugging.
     *
     * @return String representasi objek
     */
    @Override
    public String toString() {
        return "Lapangan{"
                + "id='" + idLapangan + '\''
                + ", nama='" + namaLapangan + '\''
                + ", tarif=" + tarifPerJam
                + ", status='" + statusLapangan + '\''
                + '}';
    }
}
