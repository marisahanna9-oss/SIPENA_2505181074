import model.Dompet;
import model.Kategori;
import model.Pemasukan;
import model.Pengeluaran;
import model.Transaksi;
import model.Transfer;
import exception.KeuanganException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Anggaran;
import model.Ekspor;
import dao.KoneksiDB;
// [ATRIBUSI AI] Kerangka Main (uji polimorfisme, pengurutan dengan lambda, dan
// total per kategori dengan Map) dibuat dengan bantuan Claude.
public class Main {
    public static void main(String[] args) throws KeuanganException {
        Dompet bri = new Dompet(1, "BRI", "Bank", new BigDecimal("2000000"));
        Dompet tunai = new Dompet(2, "Tunai", "Tunai", new BigDecimal("100000"));

        Kategori uangSaku = new Kategori(1, "Uang Saku", "MASUK");
        Kategori makan = new Kategori(2, "Makan", "KELUAR");
        Kategori transport = new Kategori(3, "Transport", "KELUAR");
        Kategori lainnya = new Kategori(4, "Lainnya", "KELUAR");

        List<Transaksi> daftar = new ArrayList<>();
        daftar.add(new Pemasukan(1, tunai, uangSaku, new BigDecimal("500000"), LocalDate.now(), "Uang saku"));
        daftar.add(new Pengeluaran(2, tunai, makan, new BigDecimal("25000"), LocalDate.now(), "Makan siang"));
        daftar.add(new Pengeluaran(3, tunai, makan, new BigDecimal("900000"), LocalDate.now(), "Uji gagal"));
        daftar.add(new Transfer(4, bri, tunai, lainnya, new BigDecimal("200000"), LocalDate.now(), "Tarik tunai"));
        daftar.add(new Pengeluaran(5, tunai, transport, new BigDecimal("15000"), LocalDate.now(), "Ongkos angkot"));

        List<Transaksi> berhasil = new ArrayList<>();
        for (Transaksi t : daftar) {
            try {
                t.terapkan();
                berhasil.add(t);
                System.out.println("OK    #" + t.getIdTransaksi() + " " + t.getJenis() + " " + t.getNominal());
            } catch (KeuanganException e) {
                System.out.println("GAGAL #" + t.getIdTransaksi() + " " + t.getJenis() + " -> " + e.getMessage());
            }
        }
        System.out.println("Saldo BRI   : " + bri.getSaldo());
        System.out.println("Saldo Tunai : " + tunai.getSaldo());

        berhasil.sort((a, b) -> b.getNominal().compareTo(a.getNominal()));
        System.out.println("\n--- Diurutkan dari nominal terbesar ---");
        for (Transaksi t : berhasil) {
            System.out.println(t.getJenis() + " " + t.getNominal() + " (" + t.getKeterangan() + ")");
        }

        Map<Kategori, BigDecimal> totalPengeluaran = new LinkedHashMap<>();
        for (Transaksi t : berhasil) {
            if (t.getJenis().equals("PENGELUARAN")) {
                totalPengeluaran.merge(t.getKategori(), t.getNominal(), BigDecimal::add);
            }
        }
        System.out.println("\n--- Total pengeluaran per kategori ---");
        totalPengeluaran.forEach((kat, total) ->
                System.out.println(kat.getNamaKategori() + ": " + total));
        
        Anggaran anggaranMakan = new Anggaran(1, makan, 12, 2026, new BigDecimal("1500000"));
        List<Ekspor> bisaDiekspor = new ArrayList<>();
        bisaDiekspor.addAll(berhasil);
        bisaDiekspor.add(anggaranMakan);

        System.out.println("\n--- Baris CSV ---");
        for (Ekspor item : bisaDiekspor) {
            System.out.println(item.toCsvRow());
            
        System.out.println("\n--- Uji koneksi MySQL ---");
        System.out.println("Koneksi berhasil: " + KoneksiDB.getInstance().uji());
        }
    }
    
    
}