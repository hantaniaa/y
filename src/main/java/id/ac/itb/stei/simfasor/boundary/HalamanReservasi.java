package id.ac.itb.stei.simfasor.boundary;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import com.kitfox.svg.app.beans.SVGIcon;

import id.ac.itb.stei.simfasor.controller.LapanganController;
import id.ac.itb.stei.simfasor.controller.PenyewaController;
import id.ac.itb.stei.simfasor.controller.ReservasiController;
import id.ac.itb.stei.simfasor.model.Lapangan;
import id.ac.itb.stei.simfasor.model.Penyewa;
import id.ac.itb.stei.simfasor.model.Reservasi;
import id.ac.itb.stei.simfasor.util.ScreenManager;

public class HalamanReservasi extends JFrame implements ScreenManager.ScreenRefreshListener {

    // =========================================================================
    // DESIGN TOKENS
    // =========================================================================
    private static final Color C_BG = new Color(0xFD, 0xFB, 0xF7);
    private static final Color C_DARK = new Color(0x2B, 0x2D, 0x42);
    private static final Color C_BLUE = new Color(0x43, 0x61, 0xEE);
    private static final Color C_PINK = new Color(0xF7, 0x25, 0x85);
    private static final Color C_GREEN = new Color(0x06, 0xD6, 0xA0);
    private static final Color C_YELLOW = new Color(0xFE, 0xE4, 0x40);
    private static final Color C_LAVENDER = new Color(0xE0, 0xE7, 0xFF);
    private static final Color C_PEACH = new Color(0xFF, 0xF1, 0xE6);
    private static final Color C_GRAY = new Color(0xF8, 0xF9, 0xFA);
    private static final Color C_STRIPE = new Color(0xF3, 0xF4, 0xF6);
    private static final Color C_LIGHT_GREEN = new Color(0xD1, 0xFA, 0xE5);
    private static final Color C_LIGHT_PINK = new Color(0xFF, 0xE4, 0xE6);
    private static final Color C_MUTED = new Color(0x6B, 0x72, 0x80);

    private static final String FONT_FAMILY = "Segoe UI";
    private static final Font F_LOGO_BIG = new Font(FONT_FAMILY, Font.BOLD, 30);
    private static final Font F_LOGO_DOT = new Font(FONT_FAMILY, Font.BOLD, 36);
    private static final Font F_LOGO_SUB = new Font(FONT_FAMILY, Font.PLAIN, 12);
    private static final Font F_NAV = new Font(FONT_FAMILY, Font.BOLD, 13);
    private static final Font F_PAGE_TITLE = new Font(FONT_FAMILY, Font.BOLD, 28);
    private static final Font F_PAGE_SUB = new Font(FONT_FAMILY, Font.PLAIN, 13);
    private static final Font F_SECTION = new Font(FONT_FAMILY, Font.BOLD, 16);
    private static final Font F_LABEL = new Font(FONT_FAMILY, Font.BOLD, 12);
    private static final Font F_INPUT = new Font(FONT_FAMILY, Font.PLAIN, 13);
    private static final Font F_BTN_PRIMARY = new Font(FONT_FAMILY, Font.BOLD, 14);
    private static final Font F_BTN_SMALL = new Font(FONT_FAMILY, Font.BOLD, 12);
    private static final Font F_TH = new Font(FONT_FAMILY, Font.BOLD, 10);
    private static final Font F_TD = new Font(FONT_FAMILY, Font.PLAIN, 12);
    private static final Font F_TD_BOLD = new Font(FONT_FAMILY, Font.BOLD, 12);
    private static final Font F_BADGE = new Font(FONT_FAMILY, Font.BOLD, 11);
    private static final Font F_ALERT = new Font(FONT_FAMILY, Font.BOLD, 12);

    private static final int SIDEBAR_W = 254;
    private static final int HEADER_H = 74;
    private static final int BORDER_W = 2;
    private static final int SHADOW_OFFSET = 4;

    public static final String MODE_BUAT = "BUAT";
    public static final String MODE_STATUS = "STATUS";

    // =========================================================================
    // State & Controllers
    // =========================================================================
    private final ReservasiController reservasiController;
    private final LapanganController lapanganController;
    private final PenyewaController penyewaController;
    private final String tipeMenu;

    private JComboBox<String> comboPenyewa;
    private JComboBox<String> comboLapangan;
    private JTextField fieldTanggal;
    private JTextField fieldJam;
    private JTextField fieldDurasi;
    private JLabel lblSumPenyewa, lblSumLapangan, lblSumTarif, lblSumTanggal, lblSumJam, lblSumDurasi, lblSumTotal;
    private List<Penyewa> listPenyewaAktif;
    private List<Lapangan> listLapanganAktif;

    private JComboBox<String> filterStatus;
    private JTextField filterTanggal;
    private JComboBox<String> filterLapangan;
    private DefaultTableModel modelTabelStatus;
    private JTable tabelStatus;

    private JPanel panelAlert;
    private JLabel lblAlertIcon, lblAlertText;
    private Timer alertTimer;

    // =========================================================================
    // Helper: SVG Icons
    // =========================================================================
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

