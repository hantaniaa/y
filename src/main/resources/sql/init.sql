PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS lapangan (
  id_lapangan TEXT PRIMARY KEY,
  nama_lapangan TEXT,
  deskripsi TEXT,
  tarif_per_jam REAL,
  status_lapangan TEXT,
  created_at TEXT,
  updated_at TEXT
);

CREATE TABLE IF NOT EXISTS penyewa (
  id_penyewa INTEGER PRIMARY KEY,
  nama_depan TEXT,
  nama_belakang TEXT,
  email TEXT,
  no_hp TEXT,
  alamat TEXT,
  created_at TEXT,
  updated_at TEXT
);

CREATE TABLE IF NOT EXISTS reservasi (
  id_reservasi TEXT PRIMARY KEY,
  id_penyewa INTEGER,
  id_lapangan TEXT,
  tanggal TEXT,
  jam_mulai TEXT,
  durasi INTEGER,
  tarif_total REAL,
  status_pembayaran TEXT,
  status_reservasi TEXT,
  created_at TEXT,
  updated_at TEXT,
  FOREIGN KEY(id_penyewa) REFERENCES penyewa(id_penyewa) ON DELETE CASCADE,
  FOREIGN KEY(id_lapangan) REFERENCES lapangan(id_lapangan) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS notifikasi (
  id_notifikasi INTEGER PRIMARY KEY AUTOINCREMENT,
  id_reservasi TEXT,
  tipe_notifikasi TEXT,
  isi_pesan TEXT,
  waktu_terjadwal TEXT,
  status_terkirim INTEGER DEFAULT 0,
  FOREIGN KEY(id_reservasi) REFERENCES reservasi(id_reservasi) ON DELETE CASCADE
);

-- Sample data moved here from controller init
DELETE FROM notifikasi;
DELETE FROM reservasi;
DELETE FROM penyewa;
DELETE FROM lapangan;

INSERT OR IGNORE INTO lapangan(id_lapangan, nama_lapangan, deskripsi, tarif_per_jam, status_lapangan, created_at, updated_at) VALUES
('LAP001', 'Futsal A1', 'Lapangan futsal indoor berstandar nasional', 150000, 'Tersedia', datetime('now'), datetime('now')),
('LAP002', 'Basket Indoor', 'Lapangan basket indoor dengan tribun penonton', 150000, 'Tersedia', datetime('now'), datetime('now'));

INSERT OR IGNORE INTO penyewa(id_penyewa, nama_depan, nama_belakang, email, no_hp, alamat, created_at, updated_at) VALUES
(1, 'Mafuyu', 'Asahina', 'mafuyu.asahina@mail.com', '081234567890', 'Jl. Melodi No. 1', datetime('now'), datetime('now')),
(2, 'Knee', 'Gears', 'kneengears@mail.com', '081234567891', 'Jl. Peanits No. 67', datetime('now'), datetime('now')),
(3, 'Budi', 'Aswansixth', 'budi@mail.com', '081298765432', 'Jl. Asia Afrika No. 69', datetime('now'), datetime('now'));

-- Reservations reference penyewa and lapangan above
INSERT OR IGNORE INTO reservasi(id_reservasi, id_penyewa, id_lapangan, tanggal, jam_mulai, durasi, tarif_total, status_pembayaran, status_reservasi, created_at, updated_at) VALUES
('R1', 1, 'LAP001', '2026-04-30', '18:00', 2, 300000, 'Lunas', 'Selesai', datetime('now'), datetime('now')),
('R2', 2, 'LAP002', '2026-05-02', '10:00', 1, 150000, 'Lunas', 'Selesai', datetime('now'), datetime('now')),
('R3', 3, 'LAP001', '2026-05-15', '19:00', 2, 300000, 'Pending', 'Aktif', datetime('now'), datetime('now'));
