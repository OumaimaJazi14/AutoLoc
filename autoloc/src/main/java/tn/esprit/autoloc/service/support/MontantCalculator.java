package tn.esprit.autoloc.service.support;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;

/** Calcule le montant d'un contrat : nombre de jours de location (au moins 1) x tarif journalier du véhicule. */
@Component
public class MontantCalculator {

    public BigDecimal calculer(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin) {
        long jours = Math.max(1, ChronoUnit.DAYS.between(dateDebut, dateFin));
        return vehicule.getTarifJournalier()
                .multiply(BigDecimal.valueOf(jours))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
