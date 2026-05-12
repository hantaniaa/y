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
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

import id.ac.itb.stei.simfasor.controller.PenyewaController;
import id.ac.itb.stei.simfasor.model.Penyewa;
import id.ac.itb.stei.simfasor.util.ScreenManager;
import com.kitfox.svg.app.beans.SVGIcon;

public class HalamanKelolaPenyewa extends JFrame {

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

    private final PenyewaController penyewaController;
    private int idSedangDiedit = 0;

    private JTextField inputNama;
    private JTextField inputNoHp;
    private JTextField inputAlamat;
    private JLabel lblValidasiTelepon;
    private JLabel lblValidasiEmail;
    private NeoBrutalButton btnSimpan;
    private NeoBrutalButton btnBatalEdit;
    private DefaultTableModel modelTabel;
    private JTable tabelPenyewa;
    private JPanel panelAlert;
    private JLabel lblAlertIcon;
    private JLabel lblAlertText;
    private Timer alertTimer;

    private JLabel loadIconLabel(String name, int w, int h) {
        try {
            String res = "/images/icons/" + name + ".svg";
            java.net.URL url = getClass().getResource(res);
            if (url == null && name.endsWith("Light")) {
                url = getClass().getResource("/images/icons/" + name.substring(0, name.length() - 5) + ".svg");
            }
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
            if (url == null && name.endsWith("Light")) {
                url = getClass().getResource("/images/icons/" + name.substring(0, name.length() - 5) + ".svg");
            }
            if (url != null) {
                SVGIcon icon = new SVGIcon();
                icon.setSvgURI(url.toURI());
                icon.setAntiAlias(true);
                icon.setScaleToFit(true);
                icon.setClipToViewbox(true);
                icon.setAutosize(SVGIcon.AUTOSIZE_BESTFIT);
                icon.setPreferredSize(new Dimension(w, h));
                return icon;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public HalamanKelolaPenyewa(PenyewaController penyewaController) {
        this.penyewaController = penyewaController;
        initFrame();
        buildUI();
        tampilkanDaftar();
    }

    private void initFrame() {
        setTitle("SIMFASOR — Kelola Penyewa");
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
        sb.add(buildSidebarLogo(), BorderLayout.NORTH);
        sb.add(buildSidebarNav(), BorderLayout.CENTER);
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
        row.add(lblSim);
        row.add(lblDot);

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
            {"Lapangan", false},
            {"Penyewa", true},
            {"Buat Reservasi", false},
            {"Status Reservasi", false},
            {"Riwayat", false},
            {"Laporan", false}
        };
        for (Object[] it : items) {
            nav.add(buildNavBtn((String) it[0], (boolean) it[1]));
            nav.add(Box.createVerticalStrut(14));
        }
        nav.add(Box.createVerticalGlue());
        return nav;
    }

    private JPanel buildNavBtn(String label, boolean active) {
        Color fg = active ? Color.WHITE : C_DARK;
        int btnW = active ? 215 : 222;
        int btnH = active ? 44 : 48;
        int radius = active ? 8 : 12;
        int shad = active ? 3 : 0;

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
                @Override public void mouseExited(MouseEvent e) { p.setBackground(Color.WHITE); }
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
        JLabel bell = loadIconLabel("notifikasi", 16, 16);
        btn.add(bell);
        p.add(btn);
        return p;
    }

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

        JLabel t = new JLabel("Kelola Penyewa");
        t.setFont(F_PAGE_TITLE);
        t.setForeground(C_DARK);
        t.setAlignmentX(LEFT_ALIGNMENT);
        JLabel s = new JLabel("Manajemen data penyewa dan informasi kontak.");
        s.setFont(F_PAGE_SUB);
        s.setForeground(C_MUTED);
        s.setAlignmentX(LEFT_ALIGNMENT);
        p.add(t);
        p.add(Box.createVerticalStrut(3));
        p.add(s);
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

    private JPanel buildTwoColumn() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        p.setBackground(C_BG);
        p.setAlignmentX(LEFT_ALIGNMENT);

        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setOpaque(false);
        formWrapper.add(buildFormCard(), BorderLayout.NORTH);

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setOpaque(false);
        tableWrapper.add(buildTableCard(), BorderLayout.NORTH);

        p.add(formWrapper);
        p.add(Box.createHorizontalStrut(24));
        p.add(tableWrapper);
        return p;
    }

    private JPanel buildFormCard() {
        JPanel shadow = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth() - SHADOW_OFFSET, h = getHeight() - SHADOW_OFFSET;
                g2.setColor(C_DARK);
                g2.fillRoundRect(SHADOW_OFFSET, SHADOW_OFFSET, w, h, 16, 16);
                g2.setColor(C_LAVENDER);
                g2.fillRoundRect(0, 0, w, h, 16, 16);
                g2.setColor(C_DARK);
                g2.setStroke(new BasicStroke(BORDER_W));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
                g2.dispose();
            }
        };
        shadow.setOpaque(false);

