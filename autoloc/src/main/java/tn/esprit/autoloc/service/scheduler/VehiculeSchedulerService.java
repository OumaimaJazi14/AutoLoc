package tn.esprit.autoloc.service.scheduler;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

/**
 * Chaque jour à 1h : clôture les locations terminées (réservation -> TERMINEE)
 * et remet les véhicules concernés à DISPONIBLE.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    /** Tous les jours à 01:00 (heure de Tunis). */
    @Scheduled(cron = "0 0 1 * * *", zone = "Africa/Tunis")
    @Transactional
    public void cloturerLocationsTerminees() {
        LocalDate aujourdHui = LocalDate.now();
        List<Reservation> terminees = reservationRepository
                .findByStatutAndDateFinBefore(StatutReservation.CONFIRMEE, aujourdHui);

        int vehiculesLiberes = 0;
        for (Reservation reservation : terminees) {
            reservation.setStatut(StatutReservation.TERMINEE);
            reservationRepository.save(reservation);

            Vehicule vehicule = reservation.getVehicule();
            // On ne touche ni à un véhicule en maintenance, ni à un véhicule déjà reloué
            if (vehicule.getStatut() == StatutVehicule.LOUE
                    && !reservationRepository.existsLocationEnCours(vehicule.getIdVehicule(), aujourdHui)) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
                vehiculeRepository.save(vehicule);
                vehiculesLiberes++;
            }
        }
        log.info("Clôture des locations : {} réservation(s) -> TERMINEE, {} véhicule(s) -> DISPONIBLE",
                terminees.size(), vehiculesLiberes);
    }
}
