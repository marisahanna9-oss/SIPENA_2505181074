package exception;

public class SaldoTidakCukupException extends KeuanganException {
    public SaldoTidakCukupException(String namaDompet) {
        super("Saldo dompet \"" + namaDompet + "\" tidak cukup untuk transaksi ini.");
    }
}