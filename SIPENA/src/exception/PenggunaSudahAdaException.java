package exception;

public class PenggunaSudahAdaException extends KeuanganException {
    public PenggunaSudahAdaException(String username) {
        super("Username \"" + username + "\" sudah dipakai. Pilih username lain.");
    }
}