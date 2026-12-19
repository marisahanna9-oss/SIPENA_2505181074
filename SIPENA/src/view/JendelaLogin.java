package view;

import controller.KontrolAutentikasi;
import controller.KontrolKeuangan;
import exception.KeuanganException;
import model.Pengguna;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

// [ATRIBUSI AI] Kerangka Jendela Login dibuat dengan bantuan Claude (Anthropic). View ini hanya
// menampilkan; pemeriksaan akun dikerjakan KontrolAutentikasi.
public class JendelaLogin extends JFrame {
    private final KontrolAutentikasi kontrol;
    private final JTextField isiUsername = new JTextField();
    private final JPasswordField isiSandi = new JPasswordField();
    private final Tema.Tombol tombolMasuk = new Tema.Tombol("Masuk", Tema.AKSEN_GELAP);
    private final TombolGaris tombolDaftar = new TombolGaris("Daftar akun baru");
    private final JLabel labelStatus = Tema.label(" ", Tema.FONT_KECIL, Tema.TEKS_PUDAR);

    public JendelaLogin(KontrolAutentikasi kontrol) {
        super("SIPENA, Masuk");
        this.kontrol = kontrol;
        setIconImage(Gaya.ikon());
        setLayout(new GridLayout(1, 2));
        add(buatPanelMerek());
        add(buatPanelForm());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 480);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private static <T extends JComponent> T rata(T komponen) {
        komponen.setAlignmentX(Component.LEFT_ALIGNMENT);
        return komponen;
    }

