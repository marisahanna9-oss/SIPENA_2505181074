package view;

import controller.KontrolKeuangan;
import exception.KeuanganException;
import model.Dompet;
import model.TargetTabungan;
import java.awt.Color;
import java.awt.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.TableCellRenderer;

// [ATRIBUSI AI] Kerangka PanelTarget (tabel target tabungan dengan bilah progres) dibuat
// dengan bantuan Claude (Anthropic), turunan PanelCrud. Hitungan progres ada di
// TargetTabungan, bukan di kelas ini.
public class PanelTarget extends PanelCrud<TargetTabungan> {
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));

    private final KontrolKeuangan kontrol;
    private volatile List<Dompet> dompetTerakhir = new ArrayList<>();

    public PanelTarget(KontrolKeuangan kontrol) {
        super("Target Tabungan",
                "Menabung = transfer uang ke dompet target. Progres dihitung dari saldo dompetnya.",
                new String[]{"Target", "Dompet", "Nominal target", "Terkumpul",
                    "Progres", "Perlu per bulan", "Tenggat"});
        this.kontrol = kontrol;
        getTabel().getColumnModel().getColumn(4).setCellRenderer(new RendererProgres());
    }

    @Override
    protected List<TargetTabungan> ambilData() throws KeuanganException {
        // thread latar belakang: tidak menyentuh komponen Swing
        dompetTerakhir = kontrol.daftarDompet();
        return kontrol.daftarTarget();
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

    /** Menampilkan angka persen 0 sampai 100 sebagai bilah progres. */
    private static class RendererProgres extends JProgressBar implements TableCellRenderer {
        RendererProgres() {
            super(0, 100);
            setStringPainted(true);
            setBorderPainted(false);
            setForeground(Tema.AKSEN_GELAP);
            setBackground(new Color(0xE2E8E6));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai,
                boolean terpilih, boolean fokus, int baris, int kolom) {
            int persen = Integer.parseInt(String.valueOf(nilai));
            setValue(persen);
            setString(persen + "%");
            return this;
        }
    }
}