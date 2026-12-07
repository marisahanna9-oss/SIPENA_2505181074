package exception;

public class KesalahanBerkasException extends KeuanganException {
    public KesalahanBerkasException(String pesan, Throwable penyebab) {
        super(pesan);
        initCause(penyebab);
    }
}