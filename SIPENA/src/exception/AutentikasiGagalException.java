package exception;

public class AutentikasiGagalException extends KeuanganException {
    public AutentikasiGagalException() {
        super("Username atau kata sandi salah.");
    }
}