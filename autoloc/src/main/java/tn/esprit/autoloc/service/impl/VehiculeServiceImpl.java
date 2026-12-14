package tn.esprit.autoloc.service.impl;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeRequest;
import tn.esprit.autoloc.web.dto.VehiculeResponse;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import java.time.LocalDate;
import tn.esprit.autoloc.domain.CategorieVehicule;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final VehiculeMapper vehiculeMapper;
    private final IMaintenanceRepository maintenanceRepository;

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponse findById(Long id) {
        return vehiculeMapper.toResponse(trouver(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponse> findAll() {
        return vehiculeRepository.findAll().stream().map(vehiculeMapper::toResponse).toList();
    }

    private Vehicule trouver(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    @Override
    @Transactional
    public VehiculeResponse create(VehiculeRequest request) {
        Vehicule vehicule = vehiculeMapper.toEntity(request);
        lier(vehicule, request);
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public VehiculeResponse update(Long id, VehiculeRequest request) {
        Vehicule existant = trouver(id);
        vehiculeMapper.updateEntity(request, existant);
        lier(existant, request);
        return vehiculeMapper.toResponse(vehiculeRepository.save(existant));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }
        vehiculeRepository.deleteById(id);
    }

    private void lier(Vehicule vehicule, VehiculeRequest request) {
        if (request.agenceId() == null) {
            vehicule.setAgence(null);
        } else {
            vehicule.setAgence(agenceRepository.findById(request.agenceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", request.agenceId())));
        }
        if (request.equipementIds() != null) {
            Set<Equipement> equipements = new HashSet<>();
            for (Long idEquipement : request.equipementIds()) {
                equipements.add(equipementRepository.findById(idEquipement)
                        .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement)));
            }
            vehicule.setEquipements(equipements);
        }
    }

    @Override
    @Transactional
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = trouver(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));
        vehicule.getEquipements().add(equipement);
        return vehiculeMapper.toDTO(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("La description de la maintenance est obligatoire");
        }
        if (description.length() > 255) {
            throw new IllegalArgumentException("La description ne doit pas dépasser 255 caractères");
        }
        if (immatriculation == null || immatriculation.isBlank()) {
            throw new IllegalArgumentException("L'immatriculation est obligatoire");
        }
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation.trim())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucun véhicule trouvé avec l'immatriculation " + immatriculation));
        Maintenance maintenance = new Maintenance();
        maintenance.setVehicule(vehicule);
        maintenance.setDescription(description.trim());
        // la durée n'est pas connue à l'ouverture de la maintenance : elle débute aujourd'hui
        maintenance.setDateDebut(LocalDate.now());
        maintenance.setDateFin(LocalDate.now());
        maintenanceRepository.saveAndFlush(maintenance);
        vehicule.setStatut(StatutVehicule.MAINTENANCE);
        return vehiculeMapper.toDTO(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponse> findDisponibles(String ville, CategorieVehicule categorie,
                                                  LocalDate dateDebut, LocalDate dateFin) {
        if (ville == null || ville.isBlank()) {
            throw new IllegalArgumentException("La ville est obligatoire");
        }
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin est antérieure à la date de début");
        }
        return vehiculeRepository.findDisponibles(ville.trim(), categorie, dateDebut, dateFin)
                .stream().map(vehiculeMapper::toResponse).toList();
    }
}
