package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// [ATRIBUSI AI] Kerangka TargetTabungan dibuat dengan bantuan Claude.
public class TargetTabungan {
    private int idTarget;
    private final String namaTarget;
    private final Dompet dompet;
    private final BigDecimal nominalTarget;
    private final LocalDate tenggat;

    public TargetTabungan(int idTarget, String namaTarget, Dompet dompet,
                          BigDecimal nominalTarget, LocalDate tenggat) {
        this.idTarget = idTarget;
        this.namaTarget = namaTarget;
        this.dompet = dompet;
        this.nominalTarget = nominalTarget;
        this.tenggat = tenggat;
    }

    public double hitungProgres() {
        double persen = dompet.getSaldo().multiply(BigDecimal.valueOf(100))
                .divide(nominalTarget, 2, RoundingMode.DOWN).doubleValue();
        return Math.min(persen, 100.0);
    }

    /** @return kekurangan menuju target; nol bila sudah tercapai */
    public BigDecimal hitungSisa() {
        return nominalTarget.subtract(dompet.getSaldo()).max(BigDecimal.ZERO);
    }

    public boolean sudahTercapai() {
        return dompet.getSaldo().compareTo(nominalTarget) >= 0;
    }

    public BigDecimal hitungKebutuhanPerBulan(LocalDate hariIni) {
        if (sudahTercapai()) {
            return BigDecimal.ZERO;
        }
        long bulan = Math.max(1, ChronoUnit.MONTHS.between(hariIni, tenggat));
        return hitungSisa().divide(BigDecimal.valueOf(bulan), 2, RoundingMode.CEILING);
    }

    public boolean tenggatLewat(LocalDate hariIni) {
        return !sudahTercapai() && tenggat.isBefore(hariIni);
    }

    public int getIdTarget() { return idTarget; }
    public void setIdTarget(int idTarget) { this.idTarget = idTarget; }
    public String getNamaTarget() { return namaTarget; }
    public Dompet getDompet() { return dompet; }
    public BigDecimal getNominalTarget() { return nominalTarget; }
    public LocalDate getTenggat() { return tenggat; }
}