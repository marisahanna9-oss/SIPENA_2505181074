package view;

import controller.KontrolKeuangan;
import exception.KeuanganException;
import model.Dompet;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextField;

// [ATRIBUSI AI] Kerangka PanelDompet dibuat dengan bantuan Claude (Anthropic),
public class PanelDompet extends PanelCrud<Dompet> {
    private static final String[] JENIS = {"Tunai", "Bank", "E-Wallet"};
    private final KontrolKeuangan kontrol;

    public PanelDompet(KontrolKeuangan kontrol) {
        super("Dompet", "Tempat uangmu disimpan. Saldo hanya berubah lewat transaksi.",
                new String[]{"Nama dompet", "Jenis", "Saldo"});
        this.kontrol = kontrol;
    }

    @Override
    protected List<Dompet> ambilData() throws KeuanganException {
        return kontrol.daftarDompet();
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