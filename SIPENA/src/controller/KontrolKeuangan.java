package controller;

import dao.AnggaranDAO;
import dao.DompetDAO;
import dao.KategoriDAO;
import dao.TransaksiDAO;
import exception.DataTidakValidException;
import exception.KesalahanBasisDataException;
import exception.KeuanganException;
import model.Anggaran;
import model.Dompet;
import model.Kategori;
import model.Pemasukan;
import model.Pengeluaran;
import model.Pengguna;
import model.Transaksi;
import model.Transfer;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;
import dao.TargetTabunganDAO;
import model.TargetTabungan;
import exception.DataTidakDitemukanException;
import exception.SaldoTidakCukupException;
import java.util.ArrayList;

// [ATRIBUSI AI] Kerangka KontrolKeuangan (validasi, pemeriksaan kepemilikan, dan
// penyaringan dengan lambda) dibuat dengan bantuan Claude (Anthropic).
public class KontrolKeuangan {
    private static final BigDecimal AMBANG_PERINGATAN = new BigDecimal("0.8");

    private final Pengguna pengguna;
    private final DompetDAO dompetDao;
    private final KategoriDAO kategoriDao;
    private final TransaksiDAO transaksiDao;
    private final AnggaranDAO anggaranDao;
    private final TargetTabunganDAO targetDao;


    public KontrolKeuangan(Pengguna pengguna) throws KesalahanBasisDataException {
        this.pengguna = pengguna;
        this.dompetDao = new DompetDAO();
        this.kategoriDao = new KategoriDAO();
        this.transaksiDao = new TransaksiDAO();
        this.anggaranDao = new AnggaranDAO();
          this.targetDao = new TargetTabunganDAO();
    }

    public Pengguna getPengguna() {
        return pengguna;
    }

    // ===== Dompet =====

    public List<Dompet> daftarDompet() throws KesalahanBasisDataException {
        return dompetDao.semua(pengguna.getIdPengguna());
    }

    public Dompet tambahDompet(String nama, String jenis, BigDecimal saldoAwal)
            throws KeuanganException {
        periksaTeks(nama, "Nama dompet");
        periksaTeks(jenis, "Jenis dompet");
        if (saldoAwal == null || saldoAwal.signum() < 0) {
            throw new DataTidakValidException("Saldo awal tidak boleh negatif.");
        }
        Dompet d = new Dompet(0, nama.trim(), jenis.trim(), saldoAwal);
        dompetDao.simpan(d, pengguna.getIdPengguna());
        return d;
    }

    public void ubahDompet(int id, String nama, String jenis) throws KeuanganException {
        periksaTeks(nama, "Nama dompet");
        periksaTeks(jenis, "Jenis dompet");
        Dompet d = dompetDao.cari(id, pengguna.getIdPengguna());
        d.setNamaDompet(nama.trim());
        d.setJenis(jenis.trim());
        dompetDao.perbarui(d, pengguna.getIdPengguna());
    }

    public void hapusDompet(int id) throws KeuanganException {
        dompetDao.hapus(id, pengguna.getIdPengguna());
    }

    // ===== Kategori (dipakai bersama semua pengguna) =====

    public List<Kategori> daftarKategori() throws KesalahanBasisDataException {
        return kategoriDao.semua();
    }

    public Kategori tambahKategori(String nama, String tipe) throws KeuanganException {
        periksaTeks(nama, "Nama kategori");
        periksaTipe(tipe);
        Kategori k = new Kategori(0, nama.trim(), tipe);
        kategoriDao.simpan(k);
        return k;
    }

    public void ubahKategori(int id, String nama, String tipe) throws KeuanganException {
        periksaTeks(nama, "Nama kategori");
        periksaTipe(tipe);
        Kategori k = kategoriDao.cari(id);
        k.setNamaKategori(nama.trim());
        k.setTipe(tipe);
        kategoriDao.perbarui(k);
    }

    public void hapusKategori(int id) throws KeuanganException {
        kategoriDao.hapus(id);
    }

    // ===== Transaksi =====

    public Transaksi catatPemasukan(int idDompet, int idKategori, BigDecimal nominal,
                                    LocalDate tanggal, String keterangan) throws KeuanganException {
        Dompet dompet = dompetDao.cari(idDompet, pengguna.getIdPengguna());
        Kategori kategori = ambilKategori(idKategori, "MASUK");
        periksaTanggal(tanggal);
        Transaksi t = new Pemasukan(0, dompet, kategori, nominal, tanggal, bersihkan(keterangan));
        transaksiDao.simpan(t);
        return t;
    }

