package esprit.tn.autoloc.repository;

import esprit.tn.autoloc.Entities.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IClientRepository extends JpaRepository<Client, Long> {

    List<Client> findByNomIgnoreCaseAndPrenomIgnoreCase(String nom, String prenom);
}
