package tn.esprit.autoloc.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ReservationRequest;
import tn.esprit.autoloc.web.dto.ReservationResponse;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;

@Component
@RequiredArgsConstructor
public class ReservationMapper {

    private final ContratMapper contratMapper;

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

    public ReservationResponseDTO toResponseDTO(Reservation e) {
        return new ReservationResponseDTO(
                e.getIdReservation(),
                e.getVehicule().getIdVehicule(),
                e.getVehicule().getImmatriculation(),
                e.getClient().getIdClient(),
                e.getClient().getNom() + " " + e.getClient().getPrenom(),
                e.getDateDebut(),
                e.getDateFin(),
                e.getStatut(),
                e.getContrat() == null ? null : contratMapper.toDTO(e.getContrat()));
    }
}
