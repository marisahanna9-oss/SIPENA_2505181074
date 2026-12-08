package controller;

import dao.PenggunaDAO;
import exception.DataTidakValidException;
import exception.KesalahanBasisDataException;
import exception.KeuanganException;
import model.Pengguna;
import java.util.Arrays;

// [ATRIBUSI AI] Kerangka KontrolAutentikasi dibuat dengan
// bantuan Claude Kelas ini tidak menyebut komponen Swing.
public class KontrolAutentikasi {
    private static final int MIN_PANJANG_SANDI = 6;
    private final PenggunaDAO dao;

    public KontrolAutentikasi() throws KesalahanBasisDataException {
        this.dao = new PenggunaDAO();
    }

    public Pengguna masuk(String username, char[] kataSandi) throws KeuanganException {
        if (username == null || username.isBlank() || kataSandi == null || kataSandi.length == 0) {
            throw new DataTidakValidException("Username dan kata sandi harus diisi.");
        }
        return dao.masuk(username.trim(), kataSandi);
    }

    public Pengguna daftar(String namaLengkap, String username, char[] kataSandi, char[] ulangi)
            throws KeuanganException {
        if (namaLengkap == null || namaLengkap.isBlank()) {
            throw new DataTidakValidException("Nama lengkap tidak boleh kosong.");
        }
        if (username == null || !username.trim().matches("[A-Za-z0-9_]{3,30}")) {
            throw new DataTidakValidException(
                    "Username harus 3 sampai 30 karakter berupa huruf, angka, atau garis bawah.");
        }
        if (kataSandi == null || kataSandi.length < MIN_PANJANG_SANDI) {
            throw new DataTidakValidException("Kata sandi minimal " + MIN_PANJANG_SANDI + " karakter.");
        }
        if (!Arrays.equals(kataSandi, ulangi)) {
            throw new DataTidakValidException("Kata sandi dan ulangannya tidak sama.");
        }
        return dao.daftar(namaLengkap.trim(), username.trim(), kataSandi);
    }
}