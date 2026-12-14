package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.web.dto.AgenceRequest;
import tn.esprit.autoloc.web.dto.AgenceResponse;
import java.math.BigDecimal;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;

public interface IAgenceService {

    AgenceResponse create(AgenceRequest request);

    AgenceResponse findById(Long id);

    List<AgenceResponse> findAll();

    AgenceResponse update(Long id, AgenceRequest request);

    void deleteById(Long id);

    List<AgenceResponse> findAvecContratSuperieurA(BigDecimal montant);

    List<ChiffreAffairesAgenceDTO> chiffreAffairesParAgence();
}
