package view;

import controller.KontrolKeuangan;
import exception.KeuanganException;
import model.Kategori;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;

// [ATRIBUSI AI] Kerangka PanelKategori dibuat dengan bantuan Claude (Anthropic),
public class PanelKategori extends PanelCrud<Kategori> {
    private static final String[] TIPE_TAMPIL = {"Pemasukan", "Pengeluaran"};
    private final KontrolKeuangan kontrol;

    public PanelKategori(KontrolKeuangan kontrol) {
        super("Kategori", "Pengelompokan transaksi. Kategori dipakai bersama semua pengguna.",
                new String[]{"Nama kategori", "Tipe"});
        this.kontrol = kontrol;
    }

    private static String kodeTipe(int indeks) {
        return indeks == 0 ? "MASUK" : "KELUAR";
    }

    @Override
    protected List<Kategori> ambilData() throws KeuanganException {
        return kontrol.daftarKategori();
    }

    @Override
    protected Object[] barisUntuk(Kategori k) {
        String tipe = k.getTipe().equals("MASUK") ? TIPE_TAMPIL[0] : TIPE_TAMPIL[1];
        return new Object[]{k.getNamaKategori(), tipe};
    }

    @Override
    protected String deskripsi(Kategori k) {
        return "kategori " + k.getNamaKategori();
    }

    @Override
    protected void aksiTambah() {
        JTextField nama = new JTextField();
        Tema.gayaiField(nama);
        JComboBox<String> tipe = new JComboBox<>(TIPE_TAMPIL);

        if (tampilkanForm("Tambah Kategori",
                new String[]{"Nama kategori", "Tipe"}, new JComponent[]{nama, tipe})) {
            String namaBaru = nama.getText();
            String kode = kodeTipe(tipe.getSelectedIndex());
            jalankan(() -> kontrol.tambahKategori(namaBaru, kode));
        }
    }

    @Override
    protected void aksiUbah(Kategori k) {
        JTextField nama = new JTextField(k.getNamaKategori());
        Tema.gayaiField(nama);
        JComboBox<String> tipe = new JComboBox<>(TIPE_TAMPIL);
        tipe.setSelectedIndex(k.getTipe().equals("MASUK") ? 0 : 1);

        if (tampilkanForm("Ubah Kategori",
                new String[]{"Nama kategori", "Tipe"}, new JComponent[]{nama, tipe})) {
            int id = k.getIdKategori();
            String namaBaru = nama.getText();
            String kode = kodeTipe(tipe.getSelectedIndex());
            jalankan(() -> kontrol.ubahKategori(id, namaBaru, kode));
        }
    }

    @Override
    protected void aksiHapus(Kategori k) {
        int id = k.getIdKategori();
        jalankan(() -> kontrol.hapusKategori(id));
    }
}