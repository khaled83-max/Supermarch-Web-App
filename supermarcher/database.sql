-- ============================================
--  BASE DE DONNEES : supermarche_java
--  A executer dans MySQL avant de lancer le projet
-- ============================================

-- Creer la base de donnees
CREATE DATABASE IF NOT EXISTS supermarche_java;
USE supermarche_java;

-- ============================================
--  TABLE PRODUITS
-- ============================================
CREATE TABLE IF NOT EXISTS produits (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nom         VARCHAR(100) NOT NULL,
    prix        DOUBLE NOT NULL,
    quantite    INT NOT NULL
);

-- ============================================
--  TABLE UTILISATEURS (admin + clients)
--  Le mot_de_passe stocke soit :
--    - format heritage : texte clair
--    - format securise : salt:hash_hex (SHA-256)
--  La migration vers le format securise
--  se fait automatiquement a la premiere connexion.
-- ============================================
CREATE TABLE IF NOT EXISTS utilisateurs (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nom         VARCHAR(100) NOT NULL,
    mot_de_passe VARCHAR(255) NOT NULL,
    role        VARCHAR(20) NOT NULL   -- 'admin' ou 'client'
);

-- ============================================
--  TABLE COMMANDES
-- ============================================
CREATE TABLE IF NOT EXISTS commandes (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    client_nom  VARCHAR(100) NOT NULL,
    produit_nom VARCHAR(100) NOT NULL,
    prix        DOUBLE NOT NULL,
    date_commande TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
--  DONNEES DE BASE
--  ATTENTION : Les mots de passe ci-dessous
--  sont en clair. A la premiere connexion,
--  l'application les hashera automatiquement
--  avec SHA-256 + sel. Pour une installation
--  en production, pre-hachez les mots de passe.
-- ============================================

-- Produits
INSERT INTO produits (nom, prix, quantite) VALUES
('Lait',        1.5,  10),
('Pain',        0.8,  15),
('Jus_Orange',  2.3,   2),
('Chocolat',    1.9,   8),
('Eau',         0.5,  20),
('Beurre',      3.2,   5);

-- Utilisateurs
INSERT INTO utilisateurs (nom, mot_de_passe, role) VALUES
('Admin',  'admin123',  'admin'),
('Ali',    'ali123',    'client'),
('Sonia',  'sonia123',  'client'),
('Mehdi',  'mehdi123',  'client');

-- Verifier les donnees
SELECT * FROM produits;
SELECT * FROM utilisateurs;
