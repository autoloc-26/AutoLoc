package esprit.tn.autoloc.dto;

import esprit.tn.autoloc.Entities.StatutReservation;

import java.time.LocalDate;

/** Représentation d'une réservation (client, véhicule et contrat éventuel). */
public record ReservationResponseDTO(Long idReservation, LocalDate dateDebut, LocalDate dateFin,
                                     StatutReservation statut,
                                     Long clientId, String clientNom, String clientPrenom,
                                     Long vehiculeId, String vehiculeImmatriculation,
                                     ContratDTO contrat) {}
