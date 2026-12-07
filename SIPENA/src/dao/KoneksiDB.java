package dao;

import exception.KesalahanBasisDataException;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// [ATRIBUSI AI] Kerangka KoneksiDB (Singleton + pembacaan db.properties) dibuat
// dengan bantuan Claude .
public class KoneksiDB {
    private static KoneksiDB instance;
    private final Properties config = new Properties();

    private KoneksiDB() throws KesalahanBasisDataException {
        try (FileInputStream in = new FileInputStream("db.properties")) {
            config.load(in);
        } catch (IOException e) {
            throw new KesalahanBasisDataException(
                    "Berkas db.properties tidak ditemukan atau tidak dapat dibaca.", e);
        }
    }

    public static synchronized KoneksiDB getInstance() throws KesalahanBasisDataException {
        if (instance == null) {
            instance = new KoneksiDB();
        }
        return instance;
    }

    public Connection getConnection() throws KesalahanBasisDataException {
        try {
            return DriverManager.getConnection(
                    config.getProperty("url"),
                    config.getProperty("user"),
                    config.getProperty("password", ""));
        } catch (SQLException e) {
            throw new KesalahanBasisDataException(
                    "Tidak dapat terhubung ke basis data. Pastikan MySQL sudah berjalan.", e);
        }
    }

    public boolean uji() throws KesalahanBasisDataException {
        try (Connection c = getConnection()) {
            return c.isValid(2);
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Pengujian koneksi gagal.", e);
        }
    }
}