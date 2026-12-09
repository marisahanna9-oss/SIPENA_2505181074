package view;

import controller.KontrolKeuangan;
import controller.RingkasanAnggaran;
import exception.KeuanganException;
import model.Anggaran;
import model.Kategori;
import java.awt.Component;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;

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
    private volatile List<Kategori> kategoriTerakhir = new ArrayList<>();

    public PanelAnggaran(KontrolKeuangan kontrol) {
        super("Anggaran",
                "Batas pengeluaran per kategori setiap bulan. Status mengikuti pengeluaranmu.",
                new String[]{"Kategori", "Bulan", "Batas", "Terpakai", "Sisa", "Status"});
        this.kontrol = kontrol;
        getTabel().getColumnModel().getColumn(5).setCellRenderer(new RendererStatus());
    }

    @Override
    protected List<RingkasanAnggaran> ambilData() throws KeuanganException {
        // thread latar belakang: tidak menyentuh komponen Swing
        kategoriTerakhir = kontrol.daftarKategori();
        return kontrol.ringkasanAnggaran();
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

    @Override
    protected void aksiTambah() {
        List<Kategori> keluar = kategoriTerakhir.stream()
                .filter(k -> k.getTipe().equals("KELUAR")).collect(Collectors.toList());
        if (keluar.isEmpty()) {
            tampilkanGalat("Belum ada kategori pengeluaran. Tambahkan dulu di menu Kategori.");
            return;
        }
        JComboBox<Kategori> kategori = new JComboBox<>(keluar.toArray(new Kategori[0]));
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

    private static class RendererStatus extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai,
                boolean terpilih, boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(t, nilai, terpilih, fokus, baris, kolom);
            String teks = String.valueOf(nilai);
            setFont(Tema.FONT_TEBAL);
            if (!terpilih) {
                setForeground(teks.equals("MELEWATI BATAS") ? Tema.KELUAR
                        : teks.equals("MENDEKATI BATAS") ? Tema.PERINGATAN : Tema.MASUK);
            }
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return this;
        }
    }
}