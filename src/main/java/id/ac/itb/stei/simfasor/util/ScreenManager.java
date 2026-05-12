package id.ac.itb.stei.simfasor.util;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Container;

public final class ScreenManager {
    private static JFrame hostFrame;
    private static CardLayout cardLayout;
    private static JPanel cardPanel;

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

    public static void show(String name) {
        if (cardLayout != null && cardPanel != null) {
            cardLayout.show(cardPanel, name);
            if (hostFrame != null) {
                hostFrame.validate();
                hostFrame.repaint();
            }
        }
    }
}
