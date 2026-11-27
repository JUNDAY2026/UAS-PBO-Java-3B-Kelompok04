-- =====================================================================
--  TiketHub — Sistem Penjualan Tiket Konser & Event
-- =====================================================================
DROP DATABASE IF EXISTS db_tikethub;
CREATE DATABASE db_tikethub CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE db_tikethub;

-- ---------------------------------------------------------------- event
CREATE TABLE event (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    artis             VARCHAR(100) NOT NULL,
    venue             VARCHAR(100) NOT NULL,
    kota              VARCHAR(50)  NOT NULL,
    tanggal           DATE NOT NULL,
    jam               TIME NOT NULL,
    batas_early_bird  DATE NOT NULL
);

-- ---------------------------------------------------------------- zona (stok per section)
CREATE TABLE zona (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    event_id     INT NOT NULL,
    nama         VARCHAR(50) NOT NULL,
    kategori     ENUM('VIP','FESTIVAL','EARLY_BIRD') NOT NULL,
    harga_dasar  DECIMAL(12,0) NOT NULL,
    kuota        INT NOT NULL,
    terjual      INT NOT NULL DEFAULT 0,
    keterangan   VARCHAR(150),
    UNIQUE (event_id, nama),
    CHECK (terjual <= kuota),
    FOREIGN KEY (event_id) REFERENCES event(id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------- pembeli
CREATE TABLE pembeli (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    nama   VARCHAR(100) NOT NULL,
    email  VARCHAR(100) NOT NULL UNIQUE,
    no_hp  VARCHAR(20)  NOT NULL
);

-- ---------------------------------------------------------------- transaksi
CREATE TABLE transaksi (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    kode         VARCHAR(20) NOT NULL UNIQUE,
    pembeli_id   INT NOT NULL,
    event_id     INT NOT NULL,
    jumlah_tiket INT NOT NULL,
    total        DECIMAL(14,0) NOT NULL,
    status       ENUM('LUNAS','DIBATALKAN') NOT NULL DEFAULT 'LUNAS',
    waktu        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (pembeli_id) REFERENCES pembeli(id),
    FOREIGN KEY (event_id)   REFERENCES event(id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------- tiket (detail transaksi)
CREATE TABLE tiket (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    transaksi_id  INT NOT NULL,
    zona_id       INT NOT NULL,
    kategori      ENUM('VIP','FESTIVAL','EARLY_BIRD') NOT NULL,
    kode_kursi    VARCHAR(5) NULL,
    harga         DECIMAL(12,0) NOT NULL,
    fasilitas     VARCHAR(255),
    FOREIGN KEY (transaksi_id) REFERENCES transaksi(id) ON DELETE CASCADE,
    FOREIGN KEY (zona_id)      REFERENCES zona(id) ON DELETE CASCADE
);

-- =====================================================================
--  DATA CONTOH
-- =====================================================================
INSERT INTO event (id, artis, venue, kota, tanggal, jam, batas_early_bird) VALUES
(1, 'Lumina Live in Jakarta',  'Jakarta International Stadium', 'Jakarta',  '2027-01-16', '19:00', '2026-12-16'),
(2, 'Nada Nusantara Fest',     'Stadion Singaperbangsa',        'Karawang', '2026-12-05', '16:00', '2026-11-05'),
(3, 'Karawang Jazz Night',     'Lapangan Karangpawitan',        'Karawang', '2027-02-20', '19:30', '2027-01-20'),
(4, 'Aurora Symphony Tour',    'Indonesia Arena',               'Jakarta',  '2027-03-07', '19:00', '2027-02-05'),
(5, 'YE Live in Jakarta',      'Jakarta Gelora Bung Karno',     'Jakarta',  '2026-12-20', '18:30', '2026-12-05'),
(6, 'Revoist 6.0',             'Universitas Singaperbangsa Karawang', 'Karawang', '2027-01-10', '15:00', '2026-12-20');

INSERT INTO zona (id, event_id, nama, kategori, harga_dasar, kuota, terjual, keterangan) VALUES
-- Event 1
(1, 1, 'Ultimate VIP', 'VIP',        9500000, 20, 3, 'Front row, Meet & greet, Clear view'),
(2, 1, 'Diamond VIP',  'VIP',        5800000, 40, 1, 'Clear view, Dekat panggung'),
(3, 1, 'Gold VIP',     'VIP',        4200000, 60, 0, 'Clear view'),
(4, 1, 'CAT 1A',       'FESTIVAL',   3200000, 150, 2, 'Clear view'),
(5, 1, 'CAT 1B',       'FESTIVAL',   3200000, 150, 0, 'Clear view'),
(6, 1, 'CAT 2',        'FESTIVAL',   2400000, 250, 1, NULL),
(7, 1, 'CAT 3',        'EARLY_BIRD', 1800000, 200, 2, 'Limited view'),
(8, 1, 'CAT 4',        'EARLY_BIRD', 1500000, 300, 0, NULL),
-- Event 2 (early bird sudah berakhir; angka terjual termasuk penjualan offline di loket)
(9,  2, 'VIP Seat',    'VIP',        1500000, 30, 28, 'Dekat panggung'),
(10, 2, 'Festival A',  'FESTIVAL',    450000, 100, 92, NULL),
(11, 2, 'Festival B',  'FESTIVAL',    450000, 100, 95, NULL),
(12, 2, 'Early Bird',  'EARLY_BIRD',  350000, 80, 80, NULL),
-- Event 3
(13, 3, 'VIP Lounge',  'VIP',         900000, 30, 0, 'Meja & sofa, Free drink'),
(14, 3, 'Festival',    'FESTIVAL',    300000, 250, 0, NULL),
(15, 3, 'Early Bird',  'EARLY_BIRD',  250000, 100, 0, NULL),
-- Event 4
(16, 4, 'Platinum',    'VIP',        3500000, 50, 0, 'Clear view, Dekat panggung'),
(17, 4, 'Gold',        'VIP',        2500000, 80, 0, NULL),
(18, 4, 'Festival',    'FESTIVAL',   1200000, 300, 0, NULL),
(19, 4, 'Tribun Early Bird', 'EARLY_BIRD', 900000, 200, 0, 'Tribun atas'),
-- Event 5
(20, 5, 'VIP East',    'VIP',        9850000, 100, 0, 'Clear view, Dekat panggung'),
(21, 5, 'VIP West',    'VIP',        9850000, 100, 0, 'Clear view, Dekat panggung'),
(22, 5, 'CAT 1',       'FESTIVAL',   4500000, 400, 0, NULL),
(23, 5, 'CAT 2',       'FESTIVAL',   3200000, 500, 0, NULL),
(24, 5, 'CAT 3 Early Bird', 'EARLY_BIRD', 2500000, 300, 0, 'Tribun atas'),
-- Event 6
(25, 6, 'VIP',         'VIP',         350000, 40, 0, 'Dekat panggung'),
(26, 6, 'Festival',    'FESTIVAL',    120000, 300, 0, NULL),
(27, 6, 'Early Bird',  'EARLY_BIRD',   90000, 150, 0, NULL);

INSERT INTO pembeli (id, nama, email, no_hp) VALUES
(1, 'Aqila Al Jundy',      'jundy@example.com',  '081234567890'),
(2, 'Muhammad Al-Fatih',   'fatih@example.com',  '081298765432'),
(3, 'Siti Rahmawati',      'siti@example.com',   '085711112222');

-- harga sesuai rumus kelas:
--   VIP        = harga_dasar x 1.10
--   Festival   = harga_dasar + 10.000
--   Early Bird = (harga_dasar + 10.000) x 0.75
INSERT INTO transaksi (id, kode, pembeli_id, event_id, jumlah_tiket, total, status, waktu) VALUES
(1, 'TRX-0001', 1, 1, 2, 20900000, 'LUNAS', '2026-11-01 10:15:00'),
(2, 'TRX-0002', 2, 1, 2,  6420000, 'LUNAS', '2026-11-03 14:20:00'),
(3, 'TRX-0003', 3, 1, 3, 19240000, 'LUNAS', '2026-11-05 09:05:00'),
(4, 'TRX-0004', 1, 1, 2,  2715000, 'LUNAS', '2026-11-07 19:40:00');

INSERT INTO tiket (transaksi_id, zona_id, kategori, kode_kursi, harga, fasilitas) VALUES
(1, 1, 'VIP',        'A1', 10450000, 'Kursi bernomor, Merchandise eksklusif, Jalur masuk khusus, Akses lounge VIP'),
(1, 1, 'VIP',        'A2', 10450000, 'Kursi bernomor, Merchandise eksklusif, Jalur masuk khusus, Akses lounge VIP'),
(2, 4, 'FESTIVAL',   NULL,  3210000, 'Area berdiri (standing), Wristband'),
(2, 4, 'FESTIVAL',   NULL,  3210000, 'Area berdiri (standing), Wristband'),
(3, 1, 'VIP',        'B5', 10450000, 'Kursi bernomor, Merchandise eksklusif, Jalur masuk khusus, Akses lounge VIP'),
(3, 6, 'FESTIVAL',   NULL,  2410000, 'Area berdiri (standing), Wristband'),
(3, 2, 'VIP',        'C3',  6380000, 'Kursi bernomor, Merchandise eksklusif, Jalur masuk khusus, Akses lounge VIP'),
(4, 7, 'EARLY_BIRD', NULL,  1357500, 'Area berdiri (standing), Wristband, Harga promo (non-refundable)'),
(4, 7, 'EARLY_BIRD', NULL,  1357500, 'Area berdiri (standing), Wristband, Harga promo (non-refundable)');
