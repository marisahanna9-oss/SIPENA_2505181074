package model;

import exception.NominalTidakValidException;
import exception.SaldoTidakCukupException;
import exception.TransferTidakValidException;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// [ATRIBUSI AI] Kerangka tes dibuat dengan bantuan Claude (Anthropic). 
class TransaksiTest {
    private final Kategori gaji = new Kategori(1, "Gaji", "MASUK");
    private final Kategori makan = new Kategori(2, "Makan", "KELUAR");
    private final LocalDate hari = LocalDate.of(2026, 12, 1);

    private Dompet dompet(int id, String saldo) {
        return new Dompet(id, "Dompet " + id, "Tunai", new BigDecimal(saldo));
    }

    private void assertSaldo(String diharapkan, Dompet d) {
        assertEquals(0, new BigDecimal(diharapkan).compareTo(d.getSaldo()),
                "Saldo seharusnya " + diharapkan + " tetapi " + d.getSaldo());
    }

    @Test
    @DisplayName("Pemasukan menambah saldo dompet")
    void pemasukanMenambahSaldo() throws Exception {
        Dompet d = dompet(1, "1000");
        new Pemasukan(1, d, gaji, new BigDecimal("500"), hari, "Gaji").terapkan();
        assertSaldo("1500", d);
    }

    @Test
    @DisplayName("Pengeluaran tepat sebesar saldo berhasil dan menyisakan nol")
    void pengeluaranTepatSebesarSaldo() throws Exception {
        Dompet d = dompet(1, "1000");
        new Pengeluaran(1, d, makan, new BigDecimal("1000"), hari, "").terapkan();
        assertSaldo("0", d);
    }

    @Test
    @DisplayName("Pengeluaran lebih satu rupiah dari saldo ditolak dan saldo tidak berubah")
    void pengeluaranLebihSatuRupiah() throws Exception {
        Dompet d = dompet(1, "1000");
        Transaksi t = new Pengeluaran(1, d, makan, new BigDecimal("1001"), hari, "");
        assertThrows(SaldoTidakCukupException.class, t::terapkan);
        assertSaldo("1000", d);
    }

    @Test
    @DisplayName("Membatalkan pengeluaran mengembalikan saldo semula")
    void batalkanPengeluaran() throws Exception {
        Dompet d = dompet(1, "1000");
        Transaksi t = new Pengeluaran(1, d, makan, new BigDecimal("400"), hari, "");
        t.terapkan();
        t.batalkan();
        assertSaldo("1000", d);
    }

    @Test
    @DisplayName("Membatalkan pemasukan yang uangnya sudah terpakai ditolak")
    void batalkanPemasukanYangUangnyaTerpakai() throws Exception {
        Dompet d = dompet(1, "0");
        Transaksi masuk = new Pemasukan(1, d, gaji, new BigDecimal("500"), hari, "");
        masuk.terapkan();
        new Pengeluaran(2, d, makan, new BigDecimal("450"), hari, "").terapkan();
        assertThrows(SaldoTidakCukupException.class, masuk::batalkan);
        assertSaldo("50", d);
    }

    @Test
    @DisplayName("Transfer memindahkan saldo dari dompet asal ke dompet tujuan")
    void transferMemindahkanSaldo() throws Exception {
        Dompet asal = dompet(1, "1000");
        Dompet tujuan = dompet(2, "100");
        new Transfer(1, asal, tujuan, makan, new BigDecimal("300"), hari, "").terapkan();
        assertSaldo("700", asal);
        assertSaldo("400", tujuan);
    }

    @Test
    @DisplayName("Transfer ke dompet yang sama ditolak")
    void transferKeDompetSama() {
        Dompet a = dompet(1, "1000");
        assertThrows(TransferTidakValidException.class,
                () -> new Transfer(1, a, a, makan, new BigDecimal("100"), hari, ""));
    }

    @Test
    @DisplayName("Transaksi dengan nominal nol tidak dapat dibuat")
    void nominalNolDitolak() {
        Dompet d = dompet(1, "1000");
        assertThrows(NominalTidakValidException.class,
                () -> new Pengeluaran(1, d, makan, BigDecimal.ZERO, hari, ""));
    }

    @Test
    @DisplayName("Pemasukan hanya cocok dengan kategori MASUK")
    void kategoriPemasukan() throws Exception {
        Transaksi t = new Pemasukan(1, dompet(1, "0"), gaji, new BigDecimal("1"), hari, "");
        assertTrue(t.kategoriCocok(gaji));
        assertFalse(t.kategoriCocok(makan));
    }
}