package model;

import exception.KeuanganException;
import exception.NominalTidakValidException;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Pemasukan extends Transaksi {

    public Pemasukan(int id, Dompet dompet, Kategori kategori, BigDecimal nominal,
                     LocalDate tanggal, String keterangan) throws NominalTidakValidException {
        super(id, dompet, kategori, nominal, tanggal, keterangan);
    }

    @Override
    public void terapkan() throws KeuanganException {
        getDompet().tambahSaldo(getNominal());
    }

    @Override
    public String getJenis() {
        return "PEMASUKAN";
    }
}