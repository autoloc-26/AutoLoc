package esprit.tn.autoloc.services;

import esprit.tn.autoloc.Entities.Contrat;
import esprit.tn.autoloc.Entities.Reservation;
import esprit.tn.autoloc.repository.IContratRepository;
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
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    /**
     * Tâche planifiée qui s'exécute tous les jours de la semaine à 7h du matin
     * pour identifier les contrats arrivant à échéance sous 48 heures
     */
    @Scheduled(cron = "0 0 7 * * MON-FRI")
    @Transactional(readOnly = true)
    public void identifierContratsArrivantAEcheance() {
        log.info("=== Début de la vérification des contrats arrivant à échéance ===");
        
        LocalDate aujourdhui = LocalDate.now();
        LocalDate dans48Heures = aujourdhui.plusDays(2);
        
        // Récupérer tous les contrats valides
        List<Contrat> tousLesContrats = contratRepository.findAll();
        
        int compteurContratsEcheance = 0;
        
        for (Contrat contrat : tousLesContrats) {
            if (contrat.isValide() && contrat.getReservation() != null) {
                Reservation reservation = contrat.getReservation();
                LocalDate dateFin = reservation.getDateFin();
                
                // Vérifier si la date de fin est dans les 48 prochaines heures
                if (dateFin != null && 
                    (dateFin.isEqual(aujourdhui) || 
                     dateFin.isEqual(aujourdhui.plusDays(1)) || 
                     dateFin.isEqual(dans48Heures))) {
                    
                    compteurContratsEcheance++;
                    log.warn("⚠️ Contrat #{} arrive à échéance le {} (Réservation #{}, Client: {})",
                            contrat.getIdContrat(),
                            dateFin,
                            reservation.getIdReservation(),
                            reservation.getClient() != null ? 
                                reservation.getClient().getNom() : "Non défini");
                }
            }
        }
        
        if (compteurContratsEcheance > 0) {
            log.info("✓ {} contrat(s) arrivent à échéance dans les 48 prochaines heures", 
                    compteurContratsEcheance);
        } else {
            log.info("✓ Aucun contrat n'arrive à échéance dans les 48 prochaines heures");
        }
        
        log.info("=== Fin de la vérification des contrats ===");
    }
}
