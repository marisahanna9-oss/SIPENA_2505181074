package model;

import exception.NominalTidakValidException;
import exception.SaldoTidakCukupException;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// [ATRIBUSI AI] Kerangka tes dibuat dengan bantuan Claude (Anthropic). Kasus uji memeriksa
// nilai batas (saldo tepat sama, lebih satu sen, nominal nol) dan keadaan gagal.
class DompetTest {

    private Dompet buat(String saldo) {
        return new Dompet(1, "Uji", "Tunai", new BigDecimal(saldo));
    }

    private void assertSaldo(String diharapkan, Dompet d) {
        assertEquals(0, new BigDecimal(diharapkan).compareTo(d.getSaldo()),
                "Saldo seharusnya " + diharapkan + " tetapi " + d.getSaldo());
    }

    @Test
    @DisplayName("Mengurangi saldo tepat sebesar saldo berhasil dan menyisakan nol")
    void kurangiTepatSebesarSaldo() throws Exception {
        Dompet d = buat("100000");
        d.kurangiSaldo(new BigDecimal("100000"));
        assertSaldo("0", d);
    }

    @Test
    @DisplayName("Mengurangi saldo lebih satu sen dari saldo ditolak dan saldo tidak berubah")
    void kurangiLebihSatuSen() {
        Dompet d = buat("100000");
        assertThrows(SaldoTidakCukupException.class,
                () -> d.kurangiSaldo(new BigDecimal("100000.01")));
        assertSaldo("100000", d);
    }

    @Test
    @DisplayName("Menambah saldo dengan nominal nol ditolak")
    void tambahNominalNol() {
        Dompet d = buat("5000");
        assertThrows(NominalTidakValidException.class, () -> d.tambahSaldo(BigDecimal.ZERO));
        assertSaldo("5000", d);
    }

    @Test
    @DisplayName("Menambah saldo dengan nominal negatif ditolak")
    void tambahNominalNegatif() {
        Dompet d = buat("5000");
        assertThrows(NominalTidakValidException.class,
                () -> d.tambahSaldo(new BigDecimal("-1")));
        assertSaldo("5000", d);
    }
}