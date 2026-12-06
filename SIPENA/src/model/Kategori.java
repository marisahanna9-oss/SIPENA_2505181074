package model;
import java.util.Objects;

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
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return idKategori == ((Kategori) o).idKategori;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idKategori);
    }
}