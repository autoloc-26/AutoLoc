package esprit.tn.autoloc.repository;

import esprit.tn.autoloc.Entities.Contrat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    // ===== REQUÊTES KEYWORD =====
    
    /**
     * Récupérer la liste des contrats d'un client ayant comme paramètres son nom et son prénom
     */
    List<Contrat> findByReservation_Client_NomAndReservation_Client_Prenom(String nom, String prenom);

    // ===== REQUÊTES JPQL =====
    
    /**
     * Les contrats arrivant à échéance sous N heures
     * Un contrat arrive à échéance si la date de fin de sa réservation est dans moins de N heures
     */
    @Query("SELECT c FROM Contrat c " +
           "WHERE c.reservation.dateFin BETWEEN CURRENT_DATE AND :dateEcheance " +
           "ORDER BY c.reservation.dateFin ASC")
    List<Contrat> findContratsArrivantEcheance(@Param("dateEcheance") LocalDateTime dateEcheance);
}
