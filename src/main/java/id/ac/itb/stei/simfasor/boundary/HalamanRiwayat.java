package id.ac.itb.stei.simfasor.boundary;

import id.ac.itb.stei.simfasor.controller.ReservasiController;
import id.ac.itb.stei.simfasor.model.Reservasi;
import id.ac.itb.stei.simfasor.util.ScreenManager;
import com.kitfox.svg.app.beans.SVGIcon;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public class HalamanRiwayat extends JFrame implements id.ac.itb.stei.simfasor.util.ScreenManager.ScreenRefreshListener {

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
    private static final Color C_MUTED = new Color(0x6B, 0x72, 0x80);

    private static final String FONT_FAMILY = "Segoe UI";
    private static final Font F_LOGO_BIG = new Font(FONT_FAMILY, Font.BOLD, 30);
    private static final Font F_LOGO_DOT = new Font(FONT_FAMILY, Font.BOLD, 36);
    private static final Font F_LOGO_SUB = new Font(FONT_FAMILY, Font.PLAIN, 12);
    private static final Font F_NAV = new Font(FONT_FAMILY, Font.BOLD, 13);
    private static final Font F_PAGE_TITLE = new Font(FONT_FAMILY, Font.BOLD, 28);
    private static final Font F_PAGE_SUB = new Font(FONT_FAMILY, Font.PLAIN, 13);
    private static final Font F_SECTION = new Font(FONT_FAMILY, Font.BOLD, 16);
    private static final Font F_INPUT = new Font(FONT_FAMILY, Font.PLAIN, 13);
    private static final Font F_BTN_SMALL = new Font(FONT_FAMILY, Font.BOLD, 12);
    private static final Font F_TH = new Font(FONT_FAMILY, Font.BOLD, 10);
    private static final Font F_TD = new Font(FONT_FAMILY, Font.PLAIN, 12);
    private static final Font F_TD_BOLD = new Font(FONT_FAMILY, Font.BOLD, 12);
    private static final Font F_BADGE = new Font(FONT_FAMILY, Font.BOLD, 11);

    private static final int SIDEBAR_W = 254;
    private static final int HEADER_H = 74;
    private static final int BORDER_W = 2;
    private static final int SHADOW_OFFSET = 4;

    private final ReservasiController reservasiController;
    private JTextField fieldSearch;
    private JTextField fieldStartDate;
    private JTextField fieldEndDate;
    private DefaultTableModel modelTabelRiwayat;
    private JTable tabelRiwayat;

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

        // FIX Fallback: Hindari menggeser layout jika icon tidak ada.
        JLabel fb = new JLabel();
        fb.setPreferredSize(new Dimension(w + 4, h + 4));
        return fb;
    }

    public HalamanRiwayat(ReservasiController rc) {
        this.reservasiController = rc;
        initFrame();
        buildUI();
        tampilkanDataRiwayat();
        
        // Register untuk notifikasi screen
        id.ac.itb.stei.simfasor.util.ScreenManager.registerScreenListener("riwayat", this);
    }

    /**
     * Implementasi ScreenRefreshListener - dipanggil saat screen ditampilkan.
     */
    @Override
    public void onScreenShown() {
        reservasiController.refreshFromDatabase();
        tampilkanDataRiwayat();
    }

    private void initFrame() {
        setTitle("SIMFASOR — Riwayat");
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
        right.add(buildMainScroll(), BorderLayout.CENTER);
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
        logoP.setAlignmentX(Component.LEFT_ALIGNMENT); // FIX: Memastikan container rata kiri
        logoP.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK),
                new EmptyBorder(17, 24, 33, 24)));
        logoP.setPreferredSize(new Dimension(SIDEBAR_W - BORDER_W, 108));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT); // FIX: Baris rata kiri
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
        sub.setAlignmentX(Component.LEFT_ALIGNMENT); // FIX: Subjudul rata kiri

        logoP.add(row);
        logoP.add(Box.createVerticalStrut(8));
        logoP.add(sub);
        sb.add(logoP, BorderLayout.NORTH);

        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(Color.WHITE);
        nav.setBorder(new EmptyBorder(16, 24, 284, 16));
        Object[][] items = { { "Lapangan", "lapangan", false }, { "Penyewa", "penyewa", false },
                { "Buat Reservasi", "buat-reservasi", false }, { "Status Reservasi", "status-reservasi", false },
                { "Riwayat", "riwayat", true }, { "Laporan", "laporan", false } };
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

        JPanel usrP = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 14));
        usrP.setBackground(Color.WHITE);
        usrP.setBorder(BorderFactory.createMatteBorder(BORDER_W, 0, 0, 0, C_DARK));
        JPanel ava = new JPanel(new GridBagLayout()) {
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
        ava.setPreferredSize(new Dimension(38, 38));
        ava.setOpaque(false);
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
        usrP.add(ava);
        usrP.add(info);
        sb.add(usrP, BorderLayout.SOUTH);

        return sb;
    }

    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(C_BG);
        h.setPreferredSize(new Dimension(0, HEADER_H));
        h.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK),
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

        JPanel headP = new JPanel();
        headP.setLayout(new BoxLayout(headP, BoxLayout.Y_AXIS));
        headP.setOpaque(false);
        headP.setAlignmentX(LEFT_ALIGNMENT);
        JLabel t = new JLabel("Riwayat");
        t.setFont(F_PAGE_TITLE);
        t.setForeground(C_DARK);
        t.setAlignmentX(LEFT_ALIGNMENT);
        JLabel s = new JLabel("Catatan Reservasi (read-only)");
        s.setFont(F_PAGE_SUB);
        s.setForeground(C_MUTED);
        s.setAlignmentX(LEFT_ALIGNMENT);
        headP.add(t);
        headP.add(Box.createVerticalStrut(3));
        headP.add(s);
        konten.add(headP);
        konten.add(Box.createVerticalStrut(36));

        // Filter Bar
        JPanel filterCard = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_DARK);
                g2.fillRoundRect(SHADOW_OFFSET, SHADOW_OFFSET, getWidth() - SHADOW_OFFSET, getHeight() - SHADOW_OFFSET,
                        12, 12);
                g2.setColor(C_LAVENDER);
                g2.fillRoundRect(0, 0, getWidth() - SHADOW_OFFSET, getHeight() - SHADOW_OFFSET, 12, 12);
                g2.setColor(C_DARK);
                g2.setStroke(new BasicStroke(BORDER_W));
                g2.drawRoundRect(0, 0, getWidth() - SHADOW_OFFSET - 1, getHeight() - SHADOW_OFFSET - 1, 12, 12);
                g2.dispose();
            }
        };
        filterCard.setOpaque(false);
        filterCard.setPreferredSize(new Dimension(1080, 80));

        JPanel filterInner = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 16));
        filterInner.setOpaque(false);
        JLabel lFilt = new JLabel("Pencarian");
        lFilt.setFont(F_SECTION);
        lFilt.setForeground(C_DARK);
        filterInner.add(lFilt);

        fieldSearch = mkInput("Cari nama, lapangan, kode, ...");
        fieldStartDate = mkInput("mm/dd/yyyy");
        fieldStartDate.setPreferredSize(new Dimension(150, 36));
        fieldEndDate = mkInput("mm/dd/yyyy");
        fieldEndDate.setPreferredSize(new Dimension(150, 36));

        filterInner.add(fieldSearch);
        filterInner.add(fieldStartDate);
        filterInner.add(fieldEndDate);

        // FIX: Update gaya button cari
        NeoBrutalButton btnCari = new NeoBrutalButton("Cari", Color.WHITE, C_DARK, F_BTN_SMALL, 2);
        btnCari.setPreferredSize(new Dimension(80, 36));
        btnCari.addActionListener(e -> tampilkanDataRiwayat());
        filterInner.add(btnCari);

        filterCard.add(filterInner, BorderLayout.CENTER);

        // FIX: Dibungkus wrapper FlowLayout murni agar tidak ditarik parent
        konten.add(wrapInFixed(filterCard));
        konten.add(Box.createVerticalStrut(24));

        // Table
        JPanel tableCard = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_DARK);
                g2.fillRoundRect(SHADOW_OFFSET, SHADOW_OFFSET, getWidth() - SHADOW_OFFSET, getHeight() - SHADOW_OFFSET,
                        8, 8);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - SHADOW_OFFSET, getHeight() - SHADOW_OFFSET, 8, 8);
                g2.setColor(C_DARK);
                g2.setStroke(new BasicStroke(BORDER_W));
                g2.drawRoundRect(0, 0, getWidth() - SHADOW_OFFSET - 1, getHeight() - SHADOW_OFFSET - 1, 8, 8);
                g2.dispose();
            }
        };
        tableCard.setOpaque(false);
        tableCard.setPreferredSize(new Dimension(1080, 500));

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

        modelTabelRiwayat = new DefaultTableModel(
                new String[] { "KODE", "TANGGAL", "PENYEWA", "LAPANGAN", "JAM", "TOTAL", "STATUS" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabelRiwayat = new JTable(modelTabelRiwayat);
        tabelRiwayat.setFont(F_TD);
        tabelRiwayat.setRowHeight(48);
        tabelRiwayat.setShowGrid(false);
        tabelRiwayat.setBackground(Color.WHITE);
        tabelRiwayat.setSelectionBackground(C_LAVENDER);
        tabelRiwayat.setIntercellSpacing(new Dimension(0, 0));
        tabelRiwayat.setFillsViewportHeight(true);
        JTableHeader th = tabelRiwayat.getTableHeader();
        th.setBackground(C_GRAY);
        th.setForeground(C_DARK);
        th.setFont(F_TH);
        th.setPreferredSize(new Dimension(0, 42));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK));
        th.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) th.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);

        DefaultTableCellRenderer stdR = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, BORDER_W, BORDER_W, C_DARK),
                        new EmptyBorder(0, 10, 0, 10)));
                setBackground(r % 2 == 0 ? Color.WHITE : C_STRIPE);
                setForeground(C_DARK);
                setVerticalAlignment(SwingConstants.CENTER);
                setFont(c == 0 ? F_TD_BOLD : F_TD);
                return this;
            }
        };
        for (int i = 0; i < 6; i++)
            tabelRiwayat.getColumnModel().getColumn(i).setCellRenderer(stdR);

        tabelRiwayat.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                String stat = v.toString();
                JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
                wrap.setBackground(r % 2 == 0 ? Color.WHITE : C_STRIPE);
                wrap.setBorder(BorderFactory.createMatteBorder(0, 0, BORDER_W, BORDER_W, C_DARK));
                JLabel badge = new JLabel(stat, SwingConstants.CENTER) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        Color bg = stat.equals(Reservasi.STATUS_LUNAS) ? C_GREEN
                                : (stat.equals(Reservasi.STATUS_BATAL) ? C_PINK : C_YELLOW);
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
                badge.setPreferredSize(new Dimension(80, 28));
                wrap.add(badge);
                return wrap;
            }
        });

        JScrollPane sc = new JScrollPane(tabelRiwayat);
        sc.setBorder(null);
        sc.getViewport().setBackground(Color.WHITE);
        tcInner.add(sc, BorderLayout.CENTER);
        tableCard.add(tcInner, BorderLayout.CENTER);
        konten.add(wrapInFixed(tableCard));

        JScrollPane mainSc = new JScrollPane(konten);
        mainSc.setBorder(null);
        mainSc.getViewport().setBackground(C_BG);
        return mainSc;
    }

    // FIX: Wrapper untuk mencegah BoxLayout melebarkan komponen (stretching offset
    // fix)
    private JPanel wrapInFixed(JPanel inner) {
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapper.setOpaque(false);
        wrapper.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.add(inner);
        return wrapper;
    }

    private JTextField mkInput(String ph) {
        JTextField f = new JTextField();
        f.setFont(F_INPUT);
        f.setForeground(C_DARK);
        f.setBackground(Color.WHITE);
        f.setToolTipText(ph);
        f.setPreferredSize(new Dimension(250, 36));
        f.setBorder(BorderFactory.createCompoundBorder(new LineBorder(C_DARK, BORDER_W, false),
                new EmptyBorder(4, 10, 4, 10)));
        return f;
    }

    private void tampilkanDataRiwayat() {
        modelTabelRiwayat.setRowCount(0);
        String kw = fieldSearch.getText().trim();
        LocalDate start = null, end = null;
        try {
            if (!fieldStartDate.getText().isEmpty() && !fieldStartDate.getText().contains("m"))
                start = LocalDate.parse(fieldStartDate.getText());
        } catch (Exception ignored) {
        }
        try {
            if (!fieldEndDate.getText().isEmpty() && !fieldEndDate.getText().contains("m"))
                end = LocalDate.parse(fieldEndDate.getText());
        } catch (Exception ignored) {
        }

        List<Reservasi> res = reservasiController.getRiwayatReservasi(kw, start, end);
        for (Reservasi r : res) {
            String jamInfo = r.getJamMulai() + " . " + r.getDurasi() + "j";
            String totalFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
                    .format(r.getTotalBiaya()).replace(",00", "");
            modelTabelRiwayat.addRow(new Object[] {
                    r.getIdReservasi(), r.getTanggal().toString(), r.getPenyewa().getNamaLengkap(),
                    r.getLapangan().getNamaLapangan(), jamInfo, totalFormat, r.getStatusPembayaran()
            });
        }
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
