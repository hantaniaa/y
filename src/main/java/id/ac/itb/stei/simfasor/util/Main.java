package id.ac.itb.stei.simfasor.util;

import id.ac.itb.stei.simfasor.boundary.HalamanKelolaLapangan;
import id.ac.itb.stei.simfasor.boundary.HalamanKelolaPenyewa;
import id.ac.itb.stei.simfasor.boundary.HalamanReservasi;
import id.ac.itb.stei.simfasor.boundary.HalamanRiwayat;
import id.ac.itb.stei.simfasor.controller.LapanganController;
import id.ac.itb.stei.simfasor.controller.PenyewaController;
import id.ac.itb.stei.simfasor.controller.ReservasiController;
import id.ac.itb.stei.simfasor.boundary.HalamanNotifikasi;
import id.ac.itb.stei.simfasor.controller.NotifikasiController;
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
            // Initialize Database
            Database.getInstance().init();

            // Inisialisasi Controllers
            LapanganController lapanganController = new LapanganController();
            PenyewaController penyewaController = new PenyewaController();
            ReservasiController reservasiController = new ReservasiController(lapanganController, penyewaController);
            NotifikasiController notifikasiController = new NotifikasiController(reservasiController);

            // Inisialisasi Views (Halaman)
            HalamanKelolaLapangan lapanganWindow = new HalamanKelolaLapangan(lapanganController);
            HalamanKelolaPenyewa penyewaWindow = new HalamanKelolaPenyewa(penyewaController);
            id.ac.itb.stei.simfasor.boundary.HalamanLaporan laporanWindow = new id.ac.itb.stei.simfasor.boundary.HalamanLaporan(
                    lapanganController, penyewaController, reservasiController);

            // Menggunakan class HalamanReservasi yang sama dengan param tipe menu berbeda
            HalamanReservasi buatReservasiWindow = new HalamanReservasi(reservasiController, lapanganController,
                    penyewaController, HalamanReservasi.MODE_BUAT);
            HalamanReservasi statusReservasiWindow = new HalamanReservasi(reservasiController, lapanganController,
                    penyewaController, HalamanReservasi.MODE_STATUS);

            HalamanRiwayat riwayatWindow = new HalamanRiwayat(reservasiController);
            HalamanNotifikasi notifikasiWindow = new HalamanNotifikasi(notifikasiController);

            // Extract Content Panes
            Container lapanganContent = lapanganWindow.getContentPane();
            Container penyewaContent = penyewaWindow.getContentPane();
            Container buatReservasiContent = buatReservasiWindow.getContentPane();
            Container statusReservasiContent = statusReservasiWindow.getContentPane();
            Container riwayatContent = riwayatWindow.getContentPane();
            Container laporanContent = laporanWindow.getContentPane();
            Container notifikasiContent = notifikasiWindow.getContentPane();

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
            ScreenManager.addScreen("laporan", laporanContent);
            ScreenManager.addScreen("notifikasi", notifikasiContent);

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