# Guide de Test - Services d'Affectation AutoLoc

## 📋 Table des matières

1. [Vue d'ensemble](#vue-densemble)
2. [Configuration requise](#configuration-requise)
3. [Méthodes de test](#méthodes-de-test)
4. [Tests unitaires (JUnit)](#tests-unitaires-junit)
5. [Tests d'intégration (Postman)](#tests-dintégration-postman)
6. [Tests SQL (Console H2)](#tests-sql-console-h2)
7. [Troubleshooting](#troubleshooting)

---

## 🎯 Vue d'ensemble

Ce projet implémente **5 services d'affectation** pour gérer les relations entre les entités du système AutoLoc :

| Service | Description | Endpoint |
|---------|-------------|----------|
| `affecterReservationAClient` | Lie une réservation à un client | PUT `/api/affectations/reservations/{id}/client` |
| `affecterVehiculeAEquipement` | Ajoute un équipement à un véhicule | PUT `/api/affectations/vehicules/{idV}/equipements/{idE}` |
| `affecterMaintenanceAvehicule` | Crée une maintenance pour un véhicule | POST `/api/affectations/vehicules/maintenances` |
| `affecterContratAReservation` | Crée un contrat pour une réservation | POST `/api/affectations/contrats` |
| `creerReservationEtContratAssocie` | Crée réservation + contrat en 1 transaction | POST `/api/affectations/reservations-contrats` |

---

## ⚙️ Configuration requise

### Prérequis

- **Java 17** ou supérieur
- **Maven 3.8+** (inclus via mvnw)
- **Postman** (optionnel, pour les tests REST)

### Outils disponibles

- ✅ Maven Wrapper (`mvnw` / `mvnw.cmd`)
- ✅ Base de données H2 en mémoire
- ✅ Console H2 activée
- ✅ Swagger UI
- ✅ Tests JUnit 5

---

## 🧪 Méthodes de test

### Méthode 1 : Tests unitaires automatisés ⚡ (Recommandé)

**Avantages** : Rapide, automatique, isolé, reproductible

```bash
cd AutoLoc
./mvnw test -Dtest=AffectationServiceTest
```

**Résultat attendu** :
```
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

### Méthode 2 : Tests REST avec Postman 🔧

**Avantages** : Tests réalistes, interface visuelle, debugging facile

1. **Démarrer l'application**
   ```bash
   ./mvnw spring-boot:run
   ```

2. **Importer la collection Postman**
   - Fichier : `postman_affectation_collection.json`
   - Importer dans Postman

3. **Exécuter les requêtes dans l'ordre**
   - Setup : Créer les données de test
   - Tests : Tester chaque service

---

### Méthode 3 : Tests SQL directs 🗄️

**Avantages** : Vérification base de données, diagnostics

1. **Accéder à la console H2**
   - URL : http://localhost:8081/api/h2-console
   - JDBC URL : `jdbc:h2:mem:autoloc`
   - Username : `sa`
   - Password : (vide)

2. **Exécuter les requêtes SQL**
   - Fichier : `docs/test-affectation-scripts.sql`

---

### Méthode 4 : Swagger UI 📖

**Avantages** : Documentation interactive, test direct

- URL : http://localhost:8081/api/swagger-ui.html
- Section : **Affectations**
- Try it out → Execute

---

## 🧩 Tests unitaires (JUnit)

### Fichier : `AffectationServiceTest.java`

### Structure des tests

```java
@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AffectationServiceTest {
    
    @Test
    @Order(1)
    @DisplayName("Test 1: Affecter une réservation à un client")
    public void testAffecterReservationAClient() { ... }
    
    // ... 4 autres tests
}
```

### Exécution

#### Tous les tests
```bash
./mvnw test -Dtest=AffectationServiceTest
```

#### Un test spécifique
```bash
./mvnw test -Dtest=AffectationServiceTest#testAffecterReservationAClient
```

#### Avec logs détaillés
```bash
./mvnw test -Dtest=AffectationServiceTest -X
```

### Vérification des résultats

Chercher dans la sortie :
```
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Logs de test détaillés :
```
=== Test 1: Affecter une réservation à un client ===
✓ Test réussi : Réservation #1 affectée au client Dupont Jean
```

---

## 📮 Tests d'intégration (Postman)

### Étape 1 : Démarrer l'application

```bash
cd AutoLoc
./mvnw spring-boot:run
```

Attendre le message :
```
Started AutoLocApplication in X.XXX seconds
```

### Étape 2 : Importer la collection

1. Ouvrir Postman
2. File → Import
3. Sélectionner `postman_affectation_collection.json`
4. Collection importée : **AutoLoc - Affectation Services**

### Étape 3 : Exécuter les requêtes

#### Phase Setup (Obligatoire en premier)

Exécuter dans l'ordre :

1. ✅ **Setup - Créer une agence**
   - Crée l'agence avec ID=1
   
2. ✅ **Setup - Créer un client**
   - Crée Dupont Jean avec ID=1
   
3. ✅ **Setup - Créer un véhicule**
   - Crée Renault Clio ABC-123-XY avec ID=1
   
4. ✅ **Setup - Créer un équipement**
   - Crée GPS avec ID=1
   
5. ✅ **Setup - Créer une réservation sans client**
   - Crée réservation sans client ni contrat avec ID=1

#### Phase Tests

1. ✅ **Test 1 : Affecter une réservation à un client**
   ```http
   PUT /api/affectations/reservations/1/client?nom=Dupont&prenom=Jean
   ```
   **Résultat attendu** : Réservation #1 maintenant liée au client Dupont Jean

2. ✅ **Test 2 : Affecter un équipement à un véhicule**
   ```http
   PUT /api/affectations/vehicules/1/equipements/1
   ```
   **Résultat attendu** : Véhicule #1 a maintenant l'équipement GPS

3. ✅ **Test 3 : Affecter une maintenance à un véhicule**
   ```http
   POST /api/affectations/vehicules/maintenances?description=Révision&immatriculation=ABC-123-XY
   ```
   **Résultat attendu** : Véhicule en statut MAINTENANCE

4. ✅ **Test 4 : Affecter un contrat à une réservation**
   ```http
   POST /api/affectations/contrats?dateSignature=2026-11-27&dateDebut=2026-12-01&dateFin=2026-12-05
   ```
   **Résultat attendu** : Contrat créé avec calcul automatique du montant

5. ✅ **Test 5 : Créer réservation et contrat associé**
   ```http
   POST /api/affectations/reservations-contrats
   Body: { ... JSON complet ... }
   ```
   **Résultat attendu** : Réservation et contrat créés en une seule transaction

---

## 🗄️ Tests SQL (Console H2)

### Accès à la console

1. **Démarrer l'application**
   ```bash
   ./mvnw spring-boot:run
   ```

2. **Ouvrir le navigateur**
   - URL : http://localhost:8081/api/h2-console

3. **Connexion**
   - JDBC URL : `jdbc:h2:mem:autoloc`
   - Username : `sa`
   - Password : (laisser vide)
   - Cliquer sur **Connect**

### Requêtes de vérification

#### Voir toutes les réservations avec leurs clients
```sql
SELECT 
    r.id_reservation,
    r.date_debut,
    r.date_fin,
    c.nom AS client_nom,
    c.prenom AS client_prenom
FROM table_reservation r
LEFT JOIN table_client c ON r.client_id_client = c.id_client;
```

#### Voir les véhicules avec leurs équipements
```sql
SELECT 
    v.immatriculation,
    v.marque,
    v.modele,
    e.libelle AS equipement
FROM table_vehicule v
LEFT JOIN vehicule_equipement ve ON v.id_vehicule = ve.id_vehicule
LEFT JOIN table_equipement e ON ve.id_equipement = e.id_equipement;
```

#### Voir les maintenances
```sql
SELECT 
    m.description,
    m.date_debut,
    v.immatriculation,
    v.statut
FROM table_maintenance m
LEFT JOIN table_vehicule v ON m.vehicule_id_vehicule = v.id_vehicule;
```

#### Vue complète
```sql
SELECT 
    r.id_reservation,
    cl.nom AS client,
    v.immatriculation AS vehicule,
    ct.montant_total AS montant
FROM table_reservation r
LEFT JOIN table_client cl ON r.client_id_client = cl.id_client
LEFT JOIN table_vehicule v ON r.vehicule_id_vehicule = v.id_vehicule
LEFT JOIN table_contrat ct ON r.id_reservation = ct.reservation_id_reservation;
```

**Fichier complet** : `docs/test-affectation-scripts.sql`

---

## 🐛 Troubleshooting

### Problème : Tests échouent

**Symptôme** :
```
Tests run: 5, Failures: 1, Errors: 0
```

**Solutions** :
1. Vérifier la configuration de test
   ```bash
   cat src/test/resources/application-test.properties
   ```

2. Nettoyer et recompiler
   ```bash
   ./mvnw clean compile test -Dtest=AffectationServiceTest
   ```

3. Vérifier les logs de test
   ```bash
   cat target/surefire-reports/*.txt
   ```

---

### Problème : Application ne démarre pas

**Symptôme** :
```
Port 8081 already in use
```

**Solutions** :
1. Vérifier qu'aucune instance ne tourne
   ```powershell
   netstat -ano | findstr :8081
   ```

2. Tuer le processus
   ```powershell
   taskkill /PID <PID> /F
   ```

3. Ou changer le port dans `application.properties`
   ```properties
   server.port=8082
   ```

---

### Problème : Postman retourne 404

**Symptôme** :
```
404 Not Found
```

**Solutions** :
1. Vérifier que l'application est démarrée
2. Vérifier l'URL : doit commencer par `/api`
   - ✅ Correct : `http://localhost:8081/api/affectations/...`
   - ❌ Incorrect : `http://localhost:8081/affectations/...`

3. Vérifier Swagger UI
   - http://localhost:8081/api/swagger-ui.html

---

### Problème : Console H2 ne se connecte pas

**Symptôme** :
```
Database not found
```

**Solutions** :
1. Vérifier que l'application tourne
2. Utiliser l'URL exacte : `jdbc:h2:mem:autoloc`
3. Username : `sa`, Password : (vide)
4. Vérifier dans `application.properties` :
   ```properties
   spring.h2.console.enabled=true
   ```

---

### Problème : Données de test manquantes

**Symptôme** :
```
404 Not Found - Client introuvable
```

**Solutions** :
1. Exécuter les requêtes Setup de Postman dans l'ordre
2. Ou utiliser les tests JUnit qui créent les données automatiquement
3. Vérifier dans la console H2 :
   ```sql
   SELECT COUNT(*) FROM table_client;
   SELECT COUNT(*) FROM table_vehicule;
   ```

---

## 📊 Résumé des commandes

### Compilation
```bash
./mvnw clean compile
```

### Tests unitaires
```bash
./mvnw test -Dtest=AffectationServiceTest
```

### Lancer l'application
```bash
./mvnw spring-boot:run
```

### Accès aux interfaces

| Interface | URL |
|-----------|-----|
| Swagger UI | http://localhost:8081/api/swagger-ui.html |
| Console H2 | http://localhost:8081/api/h2-console |

---

## ✅ Checklist de test

Avant de valider :

- [ ] Compilation réussie (`mvnw clean compile`)
- [ ] Tests unitaires passent (`mvnw test`)
- [ ] Application démarre (`mvnw spring-boot:run`)
- [ ] Swagger UI accessible
- [ ] Console H2 accessible
- [ ] Postman Setup exécuté
- [ ] 5 tests Postman réussis
- [ ] Vérification SQL OK

---

## 📚 Ressources

- **Code source** : `src/main/java/esprit/tn/autoloc/`
- **Tests** : `src/test/java/esprit/tn/autoloc/AffectationServiceTest.java`
- **Postman** : `postman_affectation_collection.json`
- **SQL** : `docs/test-affectation-scripts.sql`
- **Documentation** : `docs/README-TESTS.md` (ce fichier)

---

## 🎓 Conclusion

Les 5 services d'affectation sont **fonctionnels et testés** :

✅ **Architecture propre** : Controllers → Services → DTOs  
✅ **Tests automatisés** : 5/5 passent  
✅ **Tests manuels** : Collection Postman complète  
✅ **Vérification SQL** : Scripts prêts à l'emploi  
✅ **Documentation** : Swagger + Guides  

**Prêt pour la production ! 🚀**
