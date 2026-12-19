package view;

import controller.KontrolKeuangan;
import exception.KeuanganException;
import model.Dompet;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

// [ATRIBUSI AI] Kerangka PanelDompet dibuat dengan bantuan Claude (Anthropic),
public class PanelDompet extends PanelCrud<Dompet> {
    private static final String[] JENIS = {"Tunai", "Bank", "E-Wallet"};
    private final KontrolKeuangan kontrol;
    private final JLabel nilaiTotal = Tema.label("-", Tema.FONT_ANGKA, Tema.AKSEN_GELAP);
    private final JLabel nilaiJumlah = Tema.label("-", Tema.FONT_ANGKA, Tema.TEKS);
    private final JLabel nilaiTerbesar = Tema.label("-", Tema.FONT_ANGKA, Tema.TEKS);
    // diisi di thread latar belakang, dibaca saat menggambar kartu
    private volatile BigDecimal totalSaldo = BigDecimal.ZERO;
    private volatile int jumlahDompet;
    private volatile String dompetTerbesar = "-";

    public PanelDompet(KontrolKeuangan kontrol) {
        super("Dompet", "Tempat uangmu disimpan. Saldo hanya berubah lewat transaksi.",
                new String[]{"Nama dompet", "Jenis", "Saldo"});
        this.kontrol = kontrol;

        JPanel ringkasan = new JPanel(new GridLayout(1, 3, 14, 0));
        ringkasan.setOpaque(false);
        ringkasan.add(kartuAngka("Total saldo", nilaiTotal));
        ringkasan.add(kartuAngka("Jumlah dompet", nilaiJumlah));
        ringkasan.add(kartuAngka("Saldo terbesar", nilaiTerbesar));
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

    @Override
    protected String teksKartuTambah() {
        return "+ Tambah dompet";
    }

    @Override
    protected JComponent isiKartu(Dompet d) {
        JLabel nama = Tema.label(d.getNamaDompet(), Tema.FONT_TEBAL, Tema.TEKS);

        JPanel kananAtas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        kananAtas.setOpaque(false);
        kananAtas.add(lencanaJenis(d.getJenis()));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(nama, BorderLayout.WEST);
        atas.add(kananAtas, BorderLayout.EAST);

        JLabel ket = Tema.label("Saldo", Tema.FONT_KECIL, Tema.TEKS_PUDAR);
        JLabel saldo = Tema.label(Tema.rupiah(d.getSaldo()), Tema.FONT_ANGKA,
                d.getSaldo().signum() < 0 ? Tema.KELUAR : Tema.TEKS);
        ket.setAlignmentX(Component.LEFT_ALIGNMENT);
        saldo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel tengah = new JPanel();
        tengah.setOpaque(false);
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        tengah.add(ket);
        tengah.add(saldo);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setOpaque(false);
        isi.add(atas, BorderLayout.NORTH);
        isi.add(tengah, BorderLayout.CENTER);

        // porsi dompet ini terhadap total saldo
        if (totalSaldo.signum() > 0 && d.getSaldo().signum() >= 0) {
            int persen = Math.min(100, d.getSaldo().multiply(BigDecimal.valueOf(100))
                    .divide(totalSaldo, 0, RoundingMode.HALF_UP).intValue());
            Tema.BilahProgres bilah = new Tema.BilahProgres();
            bilah.setPreferredSize(new java.awt.Dimension(100, 8));
            bilah.setPersen(persen);
            bilah.setWarna(Tema.BILAH_AMAN);
            JPanel porsi = new JPanel(new BorderLayout(0, 6));
            porsi.setOpaque(false);
            porsi.add(bilah, BorderLayout.NORTH);
            porsi.add(Tema.label(persen + "% dari total saldo", Tema.FONT_KECIL, Tema.TEKS_PUDAR),
                    BorderLayout.SOUTH);
            isi.add(porsi, BorderLayout.SOUTH);
        }
        return isi;
    }

    private static Tema.Lencana lencanaJenis(String jenis) {
        if ("Bank".equalsIgnoreCase(jenis)) {
            return new Tema.Lencana(jenis, new Color(0xE0F2FE), new Color(0x075985));
        }
        if ("Tunai".equalsIgnoreCase(jenis)) {
            return new Tema.Lencana(jenis, new Color(0xFEF3C7), new Color(0x92400E));
        }
        if ("E-Wallet".equalsIgnoreCase(jenis)) {
            return new Tema.Lencana(jenis, new Color(0xEDE9FE), new Color(0x5B21B6));
        }
        return new Tema.Lencana(String.valueOf(jenis), Tema.JALUR_BILAH, Tema.TEKS);
    }

    @Override
    protected List<Dompet> ambilData() throws KeuanganException {
        List<Dompet> daftar = kontrol.daftarDompet();
        BigDecimal total = BigDecimal.ZERO;
        Dompet terbesar = null;
        for (Dompet d : daftar) {
            total = total.add(d.getSaldo());
            if (terbesar == null || d.getSaldo().compareTo(terbesar.getSaldo()) > 0) {
                terbesar = d;
            }
        }
        totalSaldo = total;
        jumlahDompet = daftar.size();
        dompetTerbesar = terbesar == null ? "-" : terbesar.getNamaDompet();
        return daftar;
    }

    @Override
    protected void sesudahMuat() {
        nilaiTotal.setText(Tema.rupiah(totalSaldo));
        nilaiJumlah.setText(String.valueOf(jumlahDompet));
        nilaiTerbesar.setText(dompetTerbesar);
    }

    @Override
    protected Object[] barisUntuk(Dompet d) {
        return new Object[]{d.getNamaDompet(), d.getJenis(), Tema.rupiah(d.getSaldo())};
    }

    @Override
    protected String deskripsi(Dompet d) {
        return "dompet " + d.getNamaDompet();
    }

    @Override
    protected void aksiTambah() {
        JTextField nama = new JTextField();
        Tema.gayaiField(nama);
        JComboBox<String> jenis = new JComboBox<>(JENIS);
        JTextField saldo = new JTextField("0");
        Tema.gayaiField(saldo);

        if (tampilkanForm("Tambah Dompet",
                new String[]{"Nama dompet", "Jenis", "Saldo awal (Rp)"},
                new JComponent[]{nama, jenis, saldo})) {
            String namaBaru = nama.getText();
            String jenisBaru = (String) jenis.getSelectedItem();
            String saldoBaru = saldo.getText();
            jalankan(() -> kontrol.tambahDompet(namaBaru, jenisBaru,
                    bacaNominal(saldoBaru, "Saldo awal")));
        }
    }

    @Override
    protected void aksiUbah(Dompet d) {
        JTextField nama = new JTextField(d.getNamaDompet());
        Tema.gayaiField(nama);
        JComboBox<String> jenis = new JComboBox<>(JENIS);
        jenis.setSelectedItem(d.getJenis());
        JLabel info = Tema.label("Saldo saat ini " + Tema.rupiah(d.getSaldo())
                + " (berubah lewat transaksi)", Tema.FONT_KECIL, Tema.TEKS_PUDAR);

        if (tampilkanForm("Ubah Dompet",
                new String[]{"Nama dompet", "Jenis", "Saldo"},
                new JComponent[]{nama, jenis, info})) {
            int id = d.getIdDompet();
            String namaBaru = nama.getText();
            String jenisBaru = (String) jenis.getSelectedItem();
            jalankan(() -> kontrol.ubahDompet(id, namaBaru, jenisBaru));
        }
    }

    @Override
    protected void aksiHapus(Dompet d) {
        int id = d.getIdDompet();
        jalankan(() -> kontrol.hapusDompet(id));
    }
}