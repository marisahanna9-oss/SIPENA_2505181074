package model;

import java.math.BigDecimal;

// [ATRIBUSI AI] Kerangka kelas Anggaran dibuat dengan bantuan Claude (Anthropic).
public class Anggaran implements Ekspor {
    private int idAnggaran;
    private Kategori kategori;
    private int bulan;
    private int tahun;
    private BigDecimal batas;

    public Anggaran(int idAnggaran, Kategori kategori, int bulan, int tahun, BigDecimal batas) {
        this.idAnggaran = idAnggaran;
        this.kategori = kategori;
        this.bulan = bulan;
        this.tahun = tahun;
        this.batas = batas;
    }

    public BigDecimal hitungSisa(BigDecimal terpakai) {
        return batas.subtract(terpakai);
    }

    @Override
    public String toCsvRow() {
        return idAnggaran + "," + kategori.getNamaKategori() + ","
                + bulan + "," + tahun + "," + batas.toPlainString();
    }

    public int getIdAnggaran() { return idAnggaran; }
    public Kategori getKategori() { return kategori; }
    public int getBulan() { return bulan; }
    public int getTahun() { return tahun; }
    public BigDecimal getBatas() { return batas; }
    
    public void setIdAnggaran(int idAnggaran) { this.idAnggaran = idAnggaran; }
    public void setBatas(BigDecimal batas) { this.batas = batas; }
}