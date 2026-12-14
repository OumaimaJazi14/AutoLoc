package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;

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

    /**
     * Requête par mot-clé : les contrats d'un client retrouvé par son nom et son prénom
     * (insensible à la casse). Chemin suivi : Contrat -> reservation -> client -> nom / prenom.
     */
    List<Contrat> findByReservationClientNomIgnoreCaseAndReservationClientPrenomIgnoreCase(String nom, String prenom);

    /**
     * Chiffre d'affaires par agence : somme des montants des contrats des réservations
     * portant sur un véhicule de l'agence. Les agences sans contrat n'apparaissent pas.
     */
    @Query("select new tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO(a.idAgence, a.nom, sum(c.montantTotal)) "
            + "from Contrat c join c.reservation r join r.vehicule v join v.agence a "
            + "group by a.idAgence, a.nom "
            + "order by sum(c.montantTotal) desc, a.idAgence")
    List<ChiffreAffairesAgenceDTO> chiffreAffairesParAgence();
}
