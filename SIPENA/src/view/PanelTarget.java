package view;

import controller.KontrolKeuangan;
import exception.KeuanganException;
import model.Dompet;
import model.TargetTabungan;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;

// [ATRIBUSI AI] Kerangka PanelTarget (kartu target tabungan dengan bilah progres) dibuat
// dengan bantuan Claude (Anthropic), turunan PanelCrud. Hitungan progres ada di
// TargetTabungan, bukan di kelas ini.
public class PanelTarget extends PanelCrud<TargetTabungan> {
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));

    private final KontrolKeuangan kontrol;
    private final JLabel nilaiTerkumpul = Tema.label("-", Tema.FONT_ANGKA, Tema.AKSEN_GELAP);
    private final JLabel nilaiAktif = Tema.label("-", Tema.FONT_ANGKA, Tema.TEKS);
    private final JLabel nilaiTerdekat = Tema.label("-", Tema.FONT_ANGKA, Tema.TEKS);
    private volatile List<Dompet> dompetTerakhir = new ArrayList<>();
    // diisi di thread latar belakang, dibaca saat memperbarui ringkasan
    private volatile BigDecimal totalTerkumpul = BigDecimal.ZERO;
    private volatile int jumlahAktif;
    private volatile String tenggatTerdekat = "-";

    public PanelTarget(KontrolKeuangan kontrol) {
        super("Target Tabungan",
                "Menabung = transfer uang ke dompet target. Progres dihitung dari saldo dompetnya.",
                new String[]{"Target", "Dompet", "Nominal target", "Terkumpul",
                    "Progres", "Perlu per bulan", "Tenggat"});
        this.kontrol = kontrol;

        JPanel ringkasan = new JPanel(new GridLayout(1, 3, 14, 0));
        ringkasan.setOpaque(false);
        ringkasan.add(kartuAngka("Total terkumpul", nilaiTerkumpul));
        ringkasan.add(kartuAngka("Target aktif", nilaiAktif));
        ringkasan.add(kartuAngka("Tenggat terdekat", nilaiTerdekat));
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

    // Tampilkan sebagai kartu, dua per baris, bukan tabel
    @Override
    protected boolean modeKartu() {
        return true;
    }

    @Override
    protected int kolomKartu() {
        return 2;
    }

    // Kartu bergaris putus-putus setelah kartu terakhir, sama seperti halaman Dompet
    @Override
    protected String teksKartuTambah() {
        return "+ Target baru";
    }

    @Override
    protected JComponent isiKartu(TargetTabungan t) {
        LocalDate hariIni = LocalDate.now();
        int persen = (int) Math.floor(t.hitungProgres());
        boolean tercapai = t.sudahTercapai();
        boolean lewat = t.tenggatLewat(hariIni);
        String kebutuhan = tercapai ? "Target tercapai"
                : lewat ? "Tenggat sudah lewat"
                : "Perlu menabung " + Tema.rupiah(t.hitungKebutuhanPerBulan(hariIni)) + " per bulan";
        Color warna = tercapai ? Tema.MASUK : lewat ? Tema.KELUAR : Tema.BILAH_AMAN;

        // baris 1: nama target di kiri, dompet dan tenggat di kanan
        JPanel baris1 = new JPanel(new BorderLayout());
        baris1.setOpaque(false);
        baris1.add(Tema.label(t.getNamaTarget(), Tema.FONT.deriveFont(Font.BOLD, 16f), Tema.TEKS),
                BorderLayout.WEST);
        baris1.add(Tema.label("Dompet " + t.getDompet().getNamaDompet() + "  \u00B7  tenggat "
                + t.getTenggat().format(FORMAT_TANGGAL), Tema.FONT_KECIL, Tema.TEKS_PUDAR),
                BorderLayout.EAST);

        // baris 2: jumlah terkumpul (besar) dan nominal target
        JLabel dari = Tema.label("dari " + Tema.rupiah(t.getNominalTarget()),
                Tema.FONT, Tema.TEKS_PUDAR);
        dari.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        JPanel baris2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        baris2.setOpaque(false);
        baris2.add(Tema.label(Tema.rupiah(t.getDompet().getSaldo()), Tema.FONT_ANGKA, Tema.TEKS));
        baris2.add(dari);

        // baris 3: bilah progres
        Tema.BilahProgres bilah = new Tema.BilahProgres();
        bilah.setPreferredSize(new Dimension(100, 12));
        bilah.setPersen(persen);
        bilah.setWarna(warna);
        JPanel baris3 = new JPanel(new GridBagLayout());
        baris3.setOpaque(false);
        baris3.setBorder(BorderFactory.createEmptyBorder(10, 0, 8, 0));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        baris3.add(bilah, gc);

        // baris 4: persen tercapai dan kebutuhan per bulan
        JPanel baris4 = new JPanel(new BorderLayout());
        baris4.setOpaque(false);
        baris4.add(Tema.label(persen + "% tercapai", Tema.FONT_KECIL, Tema.TEKS_PUDAR),
                BorderLayout.WEST);
        baris4.add(Tema.label(kebutuhan, Tema.FONT_KECIL, Tema.TEKS_PUDAR), BorderLayout.EAST);

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        for (JPanel baris : new JPanel[]{baris1, baris2, baris3, baris4}) {
            baris.setAlignmentX(Component.LEFT_ALIGNMENT);
            isi.add(baris);
            if (baris == baris1) {
                isi.add(Box.createVerticalStrut(10));
            }
        }
        return isi;
    }

    @Override
    protected List<TargetTabungan> ambilData() throws KeuanganException {
        // thread latar belakang: tidak menyentuh komponen Swing
        dompetTerakhir = kontrol.daftarDompet();
        List<TargetTabungan> daftar = kontrol.daftarTarget();

        LocalDate hariIni = LocalDate.now();
        BigDecimal terkumpul = BigDecimal.ZERO;
        Set<Integer> dompetSudahDihitung = new HashSet<>(); // satu dompet bisa dipakai banyak target
        int aktif = 0;
        LocalDate terdekat = null;
        for (TargetTabungan t : daftar) {
            if (dompetSudahDihitung.add(t.getDompet().getIdDompet())) {
                terkumpul = terkumpul.add(t.getDompet().getSaldo());
            }
            if (!t.sudahTercapai()) {
                aktif++;
                if (!t.tenggatLewat(hariIni)
                        && (terdekat == null || t.getTenggat().isBefore(terdekat))) {
                    terdekat = t.getTenggat();
                }
            }
        }
        totalTerkumpul = terkumpul;
        jumlahAktif = aktif;
        tenggatTerdekat = terdekat == null ? "-" : terdekat.format(FORMAT_TANGGAL);
        return daftar;
    }

    @Override
    protected void sesudahMuat() {
        nilaiTerkumpul.setText(Tema.rupiah(totalTerkumpul));
        nilaiAktif.setText(jumlahAktif + " target");
        nilaiTerdekat.setText(tenggatTerdekat);
    }

    @Override
    protected Object[] barisUntuk(TargetTabungan t) {
        LocalDate hariIni = LocalDate.now();
        String perluPerBulan = t.sudahTercapai() ? "Tercapai"
                : t.tenggatLewat(hariIni) ? "Tenggat lewat"
                : Tema.rupiah(t.hitungKebutuhanPerBulan(hariIni));
        return new Object[]{t.getNamaTarget(), t.getDompet().getNamaDompet(),
            Tema.rupiah(t.getNominalTarget()), Tema.rupiah(t.getDompet().getSaldo()),
            Integer.valueOf((int) Math.floor(t.hitungProgres())),
            perluPerBulan, t.getTenggat().format(FORMAT_TANGGAL)};
    }

    @Override
    protected String deskripsi(TargetTabungan t) {
        return "target " + t.getNamaTarget();
    }

    @Override
    protected void aksiTambah() {
        List<Dompet> daftar = dompetTerakhir;
        if (daftar.isEmpty()) {
            tampilkanGalat("Buat dompet dulu di menu Dompet.");
            return;
        }
        JTextField nama = new JTextField();
        Tema.gayaiField(nama);
        JComboBox<Dompet> dompet = new JComboBox<>(daftar.toArray(new Dompet[0]));
        JTextField nominal = new JTextField();
        Tema.gayaiField(nominal);
        JSpinner tenggat = PemilihTanggal.buat(LocalDate.now().plusMonths(6));

        if (tampilkanForm("Tambah Target Tabungan",
                new String[]{"Nama target", "Dompet tabungan", "Nominal target (Rp)", "Tenggat"},
                new JComponent[]{nama, dompet, nominal, tenggat})) {
            String namaBaru = nama.getText();
            int idDompet = ((Dompet) dompet.getSelectedItem()).getIdDompet();
            String teksNominal = nominal.getText();
            LocalDate batasWaktu = PemilihTanggal.baca(tenggat);
            jalankan(() -> kontrol.tambahTarget(namaBaru, idDompet,
                    bacaNominal(teksNominal, "Nominal target"), batasWaktu));
        }
    }

    @Override
    protected void aksiUbah(TargetTabungan t) {
        JOptionPane.showMessageDialog(this,
                "Target tidak dapat diubah. Hapus lalu buat ulang dengan nilai yang benar.",
                "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    protected void aksiHapus(TargetTabungan t) {
        int id = t.getIdTarget();
        jalankan(() -> kontrol.hapusTarget(id));
    }
}