package exception;

public class DataTidakDitemukanException extends KeuanganException {
    public DataTidakDitemukanException(String jenisData) {
        super("Data " + jenisData + " tidak ditemukan.");
    }
}