package id.ac.itb.stei.simfasor.util;

import id.ac.itb.stei.simfasor.boundary.HalamanKelolaLapangan;
import id.ac.itb.stei.simfasor.boundary.HalamanKelolaPenyewa;
import id.ac.itb.stei.simfasor.boundary.HalamanReservasi;
import id.ac.itb.stei.simfasor.boundary.HalamanRiwayat;
import id.ac.itb.stei.simfasor.controller.LapanganController;
import id.ac.itb.stei.simfasor.controller.PenyewaController;
import id.ac.itb.stei.simfasor.controller.ReservasiController;
import java.awt.CardLayout;
import java.awt.Container;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            // Inisialisasi Database
            id.ac.itb.stei.simfasor.util.Database.getInstance().init();
            
            // Mulai NotificationService
            id.ac.itb.stei.simfasor.util.NotificationService.getInstance().start();

            // Inisialisasi Controllers
            LapanganController lapanganController = new LapanganController();
            PenyewaController penyewaController = new PenyewaController();
            id.ac.itb.stei.simfasor.controller.NotifikasiController notifikasiController = new id.ac.itb.stei.simfasor.controller.NotifikasiController();
            ReservasiController reservasiController = new ReservasiController(lapanganController, penyewaController, notifikasiController);

            // Load data from DB if present
            try {
                id.ac.itb.stei.simfasor.util.Database db = id.ac.itb.stei.simfasor.util.Database.getInstance();
                java.util.List<id.ac.itb.stei.simfasor.model.Lapangan> lapDB = db.loadLapangan();
                if (lapDB != null && !lapDB.isEmpty()) lapanganController.loadFromDatabase(lapDB);
            } catch (Exception ignored) {}
            try {
                id.ac.itb.stei.simfasor.util.Database db = id.ac.itb.stei.simfasor.util.Database.getInstance();
                java.util.List<id.ac.itb.stei.simfasor.model.Penyewa> penyDB = db.loadPenyewa();
                if (penyDB != null && !penyDB.isEmpty()) penyewaController.loadFromDatabase(penyDB);
                java.util.List<id.ac.itb.stei.simfasor.model.Reservasi> resDB = db.loadReservasi();
                if (resDB != null && !resDB.isEmpty()) {
                    // resolve references to Penyewa and Lapangan
                    java.util.List<id.ac.itb.stei.simfasor.model.Reservasi> resolved = new java.util.ArrayList<>();
                    for (id.ac.itb.stei.simfasor.model.Reservasi r : resDB) {
                        if (r.getPenyewa() != null) {
                            id.ac.itb.stei.simfasor.model.Penyewa p = penyewaController.getPenyewaById(r.getPenyewa().getIdPenyewa());
                            r.setPenyewa(p);
                        }
                        if (r.getLapangan() != null) {
                            id.ac.itb.stei.simfasor.model.Lapangan l = lapanganController.getLapanganById(r.getLapangan().getIdLapangan());
                            r.setLapangan(l);
                        }
                        resolved.add(r);
                        // schedule notifications if future
                        if (r.getTanggal() != null && r.getJamMulai() != null) {
                            java.time.LocalDateTime mulai = java.time.LocalDateTime.of(r.getTanggal(), r.getJamMulai());
                            java.time.LocalDateTime selesai = mulai.plusHours(r.getDurasi());
                            if (selesai.isAfter(java.time.LocalDateTime.now())) {
                                notifikasiController.jadwalkanNotifikasi(r.getIdReservasi(), mulai, selesai, r.getLapangan() != null ? r.getLapangan().getNamaLapangan() : "");
                            }
                        }
                    }
                    reservasiController.loadFromDatabase(resolved);
                }
            } catch (Exception ignored) {}

            // Inisialisasi Views (Halaman)
            HalamanKelolaLapangan lapanganWindow = new HalamanKelolaLapangan(lapanganController);
            HalamanKelolaPenyewa penyewaWindow = new HalamanKelolaPenyewa(penyewaController);
            id.ac.itb.stei.simfasor.boundary.HalamanLaporan laporanWindow = new id.ac.itb.stei.simfasor.boundary.HalamanLaporan();

            // Menggunakan class HalamanReservasi yang sama dengan param tipe menu berbeda
            HalamanReservasi buatReservasiWindow = new HalamanReservasi(reservasiController, lapanganController,
                    penyewaController, HalamanReservasi.MODE_BUAT);
            HalamanReservasi statusReservasiWindow = new HalamanReservasi(reservasiController, lapanganController,
                    penyewaController, HalamanReservasi.MODE_STATUS);

            HalamanRiwayat riwayatWindow = new HalamanRiwayat(reservasiController);
            id.ac.itb.stei.simfasor.boundary.HalamanNotifikasi notifikasiWindow = new id.ac.itb.stei.simfasor.boundary.HalamanNotifikasi();

            // Extract Content Panes
            Container lapanganContent = lapanganWindow.getContentPane();
            Container penyewaContent = penyewaWindow.getContentPane();
            Container buatReservasiContent = buatReservasiWindow.getContentPane();
            Container statusReservasiContent = statusReservasiWindow.getContentPane();
            Container riwayatContent = riwayatWindow.getContentPane();
            Container notifikasiContent = notifikasiWindow.getContentPane();
            Container laporanContent = laporanWindow.getContentPane();

            // Setup Host Frame
            JFrame host = new JFrame("SIMFASOR");
            CardLayout layout = new CardLayout();
            JPanel cards = new JPanel(layout);

            ScreenManager.init(host, layout, cards);

            // Registrasi Layar
            ScreenManager.addScreen("lapangan", lapanganContent);
            ScreenManager.addScreen("penyewa", penyewaContent);
            ScreenManager.addScreen("buat-reservasi", buatReservasiContent);
            ScreenManager.addScreen("status-reservasi", statusReservasiContent);
            ScreenManager.addScreen("riwayat", riwayatContent);
            ScreenManager.addScreen("notifikasi", notifikasiContent);
            ScreenManager.addScreen("laporan", laporanContent);

            host.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            host.setContentPane(cards);
            host.setSize(1440, 900);
            host.setLocationRelativeTo(null);
            host.setVisible(true);

            // Set Start Screen
            ScreenManager.show("buat-reservasi");
        });
    }
}