package esprit.tn.autoloc.services;

import esprit.tn.autoloc.Entities.Client;
import esprit.tn.autoloc.Entities.Contrat;
import esprit.tn.autoloc.Entities.Equipement;
import esprit.tn.autoloc.Entities.Maintenance;
import esprit.tn.autoloc.Entities.Reservation;
import esprit.tn.autoloc.Entities.StatutReservation;
import esprit.tn.autoloc.Entities.StatutVehicule;
import esprit.tn.autoloc.Entities.Vehicule;
import esprit.tn.autoloc.dto.ContratDTO;
import esprit.tn.autoloc.dto.ReservationResponseDTO;
import esprit.tn.autoloc.dto.ReservationWithContratRequestDTO;
import esprit.tn.autoloc.dto.VehiculeDTO;
import esprit.tn.autoloc.exception.ResourceNotFoundException;
import esprit.tn.autoloc.mapper.ContratMapper;
import esprit.tn.autoloc.mapper.ReservationMapper;
import esprit.tn.autoloc.mapper.VehiculeMapper;
import esprit.tn.autoloc.repository.IClientRepository;
import esprit.tn.autoloc.repository.IContratRepository;
import esprit.tn.autoloc.repository.IEquipementRepository;
import esprit.tn.autoloc.repository.IMaintenanceRepository;
import esprit.tn.autoloc.repository.IReservationRepository;
import esprit.tn.autoloc.repository.IVehiculeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AffectationServiceImpl implements IAffectationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;
    private final IContratRepository contratRepository;

    private final ReservationMapper reservationMapper;
    private final VehiculeMapper vehiculeMapper;
    private final ContratMapper contratMapper;

    /** 1. Affecte une réservation existante au client identifié par son nom et son prénom. */
    @Override
    @Transactional
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation introuvable avec l'identifiant " + idReservation));

        List<Client> clients = clientRepository.findByNomIgnoreCaseAndPrenomIgnoreCase(nom, prenom);
        if (clients.isEmpty()) {
            throw new ResourceNotFoundException("Client introuvable : " + nom + " " + prenom);
        }
        if (clients.size() > 1) {
            throw new IllegalArgumentException("Plusieurs clients correspondent à " + nom + " " + prenom
                    + " : affectation ambiguë");
        }

        reservation.setClient(clients.get(0));
        return reservationMapper.toResponseDTO(reservationRepository.save(reservation));
    }

    /** 2. Ajoute un équipement à un véhicule (côté propriétaire de l'association ManyToMany). */
    @Override
    @Transactional
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicule introuvable avec l'identifiant " + idVehicule));
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Equipement introuvable avec l'identifiant " + idEquipement));

        vehicule.getEquipements().add(equipement);
        equipement.getVehicules().add(vehicule);
        return vehiculeMapper.toDTO(vehiculeRepository.save(vehicule));
    }

    /** 3. Crée une maintenance (début aujourd'hui) pour le véhicule d'immatriculation donnée. */
    @Override
    @Transactional
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicule introuvable avec l'immatriculation " + immatriculation));

        Maintenance maintenance = new Maintenance();
        maintenance.setDescription(description);
        maintenance.setDateDebut(LocalDate.now());
        maintenance.setVehicule(vehicule);
        maintenanceRepository.save(maintenance);

        vehicule.getMaintenances().add(maintenance);
        vehicule.setStatut(StatutVehicule.MAINTENANCE);
        return vehiculeMapper.toDTO(vehiculeRepository.save(vehicule));
    }

    /**
     * 4. Crée un contrat signé à dateSignature pour la réservation (sans contrat) dont les dates
     * correspondent à dateDebut / dateFin. Le montant est calculé à partir du tarif du véhicule.
     */
    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        verifierPeriode(dateDebut, dateFin);

        List<Reservation> candidates = reservationRepository.findByDateDebutAndDateFin(dateDebut, dateFin)
                .stream().filter(r -> r.getContrat() == null).toList();
        if (candidates.isEmpty()) {
            throw new ResourceNotFoundException("Aucune réservation sans contrat trouvée du "
                    + dateDebut + " au " + dateFin);
        }
        if (candidates.size() > 1) {
            throw new IllegalArgumentException("Plusieurs réservations sans contrat correspondent à la période du "
                    + dateDebut + " au " + dateFin + " : affectation ambiguë");
        }

        Reservation reservation = candidates.get(0);
        Contrat contrat = construireContrat(dateSignature,
                calculerMontant(reservation.getVehicule(), dateDebut, dateFin), false, reservation);
        reservation.setContrat(contrat);
        return contratMapper.toDTO(contratRepository.save(contrat));
    }

    /** 5. Crée une réservation et son contrat en une seule transaction (cascade Reservation -> Contrat). */
    @Override
    @Transactional
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        verifierPeriode(requestDTO.dateDebut(), requestDTO.dateFin());

        Client client = clientRepository.findById(requestDTO.clientId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Client introuvable avec l'identifiant " + requestDTO.clientId()));
        Vehicule vehicule = vehiculeRepository.findById(requestDTO.vehiculeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicule introuvable avec l'identifiant " + requestDTO.vehiculeId()));
        if (vehicule.getStatut() == StatutVehicule.MAINTENANCE) {
            throw new IllegalArgumentException("Le véhicule " + vehicule.getImmatriculation()
                    + " est en maintenance et ne peut pas être réservé");
        }

        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.dateDebut());
        reservation.setDateFin(requestDTO.dateFin());
        reservation.setStatut(StatutReservation.EN_ATTENTE);
        reservation.setClient(client);
        reservation.setVehicule(vehicule);

        ReservationWithContratRequestDTO.ContratPart part = requestDTO.contrat();
        BigDecimal montant = part.montantTotal() != null
                ? part.montantTotal()
                : calculerMontant(vehicule, requestDTO.dateDebut(), requestDTO.dateFin());
        reservation.setContrat(construireContrat(part.dateSignature(), montant, part.valide(), reservation));

        return reservationMapper.toResponseDTO(reservationRepository.save(reservation));
    }

    // ---------- méthodes utilitaires privées ----------

    private Contrat construireContrat(LocalDate dateSignature, BigDecimal montant, boolean valide,
                                      Reservation reservation) {
        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(montant);
        contrat.setValide(valide);
        contrat.setReservation(reservation);
        return contrat;
    }

    private void verifierPeriode(LocalDate dateDebut, LocalDate dateFin) {
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin ne peut pas précéder la date de début");
        }
    }

    /** Tarif journalier x nombre de jours (minimum 1) ; 0 si le véhicule ou son tarif est inconnu. */
    private BigDecimal calculerMontant(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin) {
        if (vehicule == null || vehicule.getTarifJournalier() == null) {
            return BigDecimal.ZERO;
        }
        long jours = Math.max(1, ChronoUnit.DAYS.between(dateDebut, dateFin));
        return vehicule.getTarifJournalier().multiply(BigDecimal.valueOf(jours));
    }
}
