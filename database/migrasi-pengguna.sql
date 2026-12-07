-- Migrasi: menambah tabel pengguna dan kepemilikan dompet/anggaran.
-- Jalankan SETELAH sipena.sql.
USE sipena;

CREATE TABLE pengguna (
    id_pengguna  INT AUTO_INCREMENT PRIMARY KEY,
    nama_lengkap VARCHAR(100) NOT NULL,
    username     VARCHAR(30)  NOT NULL UNIQUE,
    kata_sandi   VARCHAR(255) NOT NULL
);

ALTER TABLE dompet
    ADD COLUMN id_pengguna INT NULL,
    ADD CONSTRAINT fk_dompet_pengguna
        FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna);

ALTER TABLE anggaran
    ADD COLUMN id_pengguna INT NULL,
    ADD CONSTRAINT fk_anggaran_pengguna
        FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna);