package id.ac.itb.stei.simfasor.controller;

import id.ac.itb.stei.simfasor.model.Laporan;
import id.ac.itb.stei.simfasor.model.Reservasi;
import id.ac.itb.stei.simfasor.model.Lapangan;
import id.ac.itb.stei.simfasor.model.Penyewa;
import id.ac.itb.stei.simfasor.util.Database;
import java.time.LocalDate;
import java.time.LocalTime;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class LaporanController {
    private int id;
    private Laporan laporanSaatIni;
    private final LapanganController lapanganController;
    private final PenyewaController penyewaController;

    public LaporanController(LapanganController lapanganController, PenyewaController penyewaController) {
        this.lapanganController = lapanganController;
        this.penyewaController = penyewaController;
    }

    public Laporan generateLaporan(Date periodeAwal, Date periodeAkhir, String jenisLapangan) {
        System.out.println("[INFO] Mengeksekusi algoritma Algo-017: Read from Database...");
        
        // Ensure controllers have fresh data
        lapanganController.refreshFromDatabase();
        penyewaController.refreshFromDatabase();
        
        // Load reservasi from database
        List<Reservasi> semuaData = Database.getInstance().loadReservasi();
        
        // Populate Penyewa and Lapangan objects from their IDs
        for (Reservasi r : semuaData) {
            if (r.getPenyewa() != null && r.getPenyewa().getIdPenyewa() != 0) {
                Penyewa py = penyewaController.getPenyewaById(r.getPenyewa().getIdPenyewa());
                if (py != null) r.setPenyewa(py);
            }
            if (r.getLapangan() != null && r.getLapangan().getIdLapangan() != null) {
                Lapangan lp = lapanganController.getLapanganById(r.getLapangan().getIdLapangan());
                if (lp != null) r.setLapangan(lp);
            }
        }

        List<Reservasi> hasilFilter = new ArrayList<>();
        java.text.SimpleDateFormat sdfData = new java.text.SimpleDateFormat("yyyy-MM-dd");
        java.text.SimpleDateFormat sdfInput = new java.text.SimpleDateFormat("yyyy-MM-dd");

        for (Reservasi r : semuaData) {
            boolean isLapanganMatch = "Semua Lapangan".equalsIgnoreCase(jenisLapangan) || 
                                      (r.getLapangan() != null && r.getLapangan().getNamaLapangan().equalsIgnoreCase(jenisLapangan));
                                      
            boolean isDateMatch = true;
            try {
                Date rDate = sdfData.parse(r.getTanggal().toString());
                if (periodeAwal != null && rDate.before(sdfInput.parse(sdfInput.format(periodeAwal)))) {
                    isDateMatch = false;
                }
                if (periodeAkhir != null && rDate.after(sdfInput.parse(sdfInput.format(periodeAkhir)))) {
                    isDateMatch = false;
                }
            } catch (Exception e) {
                // Ignore parse errors, let it pass
            }

            if (isLapanganMatch && isDateMatch) {
                hasilFilter.add(r);
            }
        }

        laporanSaatIni = new Laporan("LAP-" + System.currentTimeMillis(), periodeAwal, periodeAkhir, hasilFilter);
        return laporanSaatIni;
    }

    public Double rekapPendapatanSewa(List<Reservasi> listReservasi) {
        System.out.println("[INFO] Menjalankan algoritma Algo-018: Kalkulasi In-Memory...");
        double totalPendapatan = 0.0;
        if (listReservasi != null) {
            for (Reservasi reservasi : listReservasi) {
                if ("lunas".equalsIgnoreCase(reservasi.getStatusPembayaran())) {
                    totalPendapatan += reservasi.getTotalBiaya();
                }
            }
        }
        return Math.round(totalPendapatan * 100.0) / 100.0;
    }
}
