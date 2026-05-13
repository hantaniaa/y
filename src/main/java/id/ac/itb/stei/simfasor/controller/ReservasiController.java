package id.ac.itb.stei.simfasor.controller;

import id.ac.itb.stei.simfasor.model.Lapangan;
import id.ac.itb.stei.simfasor.model.Penyewa;
import id.ac.itb.stei.simfasor.model.Reservasi;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller Class yang bertugas mengambil, memproses, memvalidasi, dan
 * mengelola seluruh operasi data reservasi lapangan.
 * </p>
 *
 * @author Team Reservasi — IF2050 K01-G07
 * @version 1.0
 * @see id.ac.itb.stei.simfasor.model.Reservasi
 * @see id.ac.itb.stei.simfasor.boundary.HalamanReservasi
 * @see id.ac.itb.stei.simfasor.boundary.HalamanRiwayat
 */
public class ReservasiController {

    private static final Logger LOGGER = Logger.getLogger(ReservasiController.class.getName());

    // Atribut
    private final List<Reservasi> listReservasi;
    private final LapanganController lapanganController;
    private final PenyewaController penyewaController;
    private int idCounter;

    // Konstruktor
    public ReservasiController(LapanganController lapanganController,
            PenyewaController penyewaController) {
        this.lapanganController = lapanganController;
        this.penyewaController = penyewaController;
        this.listReservasi = new ArrayList<>();
        this.idCounter = 0;
        loadFromDatabase();
    }

    // Database Integration
    private void loadFromDatabase() {
        listReservasi.clear();
        java.util.List<Reservasi> data = id.ac.itb.stei.simfasor.util.Database.getInstance().loadReservasi();
        
        // Populate Penyewa and Lapangan objects from their IDs
        for (Reservasi r : data) {
            if (r.getPenyewa() != null) {
                Penyewa py = penyewaController.getPenyewaById(r.getPenyewa().getIdPenyewa());
                if (py != null) r.setPenyewa(py);
            }
            if (r.getLapangan() != null) {
                Lapangan lp = lapanganController.getLapanganById(r.getLapangan().getIdLapangan());
                if (lp != null) r.setLapangan(lp);
            }
        }
        
        listReservasi.addAll(data);
        
        // Update idCounter to max ID number in database to ensure new IDs don't overwrite existing ones
        idCounter = listReservasi.stream()
                .map(Reservasi::getIdReservasi)
                .filter(id -> id != null && id.startsWith("R"))
                .mapToInt(id -> {
                    try {
                        return Integer.parseInt(id.substring(1));
                    } catch (Exception e) {
                        return 0;
                    }
                })
                .max()
                .orElse(0);
    }

    /**
     * Refresh data reservasi dari database.
     * Juga refresh lapangan dan penyewa untuk memastikan foreign key references valid.
     */
    public void refreshFromDatabase() {
        lapanganController.refreshFromDatabase();
        penyewaController.refreshFromDatabase();
        loadFromDatabase();
    }

