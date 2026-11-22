package esprit.tn.autoloc.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Représentation d'un contrat renvoyée par les services d'affectation. */
public record ContratDTO(Long idContrat, LocalDate dateSignature, BigDecimal montantTotal,
                         boolean valide, Long reservationId) {}
