package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceRequest;
import tn.esprit.autoloc.web.dto.AgenceResponse;

@Component
public class AgenceMapper {

    public Agence toEntity(AgenceRequest request) {
        Agence e = new Agence();
        updateEntity(request, e);
        return e;
    }

    public void updateEntity(AgenceRequest request, Agence e) {
        e.setNom(request.nom());
        e.setVille(request.ville());
        e.setAdresse(request.adresse());
        e.setTelephone(request.telephone());
    }

    public AgenceResponse toResponse(Agence e) {
        return new AgenceResponse(
                e.getIdAgence(),
                e.getNom(),
                e.getVille(),
                e.getAdresse(),
                e.getTelephone());
    }
}
