package model;

public class Kategori {
    private int idKategori;
    private String namaKategori;
    private String tipe; // "MASUK" atau "KELUAR"

    public Kategori(int idKategori, String namaKategori, String tipe) {
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
        this.tipe = tipe;
    }

    public int getIdKategori() { return idKategori; }
    public String getNamaKategori() { return namaKategori; }
    public String getTipe() { return tipe; }
}