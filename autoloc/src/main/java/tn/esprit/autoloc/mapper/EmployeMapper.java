package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.EmployeRequest;
import tn.esprit.autoloc.web.dto.EmployeResponse;

@Component
public class EmployeMapper {

    public Employe toEntity(EmployeRequest request) {
        Employe e = new Employe();
        updateEntity(request, e);
        return e;
    }

    public void updateEntity(EmployeRequest request, Employe e) {
        e.setNom(request.nom());
        e.setPrenom(request.prenom());
        e.setRole(request.role());
    }

    public EmployeResponse toResponse(Employe e) {
        return new EmployeResponse(
                e.getIdEmploye(),
                e.getNom(),
                e.getPrenom(),
                e.getRole(),
                e.getAgence() == null ? null : e.getAgence().getIdAgence(),
                e.getAgence() == null ? null : e.getAgence().getNom());
    }
}
