package esprit.tn.autoloc.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Corps de la requête de création d'une réservation avec son contrat associé. */
public record ReservationWithContratRequestDTO(
        @NotNull(message = "La date de début est obligatoire")
        LocalDate dateDebut,

        @NotNull(message = "La date de fin est obligatoire")
        LocalDate dateFin,

        @NotNull(message = "L'identifiant du client est obligatoire")
        @Positive(message = "L'identifiant du client doit être positif")
        Long clientId,

        @NotNull(message = "L'identifiant du véhicule est obligatoire")
        @Positive(message = "L'identifiant du véhicule doit être positif")
        Long vehiculeId,

        @NotNull(message = "Le contrat est obligatoire")
        @Valid
        ContratPart contrat
) {
    /** Données du contrat ; si montantTotal est absent, il est calculé (tarif journalier x nombre de jours). */
    public record ContratPart(
            @NotNull(message = "La date de signature est obligatoire")
            LocalDate dateSignature,

            @PositiveOrZero(message = "Le montant total ne peut pas être négatif")
            BigDecimal montantTotal,

            boolean valide
    ) {}
}
