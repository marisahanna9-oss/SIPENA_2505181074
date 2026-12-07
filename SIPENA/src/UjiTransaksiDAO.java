import dao.DompetDAO;
import dao.KategoriDAO;
import dao.TransaksiDAO;
import exception.KeuanganException;
import model.Dompet;
import model.Kategori;
import model.Pengeluaran;
import model.Transaksi;
import model.Transfer;
import java.math.BigDecimal;
import java.time.LocalDate;

// [ATRIBUSI AI] Kerangka uji TransaksiDAO dibuat dengan bantuan Claude (Anthropic).
public class UjiTransaksiDAO {
    public static void main(String[] args) throws KeuanganException {
        DompetDAO dompetDao = new DompetDAO();
        KategoriDAO kategoriDao = new KategoriDAO();
        TransaksiDAO transaksiDao = new TransaksiDAO();

        Dompet bri = dompetDao.cari(1);
        Dompet tunai = dompetDao.cari(2);
        Kategori makan = kategoriDao.cari(2);
        Kategori lainnya = kategoriDao.cari(4);

        System.out.println("Saldo sebelum  : BRI " + bri.getSaldo() + ", Tunai " + tunai.getSaldo());

        transaksiDao.simpan(new Pengeluaran(0, tunai, makan,
                new BigDecimal("25000"), LocalDate.now(), "Makan siang"));
        transaksiDao.simpan(new Transfer(0, bri, tunai, lainnya,
                new BigDecimal("200000"), LocalDate.now(), "Tarik tunai"));

        try {
            transaksiDao.simpan(new Pengeluaran(0, tunai, makan,
                    new BigDecimal("9000000"), LocalDate.now(), "Terlalu besar"));
        } catch (KeuanganException e) {
            System.out.println("GAGAL: " + e.getMessage());
        }

        System.out.println("\n--- Transaksi di database ---");
        for (Transaksi t : transaksiDao.semua()) {
            System.out.println(t.getIdTransaksi() + " | " + t.getJenis() + " | "
                    + t.getDompet().getNamaDompet() + " | " + t.getNominal());
        }

        System.out.println("\nSaldo di database: BRI " + dompetDao.cari(1).getSaldo()
                + ", Tunai " + dompetDao.cari(2).getSaldo());
    }
}