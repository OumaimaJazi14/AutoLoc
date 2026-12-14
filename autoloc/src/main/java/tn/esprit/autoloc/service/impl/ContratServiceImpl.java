package tn.esprit.autoloc.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IPaiementRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.dto.ContratResponse;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.service.support.MontantCalculator;
import tn.esprit.autoloc.web.dto.ContratDTO;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final IPaiementRepository paiementRepository;
    private final ContratMapper contratMapper;
    private final MontantCalculator montantCalculator;

    @Override
    @Transactional(readOnly = true)
    public ContratResponse findById(Long id) {
        return contratMapper.toResponse(trouver(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratResponse> findAll() {
        return contratRepository.findAll().stream().map(contratMapper::toResponse).toList();
    }

    private Contrat trouver(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }

    @Override
    @Transactional
    public ContratResponse create(ContratRequest request) {
        Contrat contrat = contratMapper.toEntity(request);
        lier(contrat, request);
        return contratMapper.toResponse(contratRepository.save(contrat));
    }

    @Override
    @Transactional
    public ContratResponse update(Long id, ContratRequest request) {
        Contrat existant = trouver(id);
        contratMapper.updateEntity(request, existant);
        lier(existant, request);
        return contratMapper.toResponse(contratRepository.save(existant));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Contrat existant = trouver(id);
        // pas de cascade dans l'entité : le service supprime d'abord les paiements du contrat
        paiementRepository.deleteAll(existant.getPaiements());
        // l'attribut inverse Reservation.contrat ne doit plus référencer le contrat supprimé
        existant.getReservation().setContrat(null);   // <-- ligne ajoutée
        contratRepository.delete(existant);
    }

    private void lier(Contrat contrat, ContratRequest request) {
        contrat.setReservation(reservationRepository.findById(request.reservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", request.reservationId())));
    }

    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        if (dateSignature == null || dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("Les dates de signature, de début et de fin sont obligatoires");
        }
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin est antérieure à la date de début");
        }
        // plusieurs réservations peuvent avoir la même période : on retient la plus ancienne sans contrat
        Reservation reservation = reservationRepository.findSansContratByPeriode(dateDebut, dateFin).stream()
                .filter(r -> r.getStatut() != StatutReservation.ANNULEE)
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucune réservation active sans contrat trouvée du " + dateDebut + " au " + dateFin));

        Contrat contrat = new Contrat();
        contrat.setReservation(reservation);
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(montantCalculator.calculer(reservation.getVehicule(), dateDebut, dateFin));
        contrat.setValide(true);
        Contrat enregistre = contratRepository.save(contrat);

        reservation.setContrat(enregistre);
        if (reservation.getStatut() == StatutReservation.EN_ATTENTE) {
            reservation.setStatut(StatutReservation.CONFIRMEE);
        }
        return contratMapper.toDTO(enregistre);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratResponse> findByClient(String nom, String prenom) {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prénom du client sont obligatoires");
        }
        return contratRepository
                .findByReservationClientNomIgnoreCaseAndReservationClientPrenomIgnoreCase(nom.trim(), prenom.trim())
                .stream().map(contratMapper::toResponse).toList();
    }

    /**
     * L'échéance d'un contrat est la date de fin de sa réservation (un LocalDate) : « sous N heures »
     * revient à une date de fin comprise entre aujourd'hui et la date du jour dans N heures (même règle que le scheduler).
     */
    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> findArrivantAEcheance(int heures) {
        if (heures <= 0) {
            throw new IllegalArgumentException("Le nombre d'heures doit être strictement positif");
        }
        LocalDate debut = LocalDate.now();
        LocalDate fin = LocalDateTime.now().plusHours(heures).toLocalDate();
        return contratRepository.findArrivantAEcheance(debut, fin).stream().map(contratMapper::toDTO).toList();
    }
}
