package view;

import controller.KontrolAutentikasi;
import controller.KontrolKeuangan;
import exception.KeuanganException;
import model.Pengguna;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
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
public class JendelaLogin extends JFrame {
    private final KontrolAutentikasi kontrol;
    private final JTextField isiUsername = new JTextField();
    private final JPasswordField isiSandi = new JPasswordField();
    private final Tema.Tombol tombolMasuk = new Tema.Tombol("Masuk", Tema.AKSEN_GELAP);
    private final Tema.Tombol tombolDaftar = new Tema.Tombol("Daftar akun baru", new Color(0x64748B));
    private final JLabel labelStatus = Tema.label(" ", Tema.FONT_KECIL, Tema.TEKS_PUDAR);

    public JendelaLogin(KontrolAutentikasi kontrol) {
        super("SIPENA, Masuk");
        this.kontrol = kontrol;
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
        JPanel p = new JPanel();
        p.setBackground(Tema.SIDEBAR);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        p.add(Box.createVerticalGlue());
        p.add(rata(Tema.label("SIPENA", Tema.FONT.deriveFont(Font.BOLD, 40f), Color.WHITE)));
        p.add(Box.createVerticalStrut(6));
        p.add(rata(Tema.label("Sistem Informasi Pencatatan Keuangan", Tema.FONT, new Color(0xA7D8D0))));
        p.add(Box.createVerticalStrut(32));
        p.add(rata(Tema.label("Catat pemasukan dan pengeluaran harian", Tema.FONT, Color.WHITE)));
        p.add(Box.createVerticalStrut(8));
        p.add(rata(Tema.label("Pantau anggaran dan target tabungan", Tema.FONT, Color.WHITE)));
        p.add(Box.createVerticalStrut(8));
        p.add(rata(Tema.label("Lihat laporan bulanan dengan mudah", Tema.FONT, Color.WHITE)));
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buatPanelForm() {
        Tema.gayaiField(isiUsername);
        Tema.gayaiField(isiSandi);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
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
        p.add(isiUsername, g);
        g.gridy = 4;
        g.insets = new Insets(0, 0, 4, 0);
        p.add(Tema.label("Kata sandi", Tema.FONT_TEBAL, Tema.TEKS), g);
        g.gridy = 5;
        g.insets = new Insets(0, 0, 18, 0);
        p.add(isiSandi, g);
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
        JTextField nama = new JTextField(20);
        JTextField user = new JTextField(20);
        JPasswordField sandi = new JPasswordField(20);
        JPasswordField ulang = new JPasswordField(20);
        Tema.gayaiField(nama);
        Tema.gayaiField(user);
        Tema.gayaiField(sandi);
        Tema.gayaiField(ulang);

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(Tema.label("Nama lengkap", Tema.FONT_TEBAL, Tema.TEKS));
        panel.add(nama);
        panel.add(Tema.label("Username (huruf, angka, garis bawah)", Tema.FONT_TEBAL, Tema.TEKS));
        panel.add(user);
        panel.add(Tema.label("Kata sandi (minimal 6 karakter)", Tema.FONT_TEBAL, Tema.TEKS));
        panel.add(sandi);
        panel.add(Tema.label("Ulangi kata sandi", Tema.FONT_TEBAL, Tema.TEKS));
        panel.add(ulang);

        int pilihan = JOptionPane.showConfirmDialog(this, panel, "Daftar Akun Baru",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (pilihan != JOptionPane.OK_OPTION) {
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