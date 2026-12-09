package model;

import exception.KeuanganException;
import exception.NominalTidakValidException;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Pengeluaran extends Transaksi {

    public Pengeluaran(int id, Dompet dompet, Kategori kategori, BigDecimal nominal,
                       LocalDate tanggal, String keterangan) throws NominalTidakValidException {
        super(id, dompet, kategori, nominal, tanggal, keterangan);
    }

    @Override
    public void terapkan() throws KeuanganException {
        getDompet().kurangiSaldo(getNominal());
    }

    @Override
    public String getJenis() {
        return "PENGELUARAN";
    }
    
    @Override
    public void batalkan() throws KeuanganException {
        getDompet().tambahSaldo(getNominal());
    }

    @Override
    public boolean kategoriCocok(Kategori kategori) {
        return kategori.getTipe().equals("KELUAR");
    }
}