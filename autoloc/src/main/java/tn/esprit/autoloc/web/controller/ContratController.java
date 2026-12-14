package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.dto.ContratResponse;
import org.springframework.web.bind.annotation.RequestParam;
import tn.esprit.autoloc.web.dto.ContratDTO;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/contrats")
@RequiredArgsConstructor
@Tag(name = "Contrats", description = "Gestion des contrats")
public class ContratController {

    private final IContratService contratService;

    @Operation(summary = "Créer un contrat", description = "L'identifiant est généré par la base ; les objets liés sont désignés par leur identifiant.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Création réussie"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Objet lié introuvable"),
            @ApiResponse(responseCode = "409", description = "Valeur déjà utilisée (contrainte d'unicité)")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratResponse create(@Valid @RequestBody ContratRequest request) {
        return contratService.create(request);
    }

    @Operation(summary = "Consulter un contrat par son identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ressource trouvée"),
            @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    })
    @GetMapping("/{id}")
    public ContratResponse findById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        return contratService.findById(id);
    }

    @Operation(summary = "Lister les contrats")
    @ApiResponse(responseCode = "200", description = "Liste (éventuellement vide)")
    @GetMapping
    public List<ContratResponse> findAll() {
        return contratService.findAll();
    }

    @Operation(summary = "Modifier un contrat")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Modification réussie"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Ressource ou objet lié introuvable"),
            @ApiResponse(responseCode = "409", description = "Valeur déjà utilisée (contrainte d'unicité)")
    })
    @PutMapping("/{id}")
    public ContratResponse update(@Parameter(description = "Identifiant") @PathVariable Long id,
                              @Valid @RequestBody ContratRequest request) {
        return contratService.update(id, request);
    }

    @Operation(summary = "Supprimer un contrat")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Suppression réussie"),
            @ApiResponse(responseCode = "404", description = "Ressource introuvable"),
            @ApiResponse(responseCode = "409", description = "Ressource encore référencée ailleurs")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        contratService.deleteById(id);
    }

    @Operation(summary = "Affecter un contrat à une réservation (identifiée par sa période)",
            description = "Crée le contrat de la plus ancienne réservation de cette période qui n'en a pas encore.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Contrat créé"),
            @ApiResponse(responseCode = "400", description = "Dates absentes ou incohérentes"),
            @ApiResponse(responseCode = "404", description = "Aucune réservation sans contrat pour cette période")
    })
    @PostMapping("/affectation")
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO affecterContratAReservation(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    @Operation(summary = "Contrats d'un client (nom et prénom)",
            description = "Requête par mot-clé sur Contrat -> Reservation -> Client, insensible à la casse.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste (éventuellement vide)"),
            @ApiResponse(responseCode = "400", description = "Nom ou prénom absent")
    })
    @GetMapping("/client")
    public List<ContratResponse> findByClient(@RequestParam String nom, @RequestParam String prenom) {
        return contratService.findByClient(nom, prenom);
    }

    @Operation(summary = "Contrats arrivant à échéance sous N heures",
            description = "L'échéance est la date de fin de la réservation ; contrats valides, réservations ni annulées ni terminées.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste (éventuellement vide)"),
            @ApiResponse(responseCode = "400", description = "Nombre d'heures absent ou négatif")
    })
    @GetMapping("/echeance")
    public List<ContratDTO> findArrivantAEcheance(@RequestParam int heures) {
        return contratService.findArrivantAEcheance(heures);
    }
}
