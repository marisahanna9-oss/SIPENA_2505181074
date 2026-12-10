package util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// [ATRIBUSI AI] Kerangka tes dibuat dengan bantuan Claude (Anthropic).
class PengelolaKataSandiTest {

    @Test
    @DisplayName("Kata sandi yang benar cocok dengan hash-nya")
    void kataSandiBenarCocok() {
        String hash = PengelolaKataSandi.buatHash("rahasia123".toCharArray());
        assertTrue(PengelolaKataSandi.cocok("rahasia123".toCharArray(), hash));
    }

    @Test
    @DisplayName("Kata sandi yang salah satu huruf tidak cocok")
    void kataSandiSalahTidakCocok() {
        String hash = PengelolaKataSandi.buatHash("rahasia123".toCharArray());
        assertFalse(PengelolaKataSandi.cocok("rahasia124".toCharArray(), hash));
    }

    @Test
    @DisplayName("Hash tidak memuat kata sandi asli")
    void hashTidakMemuatKataSandiAsli() {
        String hash = PengelolaKataSandi.buatHash("rahasia123".toCharArray());
        assertFalse(hash.contains("rahasia123"));
    }

    @Test
    @DisplayName("Kata sandi yang sama menghasilkan hash berbeda karena garam acak")
    void garamMembuatHashBerbeda() {
        String satu = PengelolaKataSandi.buatHash("rahasia123".toCharArray());
        String dua = PengelolaKataSandi.buatHash("rahasia123".toCharArray());
        assertNotEquals(satu, dua);
    }

    @Test
    @DisplayName("Hash dengan format rusak ditolak tanpa menimbulkan error")
    void formatHashRusak() {
        assertFalse(PengelolaKataSandi.cocok("x".toCharArray(), "bukan-hash"));
        assertFalse(PengelolaKataSandi.cocok("x".toCharArray(), "120000:@@@:@@@"));
    }
}