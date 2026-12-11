package esprit.tn.autoloc.repository;

import esprit.tn.autoloc.Entities.CategorieVehicule;
import esprit.tn.autoloc.Entities.Vehicule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculation(String immatriculation);
    
    // ===== REQUÊTES JPQL =====
    
    /**
     * Les véhicules disponibles pour une ville, une catégorie et une période données,
     * en excluant ceux ayant une réservation chevauchante
     */
    @Query("SELECT v FROM Vehicule v " +
           "WHERE v.agence.ville = :ville " +
           "AND v.categorie = :categorie " +
           "AND v.statut = 'DISPONIBLE' " +
           "AND v.idVehicule NOT IN (" +
           "    SELECT r.vehicule.idVehicule FROM Reservation r " +
           "    WHERE (r.dateDebut <= :dateFin AND r.dateFin >= :dateDebut)" +
           "    AND r.statut IN ('CONFIRMEE', 'EN_COURS')" +
           ")")
    List<Vehicule> findVehiculesDisponibles(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin
    );
}
