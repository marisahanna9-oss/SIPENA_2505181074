package dao;

import exception.KesalahanBasisDataException;
import exception.KeuanganException;
import model.Dompet;
import model.Kategori;
import model.Pemasukan;
import model.Pengeluaran;
import model.Transaksi;
import model.Transfer;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TransaksiDAO {
    private final KoneksiDB koneksi;

    public TransaksiDAO() throws KesalahanBasisDataException {
        this.koneksi = KoneksiDB.getInstance();
    }

    public void simpan(Transaksi t) throws KeuanganException {
        t.terapkan(); // ubah saldo di memori; gagal di sini = database belum disentuh

        String sqlTransaksi = "INSERT INTO transaksi (jenis, id_dompet, id_dompet_tujuan, "
                + "id_kategori, nominal, tanggal, keterangan) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection c = null;
        try {
            c = koneksi.getConnection();
            c.setAutoCommit(false); // mulai transaksi database

            try (PreparedStatement ps = c.prepareStatement(sqlTransaksi, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, t.getJenis());
                ps.setInt(2, t.getDompet().getIdDompet());
                if (t.getDompetTujuan() != null) {
                    ps.setInt(3, t.getDompetTujuan().getIdDompet());
                } else {
                    ps.setNull(3, Types.INTEGER);
                }
                ps.setInt(4, t.getKategori().getIdKategori());
                ps.setBigDecimal(5, t.getNominal());
                ps.setDate(6, java.sql.Date.valueOf(t.getTanggal()));
                ps.setString(7, t.getKeterangan());
                ps.executeUpdate();
                try (ResultSet kunci = ps.getGeneratedKeys()) {
                    if (kunci.next()) {
                        t.setIdTransaksi(kunci.getInt(1));
                    }
                }
            }

            simpanSaldo(c, t.getDompet());
            if (t.getDompetTujuan() != null) {
                simpanSaldo(c, t.getDompetTujuan());
            }
            c.commit(); // semuanya berhasil, baru disahkan
        } catch (SQLException e) {
            rollback(c);
            throw new KesalahanBasisDataException(
                    "Transaksi gagal disimpan, tidak ada data yang berubah di database.", e);
        } finally {
            tutup(c);
        }
    }

    public void hapus(Transaksi t) throws KeuanganException {
        t.batalkan(); // ubah saldo di memori; gagal di sini = database belum disentuh

        Connection c = null;
        try {
            c = koneksi.getConnection();
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(
                    "DELETE FROM transaksi WHERE id_transaksi = ?")) {
                ps.setInt(1, t.getIdTransaksi());
                ps.executeUpdate();
            }
            simpanSaldo(c, t.getDompet());
            if (t.getDompetTujuan() != null) {
                simpanSaldo(c, t.getDompetTujuan());
            }
            c.commit();
        } catch (SQLException e) {
            rollback(c);
            throw new KesalahanBasisDataException(
                    "Transaksi gagal dihapus, tidak ada data yang berubah di database.", e);
        } finally {
            tutup(c);
        }
    }

    public void perbarui(Transaksi t) throws KesalahanBasisDataException {
        String sql = "UPDATE transaksi SET id_kategori = ?, tanggal = ?, keterangan = ? "
                + "WHERE id_transaksi = ?";
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, t.getKategori().getIdKategori());
            ps.setDate(2, java.sql.Date.valueOf(t.getTanggal()));
            ps.setString(3, t.getKeterangan());
            ps.setInt(4, t.getIdTransaksi());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Transaksi gagal diperbarui.", e);
        }
    }

    public List<Transaksi> semua(int idPengguna) throws KeuanganException {
        Map<Integer, Dompet> dompetPeta = new HashMap<>();
        for (Dompet d : new DompetDAO().semua(idPengguna)) {
            dompetPeta.put(d.getIdDompet(), d);
        }
        Map<Integer, Kategori> kategoriPeta = new HashMap<>();
        for (Kategori k : new KategoriDAO().semua()) {
            kategoriPeta.put(k.getIdKategori(), k);
        }

        String sql = "SELECT t.id_transaksi, t.jenis, t.id_dompet, t.id_dompet_tujuan, "
                + "t.id_kategori, t.nominal, t.tanggal, t.keterangan "
                + "FROM transaksi t JOIN dompet d ON d.id_dompet = t.id_dompet "
                + "WHERE d.id_pengguna = ? ORDER BY t.tanggal, t.id_transaksi";
        List<Transaksi> hasil = new ArrayList<>();
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(bentuk(rs, dompetPeta, kategoriPeta));
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Daftar transaksi gagal dimuat.", e);
        }
        return hasil;
    }

    private Transaksi bentuk(ResultSet rs, Map<Integer, Dompet> dompet,
                             Map<Integer, Kategori> kategori)
            throws SQLException, KeuanganException {
        int id = rs.getInt("id_transaksi");
        Dompet asal = dompet.get(rs.getInt("id_dompet"));
        Kategori kat = kategori.get(rs.getInt("id_kategori"));
        BigDecimal nominal = rs.getBigDecimal("nominal");
        LocalDate tanggal = rs.getDate("tanggal").toLocalDate();
        String keterangan = rs.getString("keterangan");

        switch (rs.getString("jenis")) {
            case "PEMASUKAN":
                return new Pemasukan(id, asal, kat, nominal, tanggal, keterangan);
            case "PENGELUARAN":
                return new Pengeluaran(id, asal, kat, nominal, tanggal, keterangan);
            case "TRANSFER":
                Dompet tujuan = dompet.get(rs.getInt("id_dompet_tujuan"));
                return new Transfer(id, asal, tujuan, kat, nominal, tanggal, keterangan);
            default:
                throw new KesalahanBasisDataException("Jenis transaksi tidak dikenal.", null);
        }
    }

    private void simpanSaldo(Connection c, Dompet d) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE dompet SET saldo = ? WHERE id_dompet = ?")) {
            ps.setBigDecimal(1, d.getSaldo());
            ps.setInt(2, d.getIdDompet());
            ps.executeUpdate();
        }
    }

    private void rollback(Connection c) {
        if (c != null) {
            try {
                c.rollback();
            } catch (SQLException e) {
                System.err.println("Rollback gagal: " + e.getMessage());
            }
        }
    }

    private void tutup(Connection c) {
        if (c != null) {
            try {
                c.close();
            } catch (SQLException e) {
                System.err.println("Koneksi gagal ditutup: " + e.getMessage());
            }
        }
    }
}