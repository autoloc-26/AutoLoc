package esprit.tn.autoloc.services;

import esprit.tn.autoloc.Entities.CategorieVehicule;
import esprit.tn.autoloc.Entities.Contrat;
import esprit.tn.autoloc.Entities.Reservation;
import esprit.tn.autoloc.Entities.Vehicule;
import esprit.tn.autoloc.dto.ChiffreAffairesAgenceDTO;
import esprit.tn.autoloc.dto.TopClientDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IRequetesMetierService {
    
    // ===== REQUÊTES KEYWORD =====
    
    /**
     * Récupérer la liste des contrats d'un client ayant comme paramètres son nom et son prénom
     */
    List<Contrat> getContratsParClient(String nom, String prenom);
    
    /**
     * Liste des réservations d'un client donné pour un véhicule donné 
     * dont la date fin réservation entre deux dates, ordonné par date fin réservation décroissant
     */
    List<Reservation> getReservationsClientVehiculeParPeriode(
            String nom, String prenom, Long idVehicule, LocalDate dateDebut, LocalDate dateFin);
    
    /**
     * La liste des agences qui ont un contrat dont le montant total est supérieur à un montant envoyé en paramètre
     */
    List<String> getAgencesAvecContratSuperieurA(BigDecimal montantMinimum);
    
    // ===== REQUÊTES JPQL =====
    
    /**
     * Les véhicules disponibles pour une ville, une catégorie et une période données,
     * en excluant ceux ayant une réservation chevauchante
     */
    List<Vehicule> getVehiculesDisponibles(
            String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin);
    
    /**
     * Le chiffre d'affaires (somme des montants de contrats) par agence
     */
    List<ChiffreAffairesAgenceDTO> getChiffreAffairesParAgence();
    
    /**
     * Les contrats arrivant à échéance sous N heures
     */
    List<Contrat> getContratsArrivantEcheance(int heures);
    
    /**
     * Le top 5 des clients par nombre de réservations
     */
    List<TopClientDTO> getTop5ClientsParNombreReservations();
}
