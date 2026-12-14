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
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeRequest;
import tn.esprit.autoloc.web.dto.VehiculeResponse;
import org.springframework.web.bind.annotation.RequestParam;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import tn.esprit.autoloc.domain.CategorieVehicule;

@RestController
@RequestMapping("/api/vehicules")
@RequiredArgsConstructor
@Tag(name = "Vehicules", description = "Gestion des vehicules")
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @Operation(summary = "Créer un véhicule", description = "L'identifiant est généré par la base ; les objets liés sont désignés par leur identifiant.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Création réussie"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Objet lié introuvable"),
            @ApiResponse(responseCode = "409", description = "Valeur déjà utilisée (contrainte d'unicité)")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeResponse create(@Valid @RequestBody VehiculeRequest request) {
        return vehiculeService.create(request);
    }

    @Operation(summary = "Consulter un véhicule par son identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ressource trouvée"),
            @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    })
    @GetMapping("/{id}")
    public VehiculeResponse findById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    @Operation(summary = "Lister les véhicules")
    @ApiResponse(responseCode = "200", description = "Liste (éventuellement vide)")
    @GetMapping
    public List<VehiculeResponse> findAll() {
        return vehiculeService.findAll();
    }

    @Operation(summary = "Modifier un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Modification réussie"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Ressource ou objet lié introuvable"),
            @ApiResponse(responseCode = "409", description = "Valeur déjà utilisée (contrainte d'unicité)")
    })
    @PutMapping("/{id}")
    public VehiculeResponse update(@Parameter(description = "Identifiant") @PathVariable Long id,
                              @Valid @RequestBody VehiculeRequest request) {
        return vehiculeService.update(id, request);
    }

    @Operation(summary = "Supprimer un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Suppression réussie"),
            @ApiResponse(responseCode = "404", description = "Ressource introuvable"),
            @ApiResponse(responseCode = "409", description = "Ressource encore référencée ailleurs")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    @Operation(summary = "Affecter un équipement à un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Équipement affecté"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")
    })
    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    public VehiculeDTO affecterVehiculeAEquipement(@PathVariable Long idVehicule,
                                                   @PathVariable Long idEquipement) {
        return vehiculeService.affecterVehiculeAEquipement(idVehicule, idEquipement);
    }

    @Operation(summary = "Affecter une maintenance à un véhicule (identifié par son immatriculation)",
            description = "Ouvre une maintenance débutant aujourd'hui et passe le véhicule au statut MAINTENANCE.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Maintenance affectée"),
            @ApiResponse(responseCode = "400", description = "Description absente ou trop longue"),
            @ApiResponse(responseCode = "404", description = "Aucun véhicule avec cette immatriculation")
    })
    @PostMapping("/{immatriculation}/maintenances")
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO affecterMaintenanceAvehicule(@PathVariable String immatriculation,
                                                    @RequestParam String description) {
        return vehiculeService.affecterMaintenanceAvehicule(description, immatriculation);
    }

    @Operation(summary = "Véhicules disponibles (ville, catégorie, période)",
            description = "Exclut les véhicules en maintenance et ceux ayant une réservation non annulée qui chevauche la période.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste (éventuellement vide)"),
            @ApiResponse(responseCode = "400", description = "Paramètre manquant ou invalide, dates inversées")
    })
    @GetMapping("/disponibles")
    public List<VehiculeResponse> findDisponibles(@RequestParam String ville,
                                                  @RequestParam CategorieVehicule categorie,
                                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
                                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return vehiculeService.findDisponibles(ville, categorie, dateDebut, dateFin);
    }
}
