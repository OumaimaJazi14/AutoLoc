package tn.esprit.autoloc.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.EmployeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEmployeRepository;
import tn.esprit.autoloc.service.IEmployeService;
import tn.esprit.autoloc.web.dto.EmployeRequest;
import tn.esprit.autoloc.web.dto.EmployeResponse;

@Service
@RequiredArgsConstructor
public class EmployeServiceImpl implements IEmployeService {

    private final IEmployeRepository employeRepository;
    private final IAgenceRepository agenceRepository;
    private final EmployeMapper employeMapper;

    @Override
    @Transactional(readOnly = true)
    public EmployeResponse findById(Long id) {
        return employeMapper.toResponse(trouver(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeResponse> findAll() {
        return employeRepository.findAll().stream().map(employeMapper::toResponse).toList();
    }

    private Employe trouver(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", id));
    }

    @Override
    @Transactional
    public EmployeResponse create(EmployeRequest request) {
        Employe employe = employeMapper.toEntity(request);
        lier(employe, request);
        return employeMapper.toResponse(employeRepository.save(employe));
    }

    @Override
    @Transactional
    public EmployeResponse update(Long id, EmployeRequest request) {
        Employe existant = trouver(id);
        employeMapper.updateEntity(request, existant);
        lier(existant, request);
        return employeMapper.toResponse(employeRepository.save(existant));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!employeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employe", id);
        }
        employeRepository.deleteById(id);
    }

    private void lier(Employe employe, EmployeRequest request) {
        if (request.agenceId() == null) {
            employe.setAgence(null);
        } else {
            employe.setAgence(agenceRepository.findById(request.agenceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", request.agenceId())));
        }
    }
}
