import controller.LaporanBulanan;
import dao.TransaksiDAO;
import exception.KeuanganException;
import model.Kategori;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;
import java.util.Optional;

// [ATRIBUSI AI] Kerangka uji LaporanBulanan dibuat dengan bantuan Claude (Anthropic).
public class UjiLaporan {
    public static void main(String[] args) throws KeuanganException {
        LaporanBulanan laporan = new LaporanBulanan(new TransaksiDAO().semua());
        YearMonth bulan = YearMonth.now();

        System.out.println("--- Pengeluaran per kategori, " + bulan + " ---");
        laporan.pengeluaranPerKategori(bulan).forEach((kategori, total) ->
                System.out.println(kategori.getNamaKategori() + ": " + total));

        Optional<Map.Entry<Kategori, BigDecimal>> terbanyak = laporan.kategoriTerbanyak(bulan);
        if (terbanyak.isPresent()) {
            System.out.println("\nPengeluaran terbanyak bulan ini: "
                    + terbanyak.get().getKey().getNamaKategori()
                    + " (" + terbanyak.get().getValue() + ")");
        } else {
            System.out.println("\nBelum ada pengeluaran bulan ini.");
        }

        System.out.println("Total pemasukan  : " + laporan.total("PEMASUKAN", bulan));
        System.out.println("Total pengeluaran: " + laporan.total("PENGELUARAN", bulan));
    }
}