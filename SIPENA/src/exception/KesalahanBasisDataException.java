package exception;

public class KesalahanBasisDataException extends KeuanganException {
    public KesalahanBasisDataException(String pesan, Throwable penyebab) {
        super(pesan);
        initCause(penyebab);
    }
}