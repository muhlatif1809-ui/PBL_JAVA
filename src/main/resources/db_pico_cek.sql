-- ============================================================
-- QUERY CEK ISI DATABASE db_pico
-- Cara pakai di pgAdmin:
--   1. Klik kanan database db_pico > Query Tool
--   2. Buka file ini (File > Open) lalu tekan F5 (Execute)
-- ============================================================

-- Daftar tabel
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
ORDER BY table_name;

-- Jumlah baris tiap tabel
SELECT 'stands' AS tabel, COUNT(*) AS jumlah FROM stands
UNION ALL SELECT 'kategori',     COUNT(*) FROM kategori
UNION ALL SELECT 'profiles',     COUNT(*) FROM profiles
UNION ALL SELECT 'menu',         COUNT(*) FROM menu
UNION ALL SELECT 'pesanan',      COUNT(*) FROM pesanan
UNION ALL SELECT 'pesanan_item', COUNT(*) FROM pesanan_item
ORDER BY tabel;

-- Isi tabel
SELECT * FROM stands ORDER BY id;
SELECT * FROM kategori ORDER BY id;
SELECT * FROM profiles ORDER BY id;
SELECT * FROM menu ORDER BY id;
SELECT * FROM pesanan ORDER BY id;
SELECT * FROM pesanan_item ORDER BY id;