        // Tampilkan label kosong dengan ukuran fix jika icon tidak ada (mencegah teks
        // merusak margin)
        JLabel fallback = new JLabel();
        fallback.setPreferredSize(new Dimension(w + 4, h + 4));
        return fallback;
    }

    private ImageIcon loadImageIcon(String name, int w, int h) {
        try {
            java.net.URL url = getClass().getResource("/images/icons/" + name + ".svg");
            if (url != null) {
                SVGIcon icon = new SVGIcon();
                icon.setSvgURI(url.toURI());
                icon.setPreferredSize(new Dimension(w, h));
                return icon;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    // =========================================================================
    // Konstruktor
    // =========================================================================
    public HalamanReservasi(ReservasiController rc, LapanganController lc, PenyewaController pc, String tipeMenu) {
        this.reservasiController = rc;
        this.lapanganController = lc;
        this.penyewaController = pc;
        this.tipeMenu = tipeMenu;

        initFrame();
        buildUI();

        if (MODE_BUAT.equals(tipeMenu)) {
            loadDataDropdown();
            // Register untuk notifikasi screen
            ScreenManager.registerScreenListener("buat-reservasi", this);
        } else {
            loadDataFilter();
            tampilkanDaftarStatus();
            // Register untuk notifikasi screen
            ScreenManager.registerScreenListener("status-reservasi", this);
        }
    }

    /**
     * Implementasi ScreenRefreshListener - dipanggil saat screen ditampilkan.
     */
    @Override
    public void onScreenShown() {
        refreshData();
    }

    /**
     * Refresh semua data dropdown dan filter ketika halaman ditampilkan.
     * Dipanggil otomatis ketika user navigasi ke halaman ini.
     */
    private void refreshData() {
        // Refresh data dari database terlebih dahulu
        reservasiController.refreshFromDatabase();
        
        if (MODE_BUAT.equals(tipeMenu)) {
            comboPenyewa.removeAllItems();
            comboLapangan.removeAllItems();
            loadDataDropdown();
        } else {
            filterLapangan.removeAllItems();
            loadDataFilter();
            tampilkanDaftarStatus();
        }
    }

    private void initFrame() {
        setTitle(MODE_BUAT.equals(tipeMenu) ? "SIMFASOR — Buat Reservasi" : "SIMFASOR — Status Reservasi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1440, 900);
        setMinimumSize(new Dimension(1100, 720));
        setLocationRelativeTo(null);
        getContentPane().setBackground(C_BG);
        getContentPane().setLayout(new BorderLayout());
    }

    // =========================================================================
    // Build UI Utama
    // =========================================================================
    private void buildUI() {
        getContentPane().add(buildSidebar(), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(C_BG);
        right.add(buildHeader(), BorderLayout.NORTH);
        right.add(buildMainScroll(), BorderLayout.CENTER);
        getContentPane().add(right, BorderLayout.CENTER);
    }

    private JPanel buildSidebar() {
        JPanel sb = new JPanel(new BorderLayout());
        sb.setPreferredSize(new Dimension(SIDEBAR_W, 0));
        sb.setBackground(Color.WHITE);
        sb.setBorder(BorderFactory.createMatteBorder(0, 0, 0, BORDER_W, C_DARK));
        sb.add(buildSidebarLogo(), BorderLayout.NORTH);
        sb.add(buildSidebarNav(), BorderLayout.CENTER);
        sb.add(buildSidebarUser(), BorderLayout.SOUTH);
        return sb;
    }

    private JPanel buildSidebarLogo() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT); // FIX: Memastikan container rata kiri
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK),
                new EmptyBorder(17, 24, 33, 24)));
        p.setPreferredSize(new Dimension(SIDEBAR_W - BORDER_W, 108));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT); // FIX: Memastikan baris teks rata kiri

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
        sub.setAlignmentX(Component.LEFT_ALIGNMENT); // FIX: Teks sub-judul rata kiri

        p.add(row);
        p.add(Box.createVerticalStrut(8));
        p.add(sub);
        return p;
    }

    private JPanel buildSidebarNav() {
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(Color.WHITE);
        nav.setBorder(new EmptyBorder(16, 24, 284, 16));

        String targetActive = MODE_BUAT.equals(tipeMenu) ? "buat-reservasi" : "status-reservasi";

        Object[][] items = {
                { "Lapangan", "lapangan" }, { "Penyewa", "penyewa" },
                { "Buat Reservasi", "buat-reservasi" }, { "Status Reservasi", "status-reservasi" },
                { "Riwayat", "riwayat" }, { "Laporan", "laporan" }
        };
        for (Object[] it : items) {
            String label = (String) it[0];
            String key = (String) it[1];
            nav.add(buildNavBtn(label, key, key.equals(targetActive)));
            nav.add(Box.createVerticalStrut(14));
        }
        return nav;
    }

    private JPanel buildNavBtn(String label, String key, boolean active) {
        Color fg = active ? Color.WHITE : C_DARK;
        int btnW = active ? 215 : 222, btnH = active ? 44 : 48;
        int radius = active ? 8 : 12, shad = active ? 3 : 0;

        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, (btnH - 20) / 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (active) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(C_DARK);
                    g2.fillRoundRect(shad, shad, getWidth() - shad - 1, getHeight() - shad - 1, radius, radius);
                    g2.setColor(C_BLUE);
                    g2.fillRoundRect(0, 0, getWidth() - shad - 1, getHeight() - shad - 1, radius, radius);
                    g2.setColor(C_DARK);
                    g2.setStroke(new BasicStroke(BORDER_W));
                    g2.drawRoundRect(0, 0, getWidth() - shad - 2, getHeight() - shad - 2, radius, radius);
                    g2.dispose();
                }
            }
        };
        p.setBackground(active ? C_BLUE : Color.WHITE);
        p.setPreferredSize(new Dimension(btnW, btnH));
        p.setMaximumSize(new Dimension(btnW, btnH));
        p.setOpaque(true);
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        String iconName = key + (active ? "Light" : "");
        JLabel ico = loadIconLabel(iconName, 18, 18);
        ico.setBorder(new EmptyBorder(0, 4, 0, 8));

        JLabel lbl = new JLabel(label);
        lbl.setFont(F_NAV);
        lbl.setForeground(fg);
        p.add(ico);
        p.add(lbl);

        if (!active) {
            p.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    p.setBackground(C_GRAY);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    p.setBackground(Color.WHITE);
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    ScreenManager.show(key);
                }
            });
        }
        return p;
    }

    private JPanel buildSidebarUser() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 14));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createMatteBorder(BORDER_W, 0, 0, 0, C_DARK));

        JPanel pnl = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_DARK);
                g2.fillOval(2, 2, 36, 36);
                g2.setColor(C_YELLOW);
                g2.fillOval(0, 0, 36, 36);
                g2.setColor(C_DARK);
                g2.setStroke(new BasicStroke(BORDER_W));
                g2.drawOval(0, 0, 35, 35);
                g2.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
                g2.setColor(C_DARK);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("M", (36 - fm.stringWidth("M")) / 2, (36 - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        pnl.setPreferredSize(new Dimension(38, 38));
        pnl.setOpaque(false);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        JLabel n = new JLabel("Mafuyu");
        n.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        n.setForeground(C_DARK);
        JLabel r = new JLabel("Admin");
        r.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        r.setForeground(C_MUTED);
        info.add(n);
        info.add(r);
        p.add(pnl);
        p.add(info);
        return p;
    }

    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(C_BG);
        h.setPreferredSize(new Dimension(0, HEADER_H));
        h.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK),
                new EmptyBorder(16, 24, 18, 32)));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);

        JPanel p = new JPanel(null);
        p.setPreferredSize(new Dimension(44, 40));
        p.setOpaque(false);
        JPanel btn = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_DARK);
                g2.fillOval(2, 2, 35, 35);
                g2.setColor(Color.WHITE);
                g2.fillOval(0, 0, 35, 35);
                g2.setColor(C_DARK);
                g2.setStroke(new BasicStroke(BORDER_W));
                g2.drawOval(0, 0, 34, 34);
                g2.dispose();
            }
        };
        btn.setOpaque(false);
        btn.setBounds(0, 0, 37, 37);
        btn.add(loadIconLabel("notifikasi", 16, 16));
        p.add(btn);
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                ScreenManager.show("notifikasi");
            }
        });
        right.add(p);

        h.add(right, BorderLayout.EAST);
        return h;
    }

    private JScrollPane buildMainScroll() {
        JPanel konten = new JPanel();
        konten.setLayout(new BoxLayout(konten, BoxLayout.Y_AXIS));
        konten.setBackground(C_BG);
        konten.setBorder(new EmptyBorder(36, 36, 36, 36));

        konten.add(buildHeading());
        konten.add(Box.createVerticalStrut(20));

        panelAlert = buildAlertBanner();
        // Gunakan wrapper khusus agar alert tidak melar ke samping secara tidak
        // proporsional
        konten.add(wrapInFixed(panelAlert));
        konten.add(Box.createVerticalStrut(28));

        if (MODE_BUAT.equals(tipeMenu)) {
            konten.add(buildTwoColumnBuat());
        } else {
            konten.add(buildStatusLayout());
        }

        JScrollPane sc = new JScrollPane(konten);
        sc.setBorder(null);
        sc.getViewport().setBackground(C_BG);
        sc.getVerticalScrollBar().setUnitIncrement(14);
        return sc;
    }

    private JPanel buildHeading() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        JLabel t = new JLabel(MODE_BUAT.equals(tipeMenu) ? "Buat Reservasi" : "Status Reservasi");
        t.setFont(F_PAGE_TITLE);
        t.setForeground(C_DARK);
        t.setAlignmentX(LEFT_ALIGNMENT);
        JLabel s = new JLabel(MODE_BUAT.equals(tipeMenu) ? "Catat reservasi lapangan baru dengan cepat."
                : "Verifikasi pembayaran dan kelola pembatalan reservasi.");
        s.setFont(F_PAGE_SUB);
        s.setForeground(C_MUTED);
        s.setAlignmentX(LEFT_ALIGNMENT);
        p.add(t);
        p.add(Box.createVerticalStrut(3));
        p.add(s);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        return p;
    }

    private JPanel buildAlertBanner() {
        JPanel outer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth() - SHADOW_OFFSET, h = getHeight() - SHADOW_OFFSET;
                g2.setColor(C_DARK);
                g2.fillRoundRect(SHADOW_OFFSET / 2, SHADOW_OFFSET / 2, w, h, 10, 10);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, w, h, 10, 10);
                g2.setColor(C_DARK);
                g2.setStroke(new BasicStroke(BORDER_W));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
                g2.dispose();
            }
        };
        outer.setOpaque(false);
        outer.setBackground(C_LIGHT_GREEN);

        // Fix ukuran alert
        Dimension alertDim = new Dimension(1080, 52);
        outer.setPreferredSize(alertDim);
        outer.setMinimumSize(alertDim);
        outer.setMaximumSize(alertDim);

        JPanel inner = new JPanel(new BorderLayout(10, 0));
        inner.setOpaque(false);
        inner.setBorder(new EmptyBorder(12, 16, 12, 12));
        lblAlertIcon = new JLabel();
        lblAlertIcon.setPreferredSize(new Dimension(28, 28));
        lblAlertIcon.setHorizontalAlignment(SwingConstants.CENTER);
        lblAlertText = new JLabel(" ");
        lblAlertText.setFont(F_ALERT);
        lblAlertText.setForeground(C_DARK);

        JButton close = new JButton("×");
        close.setFont(new Font(FONT_FAMILY, Font.BOLD, 18));
        close.setForeground(C_MUTED);
        close.setBorderPainted(false);
        close.setContentAreaFilled(false);
        close.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        close.addActionListener(e -> sembunyikanAlert());

        inner.add(lblAlertIcon, BorderLayout.WEST);
        inner.add(lblAlertText, BorderLayout.CENTER);
        inner.add(close, BorderLayout.EAST);
        outer.add(inner, BorderLayout.CENTER);
        outer.setVisible(false);
        return outer;
    }

    // =========================================================================
    // LAYOUT: BUAT RESERVASI
    // =========================================================================
    private JPanel buildTwoColumnBuat() {
        // FIX: Menggunakan FlowLayout murni agar ukuran form tidak di-stretch oleh
        // Parent
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);

        p.add(buildFormDetailReservasi());
        p.add(Box.createHorizontalStrut(24));
        p.add(buildCardRingkasan());

        return p;
    }

    private JPanel buildFormDetailReservasi() {
        JPanel shadow = createShadowCard(C_LAVENDER, new Dimension(680, 420));
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel hr = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        hr.setOpaque(false);
        hr.setAlignmentX(LEFT_ALIGNMENT);
        hr.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel ico = loadIconLabel("buat-reservasi", 16, 16);
        JLabel tit = new JLabel("Detail Reservasi");
        tit.setFont(F_SECTION);
        tit.setForeground(C_DARK);
        hr.add(ico);
        hr.add(tit);
        form.add(hr);
        form.add(Box.createVerticalStrut(16));

        JPanel row1 = new JPanel(new GridLayout(1, 2, 20, 0));
        row1.setOpaque(false);
        row1.setAlignmentX(LEFT_ALIGNMENT);
        JPanel pnlPenyewa = new JPanel();
        pnlPenyewa.setLayout(new BoxLayout(pnlPenyewa, BoxLayout.Y_AXIS));
        pnlPenyewa.setOpaque(false);
        JLabel lbPenyewa = mkLabel("Penyewa");
        lbPenyewa.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18)); // ← tambahkan ini
        pnlPenyewa.add(lbPenyewa);
        pnlPenyewa.add(Box.createVerticalStrut(8));
        comboPenyewa = mkCombo();
        pnlPenyewa.add(comboPenyewa);

        JPanel pnlLapangan = new JPanel();
        pnlLapangan.setLayout(new BoxLayout(pnlLapangan, BoxLayout.Y_AXIS));
        pnlLapangan.setOpaque(false);
        pnlLapangan.add(mkLabel("Lapangan (hanya tersedia)"));
        pnlLapangan.add(Box.createVerticalStrut(8));
        comboLapangan = mkCombo();
        pnlLapangan.add(comboLapangan);

        row1.add(pnlPenyewa);
        row1.add(pnlLapangan);
        row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        form.add(row1);
        form.add(Box.createVerticalStrut(16));

        JPanel row2 = new JPanel(new GridLayout(1, 2, 20, 0));
        row2.setOpaque(false);
        row2.setAlignmentX(LEFT_ALIGNMENT);
        JPanel pnlTgl = new JPanel();
        pnlTgl.setLayout(new BoxLayout(pnlTgl, BoxLayout.Y_AXIS));
        pnlTgl.setOpaque(false);
        pnlTgl.add(mkLabel("Tanggal"));
        pnlTgl.add(Box.createVerticalStrut(8));
        fieldTanggal = mkInput("YYYY-MM-DD");
        pnlTgl.add(fieldTanggal);

        JPanel pnlJam = new JPanel();
        pnlJam.setLayout(new BoxLayout(pnlJam, BoxLayout.Y_AXIS));
        pnlJam.setOpaque(false);
        pnlJam.add(mkLabel("Jam Mulai"));
        pnlJam.add(Box.createVerticalStrut(8));
        fieldJam = mkInput("HH:MM");
        pnlJam.add(fieldJam);

        row2.add(pnlTgl);
        row2.add(pnlJam);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        form.add(row2);
        form.add(Box.createVerticalStrut(16));

        form.add(mkLabel("Durasi (jam)"));
        form.add(Box.createVerticalStrut(8));
        fieldDurasi = mkInput("Contoh: 2");
        form.add(fieldDurasi);
        form.add(Box.createVerticalStrut(24));

        NeoBrutalButton btnBuat = new NeoBrutalButton("Buat Reservasi", C_BLUE, Color.WHITE, F_BTN_PRIMARY, 2);
        btnBuat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnBuat.setAlignmentX(LEFT_ALIGNMENT);
        btnBuat.addActionListener(e -> prosesBuatReservasi());
        form.add(btnBuat);
        form.add(Box.createVerticalGlue());

        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                updateRingkasan();
            }

            public void removeUpdate(DocumentEvent e) {
                updateRingkasan();
            }

            public void changedUpdate(DocumentEvent e) {
                updateRingkasan();
            }
        };
        fieldTanggal.getDocument().addDocumentListener(dl);
        fieldJam.getDocument().addDocumentListener(dl);
        fieldDurasi.getDocument().addDocumentListener(dl);
        comboPenyewa.addActionListener(e -> updateRingkasan());
        comboLapangan.addActionListener(e -> updateRingkasan());

        shadow.add(form, BorderLayout.CENTER);
        return shadow;
    }

    private JPanel buildCardRingkasan() {
        JPanel shadow = createShadowCard(Color.WHITE, new Dimension(380, 420));
        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 16));
        header.setBackground(C_PEACH);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK));
        JLabel tit = new JLabel("Ringkasan Biaya");
        tit.setFont(F_SECTION);
        tit.setForeground(C_DARK);
        header.add(tit);
        card.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(16, 16, 16, 16));

        lblSumPenyewa = addSummaryRow(body, "Penyewa", "—");
        lblSumLapangan = addSummaryRow(body, "Lapangan", "—");
        lblSumTarif = addSummaryRow(body, "Tarif / jam", "—");
        lblSumTanggal = addSummaryRow(body, "Tanggal", "—", true);
        lblSumJam = addSummaryRow(body, "Jam", "—", true);
        lblSumDurasi = addSummaryRow(body, "Durasi", "—", false);

        body.add(Box.createVerticalGlue());

        JPanel totPanel = new JPanel(new BorderLayout());
        totPanel.setBackground(C_LIGHT_GREEN);
        totPanel.setBorder(new EmptyBorder(12, 16, 12, 16));
        totPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        JLabel lTot = new JLabel("TOTAL BIAYA");
        lTot.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
        lTot.setForeground(C_DARK);
        lblSumTotal = new JLabel("Rp 0");
        lblSumTotal.setFont(F_PAGE_TITLE);
        lblSumTotal.setForeground(C_DARK);
        totPanel.add(lTot, BorderLayout.NORTH);
        totPanel.add(lblSumTotal, BorderLayout.CENTER);

        body.add(totPanel);
        card.add(body, BorderLayout.CENTER);
        shadow.add(card, BorderLayout.CENTER);
        return shadow;
    }

    private JLabel addSummaryRow(JPanel parent, String label, String val) {
        return addSummaryRow(parent, label, val, false);
    }

    private JLabel addSummaryRow(JPanel parent, String label, String val, boolean boldVal) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        JLabel l = new JLabel(label);
        l.setFont(F_TD);
        l.setForeground(C_MUTED);
        JLabel v = new JLabel(val);
        v.setFont(boldVal ? F_TD_BOLD : F_TD);
        v.setForeground(C_DARK);
        row.add(l, BorderLayout.WEST);
        row.add(v, BorderLayout.EAST);
        parent.add(row);

        JPanel line = new JPanel();
        line.setBackground(C_STRIPE);
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        parent.add(Box.createVerticalStrut(8));
        parent.add(line);
        parent.add(Box.createVerticalStrut(8));
        return v;
    }

    private void updateRingkasan() {
        int idxP = comboPenyewa.getSelectedIndex();
        lblSumPenyewa.setText(idxP > 0 ? listPenyewaAktif.get(idxP - 1).getNamaLengkap() : "—");

        int idxL = comboLapangan.getSelectedIndex();
        double tarif = 0;
        if (idxL > 0) {
            Lapangan lap = listLapanganAktif.get(idxL - 1);
            lblSumLapangan.setText(lap.getNamaLapangan());
            tarif = lap.getTarifPerJam();
            lblSumTarif.setText(formatRupiah(tarif));
        } else {
            lblSumLapangan.setText("—");
            lblSumTarif.setText("—");
        }

        lblSumTanggal.setText(fieldTanggal.getText().isEmpty() ? "—" : fieldTanggal.getText());
        lblSumJam.setText(fieldJam.getText().isEmpty() ? "—" : fieldJam.getText());

        String durStr = fieldDurasi.getText().trim();
        int durasi = 0;
        try {
            durasi = Integer.parseInt(durStr);
        } catch (Exception ignored) {
        }
        lblSumDurasi.setText(durasi > 0 ? durasi + " jam" : "—");

        double total = tarif * durasi;
        lblSumTotal.setText(formatRupiah(total));
    }

    // =========================================================================
    // LAYOUT: STATUS RESERVASI
    // =========================================================================
    private JPanel buildStatusLayout() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);

        JPanel filterCard = createShadowCard(C_LAVENDER, new Dimension(1080, 80));
        JPanel filterInner = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 16));
        filterInner.setOpaque(false);
        JLabel lFilt = new JLabel("Filter");
        lFilt.setFont(F_SECTION);
        lFilt.setForeground(C_DARK);
        filterInner.add(lFilt);

        filterStatus = mkCombo();
        filterStatus.addItem("Semua Status");
        filterStatus.addItem(Reservasi.STATUS_PENDING);
        filterStatus.addItem(Reservasi.STATUS_LUNAS);
        filterStatus.addItem(Reservasi.STATUS_BATAL);
        filterStatus.setPreferredSize(new Dimension(180, 36));

        filterTanggal = mkInput("mm/dd/yyyy");
        filterTanggal.setPreferredSize(new Dimension(180, 36));

        filterLapangan = mkCombo();
        filterLapangan.addItem("Semua Lapangan");
        filterLapangan.setPreferredSize(new Dimension(220, 36));

        filterInner.add(filterStatus);
        filterInner.add(filterTanggal);
        filterInner.add(filterLapangan);

        JButton btnCari = new NeoBrutalButton("Filter", C_YELLOW, C_DARK, F_BTN_SMALL, 2);
        btnCari.setPreferredSize(new Dimension(80, 36));
        btnCari.addActionListener(e -> tampilkanDaftarStatus());
        filterInner.add(btnCari);

        filterCard.add(filterInner, BorderLayout.CENTER);

        // FIX: Wrap dengan fixed wrapper agar tidak stretch
        p.add(wrapInFixed(filterCard));
        p.add(Box.createVerticalStrut(24));

        JPanel tableCard = createShadowCard(Color.WHITE, new Dimension(1080, 500));
        JPanel tcInner = new JPanel(new BorderLayout());
        tcInner.setOpaque(false);
        tcInner.setBorder(new EmptyBorder(8, 8, 8, 8));

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(C_PEACH);
        bar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK),
                new EmptyBorder(6, 12, 6, 12)));
        JLabel daftarLbl = new JLabel("Daftar Reservasi");
        daftarLbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
        daftarLbl.setForeground(C_DARK);
        bar.add(daftarLbl, BorderLayout.WEST);
        tcInner.add(bar, BorderLayout.NORTH);

        modelTabelStatus = new DefaultTableModel(
                new String[] { "KODE", "PENYEWA", "LAPANGAN", "JADWAL", "TOTAL", "STATUS", "AKSI" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabelStatus = new JTable(modelTabelStatus);
        setupTableStyle(tabelStatus);

        tabelStatus.getColumnModel().getColumn(5).setCellRenderer(new RendererBadgeStatus());
        tabelStatus.getColumnModel().getColumn(6).setCellRenderer(new RendererAksiStatus());

        tabelStatus.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tabelStatus.rowAtPoint(e.getPoint());
                int col = tabelStatus.columnAtPoint(e.getPoint());
                if (row < 0 || col != 6)
                    return;

                String idRes = (String) modelTabelStatus.getValueAt(row, 0);
                String status = (String) modelTabelStatus.getValueAt(row, 5);

                if (!Reservasi.STATUS_PENDING.equals(status))
                    return;

                Rectangle cr = tabelStatus.getCellRect(row, col, false);
                int relX = e.getX() - cr.x;
                if (relX < cr.width / 2) {
                    konfirmasiLunas(idRes);
                } else {
                    konfirmasiBatal(idRes);
                }
            }
        });

        JScrollPane sc = new JScrollPane(tabelStatus);
        sc.setBorder(null);
        sc.getViewport().setBackground(Color.WHITE);
        tcInner.add(sc, BorderLayout.CENTER);
        tableCard.add(tcInner, BorderLayout.CENTER);

        // FIX: Wrap dengan fixed wrapper agar tidak stretch
        p.add(wrapInFixed(tableCard));
        return p;
    }

    // =========================================================================
    // Logika & Data Access
    // =========================================================================
    private void loadDataDropdown() {
        listPenyewaAktif = penyewaController.getDaftarPenyewa();
        comboPenyewa.addItem("Pilih penyewa...");
        for (Penyewa p : listPenyewaAktif) {
            comboPenyewa.addItem(p.getNamaLengkap() + " (" + p.getNoHp() + ")");
        }

        listLapanganAktif = lapanganController.getDaftarLapangan().stream()
                .filter(l -> Lapangan.STATUS_TERSEDIA.equals(l.getStatus())).toList();
        comboLapangan.addItem("Pilih lapangan tersedia...");
        for (Lapangan l : listLapanganAktif) {
            comboLapangan.addItem(l.getNamaLapangan() + " - " + formatRupiah(l.getTarifPerJam()) + "/jam");
        }
    }

    private void loadDataFilter() {
        filterLapangan.removeAllItems();
        filterLapangan.addItem("Semua Lapangan");
        for (Lapangan l : lapanganController.getDaftarLapangan()) {
            filterLapangan.addItem(l.getNamaLapangan());
        }
    }

    private void tampilkanDaftarStatus() {
        modelTabelStatus.setRowCount(0);

        String statF = filterStatus.getSelectedIndex() > 0 ? (String) filterStatus.getSelectedItem() : null;
        String lapF = filterLapangan.getSelectedIndex() > 0 ? (String) filterLapangan.getSelectedItem() : null;

        LocalDate tglF = null;
        try {
            if (!filterTanggal.getText().trim().isEmpty() && !filterTanggal.getText().contains("m")) {
                tglF = LocalDate.parse(filterTanggal.getText().trim());
            }
        } catch (Exception ignored) {
        }

        String idLapF = null;
        if (lapF != null) {
            for (Lapangan l : lapanganController.getDaftarLapangan()) {
                if (l.getNamaLapangan().equals(lapF)) {
                    idLapF = l.getIdLapangan();
                    break;
                }
            }
        }

        List<Reservasi> res = reservasiController.getReservasiByFilter(statF, tglF, idLapF);
        for (Reservasi r : res) {
            String jadwal = r.getTanggal() + "  " + r.getJamMulai() + " (" + r.getDurasi() + "j)";
            modelTabelStatus.addRow(new Object[] {
                    r.getIdReservasi(), r.getPenyewa().getNamaLengkap(), r.getLapangan().getNamaLapangan(),
                    jadwal, formatRupiah(r.getTotalBiaya()), r.getStatusPembayaran(), ""
            });
        }
    }

    private void prosesBuatReservasi() {
        sembunyikanAlert();
        int idxP = comboPenyewa.getSelectedIndex();
        int idxL = comboLapangan.getSelectedIndex();

        if (idxP <= 0 || idxL <= 0) {
            tampilkanAlertError("Error! Pilih penyewa dan lapangan.");
            return;
        }

        LocalDate tgl;
        LocalTime jam;
        int dur;
        try {
            tgl = LocalDate.parse(fieldTanggal.getText().trim());
            jam = LocalTime.parse(fieldJam.getText().trim());
            dur = Integer.parseInt(fieldDurasi.getText().trim());
        } catch (Exception e) {
            tampilkanAlertError("Error! Format tanggal (YYYY-MM-DD), jam (HH:MM), atau durasi salah.");
            return;
        }

        Penyewa p = listPenyewaAktif.get(idxP - 1);
        Lapangan l = listLapanganAktif.get(idxL - 1);

        Reservasi res = new Reservasi(null, p, l, tgl, jam, dur, Reservasi.hitungTotalBiaya(l.getTarifPerJam(), dur),
                Reservasi.STATUS_PENDING);
        boolean ok = reservasiController.buatReservasi(res);

        if (ok) {
            tampilkanAlertSukses("Sukses! Data reservasi berhasil disimpan.");
            comboPenyewa.setSelectedIndex(0);
            comboLapangan.setSelectedIndex(0);
            fieldTanggal.setText("");
            fieldJam.setText("");
            fieldDurasi.setText("");
            updateRingkasan();
        } else {
            tampilkanAlertError("Error! Jadwal bentrok atau data tidak valid.");
        }
    }

    private void konfirmasiLunas(String id) {
        if (reservasiController.konfirmasiPembayaran(id)) {
            tampilkanAlertSukses("Reservasi " + id + " berhasil dilunasi.");
            tampilkanDaftarStatus();
        } else {
            tampilkanAlertError("Gagal memproses pelunasan.");
        }
    }

    private void konfirmasiBatal(String id) {
        int c = JOptionPane.showConfirmDialog(this, "Batalkan reservasi " + id + "?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            if (reservasiController.batalkanReservasi(id)) {
                tampilkanAlertSukses("Reservasi " + id + " dibatalkan.");
                tampilkanDaftarStatus();
            } else {
                tampilkanAlertError("Gagal membatalkan reservasi.");
            }
        }
    }

    // =========================================================================
    // UI Helpers (Component Factory)
    // =========================================================================

    // FIX: Fungsi bantuan memastikan component tidak ditarik oleh parent layout
    private JPanel wrapInFixed(JPanel inner) {
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapper.setOpaque(false);
        wrapper.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.add(inner);
        return wrapper;
    }

    private JLabel mkLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(F_LABEL);
        l.setForeground(C_DARK);
        return l;
    }

    private JTextField mkInput(String tip) {
        JTextField f = new JTextField();
        f.setFont(F_INPUT);
        f.setForeground(C_DARK);
        f.setBackground(Color.WHITE);
        f.setToolTipText(tip);
        f.setBorder(BorderFactory.createCompoundBorder(new LineBorder(C_DARK, BORDER_W, false),
                new EmptyBorder(4, 10, 4, 10)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return f;
    }

    private JComboBox<String> mkCombo() {
        JComboBox<String> c = new JComboBox<>();
        c.setFont(F_INPUT);
        c.setBackground(Color.WHITE);
        c.setForeground(C_DARK);
        c.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(C_DARK, BORDER_W),
                new EmptyBorder(4, 10, 4, 10)));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return c;
    }

    private JPanel createShadowCard(Color bgColor, Dimension dim) {
        JPanel shadow = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth() - SHADOW_OFFSET, h = getHeight() - SHADOW_OFFSET;
                g2.setColor(C_DARK);
                g2.fillRoundRect(SHADOW_OFFSET, SHADOW_OFFSET, w, h, 12, 12);
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, w, h, 12, 12);
                g2.setColor(C_DARK);
                g2.setStroke(new BasicStroke(BORDER_W));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
                g2.dispose();
            }
        };
        shadow.setOpaque(false);
        shadow.setPreferredSize(dim);
        shadow.setMinimumSize(dim);
        shadow.setMaximumSize(dim);
        return shadow;
    }

    private String formatRupiah(double val) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).format(val).replace(",00", "");
    }

    private void tampilkanAlertSukses(String msg) {
        panelAlert.setBackground(C_LIGHT_GREEN);
        lblAlertIcon.setText("✓");
        lblAlertIcon.setForeground(new Color(0x06, 0x5F, 0x46));
        lblAlertText.setText(msg);
        panelAlert.setVisible(true);
        scheduleHide(4000);
    }

    private void tampilkanAlertError(String msg) {
        panelAlert.setBackground(C_LIGHT_PINK);
        lblAlertIcon.setText("!");
        lblAlertIcon.setForeground(C_PINK);
        lblAlertText.setText(msg);
        panelAlert.setVisible(true);
    }

    private void sembunyikanAlert() {
        panelAlert.setVisible(false);
        if (alertTimer != null)
            alertTimer.stop();
    }

    private void scheduleHide(int ms) {
        if (alertTimer != null)
            alertTimer.stop();
        alertTimer = new Timer(ms, e -> panelAlert.setVisible(false));
        alertTimer.setRepeats(false);
        alertTimer.start();
    }

    private void setupTableStyle(JTable table) {
        table.setFont(F_TD);
        table.setRowHeight(48);
        table.setShowGrid(false);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(C_LAVENDER);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        JTableHeader th = table.getTableHeader();
        th.setBackground(C_GRAY);
        th.setForeground(C_DARK);
        th.setFont(F_TH);
        th.setPreferredSize(new Dimension(0, 42));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK));
        th.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) th.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);

        DefaultTableCellRenderer stdRender = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, BORDER_W, BORDER_W, C_DARK),
                        new EmptyBorder(0, 10, 0, 10)));
                setBackground(r % 2 == 0 ? Color.WHITE : C_STRIPE);
                setForeground(C_DARK);
                setVerticalAlignment(SwingConstants.CENTER);
                if (c == 0)
                    setFont(F_TD_BOLD);
                else
                    setFont(F_TD);
                return this;
            }
        };
        for (int i = 0; i < 5; i++)
            table.getColumnModel().getColumn(i).setCellRenderer(stdRender);
    }

    private class RendererBadgeStatus extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            String status = v != null ? v.toString() : "";
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
            wrapper.setBackground(r % 2 == 0 ? Color.WHITE : C_STRIPE);
            wrapper.setBorder(BorderFactory.createMatteBorder(0, 0, BORDER_W, BORDER_W, C_DARK));

            JLabel badge = new JLabel(status, SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    Color bg = status.equals(Reservasi.STATUS_LUNAS) ? C_GREEN
                            : (status.equals(Reservasi.STATUS_PENDING) ? C_YELLOW : C_PINK);
                    g2.setColor(C_DARK);
                    g2.fillRoundRect(1, 1, getWidth() - 1, getHeight() - 1, 28, 28);
                    g2.setColor(bg);
                    g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 28, 28);
                    g2.setColor(C_DARK);
                    g2.setStroke(new BasicStroke(BORDER_W));
                    g2.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 3, 28, 28);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            badge.setFont(F_BADGE);
            badge.setForeground(C_DARK);
            badge.setOpaque(false);
            badge.setPreferredSize(new Dimension(80, 28));
            wrapper.add(badge);
            return wrapper;
        }
    }

    private class RendererAksiStatus extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
            wrapper.setBackground(r % 2 == 0 ? Color.WHITE : C_STRIPE);
            wrapper.setBorder(BorderFactory.createMatteBorder(0, 0, BORDER_W, BORDER_W, C_DARK));

            String status = (String) t.getModel().getValueAt(r, 5);
            if (Reservasi.STATUS_PENDING.equals(status)) {
                wrapper.add(mkIconBtn("sukses", C_YELLOW, C_DARK));
                wrapper.add(mkIconBtn("delete", C_PINK, Color.WHITE));
            }
            return wrapper;
        }
    }

    private JPanel mkIconBtn(String iconName, Color bg, Color fg) {
        JPanel b = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_DARK);
                g2.fillRoundRect(1, 1, getWidth() - 1, getHeight() - 1, 4, 4);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 4, 4);
                g2.setColor(C_DARK);
                g2.setStroke(new BasicStroke(BORDER_W));
                g2.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 3, 4, 4);
                g2.dispose();
            }
        };
        b.setPreferredSize(new Dimension(28, 28));
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        ImageIcon ic = loadImageIcon(iconName, 12, 12);
        JLabel lbl;
        if (ic != null) {
            lbl = new JLabel(ic);
        } else {
            lbl = new JLabel(iconName.equals("check") ? "✓" : "✗");
            lbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
            lbl.setForeground(fg);
        }
        b.add(lbl);
        return b;
    }

    private static class NeoBrutalButton extends JButton {
        private final Color bgColor;
        private final Color fgColor;
        private final int sh;
        private boolean hovered = false;

        NeoBrutalButton(String text, Color bg, Color fg, Font font, int shadow) {
            super(text);
            this.bgColor = bg;
            this.fgColor = fg;
            this.sh = shadow;
            setFont(font);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - sh, h = getHeight() - sh;
            if (!hovered) {
                g2.setColor(C_DARK);
                g2.fillRoundRect(sh, sh, w, h, 10, 10);
            }
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, w, h, 10, 10);
            g2.setColor(C_DARK);
            g2.setStroke(new BasicStroke(BORDER_W));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
            FontMetrics fm = g2.getFontMetrics(getFont());
            g2.setColor(fgColor);
            g2.setFont(getFont());
            g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            d.width += sh + 10;
            d.height += sh + 4;
            return d;
        }
    }
}