        Dimension fixedDim = new Dimension(340, 430);
        shadow.setPreferredSize(fixedDim);
        shadow.setMinimumSize(fixedDim);
        shadow.setMaximumSize(fixedDim);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel hr = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        hr.setOpaque(false);
        hr.setAlignmentX(LEFT_ALIGNMENT);
        hr.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        JLabel ico = loadIconLabel("edit", 16, 16);
        JLabel tit = new JLabel("Tambah/Ubah");
        tit.setFont(F_SECTION);
        tit.setForeground(C_DARK);
        hr.add(ico);
        hr.add(tit);
        form.add(hr);
        form.add(Box.createVerticalStrut(8));

        form.add(mkLabel("Nama Penyewa"));
        form.add(Box.createVerticalStrut(8));
        inputNama = mkInput("Nama penyewa...");
        form.add(inputNama);
        form.add(Box.createVerticalStrut(14));
        form.add(mkLabel("No. HP"));
        form.add(Box.createVerticalStrut(8));
        inputNoHp = mkInput("08xxxxxxxxxx");
        form.add(inputNoHp);
        lblValidasiTelepon = new JLabel("* Validasi: angka, spasi, +, -");
        lblValidasiTelepon.setFont(F_VALID);
        lblValidasiTelepon.setForeground(C_PINK);
        lblValidasiTelepon.setAlignmentX(LEFT_ALIGNMENT);
        lblValidasiTelepon.setVisible(false);
        form.add(lblValidasiTelepon);
        form.add(Box.createVerticalStrut(14));
        form.add(mkLabel("Alamat"));
        form.add(Box.createVerticalStrut(8));
        inputAlamat = mkInput("Alamat lengkap...");
        form.add(inputAlamat);
        form.add(Box.createVerticalStrut(20));

        btnSimpan = new NeoBrutalButton("Simpan Penyewa", C_BLUE, Color.WHITE, F_BTN_PRIMARY, 2);
        btnSimpan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnSimpan.setAlignmentX(LEFT_ALIGNMENT);
        btnSimpan.addActionListener(e -> {
            if (idSedangDiedit != 0) submitUbahData(idSedangDiedit); else submitDataBaru();
        });
        form.add(btnSimpan);
        form.add(Box.createVerticalStrut(8));

        btnBatalEdit = new NeoBrutalButton("Batal Edit", Color.WHITE, C_DARK, F_BTN_SMALL, 2);
        btnBatalEdit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btnBatalEdit.setAlignmentX(LEFT_ALIGNMENT);
        btnBatalEdit.addActionListener(e -> tampilkanFormTambah());
        btnBatalEdit.setVisible(false);
        form.add(btnBatalEdit);

