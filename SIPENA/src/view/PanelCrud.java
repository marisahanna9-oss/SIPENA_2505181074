package view;

import exception.DataTidakValidException;
import exception.KeuanganException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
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
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

// [ATRIBUSI AI] Kerangka PanelCrud (kelas dasar generic untuk layar bertabel dengan
// pencarian dan tambah/ubah/hapus) dibuat dengan bantuan Claude (Anthropic).
// Alasan memakai kelas dasar: Dompet, Kategori, Transaksi, dan layar lain memiliki
// kerangka yang sama; yang berbeda hanya kolom dan isi formulirnya.
public abstract class PanelCrud<T> extends JPanel {
    /** Pekerjaan yang dijalankan di thread latar belakang. */
    interface Aksi {
        void jalankan() throws KeuanganException;
    }

    private final DefaultTableModel model;
    private final JTable tabel;
    private final JTextField isiCari = new JTextField();
    private final JLabel labelStatus = Tema.label(" ", Tema.FONT_KECIL, Tema.TEKS_PUDAR);
    private final JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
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

        Tema.gayaiField(isiCari);
        isiCari.setPreferredSize(new Dimension(170, 38));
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
        kiri.add(Tema.label("Cari", Tema.FONT_TEBAL, Tema.TEKS));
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

        JPanel atas = new JPanel(new BorderLayout(0, 14));
        atas.setOpaque(false);
        atas.add(teksJudul, BorderLayout.NORTH);
        atas.add(alat, BorderLayout.CENTER);

        Tema.Kartu kartu = new Tema.Kartu();
        kartu.setLayout(new BorderLayout());
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.getViewport().setBackground(Color.WHITE);
        kartu.add(gulir, BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(kartu, BorderLayout.CENTER);
        add(labelStatus, BorderLayout.SOUTH);
    }

    // ===== Bagian yang diisi oleh layar turunan =====

    /** Dipanggil di thread latar belakang; tidak boleh menyentuh komponen Swing. */
    protected abstract List<T> ambilData() throws KeuanganException;

    protected abstract Object[] barisUntuk(T item);

    /** Kalimat singkat untuk dialog konfirmasi hapus, misalnya "dompet BRI". */
    protected abstract String deskripsi(T item);

    protected abstract void aksiTambah();

    protected abstract void aksiUbah(T item);

    protected abstract void aksiHapus(T item);

    // ===== Kait yang boleh ditimpa layar turunan =====

    /** Menambahkan komponen (misalnya pilihan filter) ke bilah alat sebelah kiri. */
    protected void tambahFilter(JComponent komponen) {
        kiri.add(komponen);
    }

    protected JTable getTabel() {
        return tabel;
    }

    /** Dipanggil di Event Dispatch Thread sebelum data dimuat; tempat membaca pilihan filter. */
    protected void sebelumMuat() { }

    /** Dipanggil di Event Dispatch Thread setelah data dimuat. */
    protected void sesudahMuat() { }

    // ===== Bagian yang dipakai bersama =====

    /** Memuat ulang data dari database lalu menampilkannya di tabel. */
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

    /** Menjalankan perubahan data di latar belakang, menampilkan galatnya, lalu memuat ulang. */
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

    /** Menampilkan formulir sederhana; mengembalikan true bila pengguna menekan OK. */
    protected boolean tampilkanForm(String judul, String[] label, JComponent[] isi) {
        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        for (int i = 0; i < label.length; i++) {
            panel.add(Tema.label(label[i], Tema.FONT_TEBAL, Tema.TEKS));
            panel.add(isi[i]);
        }
        return JOptionPane.showConfirmDialog(this, panel, judul,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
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
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= tampil.size()) {
            JOptionPane.showMessageDialog(this, "Pilih satu baris terlebih dahulu.",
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
        labelStatus.setText(tampil.size() + " dari " + semua.size() + " data");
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
}