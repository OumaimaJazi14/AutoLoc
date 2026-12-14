package tn.esprit.autoloc.service;

import java.util.List;
import java.time.LocalDate;
import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.dto.ContratResponse;
import tn.esprit.autoloc.web.dto.ContratDTO;

public interface IContratService {

    ContratResponse create(ContratRequest request);

    ContratResponse findById(Long id);

    List<ContratResponse> findAll();

    ContratResponse update(Long id, ContratRequest request);

    void deleteById(Long id);

    ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);

    List<ContratResponse> findByClient(String nom, String prenom);

    List<ContratDTO> findArrivantAEcheance(int heures);
}
