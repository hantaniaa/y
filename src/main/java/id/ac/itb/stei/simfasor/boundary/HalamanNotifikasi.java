package id.ac.itb.stei.simfasor.boundary;

import id.ac.itb.stei.simfasor.controller.NotifikasiController;
import id.ac.itb.stei.simfasor.controller.ReservasiController;
import id.ac.itb.stei.simfasor.model.Notifikasi;
import id.ac.itb.stei.simfasor.util.ScreenManager;
import com.kitfox.svg.app.beans.SVGIcon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;



/**
 * Boundary Class untuk halaman notifikasi pengingat jadwal reservasi.
 */
public class HalamanNotifikasi extends JFrame {
    private static final Color C_BG = new Color(0xFD, 0xFB, 0xF7);
    private static final Color C_DARK = new Color(0x2B, 0x2D, 0x42);
    private static final Color C_BLUE = new Color(0x43, 0x61, 0xEE);
    private static final Color C_PINK = new Color(0xF7, 0x25, 0x85);
    private static final Color C_GREEN = new Color(0x06, 0xD6, 0xA0);
    private static final Color C_YELLOW = new Color(0xFE, 0xE4, 0x40);
    private static final Color C_LAVENDER = new Color(0xE0, 0xE7, 0xFF);
    private static final Color C_PEACH = new Color(0xFF, 0xF1, 0xE6);
    private static final Color C_GRAY = new Color(0xF8, 0xF9, 0xFA);
    private static final Color C_LIGHT_GREEN = new Color(0xD1, 0xFA, 0xE5);
    private static final Color C_LIGHT_PINK = new Color(0xFF, 0xE4, 0xE6);
    private static final Color C_MUTED = new Color(0x6B, 0x72, 0x80);

    private static final String FONT = "Segoe UI";
    private static final String FONT_FAMILY = FONT;
    private static final int SIDEBAR_W = 254;
    private static final int HEADER_H = 74;
    private static final int BORDER_W = 2;

    private final NotifikasiController controller;

    private JTable tabel;
    private DefaultTableModel model;
    private JComboBox<String> filterStatus;
    private JLabel lblInfo;
    private JLabel lblTotal;
    private JLabel lblBelumDibaca;
    private JLabel lblTerjadwal;
    private JLabel lblTerkirim;
    private JLabel lblBadge;
    private Timer timer;

        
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


    public HalamanNotifikasi(NotifikasiController controller) {
        this.controller = controller;
        initFrame();
        buildUI();
        refreshNotifikasi(false);
        startRealtimeChecker();
    }

    public HalamanNotifikasi(ReservasiController reservasiController) {
        this(new NotifikasiController(reservasiController));
    }

