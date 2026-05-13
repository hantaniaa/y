package id.ac.itb.stei.simfasor.controller;

import id.ac.itb.stei.simfasor.model.Penyewa;
import id.ac.itb.stei.simfasor.util.Database;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller yang mengelola data penyewa secara in-memory.
 */
public class PenyewaController {

    private static final Logger LOGGER = Logger.getLogger(PenyewaController.class.getName());

    private final List<Penyewa> listPenyewa;
    private int idCounter;

    public PenyewaController() {
        this.listPenyewa = new ArrayList<>();
        this.idCounter = 0;
        loadFromDatabase();
    }

    private void loadFromDatabase() {
        listPenyewa.clear();
        listPenyewa.addAll(id.ac.itb.stei.simfasor.util.Database.getInstance().loadPenyewa());
        
        // Update idCounter to max ID in database to ensure new IDs don't overwrite existing ones
        idCounter = listPenyewa.stream()
                .mapToInt(Penyewa::getIdPenyewa)
                .max()
                .orElse(0);
    }

    /**
     * Refresh data penyewa dari database.
     * Dipanggil saat UI perlu memastikan data terbaru.
     */
    public void refreshFromDatabase() {
        loadFromDatabase();
    }

    public boolean tambahPenyewa(Penyewa penyewa) {
        if (penyewa == null) {
            LOGGER.log(Level.WARNING, "Gagal tambah: objek penyewa null.");
            return false;
        }
        if (!validasiInput(penyewa.getNamaLengkap(), penyewa.getAlamat(), penyewa.getNoHp())) {
            LOGGER.log(Level.WARNING, "Gagal tambah: validasi input gagal.");
            return false;
        }

        if (penyewa.getIdPenyewa() == 0) {
            penyewa.setIdPenyewa(generateIdBaru());
        }
        if (penyewa.getCreatedAt() == null) {
            penyewa.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        }
        penyewa.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        // Save to database
        if (!Database.getInstance().savePenyewa(penyewa)) {
            LOGGER.log(Level.WARNING, "Gagal menyimpan penyewa ke database.");
            return false;
        }

        listPenyewa.add(penyewa);
        LOGGER.log(Level.INFO, "Penyewa berhasil ditambahkan: {0}", penyewa);
        return true;
    }

    public List<Penyewa> getDaftarPenyewa() {
        return new ArrayList<>(listPenyewa);
    }

    public boolean ubahPenyewa(int id, Penyewa dataBaru) {
        if (id <= 0) {
            LOGGER.log(Level.WARNING, "Gagal ubah: ID tidak valid.");
            return false;
        }
        if (dataBaru == null) {
            LOGGER.log(Level.WARNING, "Gagal ubah: data baru null.");
            return false;
        }
        if (!validasiInput(dataBaru.getNamaLengkap(), dataBaru.getAlamat(), dataBaru.getNoHp())) {
            LOGGER.log(Level.WARNING, "Gagal ubah: validasi input gagal.");
            return false;
        }

        for (Penyewa penyewa : listPenyewa) {
            if (penyewa.getIdPenyewa() == id) {
                penyewa.setData(dataBaru);
                penyewa.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
                
                // Save to database
                if (!Database.getInstance().savePenyewa(penyewa)) {
                    LOGGER.log(Level.WARNING, "Gagal menyimpan perubahan penyewa ke database.");
                    return false;
                }
                
                LOGGER.log(Level.INFO, "Penyewa {0} berhasil diperbarui.", id);
                return true;
            }
        }

        LOGGER.log(Level.WARNING, "Penyewa dengan ID {0} tidak ditemukan.", id);
        return false;
    }

    public boolean hapusPenyewa(int id) {
        if (id <= 0) {
            LOGGER.log(Level.WARNING, "Gagal hapus: ID tidak valid.");
            return false;
        }

        // Delete from database (cascade delete will handle related reservasi & notifikasi)
        if (!Database.getInstance().deletePenyewa(id)) {
            LOGGER.log(Level.WARNING, "Gagal menghapus penyewa dari database.");
            return false;
        }

        boolean dihapus = listPenyewa.removeIf(p -> p.getIdPenyewa() == id);
        if (dihapus) {
            LOGGER.log(Level.INFO, "Penyewa {0} berhasil dihapus.", id);
        } else {
            LOGGER.log(Level.WARNING, "Penyewa dengan ID {0} tidak ditemukan saat hapus.", id);
        }
        return dihapus;
    }

    public Penyewa getPenyewaById(int id) {
        if (id <= 0) return null;
        return listPenyewa.stream()
                .filter(p -> p.getIdPenyewa() == id)
                .findFirst()
                .orElse(null);
    }

    public int getJumlahPenyewa() {
        return listPenyewa.size();
    }

    private boolean isNamaValid(String nama) {
        return nama != null && !nama.isBlank();
    }

    private boolean isNomorTeleponValid(String nomorTelepon) {
        return nomorTelepon != null && nomorTelepon.matches("[0-9+\\-\\s]{8,20}");
    }

    private boolean isEmailValid(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    private boolean isAlamatValid(String alamat) {
        return alamat != null && !alamat.isBlank();
    }

    public boolean validasiInput(String nama, String alamat, String noHp) {
        if (!isNamaValid(nama)) return false;
        if (!isAlamatValid(alamat)) return false;
        if (!isNomorTeleponValid(noHp)) return false;
        return true;
    }

    private int generateIdBaru() {
        idCounter++;
        return idCounter;
    }
}
