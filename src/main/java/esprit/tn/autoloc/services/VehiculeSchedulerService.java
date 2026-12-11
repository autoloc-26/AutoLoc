package esprit.tn.autoloc.services;

import esprit.tn.autoloc.Entities.Reservation;
import esprit.tn.autoloc.Entities.StatutReservation;
import esprit.tn.autoloc.Entities.StatutVehicule;
import esprit.tn.autoloc.Entities.Vehicule;
import esprit.tn.autoloc.repository.IReservationRepository;
import esprit.tn.autoloc.repository.IVehiculeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    /**
     * Tâche planifiée qui s'exécute chaque jour à 1h du matin
     * pour remettre le statut des véhicules à DISPONIBLE à la fin d'une location
     * et fermer le statut de réservation à TERMINEE
     */
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void mettreAJourVehiculesEtReservations() {
        log.info("=== Début de la mise à jour des véhicules et réservations ===");
        
        LocalDate aujourdhui = LocalDate.now();
        
        // Récupérer toutes les réservations confirmées
        List<Reservation> reservations = reservationRepository.findAll();
        
        int compteurReservationsTerminees = 0;
        int compteurVehiculesLiberes = 0;
        
        for (Reservation reservation : reservations) {
            // Vérifier si la réservation est confirmée et si la date de fin est atteinte ou dépassée
            if (reservation.getStatut() == StatutReservation.CONFIRMEE && 
                reservation.getDateFin() != null &&
                (reservation.getDateFin().isBefore(aujourdhui) || 
                 reservation.getDateFin().isEqual(aujourdhui))) {
                
                // Mettre à jour le statut de la réservation à TERMINEE
                reservation.setStatut(StatutReservation.TERMINEE);
                reservationRepository.save(reservation);
                compteurReservationsTerminees++;
                
                log.info("✓ Réservation #{} terminée (Date fin: {})", 
                        reservation.getIdReservation(), 
                        reservation.getDateFin());
                
                // Mettre à jour le statut du véhicule à DISPONIBLE
                Vehicule vehicule = reservation.getVehicule();
                if (vehicule != null && vehicule.getStatut() == StatutVehicule.LOUE) {
                    vehicule.setStatut(StatutVehicule.DISPONIBLE);
                    vehiculeRepository.save(vehicule);
                    compteurVehiculesLiberes++;
                    
                    log.info("✓ Véhicule #{} ({} {}) maintenant DISPONIBLE", 
                            vehicule.getIdVehicule(),
                            vehicule.getMarque(),
                            vehicule.getModele());
                }
            }
        }
        
        if (compteurReservationsTerminees > 0) {
            log.info("=== Résumé de la mise à jour ===");
            log.info("✓ {} réservation(s) terminée(s)", compteurReservationsTerminees);
            log.info("✓ {} véhicule(s) remis à DISPONIBLE", compteurVehiculesLiberes);
        } else {
            log.info("✓ Aucune réservation à terminer aujourd'hui");
        }
        
        log.info("=== Fin de la mise à jour des véhicules et réservations ===");
    }
}
