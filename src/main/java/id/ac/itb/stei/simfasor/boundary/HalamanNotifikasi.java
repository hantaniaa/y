package id.ac.itb.stei.simfasor.boundary;

import id.ac.itb.stei.simfasor.model.Notifikasi;
import id.ac.itb.stei.simfasor.util.Database;
import id.ac.itb.stei.simfasor.util.ScreenManager;
import com.kitfox.svg.app.beans.SVGIcon;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HalamanNotifikasi extends JFrame {

    private static final Color C_BG = new Color(0xFD, 0xFB, 0xF7);
    private static final Color C_DARK = new Color(0x2B, 0x2D, 0x42);
    private static final Color C_BLUE = new Color(0x43, 0x61, 0xEE);
    private static final Color C_PINK = new Color(0xF7, 0x25, 0x85);
    private static final Color C_GREEN = new Color(0x06, 0xD6, 0xA0);
    private static final Color C_YELLOW = new Color(0xFE, 0xE4, 0x40);
    private static final Color C_RED = new Color(0xDC, 0x26, 0x26);
    private static final Color C_GRAY = new Color(0xF8, 0xF9, 0xFA);
    private static final Color C_MUTED = new Color(0x6B, 0x72, 0x80);

    private static final String FONT_FAMILY = "Segoe UI";
    private static final Font F_LOGO_BIG = new Font(FONT_FAMILY, Font.BOLD, 30);
    private static final Font F_LOGO_DOT = new Font(FONT_FAMILY, Font.BOLD, 36);
    private static final Font F_LOGO_SUB = new Font(FONT_FAMILY, Font.PLAIN, 12);
    private static final Font F_NAV = new Font(FONT_FAMILY, Font.BOLD, 13);
    private static final Font F_PAGE_TITLE = new Font(FONT_FAMILY, Font.BOLD, 28);
    private static final Font F_SECTION = new Font(FONT_FAMILY, Font.BOLD, 16);
    private static final Font F_INPUT = new Font(FONT_FAMILY, Font.PLAIN, 13);
    private static final Font F_BTN_SMALL = new Font(FONT_FAMILY, Font.BOLD, 12);
    private static final Font F_TH = new Font(FONT_FAMILY, Font.BOLD, 10);
    private static final Font F_TD = new Font(FONT_FAMILY, Font.PLAIN, 12);
    private static final Font F_BADGE = new Font(FONT_FAMILY, Font.BOLD, 11);

    private static final int SIDEBAR_W = 254;
    private static final int HEADER_H = 74;
    private static final int BORDER_W = 2;

    private DefaultTableModel modelTabelNotifikasi;
    private JTable tabelNotifikasi;
    private JLabel labelTotalNotifikasi;

    private JLabel loadIconLabel(String name, int w, int h) {
        try {
            java.net.URL url = getClass().getResource("/images/icons/" + name + ".svg");
            if (url != null) {
                SVGIcon icon = new SVGIcon();
                icon.setSvgURI(url.toURI());
                icon.setPreferredSize(new Dimension(w, h));
                JLabel label = new JLabel(icon);
                label.setPreferredSize(new Dimension(w + 4, h + 4));
                return label;
            }
        } catch (Exception ignored) {
        }
        JLabel fb = new JLabel();
        fb.setPreferredSize(new Dimension(w + 4, h + 4));
        return fb;
    }

    public HalamanNotifikasi() {
        initFrame();
        buildUI();
        refreshTableData();
    }

    private void initFrame() {
        setTitle("SIMFASOR — Notifikasi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1440, 900);
        setMinimumSize(new Dimension(1100, 720));
        setLocationRelativeTo(null);
        getContentPane().setBackground(C_BG);
        getContentPane().setLayout(new BorderLayout());
    }

    private void buildUI() {
        getContentPane().add(buildSidebar(), BorderLayout.WEST);
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(C_BG);
        right.add(buildHeader(), BorderLayout.NORTH);
        right.add(buildMainContent(), BorderLayout.CENTER);
        getContentPane().add(right, BorderLayout.CENTER);
    }

    private JPanel buildSidebar() {
        JPanel sb = new JPanel(new BorderLayout());
        sb.setPreferredSize(new Dimension(SIDEBAR_W, 0));
        sb.setBackground(Color.WHITE);
        sb.setBorder(BorderFactory.createMatteBorder(0, 0, 0, BORDER_W, C_DARK));

        JPanel logoP = new JPanel();
        logoP.setLayout(new BoxLayout(logoP, BoxLayout.Y_AXIS));
        logoP.setOpaque(false);
        logoP.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoP.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK),
                new EmptyBorder(17, 24, 33, 24)));
        logoP.setPreferredSize(new Dimension(SIDEBAR_W - BORDER_W, 108));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblSim = new JLabel("SIMFASOR");
        lblSim.setFont(F_LOGO_BIG);
        lblSim.setForeground(C_BLUE);
        JLabel lblDot = new JLabel(" .");
        lblDot.setFont(F_LOGO_DOT);
        lblDot.setForeground(C_PINK);
        row.add(lblSim);
        row.add(lblDot);

        JLabel sub = new JLabel("<html>Sistem Manajemen Fasilitas<br>Olahraga &amp; Reservasi</html>");
        sub.setFont(F_LOGO_SUB);
        sub.setForeground(C_DARK);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        logoP.add(row);
        logoP.add(Box.createVerticalStrut(8));
        logoP.add(sub);
        sb.add(logoP, BorderLayout.NORTH);

        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(Color.WHITE);
        nav.setBorder(new EmptyBorder(16, 24, 284, 16));
        
        Object[][] items = { 
            { "Lapangan", "lapangan", false }, 
            { "Penyewa", "penyewa", false },
            { "Buat Reservasi", "buat-reservasi", false }, 
            { "Status Reservasi", "status-reservasi", false },
            { "Riwayat", "riwayat", false },
            { "Notifikasi", "notifikasi", true },
            { "Laporan", "laporan", false } 
        };
        
        for (Object[] it : items) {
            String lbl = (String) it[0];
            String key = (String) it[1];
            boolean act = (boolean) it[2];

            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, (44 - 20) / 2)) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (act) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(C_DARK);
                        g2.fillRoundRect(3, 3, getWidth() - 4, getHeight() - 4, 8, 8);
                        g2.setColor(C_BLUE);
                        g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 8, 8);
                        g2.setColor(C_DARK);
                        g2.setStroke(new BasicStroke(BORDER_W));
                        g2.drawRoundRect(0, 0, getWidth() - 5, getHeight() - 5, 8, 8);
                        g2.dispose();
                    }
                }
            };
            p.setBackground(act ? C_BLUE : Color.WHITE);
            p.setPreferredSize(new Dimension(act ? 215 : 222, act ? 44 : 48));
            p.setMaximumSize(new Dimension(act ? 215 : 222, act ? 44 : 48));
            p.setOpaque(true);
            p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            p.add(loadIconLabel(key + (act ? "Light" : ""), 18, 18));
            JLabel tLbl = new JLabel(lbl);
            tLbl.setFont(F_NAV);
            tLbl.setForeground(act ? Color.WHITE : C_DARK);
            p.add(tLbl);
            if (!act) {
                p.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        ScreenManager.show(key);
                    }
                });
            }
            nav.add(p);
            nav.add(Box.createVerticalStrut(14));
        }
        sb.add(nav, BorderLayout.CENTER);
        return sb;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.X_AXIS));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK));
        header.setPreferredSize(new Dimension(0, HEADER_H));

        JLabel title = new JLabel("Notifikasi Terjadwal");
        title.setFont(F_PAGE_TITLE);
        title.setForeground(C_DARK);
        title.setBorder(new EmptyBorder(20, 24, 20, 24));

        header.add(title);
        header.add(Box.createHorizontalGlue());

        JPanel rightSection = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 20));
        rightSection.setOpaque(false);
        
        labelTotalNotifikasi = new JLabel("Total: 0");
        labelTotalNotifikasi.setFont(F_SECTION);
        labelTotalNotifikasi.setForeground(C_BLUE);
        rightSection.add(labelTotalNotifikasi);
        
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(F_BTN_SMALL);
        btnRefresh.setBackground(C_BLUE);
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> refreshTableData());
        rightSection.add(btnRefresh);

        header.add(rightSection);
        return header;
    }

    private JPanel buildMainContent() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(C_BG);
        main.setBorder(new EmptyBorder(20, 20, 20, 20));

        String[] columns = { "ID Notifikasi", "ID Reservasi", "Tipe", "Pesan", "Waktu Terjadwal", "Status", "Aksi" };
        modelTabelNotifikasi = new DefaultTableModel(new Object[0][0], columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Hanya kolom aksi yang editable
            }
        };

        tabelNotifikasi = new JTable(modelTabelNotifikasi);
        tabelNotifikasi.setFont(F_TD);
        tabelNotifikasi.setRowHeight(36);
        tabelNotifikasi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelNotifikasi.setShowVerticalLines(false);
        tabelNotifikasi.setShowHorizontalLines(true);
        tabelNotifikasi.setGridColor(new Color(0xE5, 0xE7, 0xEB));
        tabelNotifikasi.setIntercellSpacing(new Dimension(0, 8));

        JTableHeader header = tabelNotifikasi.getTableHeader();
        header.setFont(F_TH);
        header.setBackground(Color.WHITE);
        header.setForeground(C_DARK);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xD1, 0xD5, 0xDB)));

        // Set column widths
        int[] colWidths = { 80, 100, 80, 250, 150, 100, 100 };
        for (int i = 0; i < colWidths.length; i++) {
            tabelNotifikasi.getColumnModel().getColumn(i).setPreferredWidth(colWidths[i]);
        }

        // Custom cell renderer for status and actions
        tabelNotifikasi.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int col) {
                String strValue = value != null ? value.toString() : "";
                JLabel label = new JLabel(strValue);
                label.setFont(F_BADGE);
                label.setOpaque(true);
                label.setBorder(new EmptyBorder(4, 8, 4, 8));
                
                boolean isSent = "Terkirim".equals(strValue);
                if (isSent) {
                    label.setBackground(new Color(0xD1));
                    label.setForeground(new Color(0x04, 0x74, 0x20));
                } else if ("Terjadwal".equals(strValue)) {
                    label.setBackground(new Color(0xFEF3C7));
                    label.setForeground(new Color(0x78, 0x35, 0x0E));
                }
                return label;
            }
        });

        tabelNotifikasi.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int col) {
                JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
                panel.setOpaque(false);
                
                JButton btn = new JButton("Hapus");
                btn.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
                btn.setBackground(C_RED);
                btn.setForeground(Color.WHITE);
                btn.setBorder(new EmptyBorder(4, 8, 4, 8));
                btn.setFocusPainted(false);
                btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                panel.add(btn);
                return panel;
            }
        });

        JScrollPane scrollPane = new JScrollPane(tabelNotifikasi);
        scrollPane.setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(0xE5, 0xE7, 0xEB), 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        main.add(scrollPane, BorderLayout.CENTER);
        return main;
    }

    private void refreshTableData() {
        modelTabelNotifikasi.setRowCount(0);
        
        try {
            List<Notifikasi> notifikasi = Database.getInstance().loadNotifikasi();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            
            for (Notifikasi n : notifikasi) {
                Object[] row = {
                    n.getIdNotifikasi(),
                    n.getIdReservasi(),
                    n.getTipeNotifikasi(),
                    n.getIsiPesan(),
                    n.getWaktuTerjadwal() != null ? n.getWaktuTerjadwal().format(fmt) : "-",
                    n.isStatusTerkirim() ? "Terkirim" : "Terjadwal",
                    "Hapus"
                };
                modelTabelNotifikasi.addRow(row);
            }
            
            labelTotalNotifikasi.setText("Total: " + notifikasi.size());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat notifikasi: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

