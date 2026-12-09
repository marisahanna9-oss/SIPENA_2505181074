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
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// [ATRIBUSI AI] Kerangka JendelaUtama (menu samping, CardLayout untuk berpindah layar)
// dibuat dengan bantuan Claude (Anthropic).
public class JendelaUtama extends JFrame {
    private static final String[] DAFTAR_MENU = {
        "Dashboard", "Dompet", "Kategori", "Transaksi", "Anggaran", "Target Tabungan", "Laporan"
    };

    private static final Set<String> SUDAH_ADA =
            Set.of("Dashboard", "Dompet", "Kategori", "Transaksi");

    private final KontrolKeuangan kontrol;
    private final CardLayout susunanKartu = new CardLayout();
    private final JPanel isi = new JPanel(susunanKartu);
    private final Map<String, ItemMenu> menu = new LinkedHashMap<>();
    private final PanelDashboard dashboard;
    private final PanelDompet panelDompet;
    private final PanelKategori panelKategori;
    private final PanelTransaksi panelTransaksi;

    public JendelaUtama(KontrolKeuangan kontrol) {
        super("SIPENA, Sistem Informasi Pencatatan Keuangan");
        this.kontrol = kontrol;
        this.dashboard = new PanelDashboard(kontrol);
        this.panelDompet = new PanelDompet(kontrol);
        this.panelKategori = new PanelKategori(kontrol);
        this.panelTransaksi = new PanelTransaksi(kontrol);

        isi.setBackground(Tema.LATAR);
        isi.add(dashboard, "Dashboard");
        isi.add(panelDompet, "Dompet");
        isi.add(panelKategori, "Kategori");
        isi.add(panelTransaksi, "Transaksi");
        for (String nama : DAFTAR_MENU) {
            if (!SUDAH_ADA.contains(nama)) {
                isi.add(panelSegera(nama), nama);
            }
        }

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
        JPanel sisi = new JPanel();
        sisi.setLayout(new BoxLayout(sisi, BoxLayout.Y_AXIS));
        sisi.setBackground(Tema.SIDEBAR);
        sisi.setPreferredSize(new Dimension(240, 0));
        sisi.setBorder(BorderFactory.createEmptyBorder(24, 14, 20, 14));

        JLabel merek = Tema.label("SIPENA", Tema.FONT.deriveFont(Font.BOLD, 26f), Color.WHITE);
        merek.setAlignmentX(Component.LEFT_ALIGNMENT);
        merek.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        JLabel slogan = Tema.label("Catatan keuangan pribadi", Tema.FONT_KECIL, new Color(0xA7D8D0));
        slogan.setAlignmentX(Component.LEFT_ALIGNMENT);
        slogan.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        sisi.add(merek);
        sisi.add(slogan);
        sisi.add(Box.createVerticalStrut(28));

        for (String nama : DAFTAR_MENU) {
            ItemMenu item = new ItemMenu(nama);
            item.addActionListener(e -> tampilkan(nama));
            menu.put(nama, item);
            sisi.add(item);
            sisi.add(Box.createVerticalStrut(4));
        }
        sisi.add(Box.createVerticalGlue());

        JLabel labelNama = Tema.label(kontrol.getPengguna().getNamaLengkap(), Tema.FONT_TEBAL, Color.WHITE);
        labelNama.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelNama.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        JLabel labelUser = Tema.label("@" + kontrol.getPengguna().getUsername(),
                Tema.FONT_KECIL, new Color(0xA7D8D0));
        labelUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelUser.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        Tema.Tombol keluar = new Tema.Tombol("Keluar", new Color(0x3B5F5A));
        keluar.setAlignmentX(Component.LEFT_ALIGNMENT);
        keluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        keluar.addActionListener(e -> aksiKeluar());

        sisi.add(labelNama);
        sisi.add(labelUser);
        sisi.add(Box.createVerticalStrut(12));
        sisi.add(keluar);
        return sisi;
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
            default:
                break;
        }
    }

    private JPanel panelSegera(String nama) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Tema.LATAR);
        p.add(Tema.label(nama + " (segera dibuat)", Tema.FONT_JUDUL, Tema.TEKS_PUDAR));
        return p;
    }

    private void aksiKeluar() {
        int jawab = JOptionPane.showConfirmDialog(this, "Keluar dari akun ini?", "Keluar",
                JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            new JendelaLogin(new KontrolAutentikasi()).setVisible(true);
            dispose();
        } catch (KeuanganException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Tidak dapat keluar",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private static class ItemMenu extends JButton {
        private static final Color WARNA_TEKS = new Color(0xCFE5E1);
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
            setForeground(aktif ? Color.WHITE : WARNA_TEKS);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (aktif) {
                g2.setColor(Tema.SIDEBAR_AKTIF);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(Tema.AKSEN);
                g2.fillRoundRect(0, 8, 4, getHeight() - 16, 4, 4);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(0x173B37));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}