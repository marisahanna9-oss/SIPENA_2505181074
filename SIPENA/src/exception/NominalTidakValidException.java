package exception;

public class NominalTidakValidException extends KeuanganException {
    public NominalTidakValidException() {
        super("Nominal harus lebih besar dari nol.");
    }
}