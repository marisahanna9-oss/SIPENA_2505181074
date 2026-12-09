package view;

import controller.KontrolKeuangan;
import exception.KeuanganException;
import model.Dompet;
import model.Kategori;
import model.Transaksi;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;

public class PanelTransaksi extends PanelCrud<Transaksi> {
    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy", INDONESIA);
    private static final DateTimeFormatter FORMAT_BULAN =
            DateTimeFormatter.ofPattern("MMMM yyyy", INDONESIA);

    private static class Pilihan<N> {
        final String label;
        final N nilai;

        Pilihan(String label, N nilai) {
            this.label = label;
            this.nilai = nilai;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final KontrolKeuangan kontrol;
    private final JComboBox<Pilihan<YearMonth>> pilihBulan = new JComboBox<>();
    private final JComboBox<Pilihan<Integer>> pilihKategori = new JComboBox<>();
    private volatile YearMonth bulanTerpilih;
    private volatile Integer kategoriTerpilih;
    private volatile List<Dompet> dompetTerakhir = new ArrayList<>();
    private volatile List<Kategori> kategoriTerakhir = new ArrayList<>();
    private boolean sedangMemperbarui;

    public PanelTransaksi(KontrolKeuangan kontrol) {
        super("Transaksi",
                "Catat pemasukan, pengeluaran, dan transfer. Menghapus transaksi mengembalikan saldo.",
                new String[]{"Tanggal", "Jenis", "Kategori", "Dompet", "Nominal", "Keterangan"});
        this.kontrol = kontrol;
        getTabel().getColumnModel().getColumn(4).setCellRenderer(new Tema.RendererNominal());

        pilihBulan.setFont(Tema.FONT);
        pilihKategori.setFont(Tema.FONT);
        isiPilihanBulan();
        pilihKategori.addItem(new Pilihan<Integer>("Semua kategori", null));
        pilihBulan.addActionListener(e -> {
            if (!sedangMemperbarui) {
                muat();
            }
        });
        pilihKategori.addActionListener(e -> {
            if (!sedangMemperbarui) {
                muat();
            }
        });
        tambahFilter(pilihBulan);
        tambahFilter(pilihKategori);
    }

    private void isiPilihanBulan() {
        pilihBulan.addItem(new Pilihan<YearMonth>("Semua bulan", null));
        YearMonth sekarang = YearMonth.now();
        for (int i = 0; i < 12; i++) {
            YearMonth bulan = sekarang.minusMonths(i);
            pilihBulan.addItem(new Pilihan<YearMonth>(bulan.format(FORMAT_BULAN), bulan));
        }
        pilihBulan.setSelectedIndex(1); // bulan berjalan
    }

    // ===== Pemuatan data =====

    @Override
    protected void sebelumMuat() {
        // Event Dispatch Thread: salin pilihan filter agar aman dibaca thread latar belakang
        int b = pilihBulan.getSelectedIndex();
        bulanTerpilih = b < 0 ? null : pilihBulan.getItemAt(b).nilai;
        int k = pilihKategori.getSelectedIndex();
        kategoriTerpilih = k < 0 ? null : pilihKategori.getItemAt(k).nilai;
    }

    @Override
    protected List<Transaksi> ambilData() throws KeuanganException {
        // thread latar belakang: tidak menyentuh komponen Swing
        dompetTerakhir = kontrol.daftarDompet();
        kategoriTerakhir = kontrol.daftarKategori();
        return kontrol.saring(bulanTerpilih, kategoriTerpilih);
    }

    @Override
    protected void sesudahMuat() {
        sedangMemperbarui = true;
        try {
            Integer dipilih = kategoriTerpilih;
            pilihKategori.removeAllItems();
            pilihKategori.addItem(new Pilihan<Integer>("Semua kategori", null));
            int indeks = 0;
            for (Kategori k : kategoriTerakhir) {
                pilihKategori.addItem(new Pilihan<Integer>(k.getNamaKategori(), k.getIdKategori()));
                if (dipilih != null && dipilih == k.getIdKategori()) {
                    indeks = pilihKategori.getItemCount() - 1;
                }
            }
            pilihKategori.setSelectedIndex(indeks);
        } finally {
            sedangMemperbarui = false;
        }
    }

    @Override
    protected Object[] barisUntuk(Transaksi t) {
        String awalan = t.getJenis().equals("PEMASUKAN") ? "+ "
                : t.getJenis().equals("PENGELUARAN") ? "- " : "";
        String jenis = t.getJenis().charAt(0) + t.getJenis().substring(1).toLowerCase();
        String dompet = t.getDompetTujuan() != null
                ? t.getDompet().getNamaDompet() + " > " + t.getDompetTujuan().getNamaDompet()
                : t.getDompet().getNamaDompet();
        return new Object[]{t.getTanggal().format(FORMAT_TANGGAL), jenis,
            t.getKategori().getNamaKategori(), dompet,
            awalan + Tema.rupiah(t.getNominal()), t.getKeterangan()};
    }

    @Override
    protected String deskripsi(Transaksi t) {
        return "transaksi " + t.getJenis().toLowerCase() + " " + Tema.rupiah(t.getNominal())
                + " tanggal " + t.getTanggal().format(FORMAT_TANGGAL);
    }

    // ===== Tambah =====

    @Override
    protected void aksiTambah() {
        Object[] pilihan = {"Pemasukan", "Pengeluaran", "Transfer", "Batal"};
        int jawab = JOptionPane.showOptionDialog(this, "Pilih jenis transaksi", "Transaksi Baru",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, pilihan, pilihan[1]);
        switch (jawab) {
            case 0:
                formUang(true);
                break;
            case 1:
                formUang(false);
                break;
            case 2:
                formTransfer();
                break;
            default:
                break;
        }
    }

    private void formUang(boolean pemasukan) {
        String tipe = pemasukan ? "MASUK" : "KELUAR";
        List<Dompet> daftarDompet = dompetTerakhir;
        List<Kategori> daftarKategori = kategoriTerakhir.stream()
                .filter(k -> k.getTipe().equals(tipe)).collect(Collectors.toList());
        if (daftarDompet.isEmpty()) {
            tampilkanGalat("Buat dompet dulu di menu Dompet.");
            return;
        }
        if (daftarKategori.isEmpty()) {
            tampilkanGalat("Belum ada kategori " + (pemasukan ? "pemasukan" : "pengeluaran")
                    + ". Tambahkan dulu di menu Kategori.");
            return;
        }

        JComboBox<Dompet> dompet = new JComboBox<>(daftarDompet.toArray(new Dompet[0]));
        JComboBox<Kategori> kategori = new JComboBox<>(daftarKategori.toArray(new Kategori[0]));
        JTextField nominal = new JTextField();
        Tema.gayaiField(nominal);
        JSpinner tanggal = pemilihTanggal(LocalDate.now());
        JTextField keterangan = new JTextField();
        Tema.gayaiField(keterangan);

        if (tampilkanForm(pemasukan ? "Catat Pemasukan" : "Catat Pengeluaran",
                new String[]{"Dompet", "Kategori", "Nominal (Rp)", "Tanggal", "Keterangan"},
                new JComponent[]{dompet, kategori, nominal, tanggal, keterangan})) {
            int idDompet = ((Dompet) dompet.getSelectedItem()).getIdDompet();
            int idKategori = ((Kategori) kategori.getSelectedItem()).getIdKategori();
            String teksNominal = nominal.getText();
            LocalDate tgl = bacaTanggal(tanggal);
            String ket = keterangan.getText();
            jalankan(() -> {
                BigDecimal jumlah = bacaNominal(teksNominal, "Nominal");
                if (pemasukan) {
                    kontrol.catatPemasukan(idDompet, idKategori, jumlah, tgl, ket);
                } else {
                    kontrol.catatPengeluaran(idDompet, idKategori, jumlah, tgl, ket);
                }
            });
        }
    }

        private void formTransfer() {
        List<Dompet> daftarDompet = dompetTerakhir;
        if (daftarDompet.size() < 2) {
            tampilkanGalat("Transfer membutuhkan minimal dua dompet.");
            return;
        }
        if (kategoriTerakhir.isEmpty()) {
            tampilkanGalat("Belum ada kategori. Tambahkan dulu di menu Kategori.");
            return;
        }

        JComboBox<Dompet> asal = new JComboBox<>(daftarDompet.toArray(new Dompet[0]));
        JComboBox<Dompet> tujuan = new JComboBox<>(daftarDompet.toArray(new Dompet[0]));
        tujuan.setSelectedIndex(1);
        JComboBox<Kategori> kategori = new JComboBox<>(kategoriTerakhir.toArray(new Kategori[0]));
        JTextField nominal = new JTextField();
        Tema.gayaiField(nominal);
        JSpinner tanggal = pemilihTanggal(LocalDate.now());
        JTextField keterangan = new JTextField();
        Tema.gayaiField(keterangan);

        if (tampilkanForm("Transfer Antardompet",
                new String[]{"Dari dompet", "Ke dompet", "Kategori", "Nominal (Rp)", "Tanggal", "Keterangan"},
                new JComponent[]{asal, tujuan, kategori, nominal, tanggal, keterangan})) {
            int idAsal = ((Dompet) asal.getSelectedItem()).getIdDompet();
            int idTujuan = ((Dompet) tujuan.getSelectedItem()).getIdDompet();
            int idKategori = ((Kategori) kategori.getSelectedItem()).getIdKategori();
            String teksNominal = nominal.getText();
            LocalDate tgl = bacaTanggal(tanggal);
            String ket = keterangan.getText();
            jalankan(() -> kontrol.catatTransfer(idAsal, idTujuan, idKategori,
                    bacaNominal(teksNominal, "Nominal"), tgl, ket));
        }
    }

    // ===== Ubah dan hapus =====

    @Override
    protected void aksiUbah(Transaksi t) {
        List<Kategori> cocok = kategoriTerakhir.stream()
                .filter(t::kategoriCocok).collect(Collectors.toList());
        if (cocok.isEmpty()) {
            tampilkanGalat("Tidak ada kategori yang cocok untuk transaksi ini.");
            return;
        }
        JComboBox<Kategori> kategori = new JComboBox<>(cocok.toArray(new Kategori[0]));
        kategori.setSelectedItem(t.getKategori());
        JSpinner tanggal = pemilihTanggal(t.getTanggal());
        JTextField keterangan = new JTextField(t.getKeterangan());
        Tema.gayaiField(keterangan);
        JLabel info = Tema.label("Nominal dan dompet tidak dapat diubah. Bila salah, hapus lalu catat ulang.",
                Tema.FONT_KECIL, Tema.TEKS_PUDAR);

        if (tampilkanForm("Ubah Transaksi",
                new String[]{"Kategori", "Tanggal", "Keterangan", "Catatan"},
                new JComponent[]{kategori, tanggal, keterangan, info})) {
            int id = t.getIdTransaksi();
            int idKategori = ((Kategori) kategori.getSelectedItem()).getIdKategori();
            LocalDate tgl = bacaTanggal(tanggal);
            String ket = keterangan.getText();
            jalankan(() -> kontrol.ubahTransaksi(id, idKategori, tgl, ket));
        }
    }

    @Override
    protected void aksiHapus(Transaksi t) {
        int id = t.getIdTransaksi();
        jalankan(() -> kontrol.hapusTransaksi(id));
    }

    // ===== Pemilih tanggal =====

    private static JSpinner pemilihTanggal(LocalDate awal) {
        Date tanggalAwal = Date.from(awal.atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner spinner = new JSpinner(new SpinnerDateModel(tanggalAwal, null, null, Calendar.DAY_OF_MONTH));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd MMM yyyy"));
        return spinner;
    }

    private static LocalDate bacaTanggal(JSpinner spinner) {
        return ((Date) spinner.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}