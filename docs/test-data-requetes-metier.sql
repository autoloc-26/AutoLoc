-- Script SQL pour insérer des données de test pour les requêtes métier
-- AutoLoc - Gestion de location de véhicules

-- ==============================================
-- 1. INSERTION DES AGENCES
-- ==============================================

INSERT INTO table_agence (nom, ville, adresse, telephone) VALUES
('Agence Tunis Centre', 'Tunis', 'Avenue Habib Bourguiba', '71123456'),
('Agence Sousse', 'Sousse', 'Boulevard de la Corniche', '73456789'),
('Agence Sfax', 'Sfax', 'Avenue de la Liberté', '74789012'),
('Agence Monastir', 'Monastir', 'Route de la Plage', '73234567');

-- ==============================================
-- 2. INSERTION DES CLIENTS
-- ==============================================

INSERT INTO table_client (nom, prenom, email, telephone, num_permis, date_inscription) VALUES
('Dupont', 'Jean', 'jean.dupont@email.com', '98765432', 'P123456', '2023-01-15'),
('Martin', 'Marie', 'marie.martin@email.com', '98123456', 'P234567', '2023-02-20'),
('Bernard', 'Pierre', 'pierre.bernard@email.com', '97654321', 'P345678', '2023-03-10'),
('Dubois', 'Sophie', 'sophie.dubois@email.com', '96543210', 'P456789', '2023-04-05'),
('Leroy', 'Thomas', 'thomas.leroy@email.com', '95432109', 'P567890', '2023-05-12');

-- ==============================================
-- 3. INSERTION DES VÉHICULES
-- ==============================================

-- Véhicules à Tunis
INSERT INTO table_vehicule (immatriculation, marque, modele, categorie, tarif_journalier, statut, agence_id_agence) VALUES
('TUN-1234-TN', 'Peugeot', '308', 'BERLINE', 80.00, 'DISPONIBLE', 1),
('TUN-5678-TN', 'Renault', 'Clio', 'CITADINE', 50.00, 'DISPONIBLE', 1),
('TUN-9012-TN', 'Toyota', 'RAV4', 'SUV', 120.00, 'DISPONIBLE', 1),
('TUN-3456-TN', 'Mercedes', 'Classe C', 'LUXE', 200.00, 'DISPONIBLE', 1);

-- Véhicules à Sousse
INSERT INTO table_vehicule (immatriculation, marque, modele, categorie, tarif_journalier, statut, agence_id_agence) VALUES
('SOU-1111-TN', 'Ford', 'Focus', 'COMPACTE', 70.00, 'DISPONIBLE', 2),
('SOU-2222-TN', 'Volkswagen', 'Golf', 'COMPACTE', 75.00, 'DISPONIBLE', 2),
('SOU-3333-TN', 'Nissan', 'Qashqai', 'SUV', 110.00, 'DISPONIBLE', 2);

-- Véhicules à Sfax
INSERT INTO table_vehicule (immatriculation, marque, modele, categorie, tarif_journalier, statut, agence_id_agence) VALUES
('SFX-4444-TN', 'Citroën', 'C3', 'CITADINE', 55.00, 'DISPONIBLE', 3),
('SFX-5555-TN', 'Peugeot', '2008', 'SUV', 95.00, 'DISPONIBLE', 3);

-- Véhicules à Monastir
INSERT INTO table_vehicule (immatriculation, marque, modele, categorie, tarif_journalier, statut, agence_id_agence) VALUES
('MON-6666-TN', 'Hyundai', 'i30', 'BERLINE', 85.00, 'DISPONIBLE', 4);

-- ==============================================
-- 4. INSERTION DES RÉSERVATIONS
-- ==============================================

-- Réservations de Jean Dupont (client le plus actif - 5 réservations)
INSERT INTO table_reservation (date_debut, date_fin, statut, client_id_client, vehicule_id_vehicule) VALUES
('2024-01-10', '2024-01-15', 'TERMINEE', 1, 1),
('2024-02-05', '2024-02-10', 'TERMINEE', 1, 2),
('2024-03-20', '2024-03-25', 'TERMINEE', 1, 3),
('2024-06-15', '2024-06-20', 'TERMINEE', 1, 1),
('2024-12-20', '2024-12-25', 'CONFIRMEE', 1, 1);

-- Réservations de Marie Martin (4 réservations)
INSERT INTO table_reservation (date_debut, date_fin, statut, client_id_client, vehicule_id_vehicule) VALUES
('2024-02-15', '2024-02-20', 'TERMINEE', 2, 5),
('2024-04-10', '2024-04-15', 'TERMINEE', 2, 6),
('2024-07-01', '2024-07-10', 'TERMINEE', 2, 7),
('2024-11-05', '2024-11-10', 'CONFIRMEE', 2, 5);

-- Réservations de Pierre Bernard (3 réservations)
INSERT INTO table_reservation (date_debut, date_fin, statut, client_id_client, vehicule_id_vehicule) VALUES
('2024-03-01', '2024-03-07', 'TERMINEE', 3, 8),
('2024-05-15', '2024-05-20', 'TERMINEE', 3, 9),
('2024-08-20', '2024-08-25', 'TERMINEE', 3, 10);

