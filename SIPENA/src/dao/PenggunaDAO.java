package dao;

import exception.AutentikasiGagalException;
import exception.KesalahanBasisDataException;
import exception.PenggunaSudahAdaException;
import model.Pengguna;
import util.PengelolaKataSandi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// [ATRIBUSI AI] Kerangka PenggunaDAO (pendaftaran dan login) dibuat dengan bantuan
// Claude (Anthropic), mengikuti pola DompetDAO.
public class PenggunaDAO {
    private static final int KODE_DUPLIKAT_MYSQL = 1062;
    private final KoneksiDB koneksi;

    public PenggunaDAO() throws KesalahanBasisDataException {
        this.koneksi = KoneksiDB.getInstance();
    }

    public Pengguna daftar(String namaLengkap, String username, char[] kataSandi)
            throws KesalahanBasisDataException, PenggunaSudahAdaException {
        String sql = "INSERT INTO pengguna (nama_lengkap, username, kata_sandi) VALUES (?, ?, ?)";
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, namaLengkap);
            ps.setString(2, username);
            ps.setString(3, PengelolaKataSandi.buatHash(kataSandi));
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    return new Pengguna(kunci.getInt(1), namaLengkap, username);
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == KODE_DUPLIKAT_MYSQL) {
                throw new PenggunaSudahAdaException(username);
            }
            throw new KesalahanBasisDataException("Pendaftaran gagal disimpan.", e);
        }
        throw new KesalahanBasisDataException("Pendaftaran gagal: id pengguna tidak diperoleh.", null);
    }

    /** Pesan gagal sengaja sama untuk username tidak ada dan kata sandi salah. */
    public Pengguna masuk(String username, char[] kataSandi)
            throws KesalahanBasisDataException, AutentikasiGagalException {
        String sql = "SELECT id_pengguna, nama_lengkap, username, kata_sandi "
                + "FROM pengguna WHERE username = ?";
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PengelolaKataSandi.cocok(kataSandi, rs.getString("kata_sandi"))) {
                    return new Pengguna(rs.getInt("id_pengguna"),
                            rs.getString("nama_lengkap"), rs.getString("username"));
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Proses masuk gagal diproses.", e);
        }
        throw new AutentikasiGagalException();
    }
}