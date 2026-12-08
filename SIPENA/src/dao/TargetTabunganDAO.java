package dao;

import exception.DataTidakDitemukanException;
import exception.KesalahanBasisDataException;
import model.Dompet;
import model.TargetTabungan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// [ATRIBUSI AI] Kerangka TargetTabunganDAO dibuat dengan bantuan Claude.
public class TargetTabunganDAO {
    private final KoneksiDB koneksi;

    public TargetTabunganDAO() throws KesalahanBasisDataException {
        this.koneksi = KoneksiDB.getInstance();
    }

    public void simpan(TargetTabungan t, int idPengguna) throws KesalahanBasisDataException {
        String sql = "INSERT INTO target_tabungan (id_pengguna, id_dompet, nama_target, "
                + "nominal_target, tenggat) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idPengguna);
            ps.setInt(2, t.getDompet().getIdDompet());
            ps.setString(3, t.getNamaTarget());
            ps.setBigDecimal(4, t.getNominalTarget());
            ps.setDate(5, java.sql.Date.valueOf(t.getTenggat()));
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    t.setIdTarget(kunci.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Target tabungan gagal disimpan.", e);
        }
    }

    public List<TargetTabungan> semua(int idPengguna) throws KesalahanBasisDataException {
        Map<Integer, Dompet> dompetPeta = new HashMap<>();
        for (Dompet d : new DompetDAO().semua(idPengguna)) {
            dompetPeta.put(d.getIdDompet(), d);
        }
        String sql = "SELECT id_target, id_dompet, nama_target, nominal_target, tenggat "
                + "FROM target_tabungan WHERE id_pengguna = ? ORDER BY tenggat, id_target";
        List<TargetTabungan> hasil = new ArrayList<>();
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new TargetTabungan(rs.getInt("id_target"),
                            rs.getString("nama_target"),
                            dompetPeta.get(rs.getInt("id_dompet")),
                            rs.getBigDecimal("nominal_target"),
                            rs.getDate("tenggat").toLocalDate()));
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Daftar target tabungan gagal dimuat.", e);
        }
        return hasil;
    }

    public void hapus(int id, int idPengguna)
            throws KesalahanBasisDataException, DataTidakDitemukanException {
        String sql = "DELETE FROM target_tabungan WHERE id_target = ? AND id_pengguna = ?";
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, idPengguna);
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("target tabungan");
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Target tabungan gagal dihapus.", e);
        }
    }
}