package id.ac.itb.stei.simfasor.controller;

import id.ac.itb.stei.simfasor.util.Database;
import id.ac.itb.stei.simfasor.model.Lapangan;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller Class yang bertugas mengambil, mengelola, memproses perubahan,
 * serta menghapus data lapangan dari sistem berdasarkan permintaan pengguna.
 * <p>
 * Kelas ini bertindak sebagai
 * perantara antara UI Layer ({@code HalamanKelolaLapangan}) dan
 * Data Layer ({@code Lapangan}). Mengimplementasikan operasi CRUD lengkap
 * untuk entitas Lapangan.
 * </p>
 * <p>
 * <b>Catatan implementasi:</b> Persistensi saat ini menggunakan in-memory
 * {@code List<Lapangan>}. Untuk integrasi database, ganti implementasi
 * metode-metode ini dengan query ke PostgreSQL melalui DAO layer.
 * </p>
 *
 * @author Nisrina Zakiyah
 * @version 1.0
 * @see id.ac.itb.stei.simfasor.model.Lapangan
 * @see id.ac.itb.stei.simfasor.boundary.HalamanKelolaLapangan
 */
public class LapanganController {

    private static final Logger LOGGER = Logger.getLogger(LapanganController.class.getName());

    // -------------------------------------------------------------------------
    // Atributte
    // -------------------------------------------------------------------------

    /** Koleksi data lapangan yang dikelola controller ini. */
    private final List<Lapangan> listLapangan;

    /** Counter untuk menghasilkan ID unik secara sekuensial. */
    private int idCounter;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Menginisialisasi controller dengan daftar lapangan kosong dan
     * memuat data sampel untuk keperluan demonstrasi.
     */
    public LapanganController() {
        this.listLapangan = new ArrayList<>();
        this.idCounter = 0;
    }

    // -------------------------------------------------------------------------
    // Operasi CRUD
    // -------------------------------------------------------------------------

    /**
     * Menyimpan objek lapangan baru ke dalam sistem.
     * <p>
     * Validasi yang dilakukan:
     * <ul>
     * <li>Objek lapangan tidak boleh {@code null}</li>
     * <li>Nama lapangan tidak boleh kosong</li>
     * <li>Tarif per jam harus lebih dari 0</li>
     * </ul>
     *
     * @param lapangan Objek {@link Lapangan} yang akan ditambahkan
     * @return {@code true} jika berhasil disimpan; {@code false} jika gagal
     */
    public boolean tambahLapangan(Lapangan lapangan) {
        if (lapangan == null) {
            LOGGER.log(Level.WARNING, "Gagal tambah: objek lapangan null.");
            return false;
        }
        if (!isNamaValid(lapangan.getNamaLapangan())) {
            LOGGER.log(Level.WARNING, "Gagal tambah: nama lapangan kosong atau null.");
            return false;
        }
        if (!isTarifValid(lapangan.getTarifPerJam())) {
            LOGGER.log(Level.WARNING, "Gagal tambah: tarif <= 0.");
            return false;
        }

        // Pastikan ID sudah terisi; jika belum, generate otomatis
        if (lapangan.getIdLapangan() == null || lapangan.getIdLapangan().isBlank()) {
            lapangan.setIdLapangan(generateIdBaru());
        }

        listLapangan.add(lapangan);
        // Persist ke database jika tersedia
        try {
            id.ac.itb.stei.simfasor.util.Database.getInstance().saveLapangan(lapangan);
        } catch (Exception ignored) {}
        LOGGER.log(Level.INFO, "Lapangan berhasil ditambahkan: {0}", lapangan);
        return true;
    }

    /**
     * Mengambil seluruh daftar lapangan yang tersedia dari sistem.
     * Mengembalikan salinan daftar agar encapsulation internal terjaga.
     *
     * @return {@link List} berisi semua objek {@link Lapangan}
     */
    public List<Lapangan> getDaftarLapangan() {
        return new ArrayList<>(listLapangan);
    }

