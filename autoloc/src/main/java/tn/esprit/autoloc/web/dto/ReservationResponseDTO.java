package tn.esprit.autoloc.web.dto;

import java.time.LocalDate;
import tn.esprit.autoloc.domain.StatutReservation;

public record ReservationResponseDTO(
        Long idReservation,
        Long vehiculeId,
        String vehiculeImmatriculation,
        Long clientId,
        String clientNom,
        LocalDate dateDebut,
        LocalDate dateFin,
        StatutReservation statut,
        ContratDTO contrat) {
}
