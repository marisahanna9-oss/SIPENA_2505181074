package view;

import controller.KontrolKeuangan;
import controller.LaporanBulanan;
import controller.RingkasanAnggaran;
import exception.KeuanganException;
import model.Dompet;
import model.Kategori;
import model.Transaksi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.Scrollable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

// [ATRIBUSI AI] Kerangka PanelDashboar dibuat dengan bantuan Claude (Anthropic).
public class PanelDashboard extends JPanel {
    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy", INDONESIA);
    private static final DateTimeFormatter FORMAT_BULAN =
            DateTimeFormatter.ofPattern("MMMM yyyy", INDONESIA);

    private record Ringkasan(BigDecimal totalSaldo, BigDecimal pemasukan, BigDecimal pengeluaran,
                             List<String> namaKategori, List<BigDecimal> nilaiKategori,
                             List<RingkasanAnggaran> anggaran, List<Transaksi> terbaru) { }

    /** Kartu utama (Total saldo): latar teal, teks putih. */
    private static class KartuUtama extends JPanel {
        KartuUtama() {
            setOpaque(false);
            setBorder(new Tema.Kartu().getBorder()); // padding sama dengan kartu biasa
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Tema.AKSEN_GELAP);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g2.dispose();
        }
    }

    /** Isi halaman yang lebarnya mengikuti jendela dan digulir secara vertikal. */
    private static class Halaman extends JPanel implements Scrollable {
        Halaman() {
            super(new BorderLayout(0, 16));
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

    private final KontrolKeuangan kontrol;
    private final JLabel nilaiSaldo = Tema.label("-", Tema.FONT_ANGKA, Color.WHITE);
    private final JLabel nilaiMasuk = Tema.label("-", Tema.FONT_ANGKA, Tema.MASUK);
    private final JLabel nilaiKeluar = Tema.label("-", Tema.FONT_ANGKA, Tema.KELUAR);
    private final JLabel nilaiTerbanyak = Tema.label("-", Tema.FONT_ANGKA, Tema.TEKS);
    private final JLabel catatanTerbanyak = Tema.label(" ", Tema.FONT_KECIL, Tema.TEKS_PUDAR);
    private final JLabel labelStatus = Tema.label(" ", Tema.FONT_KECIL, Tema.TEKS_PUDAR);
    private final GrafikBatang grafik = new GrafikBatang();
    private final JPanel daftarAnggaran = new JPanel();
    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new Object[]{"Tanggal", "Jenis", "Kategori", "Dompet", "Nominal"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };

    public PanelDashboard(KontrolKeuangan kontrol) {
        this.kontrol = kontrol;
        setLayout(new BorderLayout());
        setBackground(Tema.LATAR);

        JPanel judul = new JPanel(new BorderLayout());
        judul.setOpaque(false);
        judul.add(Tema.label("Dashboard", Tema.FONT_JUDUL, Tema.TEKS), BorderLayout.NORTH);
        judul.add(Tema.label("Ringkasan " + YearMonth.now().format(FORMAT_BULAN),
                Tema.FONT, Tema.TEKS_PUDAR), BorderLayout.CENTER);

        JPanel baris = new JPanel(new GridLayout(1, 4, 14, 0));
        baris.setOpaque(false);
        baris.add(kartuAngka("Total saldo", nilaiSaldo, null, true));
        baris.add(kartuAngka("Pemasukan bulan ini", nilaiMasuk, null, false));
        baris.add(kartuAngka("Pengeluaran bulan ini", nilaiKeluar, null, false));
        baris.add(kartuAngka("Pengeluaran terbanyak", nilaiTerbanyak, catatanTerbanyak, false));

        JPanel atas = new JPanel(new BorderLayout(0, 16));
        atas.setOpaque(false);
        atas.add(judul, BorderLayout.NORTH);
        atas.add(baris, BorderLayout.CENTER);

        JPanel tengah = new JPanel(new BorderLayout(0, 16));
        tengah.setOpaque(false);
        tengah.add(buatBarisGrafik(), BorderLayout.NORTH);
        tengah.add(buatKartuTabel(), BorderLayout.CENTER);

        Halaman halaman = new Halaman();
        halaman.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        halaman.add(atas, BorderLayout.NORTH);
        halaman.add(tengah, BorderLayout.CENTER);
        halaman.add(labelStatus, BorderLayout.SOUTH);

        JScrollPane gulirHalaman = new JScrollPane(halaman);
        gulirHalaman.setBorder(BorderFactory.createEmptyBorder());
        gulirHalaman.setOpaque(false);
        gulirHalaman.getViewport().setOpaque(false);
        add(gulirHalaman, BorderLayout.CENTER);
    }

    private JPanel kartuAngka(String judul, JLabel nilai, JLabel catatan, boolean utama) {
        JPanel kartu = utama ? new KartuUtama() : new Tema.Kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        JLabel labelJudul = Tema.label(judul, Tema.FONT_KECIL,
                utama ? new Color(0xA7F3D0) : Tema.TEKS_PUDAR);
        labelJudul.setAlignmentX(Component.LEFT_ALIGNMENT);
        nilai.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(labelJudul);
        kartu.add(Box.createVerticalStrut(8));
        kartu.add(nilai);
        if (catatan != null) {
            catatan.setAlignmentX(Component.LEFT_ALIGNMENT);
            kartu.add(Box.createVerticalStrut(4));
            kartu.add(catatan);
        }
        return kartu;
    }

    private JPanel buatBarisGrafik() {
        Tema.Kartu kartuGrafik = new Tema.Kartu();
        kartuGrafik.setLayout(new BorderLayout(0, 8));
        kartuGrafik.add(Tema.label("Pengeluaran per kategori bulan ini",
                Tema.FONT_TEBAL, Tema.TEKS), BorderLayout.NORTH);
        kartuGrafik.add(grafik, BorderLayout.CENTER);

        daftarAnggaran.setOpaque(false);
        daftarAnggaran.setLayout(new BoxLayout(daftarAnggaran, BoxLayout.Y_AXIS));
        JScrollPane gulir = new JScrollPane(daftarAnggaran);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.setOpaque(false);
        gulir.getViewport().setOpaque(false);

        Tema.Kartu kartuAnggaran = new Tema.Kartu();
        kartuAnggaran.setLayout(new BorderLayout(0, 8));
        kartuAnggaran.add(Tema.label("Status anggaran bulan ini",
                Tema.FONT_TEBAL, Tema.TEKS), BorderLayout.NORTH);
        kartuAnggaran.add(gulir, BorderLayout.CENTER);

        JPanel baris = new JPanel(new GridLayout(1, 2, 14, 0));
        baris.setOpaque(false);
        baris.setPreferredSize(new Dimension(0, 200));
        baris.add(kartuGrafik);
        baris.add(kartuAnggaran);
        return baris;
    }

    private JPanel buatKartuTabel() {
        Tema.Kartu kartu = new Tema.Kartu();
        kartu.setLayout(new BorderLayout(0, 10));
        kartu.add(Tema.label("Transaksi terbaru", Tema.FONT_TEBAL, Tema.TEKS), BorderLayout.NORTH);

        JTable tabel = new JTable(modelTabel);
        Tema.gayaiTabel(tabel);
        tabel.getColumnModel().getColumn(4).setCellRenderer(new Tema.RendererNominal());

        // tanpa JScrollPane: tinggi tabel mengikuti jumlah baris, header dipasang sendiri
        JPanel wadahTabel = new JPanel(new BorderLayout());
        wadahTabel.setOpaque(false);
        wadahTabel.add(tabel.getTableHeader(), BorderLayout.NORTH);
        wadahTabel.add(tabel, BorderLayout.CENTER);
        kartu.add(wadahTabel, BorderLayout.CENTER);
        return kartu;
    }

    public void muat() {
        labelStatus.setText("Memuat data...");
        new SwingWorker<Ringkasan, Void>() {
            @Override
            protected Ringkasan doInBackground() throws Exception {
                // thread latar belakang: hanya menghitung, tidak menyentuh komponen Swing
                YearMonth bulan = YearMonth.now();
                LaporanBulanan laporan = kontrol.laporan();
                BigDecimal saldo = BigDecimal.ZERO;
                for (Dompet d : kontrol.daftarDompet()) {
                    saldo = saldo.add(d.getSaldo());
                }

                List<Map.Entry<Kategori, BigDecimal>> urut =
                        new ArrayList<>(laporan.pengeluaranPerKategori(bulan).entrySet());
                urut.sort((a, b) -> b.getValue().compareTo(a.getValue()));
                List<String> nama = new ArrayList<>();
                List<BigDecimal> nilai = new ArrayList<>();
                for (int i = 0; i < urut.size() && i < 5; i++) {
                    nama.add(urut.get(i).getKey().getNamaKategori());
                    nilai.add(urut.get(i).getValue());
                }

                List<RingkasanAnggaran> anggaran = kontrol.ringkasanAnggaran().stream()
                        .filter(r -> r.anggaran().getBulan() == bulan.getMonthValue()
                                && r.anggaran().getTahun() == bulan.getYear())
                        .collect(Collectors.toList());
                List<Transaksi> terbaru = kontrol.daftarTransaksi().stream()
                        .limit(8).collect(Collectors.toList());

                return new Ringkasan(saldo,
                        laporan.total("PEMASUKAN", bulan),
                        laporan.total("PENGELUARAN", bulan),
                        nama, nilai, anggaran, terbaru);
            }

            @Override
            protected void done() {
                // kembali ke Event Dispatch Thread, aman memperbarui tampilan
                try {
                    tampilkan(get());
                    labelStatus.setText(" ");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    labelStatus.setText(pesanDari(e));
                }
            }
        }.execute();
    }

    private void tampilkan(Ringkasan r) {
        nilaiSaldo.setText(Tema.rupiah(r.totalSaldo()));
        nilaiMasuk.setText(Tema.rupiah(r.pemasukan()));
        nilaiKeluar.setText(Tema.rupiah(r.pengeluaran()));
        if (r.namaKategori().isEmpty()) {
            nilaiTerbanyak.setText("Belum ada");
            catatanTerbanyak.setText("Belum ada pengeluaran bulan ini");
        } else {
            nilaiTerbanyak.setText(r.namaKategori().get(0));
            catatanTerbanyak.setText(Tema.rupiah(r.nilaiKategori().get(0)) + " bulan ini");
        }

        grafik.setData(r.namaKategori(), r.nilaiKategori());
        isiAnggaran(r.anggaran());

        modelTabel.setRowCount(0);
        for (Transaksi t : r.terbaru()) {
            String awalan = t.getJenis().equals("PEMASUKAN") ? "+ "
                    : t.getJenis().equals("PENGELUARAN") ? "- " : "";
            String jenis = t.getJenis().charAt(0) + t.getJenis().substring(1).toLowerCase();
            String dompet = t.getDompetTujuan() != null
                    ? t.getDompet().getNamaDompet() + " > " + t.getDompetTujuan().getNamaDompet()
                    : t.getDompet().getNamaDompet();
            modelTabel.addRow(new Object[]{
                t.getTanggal().format(FORMAT_TANGGAL), jenis,
                t.getKategori().getNamaKategori(), dompet,
                awalan + Tema.rupiah(t.getNominal())});
        }
    }

    private void isiAnggaran(List<RingkasanAnggaran> daftar) {
        daftarAnggaran.removeAll();
        if (daftar.isEmpty()) {
            JLabel kosong = Tema.label("Belum ada anggaran bulan ini. Atur di menu Anggaran.",
                    Tema.FONT_KECIL, Tema.TEKS_PUDAR);
            kosong.setAlignmentX(Component.LEFT_ALIGNMENT);
            daftarAnggaran.add(kosong);
        }
        for (RingkasanAnggaran r : daftar) {
            daftarAnggaran.add(barisAnggaran(r));
            daftarAnggaran.add(Box.createVerticalStrut(10));
        }
        daftarAnggaran.revalidate();
        daftarAnggaran.repaint();
    }

    private JPanel barisAnggaran(RingkasanAnggaran r) {
        BigDecimal batas = r.anggaran().getBatas();
        int persen = batas.signum() == 0 ? 0
                : r.terpakai().multiply(BigDecimal.valueOf(100))
                        .divide(batas, 0, RoundingMode.HALF_UP).intValue();

        JLabel nama = Tema.label(r.anggaran().getKategori().getNamaKategori(),
                Tema.FONT_TEBAL, Tema.TEKS);
        nama.setPreferredSize(new Dimension(110, 20));

        // bilah progres yang sama dengan halaman Anggaran
        Tema.BilahProgres bilah = new Tema.BilahProgres();
        bilah.setPersen(persen);
        bilah.setWarna(Tema.warnaStatus(r.status()));
        JPanel tengah = new JPanel(new GridBagLayout());
        tengah.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        tengah.add(bilah, gc);

        JLabel info = Tema.label(persen + "%", Tema.FONT_TEBAL, warnaTeks(r.status()));
        info.setPreferredSize(new Dimension(50, 20));

        JPanel baris = new JPanel(new BorderLayout(10, 0));
        baris.setOpaque(false);
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        baris.add(nama, BorderLayout.WEST);
        baris.add(tengah, BorderLayout.CENTER);
        baris.add(info, BorderLayout.EAST);
        return baris;
    }

    // Kuning pada latar putih kurang terbaca, jadi teks persen dibuat sedikit lebih gelap
    private static Color warnaTeks(String status) {
        if (status.startsWith("MENDEKATI")) {
            return new Color(0xB45309);
        }
        return Tema.warnaStatus(status);
    }

    private String pesanDari(ExecutionException e) {
        Throwable sebab = e.getCause();
        if (sebab instanceof KeuanganException) {
            return sebab.getMessage();
        }
        return "Data gagal dimuat. Silakan coba lagi.";
    }
}