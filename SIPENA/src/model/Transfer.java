package model;

import exception.KeuanganException;
import exception.TransferTidakValidException;
import java.math.BigDecimal;
import java.time.LocalDate;

// [ATRIBUSI AI] Kerangka turunan Transfer dibuat dengan bantuan Claude (Anthropic).
public class Transfer extends Transaksi {
    private Dompet dompetTujuan;

    public Transfer(int id, Dompet dompetAsal, Dompet dompetTujuan, Kategori kategori,
                    BigDecimal nominal, LocalDate tanggal, String keterangan)
            throws KeuanganException {
        super(id, dompetAsal, kategori, nominal, tanggal, keterangan);
        if (dompetTujuan == null) {
            throw new TransferTidakValidException("dompet tujuan belum dipilih.");
        }
        if (dompetTujuan.getIdDompet() == dompetAsal.getIdDompet()) {
            throw new TransferTidakValidException("dompet asal dan tujuan tidak boleh sama.");
        }
        this.dompetTujuan = dompetTujuan;
    }

    @Override
    public void terapkan() throws KeuanganException {
        getDompet().kurangiSaldo(getNominal());
        dompetTujuan.tambahSaldo(getNominal());
    }

    @Override
    public String getJenis() {
        return "TRANSFER";
    }

    @Override
    public Dompet getDompetTujuan() {
        return dompetTujuan;
    }
    
    @Override
    public void batalkan() throws KeuanganException {
        dompetTujuan.kurangiSaldo(getNominal());
        getDompet().tambahSaldo(getNominal());
    }
}