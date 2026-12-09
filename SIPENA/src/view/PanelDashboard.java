package view;

import controller.KontrolKeuangan;
import controller.LaporanBulanan;
import exception.KeuanganException;
import model.Dompet;
import model.Kategori;
import model.Transaksi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

// [ATRIBUSI AI] Kerangka PanelDashboard dibuat dengan bantuan Claude (Anthropic).
public class PanelDashboard extends JPanel {
    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy", INDONESIA);
    private static final DateTimeFormatter FORMAT_BULAN =
            DateTimeFormatter.ofPattern("MMMM yyyy", INDONESIA);

    private record Ringkasan(BigDecimal totalSaldo, BigDecimal pemasukan, BigDecimal pengeluaran,
                             String kategoriTerbanyak, BigDecimal nominalTerbanyak,
                             List<Transaksi> terbaru) { }

    private final KontrolKeuangan kontrol;
    private final JLabel nilaiSaldo = Tema.label("-", Tema.FONT_ANGKA, Tema.TEKS);
    private final JLabel nilaiMasuk = Tema.label("-", Tema.FONT_ANGKA, Tema.MASUK);
    private final JLabel nilaiKeluar = Tema.label("-", Tema.FONT_ANGKA, Tema.KELUAR);
    private final JLabel nilaiTerbanyak = Tema.label("-", Tema.FONT_ANGKA, Tema.TEKS);
    private final JLabel catatanTerbanyak = Tema.label(" ", Tema.FONT_KECIL, Tema.TEKS_PUDAR);
    private final JLabel labelStatus = Tema.label(" ", Tema.FONT_KECIL, Tema.TEKS_PUDAR);
    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new Object[]{"Tanggal", "Jenis", "Kategori", "Dompet", "Nominal"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };

    public PanelDashboard(KontrolKeuangan kontrol) {
        this.kontrol = kontrol;
        setLayout(new BorderLayout(0, 16));
        setBackground(Tema.LATAR);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel judul = new JPanel(new BorderLayout());
        judul.setOpaque(false);
        judul.add(Tema.label("Dashboard", Tema.FONT_JUDUL, Tema.TEKS), BorderLayout.NORTH);
        judul.add(Tema.label("Ringkasan " + YearMonth.now().format(FORMAT_BULAN),
                Tema.FONT, Tema.TEKS_PUDAR), BorderLayout.CENTER);

        JPanel baris = new JPanel(new GridLayout(1, 4, 14, 0));
        baris.setOpaque(false);
        baris.add(kartuAngka("Total saldo", nilaiSaldo, null));
        baris.add(kartuAngka("Pemasukan bulan ini", nilaiMasuk, null));
        baris.add(kartuAngka("Pengeluaran bulan ini", nilaiKeluar, null));
        baris.add(kartuAngka("Pengeluaran terbanyak", nilaiTerbanyak, catatanTerbanyak));

        JPanel atas = new JPanel(new BorderLayout(0, 16));
        atas.setOpaque(false);
        atas.add(judul, BorderLayout.NORTH);
        atas.add(baris, BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(buatKartuTabel(), BorderLayout.CENTER);
        add(labelStatus, BorderLayout.SOUTH);
    }

    private JPanel kartuAngka(String judul, JLabel nilai, JLabel catatan) {
        Tema.Kartu kartu = new Tema.Kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        JLabel labelJudul = Tema.label(judul, Tema.FONT_KECIL, Tema.TEKS_PUDAR);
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

    private JPanel buatKartuTabel() {
        Tema.Kartu kartu = new Tema.Kartu();
        kartu.setLayout(new BorderLayout(0, 10));
        kartu.add(Tema.label("Transaksi terbaru", Tema.FONT_TEBAL, Tema.TEKS), BorderLayout.NORTH);

        JTable tabel = new JTable(modelTabel);
        Tema.gayaiTabel(tabel);
        tabel.getColumnModel().getColumn(4).setCellRenderer(new Tema.RendererNominal());
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.getViewport().setBackground(Color.WHITE);
        kartu.add(gulir, BorderLayout.CENTER);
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
                Optional<Map.Entry<Kategori, BigDecimal>> terbanyak = laporan.kategoriTerbanyak(bulan);
                List<Transaksi> terbaru = kontrol.daftarTransaksi().stream()
                        .limit(8).collect(Collectors.toList());
                return new Ringkasan(saldo,
                        laporan.total("PEMASUKAN", bulan),
                        laporan.total("PENGELUARAN", bulan),
                        terbanyak.map(e -> e.getKey().getNamaKategori()).orElse(null),
                        terbanyak.map(e -> e.getValue()).orElse(BigDecimal.ZERO),
                        terbaru);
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
        if (r.kategoriTerbanyak() == null) {
            nilaiTerbanyak.setText("Belum ada");
            catatanTerbanyak.setText("Belum ada pengeluaran bulan ini");
        } else {
            nilaiTerbanyak.setText(r.kategoriTerbanyak());
            catatanTerbanyak.setText(Tema.rupiah(r.nominalTerbanyak()) + " bulan ini");
        }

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

    private String pesanDari(ExecutionException e) {
        Throwable sebab = e.getCause();
        if (sebab instanceof KeuanganException) {
            return sebab.getMessage();
        }
        return "Data gagal dimuat. Silakan coba lagi.";
    }

    private static class RendererNominal extends DefaultTableCellRenderer {
        RendererNominal() {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai,
                boolean terpilih, boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(t, nilai, terpilih, fokus, baris, kolom);
            String teks = String.valueOf(nilai);
            if (!terpilih) {
                setForeground(teks.startsWith("+") ? Tema.MASUK
                        : teks.startsWith("-") ? Tema.KELUAR : Tema.TEKS);
            }
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return this;
        }
    }
}