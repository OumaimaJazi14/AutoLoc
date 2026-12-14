package tn.esprit.autoloc.web.dto;

import java.math.BigDecimal;

/** Chiffre d'affaires (somme des montants de contrats) d'une agence. */
public record ChiffreAffairesAgenceDTO(
        Long idAgence,
        String nomAgence,
        BigDecimal chiffreAffaires) {
}
