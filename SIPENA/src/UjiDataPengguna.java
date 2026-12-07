import dao.DompetDAO;
import dao.PenggunaDAO;
import exception.DataTidakDitemukanException;
import exception.KeuanganException;
import exception.PenggunaSudahAdaException;
import model.Dompet;
import model.Pengguna;

// [ATRIBUSI AI] Kerangka uji pemisahan data antarpengguna dibuat dengan bantuan
// Claude (Anthropic).
public class UjiDataPengguna {
    public static void main(String[] args) throws KeuanganException {
        PenggunaDAO penggunaDao = new PenggunaDAO();
        DompetDAO dompetDao = new DompetDAO();

        Pengguna saya = penggunaDao.masuk("marisa", "rahasia123".toCharArray());

        try {
            penggunaDao.daftar("Pengguna Tamu", "tamu", "tamu12345".toCharArray());
        } catch (PenggunaSudahAdaException e) {
            System.out.println("(pengguna tamu sudah ada, dipakai lagi)");
        }
        Pengguna tamu = penggunaDao.masuk("tamu", "tamu12345".toCharArray());

        System.out.println("--- Dompet milik " + saya.getUsername() + " ---");
        for (Dompet d : dompetDao.semua(saya.getIdPengguna())) {
            System.out.println(d.getIdDompet() + " | " + d.getNamaDompet() + " | " + d.getSaldo());
        }

        System.out.println("\nJumlah dompet milik tamu: "
                + dompetDao.semua(tamu.getIdPengguna()).size());

        try {
            dompetDao.cari(1, tamu.getIdPengguna());
            System.out.println("BAHAYA: tamu bisa membuka dompet milik orang lain!");
        } catch (DataTidakDitemukanException e) {
            System.out.println("GAGAL (memang seharusnya): " + e.getMessage());
        }
    }
}