    private void initFrame() {
        setTitle("SIMFASOR — Notifikasi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1440, 900);
        setMinimumSize(new Dimension(1100, 720));
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(C_BG);
    }

    private void buildUI() {
        getContentPane().add(buildSidebar(), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(C_BG);
        right.add(buildHeader(), BorderLayout.NORTH);
        right.add(buildContent(), BorderLayout.CENTER);

        getContentPane().add(right, BorderLayout.CENTER);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(SIDEBAR_W, 0));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, BORDER_W, C_DARK));
        sidebar.add(buildLogo(), BorderLayout.NORTH);
        sidebar.add(buildNavigation(), BorderLayout.CENTER);
        sidebar.add(buildUserBox(), BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buildLogo() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(SIDEBAR_W - BORDER_W, 108));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK),
                new EmptyBorder(17, 24, 33, 24)
        ));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);

        JLabel sim = new JLabel("SIMFASOR");
        sim.setFont(new Font(FONT, Font.BOLD, 30));
        sim.setForeground(C_BLUE);

        JLabel dot = new JLabel(" .");
        dot.setFont(new Font(FONT, Font.BOLD, 36));
        dot.setForeground(C_PINK);

        row.add(sim);
        row.add(dot);

        JLabel sub = new JLabel("<html>Sistem Manajemen Fasilitas<br>Olahraga &amp; Reservasi</html>");
        sub.setFont(new Font(FONT, Font.PLAIN, 12));
        sub.setForeground(C_DARK);

        p.add(row);
        p.add(Box.createVerticalStrut(8));
        p.add(sub);

        return p;
    }

    private JPanel buildNavigation() {
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(Color.WHITE);
        nav.setBorder(new EmptyBorder(16, 24, 284, 16));

        String[][] menus = {
            { "Lapangan", "lapangan", "lapangan" },
            { "Penyewa", "penyewa", "penyewa" },
            { "Buat Reservasi", "buat-reservasi", "buat-reservasi" },
            { "Status Reservasi", "status-reservasi", "status-reservasi" },
            { "Riwayat", "riwayat", "riwayat" },
            { "Laporan", "laporan", "laporan" }
        };

        for (String[] m : menus) {
            nav.add(navButton(m[0], m[1], m[2]));
            nav.add(Box.createVerticalStrut(14));
        }

        return nav;
    }

    private JPanel navButton(String label, String screenKey, String icon) {
        JPanel btn = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 14));
        btn.setPreferredSize(new Dimension(222, 48));
        btn.setMaximumSize(new Dimension(222, 48));
        btn.setBackground(Color.WHITE);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel ico = loadIconLabel(icon, 18, 18);

        JLabel text = new JLabel(label);
        text.setFont(new Font(FONT, Font.BOLD, 13));
        text.setForeground(C_DARK);

        btn.add(ico);
        btn.add(text);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(C_GRAY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(Color.WHITE);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                ScreenManager.show(screenKey);
            }
        });

        return btn;
    }

    private JPanel buildUserBox() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 14));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createMatteBorder(BORDER_W, 0, 0, 0, C_DARK));

        JLabel avatar = new RoundLabel("M", C_YELLOW, C_DARK, 38);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel nama = new JLabel("Mafuyu");
        nama.setFont(new Font(FONT, Font.BOLD, 13));
        nama.setForeground(C_DARK);

        JLabel role = new JLabel("Admin");
        role.setFont(new Font(FONT, Font.PLAIN, 11));
        role.setForeground(C_MUTED);

        info.add(nama);
        info.add(role);

        p.add(avatar);
        p.add(info);

        return p;
    }

    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(C_BG);
        h.setPreferredSize(new Dimension(0, HEADER_H));
        h.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK),
                new EmptyBorder(16, 24, 18, 32)
        ));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(buildBellButton());

        h.add(right, BorderLayout.EAST);
        return h;
    }

    private JPanel buildBellButton() {
        JPanel wrap = new JPanel(null);
        wrap.setPreferredSize(new Dimension(52, 42));
        wrap.setOpaque(false);
        wrap.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel bell = loadIconLabel("notifikasi", 20, 20);
        bell.setBounds(0, 0, 37, 37);
        wrap.add(bell);

        lblBadge = new RoundLabel("0", C_PINK, C_DARK, 18);
        lblBadge.setFont(new Font(FONT, Font.BOLD, 9));
        lblBadge.setForeground(Color.WHITE);
        lblBadge.setBounds(27, 0, 18, 18);
        wrap.add(lblBadge);

        wrap.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                refreshNotifikasi(true);
            }
        });

        return wrap;
    }

    private JScrollPane buildContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(C_BG);
        content.setBorder(new EmptyBorder(36, 36, 36, 36));

        JLabel title = new JLabel("Notifikasi Reservasi");
        title.setFont(new Font(FONT, Font.BOLD, 28));
        title.setForeground(C_DARK);

        JLabel subtitle = new JLabel("Pengingat waktu mulai dan akhir sewa lapangan.");
        subtitle.setFont(new Font(FONT, Font.PLAIN, 13));
        subtitle.setForeground(C_MUTED);

        content.add(title);
        content.add(Box.createVerticalStrut(8));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(22));
        content.add(wrap(buildSummaryCards()));
        content.add(Box.createVerticalStrut(20));
        content.add(wrap(buildAlert()));
        content.add(Box.createVerticalStrut(22));
        content.add(wrap(buildFilter()));
        content.add(Box.createVerticalStrut(22));
        content.add(wrap(buildTable()));

        JScrollPane sp = new JScrollPane(content);
        sp.setBorder(null);
        sp.getViewport().setBackground(C_BG);
        sp.getVerticalScrollBar().setUnitIncrement(16);

        return sp;
    }

    private JPanel buildSummaryCards() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0));
        row.setOpaque(false);

        lblTotal = addMetric(row, "Total", C_PEACH);
        lblBelumDibaca = addMetric(row, "Belum Dibaca", C_LIGHT_PINK);
        lblTerjadwal = addMetric(row, "Terjadwal", C_LAVENDER);
        lblTerkirim = addMetric(row, "Terkirim", C_LIGHT_GREEN);

        return row;
    }

    private JLabel addMetric(JPanel row, String label, Color bg) {
        JPanel card = card(bg, 250, 88);

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(16, 18, 12, 18));

        JLabel l = new JLabel(label);
        l.setFont(new Font(FONT, Font.PLAIN, 13));
        l.setForeground(C_MUTED);

        JLabel v = new JLabel("0");
        v.setFont(new Font(FONT, Font.BOLD, 26));
        v.setForeground(C_DARK);

        inner.add(l);
        inner.add(Box.createVerticalStrut(6));
        inner.add(v);

        card.add(inner, BorderLayout.CENTER);
        row.add(card);

        return v;
    }

    private JPanel buildAlert() {
        JPanel alert = card(C_LIGHT_GREEN, 1080, 48);

        JPanel inner = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 14));
        inner.setOpaque(false);

        JLabel ico = loadIconLabel("sukses", 18, 18);
        ico.setForeground(C_GREEN);

        lblInfo = new JLabel("Sistem notifikasi aktif. Klik ikon bel untuk refresh manual.");
        lblInfo.setFont(new Font(FONT, Font.BOLD, 12));
        lblInfo.setForeground(C_DARK);

        inner.add(ico);
        inner.add(lblInfo);

        alert.add(inner, BorderLayout.CENTER);
        return alert;
    }

    private JPanel buildFilter() {
        JPanel filter = card(C_LAVENDER, 1080, 78);

        JPanel inner = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 15));
        inner.setOpaque(false);

        JLabel title = new JLabel("Filter");
        title.setFont(new Font(FONT, Font.BOLD, 16));
        title.setForeground(C_DARK);

        filterStatus = new JComboBox<>(new String[] {
                "Semua Status",
                Notifikasi.STATUS_TERJADWAL,
                Notifikasi.STATUS_TERKIRIM,
                Notifikasi.STATUS_DIBACA,
                Notifikasi.STATUS_DIBATALKAN
        });
        filterStatus.setFont(new Font(FONT, Font.PLAIN, 13));
        filterStatus.setPreferredSize(new Dimension(190, 36));
        filterStatus.addActionListener(e -> loadTable());

        JButton refresh = button("Refresh", C_YELLOW, C_DARK, 92, 36);
        refresh.addActionListener(e -> refreshNotifikasi(true));

        JButton readAll = button("Tandai Semua Dibaca", C_BLUE, Color.WHITE, 170, 36);
        readAll.addActionListener(e -> {
            controller.tandaiSemuaDibaca();
            info("Semua notifikasi terkirim sudah ditandai dibaca.");
            loadTable();
        });

        inner.add(title);
        inner.add(filterStatus);
        inner.add(refresh);
        inner.add(readAll);

        filter.add(inner, BorderLayout.CENTER);
        return filter;
    }

    private JPanel buildTable() {
        JPanel outer = card(Color.WHITE, 1080, 500);

        JPanel inner = new JPanel(new BorderLayout());
        inner.setOpaque(false);
        inner.setBorder(new EmptyBorder(8, 8, 8, 8));

        JLabel title = new JLabel("Daftar Notifikasi");
        title.setFont(new Font(FONT, Font.BOLD, 16));
        title.setForeground(C_DARK);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(C_PEACH);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, BORDER_W, 0, C_DARK),
                new EmptyBorder(8, 14, 8, 14)
        ));
        bar.add(title, BorderLayout.WEST);

        inner.add(bar, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[] { "ID", "NO", "WAKTU KIRIM", "RESERVASI", "PESAN", "STATUS", "AKSI" },
                0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        tabel = new JTable(model);
        tabel.setFont(new Font(FONT, Font.PLAIN, 12));
        tabel.setForeground(C_DARK);
        tabel.setGridColor(C_DARK);
        tabel.setRowHeight(54);
        tabel.setShowGrid(true);
        tabel.setIntercellSpacing(new Dimension(0, 0));
        tabel.setSelectionBackground(C_LAVENDER);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        tabel.getTableHeader().setFont(new Font(FONT, Font.BOLD, 10));
        tabel.getTableHeader().setBackground(C_GRAY);
        tabel.getTableHeader().setForeground(C_DARK);
        tabel.getTableHeader().setPreferredSize(new Dimension(0, 42));

        setColumn(0, 0);
        setColumn(1, 56);
        setColumn(2, 150);
        setColumn(3, 250);
        setColumn(4, 390);
        setColumn(5, 120);
        setColumn(6, 110);

        tabel.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());
        tabel.getColumnModel().getColumn(6).setCellRenderer(new ActionRenderer());

        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tabel.rowAtPoint(e.getPoint());
                int col = tabel.columnAtPoint(e.getPoint());

                if (row >= 0 && col == 6) {
                    showActionDialog(row);
                }
            }
        });

        inner.add(new JScrollPane(tabel), BorderLayout.CENTER);
        outer.add(inner, BorderLayout.CENTER);

        return outer;
    }

    private void setColumn(int i, int width) {
        TableColumn c = tabel.getColumnModel().getColumn(i);
        c.setMinWidth(width);
        c.setPreferredWidth(width);
        c.setMaxWidth(width == 0 ? 0 : width + 40);
    }

    private void refreshNotifikasi(boolean showPopup) {
        List<Notifikasi> sent = controller.kirimNotifikasiPengingat();

        if (showPopup && !sent.isEmpty()) {
            showPopup(sent);
        } else if (showPopup) {
            info("Tidak ada notifikasi baru saat ini.");
        }

        loadTable();
    }

    public void tampilkanPopUpNotifikasi() {
        showPopup(controller.kirimNotifikasiPengingat());
        loadTable();
    }

    private void showPopup(List<Notifikasi> list) {
        if (list == null || list.isEmpty()) {
            return;
        }

        StringBuilder msg = new StringBuilder();

        for (Notifikasi n : list) {
            msg.append("• ").append(n.getIsiPesan()).append("\n\n");
        }

        JOptionPane.showMessageDialog(
                this,
                msg.toString(),
                "Notifikasi Reservasi",
                JOptionPane.INFORMATION_MESSAGE
        );

        info(list.size() + " notifikasi baru berhasil dikirim.");
    }

    private void loadTable() {
        model.setRowCount(0);

        String status = filterStatus == null ? "Semua Status" : String.valueOf(filterStatus.getSelectedItem());
        int no = 1;

        for (Notifikasi n : controller.getDaftarNotifikasi(status)) {
            model.addRow(new Object[] {
                    n.getIdNotifikasi(),
                    no++,
                    n.getWaktuKirimFormatted(),
                    n.getRingkasanReservasi(),
                    n.getIsiPesan(),
                    n.getStatusNotifikasi(),
                    "Baca / Hapus"
            });
        }

        updateStats();
    }

    private void updateStats() {
        int total = controller.getDaftarNotifikasi().size();
        int belum = controller.getJumlahBelumDibaca();

        lblTotal.setText(String.valueOf(total));
        lblBelumDibaca.setText(String.valueOf(belum));
        lblTerjadwal.setText(String.valueOf(controller.getJumlahTerjadwal()));
        lblTerkirim.setText(String.valueOf(controller.getJumlahTerkirim()));

        lblBadge.setText(String.valueOf(Math.min(belum, 99)));
        lblBadge.setVisible(belum > 0);
    }

    private void showActionDialog(int row) {
        String id = String.valueOf(model.getValueAt(row, 0));
        Object[] opts = { "Tandai Dibaca", "Hapus", "Batal" };

        int pick = JOptionPane.showOptionDialog(
                this,
                "Pilih aksi untuk notifikasi " + id,
                "Aksi Notifikasi",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opts,
                opts[0]
        );

        if (pick == 0 && controller.tandaiDibaca(id)) {
            info("Notifikasi " + id + " ditandai dibaca.");
        }

        if (pick == 1 && controller.hapusNotifikasi(id)) {
            info("Notifikasi " + id + " dihapus.");
        }

        loadTable();
    }

    private void startRealtimeChecker() {
        timer = new Timer(60_000, e -> refreshNotifikasi(true));
        timer.start();
    }

    private void info(String text) {
        if (lblInfo != null) {
            lblInfo.setText(text);
        }
    }

    private JPanel wrap(JPanel inner) {
        JPanel w = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        w.setOpaque(false);
        w.setAlignmentX(Component.LEFT_ALIGNMENT);
        w.add(inner);
        return w;
    }

    private JPanel card(Color bg, int w, int h) {
        JPanel p = new ShadowPanel(bg);
        p.setLayout(new BorderLayout());
        p.setPreferredSize(new Dimension(w, h));
        p.setMaximumSize(new Dimension(w, h));
        p.setMinimumSize(new Dimension(w, h));
        return p;
    }

    private JButton button(String text, Color bg, Color fg, int w, int h) {
        JButton b = new NeoButton(text, bg, fg);
        b.setPreferredSize(new Dimension(w, h));
        return b;
    }

    private class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object val,
                boolean sel,
                boolean foc,
                int row,
                int col
        ) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(table, val, sel, foc, row, col);
            String s = val == null ? "" : val.toString();

            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setFont(new Font(FONT, Font.BOLD, 11));
            l.setForeground(C_DARK);
            l.setOpaque(true);

            if (Notifikasi.STATUS_DIBACA.equals(s)) {
                l.setBackground(C_LIGHT_GREEN);
            } else if (Notifikasi.STATUS_TERKIRIM.equals(s)) {
                l.setBackground(C_YELLOW);
            } else if (Notifikasi.STATUS_DIBATALKAN.equals(s)) {
                l.setBackground(C_LIGHT_PINK);
            } else {
                l.setBackground(C_LAVENDER);
            }

            return l;
        }
    }

    private class ActionRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object val,
                boolean sel,
                boolean foc,
                int row,
                int col
        ) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(table, val, sel, foc, row, col);

            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setFont(new Font(FONT, Font.BOLD, 12));
            l.setForeground(C_DARK);
            l.setBackground(C_YELLOW);
            l.setOpaque(true);

            return l;
        }
    }

    private static class ShadowPanel extends JPanel {
        private final Color bg;

        ShadowPanel(Color bg) {
            this.bg = bg;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(C_DARK);
            g2.fillRoundRect(4, 4, getWidth() - 5, getHeight() - 5, 14, 14);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 5, getHeight() - 5, 14, 14);
            g2.setColor(C_DARK);
            g2.setStroke(new BasicStroke(BORDER_W));
            g2.drawRoundRect(0, 0, getWidth() - 6, getHeight() - 6, 14, 14);
            g2.dispose();

            super.paintComponent(g);
        }
    }

    private static class RoundLabel extends JLabel {
        private final Color bg;
        private final Color border;

        RoundLabel(String text, Color bg, Color border, int size) {
            super(text, SwingConstants.CENTER);
            this.bg = bg;
            this.border = border;

            setPreferredSize(new Dimension(size, size));
            setFont(new Font(FONT, Font.BOLD, Math.max(9, size / 3)));
            setForeground(C_DARK);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(border);
            g2.fillOval(2, 2, getWidth() - 3, getHeight() - 3);
            g2.setColor(bg);
            g2.fillOval(0, 0, getWidth() - 3, getHeight() - 3);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(BORDER_W));
            g2.drawOval(0, 0, getWidth() - 4, getHeight() - 4);
            g2.dispose();

            super.paintComponent(g);
        }
    }

    private static class NeoButton extends JButton {
        private final Color bg;

        NeoButton(String text, Color bg, Color fg) {
            super(text);
            this.bg = bg;

            setForeground(fg);
            setFont(new Font(FONT, Font.BOLD, 12));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(C_DARK);
            g2.fillRoundRect(2, 2, getWidth() - 3, getHeight() - 3, 10, 10);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 3, 10, 10);
            g2.setColor(C_DARK);
            g2.setStroke(new BasicStroke(BORDER_W));
            g2.drawRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 10, 10);
            g2.dispose();

            super.paintComponent(g);
        }
    }
}
