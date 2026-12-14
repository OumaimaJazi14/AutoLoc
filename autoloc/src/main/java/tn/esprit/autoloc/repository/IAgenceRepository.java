package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Agence;
import java.math.BigDecimal;
import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    /**
     * Requête par mot-clé : agences ayant au moins un contrat dont le montant total dépasse le montant donné.
     * Chemin suivi : Agence -> vehicules -> reservations -> contrat -> montantTotal ; Distinct évite les doublons.
     */
    List<Agence> findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(BigDecimal montant);
}
