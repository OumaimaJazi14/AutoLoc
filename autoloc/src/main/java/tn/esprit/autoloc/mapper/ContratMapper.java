package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.dto.ContratResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ContratMapper {

    private final PaiementMapper paiementMapper;

    public Contrat toEntity(ContratRequest request) {
        Contrat e = new Contrat();
        updateEntity(request, e);
        return e;
    }

    public void updateEntity(ContratRequest request, Contrat e) {
        e.setDateSignature(request.dateSignature());
        e.setMontantTotal(request.montantTotal());
        e.setValide(request.valide());
    }

    public ContratResponse toResponse(Contrat e) {
        return new ContratResponse(
                e.getIdContrat(),
                e.getReservation().getIdReservation(),
                e.getDateSignature(),
                e.getMontantTotal(),
                e.isValide(),
                e.getPaiements().stream().map(paiementMapper::toResponse).toList());
    }

    public ContratDTO toDTO(Contrat e) {
        return new ContratDTO(
                e.getIdContrat(),
                e.getReservation().getIdReservation(),
                e.getDateSignature(),
                e.getMontantTotal(),
                e.isValide());
    }
}
