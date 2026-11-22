package esprit.tn.autoloc.web.controller;

import esprit.tn.autoloc.dto.ContratDTO;
import esprit.tn.autoloc.dto.ReservationResponseDTO;
import esprit.tn.autoloc.dto.ReservationWithContratRequestDTO;
import esprit.tn.autoloc.dto.VehiculeDTO;
import esprit.tn.autoloc.services.IAffectationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/** Expose uniquement les services d'affectation : aucune logique métier ici. */
@RestController
@RequestMapping("/affectations")
@RequiredArgsConstructor
@Validated
@Tag(name = "Affectations", description = "Affectations entre réservations, clients, véhicules, équipements, maintenances et contrats")
public class AffectationController {

    private final IAffectationService affectationService;

    @Operation(summary = "Affecter une réservation à un client (nom, prénom)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation affectée"),
            @ApiResponse(responseCode = "404", description = "Réservation ou client introuvable"),
            @ApiResponse(responseCode = "400", description = "Paramètres invalides ou client ambigu")
    })
    @PutMapping("/reservations/{idReservation}/client")
    public ReservationResponseDTO affecterReservationAClient(
            @PathVariable @Positive(message = "L'identifiant de la réservation doit être positif") Long idReservation,
            @RequestParam @NotBlank(message = "Le nom est obligatoire") String nom,
            @RequestParam @NotBlank(message = "Le prénom est obligatoire") String prenom) {
        return affectationService.affecterReservationAClient(idReservation, nom, prenom);
    }

    @Operation(summary = "Affecter un équipement à un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Équipement affecté"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")
    })
    @PutMapping("/vehicules/{idVehicule}/equipements/{idEquipement}")
    public VehiculeDTO affecterVehiculeAEquipement(
            @PathVariable @Positive(message = "L'identifiant du véhicule doit être positif") Long idVehicule,
            @PathVariable @Positive(message = "L'identifiant de l'équipement doit être positif") Long idEquipement) {
        return affectationService.affecterVehiculeAEquipement(idVehicule, idEquipement);
    }

    @Operation(summary = "Affecter une maintenance à un véhicule (par immatriculation)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Maintenance créée et affectée"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    @PostMapping("/vehicules/maintenances")
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO affecterMaintenanceAvehicule(
            @RequestParam @NotBlank(message = "La description est obligatoire") String description,
            @RequestParam @NotBlank(message = "L'immatriculation est obligatoire") String immatriculation) {
        return affectationService.affecterMaintenanceAvehicule(description, immatriculation);
    }

    @Operation(summary = "Affecter un contrat à la réservation correspondant à la période donnée")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Contrat créé et affecté"),
            @ApiResponse(responseCode = "404", description = "Aucune réservation sans contrat sur cette période"),
            @ApiResponse(responseCode = "400", description = "Période invalide ou réservation ambiguë")
    })
    @PostMapping("/contrats")
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO affecterContratAReservation(
            @RequestParam @NotNull(message = "La date de signature est obligatoire")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam @NotNull(message = "La date de début est obligatoire")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @NotNull(message = "La date de fin est obligatoire")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return affectationService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    @Operation(summary = "Créer une réservation et son contrat associé")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Réservation et contrat créés"),
            @ApiResponse(responseCode = "404", description = "Client ou véhicule introuvable"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    @PostMapping("/reservations-contrats")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO creerReservationEtContratAssocie(
            @Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return affectationService.creerReservationEtContratAssocie(requestDTO);
    }
}
