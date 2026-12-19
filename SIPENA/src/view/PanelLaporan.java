package view;

import controller.KontrolKeuangan;
import controller.LaporanBulanan;
import exception.KeuanganException;
import model.Kategori;
import model.Transaksi;
import util.EksporCsv;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

// [ATRIBUSI AI] Kerangka PanelLaporan dibuat dengan bantuan Claude (Anthropic). Perhitungan ada di
// LaporanBulanan, penulisan berkas ada di EksporCsv; kelas ini hanya menampilkan.
public class PanelLaporan extends JPanel {
    private static final DateTimeFormatter FORMAT_BULAN =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("id-ID"));

    private record Hasil(YearMonth bulan, BigDecimal pemasukan, BigDecimal pengeluaran,
                         List<Map.Entry<Kategori, BigDecimal>> perKategori,
                         List<Transaksi> transaksi) { }

    private static class PilihanBulan {
        final YearMonth bulan;

        PilihanBulan(YearMonth bulan) {
            this.bulan = bulan;
        }

        @Override
        public String toString() {
            return bulan.format(FORMAT_BULAN);
        }
    }

    private final KontrolKeuangan kontrol;
    private final JComboBox<PilihanBulan> pilihBulan = new JComboBox<>();
    private final JLabel nilaiMasuk = Tema.label("-", Tema.FONT_ANGKA, Tema.MASUK);
    private final JLabel nilaiKeluar = Tema.label("-", Tema.FONT_ANGKA, Tema.KELUAR);
    private final JLabel nilaiSelisih = Tema.label("-", Tema.FONT_ANGKA, Tema.TEKS);
    private final JLabel labelStatus = Tema.label(" ", Tema.FONT_KECIL, Tema.TEKS_PUDAR);
    private final GrafikBatang grafik = new GrafikBatang();
    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new Object[]{"Kategori", "Total pengeluaran", "Porsi"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private volatile Hasil hasilTerakhir;

    public PanelLaporan(KontrolKeuangan kontrol) {
        this.kontrol = kontrol;
        setLayout(new BorderLayout(0, 16));
        setBackground(Tema.LATAR);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        YearMonth sekarang = YearMonth.now();
        for (int i = 0; i < 12; i++) {
            pilihBulan.addItem(new PilihanBulan(sekarang.minusMonths(i)));
        }
        pilihBulan.setFont(Tema.FONT);
        pilihBulan.addActionListener(e -> muat());

        Tema.Tombol tombolEkspor = new Tema.Tombol("Ekspor CSV", Tema.AKSEN_GELAP);
        tombolEkspor.addActionListener(e -> aksiEkspor());

        JPanel judul = new JPanel(new BorderLayout());
        judul.setOpaque(false);
        judul.add(Tema.label("Laporan", Tema.FONT_JUDUL, Tema.TEKS), BorderLayout.NORTH);
        judul.add(Tema.label("Rekap pemasukan dan pengeluaran per bulan.",
                Tema.FONT, Tema.TEKS_PUDAR), BorderLayout.CENTER);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        kanan.add(Tema.label("Bulan", Tema.FONT_TEBAL, Tema.TEKS));
        kanan.add(ModernUI.bungkus(pilihBulan));        kanan.add(tombolEkspor);

        JPanel barisJudul = new JPanel(new BorderLayout());
        barisJudul.setOpaque(false);
        barisJudul.add(judul, BorderLayout.WEST);
        barisJudul.add(kanan, BorderLayout.EAST);

        JPanel kartu = new JPanel(new GridLayout(1, 3, 14, 0));
        kartu.setOpaque(false);
        kartu.add(kartuAngka("Total pemasukan", nilaiMasuk));
        kartu.add(kartuAngka("Total pengeluaran", nilaiKeluar));
        kartu.add(kartuAngka("Selisih (pemasukan - pengeluaran)", nilaiSelisih));

        JPanel atas = new JPanel(new BorderLayout(0, 16));
        atas.setOpaque(false);
        atas.add(barisJudul, BorderLayout.NORTH);
        atas.add(kartu, BorderLayout.CENTER);

        // grafik di atas, tabel rincian di bawahnya
        JPanel tengah = new JPanel(new BorderLayout(0, 16));
        tengah.setOpaque(false);
        tengah.add(buatKartuGrafik(), BorderLayout.NORTH);
        tengah.add(buatKartuTabel(), BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(labelStatus, BorderLayout.SOUTH);
    }

    private JPanel kartuAngka(String judul, JLabel nilai) {
        Tema.Kartu kartu = new Tema.Kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        JLabel labelJudul = Tema.label(judul, Tema.FONT_KECIL, Tema.TEKS_PUDAR);
        labelJudul.setAlignmentX(Component.LEFT_ALIGNMENT);
        nilai.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(labelJudul);
        kartu.add(Box.createVerticalStrut(8));
        kartu.add(nilai);
        return kartu;
    }

    private JPanel buatKartuGrafik() {
        Tema.Kartu kartu = new Tema.Kartu();
        kartu.setLayout(new BorderLayout(0, 8));
        kartu.setPreferredSize(new Dimension(0, 210));
        kartu.add(Tema.label("Lima pengeluaran terbesar", Tema.FONT_TEBAL, Tema.TEKS),
                BorderLayout.NORTH);
        kartu.add(grafik, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel buatKartuTabel() {
        Tema.Kartu kartu = new Tema.Kartu();
        kartu.setLayout(new BorderLayout(0, 10));
        kartu.add(Tema.label("Pengeluaran per kategori (terbesar di atas)",
                Tema.FONT_TEBAL, Tema.TEKS), BorderLayout.NORTH);

        JTable tabel = new JTable(modelTabel);
        Tema.gayaiTabel(tabel);
        tabel.getColumnModel().getColumn(1).setCellRenderer(new Tema.RendererNominal());
        tabel.getColumnModel().getColumn(2).setCellRenderer(new Tema.RendererNominal());

        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.getViewport().setBackground(Color.WHITE);
        kartu.add(gulir, BorderLayout.CENTER);
        return kartu;
    }

    /** Memuat ulang rekap untuk bulan yang sedang dipilih. */
    public void muat() {
        PilihanBulan terpilih = (PilihanBulan) pilihBulan.getSelectedItem();
        if (terpilih == null) {
            return;
        }
        YearMonth bulan = terpilih.bulan;
        labelStatus.setText("Memuat data...");
        new SwingWorker<Hasil, Void>() {
            @Override
            protected Hasil doInBackground() throws Exception {
                // thread latar belakang: hanya menghitung, tidak menyentuh komponen Swing
                LaporanBulanan laporan = kontrol.laporan();
                List<Map.Entry<Kategori, BigDecimal>> urut =
                        new ArrayList<>(laporan.pengeluaranPerKategori(bulan).entrySet());
                urut.sort((a, b) -> b.getValue().compareTo(a.getValue()));
                return new Hasil(bulan,
                        laporan.total("PEMASUKAN", bulan),
                        laporan.total("PENGELUARAN", bulan),
                        urut, kontrol.saring(bulan, null));
            }

            @Override
            protected void done() {
                // kembali ke Event Dispatch Thread, aman memperbarui tampilan
                try {
                    tampilkan(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    labelStatus.setText(pesanDari(e));
                }
            }
        }.execute();
    }

    private void tampilkan(Hasil h) {
        hasilTerakhir = h;
        nilaiMasuk.setText(Tema.rupiah(h.pemasukan()));
        nilaiKeluar.setText(Tema.rupiah(h.pengeluaran()));
        BigDecimal selisih = h.pemasukan().subtract(h.pengeluaran());
        nilaiSelisih.setText(Tema.rupiah(selisih));
        nilaiSelisih.setForeground(selisih.signum() < 0 ? Tema.KELUAR : Tema.MASUK);

        modelTabel.setRowCount(0);
        List<String> namaGrafik = new ArrayList<>();
        List<BigDecimal> nilaiGrafik = new ArrayList<>();
        for (Map.Entry<Kategori, BigDecimal> e : h.perKategori()) {
            String porsi = "-";
            if (h.pengeluaran().signum() > 0) {
                porsi = e.getValue().multiply(BigDecimal.valueOf(100))
                        .divide(h.pengeluaran(), 1, RoundingMode.HALF_UP) + "%";
            }
            modelTabel.addRow(new Object[]{e.getKey().getNamaKategori(),
                Tema.rupiah(e.getValue()), porsi});
            if (namaGrafik.size() < 5) {
                namaGrafik.add(e.getKey().getNamaKategori());
                nilaiGrafik.add(e.getValue());
            }
        }
        grafik.setData(namaGrafik, nilaiGrafik);
        labelStatus.setText(h.transaksi().size() + " transaksi pada " + h.bulan().format(FORMAT_BULAN));
    }

    /** Menyimpan seluruh transaksi bulan yang tampil ke berkas CSV pilihan pengguna. */
    private void aksiEkspor() {
        Hasil h = hasilTerakhir;
        if (h == null || h.transaksi().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada transaksi pada bulan ini untuk diekspor.",
                    "Belum ada data", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser pemilih = new JFileChooser();
        pemilih.setDialogTitle("Simpan laporan CSV");
        pemilih.setSelectedFile(new File("laporan-transaksi-" + h.bulan() + ".csv"));
        pemilih.setFileFilter(new FileNameExtensionFilter("Berkas CSV (*.csv)", "csv"));
        if (pemilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File berkas = pemilih.getSelectedFile();
        if (!berkas.getName().toLowerCase().endsWith(".csv")) {
            berkas = new File(berkas.getParentFile(), berkas.getName() + ".csv");
        }
        if (berkas.exists() && JOptionPane.showConfirmDialog(this,
                "Berkas sudah ada. Timpa?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        final String jalur = berkas.getAbsolutePath();
        final List<Transaksi> data = h.transaksi();
        labelStatus.setText("Menyimpan berkas...");
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                // thread latar belakang: menulis berkas tidak membekukan jendela
                return EksporCsv.tulis(jalur,
                        "id,jenis,tanggal,dompet,kategori,nominal,keterangan", data);
            }

            @Override
            protected void done() {
                try {
                    int jumlah = get();
                    labelStatus.setText(jumlah + " transaksi disimpan.");
                    JOptionPane.showMessageDialog(PanelLaporan.this,
                            jumlah + " transaksi disimpan ke:\n" + jalur,
                            "Ekspor berhasil", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    labelStatus.setText(" ");
                    JOptionPane.showMessageDialog(PanelLaporan.this, pesanDari(e),
                            "Ekspor gagal", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();
    }

    private String pesanDari(ExecutionException e) {
        Throwable sebab = e.getCause();
        if (sebab instanceof KeuanganException) {
            return sebab.getMessage();
        }
        return "Terjadi kesalahan yang tidak terduga. Silakan coba lagi.";
    }
}