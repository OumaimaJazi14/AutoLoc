package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ContratRequest(
        @NotNull(message = "La réservation est obligatoire")
        Long reservationId,
        @NotNull(message = "La date de signature est obligatoire")
        LocalDate dateSignature,
        @NotNull(message = "Le montant total est obligatoire")
        @DecimalMin(value = "0.0", message = "Le montant total ne doit pas être négatif")
        @Digits(integer = 8, fraction = 2, message = "Le montant total : 8 chiffres et 2 décimales au maximum")
        BigDecimal montantTotal,
        boolean valide) {
}
