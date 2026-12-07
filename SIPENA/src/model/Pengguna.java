package model;

public class Pengguna {
    private final int idPengguna;
    private final String namaLengkap;
    private final String username;

    public Pengguna(int idPengguna, String namaLengkap, String username) {
        this.idPengguna = idPengguna;
        this.namaLengkap = namaLengkap;
        this.username = username;
    }

    public int getIdPengguna() { return idPengguna; }
    public String getNamaLengkap() { return namaLengkap; }
    public String getUsername() { return username; }
}