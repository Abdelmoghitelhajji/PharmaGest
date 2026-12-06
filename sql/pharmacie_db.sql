CREATE DATABASE IF NOT EXISTS pharmacie_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pharmacie_db;

-- 1. Table UTILISATEUR
CREATE TABLE UTILISATEUR (
                             id_utilisateur INT AUTO_INCREMENT PRIMARY KEY,
                             nom VARCHAR(100) NOT NULL,
                             login VARCHAR(50) NOT NULL UNIQUE,
                             mot_de_passe VARCHAR(255) NOT NULL,
                             role ENUM('Admin', 'Vendeur') NOT NULL DEFAULT 'Vendeur'
);

-- 2. Table CLIENT
CREATE TABLE CLIENT (
                        id_client INT AUTO_INCREMENT PRIMARY KEY,
                        nom_client VARCHAR(100) NOT NULL,
                        telephone VARCHAR(20),
                        adresse VARCHAR(255)
);

-- 3. Table FOURNISSEUR
CREATE TABLE FOURNISSEUR (
                             id_fournisseur INT AUTO_INCREMENT PRIMARY KEY,
                             nom_fournisseur VARCHAR(100) NOT NULL,
                             telephone VARCHAR(20),
                             adresse VARCHAR(255),
                             email VARCHAR(100)
);

-- 4. Table MEDICAMENT
CREATE TABLE MEDICAMENT (
                            id_medicament INT AUTO_INCREMENT PRIMARY KEY,
                            nom_medicament VARCHAR(150) NOT NULL,
                            description TEXT,
                            prix_unitaire DECIMAL(10, 2) NOT NULL,
                            quantite_stock INT NOT NULL DEFAULT 0,
                            date_expiration DATE NOT NULL,
                            seuil_minimal INT NOT NULL DEFAULT 10
);

-- 5. Table VENTE
CREATE TABLE VENTE (
                       id_vente INT AUTO_INCREMENT PRIMARY KEY,
                       date_vente DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       montant_total DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
                       id_utilisateur INT NOT NULL,
                       id_client INT NOT NULL,
                       CONSTRAINT fk_vente_utilisateur FOREIGN KEY (id_utilisateur) REFERENCES UTILISATEUR(id_utilisateur),
                       CONSTRAINT fk_vente_client FOREIGN KEY (id_client) REFERENCES CLIENT(id_client)
);

-- 6. Table CONTENIR (Ligne de vente)
CREATE TABLE CONTENIR (
                          id_vente INT NOT NULL,
                          id_medicament INT NOT NULL,
                          quantite_vendue INT NOT NULL,
                          prix_vente DECIMAL(10, 2) NOT NULL,
                          PRIMARY KEY (id_vente, id_medicament),
                          CONSTRAINT fk_contenir_vente FOREIGN KEY (id_vente) REFERENCES VENTE(id_vente) ON DELETE CASCADE,
                          CONSTRAINT fk_contenir_medicament FOREIGN KEY (id_medicament) REFERENCES MEDICAMENT(id_medicament)
);

-- 7. Table APPROVISIONNEMENT
CREATE TABLE APPROVISIONNEMENT (
                                   id_appro INT AUTO_INCREMENT PRIMARY KEY,
                                   date_appro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   id_fournisseur INT NOT NULL,
                                   CONSTRAINT fk_appro_fournisseur FOREIGN KEY (id_fournisseur) REFERENCES FOURNISSEUR(id_fournisseur)
);

-- 8. Table RECEVOIR (Ligne d'approvisionnement)
CREATE TABLE RECEVOIR (
                          id_appro INT NOT NULL,
                          id_medicament INT NOT NULL,
                          quantite_recue INT NOT NULL,
                          prix_achat DECIMAL(10, 2) NOT NULL,
                          PRIMARY KEY (id_appro, id_medicament),
                          CONSTRAINT fk_recevoir_appro FOREIGN KEY (id_appro) REFERENCES APPROVISIONNEMENT(id_appro) ON DELETE CASCADE,
                          CONSTRAINT fk_recevoir_medicament FOREIGN KEY (id_medicament) REFERENCES MEDICAMENT(id_medicament)
);

-- ==========================================
-- JEU D'ESSAI (Données de test initiales)
-- ==========================================
INSERT INTO UTILISATEUR (nom, login, mot_de_passe, role) VALUES
                                                             ('Dr. Amine Bennani', 'admin', 'admin123', 'Admin'),
                                                             ('Sara Alami', 'vendeur', 'vendeur123', 'Vendeur');

INSERT INTO CLIENT (nom_client, telephone, adresse) VALUES
                                                        ('Client Comptoir (Anonyme)', '0000000000', 'Sur place'),
                                                        ('Karim Tazi', '0661122334', 'Guéliz, Marrakech'),
                                                        ('Fatima Zahra Idrissi', '0662998877', 'Daoudiate, Marrakech');

INSERT INTO FOURNISSEUR (nom_fournisseur, telephone, adresse, email) VALUES
                                                                         ('Sothema Pharma', '0522430000', 'Casablanca', 'contact@sothema.ma'),
                                                                         ('Cooper Pharma', '0522301122', 'Casablanca', 'commandes@cooperpharma.ma');

INSERT INTO MEDICAMENT (nom_medicament, description, prix_unitaire, quantite_stock, date_expiration, seuil_minimal) VALUES
                                                                                                                        ('Doliprane 1000mg', 'Paracétamol - Douleurs et fièvre (Boîte de 8)', 18.50, 120, '2028-05-15', 20),
                                                                                                                        ('Augmentin 1g', 'Antibiotique - Amoxicilline / Acide clavulanique', 95.00, 8, '2027-11-20', 15),
                                                                                                                        ('Spasfon Lyoc 80mg', 'Antispasmodique - Douleurs abdominales', 36.00, 45, '2028-02-10', 10),
                                                                                                                        ('Voltarène 50mg', 'Anti-inflammatoire non stéroïdien', 42.00, 5, '2027-08-30', 10),
                                                                                                                        ('Smecta Orange', 'Traitement symptomatique de la diarrhée', 29.50, 60, '2028-09-01', 15);