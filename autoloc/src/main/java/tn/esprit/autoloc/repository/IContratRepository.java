package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    /**
     * Contrats valides dont la réservation se termine entre deux dates (incluses).
     * Les réservations annulées ou déjà terminées sont ignorées.
     */
    @Query("select c from Contrat c join fetch c.reservation r join fetch r.client join fetch r.vehicule "
            + "where c.valide = true "
            + "and r.dateFin between :debut and :fin "
            + "and r.statut not in (tn.esprit.autoloc.domain.StatutReservation.ANNULEE, "
            + "tn.esprit.autoloc.domain.StatutReservation.TERMINEE) "
            + "order by r.dateFin, c.idContrat")
    List<Contrat> findArrivantAEcheance(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);
}
