package view;

import controller.KontrolAutentikasi;
import controller.KontrolKeuangan;
import exception.KeuanganException;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class JendelaUtama extends JFrame {
    private static final String[] DAFTAR_MENU = {
        "Dashboard", "Dompet", "Kategori", "Transaksi", "Anggaran", "Target Tabungan", "Laporan"
    };

    private final KontrolKeuangan kontrol;
    private final CardLayout susunanKartu = new CardLayout();
    private final JPanel isi = new JPanel(susunanKartu);
    private final Map<String, ItemMenu> menu = new LinkedHashMap<>();
    private final PanelDashboard dashboard;
    private final PanelDompet panelDompet;
    private final PanelKategori panelKategori;
    private final PanelTransaksi panelTransaksi;
    private final PanelAnggaran panelAnggaran;
    private final PanelTarget panelTarget;
    private final PanelLaporan panelLaporan;

    public JendelaUtama(KontrolKeuangan kontrol) {
        super("SIPENA, Sistem Informasi Pencatatan Keuangan");
        this.kontrol = kontrol;
        setIconImage(Gaya.ikon());
        this.dashboard = new PanelDashboard(kontrol);
        this.panelDompet = new PanelDompet(kontrol);
        this.panelKategori = new PanelKategori(kontrol);
        this.panelTransaksi = new PanelTransaksi(kontrol);
        this.panelAnggaran = new PanelAnggaran(kontrol);
        this.panelTarget = new PanelTarget(kontrol);
        this.panelLaporan = new PanelLaporan(kontrol);

        isi.setBackground(Tema.LATAR);
        isi.add(dashboard, "Dashboard");
        isi.add(panelDompet, "Dompet");
        isi.add(panelKategori, "Kategori");
        isi.add(panelTransaksi, "Transaksi");
        isi.add(panelAnggaran, "Anggaran");
        isi.add(panelTarget, "Target Tabungan");
        isi.add(panelLaporan, "Laporan");

        setLayout(new BorderLayout());
        add(buatSidebar(), BorderLayout.WEST);
        add(isi, BorderLayout.CENTER);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 720);
        setMinimumSize(new Dimension(1080, 620));
        setLocationRelativeTo(null);
        tampilkan("Dashboard");
    }

    private JPanel buatSidebar() {
    JPanel sisi = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Tema.SIDEBAR);
            g2.fillRect(0, 0, getWidth(), getHeight());
            // butter pucat dan transparan di kanan atas, lime di kiri bawah (serasi dengan login)
            g2.setColor(new Color(0xF3, 0xE6, 0xA8, 55));
            g2.fillOval(getWidth() - 90, -45, 130, 130);
            g2.setColor(new Color(0xC6, 0xF3, 0x5B, 230));
            g2.fillOval(-45, getHeight() - 75, 110, 110);
            g2.dispose();
        }
    };
    sisi.setLayout(new BoxLayout(sisi, BoxLayout.Y_AXIS));
    sisi.setPreferredSize(new Dimension(250, 0));
    sisi.setBorder(BorderFactory.createEmptyBorder(24, 14, 16, 14));

    // nama aplikasi dan kepanjangannya
    JPanel merek = new JPanel();
    merek.setOpaque(false);
    merek.setLayout(new BoxLayout(merek, BoxLayout.Y_AXIS));
    merek.setAlignmentX(Component.LEFT_ALIGNMENT);
    merek.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

    JLabel namaAplikasi = Tema.label("SIPENA", Tema.FONT.deriveFont(Font.BOLD, 26f), Color.WHITE);
    namaAplikasi.setAlignmentX(Component.LEFT_ALIGNMENT);
    JLabel kepanjangan = Tema.label(
            "<html>Sistem Informasi<br>Pencatatan Keuangan</html>",
            Tema.FONT_KECIL, new Color(0xA7D8D0));
    kepanjangan.setAlignmentX(Component.LEFT_ALIGNMENT);

    merek.add(namaAplikasi);
    merek.add(Box.createVerticalStrut(2));
    merek.add(kepanjangan);
    sisi.add(merek);
    sisi.add(Box.createVerticalStrut(28));

    for (String nama : DAFTAR_MENU) {
        ItemMenu item = new ItemMenu(nama);
        item.addActionListener(e -> tampilkan(nama));
        menu.put(nama, item);
        sisi.add(item);
        sisi.add(Box.createVerticalStrut(4));
    }
    sisi.add(Box.createVerticalGlue());
    sisi.add(buatKartuPengguna());
    return sisi;
}
    /** Kartu pengguna di dasar sidebar: avatar inisial, nama, username, dan tombol Keluar. */
    private JPanel buatKartuPengguna() {
        String nama = kontrol.getPengguna().getNamaLengkap();
        String inisial = (nama == null || nama.trim().isEmpty())
                ? "?" : nama.trim().substring(0, 1).toUpperCase();

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.add(Tema.label(nama, Tema.FONT_TEBAL, Color.WHITE));
        teks.add(Tema.label("@" + kontrol.getPengguna().getUsername(),
                Tema.FONT_KECIL, new Color(0xA7D8D0)));

        JButton keluar = new JButton("Keluar");
        keluar.setFont(Tema.FONT_KECIL.deriveFont(Font.BOLD));
        keluar.setForeground(Tema.LIME);
        keluar.setContentAreaFilled(false);
        keluar.setBorderPainted(false);
        keluar.setFocusPainted(false);
        keluar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        keluar.addActionListener(e -> aksiKeluar());

        JPanel kartu = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Tema.SIDEBAR_KARTU);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
            }
        };
        kartu.setOpaque(false);
        kartu.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 6));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        kartu.add(new JLabel(new Avatar(inisial)), BorderLayout.WEST);
        kartu.add(teks, BorderLayout.CENTER);
        kartu.add(keluar, BorderLayout.EAST);
        return kartu;
    }

    private void tampilkan(String nama) {
        susunanKartu.show(isi, nama);
        menu.forEach((kunci, item) -> item.setAktif(kunci.equals(nama)));
        switch (nama) {
            case "Dashboard":
                dashboard.muat();
                break;
            case "Dompet":
                panelDompet.muat();
                break;
            case "Kategori":
                panelKategori.muat();
                break;
            case "Transaksi":
                panelTransaksi.muat();
                break;
            case "Anggaran":
                panelAnggaran.muat();
                break;
            case "Target Tabungan":
                panelTarget.muat();
                break;
            case "Laporan":
                panelLaporan.muat();
                break;
            default:
                break;
        }
    }

    private void aksiKeluar() {
        try {
            new JendelaLogin(new KontrolAutentikasi()).setVisible(true);
            dispose();
        } catch (KeuanganException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Tidak dapat keluar",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Avatar bulat lime berisi huruf pertama nama pengguna. */
    private static class Avatar implements Icon {
        private static final int UKURAN = 34;
        private final String inisial;

        Avatar(String inisial) {
            this.inisial = inisial;
        }

        @Override
        public int getIconWidth() {
            return UKURAN;
        }

        @Override
        public int getIconHeight() {
            return UKURAN;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.translate(x, y);
            g2.setColor(Tema.LIME);
            g2.fillOval(0, 0, UKURAN, UKURAN);
            g2.setColor(Tema.SIDEBAR);
            g2.setFont(Tema.FONT.deriveFont(Font.BOLD, 16f));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(inisial, (UKURAN - fm.stringWidth(inisial)) / 2,
                    (UKURAN - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /** Item menu: titik lime di depan, dan pil teal penuh saat aktif. */
    private static class ItemMenu extends JButton {
        private static final Color WARNA_TEKS = new Color(0xDDEFEA);
        private boolean aktif;

        ItemMenu(String teks) {
            super(teks);
            setFont(Tema.FONT.deriveFont(Font.BOLD, 14f));
            setForeground(WARNA_TEKS);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(11, 22, 11, 12));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        }

        void setAktif(boolean aktif) {
            this.aktif = aktif;
            setForeground(aktif ? Tema.SIDEBAR : WARNA_TEKS);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int tinggi = getHeight();
            if (aktif) {
                g2.setColor(Tema.PIL_AKTIF);
                g2.fillRoundRect(0, 0, getWidth(), tinggi, tinggi, tinggi);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillRoundRect(0, 0, getWidth(), tinggi, tinggi, tinggi);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}