package model;

import java.math.BigDecimal;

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
}