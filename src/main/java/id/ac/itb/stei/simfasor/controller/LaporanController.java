package id.ac.itb.stei.simfasor.controller;

import id.ac.itb.stei.simfasor.model.Laporan;
import id.ac.itb.stei.simfasor.model.Lapangan;
import id.ac.itb.stei.simfasor.model.Penyewa;
import id.ac.itb.stei.simfasor.model.Reservasi;
import id.ac.itb.stei.simfasor.util.Database;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import java.time.ZoneId;

public class LaporanController {

    public Laporan generateLaporan(Date periodeAwal, Date periodeAkhir, String jenisLapangan) {
        System.out.println("[INFO] Mengeksekusi algoritma Algo-017 (database-backed)...");

        Database database = Database.getInstance();
        database.init();

        Map<String, Lapangan> lapanganById = new HashMap<>();
        for (Lapangan lapangan : database.loadLapangan()) {
            if (lapangan != null && lapangan.getIdLapangan() != null) {
                lapanganById.put(lapangan.getIdLapangan(), lapangan);
            }
        }

        Map<Integer, Penyewa> penyewaById = new HashMap<>();
        for (Penyewa penyewa : database.loadPenyewa()) {
            if (penyewa != null) {
                penyewaById.put(penyewa.getIdPenyewa(), penyewa);
            }
        }

        List<Reservasi> semuaData = new ArrayList<>();
        for (Reservasi reservasi : database.loadReservasi()) {
            if (reservasi == null) {
                continue;
            }

            if (reservasi.getPenyewa() != null) {
                Penyewa penyewa = penyewaById.get(reservasi.getPenyewa().getIdPenyewa());
                if (penyewa != null) {
                    reservasi.setPenyewa(penyewa);
                }
            }

            if (reservasi.getLapangan() != null) {
                Lapangan lapangan = lapanganById.get(reservasi.getLapangan().getIdLapangan());
                if (lapangan != null) {
                    reservasi.setLapangan(lapangan);
                }
            }

            semuaData.add(reservasi);
        }

        List<Reservasi> hasilFilter = new ArrayList<>();
        LocalDate tanggalAwal = periodeAwal == null ? null
                : periodeAwal.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate tanggalAkhir = periodeAkhir == null ? null
                : periodeAkhir.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        String lapanganDipilih = jenisLapangan == null ? "" : jenisLapangan.trim();

        for (Reservasi r : semuaData) {
            boolean isLapanganMatch = lapanganDipilih.isEmpty()
                    || "Semua Lapangan".equalsIgnoreCase(lapanganDipilih)
                    || (r.getLapangan() != null
                    && (lapanganDipilih.equalsIgnoreCase(r.getLapangan().getNamaLapangan())
                    || lapanganDipilih.equalsIgnoreCase(r.getLapangan().getIdLapangan())));

            boolean isDateMatch = true;
            LocalDate tanggalReservasi = r.getTanggal();
            if (tanggalReservasi != null && tanggalAwal != null && tanggalReservasi.isBefore(tanggalAwal)) {
                isDateMatch = false;
            }
            if (tanggalReservasi != null && tanggalAkhir != null && tanggalReservasi.isAfter(tanggalAkhir)) {
                isDateMatch = false;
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
