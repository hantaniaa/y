package id.ac.itb.stei.simfasor.controller;

import id.ac.itb.stei.simfasor.model.Laporan;
import id.ac.itb.stei.simfasor.model.Reservasi;
import id.ac.itb.stei.simfasor.model.Lapangan;
import id.ac.itb.stei.simfasor.model.Penyewa;
import java.time.LocalDate;
import java.time.LocalTime;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class LaporanController {
    private int id;
    private Laporan laporanSaatIni;

    public Laporan generateLaporan(Date periodeAwal, Date periodeAkhir, String jenisLapangan) {
        System.out.println("[INFO] Mengeksekusi algoritma Algo-017 (Q-032 Mock)...");
        List<Reservasi> semuaData = new ArrayList<>();
        
        Penyewa p1 = new Penyewa(); p1.setNamaDepan("Mafuyu"); p1.setNamaBelakang("Asahina");
        Lapangan l1 = new Lapangan(); l1.setNamaLapangan("Futsal A1");
        semuaData.add(new Reservasi("R1", p1, l1, LocalDate.of(2026, 4, 30), LocalTime.of(18, 0), 2, 300000.0, "Lunas"));

        Penyewa p2 = new Penyewa(); p2.setNamaDepan("Knee"); p2.setNamaBelakang("Gears");
        Lapangan l2 = new Lapangan(); l2.setNamaLapangan("Basket Indoor");
        semuaData.add(new Reservasi("R2", p2, l2, LocalDate.of(2026, 5, 2), LocalTime.of(10, 0), 1, 150000.0, "Lunas"));

        Penyewa p3 = new Penyewa(); p3.setNamaDepan("Budi"); p3.setNamaBelakang("Aswansixth");
        semuaData.add(new Reservasi("R3", p3, l1, LocalDate.of(2026, 5, 15), LocalTime.of(19, 0), 2, 300000.0, "Pending"));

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
