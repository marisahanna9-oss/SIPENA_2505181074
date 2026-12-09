package model;

import exception.KeuanganException;
import exception.NominalTidakValidException;
import java.math.BigDecimal;
import java.time.LocalDate;

// [ATRIBUSI AI] Kerangka abstract class Transaksi dibuat dengan bantuan Claude (Anthropic).

public abstract class Transaksi implements Ekspor {
    private int idTransaksi;
    private final Dompet dompet;
    private Kategori kategori;
    private final BigDecimal nominal;
    private LocalDate tanggal;
    private String keterangan;

    protected Transaksi(int idTransaksi, Dompet dompet, Kategori kategori,
                        BigDecimal nominal, LocalDate tanggal, String keterangan)
            throws NominalTidakValidException {
        if (nominal == null || nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new NominalTidakValidException();
        }
        this.idTransaksi = idTransaksi;
        this.dompet = dompet;
        this.kategori = kategori;
        this.nominal = nominal;
        this.tanggal = tanggal;
        this.keterangan = keterangan == null ? "" : keterangan;
    }

    /** Mengubah saldo dompet sesuai jenis transaksi. */
    public abstract void terapkan() throws KeuanganException;

    /** Membatalkan dampak transaksi pada saldo, kebalikan dari terapkan(). */
    public abstract void batalkan() throws KeuanganException;

    /** @return "PEMASUKAN", "PENGELUARAN", atau "TRANSFER" */
    public abstract String getJenis();

    /** @return true bila kategori boleh dipakai untuk jenis transaksi ini; bawaan: semua boleh */
    public boolean kategoriCocok(Kategori kategori) {
        return true;
    }

    /** Dompet tujuan; bernilai null kecuali pada Transfer. */
    public Dompet getDompetTujuan() {
        return null;
    }

    @Override
    public String toCsvRow() {
        return idTransaksi + "," + getJenis() + "," + tanggal + ","
                + dompet.getNamaDompet() + "," + kategori.getNamaKategori() + ","
                + nominal.toPlainString() + ",\"" + keterangan.replace("\"", "\"\"") + "\"";
    }

    public int getIdTransaksi() { return idTransaksi; }
    public Dompet getDompet() { return dompet; }
    public Kategori getKategori() { return kategori; }
    public BigDecimal getNominal() { return nominal; }
    public LocalDate getTanggal() { return tanggal; }
    public String getKeterangan() { return keterangan; }

    public void setIdTransaksi(int idTransaksi) { this.idTransaksi = idTransaksi; }
    public void setKategori(Kategori kategori) { this.kategori = kategori; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }
}