    private JPanel buatPanelMerek() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Tema.SIDEBAR);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // butter pucat dan transparan di kanan atas (otomatis terpotong di tepi panel)
                g2.setColor(new Color(0xF3, 0xE6, 0xA8, 70));
                g2.fillOval(getWidth() - 100, -50, 150, 150);
                // lime di kiri bawah
                g2.setColor(new Color(0xC6, 0xF3, 0x5B, 230));
                g2.fillOval(-45, getHeight() - 85, 130, 130);
                g2.dispose();
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(32, 36, 32, 24));

        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        baris.setOpaque(false);
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        baris.add(Tema.label("SIPENA", Tema.FONT.deriveFont(Font.BOLD, 34f), Color.WHITE));
        p.add(Box.createVerticalGlue());
        p.add(baris);
        p.add(Box.createVerticalStrut(6));
        p.add(rata(Tema.label("Sistem Informasi Pencatatan Keuangan", Tema.FONT_KECIL,
                new Color(0xA7D8D0))));
        p.add(Box.createVerticalStrut(22));
        p.add(rata(Tema.label("Catat uang,", Tema.FONT.deriveFont(Font.BOLD, 28f), Color.WHITE)));
        p.add(new Sorot("tanpa ribet."));
        p.add(Box.createVerticalStrut(22));
        p.add(new Pil(1, "Catat harian"));
        p.add(Box.createVerticalStrut(8));
        p.add(new Pil(2, "Pantau anggaran dan target"));
        p.add(Box.createVerticalStrut(8));
        p.add(new Pil(3, "Laporan bulanan"));
        p.add(Box.createVerticalGlue());
        return p;
    }

    /** Teks dengan latar lime membulat (penekanan pada slogan). */
    private static class Sorot extends JLabel {
        Sorot(String teks) {
            super(teks);
            setFont(Tema.FONT.deriveFont(Font.BOLD, 28f));
            setForeground(Tema.SIDEBAR);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 2, 10));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Tema.LIME);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Baris fitur berbentuk pil hijau dengan ikon bulat butter pucat. */
    private static class Pil extends JLabel {
        Pil(int jenis, String teks) {
            super(teks);
            setIcon(new Ikon(jenis));
            setIconTextGap(10);
            setFont(Tema.FONT);
            setForeground(Color.WHITE);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 18));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Tema.SIDEBAR_KARTU);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Ikon fitur: 1 tambah, 2 target, 3 grafik. Bulat butter pucat dengan gambar gelap. */
    private static class Ikon implements Icon {
        private final int jenis;

        Ikon(int jenis) {
            this.jenis = jenis;
        }

        @Override
        public int getIconWidth() {
            return 28;
        }

        @Override
        public int getIconHeight() {
            return 28;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            g2.setColor(Tema.BUTTER_PUDAR);
            g2.fillOval(0, 0, 28, 28);
            g2.setColor(Tema.SIDEBAR);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (jenis == 1) {
                g2.drawLine(14, 8, 14, 20);
                g2.drawLine(8, 14, 20, 14);
            } else if (jenis == 2) {
                g2.drawOval(8, 8, 12, 12);
                g2.fillOval(12, 12, 4, 4);
            } else {
                g2.drawLine(9, 19, 9, 15);
                g2.drawLine(14, 19, 14, 9);
                g2.drawLine(19, 19, 19, 12);
            }
            g2.dispose();
        }
    }

    /** Tombol sekunder: latar terang, garis abu, teks hijau. */
    private static class TombolGaris extends JButton {
        TombolGaris(String teks) {
            super(teks);
            setFont(Tema.FONT_TEBAL);
            setForeground(Tema.AKSEN_GELAP);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (getModel().isRollover()) {
                g2.setColor(new Color(0xE6F4F1));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            g2.setColor(new Color(0xCBD5D1));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private JPanel buatPanelForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Tema.LATAR_LOGIN);
        p.setBorder(BorderFactory.createEmptyBorder(30, 44, 30, 44));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridy = 0;
        g.insets = new Insets(0, 0, 4, 0);
        p.add(Tema.label("Selamat datang", Tema.FONT_JUDUL, Tema.TEKS), g);
        g.gridy = 1;
        g.insets = new Insets(0, 0, 22, 0);
        p.add(Tema.label("Masuk untuk mengelola keuanganmu", Tema.FONT, Tema.TEKS_PUDAR), g);
        g.gridy = 2;
        g.insets = new Insets(0, 0, 4, 0);
        p.add(Tema.label("Username", Tema.FONT_TEBAL, Tema.TEKS), g);
        g.gridy = 3;
        g.insets = new Insets(0, 0, 12, 0);
        p.add(ModernUI.bungkus(isiUsername), g);
        g.gridy = 4;
        g.insets = new Insets(0, 0, 4, 0);
        p.add(Tema.label("Kata sandi", Tema.FONT_TEBAL, Tema.TEKS), g);
        g.gridy = 5;
        g.insets = new Insets(0, 0, 18, 0);
        p.add(ModernUI.bungkus(isiSandi), g);
        g.gridy = 6;
        g.insets = new Insets(0, 0, 8, 0);
        p.add(tombolMasuk, g);
        g.gridy = 7;
        p.add(tombolDaftar, g);
        g.gridy = 8;
        g.insets = new Insets(8, 0, 0, 0);
        labelStatus.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(labelStatus, g);

        tombolMasuk.addActionListener(e -> aksiMasuk());
        tombolDaftar.addActionListener(e -> aksiDaftar());
        getRootPane().setDefaultButton(tombolMasuk); // tombol Enter = Masuk
        return p;
    }

    private void aksiMasuk() {
        final String username = isiUsername.getText();
        final char[] sandi = isiSandi.getPassword();
        tombolMasuk.setEnabled(false);
        labelStatus.setText("Memeriksa...");

        new SwingWorker<Pengguna, Void>() {
            @Override
            protected Pengguna doInBackground() throws Exception {
                // berjalan di thread latar belakang: JANGAN sentuh komponen Swing di sini
                return kontrol.masuk(username, sandi);
            }

            @Override
            protected void done() {
                // otomatis kembali ke Event Dispatch Thread, aman memperbarui tampilan
                Arrays.fill(sandi, ' ');
                tombolMasuk.setEnabled(true);
                labelStatus.setText(" ");
                try {
                    bukaJendelaUtama(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    tampilkanGalat(pesanDari(e));
                    isiSandi.setText("");
                }
            }
        }.execute();
    }

    private void aksiDaftar() {
        JTextField nama = new JTextField(24);
        JTextField user = new JTextField(24);
        JPasswordField sandi = new JPasswordField(24);
        JPasswordField ulang = new JPasswordField(24);

        if (!ModernUI.tampilkanForm(this, "Daftar Akun Baru",
                "Buat akun untuk mulai mencatat keuanganmu.", "Daftar",
                new String[]{"Nama lengkap", "Username (huruf, angka, garis bawah)",
                    "Kata sandi (minimal 6 karakter)", "Ulangi kata sandi"},
                new JComponent[]{nama, user, sandi, ulang})) {
            return;
        }
        char[] s = sandi.getPassword();
        char[] u = ulang.getPassword();
        try {
            kontrol.daftar(nama.getText(), user.getText(), s, u);
            JOptionPane.showMessageDialog(this, "Akun berhasil dibuat. Silakan masuk.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            isiUsername.setText(user.getText().trim());
            isiSandi.requestFocus();
        } catch (KeuanganException e) {
            tampilkanGalat(e.getMessage());
        } finally {
            Arrays.fill(s, ' ');
            Arrays.fill(u, ' ');
        }
    }

    private void bukaJendelaUtama(Pengguna pengguna) {
        try {
            KontrolKeuangan kontrolKeuangan = new KontrolKeuangan(pengguna);
            new JendelaUtama(kontrolKeuangan).setVisible(true);
            dispose();
        } catch (KeuanganException e) {
            tampilkanGalat(e.getMessage());
        }
    }

    private String pesanDari(ExecutionException e) {
        Throwable sebab = e.getCause();
        if (sebab instanceof KeuanganException) {
            return sebab.getMessage();
        }
        return "Terjadi kesalahan yang tidak terduga. Silakan coba lagi.";
    }

    private void tampilkanGalat(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Tidak dapat melanjutkan",
                JOptionPane.WARNING_MESSAGE);
    }
}