# Atelier 6 — DTO, validation et gestion centralisée des erreurs

## 1. DTO (package `web.dto`)

Pour chaque entité : un `…Request` (ce que le client envoie) et un `…Response` (ce que l'API renvoie). Ce sont des `record` Java.
`PaiementResponse` n'a pas de `Request` : les paiements sont en lecture seule.

| Entité | Request | Response | Particularités |
|---|---|---|---|
| Agence | AgenceRequest | AgenceResponse | Les listes `employes` / `vehicules` ne sont plus exposées |
| Employe | EmployeRequest | EmployeResponse | `agenceId` en entrée ; `agenceId` + `agenceNom` en sortie |
| Vehicule | VehiculeRequest | VehiculeResponse | `agenceId`, `equipementIds` (liens par identifiants) |
| Equipement | EquipementRequest | EquipementResponse | |
| Client | ClientRequest | ClientResponse | |
| Reservation | ReservationRequest | ReservationResponse | `vehiculeId`, `clientId` en entrée ; immatriculation et nom du client en sortie |
| Contrat | ContratRequest | ContratResponse | `reservationId` en entrée ; liste de `PaiementResponse` en sortie |
| Paiement | — | PaiementResponse | lecture seule |
| Maintenance | MaintenanceRequest | MaintenanceResponse | `vehiculeId` |

Bénéfices : les entités JPA ne sont plus exposées (plus de `@JsonIgnore` nécessaire pour éviter les boucles), le client n'envoie
plus l'identifiant ni des objets imbriqués, seules les données utiles circulent.

## 2. Mappers (package `mapper`)

Un `@Component` par entité : `toEntity(request)`, `updateEntity(request, entite)`, `toResponse(entite)`.
Les services les reçoivent par constructeur. Les liens (agence, véhicule, client…) sont résolus dans le service à partir des identifiants :
un identifiant inconnu donne un 404.

## 3. Validation

Dépendance `spring-boot-starter-validation` (déjà dans le `pom.xml`) + `@Valid` sur chaque `@RequestBody`.

| Contrainte | Utilisée pour |
|---|---|
| `@NotBlank`, `@Size` | textes obligatoires et longueurs (alignées sur les colonnes) |
| `@NotNull` | enums, dates, identifiants de liaison |
| `@Email` | email du client |
| `@Pattern` | téléphone (8 à 20 chiffres) |
| `@DecimalMin("0.0")`, `@Digits` | tarif journalier, montant total |
| `@PastOrPresent` | date d'inscription |

La règle « date de fin ≥ date de début » (Reservation, Maintenance) reste dans le service : elle porte sur deux champs.

## 4. Gestion centralisée des erreurs

`GlobalExceptionHandler` (`@RestControllerAdvice` sur `web.controller`) renvoie toujours le même corps `ApiError`
(`timestamp`, `status`, `error`, `message`, `path`, `errors`).

| Exception | Code | Cas |
|---|---|---|
| ResourceNotFoundException | 404 | ressource ou objet lié introuvable |
| MethodArgumentNotValidException | 400 | validation des DTO (liste `errors` champ/message) |
| IllegalArgumentException | 400 | règle métier (dates incohérentes) |
| HttpMessageNotReadableException | 400 | JSON mal formé, date ou enum invalide, corps manquant |
| MethodArgumentTypeMismatchException | 400 | identifiant non numérique |
| DataIntegrityViolationException | 409 | doublon (email, immatriculation…), ressource encore référencée |
| autres exceptions Spring MVC (405, 415…) | statut d'origine | |
| Exception | 500 | erreur inattendue (journalisée) |

## 5. Captures à fournir
Postman (collection complète exécutée : 61 requêtes) et Swagger (schémas Request/Response, un POST valide et un POST invalide).
