package model;

import exception.KeuanganException;
import exception.NominalTidakValidException;
import java.math.BigDecimal;
import java.time.LocalDate;

public abstract class Transaksi implements Ekspor {
    private int idTransaksi;
    private Dompet dompet;
    private Kategori kategori;
    private BigDecimal nominal;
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
        this.keterangan = keterangan;
    }

    public abstract void terapkan() throws KeuanganException;

    public abstract String getJenis();

    @Override
    public String toCsvRow() {
        return idTransaksi + "," + getJenis() + "," + tanggal + ","
                + dompet.getNamaDompet() + "," + kategori.getNamaKategori() + ","
                + nominal.toPlainString() + ",\"" + keterangan + "\"";
    }

    public int getIdTransaksi() { return idTransaksi; }
    public Dompet getDompet() { return dompet; }
    public Kategori getKategori() { return kategori; }
    public BigDecimal getNominal() { return nominal; }
    public LocalDate getTanggal() { return tanggal; }
    public String getKeterangan() { return keterangan; }
    
    public void setIdTransaksi(int idTransaksi) { this.idTransaksi = idTransaksi; }
    public Dompet getDompetTujuan() { return null; }
}