package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ReservationRequest;
import tn.esprit.autoloc.web.dto.ReservationResponse;

@Component
public class ReservationMapper {

    public Reservation toEntity(ReservationRequest request) {
        Reservation e = new Reservation();
        updateEntity(request, e);
        return e;
    }

    public void updateEntity(ReservationRequest request, Reservation e) {
        e.setDateDebut(request.dateDebut());
        e.setDateFin(request.dateFin());
        e.setStatut(request.statut());
    }

    public ReservationResponse toResponse(Reservation e) {
        return new ReservationResponse(
                e.getIdReservation(),
                e.getVehicule().getIdVehicule(),
                e.getVehicule().getImmatriculation(),
                e.getClient().getIdClient(),
                e.getClient().getNom() + " " + e.getClient().getPrenom(),
                e.getDateDebut(),
                e.getDateFin(),
                e.getStatut());
    }
}
