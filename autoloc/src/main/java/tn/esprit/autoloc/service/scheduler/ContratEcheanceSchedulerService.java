package tn.esprit.autoloc.service.scheduler;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.web.dto.ContratDTO;

/**
 * Identifie chaque jour ouvré à 7h les contrats qui arrivent à échéance sous 48 heures.
 * L'échéance d'un contrat est la date de fin de sa réservation (les dates sont des LocalDate :
 * 48 heures = aujourd'hui, demain et après-demain).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContratEcheanceSchedulerService {

    private static final int HORIZON_JOURS = 2;

    private final IContratRepository contratRepository;
    private final ContratMapper contratMapper;

    /** Lundi au vendredi à 07:00 (heure de Tunis). */
    @Scheduled(cron = "0 0 7 * * MON-FRI", zone = "Africa/Tunis")
    @Transactional(readOnly = true)
    public void signalerContratsArrivantAEcheance() {
        LocalDate aujourdHui = LocalDate.now();
        List<Contrat> contrats = contratRepository.findArrivantAEcheance(aujourdHui, aujourdHui.plusDays(HORIZON_JOURS));

        if (contrats.isEmpty()) {
            log.info("Aucun contrat n'arrive à échéance d'ici 48 heures");
            return;
        }
        log.warn("{} contrat(s) arrive(nt) à échéance d'ici 48 heures :", contrats.size());
        contrats.forEach(c -> log.warn(" - contrat #{} | client {} {} | véhicule {} | fin le {}",
                c.getIdContrat(),
                c.getReservation().getClient().getNom(),
                c.getReservation().getClient().getPrenom(),
                c.getReservation().getVehicule().getImmatriculation(),
                c.getReservation().getDateFin()));
    }

    /** Même recherche, utilisable ailleurs (contrôleur, notification, test). */
    @Transactional(readOnly = true)
    public List<ContratDTO> trouverContratsArrivantAEcheance(LocalDate aPartirDe) {
        return contratRepository.findArrivantAEcheance(aPartirDe, aPartirDe.plusDays(HORIZON_JOURS))
                .stream().map(contratMapper::toDTO).toList();
    }
}