    /**
     * Memperbarui informasi lapangan yang sudah ada berdasarkan ID.
     * <p>
     * Validasi yang dilakukan sama dengan {@link #tambahLapangan(Lapangan)}.
     * Jika ID tidak ditemukan, metode mengembalikan {@code false}.
     * </p>
     *
     * @param id       ID lapangan yang akan diubah
     * @param dataBaru Objek {@link Lapangan} berisi data terbaru
     * @return {@code true} jika berhasil diperbarui; {@code false} jika gagal
     */
    public boolean ubahLapangan(String id, Lapangan dataBaru) {
        if (id == null || id.isBlank()) {
            LOGGER.log(Level.WARNING, "Gagal ubah: ID null atau kosong.");
            return false;
        }
        if (dataBaru == null) {
            LOGGER.log(Level.WARNING, "Gagal ubah: data baru null.");
            return false;
        }
        if (!isNamaValid(dataBaru.getNamaLapangan())) {
            LOGGER.log(Level.WARNING, "Gagal ubah: nama lapangan kosong.");
            return false;
        }
        if (!isTarifValid(dataBaru.getTarifPerJam())) {
            LOGGER.log(Level.WARNING, "Gagal ubah: tarif <= 0.");
            return false;
        }

        for (Lapangan lapangan : listLapangan) {
            if (lapangan.getIdLapangan().equals(id)) {
                lapangan.setNamaLapangan(dataBaru.getNamaLapangan());
                lapangan.setDeskripsi(dataBaru.getDeskripsi());
                lapangan.setTarifPerJam(dataBaru.getTarifPerJam());
                lapangan.setStatus(dataBaru.getStatus());
                lapangan.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
                try {
                    Database.getInstance().saveLapangan(lapangan);
                } catch (Exception ignored) {}
                LOGGER.log(Level.INFO, "Lapangan {0} berhasil diperbarui.", id);
                return true;
            }
        }

        LOGGER.log(Level.WARNING, "Lapangan dengan ID {0} tidak ditemukan.", id);
        return false;
    }

    /**
     * Menghapus data lapangan dari sistem berdasarkan ID.
     *
     * @param id ID lapangan yang akan dihapus
     * @return {@code true} jika berhasil dihapus; {@code false} jika ID tidak
     *         ditemukan
     */
    public boolean hapusLapangan(String id) {
        if (id == null || id.isBlank()) {
            LOGGER.log(Level.WARNING, "Gagal hapus: ID null atau kosong.");
            return false;
        }

        boolean dihapus = listLapangan.removeIf(l -> l.getIdLapangan().equals(id));
        if (dihapus) {
            try {
                Database.getInstance().deleteLapangan(id);
            } catch (Exception ignored) {}
            LOGGER.log(Level.INFO, "Lapangan {0} berhasil dihapus.", id);
        } else {
            LOGGER.log(Level.WARNING, "Lapangan dengan ID {0} tidak ditemukan saat hapus.", id);
        }
        return dihapus;
    }

    // -------------------------------------------------------------------------
    // Additional Query
    // -------------------------------------------------------------------------

    /**
     * Mencari dan mengembalikan objek lapangan berdasarkan ID-nya.
     *
     * @param id ID lapangan yang dicari
     * @return Objek {@link Lapangan} jika ditemukan; {@code null} jika tidak
     */
    public Lapangan getLapanganById(String id) {
        if (id == null || id.isBlank())
            return null;

        return listLapangan.stream()
                .filter(l -> l.getIdLapangan().equals(id))
                .findFirst()
                .orElse(null);
    }

    /**
     * Mengembalikan daftar lapangan yang berstatus
     * {@link Lapangan#STATUS_TERSEDIA}.
     * Digunakan oleh {@code ReservasiController} saat membuat reservasi baru.
     *
     * @return {@link List} lapangan yang tersedia
     */
    public List<Lapangan> getDaftarLapanganTersedia() {
        List<Lapangan> tersedia = new ArrayList<>();
        for (Lapangan l : listLapangan) {
            if (l.isTersedia()) {
                tersedia.add(l);
            }
        }
        return tersedia;
    }

    /**
     * Mengembalikan jumlah total lapangan yang terdaftar.
     *
     * @return Jumlah lapangan
     */
    public int getJumlahLapangan() {
        return listLapangan.size();
    }

    public void loadFromDatabase(java.util.List<Lapangan> daftar) {
        this.listLapangan.clear();
        if (daftar != null) this.listLapangan.addAll(daftar);
        // update idCounter based on existing ids like LAP%03d
        int max = 0;
        for (Lapangan l : listLapangan) {
            String id = l.getIdLapangan();
            if (id != null && id.toUpperCase().startsWith("LAP")) {
                try {
                    int v = Integer.parseInt(id.substring(3));
                    if (v > max) max = v;
                } catch (Exception ignored) {}
            }
        }
        this.idCounter = max;
    }

    // -------------------------------------------------------------------------
    // Internal Validation
    // -------------------------------------------------------------------------

    /**
     * Memvalidasi nama lapangan tidak boleh null atau kosong.
     *
     * @param nama Nama yang akan divalidasi
     * @return {@code true} jika valid
     */
    private boolean isNamaValid(String nama) {
        return nama != null && !nama.isBlank();
    }

    /**
     * Memvalidasi bahwa tarif per jam harus lebih dari 0.
     *
     * @param tarif Nilai tarif yang akan divalidasi
     * @return {@code true} jika valid (tarif > 0)
     */
    private boolean isTarifValid(double tarif) {
        return tarif > 0;
    }

    // -------------------------------------------------------------------------
    // ID Generator
    // -------------------------------------------------------------------------

    /**
     * Menghasilkan ID lapangan baru secara sekuensial dengan format LAP001, LAP002,
     * dst.
     *
     * @return ID lapangan baru yang unik
     */
    private String generateIdBaru() {
        idCounter++;
        return String.format("LAP%03d", idCounter);
    }
}
