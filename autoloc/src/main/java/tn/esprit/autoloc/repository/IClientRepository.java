package tn.esprit.autoloc.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Client;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.web.dto.ClientTopReservationsDTO;

public interface IClientRepository extends JpaRepository<Client, Long> {

    List<Client> findByNomIgnoreCaseAndPrenomIgnoreCase(String nom, String prenom);

    /**
     * Clients classés par nombre de réservations décroissant. Le « top 5 » s'obtient en passant
     * PageRequest.of(0, 5) : JPQL n'a pas de LIMIT standard.
     */
    @Query("select new tn.esprit.autoloc.web.dto.ClientTopReservationsDTO(c.idClient, c.nom, c.prenom, count(r)) "
            + "from Client c join c.reservations r "
            + "group by c.idClient, c.nom, c.prenom "
            + "order by count(r) desc, c.idClient")
    List<ClientTopReservationsDTO> findTopClientsParNombreReservations(Pageable pageable);
}
