package controller;

import model.Anggaran;
import java.math.BigDecimal;


public record RingkasanAnggaran(Anggaran anggaran, BigDecimal terpakai,
                                BigDecimal sisa, String status) { }