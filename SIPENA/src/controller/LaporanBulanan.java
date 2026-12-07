package controller;

import model.Kategori;
import model.Transaksi;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// [ATRIBUSI AI] Kerangka LaporanBulanan (pengelompokan dengan Map dan pencarian
// nilai terbesar) dibuat dengan bantuan Claude (Anthropic).
public class LaporanBulanan {
    private final List<Transaksi> daftar;

    public LaporanBulanan(List<Transaksi> daftar) {
        this.daftar = daftar;
    }

    public Map<Kategori, BigDecimal> pengeluaranPerKategori(YearMonth bulan) {
        Map<Kategori, BigDecimal> hasil = new LinkedHashMap<>();
        for (Transaksi t : daftar) {
            if (t.getJenis().equals("PENGELUARAN")
                    && YearMonth.from(t.getTanggal()).equals(bulan)) {
                hasil.merge(t.getKategori(), t.getNominal(), BigDecimal::add);
            }
        }
        return hasil;
    }

    /**
     * Mencari kategori dengan total pengeluaran terbesar pada bulan tertentu.
     * Bila dua kategori sama besar, yang lebih dulu tercatat yang dipilih.
     *
     * @return kategori beserta totalnya, atau kosong bila belum ada pengeluaran
     */
    public Optional<Map.Entry<Kategori, BigDecimal>> kategoriTerbanyak(YearMonth bulan) {
        return pengeluaranPerKategori(bulan).entrySet().stream()
                .max(Map.Entry.comparingByValue());
    }

    /** Total nominal satu jenis transaksi ("PEMASUKAN" atau "PENGELUARAN") pada bulan tertentu. */
    public BigDecimal total(String jenis, YearMonth bulan) {
        BigDecimal jumlah = BigDecimal.ZERO;
        for (Transaksi t : daftar) {
            if (t.getJenis().equals(jenis) && YearMonth.from(t.getTanggal()).equals(bulan)) {
                jumlah = jumlah.add(t.getNominal());
            }
        }
        return jumlah;
    }
}