package view;

import exception.DataTidakValidException;
import exception.KeuanganException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Scrollable;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

// [ATRIBUSI AI] Kerangka PanelCrud (kelas dasar generic untuk layar bertabel dengan
// pencarian dan tambah/ubah/hapus) dibuat dengan bantuan Claude (Anthropic).
// Alasan memakai kelas dasar: Dompet, Kategori, Transaksi, dan layar lain memiliki
// kerangka yang sama; yang berbeda hanya kolom dan isi formulirnya.

// POLA: Template Method.
// ALASAN: Layar Dompet, Kategori, Transaksi, Anggaran, dan Target Tabungan punya kerangka
// yang sama: memuat data di latar belakang, mencari, dan tombol tambah, ubah, hapus. Urutan
// langkah itu ditulis sekali di kelas dasar, sedangkan langkah yang berbeda (ambilData,
// barisUntuk, formulir) diserahkan ke kelas turunan lewat method abstract. Dengan begitu
// perbaikan di kerangka langsung berlaku di semua layar.
// KEMUNGKINAN NYATA: (1) Menambah layar baru, misalnya Utang, cukup menulis satu kelas
// turunan. (2) Mengganti cara memuat data, misalnya menambah penanda pemuatan atau
// halaman, cukup diubah di PanelCrud.
// TAMBAHAN: layar turunan boleh memilih tampilan kartu (bukan tabel) dengan menimpa
// modeKartu() dan isiKartu(). Pencarian, tombol, dan pemuatan data tetap memakai kerangka ini.
public abstract class PanelCrud<T> extends JPanel {
    interface Aksi {
        void jalankan() throws KeuanganException;
    }

    /** Satu kartu usulan bergaris putus-putus: teks di dalam kartu dan aksi saat diklik. */
    protected static final class Usulan {
        final String teks;
        final Runnable aksi;

        Usulan(String teks, Runnable aksi) {
            this.teks = teks;
            this.aksi = aksi;
        }
    }

    private final DefaultTableModel model;
    private final JTable tabel;
    private final JTextField isiCari = new ModernUI.KotakCari("Cari data...");
    private final JLabel labelStatus = Tema.label(" ", Tema.FONT_KECIL, Tema.TEKS_PUDAR);
    private final JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final JPanel wadahKartu = new JPanel();
    private final List<KartuPilih> daftarKartu = new ArrayList<>();
    private final JPanel atas = new JPanel(new BorderLayout(0, 14));
    private int indeksPilih = -1;
    private List<T> semua = new ArrayList<>();
    private List<T> tampil = new ArrayList<>();

