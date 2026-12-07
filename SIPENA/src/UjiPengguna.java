import dao.PenggunaDAO;
import exception.AutentikasiGagalException;
import exception.KeuanganException;
import exception.PenggunaSudahAdaException;
import model.Pengguna;

// [ATRIBUSI AI] Kerangka uji PenggunaDAO dibuat dengan bantuan Claude (Anthropic).
public class UjiPengguna {
    public static void main(String[] args) throws KeuanganException {
        PenggunaDAO dao = new PenggunaDAO();

        try {
            Pengguna baru = dao.daftar("Marisa Hanna", "marisa", "rahasia123".toCharArray());
            System.out.println("Terdaftar: " + baru.getUsername() + " (id " + baru.getIdPengguna() + ")");
        } catch (PenggunaSudahAdaException e) {
            System.out.println("Sudah terdaftar sebelumnya, lanjut ke uji login.");
        }

        try {
            dao.daftar("Orang Lain", "marisa", "abc123".toCharArray());
        } catch (PenggunaSudahAdaException e) {
            System.out.println("GAGAL: " + e.getMessage());
        }

        Pengguna masuk = dao.masuk("marisa", "rahasia123".toCharArray());
        System.out.println("Masuk berhasil: " + masuk.getNamaLengkap());

        try {
            dao.masuk("marisa", "salah".toCharArray());
        } catch (AutentikasiGagalException e) {
            System.out.println("GAGAL: " + e.getMessage());
        }
    }
}