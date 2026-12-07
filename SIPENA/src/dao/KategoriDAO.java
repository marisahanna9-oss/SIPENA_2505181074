package dao;

import exception.DataTidakDitemukanException;
import exception.KesalahanBasisDataException;
import model.Kategori;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// [ATRIBUSI AI] Kerangka KategoriDAO dibuat dengan bantuan Claude,
// mengikuti pola DompetDAO.
public class KategoriDAO {
    private final KoneksiDB koneksi;

    public KategoriDAO() throws KesalahanBasisDataException {
        this.koneksi = KoneksiDB.getInstance();
    }

    public void simpan(Kategori k) throws KesalahanBasisDataException {
        String sql = "INSERT INTO kategori (nama_kategori, tipe) VALUES (?, ?)";
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, k.getNamaKategori());
            ps.setString(2, k.getTipe());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    k.setIdKategori(kunci.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Kategori gagal disimpan.", e);
        }
    }

    public List<Kategori> semua() throws KesalahanBasisDataException {
        String sql = "SELECT id_kategori, nama_kategori, tipe FROM kategori ORDER BY id_kategori";
        List<Kategori> hasil = new ArrayList<>();
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(dariBaris(rs));
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Daftar kategori gagal dimuat.", e);
        }
        return hasil;
    }

    public Kategori cari(int id) throws KesalahanBasisDataException, DataTidakDitemukanException {
        String sql = "SELECT id_kategori, nama_kategori, tipe FROM kategori WHERE id_kategori = ?";
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return dariBaris(rs);
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Kategori gagal dicari.", e);
        }
        throw new DataTidakDitemukanException("kategori");
    }

    public void perbarui(Kategori k) throws KesalahanBasisDataException, DataTidakDitemukanException {
        String sql = "UPDATE kategori SET nama_kategori = ?, tipe = ? WHERE id_kategori = ?";
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getNamaKategori());
            ps.setString(2, k.getTipe());
            ps.setInt(3, k.getIdKategori());
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("kategori");
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Kategori gagal diperbarui.", e);
        }
    }

    public void hapus(int id) throws KesalahanBasisDataException, DataTidakDitemukanException {
        String sql = "DELETE FROM kategori WHERE id_kategori = ?";
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("kategori");
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException(
                    "Kategori gagal dihapus. Mungkin masih dipakai transaksi atau anggaran.", e);
        }
    }

    private Kategori dariBaris(ResultSet rs) throws SQLException {
        return new Kategori(rs.getInt("id_kategori"), rs.getString("nama_kategori"),
                rs.getString("tipe"));
    }
}