    protected PanelCrud(String judul, String keterangan, String[] kolom) {
        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolomKe) {
                return false;
            }
        };
        tabel = new JTable(model);
        Tema.gayaiTabel(tabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        setLayout(new BorderLayout(0, 16));
        setBackground(Tema.LATAR);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel teksJudul = new JPanel(new BorderLayout());
        teksJudul.setOpaque(false);
        teksJudul.add(Tema.label(judul, Tema.FONT_JUDUL, Tema.TEKS), BorderLayout.NORTH);
        teksJudul.add(Tema.label(keterangan, Tema.FONT, Tema.TEKS_PUDAR), BorderLayout.CENTER);

        isiCari.setPreferredSize(new Dimension(220, 40));
        isiCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                terapkanFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                terapkanFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                terapkanFilter();
            }
        });

        Tema.Tombol tombolTambah = new Tema.Tombol("+ Tambah", Tema.AKSEN_GELAP);
        Tema.Tombol tombolUbah = new Tema.Tombol("Ubah", new Color(0x64748B));
        Tema.Tombol tombolHapus = new Tema.Tombol("Hapus", Tema.KELUAR);
        tombolTambah.addActionListener(e -> aksiTambah());
        tombolUbah.addActionListener(e -> {
            T item = terpilih();
            if (item != null) {
                aksiUbah(item);
            }
        });
        tombolHapus.addActionListener(e -> {
            T item = terpilih();
            if (item != null && konfirmasiHapus(item)) {
                aksiHapus(item);
            }
        });

        kiri.setOpaque(false);
        kiri.add(isiCari);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        kanan.add(tombolTambah);
        kanan.add(tombolUbah);
        kanan.add(tombolHapus);
        JPanel alat = new JPanel(new BorderLayout());
        alat.setOpaque(false);
        alat.add(kiri, BorderLayout.WEST);
        alat.add(kanan, BorderLayout.EAST);

        atas.setOpaque(false);
        atas.add(teksJudul, BorderLayout.NORTH);
        atas.add(alat, BorderLayout.SOUTH);

        JComponent isiUtama;
        if (modeKartu()) {
            wadahKartu.setLayout(new GridLayout(0, Math.max(1, kolomKartu()), 14, 14));
            wadahKartu.setOpaque(false);
            WadahGulir pembungkus = new WadahGulir();
            pembungkus.add(wadahKartu, BorderLayout.NORTH);
            JScrollPane gulirKartu = new JScrollPane(pembungkus);
            gulirKartu.setBorder(BorderFactory.createEmptyBorder());
            gulirKartu.setOpaque(false);
            gulirKartu.getViewport().setOpaque(false);
            isiUtama = gulirKartu;
        } else {
            Tema.Kartu kartu = new Tema.Kartu();
            kartu.setLayout(new BorderLayout());
            JScrollPane gulir = new JScrollPane(tabel);
            gulir.setBorder(BorderFactory.createEmptyBorder());
            gulir.getViewport().setBackground(Color.WHITE);
            kartu.add(gulir, BorderLayout.CENTER);
            isiUtama = kartu;
        }

        add(atas, BorderLayout.NORTH);
        add(isiUtama, BorderLayout.CENTER);
        add(labelStatus, BorderLayout.SOUTH);
    }

    // ===== Bagian yang diisi oleh layar turunan =====

    protected abstract List<T> ambilData() throws KeuanganException;

    protected abstract Object[] barisUntuk(T item);

    protected abstract String deskripsi(T item);

    protected abstract void aksiTambah();

    protected abstract void aksiUbah(T item);

    protected abstract void aksiHapus(T item);

    // ===== Kait yang boleh ditimpa layar turunan =====

    protected void tambahFilter(JComponent komponen) {
        kiri.add(ModernUI.bungkus(komponen));
    }

    /** Menaruh baris ringkasan di antara judul dan kotak cari. */
    protected void pasangRingkasan(JComponent ringkasan) {
        atas.add(ringkasan, BorderLayout.CENTER);
    }

    /** Timpa agar ada kartu "tambah" bergaris putus-putus setelah kartu terakhir. */
    protected String teksKartuTambah() {
        return null;
    }

    /**
     * Timpa untuk menambah beberapa kartu usulan bergaris putus-putus, misalnya satu kartu
     * per kategori yang belum punya anggaran. Muncul sebelum kartu "tambah" biasa dan
     * disembunyikan saat kotak cari terisi.
     */
    protected List<Usulan> daftarUsulan() {
        return new ArrayList<>();
    }

    protected JTable getTabel() {
        return tabel;
    }

    protected void sebelumMuat() { }

    protected void sesudahMuat() { }

    /** Timpa dan kembalikan true agar data tampil sebagai kartu, bukan tabel. */
    protected boolean modeKartu() {
        return false;
    }

    /** Jumlah kartu per baris pada mode kartu. */
    protected int kolomKartu() {
        return 3;
    }

    /** Isi satu kartu. Hanya dipanggil jika modeKartu() bernilai true. */
    protected JComponent isiKartu(T item) {
        return null;
    }

    // ===== Bagian yang dipakai bersama =====

    public void muat() {
        sebelumMuat();
        labelStatus.setText("Memuat data...");
        new SwingWorker<List<T>, Void>() {
            @Override
            protected List<T> doInBackground() throws Exception {
                return ambilData(); // thread latar belakang
            }

            @Override
            protected void done() {
                // kembali ke Event Dispatch Thread, aman memperbarui tampilan
                try {
                    semua = get();
                    terapkanFilter();
                    sesudahMuat();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    labelStatus.setText(pesanDari(e));
                }
            }
        }.execute();
    }

    protected void jalankan(Aksi aksi) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                aksi.jalankan();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    tampilkanGalat(pesanDari(e));
                }
                muat();
            }
        }.execute();
    }

    protected boolean tampilkanForm(String judul, String[] label, JComponent[] isi) {
        return ModernUI.tampilkanForm(this, judul, label, isi);
    }

    protected static BigDecimal bacaNominal(String teks, String bidang) throws DataTidakValidException {
        String bersih = teks == null ? ""
                : teks.trim().replace("Rp", "").replace(" ", "").replace(".", "").replace(",", ".");
        try {
            return new BigDecimal(bersih);
        } catch (NumberFormatException e) {
            throw new DataTidakValidException(bidang + " harus berupa angka, misalnya 1500000.");
        }
    }

    protected void tampilkanGalat(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Tidak dapat melanjutkan",
                JOptionPane.WARNING_MESSAGE);
    }

    private T terpilih() {
        int baris = modeKartu() ? indeksPilih : tabel.getSelectedRow();
        if (baris < 0 || baris >= tampil.size()) {
            JOptionPane.showMessageDialog(this, "Pilih satu "
                    + (modeKartu() ? "kartu" : "baris") + " terlebih dahulu.",
                    "Belum ada pilihan", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return tampil.get(baris);
    }

    private boolean konfirmasiHapus(T item) {
        return JOptionPane.showConfirmDialog(this, "Hapus " + deskripsi(item) + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void terapkanFilter() {
        String kata = isiCari.getText().trim().toLowerCase();
        tampil = semua.stream()
                .filter(item -> kata.isEmpty() || teksBaris(item).contains(kata))
                .collect(Collectors.toList());
        model.setRowCount(0);
        for (T item : tampil) {
            model.addRow(barisUntuk(item));
        }
        if (modeKartu()) {
            bangunKartu();
        }
        labelStatus.setText(tampil.size() + " dari " + semua.size() + " data");
    }

    private void bangunKartu() {
        indeksPilih = -1;
        daftarKartu.clear();
        wadahKartu.removeAll();
        for (int i = 0; i < tampil.size(); i++) {
            final int indeks = i;
            KartuPilih kartu = new KartuPilih(isiKartu(tampil.get(i)));
            kartu.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    pilihKartu(indeks);
                }
            });
            daftarKartu.add(kartu);
            wadahKartu.add(kartu);
        }
        if (isiCari.getText().trim().isEmpty()) {
            for (Usulan usulan : daftarUsulan()) {
                wadahKartu.add(new KartuTambah(usulan.teks, usulan.aksi));
            }
            if (teksKartuTambah() != null) {
                wadahKartu.add(new KartuTambah(teksKartuTambah(), () -> aksiTambah()));
            }
        }
        wadahKartu.revalidate();
        wadahKartu.repaint();
    }

    private void pilihKartu(int indeks) {
        indeksPilih = indeks;
        for (int i = 0; i < daftarKartu.size(); i++) {
            daftarKartu.get(i).setDipilih(i == indeks);
        }
    }

    private String teksBaris(T item) {
        StringBuilder sb = new StringBuilder();
        for (Object sel : barisUntuk(item)) {
            sb.append(String.valueOf(sel)).append(' ');
        }
        return sb.toString().toLowerCase();
    }

    private String pesanDari(ExecutionException e) {
        Throwable sebab = e.getCause();
        if (sebab instanceof KeuanganException) {
            return sebab.getMessage();
        }
        return "Terjadi kesalahan yang tidak terduga. Silakan coba lagi.";
    }

    /** Kartu bergaris putus-putus turquoise. Teks boleh berupa HTML untuk beberapa baris. */
    private static class KartuTambah extends javax.swing.JButton {
        KartuTambah(String teks, Runnable aksi) {
            super(teks);
            setFont(Tema.FONT_TEBAL);
            setForeground(Tema.AKSEN_GELAP);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(200, 170));
            addActionListener(e -> aksi.run());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (getModel().isRollover() || isFocusOwner()) {
                g2.setColor(new Color(0xE6F4F1));
                g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 16, 16);
            }
            g2.setColor(Tema.AKSEN);
            g2.setStroke(new java.awt.BasicStroke(1.6f, java.awt.BasicStroke.CAP_BUTT,
                    java.awt.BasicStroke.JOIN_ROUND, 10f, new float[]{6f, 6f}, 0f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Pembungkus kartu: border biasa saat tidak dipilih, border aksen saat dipilih. */
    private static class KartuPilih extends JPanel {
        private boolean dipilih;

        KartuPilih(JComponent isi) {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            add(isi, BorderLayout.CENTER);
        }

        void setDipilih(boolean dipilih) {
            this.dipilih = dipilih;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int tebal = dipilih ? 2 : 1;
            g2.setColor(dipilih ? Tema.AKSEN : Tema.GARIS);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g2.setColor(Tema.KARTU);
            g2.fillRoundRect(tebal, tebal, getWidth() - 2 * tebal, getHeight() - 2 * tebal, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Panel yang lebarnya mengikuti jendela, supaya kartu tidak memicu scroll mendatar. */
    private static class WadahGulir extends JPanel implements Scrollable {
        WadahGulir() {
            super(new BorderLayout());
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle area, int arah, int jurusan) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle area, int arah, int jurusan) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}