package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    /** Réservations d'une période exacte qui n'ont pas encore de contrat, de la plus ancienne à la plus récente. */
    @Query("select r from Reservation r where r.dateDebut = :dateDebut and r.dateFin = :dateFin "
            + "and not exists (select c.idContrat from Contrat c where c.reservation = r) "
            + "order by r.idReservation")
    List<Reservation> findSansContratByPeriode(@Param("dateDebut") LocalDate dateDebut,
                                               @Param("dateFin") LocalDate dateFin);

    /** Réservations dans un statut donné dont la date de fin est strictement antérieure à la date fournie. */
    List<Reservation> findByStatutAndDateFinBefore(StatutReservation statut, LocalDate date);

    /** Vrai si le véhicule a encore une réservation confirmée en cours à la date fournie. */
    @Query("select count(r) > 0 from Reservation r where r.vehicule.idVehicule = :idVehicule "
            + "and r.statut = tn.esprit.autoloc.domain.StatutReservation.CONFIRMEE "
            + "and r.dateDebut <= :date and r.dateFin >= :date")
    boolean existsLocationEnCours(@Param("idVehicule") Long idVehicule, @Param("date") LocalDate date);

    /**
     * Requête par mot-clé : réservations d'un client pour un véhicule dont la date de fin est comprise
     * entre deux dates (incluses), de la date de fin la plus récente à la plus ancienne.
     */
    List<Reservation> findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient, Long idVehicule, LocalDate debut, LocalDate fin);
}
