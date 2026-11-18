package tn.esprit.autoloc.mapper;

import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeRequest;
import tn.esprit.autoloc.web.dto.VehiculeResponse;

@Component
public class VehiculeMapper {

    public Vehicule toEntity(VehiculeRequest request) {
        Vehicule e = new Vehicule();
        updateEntity(request, e);
        return e;
    }

    public void updateEntity(VehiculeRequest request, Vehicule e) {
        e.setImmatriculation(request.immatriculation());
        e.setMarque(request.marque());
        e.setModele(request.modele());
        e.setCategorie(request.categorie());
        e.setTarifJournalier(request.tarifJournalier());
        e.setStatut(request.statut());
    }

    public VehiculeResponse toResponse(Vehicule e) {
        return new VehiculeResponse(
                e.getIdVehicule(),
                e.getImmatriculation(),
                e.getMarque(),
                e.getModele(),
                e.getCategorie(),
                e.getTarifJournalier(),
                e.getStatut(),
                e.getAgence() == null ? null : e.getAgence().getIdAgence(),
                e.getAgence() == null ? null : e.getAgence().getNom(),
                e.getEquipements().stream().map(Equipement::getIdEquipement).collect(Collectors.toSet()));
    }
}
