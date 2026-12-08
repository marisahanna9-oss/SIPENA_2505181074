import controller.KontrolKeuangan;
import dao.PenggunaDAO;
import exception.KeuanganException;
import model.Anggaran;
import model.Dompet;
import model.Kategori;
import model.Pengguna;
import model.Transaksi;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

// [ATRIBUSI AI] Kerangka uji KontrolKeuangan dibuat dengan bantuan Claude (Anthropic).
public class UjiKontrol {
    public static void main(String[] args) throws KeuanganException {
        Pengguna saya = new PenggunaDAO().masuk("marisa", "rahasia123".toCharArray());
        KontrolKeuangan kontrol = new KontrolKeuangan(saya);

        Dompet bri = kontrol.daftarDompet().get(0);
        Kategori makan = kontrol.daftarKategori().stream()
                .filter(k -> k.getNamaKategori().equals("Makan")).findFirst().get();
        Kategori uangSaku = kontrol.daftarKategori().stream()
                .filter(k -> k.getNamaKategori().equals("Uang Saku")).findFirst().get();

        System.out.println("Saldo " + bri.getNamaDompet() + " sebelum: " + bri.getSaldo());
        kontrol.catatPengeluaran(bri.getIdDompet(), makan.getIdKategori(),
                new BigDecimal("25000"), LocalDate.now(), "Makan siang");
        System.out.println("Saldo setelah   : "
                + kontrol.daftarDompet().get(0).getSaldo());

        coba(() -> kontrol.catatPengeluaran(bri.getIdDompet(), uangSaku.getIdKategori(),
                new BigDecimal("1000"), LocalDate.now(), "Salah kategori"));
        coba(() -> kontrol.catatPengeluaran(bri.getIdDompet(), makan.getIdKategori(),
                BigDecimal.ZERO, LocalDate.now(), "Nominal nol"));
        coba(() -> kontrol.catatPengeluaran(bri.getIdDompet(), makan.getIdKategori(),
                new BigDecimal("999999999"), LocalDate.now(), "Terlalu besar"));
        coba(() -> kontrol.tambahDompet("  ", "Tunai", BigDecimal.ZERO));

        System.out.println("\n--- Transaksi bulan ini ---");
        for (Transaksi t : kontrol.saring(YearMonth.now(), null)) {
            System.out.println(t.getTanggal() + " | " + t.getJenis() + " | "
                    + t.getKategori().getNamaKategori() + " | " + t.getNominal());
        }

        System.out.println("\n--- Anggaran ---");
        for (Anggaran a : kontrol.daftarAnggaran()) {
            System.out.println(a.getKategori().getNamaKategori() + " " + a.getBulan() + "/"
                    + a.getTahun() + " sisa " + kontrol.sisaAnggaran(a)
                    + " -> " + kontrol.statusAnggaran(a));
        }
    }

    private interface Aksi {
        void jalankan() throws KeuanganException;
    }

    private static void coba(Aksi aksi) {
        try {
            aksi.jalankan();
            System.out.println("BAHAYA: seharusnya ditolak, tetapi berhasil!");
        } catch (KeuanganException e) {
            System.out.println("DITOLAK: " + e.getMessage());
        }
    }
}