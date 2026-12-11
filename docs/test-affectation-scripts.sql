-- ========================================
-- Scripts SQL pour tester les affectations
-- ========================================

-- ===== 1. VÉRIFIER LES DONNÉES INITIALES =====

-- Lister tous les clients
SELECT * FROM table_client;

-- Lister tous les véhicules
SELECT * FROM table_vehicule;

-- Lister tous les équipements
SELECT * FROM table_equipement;

-- Lister toutes les réservations
SELECT * FROM table_reservation;

-- Lister tous les contrats
SELECT * FROM table_contrat;

-- ===== 2. VÉRIFIER L'AFFECTATION RÉSERVATION → CLIENT =====

-- Voir les réservations avec leurs clients
SELECT 
    r.id_reservation,
    r.date_debut,
    r.date_fin,
    r.statut,
    c.nom AS client_nom,
    c.prenom AS client_prenom
FROM table_reservation r
LEFT JOIN table_client c ON r.client_id_client = c.id_client;

-- ===== 3. VÉRIFIER L'AFFECTATION VÉHICULE → ÉQUIPEMENT =====

-- Voir les véhicules avec leurs équipements
SELECT 
    v.id_vehicule,
    v.immatriculation,
    v.marque,
    v.modele,
    e.libelle AS equipement
FROM table_vehicule v
LEFT JOIN vehicule_equipement ve ON v.id_vehicule = ve.id_vehicule
LEFT JOIN table_equipement e ON ve.id_equipement = e.id_equipement;

-- Compter le nombre d'équipements par véhicule
SELECT 
    v.immatriculation,
    COUNT(ve.id_equipement) AS nb_equipements
FROM table_vehicule v
LEFT JOIN vehicule_equipement ve ON v.id_vehicule = ve.id_vehicule
GROUP BY v.id_vehicule, v.immatriculation;

-- ===== 4. VÉRIFIER L'AFFECTATION MAINTENANCE → VÉHICULE =====

-- Voir les maintenances avec leurs véhicules
SELECT 
    m.id_maintenance,
    m.description,
    m.date_debut,
    m.date_fin,
    v.immatriculation,
    v.statut AS vehicule_statut
FROM table_maintenance m
LEFT JOIN table_vehicule v ON m.vehicule_id_vehicule = v.id_vehicule;

-- Véhicules en maintenance
SELECT 
    v.id_vehicule,
    v.immatriculation,
    v.marque,
    v.modele,
    v.statut
FROM table_vehicule v
WHERE v.statut = 'MAINTENANCE';

-- ===== 5. VÉRIFIER L'AFFECTATION CONTRAT → RÉSERVATION =====

-- Voir les réservations avec leurs contrats
SELECT 
    r.id_reservation,
    r.date_debut,
    r.date_fin,
    r.statut AS reservation_statut,
    c.id_contrat,
    c.date_signature,
    c.montant_total,
    c.valide AS contrat_valide
FROM table_reservation r
LEFT JOIN table_contrat c ON r.id_reservation = c.reservation_id_reservation;

-- Réservations sans contrat
SELECT 
    r.id_reservation,
    r.date_debut,
    r.date_fin,
    r.statut
FROM table_reservation r
WHERE NOT EXISTS (
    SELECT 1 FROM table_contrat c 
    WHERE c.reservation_id_reservation = r.id_reservation
);

-- ===== 6. VUE COMPLÈTE : RÉSERVATION → CLIENT + VÉHICULE + CONTRAT =====

SELECT 
    r.id_reservation,
    r.date_debut,
    r.date_fin,
    r.statut AS reservation_statut,
    -- Client
    cl.nom AS client_nom,
    cl.prenom AS client_prenom,
    cl.email AS client_email,
    -- Véhicule
    v.immatriculation,
    v.marque,
    v.modele,
    v.statut AS vehicule_statut,
    v.tarif_journalier,
    -- Contrat
    ct.id_contrat,
    ct.date_signature,
    ct.montant_total,
    ct.valide AS contrat_valide
FROM table_reservation r
LEFT JOIN table_client cl ON r.client_id_client = cl.id_client
LEFT JOIN table_vehicule v ON r.vehicule_id_vehicule = v.id_vehicule
LEFT JOIN table_contrat ct ON r.id_reservation = ct.reservation_id_reservation
ORDER BY r.id_reservation;

-- ===== 7. STATISTIQUES =====

-- Nombre de réservations par statut
SELECT 
    statut,
    COUNT(*) AS nombre
FROM table_reservation
GROUP BY statut;

-- Nombre de véhicules par statut
SELECT 
    statut,
    COUNT(*) AS nombre
FROM table_vehicule
GROUP BY statut;

-- Montant total des contrats
SELECT 
    COUNT(*) AS nombre_contrats,
    SUM(montant_total) AS montant_total,
    AVG(montant_total) AS montant_moyen
FROM table_contrat
WHERE valide = true;

-- Véhicules les plus réservés
SELECT 
    v.immatriculation,
    v.marque,
    v.modele,
    COUNT(r.id_reservation) AS nombre_reservations
FROM table_vehicule v
LEFT JOIN table_reservation r ON v.id_vehicule = r.vehicule_id_vehicule
GROUP BY v.id_vehicule, v.immatriculation, v.marque, v.modele
ORDER BY nombre_reservations DESC;

-- ===== 8. NETTOYAGE (Optionnel - pour réinitialiser) =====

-- ATTENTION : Supprimer toutes les données
-- Décommenter les lignes suivantes si nécessaire

-- DELETE FROM table_contrat;
-- DELETE FROM table_reservation;
-- DELETE FROM vehicule_equipement;
-- DELETE FROM table_maintenance;
-- DELETE FROM table_vehicule;
-- DELETE FROM table_equipement;
-- DELETE FROM table_client;
-- DELETE FROM table_agence;

-- ===== 9. REQUÊTES DE DIAGNOSTIC =====

-- Vérifier l'intégrité référentielle
SELECT 'Réservations sans client' AS probleme, COUNT(*) AS nombre
FROM table_reservation WHERE client_id_client IS NULL
UNION ALL
SELECT 'Réservations sans véhicule', COUNT(*)
FROM table_reservation WHERE vehicule_id_vehicule IS NULL
UNION ALL
SELECT 'Contrats sans réservation', COUNT(*)
FROM table_contrat WHERE reservation_id_reservation IS NULL
UNION ALL
SELECT 'Maintenances sans véhicule', COUNT(*)
FROM table_maintenance WHERE vehicule_id_vehicule IS NULL;

-- Vérifier les dates invalides
SELECT 
    id_reservation,
    date_debut,
    date_fin,
    'Date fin avant date début' AS probleme
FROM table_reservation
WHERE date_fin < date_debut;

-- ===== 10. ACCÈS CONSOLE H2 (Application en cours d'exécution) =====

-- URL : http://localhost:8081/api/h2-console
-- JDBC URL : jdbc:h2:mem:autoloc
-- Username : sa
-- Password : (vide)
