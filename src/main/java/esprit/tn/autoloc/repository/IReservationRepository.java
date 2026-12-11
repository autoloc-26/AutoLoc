package esprit.tn.autoloc.repository;

import esprit.tn.autoloc.Entities.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.time.LocalDate;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);
    
    // ===== REQUÊTES KEYWORD =====
    
    /**
     * Liste des réservations d'un client donné pour un véhicule donné 
     * dont la date fin réservation entre deux dates, ordonné par date fin réservation décroissant
     */
    List<Reservation> findByClient_NomAndClient_PrenomAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            String nom, String prenom, Long idVehicule, LocalDate dateDebut, LocalDate dateFin);
    
    // ===== REQUÊTES JPQL =====
    
    /**
     * Le top 5 des clients par nombre de réservations
     */
    @Query("SELECT r.client.nom, r.client.prenom, r.client.email, COUNT(r) as nbReservations " +
           "FROM Reservation r " +
           "GROUP BY r.client.idClient, r.client.nom, r.client.prenom, r.client.email " +
           "ORDER BY COUNT(r) DESC")
    List<Object[]> findTop5ClientsByNombreReservations();
}
