package id.ac.itb.stei.simfasor.boundary;

import id.ac.itb.stei.simfasor.controller.LapanganController;
import id.ac.itb.stei.simfasor.model.Lapangan;
import id.ac.itb.stei.simfasor.util.ScreenManager;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import com.kitfox.svg.app.beans.SVGIcon;

public class HalamanKelolaLapangan extends JFrame {

    // =========================================================================
    // DESIGN TOKENS
    // =========================================================================
    private static final Color C_BG          = new Color(0xFD, 0xFB, 0xF7);
    private static final Color C_DARK        = new Color(0x2B, 0x2D, 0x42);
    private static final Color C_BLUE        = new Color(0x43, 0x61, 0xEE);
    private static final Color C_PINK        = new Color(0xF7, 0x25, 0x85);
    private static final Color C_GREEN       = new Color(0x06, 0xD6, 0xA0);
    private static final Color C_YELLOW      = new Color(0xFE, 0xE4, 0x40);
    private static final Color C_LAVENDER    = new Color(0xE0, 0xE7, 0xFF);
    private static final Color C_PEACH       = new Color(0xFF, 0xF1, 0xE6);
    private static final Color C_GRAY        = new Color(0xF8, 0xF9, 0xFA);
    private static final Color C_STRIPE      = new Color(0xF3, 0xF4, 0xF6);
    private static final Color C_LIGHT_GREEN = new Color(0xD1, 0xFA, 0xE5);
    private static final Color C_LIGHT_PINK  = new Color(0xFF, 0xE4, 0xE6);
    private static final Color C_MUTED       = new Color(0x6B, 0x72, 0x80);

    private static final String FONT_FAMILY  = "Segoe UI";
    private static final Font F_LOGO_BIG    = new Font(FONT_FAMILY, Font.BOLD,  30);
    private static final Font F_LOGO_DOT    = new Font(FONT_FAMILY, Font.BOLD,  36);
    private static final Font F_LOGO_SUB    = new Font(FONT_FAMILY, Font.PLAIN, 12);
    private static final Font F_NAV         = new Font(FONT_FAMILY, Font.BOLD,  13);
    private static final Font F_PAGE_TITLE  = new Font(FONT_FAMILY, Font.BOLD,  28);
    private static final Font F_PAGE_SUB    = new Font(FONT_FAMILY, Font.PLAIN, 13);
    private static final Font F_SECTION     = new Font(FONT_FAMILY, Font.BOLD,  16);
    private static final Font F_LABEL       = new Font(FONT_FAMILY, Font.BOLD,  12);
    private static final Font F_INPUT       = new Font(FONT_FAMILY, Font.PLAIN, 13);
    private static final Font F_BTN_PRIMARY = new Font(FONT_FAMILY, Font.BOLD,  14);
    private static final Font F_BTN_SMALL   = new Font(FONT_FAMILY, Font.BOLD,  12);
    private static final Font F_TH          = new Font(FONT_FAMILY, Font.BOLD,  10);
    private static final Font F_TD          = new Font(FONT_FAMILY, Font.PLAIN, 12);
    private static final Font F_TD_BOLD     = new Font(FONT_FAMILY, Font.BOLD,  12);
    private static final Font F_BADGE       = new Font(FONT_FAMILY, Font.BOLD,  11);
    private static final Font F_ALERT       = new Font(FONT_FAMILY, Font.BOLD,  12);
    private static final Font F_USER_NAME   = new Font(FONT_FAMILY, Font.BOLD,  13);
    private static final Font F_USER_ROLE   = new Font(FONT_FAMILY, Font.PLAIN, 11);
    private static final Font F_VALID       = new Font(FONT_FAMILY, Font.BOLD,  10);

    private static final int SIDEBAR_W     = 254;
    private static final int SIDEBAR_LOGO_H  = 108;
    private static final int HEADER_H      = 74;
    private static final int BORDER_W      = 2;
    private static final int SIDEBAR_INNER_W = SIDEBAR_W - BORDER_W;
    private static final int SHADOW_OFFSET = 4;

    // =========================================================================
    // State
    // =========================================================================
    private final LapanganController lapanganController;
    private String idSedangDiedit = null;

    // =========================================================================
    // Komponen
    // =========================================================================
    private JTextField        fieldNama;
    private JTextField        fieldTarif;
    private JComboBox<String> comboStatus;
    private JLabel            lblValidasiTarif;
    private NeoBrutalButton   btnSimpan;
    private NeoBrutalButton   btnBatalEdit;
    private DefaultTableModel modelTabel;
    private JTable            tabelLapangan;
    private JPanel            panelAlert;
    private JLabel            lblAlertIcon;
    private JLabel            lblAlertText;
    private Timer             alertTimer;
    
