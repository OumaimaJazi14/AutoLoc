package tn.esprit.autoloc.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.AgenceMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceRequest;
import tn.esprit.autoloc.web.dto.AgenceResponse;
import java.math.BigDecimal;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;

@Service
@RequiredArgsConstructor
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;
    private final IContratRepository contratRepository;
    private final AgenceMapper agenceMapper;

    @Override
    @Transactional(readOnly = true)
    public AgenceResponse findById(Long id) {
        return agenceMapper.toResponse(trouver(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceResponse> findAll() {
        return agenceRepository.findAll().stream().map(agenceMapper::toResponse).toList();
    }

    private Agence trouver(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    @Override
    @Transactional
    public AgenceResponse create(AgenceRequest request) {
        Agence agence = agenceMapper.toEntity(request);
        return agenceMapper.toResponse(agenceRepository.save(agence));
    }

    @Override
    @Transactional
    public AgenceResponse update(Long id, AgenceRequest request) {
        Agence existant = trouver(id);
        agenceMapper.updateEntity(request, existant);
        return agenceMapper.toResponse(agenceRepository.save(existant));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!agenceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", id);
        }
        agenceRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceResponse> findAvecContratSuperieurA(BigDecimal montant) {
        if (montant == null) {
            throw new IllegalArgumentException("Le montant est obligatoire");
        }
        return agenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(montant)
                .stream().map(agenceMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChiffreAffairesAgenceDTO> chiffreAffairesParAgence() {
        return contratRepository.chiffreAffairesParAgence();
    }
}
