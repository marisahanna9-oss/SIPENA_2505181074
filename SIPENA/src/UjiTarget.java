import controller.KontrolKeuangan;
import dao.PenggunaDAO;
import exception.KeuanganException;
import model.Dompet;
import model.Pengguna;
import model.TargetTabungan;
import java.math.BigDecimal;
import java.time.LocalDate;

// [ATRIBUSI AI] Kerangka uji target tabungan dibuat dengan bantuan Claude (Anthropic).
public class UjiTarget {
    public static void main(String[] args) throws KeuanganException {
        Pengguna saya = new PenggunaDAO().masuk("marisa", "rahasia123".toCharArray());
        KontrolKeuangan kontrol = new KontrolKeuangan(saya);

        Dompet tunai = kontrol.daftarDompet().get(1);
        kontrol.tambahTarget("Beli laptop", tunai.getIdDompet(),
                new BigDecimal("8000000"), LocalDate.of(2027, 6, 30));

        try {
            kontrol.tambahTarget("Terlambat", tunai.getIdDompet(),
                    new BigDecimal("1000"), LocalDate.of(2020, 1, 1));
        } catch (KeuanganException e) {
            System.out.println("DITOLAK: " + e.getMessage());
        }

        for (TargetTabungan t : kontrol.daftarTarget()) {
            System.out.println(t.getNamaTarget() + " | dompet " + t.getDompet().getNamaDompet()
                    + " | target " + t.getNominalTarget()
                    + " | progres " + t.hitungProgres() + "%"
                    + " | sisa " + t.hitungSisa()
                    + " | perlu per bulan " + t.hitungKebutuhanPerBulan(LocalDate.now()));
        }
    }
}