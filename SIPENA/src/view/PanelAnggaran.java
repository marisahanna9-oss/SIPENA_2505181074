package view;

import controller.KontrolKeuangan;
import controller.RingkasanAnggaran;
import exception.KeuanganException;
import model.Anggaran;
import model.Kategori;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

// [ATRIBUSI AI] Kerangka PanelAnggaran dibuat dengan bantuan Claude (Anthropic).
public class PanelAnggaran extends PanelCrud<RingkasanAnggaran> {
    private static final DateTimeFormatter FORMAT_BULAN =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("id-ID"));

    /** Pilihan bulan untuk formulir. */
    private static class Periode {
        final YearMonth bulan;

        Periode(YearMonth bulan) {
            this.bulan = bulan;
        }

        @Override
        public String toString() {
            return bulan.format(FORMAT_BULAN);
        }
    }

    private final KontrolKeuangan kontrol;
    private final JLabel nilaiBatas = Tema.label("-", Tema.FONT_ANGKA, Tema.AKSEN_GELAP);
    private final JLabel nilaiTerpakai = Tema.label("-", Tema.FONT_ANGKA, Tema.KELUAR);
    private final JLabel nilaiSisa = Tema.label("-", Tema.FONT_ANGKA, Tema.MASUK);
    private volatile List<Kategori> kategoriTerakhir = new ArrayList<>();
    // diisi di thread latar belakang, dibaca saat memperbarui ringkasan
    private volatile BigDecimal totalBatas = BigDecimal.ZERO;
    private volatile BigDecimal totalTerpakai = BigDecimal.ZERO;
    private volatile List<Kategori> belumDiatur = new ArrayList<>();

    public PanelAnggaran(KontrolKeuangan kontrol) {
        super("Anggaran",
                "Batas pengeluaran per kategori setiap bulan. Status mengikuti pengeluaranmu.",
                new String[]{"Kategori", "Bulan", "Batas", "Terpakai", "Sisa", "Status"});
        this.kontrol = kontrol;

        JPanel ringkasan = new JPanel(new GridLayout(1, 3, 14, 0));
        ringkasan.setOpaque(false);
        ringkasan.add(kartuAngka("Total batas bulan ini", nilaiBatas));
        ringkasan.add(kartuAngka("Sudah terpakai", nilaiTerpakai));
        ringkasan.add(kartuAngka("Sisa", nilaiSisa));
        pasangRingkasan(ringkasan);
    }

    private static JPanel kartuAngka(String judul, JLabel nilai) {
        Tema.Kartu kartu = new Tema.Kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        JLabel label = Tema.label(judul, Tema.FONT_KECIL, Tema.TEKS_PUDAR);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        nilai.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.add(label);
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(nilai);
        return kartu;
    }

    // Tampilkan sebagai kartu, bukan tabel
    @Override
    protected boolean modeKartu() {
        return true;
    }

    // Kartu bergaris putus-putus setelah kartu terakhir, sama seperti halaman Dompet
    @Override
    protected String teksKartuTambah() {
        return "+ Tambah anggaran";
    }

    @Override
    protected JComponent isiKartu(RingkasanAnggaran r) {
        Anggaran a = r.anggaran();
        BigDecimal batas = a.getBatas();
        int persen = batas.signum() == 0 ? 0
                : r.terpakai().multiply(BigDecimal.valueOf(100))
                        .divide(batas, 0, RoundingMode.HALF_UP).intValue();

        // baris atas: nama kategori + bulan di kiri, lencana status di kanan
        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new BoxLayout(judul, BoxLayout.Y_AXIS));
        judul.add(Tema.label(a.getKategori().getNamaKategori(), Tema.FONT_TEBAL, Tema.TEKS));
        judul.add(Tema.label(YearMonth.of(a.getTahun(), a.getBulan()).format(FORMAT_BULAN),
                Tema.FONT_KECIL, Tema.TEKS_PUDAR));

        JPanel kananAtas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        kananAtas.setOpaque(false);
        kananAtas.add(Tema.lencanaStatus(r.status()));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(judul, BorderLayout.WEST);
        atas.add(kananAtas, BorderLayout.EAST);

        // bilah progres
        Tema.BilahProgres bilah = new Tema.BilahProgres();
        bilah.setPersen(persen);
        bilah.setWarna(Tema.warnaStatus(r.status()));
        JPanel tengah = new JPanel(new GridBagLayout());
        tengah.setOpaque(false);
        tengah.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        tengah.add(bilah, gc);

        // baris bawah: rincian rupiah dan persen
        JLabel rincian = Tema.label(Tema.rupiah(r.terpakai()) + " dari " + Tema.rupiah(batas),
                Tema.FONT_KECIL, Tema.TEKS_PUDAR);
        JLabel labelPersen = Tema.label(persen + "%", Tema.FONT_TEBAL, warnaTeks(r.status()));
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.add(rincian, BorderLayout.WEST);
        bawah.add(labelPersen, BorderLayout.EAST);

        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.setOpaque(false);
        isi.add(atas, BorderLayout.NORTH);
        isi.add(tengah, BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        return isi;
    }

    // Kuning pada teks putih kurang terbaca, jadi dibuat sedikit lebih gelap
    private static Color warnaTeks(String status) {
        if (status.startsWith("MENDEKATI")) {
            return new Color(0xB45309);
        }
        return Tema.warnaStatus(status);
    }

    @Override
    protected List<RingkasanAnggaran> ambilData() throws KeuanganException {
        // thread latar belakang: tidak menyentuh komponen Swing
        kategoriTerakhir = kontrol.daftarKategori();
        List<RingkasanAnggaran> daftar = kontrol.ringkasanAnggaran();

        // ringkasan hanya untuk bulan berjalan
        YearMonth bulan = YearMonth.now();
        BigDecimal batas = BigDecimal.ZERO;
        BigDecimal terpakai = BigDecimal.ZERO;
        for (RingkasanAnggaran r : daftar) {
            if (r.anggaran().getBulan() == bulan.getMonthValue()
                    && r.anggaran().getTahun() == bulan.getYear()) {
                batas = batas.add(r.anggaran().getBatas());
                terpakai = terpakai.add(r.terpakai());
            }
        }
        totalBatas = batas;
        totalTerpakai = terpakai;

        // kategori pengeluaran yang belum punya anggaran di bulan berjalan
        List<Kategori> kosong = new ArrayList<>();
        for (Kategori k : kategoriTerakhir) {
            if (!k.getTipe().equals("KELUAR")) {
                continue;
            }
            boolean sudahAda = false;
            for (RingkasanAnggaran r : daftar) {
                Anggaran a = r.anggaran();
                if (a.getBulan() == bulan.getMonthValue() && a.getTahun() == bulan.getYear()
                        && a.getKategori().getIdKategori() == k.getIdKategori()) {
                    sudahAda = true;
                    break;
                }
            }
            if (!sudahAda) {
                kosong.add(k);
            }
        }
        belumDiatur = kosong;
        return daftar;
    }

    @Override
    protected void sesudahMuat() {
        nilaiBatas.setText(Tema.rupiah(totalBatas));
        nilaiTerpakai.setText(Tema.rupiah(totalTerpakai));
        BigDecimal sisa = totalBatas.subtract(totalTerpakai);
        nilaiSisa.setText(Tema.rupiah(sisa));
        nilaiSisa.setForeground(sisa.signum() < 0 ? Tema.KELUAR : Tema.MASUK);
    }

    @Override
    protected Object[] barisUntuk(RingkasanAnggaran r) {
        Anggaran a = r.anggaran();
        return new Object[]{a.getKategori().getNamaKategori(),
            YearMonth.of(a.getTahun(), a.getBulan()).format(FORMAT_BULAN),
            Tema.rupiah(a.getBatas()), Tema.rupiah(r.terpakai()),
            Tema.rupiah(r.sisa()), r.status()};
    }

    @Override
    protected String deskripsi(RingkasanAnggaran r) {
        Anggaran a = r.anggaran();
        return "anggaran " + a.getKategori().getNamaKategori() + " "
                + YearMonth.of(a.getTahun(), a.getBulan()).format(FORMAT_BULAN);
    }

    // Satu kartu putus-putus per kategori pengeluaran yang belum punya anggaran bulan ini
    @Override
    protected List<Usulan> daftarUsulan() {
        List<Usulan> hasil = new ArrayList<>();
        for (Kategori k : belumDiatur) {
            String teks = "<html><div style='text-align:center'>" + aman(k.getNamaKategori())
                    + "<br><font color='#64748B' size='-1'>Belum ada anggaran bulan ini</font>"
                    + "<br><br>+ Atur batas</div></html>";
            hasil.add(new Usulan(teks, () -> tampilkanFormTambah(k)));
        }
        return hasil;
    }

    private static String aman(String teks) {
        return teks.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    @Override
    protected void aksiTambah() {
        tampilkanFormTambah(null);
    }

    private void tampilkanFormTambah(Kategori awal) {
        List<Kategori> keluar = kategoriTerakhir.stream()
                .filter(k -> k.getTipe().equals("KELUAR")).collect(Collectors.toList());
        if (keluar.isEmpty()) {
            tampilkanGalat("Belum ada kategori pengeluaran. Tambahkan dulu di menu Kategori.");
            return;
        }
        JComboBox<Kategori> kategori = new JComboBox<>(keluar.toArray(new Kategori[0]));
        if (awal != null) {
            for (Kategori k : keluar) {
                if (k.getIdKategori() == awal.getIdKategori()) {
                    kategori.setSelectedItem(k);
                }
            }
        }
        JComboBox<Periode> periode = new JComboBox<>(daftarPeriode());
        periode.setSelectedIndex(1); // bulan berjalan
        JTextField batas = new JTextField();
        Tema.gayaiField(batas);

        if (tampilkanForm("Tambah Anggaran",
                new String[]{"Kategori", "Bulan", "Batas (Rp)"},
                new JComponent[]{kategori, periode, batas})) {
            int idKategori = ((Kategori) kategori.getSelectedItem()).getIdKategori();
            YearMonth bulan = ((Periode) periode.getSelectedItem()).bulan;
            String teksBatas = batas.getText();
            jalankan(() -> kontrol.tambahAnggaran(idKategori, bulan.getMonthValue(),
                    bulan.getYear(), bacaNominal(teksBatas, "Batas anggaran")));
        }
    }

    @Override
    protected void aksiUbah(RingkasanAnggaran r) {
        Anggaran a = r.anggaran();
        // tanpa desimal: titik dibaca sebagai pemisah ribuan oleh bacaNominal
        JTextField batas = new JTextField(a.getBatas().toBigInteger().toString());
        Tema.gayaiField(batas);
        JLabel info = Tema.label(a.getKategori().getNamaKategori() + ", "
                + YearMonth.of(a.getTahun(), a.getBulan()).format(FORMAT_BULAN),
                Tema.FONT, Tema.TEKS_PUDAR);

        if (tampilkanForm("Ubah Batas Anggaran",
                new String[]{"Anggaran", "Batas baru (Rp)"}, new JComponent[]{info, batas})) {
            int id = a.getIdAnggaran();
            String teksBatas = batas.getText();
            jalankan(() -> kontrol.ubahBatasAnggaran(id, bacaNominal(teksBatas, "Batas anggaran")));
        }
    }

    @Override
    protected void aksiHapus(RingkasanAnggaran r) {
        int id = r.anggaran().getIdAnggaran();
        jalankan(() -> kontrol.hapusAnggaran(id));
    }

    private static Periode[] daftarPeriode() {
        YearMonth sekarang = YearMonth.now();
        Periode[] hasil = new Periode[12];
        for (int i = 0; i < hasil.length; i++) {
            hasil[i] = new Periode(sekarang.plusMonths(i - 1));
        }
        return hasil;
    }
}