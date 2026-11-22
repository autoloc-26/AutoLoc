package esprit.tn.autoloc.services;

import esprit.tn.autoloc.dto.ContratDTO;
import esprit.tn.autoloc.dto.ReservationResponseDTO;
import esprit.tn.autoloc.dto.ReservationWithContratRequestDTO;
import esprit.tn.autoloc.dto.VehiculeDTO;

import java.time.LocalDate;

/** Services d'affectation entre les entités du domaine AutoLoc. */
public interface IAffectationService {

    ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom);

    VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);

    VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation);

    ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);

    ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);
}