    public Transaksi catatPengeluaran(int idDompet, int idKategori, BigDecimal nominal,
                                      LocalDate tanggal, String keterangan) throws KeuanganException {
        Dompet dompet = dompetDao.cari(idDompet, pengguna.getIdPengguna());
        Kategori kategori = ambilKategori(idKategori, "KELUAR");
        periksaTanggal(tanggal);
        Transaksi t = new Pengeluaran(0, dompet, kategori, nominal, tanggal, bersihkan(keterangan));
        transaksiDao.simpan(t);
        return t;
    }

    public Transaksi catatTransfer(int idAsal, int idTujuan, int idKategori, BigDecimal nominal,
                                   LocalDate tanggal, String keterangan) throws KeuanganException {
        Dompet asal = dompetDao.cari(idAsal, pengguna.getIdPengguna());
        Dompet tujuan = dompetDao.cari(idTujuan, pengguna.getIdPengguna());
        Kategori kategori = kategoriDao.cari(idKategori);
        periksaTanggal(tanggal);
        Transaksi t = new Transfer(0, asal, tujuan, kategori, nominal, tanggal, bersihkan(keterangan));
        transaksiDao.simpan(t);
        return t;
    }

    public List<Transaksi> daftarTransaksi() throws KeuanganException {
        List<Transaksi> hasil = transaksiDao.semua(pengguna.getIdPengguna());
        hasil.sort((a, b) -> {
            int banding = b.getTanggal().compareTo(a.getTanggal());
            return banding != 0 ? banding : Integer.compare(b.getIdTransaksi(), a.getIdTransaksi());
        });
        return hasil;
    }

    public List<Transaksi> saring(YearMonth bulan, Integer idKategori) throws KeuanganException {
        return daftarTransaksi().stream()
                .filter(t -> bulan == null || YearMonth.from(t.getTanggal()).equals(bulan))
                .filter(t -> idKategori == null || t.getKategori().getIdKategori() == idKategori)
                .collect(Collectors.toList());
    }
    
        
    public void hapusTransaksi(int id) throws KeuanganException {
        Transaksi t = cariTransaksi(id);
        try {
            transaksiDao.hapus(t);
        } catch (SaldoTidakCukupException e) {
            throw new DataTidakValidException("Transaksi ini tidak dapat dihapus karena "
                    + "uangnya sudah terpakai: saldo dompet akan menjadi minus.");
        }
    }

    public void ubahTransaksi(int id, int idKategori, LocalDate tanggal, String keterangan)
            throws KeuanganException {
        Transaksi t = cariTransaksi(id);
        periksaTanggal(tanggal);
        Kategori kategori = kategoriDao.cari(idKategori);
        if (!t.kategoriCocok(kategori)) {
            throw new DataTidakValidException("Kategori \"" + kategori.getNamaKategori()
                    + "\" tidak cocok untuk transaksi ini.");
        }
        t.setKategori(kategori);
        t.setTanggal(tanggal);
        t.setKeterangan(bersihkan(keterangan));
        transaksiDao.perbarui(t);
    }

    private Transaksi cariTransaksi(int id) throws KeuanganException {
        for (Transaksi t : transaksiDao.semua(pengguna.getIdPengguna())) {
            if (t.getIdTransaksi() == id) {
                return t;
            }
        }
        throw new DataTidakDitemukanException("transaksi");
    }

    // ===== Laporan =====

    public LaporanBulanan laporan() throws KeuanganException {
        return new LaporanBulanan(transaksiDao.semua(pengguna.getIdPengguna()));
    }

    // ===== Anggaran =====

    public List<Anggaran> daftarAnggaran() throws KesalahanBasisDataException {
        return anggaranDao.semua(pengguna.getIdPengguna());
    }

    public List<RingkasanAnggaran> ringkasanAnggaran() throws KeuanganException {
        LaporanBulanan laporan = laporan();
        List<RingkasanAnggaran> hasil = new ArrayList<>();
        for (Anggaran a : anggaranDao.semua(pengguna.getIdPengguna())) {
            BigDecimal terpakai = laporan
                    .pengeluaranPerKategori(YearMonth.of(a.getTahun(), a.getBulan()))
                    .getOrDefault(a.getKategori(), BigDecimal.ZERO);
            BigDecimal sisa = a.hitungSisa(terpakai);
            hasil.add(new RingkasanAnggaran(a, terpakai, sisa, nilaiStatus(a.getBatas(), sisa)));
        }
        return hasil;
    }