    // Operasi Utama — Create
    public boolean buatReservasi(Reservasi reservasi) {
        if (reservasi == null) {
            LOGGER.log(Level.WARNING, "Gagal buat: objek reservasi null.");
            return false;
        }
        if (reservasi.getPenyewa() == null) {
            LOGGER.log(Level.WARNING, "Gagal buat: penyewa null.");
            return false;
        }
        if (reservasi.getLapangan() == null) {
            LOGGER.log(Level.WARNING, "Gagal buat: lapangan null.");
            return false;
        }
        if (reservasi.getTanggal() == null || reservasi.getJamMulai() == null) {
            LOGGER.log(Level.WARNING, "Gagal buat: tanggal atau jam mulai null.");
            return false;
        }
        if (reservasi.getDurasi() <= 0) {
            LOGGER.log(Level.WARNING, "Gagal buat: durasi tidak valid (<= 0).");
            return false;
        }
        if (LocalDate.now().isAfter(reservasi.getTanggal())
                || (LocalDate.now().equals(reservasi.getTanggal())
                && LocalTime.now().isAfter(reservasi.getJamMulai()))) {
            LOGGER.log(Level.WARNING, "Gagal buat: waktu reservasi sudah lewat.");
            return false;
        }

        // Cek double booking
        boolean tersedia = cekKetersediaan(
                reservasi.getLapangan().getIdLapangan(),
                reservasi.getTanggal(),
                reservasi.getJamMulai(),
                reservasi.getDurasi());
        if (!tersedia) {
            LOGGER.log(Level.WARNING, "Gagal buat: lapangan bentrok jadwal.");
            return false;
        }

        // Generate ID jika belum ada
        if (reservasi.getIdReservasi() == null || reservasi.getIdReservasi().isBlank()) {
            reservasi.setIdReservasi(generateIdBaru());
        }

        reservasi.setStatusPembayaran(Reservasi.STATUS_PENDING);
        reservasi.setStatusReservasi(Reservasi.STATUS_RESERVASI_AKTIF);
        reservasi.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        reservasi.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        // Save to database
        if (!id.ac.itb.stei.simfasor.util.Database.getInstance().saveReservasi(reservasi)) {
            LOGGER.log(Level.WARNING, "Gagal menyimpan reservasi ke database.");
            return false;
        }

        listReservasi.add(reservasi);
        LOGGER.log(Level.INFO, "Reservasi berhasil dibuat: {0}", reservasi);
        return true;
    }

    // Operasi Utama — Update Status
    public boolean batalkanReservasi(String idReservasi) {
        if (idReservasi == null || idReservasi.isBlank()) {
            LOGGER.log(Level.WARNING, "Gagal batal: ID null atau kosong.");
            return false;
        }

        Reservasi target = getReservasiById(idReservasi);
        if (target == null) {
            LOGGER.log(Level.WARNING, "Gagal batal: reservasi {0} tidak ditemukan.", idReservasi);
            return false;
        }
        if (!target.isBisaDibatalkan()) {
            LOGGER.log(Level.WARNING, "Gagal batal: reservasi {0} tidak dapat dibatalkan (status: {1}).",
                    new Object[] { idReservasi, target.getStatusPembayaran() });
            return false;
        }

        target.setStatusPembayaran(Reservasi.STATUS_BATAL);
        target.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        
        // Save to database
        if (!id.ac.itb.stei.simfasor.util.Database.getInstance()
                .updateReservasiStatus(idReservasi, target.getStatusPembayaran(), target.getStatusReservasi())) {
            LOGGER.log(Level.WARNING, "Gagal menyimpan perubahan status reservasi ke database.");
            return false;
        }
        
        LOGGER.log(Level.INFO, "Reservasi {0} berhasil dibatalkan.", idReservasi);
        return true;
    }

    public boolean konfirmasiPembayaran(String idReservasi) {
        Reservasi target = getReservasiById(idReservasi);
        if (target == null) {
            LOGGER.log(Level.WARNING, "Gagal konfirmasi: reservasi {0} tidak ditemukan.", idReservasi);
            return false;
        }
        if (!Reservasi.STATUS_PENDING.equals(target.getStatusPembayaran())) {
            LOGGER.log(Level.WARNING, "Gagal konfirmasi: reservasi {0} bukan Pending.", idReservasi);
            return false;
        }

        target.setStatusPembayaran(Reservasi.STATUS_LUNAS);
        target.setStatusReservasi(Reservasi.STATUS_RESERVASI_SELESAI);
        target.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        
        // Save to database
        if (!id.ac.itb.stei.simfasor.util.Database.getInstance()
                .updateReservasiStatus(idReservasi, target.getStatusPembayaran(), target.getStatusReservasi())) {
            LOGGER.log(Level.WARNING, "Gagal menyimpan perubahan status reservasi ke database.");
            return false;
        }
        
        LOGGER.log(Level.INFO, "Reservasi {0} dikonfirmasi lunas.", idReservasi);
        return true;
    }

    public void ubahStatusPembayaran(String idReservasi, String status) {
        Reservasi target = getReservasiById(idReservasi);
        if (target == null)
            return;

        target.setStatusPembayaran(status);
        target.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        LOGGER.log(Level.INFO, "Status pembayaran reservasi {0} diubah ke {1}.",
                new Object[] { idReservasi, status });
    }

