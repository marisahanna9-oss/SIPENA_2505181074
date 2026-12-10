package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// [ATRIBUSI AI] Kerangka tes dibuat dengan bantuan Claude (Anthropic). Tes memeriksa nilai
// batas pencapaian target (tepat, kurang satu rupiah, melebihi) dan hitungan per bulan.
class TargetTabunganTest {
    private final LocalDate hari = LocalDate.of(2026, 1, 15);

    private TargetTabungan target(String saldo, String nominal, LocalDate tenggat) {
        Dompet d = new Dompet(1, "Tabungan", "Bank", new BigDecimal(saldo));
        return new TargetTabungan(1, "Laptop", d, new BigDecimal(nominal), tenggat);
    }

    @Test
    @DisplayName("Saldo tepat sama dengan target dianggap tercapai, progres 100 persen")
    void saldoTepatSamaDenganTarget() {
        TargetTabungan t = target("8000000", "8000000", LocalDate.of(2026, 7, 15));
        assertTrue(t.sudahTercapai());
        assertEquals(100.0, t.hitungProgres(), 0.001);
        assertEquals(0, BigDecimal.ZERO.compareTo(t.hitungSisa()));
        assertEquals(0, BigDecimal.ZERO.compareTo(t.hitungKebutuhanPerBulan(hari)));
    }

    @Test
    @DisplayName("Saldo kurang satu rupiah dari target belum tercapai")
    void saldoKurangSatuRupiah() {
        TargetTabungan t = target("7999999", "8000000", LocalDate.of(2026, 7, 15));
        assertFalse(t.sudahTercapai());
        assertTrue(t.hitungProgres() < 100.0);
        assertEquals(0, BigDecimal.ONE.compareTo(t.hitungSisa()));
    }

    @Test
    @DisplayName("Saldo melebihi target tidak membuat progres lebih dari 100 persen")
    void saldoMelebihiTarget() {
        TargetTabungan t = target("9000000", "8000000", LocalDate.of(2026, 7, 15));
        assertEquals(100.0, t.hitungProgres(), 0.001);
    }

    @Test
    @DisplayName("Kebutuhan per bulan dibagi rata ke sisa bulan sampai tenggat")
    void kebutuhanPerBulan() {
        TargetTabungan t = target("0", "1200000", LocalDate.of(2026, 7, 15));
        assertEquals(0, new BigDecimal("200000").compareTo(t.hitungKebutuhanPerBulan(hari)));
    }

    @Test
    @DisplayName("Tenggat yang sudah lewat terdeteksi bila target belum tercapai")
    void tenggatLewat() {
        assertTrue(target("0", "1000", LocalDate.of(2026, 1, 14)).tenggatLewat(hari));
        assertFalse(target("1000", "1000", LocalDate.of(2026, 1, 14)).tenggatLewat(hari));
    }
}