    public Anggaran tambahAnggaran(int idKategori, int bulan, int tahun, BigDecimal batas)
            throws KeuanganException {
        if (bulan < 1 || bulan > 12) {
            throw new DataTidakValidException("Bulan harus di antara 1 dan 12.");
        }
        if (tahun < 2000 || tahun > 2100) {
            throw new DataTidakValidException("Tahun tidak masuk akal.");
        }
        if (batas == null || batas.signum() <= 0) {
            throw new DataTidakValidException("Batas anggaran harus lebih besar dari nol.");
        }
        Kategori kategori = ambilKategori(idKategori, "KELUAR");
        for (Anggaran ada : anggaranDao.semua(pengguna.getIdPengguna())) {
            if (ada.getKategori().getIdKategori() == idKategori
                    && ada.getBulan() == bulan && ada.getTahun() == tahun) {
                throw new DataTidakValidException("Anggaran untuk kategori ini pada bulan "
                        + "tersebut sudah ada. Ubah batasnya saja.");
            }
        }
        Anggaran a = new Anggaran(0, kategori, bulan, tahun, batas);
        anggaranDao.simpan(a, pengguna.getIdPengguna());
        return a;
    }

    /** Hanya batas yang bisa diubah; kategori dan bulan tetap. */
    public void ubahBatasAnggaran(int id, BigDecimal batas) throws KeuanganException {
        if (batas == null || batas.signum() <= 0) {
            throw new DataTidakValidException("Batas anggaran harus lebih besar dari nol.");
        }
        for (Anggaran a : anggaranDao.semua(pengguna.getIdPengguna())) {
            if (a.getIdAnggaran() == id) {
                a.setBatas(batas);
                anggaranDao.perbarui(a, pengguna.getIdPengguna());
                return;
            }
        }
        throw new DataTidakDitemukanException("anggaran");
    }

    public void hapusAnggaran(int id) throws KeuanganException {
        anggaranDao.hapus(id, pengguna.getIdPengguna());
    }

    public BigDecimal sisaAnggaran(Anggaran a) throws KeuanganException {
        BigDecimal terpakai = laporan()
                .pengeluaranPerKategori(YearMonth.of(a.getTahun(), a.getBulan()))
                .getOrDefault(a.getKategori(), BigDecimal.ZERO);
        return a.hitungSisa(terpakai);
    }

    public String statusAnggaran(Anggaran a) throws KeuanganException {
        return nilaiStatus(a.getBatas(), sisaAnggaran(a));
    }

    private String nilaiStatus(BigDecimal batas, BigDecimal sisa) {
        if (sisa.signum() < 0) {
            return "MELEWATI BATAS";
        }
        BigDecimal terpakai = batas.subtract(sisa);
        if (terpakai.compareTo(batas.multiply(AMBANG_PERINGATAN)) >= 0) {
            return "MENDEKATI BATAS";
        }
        return "AMAN";
    }
        // ===== Target tabungan =====

    public List<TargetTabungan> daftarTarget() throws KesalahanBasisDataException {
        return targetDao.semua(pengguna.getIdPengguna());
    }

    public TargetTabungan tambahTarget(String nama, int idDompet, BigDecimal nominal,
                                       LocalDate tenggat) throws KeuanganException {
        periksaTeks(nama, "Nama target");
        if (nominal == null || nominal.signum() <= 0) {
            throw new DataTidakValidException("Nominal target harus lebih besar dari nol.");
        }
        if (tenggat == null || tenggat.isBefore(LocalDate.now())) {
            throw new DataTidakValidException("Tenggat tidak boleh di masa lalu.");
        }
        Dompet dompet = dompetDao.cari(idDompet, pengguna.getIdPengguna());
        TargetTabungan t = new TargetTabungan(0, nama.trim(), dompet, nominal, tenggat);
        targetDao.simpan(t, pengguna.getIdPengguna());
        return t;
    }

    public void hapusTarget(int id) throws KeuanganException {
        targetDao.hapus(id, pengguna.getIdPengguna());
    }

    // ===== Pembantu validasi =====
    private void periksaTeks(String nilai, String bidang) throws DataTidakValidException {
        if (nilai == null || nilai.isBlank()) {
            throw new DataTidakValidException(bidang + " tidak boleh kosong.");
        }
    }

    private void periksaTipe(String tipe) throws DataTidakValidException {
        if (!"MASUK".equals(tipe) && !"KELUAR".equals(tipe)) {
            throw new DataTidakValidException("Tipe kategori harus MASUK atau KELUAR.");
        }
    }

    private void periksaTanggal(LocalDate tanggal) throws DataTidakValidException {
        if (tanggal == null) {
            throw new DataTidakValidException("Tanggal harus diisi.");
        }
    }

    private Kategori ambilKategori(int id, String tipeDiharapkan) throws KeuanganException {
        Kategori k = kategoriDao.cari(id);
        if (!k.getTipe().equals(tipeDiharapkan)) {
            throw new DataTidakValidException("Kategori \"" + k.getNamaKategori()
                    + "\" tidak cocok untuk transaksi ini.");
        }
        return k;
    }

    private String bersihkan(String teks) {
        return teks == null ? "" : teks.trim();
    }
    
}