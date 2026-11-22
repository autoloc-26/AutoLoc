package esprit.tn.autoloc.dto;

import esprit.tn.autoloc.Entities.CategorieVehicule;
import esprit.tn.autoloc.Entities.StatutVehicule;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Représentation d'un véhicule avec ses équipements et ses maintenances. */
public record VehiculeDTO(Long idVehicule, String immatriculation, String marque, String modele,
                          CategorieVehicule categorie, BigDecimal tarifJournalier, StatutVehicule statut,
                          Long agenceId, List<EquipementDTO> equipements, List<MaintenanceDTO> maintenances) {

    public record EquipementDTO(Long idEquipement, String libelle) {}

    public record MaintenanceDTO(Long idMaintenance, LocalDate dateDebut, LocalDate dateFin, String description) {}
}
