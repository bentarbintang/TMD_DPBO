-- Database schema for Beach Eco Warrior: Guardians of the Coast
-- Table: tachievement
-- Note: Kolom `fire` diadaptasi untuk menyimpan jumlah ancaman lingkungan
--       yang berhasil dibersihkan (sampah plastik pantai, sampah laut, dan tumpahan minyak).

CREATE DATABASE IF NOT EXISTS dbecowarrior;
USE dbecowarrior;

CREATE TABLE IF NOT EXISTS tachievement (
    username VARCHAR(64) PRIMARY KEY,
    destroyer INT NOT NULL DEFAULT 0,
    fire INT NOT NULL DEFAULT 0,
    achievement INT NOT NULL DEFAULT 0
);