-- Réservations de Sophie Dubois (2 réservations)
INSERT INTO table_reservation (date_debut, date_fin, statut, client_id_client, vehicule_id_vehicule) VALUES
('2024-04-01', '2024-04-05', 'TERMINEE', 4, 4),
('2024-09-10', '2024-09-15', 'TERMINEE', 4, 2);

-- Réservations de Thomas Leroy (1 réservation)
INSERT INTO table_reservation (date_debut, date_fin, statut, client_id_client, vehicule_id_vehicule) VALUES
('2024-05-01', '2024-05-10', 'TERMINEE', 5, 3);

-- ==============================================
-- 5. INSERTION DES CONTRATS
-- ==============================================

-- Contrats pour les réservations de Jean Dupont
INSERT INTO table_contrat (date_signature, montant_total, valide, reservation_id_reservation) VALUES
('2024-01-09', 400.00, true, 1),
('2024-02-04', 250.00, true, 2),
('2024-03-19', 600.00, true, 3),
('2024-06-14', 400.00, true, 4),
('2024-12-19', 400.00, true, 5);

-- Contrats pour les réservations de Marie Martin
INSERT INTO table_contrat (date_signature, montant_total, valide, reservation_id_reservation) VALUES
('2024-02-14', 350.00, true, 6),
('2024-04-09', 375.00, true, 7),
('2024-06-30', 990.00, true, 8),
('2024-11-04', 350.00, true, 9);

-- Contrats pour les réservations de Pierre Bernard
INSERT INTO table_contrat (date_signature, montant_total, valide, reservation_id_reservation) VALUES
('2024-02-29', 385.00, true, 10),
('2024-05-14', 475.00, true, 11),
('2024-08-19', 425.00, true, 12);

-- Contrats pour les réservations de Sophie Dubois
INSERT INTO table_contrat (date_signature, montant_total, valide, reservation_id_reservation) VALUES
('2024-03-31', 800.00, true, 13),
('2024-09-09', 250.00, true, 14);

-- Contrats pour les réservations de Thomas Leroy
INSERT INTO table_contrat (date_signature, montant_total, valide, reservation_id_reservation) VALUES
('2024-04-30', 1200.00, true, 15);

-- ==============================================
-- 6. INSERTION DE RÉSERVATIONS FUTURES (pour test échéance)
-- ==============================================

-- Réservations qui se terminent bientôt (dans les 2 jours)
INSERT INTO table_reservation (date_debut, date_fin, statut, client_id_client, vehicule_id_vehicule) VALUES
('2024-12-10', '2024-12-13', 'EN_COURS', 1, 2),
('2024-12-11', '2024-12-14', 'EN_COURS', 2, 6);

-- Contrats associés
INSERT INTO table_contrat (date_signature, montant_total, valide, reservation_id_reservation) VALUES
('2024-12-09', 150.00, true, 16),
('2024-12-10', 280.00, true, 17);

-- ==============================================
-- 7. VÉRIFICATION DES DONNÉES
-- ==============================================

-- Compter les enregistrements
SELECT 'Agences' as Table_Name, COUNT(*) as Count FROM table_agence
UNION ALL
SELECT 'Clients', COUNT(*) FROM table_client
UNION ALL
SELECT 'Véhicules', COUNT(*) FROM table_vehicule
UNION ALL
SELECT 'Réservations', COUNT(*) FROM table_reservation
UNION ALL
SELECT 'Contrats', COUNT(*) FROM table_contrat;

-- ==============================================
-- NOTES IMPORTANTES
-- ==============================================

-- Pour tester les requêtes métier:

-- 1. REQUÊTES KEYWORD:
--    - Contrats de "Dupont Jean" : 5 contrats attendus
--    - Réservations "Dupont Jean" véhicule 1 entre 2024-01-01 et 2024-12-31 : 3 réservations
--    - Agences avec contrat > 1000 : Agence Tunis Centre (via contrat de 1200 de Thomas Leroy)

-- 2. REQUÊTES JPQL:
--    - Véhicules disponibles à Tunis, catégorie BERLINE, période 2024-12-15 au 2024-12-20 : 
--      Devrait retourner véhicule TUN-1234-TN (il a une réservation qui se termine le 2024-12-25)
--    
--    - CA par agence :
--      * Agence Tunis Centre : 2050.00 (400 + 250 + 600 + 400 + 400)
--      * Agence Sousse : 2065.00 (350 + 375 + 990 + 350)
--      * Agence Sfax : 810.00 (385 + 475 + 425)
--      * Agence Monastir : 1200.00
--    
--    - Contrats arrivant à échéance (48h) : 2 contrats (ceux avec dateFin 2024-12-13 et 2024-12-14)
--    
--    - Top 5 clients :
--      1. Dupont Jean : 5 réservations
--      2. Martin Marie : 4 réservations
--      3. Bernard Pierre : 3 réservations
--      4. Dubois Sophie : 2 réservations
--      5. Leroy Thomas : 1 réservation

-- ==============================================
-- REMARQUES POUR L'ADAPTATION
-- ==============================================

-- ⚠️ Ajustez les dates en fonction de la date actuelle pour les tests d'échéance
-- ⚠️ Les noms de tables dépendent de votre configuration JPA (@Table)
-- ⚠️ Les ID sont auto-générés, ajustez si nécessaire
-- ⚠️ Vérifiez les valeurs d'énums (BERLINE, SUV, DISPONIBLE, etc.)
