package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.web.dto.EquipementRequest;
import tn.esprit.autoloc.web.dto.EquipementResponse;

@Component
public class EquipementMapper {

    public Equipement toEntity(EquipementRequest request) {
        Equipement e = new Equipement();
        updateEntity(request, e);
        return e;
    }

    public void updateEntity(EquipementRequest request, Equipement e) {
        e.setLibelle(request.libelle());
    }

    public EquipementResponse toResponse(Equipement e) {
        return new EquipementResponse(
                e.getIdEquipement(),
                e.getLibelle());
    }
}
