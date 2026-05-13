package id.ac.itb.stei.simfasor.boundary;

import id.ac.itb.stei.simfasor.controller.LaporanController;
import id.ac.itb.stei.simfasor.model.Laporan;
import id.ac.itb.stei.simfasor.model.Reservasi;
import id.ac.itb.stei.simfasor.util.ScreenManager;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import com.kitfox.svg.app.beans.SVGIcon;
import id.ac.itb.stei.simfasor.controller.LapanganController;
import id.ac.itb.stei.simfasor.controller.PenyewaController;
import id.ac.itb.stei.simfasor.controller.ReservasiController;

public class HalamanLaporan extends JFrame implements ScreenManager.ScreenRefreshListener {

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
    // State & Komponen
    // =========================================================================
    private final LaporanController controller;
    private final LapanganController lapanganController;
    private final PenyewaController penyewaController;
    private final ReservasiController reservasiController;
    private DefaultTableModel modelTabel;
    private JTable tabelReservasi;
    
    private JLabel lblTotalPendapatan;
    private JLabel lblPeriode;
    private JLabel lblTotalLunas;
    private JLabel lbl_kosong;
    private JComboBox<String> sel_jenis;
    private JTextField inp_awal;
    private JTextField inp_akhir;
    private final SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
    private final NumberFormat idrFmt = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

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
        JLabel fallback = new JLabel("");
        fallback.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        fallback.setForeground(C_DARK);
        fallback.setPreferredSize(new Dimension(w + 4, h + 4));
        return fallback;
    }

    // =========================================================================
    // Konstruktor
    // =========================================================================
    public HalamanLaporan(LapanganController lapanganController, PenyewaController penyewaController, ReservasiController reservasiController) {
        this.lapanganController = lapanganController;
        this.penyewaController = penyewaController;
        this.reservasiController = reservasiController;
        this.controller = new LaporanController(lapanganController, penyewaController);
        initFrame();
        buildUI();
        loadData("Semua Lapangan");
        
        // Register untuk notifikasi screen
        ScreenManager.registerScreenListener("laporan", this);
    }

    /**
     * Implementasi ScreenRefreshListener - dipanggil saat screen ditampilkan.
     */
    @Override
    public void onScreenShown() {
        lapanganController.refreshFromDatabase();
        penyewaController.refreshFromDatabase();
        reservasiController.refreshFromDatabase();
        
        // Refresh combo box filter dengan lapangan terbaru dari database
        refreshLapanganCombo();
        
        // Ensure sel_jenis has a selected item
        if (sel_jenis.getSelectedIndex() < 0) {
            sel_jenis.setSelectedIndex(0);
        }
        loadData((String) sel_jenis.getSelectedItem());
    }
    
    /**
     * Refresh combo box lapangan dengan data terbaru dari database.
     * Dipanggil saat navigasi ke halaman laporan.
     */
    private void refreshLapanganCombo() {
        Object selectedItem = sel_jenis.getSelectedItem();
        sel_jenis.removeAllItems();
        
        // Tambah "Semua Lapangan" sebagai opsi pertama
        sel_jenis.addItem("Semua Lapangan");
        
        // Tambah semua lapangan dari database
        for (id.ac.itb.stei.simfasor.model.Lapangan l : lapanganController.getDaftarLapangan()) {
            sel_jenis.addItem(l.getNamaLapangan());
        }
        
        // Restore previous selection if it still exists
        if (selectedItem != null && ((String) selectedItem).equals("Semua Lapangan")) {
            sel_jenis.setSelectedIndex(0);
        } else if (selectedItem != null) {
            sel_jenis.setSelectedItem(selectedItem);
        } else {
            sel_jenis.setSelectedIndex(0);
        }
    }

    private void initFrame() {
        setTitle("SIMFASOR — Laporan");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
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
            {"Lapangan",        false},
            {"Penyewa",         false},
            {"Buat Reservasi",  false},
            {"Status Reservasi",false},
            {"Riwayat",         false},
            {"Laporan",         true}
        };
        for (Object[] it : items) {
            nav.add(buildNavBtn((String) it[0], (boolean) it[1]));
            nav.add(Box.createVerticalStrut(14));
        }
        nav.add(Box.createVerticalGlue());
        return nav;
    }

    private JPanel buildNavBtn(String label, boolean active) {
        Color fg    = active ? Color.WHITE : C_DARK;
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
            @Override protected void paintComponent(Graphics g) {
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
        info.setBackground(Color.WHITE);
        JLabel n = new JLabel("Mafuyu");
        n.setFont(F_USER_NAME);
        n.setForeground(C_DARK);
        JLabel r = new JLabel("Admin");
        r.setFont(F_USER_ROLE);
        r.setForeground(C_MUTED);
        info.add(n);
        info.add(r);

        p.add(pnl);
        p.add(info);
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
        JPanel p = new JPanel(null);
        p.setPreferredSize(new Dimension(44, 40));
        p.setOpaque(false);
        JPanel btn = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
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
        h.add(new JLabel(), BorderLayout.WEST);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    // ─── Konten Utama ─────────────────────────────────────────────────────────
    private JScrollPane buildMainScroll() {
        JPanel konten = new JPanel();
        konten.setLayout(new BoxLayout(konten, BoxLayout.Y_AXIS));
        konten.setBackground(C_BG);
        konten.setBorder(new EmptyBorder(36, 36, 36, 36));

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setBackground(C_BG);
        heading.setAlignmentX(LEFT_ALIGNMENT);
        JLabel t = new JLabel("Laporan");
        t.setFont(F_PAGE_TITLE);
        t.setForeground(C_DARK);
        t.setAlignmentX(LEFT_ALIGNMENT);
        JLabel s = new JLabel("Pendapatan & rincian reservasi lunas.");
        s.setFont(F_PAGE_SUB);
        s.setForeground(C_MUTED);
        s.setAlignmentX(LEFT_ALIGNMENT);
        heading.add(t);
        heading.add(Box.createVerticalStrut(3));
        heading.add(s);
        
        konten.add(heading);
        konten.add(Box.createVerticalStrut(28));
        
        konten.add(buildFilterCard());
        konten.add(Box.createVerticalStrut(20));
        
        konten.add(buildSummaryCards());
        konten.add(Box.createVerticalStrut(20));
        
        konten.add(buildTableCard());

        JScrollPane sc = new JScrollPane(konten);
        sc.setBorder(null);
        sc.getViewport().setBackground(C_BG);
        sc.getVerticalScrollBar().setUnitIncrement(14);
        return sc;
    }

    // ─── Shared NeoCard Wrapper ──────────────────────────────────────────────
    private JPanel buildNeoCard(Color headerBg, String title, JPanel body) {
        JPanel shadow = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth() - SHADOW_OFFSET, h = getHeight() - SHADOW_OFFSET;
                g2.setColor(C_DARK);
                g2.fillRoundRect(SHADOW_OFFSET, SHADOW_OFFSET, w, h, 16, 16);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, w, h, 16, 16);
                g2.setColor(C_DARK);
                g2.setStroke(new BasicStroke(BORDER_W));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
                g2.dispose();
            }
        };
        shadow.setOpaque(false);
        shadow.setAlignmentX(LEFT_ALIGNMENT);

        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(0, 0, SHADOW_OFFSET, SHADOW_OFFSET));

        JPanel barWrapper = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(headerBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight() + 16, 16, 16);
                g2.setColor(C_DARK);
                g2.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
                g2.drawLine(0, getHeight()-2, getWidth(), getHeight()-2);
                g2.dispose();
            }
        };
        barWrapper.setOpaque(false);
        barWrapper.setBorder(new EmptyBorder(12, 16, 12, 16));
        
        JLabel lbl = new JLabel(title);
        lbl.setFont(F_SECTION);
        lbl.setForeground(C_DARK);
        barWrapper.add(lbl, BorderLayout.WEST);

        card.add(barWrapper, BorderLayout.NORTH);
        
        body.setOpaque(false);
        card.add(body, BorderLayout.CENTER);
        
        shadow.add(card, BorderLayout.CENTER);
        return shadow;
    }

    // ─── Modul: Filter ────────────────────────────────────────────────────────
    private JPanel buildFilterCard() {
        JPanel body = new JPanel(new GridLayout(1, 3, 20, 20));
        body.setBorder(new EmptyBorder(20, 20, 20, 20));
        body.setBackground(Color.WHITE);
        
        inp_awal = new JTextField("04/01/2026");
        inp_akhir = new JTextField("05/31/2026");
        body.add(createDateInput(inp_awal));
        body.add(createDateInput(inp_akhir));
        
        JPanel pCombo = new JPanel(new BorderLayout());
        pCombo.setBackground(Color.WHITE);
        pCombo.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(0xE5, 0xE7, 0xEB), 2, true),
                new EmptyBorder(4, 8, 4, 8)));
        pCombo.setPreferredSize(new Dimension(220, 42));
        sel_jenis = new JComboBox<>();
        sel_jenis.addItem("Semua Lapangan");
        sel_jenis.setBorder(null);
        sel_jenis.setBackground(Color.WHITE);
        sel_jenis.setFont(F_INPUT);
        sel_jenis.setFocusable(false);
        sel_jenis.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, false);
                if (c instanceof JComponent) {
                    ((JComponent) c).setBorder(new EmptyBorder(4, 4, 4, 4));
                }
                return c;
            }
        });
        pCombo.add(sel_jenis, BorderLayout.CENTER);
        body.add(pCombo);
        
        // Auto Refresh Listeners
        sel_jenis.addActionListener(e -> loadData((String)sel_jenis.getSelectedItem()));
        javax.swing.event.DocumentListener dl = new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { loadData((String) sel_jenis.getSelectedItem()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { loadData((String) sel_jenis.getSelectedItem()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { loadData((String) sel_jenis.getSelectedItem()); }
        };
        inp_awal.getDocument().addDocumentListener(dl);
        inp_akhir.getDocument().addDocumentListener(dl);
        
        return buildNeoCard(C_LAVENDER, "Filter Periode", body);
    }
    
    private JPanel createDateInput(JTextField field) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(0xE5, 0xE7, 0xEB), 2, true),
                new EmptyBorder(8, 16, 8, 16)));
        p.setPreferredSize(new Dimension(200, 42));
        
        field.setFont(F_INPUT);
        field.setForeground(C_DARK);
        field.setBorder(null);
        field.setOpaque(false);
        p.add(field, BorderLayout.CENTER);
        
        JPanel ico = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_DARK);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 3, 13, 11, 2, 2);
                g2.drawLine(1, 7, 14, 7);
                g2.drawLine(4, 1, 4, 4);
                g2.drawLine(11, 1, 11, 4);
                g2.dispose();
            }
        };
        ico.setOpaque(false);
        ico.setPreferredSize(new Dimension(16, 16));
        ico.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        ico.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { showDatePicker(field, p); }
        });
        p.add(ico, BorderLayout.EAST);
        return p;
    }

    // ─── Modul: Drill-Down Date Picker ───────────────────────────────────────
    private void showDatePicker(JTextField targetField, Component invoker) {
        JPopupMenu popup = new JPopupMenu();
        popup.setBackground(Color.WHITE);
        popup.setBorder(BorderFactory.createLineBorder(C_DARK, 1));
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));
        
        Calendar cal = Calendar.getInstance();
        try { cal.setTime(sdf.parse(targetField.getText())); } catch (Exception ignored) {}
        
        class ViewState {
            int state = 0; // 0=Days, 1=Months, 2=Years
            Calendar viewCal = (Calendar) cal.clone();
        }
        final ViewState vs = new ViewState();
        
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        JButton prev = new JButton("<");
        JButton next = new JButton(">");
        JButton titleBtn = new JButton("");
        titleBtn.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        titleBtn.setForeground(C_DARK);
        titleBtn.setContentAreaFilled(false);
        titleBtn.setBorderPainted(false);
        titleBtn.setFocusPainted(false);
        titleBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        for (JButton b : new JButton[]{prev, next}) {
            b.setMargin(new Insets(2, 6, 2, 6));
            b.setFocusPainted(false);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        
        header.add(prev, BorderLayout.WEST);
        header.add(titleBtn, BorderLayout.CENTER);
        header.add(next, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);
        
        JPanel centerPanel = new JPanel(new CardLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(new EmptyBorder(8, 0, 0, 0));
        
        JPanel daysPanel = new JPanel(new GridLayout(0, 7, 2, 2));
        daysPanel.setBackground(Color.WHITE);
        
        JPanel monthsPanel = new JPanel(new GridLayout(4, 3, 4, 4));
        monthsPanel.setBackground(Color.WHITE);
        
        JPanel yearsPanel = new JPanel(new GridLayout(4, 3, 4, 4));
        yearsPanel.setBackground(Color.WHITE);
        
        centerPanel.add(daysPanel, "DAYS");
        centerPanel.add(monthsPanel, "MONTHS");
        centerPanel.add(yearsPanel, "YEARS");
        
        String[] daysHeader = {"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"};
        String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        
        Runnable updateUI = new Runnable() {
            public void run() {
                daysPanel.removeAll();
                monthsPanel.removeAll();
                yearsPanel.removeAll();
                
                CardLayout cl = (CardLayout)(centerPanel.getLayout());
                
                if (vs.state == 0) {
                    titleBtn.setText(new SimpleDateFormat("MMMM yyyy").format(vs.viewCal.getTime()));
                    cl.show(centerPanel, "DAYS");
                    for (String d : daysHeader) {
                        JLabel l = new JLabel(d, SwingConstants.CENTER);
                        l.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
                        l.setForeground(C_MUTED);
                        daysPanel.add(l);
                    }
                    Calendar temp = (Calendar) vs.viewCal.clone();
                    temp.set(Calendar.DAY_OF_MONTH, 1);
                    int firstDay = temp.get(Calendar.DAY_OF_WEEK);
                    int maxDays = temp.getActualMaximum(Calendar.DAY_OF_MONTH);
                    
                    for (int i = 1; i < firstDay; i++) daysPanel.add(new JLabel(""));
                    for (int i = 1; i <= maxDays; i++) {
                        int day = i;
                        JButton btn = new JButton(String.valueOf(i));
                        btn.setMargin(new Insets(4, 4, 4, 4));
                        btn.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
                        btn.setBackground(Color.WHITE);
                        btn.setForeground(C_DARK);
                        btn.setFocusPainted(false);
                        btn.setBorder(new LineBorder(new Color(0xE5, 0xE7, 0xEB), 1));
                        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                        if (day == cal.get(Calendar.DAY_OF_MONTH) && 
                            vs.viewCal.get(Calendar.MONTH) == cal.get(Calendar.MONTH) &&
                            vs.viewCal.get(Calendar.YEAR) == cal.get(Calendar.YEAR)) {
                            btn.setBackground(C_LAVENDER);
                            btn.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
                        }
                        btn.addActionListener(e -> {
                            cal.set(vs.viewCal.get(Calendar.YEAR), vs.viewCal.get(Calendar.MONTH), day);
                            targetField.setText(sdf.format(cal.getTime()));
                            popup.setVisible(false);
                        });
                        daysPanel.add(btn);
                    }
                } 
                else if (vs.state == 1) {
                    titleBtn.setText(String.valueOf(vs.viewCal.get(Calendar.YEAR)));
                    cl.show(centerPanel, "MONTHS");
                    for (int i = 0; i < 12; i++) {
                        int month = i;
                        JButton btn = new JButton(monthNames[i]);
                        btn.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
                        btn.setBackground(Color.WHITE);
                        btn.setFocusPainted(false);
                        btn.setBorder(new LineBorder(new Color(0xE5, 0xE7, 0xEB), 1));
                        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                        if (month == cal.get(Calendar.MONTH) && vs.viewCal.get(Calendar.YEAR) == cal.get(Calendar.YEAR)) {
                            btn.setBackground(C_LAVENDER);
                            btn.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
                        }
                        btn.addActionListener(e -> { vs.viewCal.set(Calendar.MONTH, month); vs.state = 0; run(); });
                        monthsPanel.add(btn);
                    }
                } 
                else if (vs.state == 2) {
                    int curY = vs.viewCal.get(Calendar.YEAR);
                    int startY = curY - (curY % 10);
                    titleBtn.setText(startY + " - " + (startY + 9));
                    cl.show(centerPanel, "YEARS");
                    for (int i = -1; i <= 10; i++) {
                        int y = startY + i;
                        JButton btn = new JButton(String.valueOf(y));
                        btn.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
                        btn.setBackground(Color.WHITE);
                        btn.setFocusPainted(false);
                        btn.setBorder(new LineBorder(new Color(0xE5, 0xE7, 0xEB), 1));
                        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                        if (i == -1 || i == 10) btn.setForeground(C_MUTED);
                        else btn.setForeground(C_DARK);
                        if (y == cal.get(Calendar.YEAR)) btn.setBackground(C_LAVENDER);
                        btn.addActionListener(e -> { vs.viewCal.set(Calendar.YEAR, y); vs.state = 1; run(); });
                        yearsPanel.add(btn);
                    }
                }
                centerPanel.revalidate(); centerPanel.repaint();
            }
        };
        titleBtn.addActionListener(e -> { if (vs.state < 2) { vs.state++; updateUI.run(); } });
        prev.addActionListener(e -> {
            if (vs.state == 0) vs.viewCal.add(Calendar.MONTH, -1);
            else if (vs.state == 1) vs.viewCal.add(Calendar.YEAR, -1);
            else if (vs.state == 2) vs.viewCal.add(Calendar.YEAR, -10);
            updateUI.run();
        });
        next.addActionListener(e -> {
            if (vs.state == 0) vs.viewCal.add(Calendar.MONTH, 1);
            else if (vs.state == 1) vs.viewCal.add(Calendar.YEAR, 1);
            else if (vs.state == 2) vs.viewCal.add(Calendar.YEAR, 10);
            updateUI.run();
        });
        updateUI.run();
        panel.add(centerPanel, BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(220, 240));
        popup.add(panel);
        popup.show(invoker, 0, invoker.getHeight() + 4);
    }

    // ─── Modul: Summary Info ──────────────────────────────────────────────────
    private JPanel buildSummaryCards() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        
        // Blue Card
        JPanel blueCard = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_BLUE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(0,0,0, 40));
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
                g2.dispose();
            }
        };
        blueCard.setOpaque(false);
        blueCard.setBorder(new EmptyBorder(20, 24, 20, 24));
        blueCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        
        JPanel blueContent = new JPanel();
        blueContent.setLayout(new BoxLayout(blueContent, BoxLayout.Y_AXIS));
        blueContent.setOpaque(false);
        
        JLabel l1 = new JLabel("TOTAL PENDAPATAN");
        l1.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
        l1.setForeground(new Color(255,255,255, 200));
        lblTotalPendapatan = new JLabel("Rp 0");
        lblTotalPendapatan.setFont(new Font(FONT_FAMILY, Font.BOLD, 36));
        lblTotalPendapatan.setForeground(Color.WHITE);
        lblPeriode = new JLabel("Periode -");
        lblPeriode.setFont(new Font(FONT_FAMILY, Font.PLAIN, 10));
        lblPeriode.setForeground(new Color(255,255,255, 200));
        
        blueContent.add(l1);
        blueContent.add(Box.createVerticalStrut(4));
        blueContent.add(lblTotalPendapatan);
        blueContent.add(Box.createVerticalStrut(4));
        blueContent.add(lblPeriode);
        blueCard.add(blueContent, BorderLayout.CENTER);
        
        // Green Card
        JPanel greenCard = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_LIGHT_GREEN);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(0,0,0, 40));
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
                g2.dispose();
            }
        };
        greenCard.setOpaque(false);
        greenCard.setBorder(new EmptyBorder(20, 24, 20, 24));
        greenCard.setPreferredSize(new Dimension(280, 120));
        greenCard.setMaximumSize(new Dimension(280, 120));
        
        JPanel greenContent = new JPanel();
        greenContent.setLayout(new BoxLayout(greenContent, BoxLayout.Y_AXIS));
        greenContent.setOpaque(false);
        
        JLabel gl1 = new JLabel("RESERVASI LUNAS");
        gl1.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
        gl1.setForeground(C_DARK);
        lblTotalLunas = new JLabel("0");
        lblTotalLunas.setFont(new Font(FONT_FAMILY, Font.BOLD, 36));
        lblTotalLunas.setForeground(new Color(0x04, 0x78, 0x57));
        
        greenContent.add(gl1);
        greenContent.add(Box.createVerticalStrut(4));
        greenContent.add(lblTotalLunas);
        greenCard.add(greenContent, BorderLayout.CENTER);
        
        p.add(blueCard);
        p.add(Box.createHorizontalStrut(20));
        p.add(greenCard);
        
        return p;
    }

    // ─── Modul: Table ─────────────────────────────────────────────────────────
    private JPanel buildTableCard() {
        JPanel body = new JPanel(new BorderLayout());
        body.setBorder(new EmptyBorder(20, 20, 20, 20));
        body.setBackground(Color.WHITE);
        
        modelTabel = new DefaultTableModel(
            new String[]{"KODE", "TANGGAL", "PENYEWA", "LAPANGAN", "JAM", "TOTAL", "STATUS"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tabelReservasi = new JTable(modelTabel);
        tabelReservasi.setFont(F_TD);
        tabelReservasi.setRowHeight(48);
        tabelReservasi.setShowGrid(false);
        tabelReservasi.setBackground(Color.WHITE);
        tabelReservasi.setSelectionBackground(C_LAVENDER);
        tabelReservasi.setIntercellSpacing(new Dimension(0, 0));
        tabelReservasi.setFillsViewportHeight(true);

        JTableHeader th = tabelReservasi.getTableHeader();
        th.setBackground(Color.WHITE); th.setForeground(C_DARK); th.setFont(F_TH);
        th.setPreferredSize(new Dimension(0, 42));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK));
        th.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) th.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);

        tabelReservasi.getColumnModel().getColumn(0).setCellRenderer(mkCellRenderer(true));
        for (int i = 1; i <= 5; i++) {
            tabelReservasi.getColumnModel().getColumn(i).setCellRenderer(mkCellRenderer(false));
        }
        tabelReservasi.getColumnModel().getColumn(6).setCellRenderer(new RendererStatus());

        JScrollPane sc = new JScrollPane(tabelReservasi);
        sc.setBorder(BorderFactory.createLineBorder(new Color(0xE5, 0xE7, 0xEB), 1, true));
        sc.getViewport().setBackground(Color.WHITE);

        lbl_kosong = new JLabel("Laporan kosong. Tidak ada data reservasi pada rentang waktu yang dipilih.");
        lbl_kosong.setFont(new Font(FONT_FAMILY, Font.ITALIC, 12));
        lbl_kosong.setForeground(C_MUTED);
        lbl_kosong.setVisible(false);
        lbl_kosong.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JPanel tableContent = new JPanel(new BorderLayout());
        tableContent.setOpaque(false);
        tableContent.add(sc, BorderLayout.CENTER);
        tableContent.add(lbl_kosong, BorderLayout.SOUTH);
        
        body.add(tableContent, BorderLayout.CENTER);
        return buildNeoCard(C_PEACH, "Rincian Reservasi", body);
    }

    // ─── Helpers: Renderer ────────────────────────────────────────────────────
    private TableCellRenderer mkCellRenderer(boolean bold) {
        return new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, BORDER_W, BORDER_W, C_DARK),
                        new EmptyBorder(0, 16, 0, 16)));
                setBackground(Color.WHITE); setForeground(C_DARK);
                setFont(bold ? F_TD_BOLD : F_TD);
                setVerticalAlignment(SwingConstants.CENTER);
                return this;
            }
        };
    }

    private class RendererStatus extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
            wrapper.setBackground(Color.WHITE);
            wrapper.setBorder(BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK));
            
            final String st = (v != null) ? v.toString() : "";
            JPanel badge = new JPanel(new BorderLayout()) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(st.equalsIgnoreCase("Lunas") ? C_GREEN : C_YELLOW);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                    g2.setColor(C_DARK);
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 16, 16);
                    g2.dispose();
                }
            };
            badge.setOpaque(false);
            badge.setBorder(new EmptyBorder(4, 12, 4, 12));
            JLabel lbl = new JLabel(st);
            lbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
            lbl.setForeground(C_DARK);
            badge.add(lbl, BorderLayout.CENTER);
            wrapper.add(badge);
            return wrapper;
        }
    }

    // =========================================================================
    // Data Logic
    // =========================================================================
    private void loadData(String jenisLapangan) {
        // Refresh all data dari database sebelum generate laporan
        lapanganController.refreshFromDatabase();
        penyewaController.refreshFromDatabase();
        reservasiController.refreshFromDatabase();
        
        Date awal = null; Date akhir = null;
        try { if (inp_awal != null) awal = sdf.parse(inp_awal.getText()); } catch (Exception ignored) {}
        try { if (inp_akhir != null) akhir = sdf.parse(inp_akhir.getText()); } catch (Exception ignored) {}

        Laporan lap = controller.generateLaporan(awal, akhir, jenisLapangan);
        List<Reservasi> list = lap.getRincianReservasi();
        
        Double totalPend = controller.rekapPendapatanSewa(list);
        lblTotalPendapatan.setText(idrFmt.format(totalPend).replace(",00", ""));
        
        String tAwal = (inp_awal != null) ? inp_awal.getText() : "-";
        String tAkhir = (inp_akhir != null) ? inp_akhir.getText() : "-";
        lblPeriode.setText("Periode " + tAwal + " → " + tAkhir); 
        
        int countLunas = 0;
        modelTabel.setRowCount(0);
        for(Reservasi rv : list) {
            String tglStr = rv.getTanggal() != null ? rv.getTanggal().toString() : "-";
            String penStr = rv.getPenyewa() != null ? rv.getPenyewa().getNamaLengkap() : "-";
            String lapStr = rv.getLapangan() != null ? rv.getLapangan().getNamaLapangan() : "-";
            String jamStr = (rv.getJamMulai() != null ? rv.getJamMulai().toString() : "-") + " . " + rv.getDurasi() + "j";
            String totStr = idrFmt.format(rv.getTotalBiaya()).replace(",00", "");
            
            modelTabel.addRow(new Object[]{
                rv.getIdReservasi(), tglStr, penStr, lapStr, jamStr, totStr, rv.getStatusPembayaran()
            });
            if ("Lunas".equalsIgnoreCase(rv.getStatusPembayaran())) countLunas++;
        }
        lblTotalLunas.setText(String.valueOf(countLunas));
        
        lbl_kosong.setVisible(list.isEmpty());
        if (list.isEmpty()) {
            lblTotalPendapatan.setText("Rp 0");
        }
    }
}
