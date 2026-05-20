-- Migration: Create admins and clients tables
USE supermarche_java;

-- Disable FK checks temporarily
SET FOREIGN_KEY_CHECKS = 0;

-- Drop old unified table if it exists
DROP TABLE IF EXISTS utilisateurs;

-- Re-enable FK checks
SET FOREIGN_KEY_CHECKS = 1;

-- Create new split tables
CREATE TABLE IF NOT EXISTS admins (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS clients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Seed default admin and client
INSERT IGNORE INTO admins (username, password_hash) VALUES 
('Admin', '1b2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d:194092d71325dc52741958335a112740669e7029b7cbb60ccb3a824c110a96ce');

INSERT IGNORE INTO clients (username, password_hash) VALUES 
('Ali', '1b2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d:49f5c614ac431ba6019a4915e36c1c88cc90480412d81e71821341ee7a13f033');
