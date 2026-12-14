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
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceRequest;
import tn.esprit.autoloc.web.dto.AgenceResponse;
import java.math.BigDecimal;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/agences")
@RequiredArgsConstructor
@Tag(name = "Agences", description = "Gestion des agences")
public class AgenceController {

    private final IAgenceService agenceService;

    @Operation(summary = "Créer une agence", description = "L'identifiant est généré par la base ; les objets liés sont désignés par leur identifiant.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Création réussie"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Objet lié introuvable"),
            @ApiResponse(responseCode = "409", description = "Valeur déjà utilisée (contrainte d'unicité)")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenceResponse create(@Valid @RequestBody AgenceRequest request) {
        return agenceService.create(request);
    }

    @Operation(summary = "Consulter une agence par son identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ressource trouvée"),
            @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    })
    @GetMapping("/{id}")
    public AgenceResponse findById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        return agenceService.findById(id);
    }

    @Operation(summary = "Lister les agences")
    @ApiResponse(responseCode = "200", description = "Liste (éventuellement vide)")
    @GetMapping
    public List<AgenceResponse> findAll() {
        return agenceService.findAll();
    }

    @Operation(summary = "Modifier une agence")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Modification réussie"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Ressource ou objet lié introuvable"),
            @ApiResponse(responseCode = "409", description = "Valeur déjà utilisée (contrainte d'unicité)")
    })
    @PutMapping("/{id}")
    public AgenceResponse update(@Parameter(description = "Identifiant") @PathVariable Long id,
                              @Valid @RequestBody AgenceRequest request) {
        return agenceService.update(id, request);
    }

    @Operation(summary = "Supprimer une agence")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Suppression réussie"),
            @ApiResponse(responseCode = "404", description = "Ressource introuvable"),
            @ApiResponse(responseCode = "409", description = "Ressource encore référencée ailleurs")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        agenceService.deleteById(id);
    }

    @Operation(summary = "Agences ayant un contrat de montant supérieur à un montant donné")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste (éventuellement vide)"),
            @ApiResponse(responseCode = "400", description = "Montant absent ou invalide")
    })
    @GetMapping("/avec-contrat-superieur-a")
    public List<AgenceResponse> findAvecContratSuperieurA(@RequestParam BigDecimal montant) {
        return agenceService.findAvecContratSuperieurA(montant);
    }

    @Operation(summary = "Chiffre d'affaires par agence",
            description = "Somme des montants de contrats par agence, du plus élevé au plus faible.")
    @ApiResponse(responseCode = "200", description = "Liste (éventuellement vide)")
    @GetMapping("/chiffre-affaires")
    public List<ChiffreAffairesAgenceDTO> chiffreAffairesParAgence() {
        return agenceService.chiffreAffairesParAgence();
    }
}
