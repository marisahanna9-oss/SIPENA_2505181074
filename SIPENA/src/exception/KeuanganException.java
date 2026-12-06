package exception;

// [ATRIBUSI AI] Kerangka kelas eksepsi dibuat dengan bantuan Claude (Anthropic).
public class KeuanganException extends Exception {
    public KeuanganException(String pesan) {
        super(pesan);
    }
}