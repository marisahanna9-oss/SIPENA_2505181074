import model.Dompet;
import model.Kategori;
import model.Transaksi;
import model.Pemasukan;
import model.Pengeluaran;
import exception.KeuanganException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// [ATRIBUSI AI] Kerangka Main (membuat objek Dompet dan blok try-catch untuk
public class Main {
    public static void main(String[] args) throws KeuanganException {   // <-- throws ditambahkan DI SINI
        Dompet bri = new Dompet(1, "BRI", "Bank", new BigDecimal("2000000"));
        System.out.println("Nama dompet : " + bri.getNamaDompet());
        System.out.println("Saldo       : " + bri.getSaldo());

        try {
            bri.kurangiSaldo(new BigDecimal("25000"));
            System.out.println("Saldo setelah makan siang: " + bri.getSaldo());
            bri.kurangiSaldo(new BigDecimal("9000000"));
            System.out.println("Baris ini tidak akan tercetak");
        } catch (KeuanganException e) {
            System.out.println("GAGAL: " + e.getMessage());
        }
        
        Dompet tunai = new Dompet(2, "Tunai", "Tunai", new BigDecimal("100000"));
        Kategori uangSaku = new Kategori(1, "Uang Saku", "MASUK");
        Kategori makan = new Kategori(2, "Makan", "KELUAR");

        List<Transaksi> daftar = new ArrayList<>();
        daftar.add(new Pemasukan(1, tunai, uangSaku, new BigDecimal("500000"), LocalDate.now(), "Uang saku"));
        daftar.add(new Pengeluaran(2, tunai, makan, new BigDecimal("25000"), LocalDate.now(), "Makan siang"));
        daftar.add(new Pengeluaran(3, tunai, makan, new BigDecimal("900000"), LocalDate.now(), "Uji gagal"));

        for (Transaksi t : daftar) {
            try {
                t.terapkan();
                System.out.println("OK    #" + t.getIdTransaksi() + " " + t.getJenis() + " " + t.getNominal());
            } catch (KeuanganException e) {
                System.out.println("GAGAL #" + t.getIdTransaksi() + " " + t.getJenis() + " -> " + e.getMessage());
            }
        }
        System.out.println("Saldo Tunai: " + tunai.getSaldo());
    }
}