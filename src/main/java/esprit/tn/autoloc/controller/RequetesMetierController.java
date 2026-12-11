package esprit.tn.autoloc.controller;

import esprit.tn.autoloc.Entities.CategorieVehicule;
import esprit.tn.autoloc.Entities.Contrat;
import esprit.tn.autoloc.Entities.Reservation;
import esprit.tn.autoloc.Entities.Vehicule;
import esprit.tn.autoloc.dto.ChiffreAffairesAgenceDTO;
import esprit.tn.autoloc.dto.TopClientDTO;
import esprit.tn.autoloc.services.IRequetesMetierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/requetes-metier")
@RequiredArgsConstructor
@Tag(name = "Requêtes Métier", description = "API pour les requêtes métier spécifiques (Keyword & JPQL)")
public class RequetesMetierController {

    private final IRequetesMetierService requetesMetierService;

    // ===== REQUÊTES KEYWORD =====

    @GetMapping("/contrats/client")
    @Operation(
        summary = "Contrats d'un client",
        description = "Récupérer la liste des contrats d'un client par nom et prénom (Requête Keyword)"
    )
    public ResponseEntity<List<Contrat>> getContratsParClient(
            @Parameter(description = "Nom du client") @RequestParam String nom,
            @Parameter(description = "Prénom du client") @RequestParam String prenom) {
        
        List<Contrat> contrats = requetesMetierService.getContratsParClient(nom, prenom);
        return ResponseEntity.ok(contrats);
    }

    @GetMapping("/reservations/client-vehicule")
    @Operation(
        summary = "Réservations d'un client pour un véhicule",
        description = "Liste des réservations d'un client pour un véhicule donné avec date fin entre deux dates, " +
                     "ordonné par date fin décroissant (Requête Keyword)"
    )
    public ResponseEntity<List<Reservation>> getReservationsClientVehiculeParPeriode(
            @Parameter(description = "Nom du client") @RequestParam String nom,
            @Parameter(description = "Prénom du client") @RequestParam String prenom,
            @Parameter(description = "ID du véhicule") @RequestParam Long idVehicule,
            @Parameter(description = "Date début de la période (format: yyyy-MM-dd)") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date fin de la période (format: yyyy-MM-dd)") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        
        List<Reservation> reservations = requetesMetierService
                .getReservationsClientVehiculeParPeriode(nom, prenom, idVehicule, dateDebut, dateFin);
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/agences/contrat-superieur")
    @Operation(
        summary = "Agences avec contrat supérieur à un montant",
        description = "Liste des agences ayant un contrat dont le montant total dépasse le montant spécifié (Requête Keyword)"
    )
    public ResponseEntity<List<String>> getAgencesAvecContratSuperieurA(
            @Parameter(description = "Montant minimum du contrat") @RequestParam BigDecimal montant) {
        
        List<String> agences = requetesMetierService.getAgencesAvecContratSuperieurA(montant);
        return ResponseEntity.ok(agences);
    }

    // ===== REQUÊTES JPQL =====

    @GetMapping("/vehicules/disponibles")
    @Operation(
        summary = "Véhicules disponibles",
        description = "Véhicules disponibles pour une ville, catégorie et période données, " +
                     "excluant ceux avec réservation chevauchante (Requête JPQL)"
    )
    public ResponseEntity<List<Vehicule>> getVehiculesDisponibles(
            @Parameter(description = "Ville de l'agence") @RequestParam String ville,
            @Parameter(description = "Catégorie du véhicule") @RequestParam CategorieVehicule categorie,
            @Parameter(description = "Date début de location (format: yyyy-MM-dd)") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date fin de location (format: yyyy-MM-dd)") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        
        List<Vehicule> vehicules = requetesMetierService
                .getVehiculesDisponibles(ville, categorie, dateDebut, dateFin);
        return ResponseEntity.ok(vehicules);
    }

    @GetMapping("/agences/chiffre-affaires")
    @Operation(
        summary = "Chiffre d'affaires par agence",
        description = "Somme des montants de contrats par agence (Requête JPQL)"
    )
    public ResponseEntity<List<ChiffreAffairesAgenceDTO>> getChiffreAffairesParAgence() {
        List<ChiffreAffairesAgenceDTO> chiffreAffaires = requetesMetierService.getChiffreAffairesParAgence();
        return ResponseEntity.ok(chiffreAffaires);
    }

    @GetMapping("/contrats/echeance")
    @Operation(
        summary = "Contrats arrivant à échéance",
        description = "Liste des contrats arrivant à échéance sous N heures (Requête JPQL)"
    )
    public ResponseEntity<List<Contrat>> getContratsArrivantEcheance(
            @Parameter(description = "Nombre d'heures avant échéance") @RequestParam(defaultValue = "48") int heures) {
        
        List<Contrat> contrats = requetesMetierService.getContratsArrivantEcheance(heures);
        return ResponseEntity.ok(contrats);
    }

    @GetMapping("/clients/top5")
    @Operation(
        summary = "Top 5 des clients",
        description = "Top 5 des clients par nombre de réservations (Requête JPQL)"
    )
    public ResponseEntity<List<TopClientDTO>> getTop5ClientsParNombreReservations() {
        List<TopClientDTO> topClients = requetesMetierService.getTop5ClientsParNombreReservations();
        return ResponseEntity.ok(topClients);
    }
}
