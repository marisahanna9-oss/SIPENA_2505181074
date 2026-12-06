package exception;

public class TransferTidakValidException extends KeuanganException {
    public TransferTidakValidException(String alasan) {
        super("Transfer tidak valid: " + alasan);
    }
}