    // Helper: load icon
    private JLabel loadIconLabel(String name, int w, int h) {
        try {
            String res = "/images/icons/" + name + ".svg";
            java.net.URL url = getClass().getResource(res);

            if (url != null) {
                SVGIcon icon = new SVGIcon();
                icon.setSvgURI(url.toURI());
                icon.setPreferredSize(new Dimension(w, h));
                JLabel label = new JLabel(icon);
                label.setPreferredSize(new Dimension(w + 4, h + 4));
                return label;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        JLabel fallback = new JLabel("[" + name + "]");
        fallback.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        fallback.setForeground(C_DARK);
        fallback.setPreferredSize(new Dimension(w + 4, h + 4));
        return fallback;
    }

    private ImageIcon loadImageIcon(String name, int w, int h) {
        try {
            String res = "/images/icons/" + name + ".svg";
            java.net.URL url = getClass().getResource(res);
            if (url != null) {
                SVGIcon icon = new SVGIcon();
                icon.setSvgURI(url.toURI());
                icon.setPreferredSize(new Dimension(w, h));
                return icon;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // =========================================================================
    // Konstruktor
    // =========================================================================
    public HalamanKelolaLapangan(LapanganController lapanganController) {
        this.lapanganController = lapanganController;
        initFrame();
        buildUI();
        tampilkanDaftar();
    }

    private void initFrame() {
        setTitle("SIMFASOR — Kelola Lapangan");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Diperbarui: Ukuran Frame Website 1440px x 900px
        setSize(1440, 900);
        setMinimumSize(new Dimension(1100, 720));
        setLocationRelativeTo(null);
        getContentPane().setBackground(C_BG);
        getContentPane().setLayout(new BorderLayout());
    }

    // =========================================================================
    // Build UI
    // =========================================================================
    private void buildUI() {
        getContentPane().add(buildSidebar(), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(C_BG);
        right.add(buildHeader(),      BorderLayout.NORTH);
        right.add(buildMainScroll(),  BorderLayout.CENTER);
        getContentPane().add(right, BorderLayout.CENTER);
    }

    // ─── Sidebar ──────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sb = new JPanel(new BorderLayout());
        sb.setPreferredSize(new Dimension(SIDEBAR_W, 0));
        sb.setBackground(Color.WHITE);
        sb.setBorder(BorderFactory.createMatteBorder(0, 0, 0, BORDER_W, C_DARK));
        sb.add(buildSidebarLogo(), BorderLayout.NORTH);
        sb.add(buildSidebarNav(),  BorderLayout.CENTER);
        sb.add(buildSidebarUser(), BorderLayout.SOUTH);
        return sb;
    }

    private JPanel buildSidebarLogo() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK),
                new EmptyBorder(17, 24, 33, 24)));
        p.setPreferredSize(new Dimension(SIDEBAR_INNER_W, SIDEBAR_LOGO_H));
        p.setMinimumSize(new Dimension(SIDEBAR_INNER_W, SIDEBAR_LOGO_H));
        p.setMaximumSize(new Dimension(SIDEBAR_INNER_W, SIDEBAR_LOGO_H));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblSim = new JLabel("SIMFASOR");
        lblSim.setFont(F_LOGO_BIG);
        lblSim.setForeground(C_BLUE);
        JLabel lblDot = new JLabel(" .");
        lblDot.setFont(F_LOGO_DOT);
        lblDot.setForeground(C_PINK);
        row.add(lblSim); row.add(lblDot);

        JLabel sub = new JLabel("<html>Sistem Manajemen Fasilitas<br>Olahraga &amp; Reservasi</html>");
        sub.setFont(F_LOGO_SUB);
        sub.setForeground(C_DARK);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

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

        Object[][] items = {
            {"Lapangan",        true},
            {"Penyewa",         false},
            {"Buat Reservasi",  false},
            {"Status Reservasi",false},
            {"Riwayat",         false},
            {"Laporan",         false}
        };
        for (Object[] it : items) {
            nav.add(buildNavBtn((String) it[0], (boolean) it[1]));
            nav.add(Box.createVerticalStrut(14));
        }
        nav.add(Box.createVerticalGlue());
        return nav;
    }

    private JPanel buildNavBtn(String label, boolean active) {
        // Color bg    = active ? C_BLUE : Color.WHITE;
        Color fg    = active ? Color.WHITE : C_DARK;
        
        // Diperbarui: Parameter khusus tombol Aside aktif (lapangan) vs non-aktif
        int btnW = active ? 215 : 222;
        int btnH = active ? 44 : 48;
        int radius = active ? 8 : 12;
        int shad  = active ? 3 : 0;

        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, (btnH - 20) / 2)) {
            @Override protected void paintComponent(Graphics g) {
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
        Dimension btnDim = new Dimension(btnW, btnH);
        p.setPreferredSize(btnDim);
        p.setMinimumSize(btnDim);
        p.setMaximumSize(btnDim);
        p.setOpaque(true);
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        JLabel lbl = new JLabel(label);
        lbl.setFont(F_NAV);
        lbl.setForeground(fg);
        String key = label.toLowerCase().replace(' ', '-');
        String iconName = key + (active ? "Light" : "");
        if (iconName != null) {
            JLabel ico = loadIconLabel(iconName, 18, 18);
            ico.setBorder(new EmptyBorder(0, 4, 0, 8));
            p.add(ico);
        }
        p.add(lbl);

        if (!active) {
            p.addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { p.setBackground(C_GRAY); }
                @Override public void mouseExited(MouseEvent e)  { p.setBackground(Color.WHITE); }
                @Override public void mouseClicked(MouseEvent e) {
                    id.ac.itb.stei.simfasor.util.ScreenManager.show(key);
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
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_DARK); g2.fillOval(2, 2, 36, 36);
                g2.setColor(C_YELLOW); g2.fillOval(0, 0, 36, 36);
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
        info.setBackground(Color.WHITE);
        JLabel n = new JLabel("Mafuyu");
        n.setFont(F_USER_NAME); n.setForeground(C_DARK);
        JLabel r = new JLabel("Admin");
        r.setFont(F_USER_ROLE); r.setForeground(C_MUTED);
        info.add(n); info.add(r);

        p.add(pnl); p.add(info);
        return p;
    }

    // ─── Header ───────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(C_BG);
        h.setPreferredSize(new Dimension(0, HEADER_H));
        h.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK),
                new EmptyBorder(16, 24, 18, 32))); 

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setBackground(C_BG);
        right.add(buildBellButton());
        h.add(new JLabel(), BorderLayout.WEST);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    private JPanel buildBellButton() {
        JPanel p = new JPanel(null);
        p.setPreferredSize(new Dimension(44, 40));
        p.setOpaque(false);

        JPanel btn = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_DARK); g2.fillOval(2, 2, 35, 35);
                g2.setColor(Color.WHITE); g2.fillOval(0, 0, 35, 35);
                g2.setColor(C_DARK);
                g2.setStroke(new BasicStroke(BORDER_W));
                g2.drawOval(0, 0, 34, 34);
                g2.dispose();
            }
        };
        btn.setOpaque(false); btn.setBounds(0, 0, 37, 37);
        JLabel bell = loadIconLabel("notifikasi", 16, 16);
        btn.add(bell);

        boolean hasNotification = false;

        JPanel dot = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(C_DARK);
                g2.fillOval(0, 0, 11, 11);

                g2.setColor(C_PINK);
                g2.fillOval(1, 1, 9, 9);

                g2.dispose();
            }
        };

        dot.setOpaque(false);
        dot.setBounds(26, 0, 11, 11);

        p.add(btn);

        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                ScreenManager.show("notifikasi");
            }
        });

        if (hasNotification) {
            p.add(dot);
        }
        return p;
    }

    // ─── Konten Utama ─────────────────────────────────────────────────────────
    private JScrollPane buildMainScroll() {
        JPanel konten = new JPanel();
        konten.setLayout(new BoxLayout(konten, BoxLayout.Y_AXIS));
        konten.setBackground(C_BG);
        konten.setBorder(new EmptyBorder(36, 36, 36, 36));

        konten.add(buildHeading());
        konten.add(Box.createVerticalStrut(20));
        panelAlert = buildAlertBanner();
        konten.add(panelAlert);
        konten.add(Box.createVerticalStrut(28));
        konten.add(buildTwoColumn());

        JScrollPane sc = new JScrollPane(konten);
        sc.setBorder(null);
        sc.getViewport().setBackground(C_BG);
        sc.getVerticalScrollBar().setUnitIncrement(14);
        return sc;
    }

    private JPanel buildHeading() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(C_BG);
        p.setAlignmentX(LEFT_ALIGNMENT);

        JLabel t = new JLabel("Kelola Lapangan");
        t.setFont(F_PAGE_TITLE); t.setForeground(C_DARK); t.setAlignmentX(LEFT_ALIGNMENT);
        JLabel s = new JLabel("Manajemen data lapangan olahraga.");
        s.setFont(F_PAGE_SUB); s.setForeground(C_MUTED); s.setAlignmentX(LEFT_ALIGNMENT);
        p.add(t); p.add(Box.createVerticalStrut(3)); p.add(s);
        return p;
    }

    private JPanel buildAlertBanner() {
        JPanel outer = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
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
        outer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        outer.setAlignmentX(LEFT_ALIGNMENT);
        outer.setBorder(new EmptyBorder(0, 0, SHADOW_OFFSET, SHADOW_OFFSET));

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

    // ─── Dua Kolom (Dengan posisi absoulte/margin offset terupdate) ───────────
    private JPanel buildTwoColumn() {
        JPanel p = new JPanel();
        // Menggunakan BoxLayout agar layout tidak terpotong (clip) atau ter-wrap ke bawah
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        p.setBackground(C_BG);
        p.setAlignmentX(LEFT_ALIGNMENT);

        // BorderLayout.NORTH memaksa elemen anak rata atas (top-aligned)
        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setOpaque(false);
        formWrapper.add(buildFormCard(), BorderLayout.NORTH);

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setOpaque(false);
        tableWrapper.add(buildTableCard(), BorderLayout.NORTH);

        p.add(formWrapper);
        p.add(Box.createHorizontalStrut(24)); // Jarak gap statis antar card: 24px
        p.add(tableWrapper);

        return p;
    }

    // ─── Form Card ────────────────────────────────────────────────────────────
    private JPanel buildFormCard() {
        JPanel shadow = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth() - SHADOW_OFFSET, h = getHeight() - SHADOW_OFFSET;
                g2.setColor(C_DARK); g2.fillRoundRect(SHADOW_OFFSET, SHADOW_OFFSET, w, h, 16, 16);
                g2.setColor(C_LAVENDER); g2.fillRoundRect(0, 0, w, h, 16, 16);
                g2.setColor(C_DARK); g2.setStroke(new BasicStroke(BORDER_W));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
                g2.dispose();
            }
        };
        shadow.setOpaque(false);
        
        // Diperbarui: Tinggi diubah menjadi 340px agar tidak menyisakan ruang kosong di bawah
        Dimension fixedDim = new Dimension(320, 340);
        shadow.setPreferredSize(fixedDim);
        shadow.setMinimumSize(fixedDim);
        shadow.setMaximumSize(fixedDim);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel hr = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        hr.setOpaque(false); hr.setAlignmentX(LEFT_ALIGNMENT);
        JLabel ico = loadIconLabel("edit", 16, 16);
        JLabel tit = new JLabel("Tambah/Ubah"); tit.setFont(F_SECTION); tit.setForeground(C_DARK);
        hr.add(ico); hr.add(tit);
        form.add(hr); form.add(Box.createVerticalStrut(12));

        form.add(mkLabel("Nama Lapangan")); form.add(Box.createVerticalStrut(8));
        fieldNama = mkInput("Nama lapangan..."); form.add(fieldNama);
        form.add(Box.createVerticalStrut(14));

        form.add(mkLabel("Tarif / Jam (Rp)")); form.add(Box.createVerticalStrut(8));
        fieldTarif = mkInput("0"); form.add(fieldTarif);
        lblValidasiTarif = new JLabel("* Validasi: Tarif > 0");
        lblValidasiTarif.setFont(F_VALID); lblValidasiTarif.setForeground(C_PINK);
        lblValidasiTarif.setAlignmentX(LEFT_ALIGNMENT); lblValidasiTarif.setVisible(false);
        form.add(lblValidasiTarif); form.add(Box.createVerticalStrut(14));

        form.add(mkLabel("Status")); form.add(Box.createVerticalStrut(8));
        comboStatus = new JComboBox<>(new String[]{
                Lapangan.STATUS_TERSEDIA, Lapangan.STATUS_PERBAIKAN, Lapangan.STATUS_TIDAK_TERSEDIA});
        comboStatus.setFont(F_INPUT); comboStatus.setBackground(Color.WHITE); comboStatus.setForeground(C_DARK);
        comboStatus.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_DARK, BORDER_W),
            new EmptyBorder(4, 10, 4, 10)));
        comboStatus.setPreferredSize(new Dimension(0, 44));
        comboStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        comboStatus.setAlignmentX(LEFT_ALIGNMENT);
        form.add(comboStatus); form.add(Box.createVerticalStrut(20));

        // Diperbarui: Teks sesuai dengan screenshot kanan
        btnSimpan = new NeoBrutalButton("Simpan Lapangan", C_BLUE, Color.WHITE, F_BTN_PRIMARY, 2);
        btnSimpan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnSimpan.setAlignmentX(LEFT_ALIGNMENT);
        btnSimpan.addActionListener(e -> { if (idSedangDiedit != null) submitUbahData(idSedangDiedit); else submitDataBaru(); });
        form.add(btnSimpan); form.add(Box.createVerticalStrut(8));

        btnBatalEdit = new NeoBrutalButton("Batal Edit", Color.WHITE, C_DARK, F_BTN_SMALL, 2);
        btnBatalEdit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btnBatalEdit.setAlignmentX(LEFT_ALIGNMENT);
        btnBatalEdit.addActionListener(e -> tampilkanFormTambah());
        btnBatalEdit.setVisible(false);
        form.add(btnBatalEdit);

        shadow.add(form, BorderLayout.CENTER);
        return shadow;
    }

    // ─── Table Card ───────────────────────────────────────────────────────────
    private JPanel buildTableCard() {
        JPanel shadow = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth() - SHADOW_OFFSET, h = getHeight() - SHADOW_OFFSET;
                
                g2.setColor(C_DARK); g2.fillRoundRect(SHADOW_OFFSET, SHADOW_OFFSET, w, h, 8, 8);
                g2.setColor(Color.WHITE); g2.fillRoundRect(0, 0, w, h, 8, 8);
                g2.setColor(C_DARK); g2.setStroke(new BasicStroke(BORDER_W));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
                g2.dispose();
            }
        };
        shadow.setOpaque(false);
        
        Dimension tableDim = new Dimension(760, 340);
        shadow.setPreferredSize(tableDim);
        shadow.setMinimumSize(tableDim);
        shadow.setMaximumSize(tableDim);

        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(8, 8, 8, 8));

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(C_PEACH);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK),
                new EmptyBorder(6, 12, 6, 12)));
        JLabel daftarLbl = new JLabel("Daftar Lapangan");
        daftarLbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 14)); daftarLbl.setForeground(C_DARK);
        
        NeoBrutalButton btnBaru = new NeoBrutalButton("Baru", C_YELLOW, C_DARK, F_BTN_SMALL, 2);
        btnBaru.setPreferredSize(new Dimension(68, 28));
        btnBaru.addActionListener(e -> tampilkanFormTambah());
        bar.add(daftarLbl, BorderLayout.WEST);
        bar.add(btnBaru,   BorderLayout.EAST);

        modelTabel = new DefaultTableModel(
                new String[]{"NO", "NAMA LAPANGAN", "TARIF/JAM", "STATUS", "AKSI"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tabelLapangan = new JTable(modelTabel);
        tabelLapangan.setFont(F_TD);
        tabelLapangan.setRowHeight(48); 
        tabelLapangan.setShowGrid(false);
        tabelLapangan.setBackground(Color.WHITE);
        tabelLapangan.setSelectionBackground(C_LAVENDER);
        tabelLapangan.setIntercellSpacing(new Dimension(0, 0));
        tabelLapangan.setFillsViewportHeight(true);

        JTableHeader th = tabelLapangan.getTableHeader();
        th.setBackground(C_GRAY); th.setForeground(C_DARK); th.setFont(F_TH);
        th.setPreferredSize(new Dimension(0, 42));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK));
        th.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) th.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);

        tabelLapangan.getColumnModel().getColumn(0).setCellRenderer(mkCellRenderer(true));
        tabelLapangan.getColumnModel().getColumn(1).setCellRenderer(mkCellRenderer(false));
        tabelLapangan.getColumnModel().getColumn(2).setCellRenderer(new RendererTarif());
        tabelLapangan.getColumnModel().getColumn(3).setCellRenderer(new RendererStatus());
        tabelLapangan.getColumnModel().getColumn(4).setCellRenderer(new RendererAksi());

        tabelLapangan.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabelLapangan.getColumnModel().getColumn(0).setMaxWidth(60);
        tabelLapangan.getColumnModel().getColumn(1).setPreferredWidth(230);
        tabelLapangan.getColumnModel().getColumn(2).setPreferredWidth(150);
        tabelLapangan.getColumnModel().getColumn(3).setPreferredWidth(140);
        tabelLapangan.getColumnModel().getColumn(4).setPreferredWidth(100);

        tabelLapangan.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int baris = tabelLapangan.rowAtPoint(e.getPoint());
                int kolom = tabelLapangan.columnAtPoint(e.getPoint());
                if (baris < 0 || kolom != 4) return;
                List<Lapangan> daftar = lapanganController.getDaftarLapangan();
                if (baris >= daftar.size()) return;
                Lapangan l = daftar.get(baris);
                Rectangle cr = tabelLapangan.getCellRect(baris, kolom, false);
                int relX = e.getX() - cr.x;
                int editStart = 6;
                int editEnd   = 34;

                int deleteStart = 40;
                int deleteEnd   = 68;

                if (relX >= editStart && relX <= editEnd) {
                    isiFormUntukEdit(l);
                } else if (relX >= deleteStart && relX <= deleteEnd) {
                    konfirmasiHapus(l.getIdLapangan());
                }
            }
        });

        JScrollPane sc = new JScrollPane(tabelLapangan);
        sc.setBorder(null); 
        sc.getViewport().setBackground(Color.WHITE);

        card.add(bar, BorderLayout.NORTH);
        card.add(sc,  BorderLayout.CENTER);
        shadow.add(card, BorderLayout.CENTER);
        return shadow;
    }

    // ─── Cell Renderers ────────────────────────────────────────────────────────
    private TableCellRenderer mkCellRenderer(boolean bold) {
        return new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, BORDER_W, BORDER_W, C_DARK),
                    new EmptyBorder(0, 10, 0, 10)));
                setBackground(r % 2 == 0 ? Color.WHITE : C_STRIPE);
                setForeground(C_DARK);
                setFont(bold ? F_TD_BOLD : F_TD);
                setVerticalAlignment(SwingConstants.CENTER);
                setOpaque(true);
                return this;
            }
        };
    }

    private class RendererTarif extends DefaultTableCellRenderer {
        private final NumberFormat fmt = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            if (v instanceof Double d) v = fmt.format(d).replace(",00", "");
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, BORDER_W, BORDER_W, C_DARK),
                    new EmptyBorder(0, 10, 0, 10)));
                setBackground(r % 2 == 0 ? Color.WHITE : C_STRIPE);
                setForeground(C_DARK); setFont(F_TD);
                setVerticalAlignment(SwingConstants.CENTER);
                setOpaque(true);
            return this;
        }
    }

    private class RendererStatus extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            String status = v != null ? v.toString() : "";
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
            wrapper.setBackground(r % 2 == 0 ? Color.WHITE : C_STRIPE);
            wrapper.setBorder(BorderFactory.createMatteBorder(0, 0, BORDER_W, BORDER_W, C_DARK));

            int badgeW = status.equals(Lapangan.STATUS_TERSEDIA)       ? 76
           : status.equals(Lapangan.STATUS_PERBAIKAN)      ? 86
           : status.equals(Lapangan.STATUS_TIDAK_TERSEDIA) ? 114 
           : 76;

            JLabel badge = new JLabel(status, SwingConstants.CENTER) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    Color bg = switch (status) {
                        case Lapangan.STATUS_TERSEDIA  -> C_GREEN;
                        case Lapangan.STATUS_PERBAIKAN -> C_YELLOW;
                        default                         -> C_MUTED;
                    };

                    int arc = 28;
                    g2.setColor(C_DARK);
                    g2.fillRoundRect(1, 1, getWidth() - 1, getHeight() - 1, arc, arc);
                    g2.setColor(bg);
                    g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, arc, arc);
                    g2.setColor(C_DARK);
                    g2.setStroke(new BasicStroke(BORDER_W));
                    g2.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 3, arc, arc);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };

            badge.setFont(F_BADGE);
            badge.setForeground(status.equals(Lapangan.STATUS_TIDAK_TERSEDIA) ? Color.WHITE : C_DARK);
            badge.setOpaque(false);
            
            Dimension bDim = new Dimension(badgeW, 28);
            badge.setPreferredSize(bDim);
            badge.setMinimumSize(bDim);
            badge.setMaximumSize(bDim);
            
            wrapper.add(badge);
            return wrapper;
        }
    }

    private class RendererAksi extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
            wrapper.setBackground(r % 2 == 0 ? Color.WHITE : C_STRIPE);
            wrapper.setBorder(BorderFactory.createMatteBorder(0, 0, BORDER_W, BORDER_W, C_DARK));
            wrapper.add(mkIconBtnSvg("editLight", C_YELLOW, Color.WHITE));
            wrapper.add(mkIconBtnSvg("delete", C_PINK, Color.WHITE));
            return wrapper;
        }
    }

    private JPanel mkIconBtnSvg(String iconName, Color bg, Color fg) {
        JPanel b = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
  
                int arc = 4;
                g2.setColor(C_DARK); g2.fillRoundRect(1, 1, getWidth() - 1, getHeight() - 1, arc, arc);
                g2.setColor(bg); g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, arc, arc);
                g2.setColor(C_DARK); g2.setStroke(new BasicStroke(BORDER_W));
                g2.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 3, arc, arc);
                g2.dispose();
            }
        };

        b.setPreferredSize(new Dimension(28, 28));
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        ImageIcon ic = loadImageIcon(iconName, 12, 12);
        JLabel lbl;
        if (ic != null) { lbl = new JLabel(ic); }
        else { lbl = new JLabel(iconName.equals("delete") ? "🗑" : "✎"); lbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 12)); lbl.setForeground(fg); }
        b.add(lbl);
        return b;
    }

    // ─── Helpers factory ──────────────────────────────────────────────────────
    private JLabel mkLabel(String text) {
        JLabel l = new JLabel(text); l.setFont(F_LABEL); l.setForeground(C_DARK); l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JTextField mkInput(String tip) {
        JTextField f = new JTextField();
        f.setFont(F_INPUT); f.setForeground(C_DARK); f.setBackground(Color.WHITE); f.setCaretColor(C_DARK);
        f.setToolTipText(tip);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(C_DARK, BORDER_W, false), new EmptyBorder(4, 10, 4, 10)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36)); f.setAlignmentX(LEFT_ALIGNMENT);
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(C_BLUE, BORDER_W, true), new EmptyBorder(4, 10, 4, 10))); }
            @Override public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(C_DARK, BORDER_W, true), new EmptyBorder(4, 10, 4, 10))); }
        });
        return f;
    }

    private Border mkBorderErr() {
        return BorderFactory.createCompoundBorder(
                new LineBorder(C_PINK, BORDER_W, true), new EmptyBorder(4, 10, 4, 10));
    }
    private Border mkBorderNorm() {
        return BorderFactory.createCompoundBorder(
                new LineBorder(C_DARK, BORDER_W, true), new EmptyBorder(4, 10, 4, 10));
    }

    // =========================================================================
    // Metode Boundary (Aksi Form)
    // =========================================================================
    public void tampilkanFormTambah() {
        idSedangDiedit = null;
        fieldNama.setText(""); fieldTarif.setText(""); comboStatus.setSelectedIndex(0);
        lblValidasiTarif.setVisible(false); btnBatalEdit.setVisible(false);
        fieldNama.setBorder(mkBorderNorm()); fieldTarif.setBorder(mkBorderNorm());
        sembunyikanAlert(); fieldNama.requestFocusInWindow();
    }

    public void tampilkanDaftar() {
        modelTabel.setRowCount(0);
        List<Lapangan> daftar = lapanganController.getDaftarLapangan();
        int no = 1;
        for (Lapangan l : daftar)
            modelTabel.addRow(new Object[]{no++, l.getNamaLapangan(), l.getTarifPerJam(),
                    l.getStatus(), l.getIdLapangan()});
        tabelLapangan.repaint();
    }

    private void isiFormUntukEdit(Lapangan l) {
        idSedangDiedit = l.getIdLapangan();
        fieldNama.setText(l.getNamaLapangan());
        fieldTarif.setText(String.valueOf((long) l.getTarifPerJam()));
        comboStatus.setSelectedItem(l.getStatus());
        lblValidasiTarif.setVisible(false); btnBatalEdit.setVisible(true);
        fieldNama.setBorder(mkBorderNorm()); fieldTarif.setBorder(mkBorderNorm());
        sembunyikanAlert(); fieldNama.requestFocusInWindow();
    }

    public void submitDataBaru() {
        if (!validasiInput()) return;
        Lapangan baru = new Lapangan(null, fieldNama.getText().trim(), "",
                Double.parseDouble(fieldTarif.getText().trim()), (String) comboStatus.getSelectedItem());
        boolean ok = lapanganController.tambahLapangan(baru);
        if (ok) { tampilkanAlertSukses("Sukses! Data disimpan."); tampilkanDaftar(); tampilkanFormTambah(); }
        else   tampilkanAlertError("Error! Gagal menyimpan.");
    }

    public void submitUbahData(String id) {
        if (!validasiInput()) return;
        Lapangan dataBaru = new Lapangan(id, fieldNama.getText().trim(), "",
                Double.parseDouble(fieldTarif.getText().trim()), (String) comboStatus.getSelectedItem());
        boolean ok = lapanganController.ubahLapangan(id, dataBaru);
        if (ok) { tampilkanAlertSukses("Sukses! Data diperbarui."); tampilkanDaftar(); tampilkanFormTambah(); }
        else   tampilkanAlertError("Error! Gagal memperbarui.");
    }

    public void konfirmasiHapus(String id) {
        Lapangan l = lapanganController.getLapanganById(id);
        if (l == null) { tampilkanAlertError("Error! Tidak ditemukan."); return; }
        int p = JOptionPane.showConfirmDialog(this,
                "Hapus lapangan \"" + l.getNamaLapangan() + "\"?\nTindakan ini tidak bisa dibatalkan.",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (p == JOptionPane.YES_OPTION) {
            boolean ok = lapanganController.hapusLapangan(id);
            if (ok) { tampilkanAlertSukses("Sukses! Data dihapus."); tampilkanDaftar(); tampilkanFormTambah(); }
            else   tampilkanAlertError("Error! Gagal menghapus.");
        }
    }

    private boolean validasiInput() {
        sembunyikanAlert();
        boolean ok = true;
        if (fieldNama.getText().trim().isEmpty()) {
            fieldNama.setBorder(mkBorderErr());
            tampilkanAlertError("Error! Nama tidak boleh kosong.");
            ok = false;
        } else { fieldNama.setBorder(mkBorderNorm()); }

        try {
            double tarif = Double.parseDouble(fieldTarif.getText().trim());
            if (tarif <= 0) {
                lblValidasiTarif.setVisible(true); fieldTarif.setBorder(mkBorderErr());
                if (ok) tampilkanAlertError("Error! Tarif > 0.");
                ok = false;
            } else { lblValidasiTarif.setVisible(false); fieldTarif.setBorder(mkBorderNorm()); }
        } catch (NumberFormatException ex) {
            lblValidasiTarif.setVisible(true); fieldTarif.setBorder(mkBorderErr());
            if (ok) tampilkanAlertError("Error! Tarif angka.");
            ok = false;
        }
        return ok;
    }

    private void tampilkanAlertSukses(String msg) {
        panelAlert.setBackground(C_LIGHT_GREEN);
        ImageIcon ic = loadImageIcon("sukses", 20, 20);
        if (ic != null) lblAlertIcon.setIcon(ic); else { lblAlertIcon.setText("✓"); lblAlertIcon.setForeground(new Color(0x06, 0x5F, 0x46)); }
        lblAlertText.setText(msg);
        panelAlert.setVisible(true); scheduleHide(4000);
    }
    private void tampilkanAlertError(String msg) {
        panelAlert.setBackground(C_LIGHT_PINK);
        ImageIcon ic = loadImageIcon("error", 20, 20);
        if (ic != null) lblAlertIcon.setIcon(ic); else { lblAlertIcon.setText("⊙"); lblAlertIcon.setForeground(C_PINK); }
        lblAlertText.setText(msg);
        panelAlert.setVisible(true);
    }
    private void sembunyikanAlert() {
        panelAlert.setVisible(false);
        if (alertTimer != null) alertTimer.stop();
    }
    private void scheduleHide(int ms) {
        if (alertTimer != null) alertTimer.stop();
        alertTimer = new Timer(ms, e -> panelAlert.setVisible(false));
        alertTimer.setRepeats(false); alertTimer.start();
    }

    // =========================================================================
    // NeoBrutalButton
    // =========================================================================
    private static class NeoBrutalButton extends JButton {
        private final Color  bgColor;
        private final Color  fgColor;
        private final int    sh;
        private       boolean hovered = false;
        private static final Color  DARK = new Color(0x2B, 0x2D, 0x42);
        private static final int    BW   = 2;

        NeoBrutalButton(String text, Color bg, Color fg, Font font, int shadow) {
            super(text); this.bgColor = bg; this.fgColor = fg; this.sh = shadow;
            setFont(font); setFocusPainted(false); setBorderPainted(false);
            setContentAreaFilled(false); setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - sh, h = getHeight() - sh;
            if (!hovered) { g2.setColor(DARK); g2.fillRoundRect(sh, sh, w, h, 10, 10); }
            g2.setColor(bgColor); g2.fillRoundRect(0, 0, w, h, 10, 10);
            g2.setColor(DARK); g2.setStroke(new BasicStroke(BW));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
            FontMetrics fm = g2.getFontMetrics(getFont());
            int tx = (w - fm.stringWidth(getText())) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(fgColor); g2.setFont(getFont()); g2.drawString(getText(), tx, ty);
            g2.dispose();
        }

        @Override public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            d.width += sh + 10; d.height += sh + 4;
            return d;
        }
    }
}