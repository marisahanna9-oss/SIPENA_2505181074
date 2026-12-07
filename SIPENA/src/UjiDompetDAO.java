import dao.DompetDAO;
import exception.KeuanganException;
import model.Dompet;
import java.math.BigDecimal;

// [ATRIBUSI AI] Kerangka uji DompetDAO dibuat dengan bantuan Claude.
public class UjiDompetDAO {
    public static void main(String[] args) throws KeuanganException {
        DompetDAO dao = new DompetDAO();

        System.out.println("--- Daftar dompet di database ---");
        for (Dompet d : dao.semua()) {
            System.out.println(d.getIdDompet() + " | " + d.getNamaDompet()
                    + " | " + d.getJenis() + " | " + d.getSaldo());
        }

        Dompet dana = new Dompet(0, "DANA", "E-Wallet", new BigDecimal("50000"));
        dao.simpan(dana);
        System.out.println("\nDompet baru tersimpan dengan id " + dana.getIdDompet());

        dana.setNamaDompet("DANA Utama");
        dao.perbarui(dana);
        System.out.println("Setelah diubah: " + dao.cari(dana.getIdDompet()).getNamaDompet());

        dao.hapus(dana.getIdDompet());
        System.out.println("Setelah dihapus, dompet itu dicari lagi...");
        try {
            dao.cari(dana.getIdDompet());
        } catch (KeuanganException e) {
            System.out.println("GAGAL: " + e.getMessage());
        }
    }
}