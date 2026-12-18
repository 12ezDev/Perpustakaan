CREATE DATABASE IF NOT EXISTS db_perpustakaan_prodi;
USE db_perpustakaan_prodi;

DROP TABLE IF EXISTS detail_peminjaman;
DROP TABLE IF EXISTS peminjaman;
DROP TABLE IF EXISTS koleksi;
DROP TABLE IF EXISTS anggota;
DROP TABLE IF EXISTS petugas;

CREATE TABLE petugas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nama VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE anggota (
    id INT AUTO_INCREMENT PRIMARY KEY,
    jenis ENUM('MAHASISWA', 'DOSEN') NOT NULL,
    nama VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20) NOT NULL,
    nomor_induk VARCHAR(30) NOT NULL UNIQUE,
    prodi_unit VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE koleksi (
    kode VARCHAR(20) PRIMARY KEY,
    jenis ENUM('BUKU', 'SKRIPSI') NOT NULL,
    nama VARCHAR(150) NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    pengarang_penulis VARCHAR(100),
    penerbit_tahun VARCHAR(50)
) ENGINE=InnoDB;

CREATE TABLE peminjaman (
    no_pinjam VARCHAR(20) PRIMARY KEY,
    tanggal DATE NOT NULL,
    anggota_id INT NOT NULL,
    petugas_id INT NOT NULL,
    status ENUM('DIPINJAM', 'KEMBALI') NOT NULL DEFAULT 'DIPINJAM',
    FOREIGN KEY (anggota_id) REFERENCES anggota(id),
    FOREIGN KEY (petugas_id) REFERENCES petugas(id)
) ENGINE=InnoDB;

CREATE TABLE detail_peminjaman (
    id INT AUTO_INCREMENT PRIMARY KEY,
    no_pinjam VARCHAR(20) NOT NULL,
    kode_koleksi VARCHAR(20) NOT NULL,
    jumlah INT NOT NULL,
    tgl_kembali DATE NULL,
    denda DOUBLE NOT NULL DEFAULT 0,
    FOREIGN KEY (no_pinjam) REFERENCES peminjaman(no_pinjam) ON DELETE CASCADE,
    FOREIGN KEY (kode_koleksi) REFERENCES koleksi(kode)
) ENGINE=InnoDB;

-- Data Contoh Petugas
INSERT INTO petugas (username, password, nama) VALUES
('admin', 'admin123', 'Petugas Utama'),
('budi', 'budi123', 'Budi Santoso');

-- Data Contoh Anggota (min 5 baris)
INSERT INTO anggota (jenis, nama, no_hp, nomor_induk, prodi_unit) VALUES
('MAHASISWA', 'Andi Rongawi', '081234567890', '202553101', 'Sistem Informasi'),
('MAHASISWA', 'Siti Aminah', '081234567891', '202553102', 'Sistem Informasi'),
('MAHASISWA', 'Muhammad Reza Adi Kurniawan', '085701057840', '202553103', 'Sistem Informasi'),
('DOSEN', 'Dr. Eko Rusdi', '081234567893', '0612345601', 'Fakultas Teknik'),
('DOSEN', 'Amba Ngawi, M.Kom', '081234567894', '0612345602', 'Prodi Sistem Informasi');

-- Data Contoh Koleksi (min 5 baris)
INSERT INTO koleksi (kode, jenis, nama, stok, pengarang_penulis, penerbit_tahun) VALUES
('BK001', 'BUKU', 'Pemrograman Java Berorientasi Objek', 5, 'Deitel', '2022'),
('BK002', 'BUKU', 'Basis Data Relasional MySQL', 4, 'Fathansyah', '2021'),
('BK003', 'BUKU', 'Rekayasa Perangkat Lunak', 3, 'Pressman', '2020'),
('SK001', 'SKRIPSI', 'Sistem Informasi Perpustakaan Berbasis Web', 2, 'Ahmad Fauzi', '2024'),
('SK002', 'SKRIPSI', 'Penerapan Data Mining untuk Prediksi Kelulusan', 2, 'Dewi Lestari', '2025');

-- Data Contoh Transaksi (min 3 transaksi)
INSERT INTO peminjaman (no_pinjam, tanggal, anggota_id, petugas_id, status) VALUES
('PJ001', '2026-12-01', 1, 1, 'KEMBALI'),
('PJ002', '2026-12-10', 4, 1, 'DIPINJAM'),
('PJ003', '2026-12-15', 3, 2, 'DIPINJAM');

INSERT INTO detail_peminjaman (no_pinjam, kode_koleksi, jumlah, tgl_kembali, denda) VALUES
('PJ001', 'BK001', 1, '2026-12-06', 4000),
('PJ001', 'SK001', 1, '2026-12-06', 10000),
('PJ002', 'BK002', 2, NULL, 0),
('PJ003', 'BK003', 1, NULL, 0);
