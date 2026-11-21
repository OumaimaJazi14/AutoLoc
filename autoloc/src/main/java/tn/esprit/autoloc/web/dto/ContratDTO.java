package tn.esprit.autoloc.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContratDTO(
        Long idContrat,
        Long reservationId,
        LocalDate dateSignature,
        BigDecimal montantTotal,
        boolean valide) {
}
