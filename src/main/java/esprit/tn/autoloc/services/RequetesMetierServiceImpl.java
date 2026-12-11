package esprit.tn.autoloc.services;

import esprit.tn.autoloc.Entities.Agence;
import esprit.tn.autoloc.Entities.CategorieVehicule;
import esprit.tn.autoloc.Entities.Contrat;
import esprit.tn.autoloc.Entities.Reservation;
import esprit.tn.autoloc.Entities.Vehicule;
import esprit.tn.autoloc.dto.ChiffreAffairesAgenceDTO;
import esprit.tn.autoloc.dto.TopClientDTO;
import esprit.tn.autoloc.repository.IAgenceRepository;
import esprit.tn.autoloc.repository.IContratRepository;
import esprit.tn.autoloc.repository.IReservationRepository;
import esprit.tn.autoloc.repository.IVehiculeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RequetesMetierServiceImpl implements IRequetesMetierService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final IAgenceRepository agenceRepository;
    private final IVehiculeRepository vehiculeRepository;

    @Override
    public List<Contrat> getContratsParClient(String nom, String prenom) {
        return contratRepository.findByReservation_Client_NomAndReservation_Client_Prenom(nom, prenom);
    }

    @Override
    public List<Reservation> getReservationsClientVehiculeParPeriode(
            String nom, String prenom, Long idVehicule, LocalDate dateDebut, LocalDate dateFin) {
        return reservationRepository
                .findByClient_NomAndClient_PrenomAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        nom, prenom, idVehicule, dateDebut, dateFin);
    }

    @Override
    public List<String> getAgencesAvecContratSuperieurA(BigDecimal montantMinimum) {
        List<Agence> agences = agenceRepository
                .findByVehicules_Reservations_Contrat_MontantTotalGreaterThan(montantMinimum);
        
        // Éliminer les doublons et retourner uniquement les noms des agences
        return agences.stream()
                .map(a -> a.getNom() + " - " + a.getVille())
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public List<Vehicule> getVehiculesDisponibles(
            String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin) {
        return vehiculeRepository.findVehiculesDisponibles(ville, categorie, dateDebut, dateFin);
    }

    @Override
    public List<ChiffreAffairesAgenceDTO> getChiffreAffairesParAgence() {
        List<Object[]> results = agenceRepository.findChiffreAffairesParAgence();
        
        return results.stream()
                .map(row -> new ChiffreAffairesAgenceDTO(
                        (String) row[0],  // nom agence
                        (String) row[1],  // ville
                        (BigDecimal) row[2]  // chiffre d'affaires
                ))
                .collect(Collectors.toList());
    }

    @Override
    public List<Contrat> getContratsArrivantEcheance(int heures) {
        LocalDateTime dateEcheance = LocalDateTime.now().plusHours(heures);
        return contratRepository.findContratsArrivantEcheance(dateEcheance);
    }

    @Override
    public List<TopClientDTO> getTop5ClientsParNombreReservations() {
        List<Object[]> results = reservationRepository.findTop5ClientsByNombreReservations();
        
        return results.stream()
                .limit(5)
                .map(row -> new TopClientDTO(
                        (String) row[0],  // nom
                        (String) row[1],  // prenom
                        (String) row[2],  // email
                        ((Number) row[3]).longValue()  // nombre de réservations
                ))
                .collect(Collectors.toList());
    }
}
