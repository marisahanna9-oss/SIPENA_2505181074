CREATE DATABASE IF NOT EXISTS sipena CHARACTER SET utf8mb4;
USE sipena;

CREATE TABLE dompet (
    id_dompet   INT AUTO_INCREMENT PRIMARY KEY,
    nama_dompet VARCHAR(50) NOT NULL,
    jenis       VARCHAR(20) NOT NULL,
    saldo       DECIMAL(15,2) NOT NULL DEFAULT 0
);

CREATE TABLE kategori (
    id_kategori   INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(50) NOT NULL,
    tipe          ENUM('MASUK','KELUAR') NOT NULL
);

CREATE TABLE transaksi (
    id_transaksi     INT AUTO_INCREMENT PRIMARY KEY,
    jenis            ENUM('PEMASUKAN','PENGELUARAN','TRANSFER') NOT NULL,
    id_dompet        INT NOT NULL,
    id_dompet_tujuan INT NULL,
    id_kategori      INT NOT NULL,
    nominal          DECIMAL(15,2) NOT NULL,
    tanggal          DATE NOT NULL,
    keterangan       VARCHAR(200),
    FOREIGN KEY (id_dompet)        REFERENCES dompet(id_dompet),
    FOREIGN KEY (id_dompet_tujuan) REFERENCES dompet(id_dompet),
    FOREIGN KEY (id_kategori)      REFERENCES kategori(id_kategori)
);

CREATE TABLE anggaran (
    id_anggaran INT AUTO_INCREMENT PRIMARY KEY,
    id_kategori INT NOT NULL,
    bulan       TINYINT NOT NULL,
    tahun       SMALLINT NOT NULL,
    batas       DECIMAL(15,2) NOT NULL,
    FOREIGN KEY (id_kategori) REFERENCES kategori(id_kategori)
);

INSERT INTO dompet (nama_dompet, jenis, saldo) VALUES
    ('BRI', 'Bank', 2000000),
    ('Tunai', 'Tunai', 100000);

INSERT INTO kategori (nama_kategori, tipe) VALUES
    ('Uang Saku', 'MASUK'),
    ('Makan', 'KELUAR'),
    ('Transport', 'KELUAR'),
    ('Lainnya', 'KELUAR');

INSERT INTO anggaran (id_kategori, bulan, tahun, batas) VALUES
    (2, 12, 2026, 1500000);