    // Query & Filter
    public List<Reservasi> getDaftarReservasi() {
        return new ArrayList<>(listReservasi);
    }

    public Reservasi getReservasiById(String idReservasi) {
        if (idReservasi == null || idReservasi.isBlank())
            return null;

        return listReservasi.stream()
                .filter(r -> r.getIdReservasi().equals(idReservasi))
                .findFirst()
                .orElse(null);
    }

    public List<Reservasi> getReservasiByFilter(String statusFilter,
            LocalDate tanggalFilter,
            String idLapanganFilter) {
        List<Reservasi> hasil = new ArrayList<>();

        for (Reservasi r : listReservasi) {
            boolean okStatus = statusFilter == null || statusFilter.isBlank()
                    || r.getStatusPembayaran().equalsIgnoreCase(statusFilter);
            boolean okTanggal = tanggalFilter == null
                    || tanggalFilter.equals(r.getTanggal());
            boolean okLapangan = idLapanganFilter == null || idLapanganFilter.isBlank()
                    || (r.getLapangan() != null
                            && r.getLapangan().getIdLapangan().equals(idLapanganFilter));

            if (okStatus && okTanggal && okLapangan) {
                hasil.add(r);
            }
        }
        return hasil;
    }

    public List<Reservasi> getRiwayatReservasi(String keyword,
            LocalDate tanggalDari,
            LocalDate tanggalSampai) {
        List<Reservasi> hasil = new ArrayList<>();
        String kw = (keyword == null ? "" : keyword.trim().toLowerCase());

        for (Reservasi r : listReservasi) {
            // Filter kata kunci pada kode, nama penyewa, nama lapangan
            boolean okKeyword = kw.isEmpty()
                    || r.getIdReservasi().toLowerCase().contains(kw)
                    || (r.getPenyewa() != null && r.getPenyewa().getNamaLengkap().toLowerCase().contains(kw))
                    || (r.getLapangan() != null && r.getLapangan().getNamaLapangan().toLowerCase().contains(kw));

            // Filter tanggal dari
            boolean okDari = tanggalDari == null
                    || (r.getTanggal() != null && !r.getTanggal().isBefore(tanggalDari));

            // Filter tanggal sampai
            boolean okSampai = tanggalSampai == null
                    || (r.getTanggal() != null && !r.getTanggal().isAfter(tanggalSampai));

            if (okKeyword && okDari && okSampai) {
                hasil.add(r);
            }
        }
        return hasil;
    }

    // Logika Bisnis
    public boolean cekKetersediaan(String idLapangan, LocalDate tanggal,
            LocalTime jamMulai, int durasi) {
        if (idLapangan == null || tanggal == null || jamMulai == null || durasi <= 0) {
            return false;
        }

        LocalTime jamSelesaiBaru = jamMulai.plusHours(durasi);

        for (Reservasi r : listReservasi) {
            // Lewati reservasi yang sudah dibatalkan
            if (Reservasi.STATUS_BATAL.equals(r.getStatusPembayaran()))
                continue;
            if (r.getLapangan() == null)
                continue;
            if (!r.getLapangan().getIdLapangan().equals(idLapangan))
                continue;
            if (!tanggal.equals(r.getTanggal()))
                continue;

            LocalTime jamMulaiAda = r.getJamMulai();
            LocalTime jamSelesaiAda = r.getJamSelesai();
            if (jamMulaiAda == null || jamSelesaiAda == null)
                continue;

            // Overlap: baru.mulai < ada.selesai AND baru.selesai > ada.mulai
            boolean overlap = jamMulai.isBefore(jamSelesaiAda) && jamSelesaiBaru.isAfter(jamMulaiAda);
            if (overlap)
                return false;
        }
        return true;
    }

    public double hitungBiaya(double tarifPerJam, int durasi) {
        return tarifPerJam * durasi;
    }

    public int getJumlahReservasi() {
        return listReservasi.size();
    }

    // ID Generator
    private String generateIdBaru() {
        idCounter++;
        return "R" + idCounter;
    }
}