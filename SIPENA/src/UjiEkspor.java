import dao.AnggaranDAO;
import dao.TransaksiDAO;
import exception.KeuanganException;
import model.Anggaran;
import util.EksporCsv;
import java.util.List;

// [ATRIBUSI AI] Kerangka uji AnggaranDAO dan ekspor CSV dibuat dengan bantuan
// Claude (Anthropic).
public class UjiEkspor {
    public static void main(String[] args) throws KeuanganException {
        AnggaranDAO anggaranDao = new AnggaranDAO();
        TransaksiDAO transaksiDao = new TransaksiDAO();

        List<Anggaran> daftarAnggaran = anggaranDao.semua();
        System.out.println("--- Anggaran di database ---");
        for (Anggaran a : daftarAnggaran) {
            System.out.println(a.getKategori().getNamaKategori() + " " + a.getBulan()
                    + "/" + a.getTahun() + " batas " + a.getBatas());
        }

        int jumlahTransaksi = EksporCsv.tulis("laporan_transaksi.csv",
                "id,jenis,tanggal,dompet,kategori,nominal,keterangan", transaksiDao.semua());
        int jumlahAnggaran = EksporCsv.tulis("laporan_anggaran.csv",
                "id,kategori,bulan,tahun,batas", daftarAnggaran);

        System.out.println("\n" + jumlahTransaksi + " transaksi ditulis ke laporan_transaksi.csv");
        System.out.println(jumlahAnggaran + " anggaran ditulis ke laporan_anggaran.csv");
    }
}