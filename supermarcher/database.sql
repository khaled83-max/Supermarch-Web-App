-- ============================================
--  BASE DE DONNEES : supermarche_java
--  A executer dans MySQL avant de lancer le projet
-- ============================================

CREATE DATABASE IF NOT EXISTS supermarche_java;
USE supermarche_java;

-- ============================================
--  TABLES
-- ============================================

CREATE TABLE IF NOT EXISTS produits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prix DECIMAL(10,3) NOT NULL,
    quantite INT NOT NULL,
    categorie VARCHAR(100) NOT NULL,
    image_emoji VARCHAR(10) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS utilisateurs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('admin', 'client') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS commandes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    client_id INT NOT NULL,
    total DECIMAL(10,3) NOT NULL,
    date_commande TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    statut VARCHAR(50) DEFAULT 'En attente',
    FOREIGN KEY (client_id) REFERENCES utilisateurs(id)
);

CREATE TABLE IF NOT EXISTS commande_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    commande_id INT NOT NULL,
    produit_id INT NOT NULL,
    quantite INT NOT NULL,
    prix_unitaire DECIMAL(10,3) NOT NULL,
    FOREIGN KEY (commande_id) REFERENCES commandes(id) ON DELETE CASCADE,
    FOREIGN KEY (produit_id) REFERENCES produits(id)
);

-- ============================================
--  DONNEES DE BASE
-- ============================================

-- Produits (30 items)
INSERT INTO produits (nom, prix, quantite, categorie, image_emoji) VALUES
('Escalope de Poulet', 16.500, 25, 'Viandes & Poissons', '🥩'),
('Viande de Boeuf', 32.000, 10, 'Viandes & Poissons', '🥩'),
('Viande d''Agneau', 38.000, 8, 'Viandes & Poissons', '🥩'),
('Daurade Fraîche', 18.500, 15, 'Viandes & Poissons', '🐟'),
('Saumon Fumé', 45.000, 5, 'Viandes & Poissons', '🍣'),
('Crevettes Royales', 55.000, 12, 'Viandes & Poissons', '🦐'),
('Saucisses de Volaille', 9.500, 30, 'Viandes & Poissons', '🌭'),
('Sardines Fraîches', 4.500, 40, 'Viandes & Poissons', '🐟'),

('Pommes Rouges', 4.800, 50, 'Légumes & Fruits', '🍎'),
('Bananes', 6.500, 35, 'Légumes & Fruits', '🍌'),
('Tomates', 1.800, 40, 'Légumes & Fruits', '🍅'),
('Pommes de Terre', 1.500, 60, 'Légumes & Fruits', '🥔'),
('Oignons', 1.200, 45, 'Légumes & Fruits', '🧅'),
('Fraises', 8.000, 20, 'Légumes & Fruits', '🍓'),
('Oranges Douces', 3.500, 30, 'Légumes & Fruits', '🍊'),
('Salade Laitue', 1.000, 25, 'Légumes & Fruits', '🥬'),

('Lait Demi-écrémé (1L)', 1.350, 50, 'Produits Laitiers', '🥛'),
('Beurre Doux (200g)', 4.200, 15, 'Produits Laitiers', '🧈'),
('Yaourt Nature (x4)', 1.800, 30, 'Produits Laitiers', '🍦'),
('Fromage Gruyère Râpé', 6.500, 20, 'Produits Laitiers', '🧀'),
('Crème Fraîche', 2.500, 25, 'Produits Laitiers', '🍶'),

('Eau Minérale (1.5L)', 0.900, 100, 'Boissons', '💧'),
('Jus d''Orange 100%', 3.800, 20, 'Boissons', '🧃'),
('Soda Cola (1L)', 2.500, 40, 'Boissons', '🥤'),
('Café Moulu (250g)', 5.500, 15, 'Boissons', '☕'),
('Thé Vert', 3.000, 25, 'Boissons', '🍵'),

('Gel Douche (400ml)', 8.500, 20, 'Hygiène & Entretien', '🧴'),
('Dentifrice', 4.500, 30, 'Hygiène & Entretien', '🪥'),
('Liquide Vaisselle', 3.200, 40, 'Hygiène & Entretien', '🧼'),
('Papier Toilette (x6)', 5.800, 35, 'Hygiène & Entretien', '🧻');

-- Utilisateurs par defaut
-- Les mots de passe seront hachés via l'API, mais nous insérons ici des utilisateurs avec des hachages générés par notre PasswordUtils (ex: salt:hash)
-- admin123 hash pre-calculé
INSERT INTO utilisateurs (username, password_hash, role) VALUES 
('Admin', '1b2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d:15e2b0d3c33891ebb0f1ef609ec419420c20e320ce94c65fbc8c3312448eb225', 'admin'),
('Ali', '1b2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d:c81881ec379cb39d2cffc5b96eeefc34ab5141c25178696ab1496b6b7cfcd490', 'client');