        shadow.add(form, BorderLayout.CENTER);
        return shadow;
    }

    private JPanel buildTableCard() {
        JPanel shadow = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth() - SHADOW_OFFSET, h = getHeight() - SHADOW_OFFSET;
                g2.setColor(C_DARK);
                g2.fillRoundRect(SHADOW_OFFSET, SHADOW_OFFSET, w, h, 8, 8);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, w, h, 8, 8);
                g2.setColor(C_DARK);
                g2.setStroke(new BasicStroke(BORDER_W));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
                g2.dispose();
            }
        };
        shadow.setOpaque(false);

        Dimension tableDim = new Dimension(720, 430);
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
        JLabel daftarLbl = new JLabel("Daftar Penyewa");
        daftarLbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
        daftarLbl.setForeground(C_DARK);

        NeoBrutalButton btnBaru = new NeoBrutalButton("Baru", C_YELLOW, C_DARK, F_BTN_SMALL, 2);
        btnBaru.setPreferredSize(new Dimension(68, 28));
        btnBaru.addActionListener(e -> tampilkanFormTambah());
        bar.add(daftarLbl, BorderLayout.WEST);
        bar.add(btnBaru, BorderLayout.EAST);

        modelTabel = new DefaultTableModel(
            new String[]{"NO", "NAMA", "ALAMAT", "NO HP", "AKSI"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tabelPenyewa = new JTable(modelTabel);
        tabelPenyewa.setFont(F_TD);
        tabelPenyewa.setRowHeight(48);
        tabelPenyewa.setShowGrid(false);
        tabelPenyewa.setBackground(Color.WHITE);
        tabelPenyewa.setSelectionBackground(C_LAVENDER);
        tabelPenyewa.setIntercellSpacing(new Dimension(0, 0));
        tabelPenyewa.setFillsViewportHeight(true);

        JTableHeader th = tabelPenyewa.getTableHeader();
        th.setBackground(C_GRAY);
        th.setForeground(C_DARK);
        th.setFont(F_TH);
        th.setPreferredSize(new Dimension(0, 42));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK));
        th.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) th.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);

        tabelPenyewa.getColumnModel().getColumn(0).setCellRenderer(mkCellRenderer(true));
        tabelPenyewa.getColumnModel().getColumn(1).setCellRenderer(mkCellRenderer(false));
        tabelPenyewa.getColumnModel().getColumn(2).setCellRenderer(mkCellRenderer(false));
        tabelPenyewa.getColumnModel().getColumn(3).setCellRenderer(mkCellRenderer(false));
        tabelPenyewa.getColumnModel().getColumn(4).setCellRenderer(new RendererAksi());

        tabelPenyewa.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabelPenyewa.getColumnModel().getColumn(0).setMaxWidth(60);
        tabelPenyewa.getColumnModel().getColumn(1).setPreferredWidth(260);
        tabelPenyewa.getColumnModel().getColumn(2).setPreferredWidth(220);
        tabelPenyewa.getColumnModel().getColumn(3).setPreferredWidth(140);
        tabelPenyewa.getColumnModel().getColumn(4).setPreferredWidth(100);

        tabelPenyewa.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int baris = tabelPenyewa.rowAtPoint(e.getPoint());
                int kolom = tabelPenyewa.columnAtPoint(e.getPoint());
                if (baris < 0 || kolom != 4) return;
                List<Penyewa> daftar = penyewaController.getDaftarPenyewa();
                if (baris >= daftar.size()) return;
                Penyewa p = daftar.get(baris);
                Rectangle cr = tabelPenyewa.getCellRect(baris, kolom, false);
                int relX = e.getX() - cr.x;
                if (relX < cr.width / 2) isiFormUntukEdit(p);
                else konfirmasiHapus(p.getIdPenyewa());
            }
        });

        JScrollPane sc = new JScrollPane(tabelPenyewa);
        sc.setBorder(null);
        sc.getViewport().setBackground(Color.WHITE);

        card.add(bar, BorderLayout.NORTH);
        card.add(sc, BorderLayout.CENTER);
        shadow.add(card, BorderLayout.CENTER);
        return shadow;
    }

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
                g2.setColor(C_DARK);
                g2.fillRoundRect(1, 1, getWidth() - 1, getHeight() - 1, arc, arc);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, arc, arc);
                g2.setColor(C_DARK);
                g2.setStroke(new BasicStroke(BORDER_W));
                g2.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 3, arc, arc);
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
            lbl = new JLabel(iconName.equals("delete") ? "🗑" : "✎");
            lbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
            lbl.setForeground(fg);
        }
        b.add(lbl);
        return b;
    }

    private JLabel mkLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(F_LABEL);
        l.setForeground(C_DARK);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JTextField mkInput(String tip) {
        JTextField f = new JTextField();
        f.setFont(F_INPUT);
        f.setForeground(C_DARK);
        f.setBackground(Color.WHITE);
        f.setCaretColor(C_DARK);
        f.setToolTipText(tip);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(C_DARK, BORDER_W, false), new EmptyBorder(4, 10, 4, 10)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        f.setAlignmentX(LEFT_ALIGNMENT);
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(C_BLUE, BORDER_W, true), new EmptyBorder(4, 10, 4, 10)));
            }
            @Override public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(C_DARK, BORDER_W, true), new EmptyBorder(4, 10, 4, 10)));
            }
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

    public void tampilkanFormTambah() {
        idSedangDiedit = 0;
        inputNama.setText("");
        inputNoHp.setText("");
        inputAlamat.setText("");
        lblValidasiTelepon.setVisible(false);
        btnBatalEdit.setVisible(false);
        inputNama.setBorder(mkBorderNorm());
        inputNoHp.setBorder(mkBorderNorm());
        inputAlamat.setBorder(mkBorderNorm());
        sembunyikanAlert();
        inputNama.requestFocusInWindow();
    }

    public void tampilkanDaftar() {
        modelTabel.setRowCount(0);
        List<Penyewa> daftar = penyewaController.getDaftarPenyewa();
        int no = 1;
        for (Penyewa p : daftar) {
            modelTabel.addRow(new Object[]{no++, p.getNamaLengkap(), p.getAlamat(), p.getNoHp(), p.getIdPenyewa()});
        }
        tabelPenyewa.repaint();
    }

    private void isiFormUntukEdit(Penyewa p) {
        idSedangDiedit = p.getIdPenyewa();
        inputNama.setText(p.getNamaLengkap());
        inputNoHp.setText(p.getNoHp());
        inputAlamat.setText(p.getAlamat());
        lblValidasiTelepon.setVisible(false);
        btnBatalEdit.setVisible(true);
        inputNama.setBorder(mkBorderNorm());
        inputNoHp.setBorder(mkBorderNorm());
        inputAlamat.setBorder(mkBorderNorm());
        sembunyikanAlert();
        inputNama.requestFocusInWindow();
    }

    public void submitDataBaru() {
        if (!validasiInput()) return;
        String nama = inputNama.getText().trim();
        String alamat = inputAlamat.getText().trim();
        String noHp = inputNoHp.getText().trim();
        String[] parts = nama.split("\\s+", 2);
        String depan = parts.length > 0 ? parts[0] : "";
        String belakang = parts.length > 1 ? parts[1] : "";
        Penyewa baru = new Penyewa(0, depan, belakang, "", noHp, alamat);
        boolean ok = penyewaController.tambahPenyewa(baru);
        if (ok) {
            tampilkanAlertSukses("Sukses! Data disimpan.");
            tampilkanDaftar();
            tampilkanFormTambah();
        } else {
            tampilkanAlertError("Error! Gagal menyimpan.");
        }
    }

    public void submitUbahData(int id) {
        if (!validasiInput()) return;
        String nama = inputNama.getText().trim();
        String alamat = inputAlamat.getText().trim();
        String noHp = inputNoHp.getText().trim();
        String[] parts = nama.split("\\s+", 2);
        String depan = parts.length > 0 ? parts[0] : "";
        String belakang = parts.length > 1 ? parts[1] : "";
        Penyewa dataBaru = new Penyewa(id, depan, belakang, "", noHp, alamat);
        boolean ok = penyewaController.ubahPenyewa(id, dataBaru);
        if (ok) {
            tampilkanAlertSukses("Sukses! Data diperbarui.");
            tampilkanDaftar();
            tampilkanFormTambah();
        } else {
            tampilkanAlertError("Error! Gagal memperbarui.");
        }
    }

    public void konfirmasiHapus(int id) {
        Penyewa p = penyewaController.getPenyewaById(id);
        if (p == null) {
            tampilkanAlertError("Error! Tidak ditemukan.");
            return;
        }
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus penyewa \"" + p.getNamaLengkap() + "\"?\nTindakan ini tidak bisa dibatalkan.",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (pilihan == JOptionPane.YES_OPTION) {
            boolean ok = penyewaController.hapusPenyewa(id);
            if (ok) {
                tampilkanAlertSukses("Sukses! Data dihapus.");
                tampilkanDaftar();
                tampilkanFormTambah();
            } else {
                tampilkanAlertError("Error! Gagal menghapus.");
            }
        }
    }

    private boolean validasiInput() {
        sembunyikanAlert();
        boolean ok = true;
        String nama = inputNama.getText().trim();
        if (nama.isEmpty()) {
            inputNama.setBorder(mkBorderErr());
            tampilkanAlertError("Error! Nama tidak boleh kosong.");
            ok = false;
        } else {
            inputNama.setBorder(mkBorderNorm());
        }

        String telepon = inputNoHp.getText().trim();
        if (!telepon.matches("[0-9+\\-\\s]{8,20}")) {
            lblValidasiTelepon.setVisible(true);
            inputNoHp.setBorder(mkBorderErr());
            if (ok) tampilkanAlertError("Format nomor HP tidak valid");
            ok = false;
        } else {
            lblValidasiTelepon.setVisible(false);
            inputNoHp.setBorder(mkBorderNorm());
        }

        if (inputAlamat.getText().trim().isEmpty()) {
            inputAlamat.setBorder(mkBorderErr());
            if (ok) tampilkanAlertError("Error! Alamat tidak boleh kosong.");
            ok = false;
        } else {
            inputAlamat.setBorder(mkBorderNorm());
        }
        return ok;
    }

    private void tampilkanAlertSukses(String msg) {
        panelAlert.setBackground(C_LIGHT_GREEN);
        ImageIcon ic = loadImageIcon("sukses", 20, 20);
        if (ic != null) lblAlertIcon.setIcon(ic); else { lblAlertIcon.setText("✓"); lblAlertIcon.setForeground(new Color(0x06, 0x5F, 0x46)); }
        lblAlertText.setText(msg);
        panelAlert.setVisible(true);
        scheduleHide(4000);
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
        alertTimer.setRepeats(false);
        alertTimer.start();
    }

    private static class NeoBrutalButton extends JButton {
        private final Color bgColor;
        private final Color fgColor;
        private final int sh;
        private boolean hovered = false;
        private static final Color DARK = new Color(0x2B, 0x2D, 0x42);
        private static final int BW = 2;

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
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - sh, h = getHeight() - sh;
            if (!hovered) {
                g2.setColor(DARK);
                g2.fillRoundRect(sh, sh, w, h, 10, 10);
            }
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, w, h, 10, 10);
            g2.setColor(DARK);
            g2.setStroke(new BasicStroke(BW));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
            FontMetrics fm = g2.getFontMetrics(getFont());
            int tx = (w - fm.stringWidth(getText())) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(fgColor);
            g2.setFont(getFont());
            g2.drawString(getText(), tx, ty);
            g2.dispose();
        }

        @Override public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            d.width += sh + 10;
            d.height += sh + 4;
            return d;
        }
    }
}
