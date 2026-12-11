package esprit.tn.autoloc;

import esprit.tn.autoloc.Entities.*;
import esprit.tn.autoloc.dto.ContratDTO;
import esprit.tn.autoloc.dto.ReservationResponseDTO;
import esprit.tn.autoloc.dto.ReservationWithContratRequestDTO;
import esprit.tn.autoloc.dto.VehiculeDTO;
import esprit.tn.autoloc.repository.*;
import esprit.tn.autoloc.services.IAffectationService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Slf4j
public class AffectationServiceTest {

    @Autowired
    private IAffectationService affectationService;

    @Autowired
    private IClientRepository clientRepository;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

    @Autowired
    private IReservationRepository reservationRepository;

    @Autowired
    private IEquipementRepository equipementRepository;

    @Autowired
    private IAgenceRepository agenceRepository;

    @Autowired
    private IContratRepository contratRepository;

    private Client client1;
    private Vehicule vehicule1;
    private Equipement equipement1;
    private Agence agence1;

    @BeforeEach
    public void setUp() {
        log.info("=== Préparation des données de test ===");

        // Créer une agence
        agence1 = Agence.builder()
                .nom("Agence Centre-Ville")
                .adresse("123 Rue Principale")
                .telephone("01234567")
                .build();
        agence1 = agenceRepository.save(agence1);

        // Créer un client
        client1 = Client.builder()
                .nom("Dupont")
                .prenom("Jean")
                .email("jean.dupont@example.com")
                .telephone("0612345678")
                .numPermis("PERM123456")
                .dateInscription(LocalDate.now())
                .build();
        client1 = clientRepository.save(client1);

        // Créer un véhicule
        vehicule1 = Vehicule.builder()
                .immatriculation("ABC-123-XY")
                .marque("Renault")
                .modele("Clio")
                .categorie(CategorieVehicule.CITADINE)
                .tarifJournalier(new BigDecimal("45.00"))
                .statut(StatutVehicule.DISPONIBLE)
                .agence(agence1)
                .build();
        vehicule1 = vehiculeRepository.save(vehicule1);

        // Créer un équipement
        equipement1 = Equipement.builder()
                .libelle("GPS")
                .build();
        equipement1 = equipementRepository.save(equipement1);

        log.info("✓ Données de test créées : Client #{}, Véhicule #{}, Equipement #{}",
                client1.getIdClient(), vehicule1.getIdVehicule(), equipement1.getIdEquipement());
    }

    @Test
    @Order(1)
    @Transactional
    @DisplayName("Test 1: Affecter une réservation à un client")
    public void testAffecterReservationAClient() {
        log.info("=== Test 1: Affecter une réservation à un client ===");

        // Créer une réservation sans client
        Reservation reservation = Reservation.builder()
                .dateDebut(LocalDate.now().plusDays(1))
                .dateFin(LocalDate.now().plusDays(3))
                .statut(StatutReservation.EN_ATTENTE)
                .vehicule(vehicule1)
                .build();
        reservation = reservationRepository.save(reservation);
        log.info("Réservation créée sans client : ID #{}", reservation.getIdReservation());

        // Affecter la réservation au client
        ReservationResponseDTO result = affectationService.affecterReservationAClient(
                reservation.getIdReservation(), "Dupont", "Jean");

        assertNotNull(result, "Le résultat ne doit pas être null");
        assertNotNull(result.clientId(), "Le client doit être affecté");
        assertEquals("Dupont", result.clientNom(), "Le nom du client doit correspondre");
        assertEquals("Jean", result.clientPrenom(), "Le prénom du client doit correspondre");

        log.info("✓ Test réussi : Réservation #{} affectée au client {} {}",
                result.idReservation(), result.clientNom(), result.clientPrenom());
    }

    @Test
    @Order(2)
    @Transactional
    @DisplayName("Test 2: Affecter un équipement à un véhicule")
    public void testAffecterVehiculeAEquipement() {
        log.info("=== Test 2: Affecter un équipement à un véhicule ===");

        // Affecter l'équipement au véhicule
        VehiculeDTO result = affectationService.affecterVehiculeAEquipement(
                vehicule1.getIdVehicule(), equipement1.getIdEquipement());

        assertNotNull(result, "Le résultat ne doit pas être null");
        assertEquals(vehicule1.getIdVehicule(), result.idVehicule(), "L'ID du véhicule doit correspondre");
        assertTrue(result.equipements().stream()
                        .anyMatch(e -> e.idEquipement().equals(equipement1.getIdEquipement())),
                "L'équipement doit être présent dans la liste");

        log.info("✓ Test réussi : Équipement '{}' affecté au véhicule {} {}",
                equipement1.getLibelle(), result.marque(), result.modele());
    }

