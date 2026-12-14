package tn.esprit.autoloc.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.ReservationRequest;
import tn.esprit.autoloc.web.dto.ReservationResponse;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ConflictException;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.service.support.MontantCalculator;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IClientRepository clientRepository;
    private final ReservationMapper reservationMapper;
    private final IContratRepository contratRepository;
    private final MontantCalculator montantCalculator;

    @Override
    @Transactional(readOnly = true)
    public ReservationResponse findById(Long id) {
        return reservationMapper.toResponse(trouver(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> findAll() {
        return reservationRepository.findAll().stream().map(reservationMapper::toResponse).toList();
    }

    private Reservation trouver(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    @Override
    @Transactional
    public ReservationResponse create(ReservationRequest request) {
        if (request.dateFin().isBefore(request.dateDebut())) {
            throw new IllegalArgumentException("La date de fin est antérieure à la date de début");
        }
        Reservation reservation = reservationMapper.toEntity(request);
        lier(reservation, request);
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public ReservationResponse update(Long id, ReservationRequest request) {
        if (request.dateFin().isBefore(request.dateDebut())) {
            throw new IllegalArgumentException("La date de fin est antérieure à la date de début");
        }
        Reservation existant = trouver(id);
        reservationMapper.updateEntity(request, existant);
        lier(existant, request);
        return reservationMapper.toResponse(reservationRepository.save(existant));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Reservation existant = trouver(id);
        if (existant.getContrat() != null) {
            throw new ConflictException("Impossible de supprimer la réservation : elle est liée à un contrat");
        }
        reservationRepository.delete(existant);
    }

    private void lier(Reservation reservation, ReservationRequest request) {
        reservation.setVehicule(vehiculeRepository.findById(request.vehiculeId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", request.vehiculeId())));
        reservation.setClient(clientRepository.findById(request.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", request.clientId())));
    }

    @Override
    @Transactional
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prénom du client sont obligatoires");
        }
        Reservation reservation = trouver(idReservation);
        List<Client> clients = clientRepository
                .findByNomIgnoreCaseAndPrenomIgnoreCase(nom.trim(), prenom.trim());
        if (clients.isEmpty()) {
            throw new ResourceNotFoundException("Aucun client trouvé : " + nom.trim() + " " + prenom.trim());
        }
        if (clients.size() > 1) {
            throw new ConflictException("Plusieurs clients portent le nom " + nom.trim() + " " + prenom.trim());
        }
        reservation.setClient(clients.get(0));
        return reservationMapper.toResponseDTO(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        verifierPeriode(requestDTO.dateDebut(), requestDTO.dateFin());
        Vehicule vehicule = vehiculeRepository.findById(requestDTO.vehiculeId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", requestDTO.vehiculeId()));
        Client client = clientRepository.findById(requestDTO.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", requestDTO.clientId()));

        Reservation nouvelle = new Reservation();
        nouvelle.setVehicule(vehicule);
        nouvelle.setClient(client);
        nouvelle.setDateDebut(requestDTO.dateDebut());
        nouvelle.setDateFin(requestDTO.dateFin());
        nouvelle.setStatut(StatutReservation.CONFIRMEE);
        Reservation reservation = reservationRepository.save(nouvelle);

        BigDecimal montant = requestDTO.montantTotal() != null
                ? requestDTO.montantTotal()
                : montantCalculator.calculer(vehicule, requestDTO.dateDebut(), requestDTO.dateFin());
        Contrat contrat = new Contrat();
        contrat.setReservation(reservation);
        contrat.setDateSignature(requestDTO.dateSignature());
        contrat.setMontantTotal(montant);
        contrat.setValide(true);
        reservation.setContrat(contratRepository.save(contrat));

        return reservationMapper.toResponseDTO(reservation);
    }

    private void verifierPeriode(LocalDate dateDebut, LocalDate dateFin) {
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin est antérieure à la date de début");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> findByClientEtVehiculeEtDateFin(Long clientId, Long vehiculeId,
                                                                     LocalDate dateDebut, LocalDate dateFin) {
        verifierPeriode(dateDebut, dateFin);
        return reservationRepository
                .findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        clientId, vehiculeId, dateDebut, dateFin)
                .stream().map(reservationMapper::toResponse).toList();
    }
}
