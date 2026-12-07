package util;

import exception.KesalahanBerkasException;
import model.Ekspor;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

// [ATRIBUSI AI] Kerangka EksporCsv dibuat dengan bantuan Claude (Anthropic).
public final class EksporCsv {
    private EksporCsv() { }

    public static int tulis(String jalur, String judul, List<? extends Ekspor> data)
            throws KesalahanBerkasException {
        try (BufferedWriter w = Files.newBufferedWriter(Paths.get(jalur), StandardCharsets.UTF_8)) {
            w.write(judul);
            w.newLine();
            for (Ekspor item : data) {
                w.write(item.toCsvRow());
                w.newLine();
            }
            return data.size();
        } catch (IOException e) {
            throw new KesalahanBerkasException("Berkas \"" + jalur + "\" gagal ditulis. "
                    + "Pastikan lokasinya dapat ditulis dan berkas tidak sedang dibuka di program lain.", e);
        }
    }
}