    @Test
    @Order(3)
    @Transactional
    @DisplayName("Test 3: Affecter une maintenance à un véhicule")
    public void testAffecterMaintenanceAvehicule() {
        log.info("=== Test 3: Affecter une maintenance à un véhicule ===");

        // Affecter une maintenance
        VehiculeDTO result = affectationService.affecterMaintenanceAvehicule(
                "Révision complète", vehicule1.getImmatriculation());

        assertNotNull(result, "Le résultat ne doit pas être null");
        assertEquals(StatutVehicule.MAINTENANCE, result.statut(),
                "Le statut du véhicule doit être MAINTENANCE");
        assertEquals(vehicule1.getImmatriculation(), result.immatriculation(),
                "L'immatriculation doit correspondre");

        log.info("✓ Test réussi : Maintenance affectée au véhicule {} (Statut: {})",
                result.immatriculation(), result.statut());
    }

    @Test
    @Order(4)
    @Transactional
    @DisplayName("Test 4: Affecter un contrat à une réservation")
    public void testAffecterContratAReservation() {
        log.info("=== Test 4: Affecter un contrat à une réservation ===");

        // Créer une réservation sans contrat
        LocalDate dateDebut = LocalDate.now().plusDays(5);
        LocalDate dateFin = LocalDate.now().plusDays(8);
        Reservation reservation = Reservation.builder()
                .dateDebut(dateDebut)
                .dateFin(dateFin)
                .statut(StatutReservation.CONFIRMEE)
                .client(client1)
                .vehicule(vehicule1)
                .build();
        reservation = reservationRepository.save(reservation);
        log.info("Réservation créée sans contrat : ID #{}", reservation.getIdReservation());

        // Affecter un contrat
        LocalDate dateSignature = LocalDate.now();
        ContratDTO result = affectationService.affecterContratAReservation(
                dateSignature, dateDebut, dateFin);

        assertNotNull(result, "Le résultat ne doit pas être null");
        assertNotNull(result.idContrat(), "L'ID du contrat doit être défini");
        assertEquals(dateSignature, result.dateSignature(), "La date de signature doit correspondre");
        assertTrue(result.montantTotal().compareTo(BigDecimal.ZERO) > 0,
                "Le montant total doit être positif");

        log.info("✓ Test réussi : Contrat #{} créé et affecté (Montant: {} €)",
                result.idContrat(), result.montantTotal());
    }

    @Test
    @Order(5)
    @Transactional
    @DisplayName("Test 5: Créer une réservation et son contrat associé")
    public void testCreerReservationEtContratAssocie() {
        log.info("=== Test 5: Créer une réservation et son contrat associé ===");

        // Créer un autre véhicule pour ce test
        Vehicule vehicule2 = Vehicule.builder()
                .immatriculation("DEF-456-ZZ")
                .marque("Peugeot")
                .modele("208")
                .categorie(CategorieVehicule.CITADINE)
                .tarifJournalier(new BigDecimal("50.00"))
                .statut(StatutVehicule.DISPONIBLE)
                .agence(agence1)
                .build();
        vehicule2 = vehiculeRepository.save(vehicule2);

        // Préparer le DTO de requête
        LocalDate dateDebut = LocalDate.now().plusDays(10);
        LocalDate dateFin = LocalDate.now().plusDays(14);
        LocalDate dateSignature = LocalDate.now();

        ReservationWithContratRequestDTO.ContratPart contratPart =
                new ReservationWithContratRequestDTO.ContratPart(
                        dateSignature,
                        new BigDecimal("200.00"),
                        true
                );

        ReservationWithContratRequestDTO requestDTO = new ReservationWithContratRequestDTO(
                dateDebut,
                dateFin,
                client1.getIdClient(),
                vehicule2.getIdVehicule(),
                contratPart
        );

        // Créer la réservation avec son contrat
        ReservationResponseDTO result = affectationService.creerReservationEtContratAssocie(requestDTO);

        assertNotNull(result, "Le résultat ne doit pas être null");
        assertNotNull(result.idReservation(), "L'ID de la réservation doit être défini");
        assertNotNull(result.contrat(), "Le contrat doit être présent");
        assertNotNull(result.contrat().idContrat(), "L'ID du contrat doit être défini");
        assertEquals(dateDebut, result.dateDebut(), "La date de début doit correspondre");
        assertEquals(dateFin, result.dateFin(), "La date de fin doit correspondre");
        assertEquals(client1.getIdClient(), result.clientId(),
                "Le client doit correspondre");
        assertEquals(vehicule2.getIdVehicule(), result.vehiculeId(),
                "Le véhicule doit correspondre");

        log.info("✓ Test réussi : Réservation #{} et Contrat #{} créés ensemble",
                result.idReservation(), result.contrat().idContrat());
        log.info("   Client: {} {}, Véhicule: {}, Montant: {} €",
                result.clientNom(), result.clientPrenom(),
                result.vehiculeImmatriculation(),
                result.contrat().montantTotal());
    }

    @AfterEach
    public void tearDown() {
        log.info("=== Nettoyage après le test ===");
    }
}
