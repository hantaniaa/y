package id.ac.itb.stei.simfasor.util;

import id.ac.itb.stei.simfasor.model.Notifikasi;
import javax.swing.*;
import javax.swing.border.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service untuk memantau dan menampilkan notifikasi terjadwal.
 * Berjalan di background thread dan memeriksa notifikasi setiap menit.
 */
public class NotificationService {
    private static final Logger LOGGER = Logger.getLogger(NotificationService.class.getName());
    private static NotificationService instance;
    private Thread workerThread;
    private volatile boolean running = false;
    private final Set<String> displayedNotifications = Collections.synchronizedSet(new HashSet<>());

    private NotificationService() {
    }

    public static synchronized NotificationService getInstance() {
        if (instance == null) {
            instance = new NotificationService();
        }
        return instance;
    }

    /**
     * Mulai service pemantauan notifikasi.
     */
    public void start() {
        if (running) return;
        running = true;
        workerThread = new Thread(this::monitorNotifications);
        workerThread.setName("NotificationWorker");
        workerThread.setDaemon(true);
        workerThread.start();
        LOGGER.log(Level.INFO, "NotificationService started");
    }

    /**
     * Hentikan service pemantauan notifikasi.
     */
    public void stop() {
        running = false;
        if (workerThread != null) {
            try {
                workerThread.join(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        LOGGER.log(Level.INFO, "NotificationService stopped");
    }

    /**
     * Main loop: periksa notifikasi setiap 30 detik
     */
    private void monitorNotifications() {
        while (running) {
            try {
                checkAndDisplayNotifications();
                Thread.sleep(30_000); // periksa setiap 30 detik
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error in notification monitor", e);
            }
        }
    }

    /**
     * Periksa notifikasi yang sudah waktunya dan tampilkan
     */
    private void checkAndDisplayNotifications() {
        try {
            LocalDateTime now = LocalDateTime.now();
            List<Notifikasi> allNotifications = Database.getInstance().loadNotifikasi();

            for (Notifikasi notif : allNotifications) {
                // Skip jika sudah ditampilkan atau sudah terkirim
                if (displayedNotifications.contains(notif.getIdNotifikasi())) {
                    continue;
                }
                if (notif.isStatusTerkirim()) {
                    continue;
                }

                // Periksa apakah notifikasi sudah waktunya (dalam 2 menit window)
                LocalDateTime scheduled = notif.getWaktuTerjadwal();
                if (scheduled != null && !scheduled.isAfter(now.plusMinutes(2)) && !scheduled.isBefore(now.minusMinutes(2))) {
                    displayNotification(notif);
                    displayedNotifications.add(notif.getIdNotifikasi());
                    markAsDelivered(notif.getIdNotifikasi());
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error checking notifications", e);
        }
    }

    /**
     * Tampilkan notifikasi via toast dialog
     */
    private void displayNotification(Notifikasi notif) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Create toast notification frame
                JFrame toastFrame = new JFrame();
                toastFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
                toastFrame.setUndecorated(true);
                toastFrame.setBackground(new java.awt.Color(0, 0, 0, 0));
                toastFrame.setSize(400, 120);
                toastFrame.setAlwaysOnTop(true);

                // Get screen dimensions untuk positioning bottom-right
                java.awt.GraphicsDevice gd = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
                int screenWidth = gd.getDisplayMode().getWidth();
                int screenHeight = gd.getDisplayMode().getHeight();
                toastFrame.setLocation(screenWidth - 420, screenHeight - 180);

                // Content panel
                JPanel panel = new JPanel();
                panel.setBackground(new java.awt.Color(0x1E, 0x40, 0xAF)); // Biru gelap
                panel.setLayout(new javax.swing.BoxLayout(panel, javax.swing.BoxLayout.Y_AXIS));
                panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

                // Title
                JLabel titleLabel = new JLabel("📋 Notifikasi Reservasi");
                titleLabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
                titleLabel.setForeground(java.awt.Color.WHITE);

                // Message
                JLabel messageLabel = new JLabel("<html>" + notif.getIsiPesan() + "</html>");
                messageLabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
                messageLabel.setForeground(java.awt.Color.WHITE);
                messageLabel.setVerticalAlignment(SwingConstants.TOP);

                // Info
                java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("HH:mm");
                JLabel infoLabel = new JLabel("ID Reservasi: " + notif.getIdReservasi() + " | Waktu: " + notif.getWaktuTerjadwal().format(fmt));
                infoLabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 10));
                infoLabel.setForeground(new java.awt.Color(0xE0, 0xE7, 0xFF));

                panel.add(titleLabel);
                panel.add(Box.createVerticalStrut(6));
                panel.add(messageLabel);
                panel.add(Box.createVerticalStrut(6));
                panel.add(infoLabel);

                toastFrame.setContentPane(panel);
                toastFrame.setVisible(true);

                // Auto-close setelah 8 detik
                javax.swing.Timer timer = new javax.swing.Timer(8000, e -> toastFrame.dispose());
                timer.setRepeats(false);
                timer.start();

                LOGGER.log(Level.INFO, "Notifikasi ditampilkan: {0}", notif.getIdNotifikasi());
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error displaying notification", e);
            }
        });
    }

    /**
     * Mark notifikasi sebagai delivered di database
     */
    private void markAsDelivered(String idNotifikasi) {
        try {
            java.sql.Connection conn = Database.getInstance().getConnection();
            String sql = "UPDATE notifikasi SET status_terkirim = 1 WHERE id_notifikasi = ?";

            try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                try {
                    ps.setInt(1, Integer.parseInt(idNotifikasi));
                } catch (NumberFormatException e) {
                    ps.setString(1, idNotifikasi);
                }

                ps.executeUpdate();
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error marking notification as delivered", e);
        }
    }
}
