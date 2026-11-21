package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Création d'une réservation et de son contrat en une seule opération. */
public record ReservationWithContratRequestDTO(
        @NotNull(message = "Le véhicule est obligatoire")
        Long vehiculeId,
        @NotNull(message = "Le client est obligatoire")
        Long clientId,
        @NotNull(message = "La date de début est obligatoire")
        LocalDate dateDebut,
        @NotNull(message = "La date de fin est obligatoire")
        LocalDate dateFin,
        @NotNull(message = "La date de signature du contrat est obligatoire")
        LocalDate dateSignature,
        @DecimalMin(value = "0.0", message = "Le montant total ne doit pas être négatif")
        @Digits(integer = 8, fraction = 2, message = "Le montant total : 8 chiffres et 2 décimales au maximum")
        BigDecimal montantTotal) {
}
