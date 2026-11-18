package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.web.dto.MaintenanceRequest;
import tn.esprit.autoloc.web.dto.MaintenanceResponse;

@Component
public class MaintenanceMapper {

    public Maintenance toEntity(MaintenanceRequest request) {
        Maintenance e = new Maintenance();
        updateEntity(request, e);
        return e;
    }

    public void updateEntity(MaintenanceRequest request, Maintenance e) {
        e.setDateDebut(request.dateDebut());
        e.setDateFin(request.dateFin());
        e.setDescription(request.description());
    }

    public MaintenanceResponse toResponse(Maintenance e) {
        return new MaintenanceResponse(
                e.getIdMaintenance(),
                e.getVehicule().getIdVehicule(),
                e.getVehicule().getImmatriculation(),
                e.getDateDebut(),
                e.getDateFin(),
                e.getDescription());
    }
}
