-- Database schema for RenTrail
-- Engine: InnoDB, Charset: utf8mb4

CREATE DATABASE IF NOT EXISTS rentrail
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE rentrail;

-- 1. kategori_barang
CREATE TABLE IF NOT EXISTS kategori_barang (
    id_kategori INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(100) NOT NULL,
    deskripsi TEXT NULL,
    status_aktif BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_kategori_nama (nama_kategori)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. barang
CREATE TABLE IF NOT EXISTS barang (
    id_barang INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    kode_barang VARCHAR(30) NOT NULL,
    nama_barang VARCHAR(150) NOT NULL,
    id_kategori INT UNSIGNED NOT NULL,
    harga_sewa_per_hari DECIMAL(12,2) NOT NULL,
    denda_per_hari DECIMAL(12,2) NOT NULL,
    stok_total INT UNSIGNED NOT NULL DEFAULT 0,
    stok_tersedia INT UNSIGNED NOT NULL DEFAULT 0,
    stok_perawatan INT UNSIGNED NOT NULL DEFAULT 0,
    deskripsi TEXT NULL,
    status_aktif BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_barang_kode (kode_barang),
    KEY idx_barang_nama (nama_barang),
    KEY idx_barang_kategori (id_kategori),
    KEY idx_barang_aktif (status_aktif),
    CONSTRAINT fk_barang_kategori FOREIGN KEY (id_kategori)
        REFERENCES kategori_barang (id_kategori)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_barang_harga CHECK (harga_sewa_per_hari >= 0),
    CONSTRAINT chk_barang_denda CHECK (denda_per_hari >= 0),
    CONSTRAINT chk_barang_stok CHECK (stok_total >= stok_tersedia + stok_perawatan)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. peminjam
CREATE TABLE IF NOT EXISTS peminjam (
    id_peminjam INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nama_lengkap VARCHAR(150) NOT NULL,
    nik VARCHAR(30) NULL,
    no_hp VARCHAR(20) NULL,
    alamat TEXT NULL,
    status_aktif BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_peminjam_nik (nik),
    KEY idx_peminjam_nama (nama_lengkap),
    KEY idx_peminjam_aktif (status_aktif)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. peminjaman
CREATE TABLE IF NOT EXISTS peminjaman (
    id_peminjaman BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    kode_peminjaman VARCHAR(30) NOT NULL,
    id_peminjam INT UNSIGNED NOT NULL,
    tanggal_pinjam DATE NOT NULL,
    tanggal_kembali_rencana DATE NOT NULL,
    lama_sewa_hari SMALLINT UNSIGNED NOT NULL,
    total_sewa DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    total_denda DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    total_tagihan DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    status_transaksi ENUM('BERJALAN', 'SELESAI', 'DIBATALKAN') NOT NULL DEFAULT 'BERJALAN',
    catatan TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_peminjaman_kode (kode_peminjaman),
    KEY idx_peminjaman_peminjam (id_peminjam),
    KEY idx_peminjaman_status (status_transaksi),
    KEY idx_peminjaman_tanggal (tanggal_pinjam, tanggal_kembali_rencana),
    CONSTRAINT fk_peminjaman_peminjam FOREIGN KEY (id_peminjam)
        REFERENCES peminjam (id_peminjam)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_peminjaman_tanggal CHECK (tanggal_kembali_rencana > tanggal_pinjam),
    CONSTRAINT chk_peminjaman_lama CHECK (lama_sewa_hari >= 1),
    CONSTRAINT chk_peminjaman_sewa CHECK (total_sewa >= 0),
    CONSTRAINT chk_peminjaman_denda CHECK (total_denda >= 0),
    CONSTRAINT chk_peminjaman_tagihan CHECK (total_tagihan >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. detail_peminjaman
CREATE TABLE IF NOT EXISTS detail_peminjaman (
    id_detail BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_peminjaman BIGINT UNSIGNED NOT NULL,
    id_barang INT UNSIGNED NOT NULL,
    jumlah_pinjam INT UNSIGNED NOT NULL,
    harga_sewa_per_hari DECIMAL(12,2) NOT NULL,
    denda_per_hari DECIMAL(12,2) NOT NULL,
    subtotal_sewa DECIMAL(12,2) NOT NULL,
    UNIQUE KEY uk_detail_peminjaman_barang (id_peminjaman, id_barang),
    KEY idx_detail_barang (id_barang),
    CONSTRAINT fk_detail_peminjaman FOREIGN KEY (id_peminjaman)
        REFERENCES peminjaman (id_peminjaman)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_detail_barang FOREIGN KEY (id_barang)
        REFERENCES barang (id_barang)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_detail_jumlah CHECK (jumlah_pinjam > 0),
    CONSTRAINT chk_detail_harga CHECK (harga_sewa_per_hari >= 0),
    CONSTRAINT chk_detail_denda CHECK (denda_per_hari >= 0),
    CONSTRAINT chk_detail_subtotal CHECK (subtotal_sewa >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. pengembalian
CREATE TABLE IF NOT EXISTS pengembalian (
    id_pengembalian BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    kode_pengembalian VARCHAR(30) NOT NULL,
    id_peminjaman BIGINT UNSIGNED NOT NULL,
    tanggal_pengembalian DATE NOT NULL,
    catatan TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_pengembalian_kode (kode_pengembalian),
    KEY idx_pengembalian_peminjaman (id_peminjaman),
    KEY idx_pengembalian_tanggal (tanggal_pengembalian),
    CONSTRAINT fk_pengembalian_peminjaman FOREIGN KEY (id_peminjaman)
        REFERENCES peminjaman (id_peminjaman)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. detail_pengembalian
CREATE TABLE IF NOT EXISTS detail_pengembalian (
    id_detail_pengembalian BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_pengembalian BIGINT UNSIGNED NOT NULL,
    id_detail_peminjaman BIGINT UNSIGNED NOT NULL,
    jumlah_baik INT UNSIGNED NOT NULL DEFAULT 0,
    jumlah_rusak INT UNSIGNED NOT NULL DEFAULT 0,
    jumlah_hilang INT UNSIGNED NOT NULL DEFAULT 0,
    hari_terlambat SMALLINT UNSIGNED NOT NULL DEFAULT 0,
    denda_keterlambatan DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    catatan TEXT NULL,
    UNIQUE KEY uk_detail_pengembalian (id_pengembalian, id_detail_peminjaman),
    KEY idx_dp_detail_peminjaman (id_detail_peminjaman),
    CONSTRAINT fk_dp_pengembalian FOREIGN KEY (id_pengembalian)
        REFERENCES pengembalian (id_pengembalian)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_dp_detail_peminjaman FOREIGN KEY (id_detail_peminjaman)
        REFERENCES detail_peminjaman (id_detail)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_dp_jumlah CHECK ((jumlah_baik + jumlah_rusak + jumlah_hilang) > 0),
    CONSTRAINT chk_dp_denda CHECK (denda_keterlambatan >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. pembayaran
CREATE TABLE IF NOT EXISTS pembayaran (
    id_pembayaran BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    kode_pembayaran VARCHAR(30) NOT NULL,
    id_peminjaman BIGINT UNSIGNED NOT NULL,
    tanggal_pembayaran DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    jenis_transaksi ENUM('PEMBAYARAN', 'PENGEMBALIAN_DANA') NOT NULL,
    jumlah DECIMAL(12,2) NOT NULL,
    metode_pembayaran ENUM('TUNAI', 'TRANSFER', 'QRIS', 'E_WALLET', 'LAINNYA') NOT NULL,
    catatan TEXT NULL,
    UNIQUE KEY uk_pembayaran_kode (kode_pembayaran),
    KEY idx_pembayaran_peminjaman (id_peminjaman),
    KEY idx_pembayaran_tanggal (tanggal_pembayaran),
    CONSTRAINT fk_pembayaran_peminjaman FOREIGN KEY (id_peminjaman)
        REFERENCES peminjaman (id_peminjaman)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_pembayaran_jumlah CHECK (jumlah > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- View stok barang
CREATE OR REPLACE VIEW v_stok_barang AS
SELECT
    id_barang,
    kode_barang,
    nama_barang,
    stok_total,
    stok_tersedia,
    stok_perawatan,
    stok_total - stok_tersedia - stok_perawatan AS stok_dipinjam
FROM barang;

-- Data contoh awal (idempotent dengan INSERT IGNORE)
INSERT IGNORE INTO kategori_barang (id_kategori, nama_kategori, deskripsi, status_aktif) VALUES
(1, 'Tenda & Shelter', 'Tenda dome, flysheet, dan pelindung cuaca', TRUE),
(2, 'Tidur & Alas', 'Sleeping bag, matras, dan bantal tiup', TRUE),
(3, 'Carrier & Tas', 'Carrier, daypack, dan dry bag', TRUE),
(4, 'Masak & Penerangan', 'Kompor portable, nesting, headlamp, dan senter', TRUE);

INSERT IGNORE INTO barang (id_barang, kode_barang, nama_barang, id_kategori, harga_sewa_per_hari, denda_per_hari, stok_total, stok_tersedia, stok_perawatan, deskripsi, status_aktif) VALUES
(1, 'BRG-001', 'Tenda Dome Kapasitas 4 Orang', 1, 50000.00, 10000.00, 5, 5, 0, 'Tenda double layer waterproof', TRUE),
(2, 'BRG-002', 'Flysheet 3x4 Meter', 1, 20000.00, 5000.00, 8, 8, 0, 'Flysheet polyester waterproof', TRUE),
(3, 'BRG-003', 'Sleeping Bag Polar', 2, 15000.00, 5000.00, 15, 15, 0, 'Sleeping bag suhu nyaman 10C', TRUE),
(4, 'BRG-004', 'Matras Foil', 2, 8000.00, 2000.00, 20, 20, 0, 'Matras camping ringan', TRUE),
(5, 'BRG-005', 'Carrier 60L', 3, 30000.00, 7500.00, 10, 10, 0, 'Tas gunung dengan rain cover', TRUE),
(6, 'BRG-006', 'Kompor Portable Mini', 4, 15000.00, 5000.00, 10, 10, 0, 'Kompor windproof tanpa tabung gas', TRUE),
(7, 'BRG-007', 'Headlamp LED', 4, 10000.00, 3000.00, 12, 12, 0, 'Headlamp rechargeable', TRUE);

INSERT IGNORE INTO peminjam (id_peminjam, nama_lengkap, nik, no_hp, alamat, status_aktif) VALUES
(1, 'Budi Santoso', '3201010101010001', '081234567890', 'Jl. Merdeka No. 10, Bandung', TRUE),
(2, 'Siti Aminah', '3201010101010002', '081298765432', 'Jl. Diponegoro No. 25, Cimahi', TRUE),
(3, 'Rizky Pratama', NULL, '085612341234', 'Jl. Setiabudi No. 5, Bandung', TRUE);
