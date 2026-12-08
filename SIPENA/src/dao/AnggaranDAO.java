package dao;

import exception.DataTidakDitemukanException;
import exception.KesalahanBasisDataException;
import model.Anggaran;
import model.Kategori;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// [ATRIBUSI AI] Kerangka AnggaranDAO (dibatasi per pengguna) dibuat dengan bantuan
// Claude (Anthropic), mengikuti pola DompetDAO.
public class AnggaranDAO {
    private final KoneksiDB koneksi;

    public AnggaranDAO() throws KesalahanBasisDataException {
        this.koneksi = KoneksiDB.getInstance();
    }

    public void simpan(Anggaran a, int idPengguna) throws KesalahanBasisDataException {
        String sql = "INSERT INTO anggaran (id_pengguna, id_kategori, bulan, tahun, batas) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idPengguna);
            ps.setInt(2, a.getKategori().getIdKategori());
            ps.setInt(3, a.getBulan());
            ps.setInt(4, a.getTahun());
            ps.setBigDecimal(5, a.getBatas());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    a.setIdAnggaran(kunci.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Anggaran gagal disimpan.", e);
        }
    }

    public List<Anggaran> semua(int idPengguna) throws KesalahanBasisDataException {
        Map<Integer, Kategori> kategoriPeta = new HashMap<>();
        for (Kategori k : new KategoriDAO().semua()) {
            kategoriPeta.put(k.getIdKategori(), k);
        }
        String sql = "SELECT id_anggaran, id_kategori, bulan, tahun, batas FROM anggaran "
                + "WHERE id_pengguna = ? ORDER BY tahun, bulan, id_anggaran";
        List<Anggaran> hasil = new ArrayList<>();
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Anggaran(rs.getInt("id_anggaran"),
                            kategoriPeta.get(rs.getInt("id_kategori")),
                            rs.getInt("bulan"), rs.getInt("tahun"), rs.getBigDecimal("batas")));
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Daftar anggaran gagal dimuat.", e);
        }
        return hasil;
    }

    public void perbarui(Anggaran a, int idPengguna)
            throws KesalahanBasisDataException, DataTidakDitemukanException {
        String sql = "UPDATE anggaran SET id_kategori = ?, bulan = ?, tahun = ?, batas = ? "
                + "WHERE id_anggaran = ? AND id_pengguna = ?";
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, a.getKategori().getIdKategori());
            ps.setInt(2, a.getBulan());
            ps.setInt(3, a.getTahun());
            ps.setBigDecimal(4, a.getBatas());
            ps.setInt(5, a.getIdAnggaran());
            ps.setInt(6, idPengguna);
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("anggaran");
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Anggaran gagal diperbarui.", e);
        }
    }

    public void hapus(int id, int idPengguna)
            throws KesalahanBasisDataException, DataTidakDitemukanException {
        String sql = "DELETE FROM anggaran WHERE id_anggaran = ? AND id_pengguna = ?";
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, idPengguna);
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("anggaran");
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Anggaran gagal dihapus.", e);
        }
    }
}