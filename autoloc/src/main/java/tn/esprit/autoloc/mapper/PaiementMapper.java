package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementResponse;

@Component
public class PaiementMapper {

    public PaiementResponse toResponse(Paiement e) {
        return new PaiementResponse(
                e.getIdPaiement(),
                e.getContrat().getIdContrat(),
                e.getMontant(),
                e.getDatePaiement(),
                e.getModePaiement());
    }
}
