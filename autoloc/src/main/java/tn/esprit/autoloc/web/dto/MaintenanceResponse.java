package tn.esprit.autoloc.web.dto;

import java.time.LocalDate;

public record MaintenanceResponse(
        Long idMaintenance,
        Long vehiculeId,
        String vehiculeImmatriculation,
        LocalDate dateDebut,
        LocalDate dateFin,
        String description) {
}
