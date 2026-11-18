package tn.esprit.autoloc.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import tn.esprit.autoloc.domain.ModePaiement;

public record PaiementResponse(
        Long idPaiement,
        Long contratId,
        BigDecimal montant,
        LocalDate datePaiement,
        ModePaiement modePaiement) {
}
