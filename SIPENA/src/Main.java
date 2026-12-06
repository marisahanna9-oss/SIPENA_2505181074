import model.Dompet;
import java.math.BigDecimal;
import exception.KeuanganException;

// [ATRIBUSI AI] Kerangka Main (membuat objek Dompet dan blok try-catch untuk
public class Main {
    public static void main(String[] args) {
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
    }
}