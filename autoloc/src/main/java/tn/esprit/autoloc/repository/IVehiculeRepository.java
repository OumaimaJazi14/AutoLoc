package tn.esprit.autoloc.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Vehicule;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.CategorieVehicule;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculation(String immatriculation);

    /**
     * Véhicules disponibles dans une ville, pour une catégorie et une période (bornes incluses).
     * Sont exclus : les véhicules en maintenance et ceux qui ont une réservation non annulée
     * chevauchant la période (début existant <= fin demandée ET fin existante >= début demandé).
     */
    @Query("select v from Vehicule v join v.agence a "
            + "where lower(a.ville) = lower(:ville) "
            + "and v.categorie = :categorie "
            + "and v.statut <> tn.esprit.autoloc.domain.StatutVehicule.MAINTENANCE "
            + "and not exists (select r.idReservation from Reservation r "
            + "    where r.vehicule = v "
            + "    and r.statut <> tn.esprit.autoloc.domain.StatutReservation.ANNULEE "
            + "    and r.dateDebut <= :dateFin and r.dateFin >= :dateDebut) "
            + "order by v.tarifJournalier, v.idVehicule")
    List<Vehicule> findDisponibles(@Param("ville") String ville,
                                   @Param("categorie") CategorieVehicule categorie,
                                   @Param("dateDebut") LocalDate dateDebut,
                                   @Param("dateFin") LocalDate dateFin);
}
