import model.Dompet;
import java.math.BigDecimal;

// [ATRIBUSI AI] Kerangka Main untuk menguji kelas Dompet dibuat dengan bantuan Claude (Anthropic).
public class Main {
    public static void main(String[] args) {
        Dompet bri = new Dompet(1, "BRI", "Bank", new BigDecimal("2000000"));
        System.out.println("Nama dompet : " + bri.getNamaDompet());
        System.out.println("Saldo       : " + bri.getSaldo());
    }
}