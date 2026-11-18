package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientRequest;
import tn.esprit.autoloc.web.dto.ClientResponse;

@Component
public class ClientMapper {

    public Client toEntity(ClientRequest request) {
        Client e = new Client();
        updateEntity(request, e);
        return e;
    }

    public void updateEntity(ClientRequest request, Client e) {
        e.setNom(request.nom());
        e.setPrenom(request.prenom());
        e.setEmail(request.email());
        e.setTelephone(request.telephone());
        e.setNumPermis(request.numPermis());
        e.setDateInscription(request.dateInscription());
    }

    public ClientResponse toResponse(Client e) {
        return new ClientResponse(
                e.getIdClient(),
                e.getNom(),
                e.getPrenom(),
                e.getEmail(),
                e.getTelephone(),
                e.getNumPermis(),
                e.getDateInscription());
    }
}
