package esprit.tn.autoloc.repository;

import esprit.tn.autoloc.Entities.Agence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    // ===== REQUÊTES KEYWORD =====
    
    /**
     * La liste des agences qui ont un contrat dont le montant total est supérieur à un montant envoyé en paramètre
     */
    List<Agence> findByVehicules_Reservations_Contrat_MontantTotalGreaterThan(BigDecimal montantMinimum);
    
    // ===== REQUÊTES JPQL =====
    
    /**
     * Le chiffre d'affaires (somme des montants de contrats) par agence
     */
    @Query("SELECT a.nom, a.ville, COALESCE(SUM(c.montantTotal), 0) as chiffreAffaires " +
           "FROM Agence a " +
           "LEFT JOIN a.vehicules v " +
           "LEFT JOIN Reservation r ON r.vehicule = v " +
           "LEFT JOIN r.contrat c " +
           "GROUP BY a.idAgence, a.nom, a.ville " +
           "ORDER BY chiffreAffaires DESC")
    List<Object[]> findChiffreAffairesParAgence();
}
