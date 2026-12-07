package dao;

import exception.DataTidakDitemukanException;
import exception.KesalahanBasisDataException;
import model.Dompet;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// [ATRIBUSI AI] Kerangka DompetDAO dibuat dengan bantuan Claude (Anthropic).
public class DompetDAO {
    private final KoneksiDB koneksi;

    public DompetDAO() throws KesalahanBasisDataException {
        this.koneksi = KoneksiDB.getInstance();
    }

    public void simpan(Dompet d, int idPengguna) throws KesalahanBasisDataException {
        String sql = "INSERT INTO dompet (id_pengguna, nama_dompet, jenis, saldo) VALUES (?, ?, ?, ?)";
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idPengguna);
            ps.setString(2, d.getNamaDompet());
            ps.setString(3, d.getJenis());
            ps.setBigDecimal(4, d.getSaldo());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    d.setIdDompet(kunci.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Dompet gagal disimpan.", e);
        }
    }

    public List<Dompet> semua(int idPengguna) throws KesalahanBasisDataException {
        String sql = "SELECT id_dompet, nama_dompet, jenis, saldo FROM dompet "
                + "WHERE id_pengguna = ? ORDER BY id_dompet";
        List<Dompet> hasil = new ArrayList<>();
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(dariBaris(rs));
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Daftar dompet gagal dimuat.", e);
        }
        return hasil;
    }

    /** Dompet milik orang lain diperlakukan sama seperti dompet yang tidak ada. */
    public Dompet cari(int id, int idPengguna)
            throws KesalahanBasisDataException, DataTidakDitemukanException {
        String sql = "SELECT id_dompet, nama_dompet, jenis, saldo FROM dompet "
                + "WHERE id_dompet = ? AND id_pengguna = ?";
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return dariBaris(rs);
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Dompet gagal dicari.", e);
        }
        throw new DataTidakDitemukanException("dompet");
    }

    public void perbarui(Dompet d, int idPengguna)
            throws KesalahanBasisDataException, DataTidakDitemukanException {
        String sql = "UPDATE dompet SET nama_dompet = ?, jenis = ?, saldo = ? "
                + "WHERE id_dompet = ? AND id_pengguna = ?";
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getNamaDompet());
            ps.setString(2, d.getJenis());
            ps.setBigDecimal(3, d.getSaldo());
            ps.setInt(4, d.getIdDompet());
            ps.setInt(5, idPengguna);
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("dompet");
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Dompet gagal diperbarui.", e);
        }
    }

    public void hapus(int id, int idPengguna)
            throws KesalahanBasisDataException, DataTidakDitemukanException {
        String sql = "DELETE FROM dompet WHERE id_dompet = ? AND id_pengguna = ?";
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, idPengguna);
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("dompet");
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException(
                    "Dompet gagal dihapus. Mungkin masih dipakai oleh transaksi.", e);
        }
    }

    private Dompet dariBaris(ResultSet rs) throws SQLException {
        return new Dompet(rs.getInt("id_dompet"), rs.getString("nama_dompet"),
                rs.getString("jenis"), rs.getBigDecimal("saldo"));
    }
}