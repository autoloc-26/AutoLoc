package esprit.tn.autoloc.repository;

import esprit.tn.autoloc.Entities.Vehicule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculation(String immatriculation);
}
