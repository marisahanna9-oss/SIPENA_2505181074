package controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import model.Dompet;
import model.Kategori;
import model.Pengeluaran;
import model.Transaksi;
import model.Transfer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// [ATRIBUSI AI] Kerangka tes dibuat dengan bantuan Claude (Anthropic). Tes memeriksa batas
// antarbulan, ketiadaan pengeluaran, dan aturan bahwa transfer bukan pengeluaran.
class LaporanBulananTest {
    private final Kategori makan = new Kategori(1, "Makan", "KELUAR");
    private final Kategori transport = new Kategori(2, "Transport", "KELUAR");
    private final Dompet dompet = new Dompet(1, "Tunai", "Tunai", new BigDecimal("1000000"));
    private final YearMonth desember = YearMonth.of(2026, 12);

    private Transaksi keluar(int id, Kategori kategori, String nominal, LocalDate tanggal)
            throws Exception {
        return new Pengeluaran(id, dompet, kategori, new BigDecimal(nominal), tanggal, "");
    }

    @Test
    @DisplayName("Kategori terbanyak dipilih berdasarkan jumlah total, bukan banyaknya transaksi")
    void terbanyakBerdasarkanTotal() throws Exception {
        LocalDate tgl = LocalDate.of(2026, 12, 5);
        LaporanBulanan laporan = new LaporanBulanan(List.of(
                keluar(1, makan, "25000", tgl),
                keluar(2, makan, "30000", tgl),
                keluar(3, transport, "50000", tgl)));
        Optional<Map.Entry<Kategori, BigDecimal>> hasil = laporan.kategoriTerbanyak(desember);
        assertTrue(hasil.isPresent());
        assertEquals("Makan", hasil.get().getKey().getNamaKategori());
    }

    @Test
    @DisplayName("Tanpa pengeluaran, kategori terbanyak kosong")
    void tanpaPengeluaran() {
        LaporanBulanan laporan = new LaporanBulanan(List.of());
        assertTrue(laporan.kategoriTerbanyak(desember).isEmpty());
    }

    @Test
    @DisplayName("Pengeluaran tanggal 30 November tidak dihitung pada bulan Desember")
    void batasAntarbulan() throws Exception {
        LaporanBulanan laporan = new LaporanBulanan(List.of(
                keluar(1, makan, "100000", LocalDate.of(2026, 11, 30)),
                keluar(2, transport, "1000", LocalDate.of(2026, 12, 1))));
        assertEquals("Transport", laporan.kategoriTerbanyak(desember).get().getKey().getNamaKategori());
        assertEquals(0, new BigDecimal("1000").compareTo(laporan.total("PENGELUARAN", desember)));
    }

    @Test
    @DisplayName("Transfer tidak dihitung sebagai pengeluaran")
    void transferBukanPengeluaran() throws Exception {
        Dompet lain = new Dompet(2, "BRI", "Bank", new BigDecimal("0"));
        Transaksi transfer = new Transfer(1, dompet, lain, makan, new BigDecimal("5000"),
                LocalDate.of(2026, 12, 5), "");
        LaporanBulanan laporan = new LaporanBulanan(List.of(transfer));
        assertEquals(0, BigDecimal.ZERO.compareTo(laporan.total("PENGELUARAN", desember)));
        assertTrue(laporan.kategoriTerbanyak(desember).isEmpty());
    }

    @Test
    @DisplayName("Dua kategori sama besar: yang lebih dulu tercatat dipilih")
    void totalSamaBesar() throws Exception {
        LocalDate tgl = LocalDate.of(2026, 12, 5);
        LaporanBulanan laporan = new LaporanBulanan(List.of(
                keluar(1, makan, "1000", tgl), keluar(2, transport, "1000", tgl)));
        assertEquals("Makan", laporan.kategoriTerbanyak(desember).get().getKey().getNamaKategori());
    }
}