package id.ac.itb.stei.simfasor.util;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Container;
import java.util.HashMap;
import java.util.Map;

/**
 * Mengelola navigasi layar (screen switching) menggunakan CardLayout.
 * Mendukung notifikasi refresh saat layar ditampilkan.
 */
public final class ScreenManager {
    private static JFrame hostFrame;
    private static CardLayout cardLayout;
    private static JPanel cardPanel;
    
    // Interface untuk screen yang ingin notifikasi saat ditampilkan
    public interface ScreenRefreshListener {
        void onScreenShown();
    }
    
    // Menyimpan listeners untuk setiap screen
    private static final Map<String, ScreenRefreshListener> screenListeners = new HashMap<>();

    private ScreenManager() {
    }

    public static void init(JFrame frame, CardLayout layout, JPanel panel) {
        hostFrame = frame;
        cardLayout = layout;
        cardPanel = panel;
    }

    public static void addScreen(String name, Container content) {
        if (cardPanel != null) {
            cardPanel.add(content, name);
        }
    }

    /**
     * Register screen untuk menerima notifikasi saat ditampilkan.
     */
    public static void registerScreenListener(String screenName, ScreenRefreshListener listener) {
        screenListeners.put(screenName, listener);
    }

    public static void show(String name) {
        if (cardLayout != null && cardPanel != null) {
            cardLayout.show(cardPanel, name);
            if (hostFrame != null) {
                hostFrame.validate();
                hostFrame.repaint();
            }
            
            // Notifikasi screen yang ditampilkan untuk refresh data
            if (screenListeners.containsKey(name)) {
                screenListeners.get(name).onScreenShown();
            }
        }
    }
}
