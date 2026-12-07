package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

// [ATRIBUSI AI] Kerangka pengelola kata sandi (PBKDF2 dengan garam acak) dibuat
// dengan bantuan Claude (Anthropic).
public final class PengelolaKataSandi {
    private static final int ITERASI = 120_000;
    private static final int PANJANG_KUNCI_BIT = 256;

    private PengelolaKataSandi() { }

    public static String buatHash(char[] kataSandi) {
        byte[] garam = new byte[16];
        new SecureRandom().nextBytes(garam);
        byte[] hash = turunkan(kataSandi, garam, ITERASI);
        return ITERASI + ":" + Base64.getEncoder().encodeToString(garam)
                + ":" + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean cocok(char[] kataSandi, String tersimpan) {
        try {
            String[] bagian = tersimpan.split(":");
            if (bagian.length != 3) {
                return false;
            }
            int iterasi = Integer.parseInt(bagian[0]);
            byte[] garam = Base64.getDecoder().decode(bagian[1]);
            byte[] diharapkan = Base64.getDecoder().decode(bagian[2]);
            return MessageDigest.isEqual(diharapkan, turunkan(kataSandi, garam, iterasi));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] turunkan(char[] kataSandi, byte[] garam, int iterasi) {
        try {
            PBEKeySpec spek = new PBEKeySpec(kataSandi, garam, iterasi, PANJANG_KUNCI_BIT);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spek).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Algoritma hashing tidak tersedia.", e);
        }
    }
}