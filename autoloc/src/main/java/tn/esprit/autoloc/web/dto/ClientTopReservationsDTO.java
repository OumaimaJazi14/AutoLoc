package tn.esprit.autoloc.web.dto;

/** Client et son nombre de réservations (classement des meilleurs clients). */
public record ClientTopReservationsDTO(
        Long idClient,
        String nom,
        String prenom,
        Long nombreReservations) {
}
