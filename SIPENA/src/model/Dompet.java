package model;


import java.math.BigDecimal;
import exception.NominalTidakValidException;
import exception.SaldoTidakCukupException;

// [ATRIBUSI AI] Kerangka kelas Dompet dibuat dengan bantuan Claude (Anthropic).
public class Dompet {

    private int idDompet;
    private String namaDompet;
    private String jenis;
    private BigDecimal saldo;
    
    public Dompet(int idDompet, String namaDompet, String jenis, BigDecimal saldo) {
        this.idDompet = idDompet;
        this.namaDompet = namaDompet;
        this.jenis = jenis;
        this.saldo = saldo;
    }
    
    public String getNamaDompet() {
        return namaDompet;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }
    
        public void tambahSaldo(BigDecimal nominal) throws NominalTidakValidException {
        cekNominal(nominal);
        saldo = saldo.add(nominal);
    }

    public void kurangiSaldo(BigDecimal nominal)
            throws NominalTidakValidException, SaldoTidakCukupException {
        cekNominal(nominal);
        if (saldo.compareTo(nominal) < 0) {
            throw new SaldoTidakCukupException(namaDompet);
        }
        saldo = saldo.subtract(nominal);
    }

    private void cekNominal(BigDecimal nominal) throws NominalTidakValidException {
        if (nominal == null || nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new NominalTidakValidException();
        }
    }
    
    public int getIdDompet() {
        return idDompet;
    }

    public String getJenis() {
        return jenis;
    }
    
    public void setIdDompet(int idDompet) { this.idDompet = idDompet; }
    public void setNamaDompet(String namaDompet) { this.namaDompet = namaDompet; }
    public void setJenis(String jenis) { this.jenis = jenis; }
}