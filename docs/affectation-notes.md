# Atelier 7 — Services d'affectation

Les 5 services respectent les signatures demandées. Ils renvoient des DTO ; les contrôleurs se contentent d'appeler le service
(aucune logique métier dans `web.controller`).

| Service | Interface | Endpoint | Code |
|---|---|---|---|
| `ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom)` | `IReservationService` | `PUT /api/reservations/{idReservation}/client?nom=&prenom=` | 200 |
| `VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement)` | `IVehiculeService` | `PUT /api/vehicules/{idVehicule}/equipements/{idEquipement}` | 200 |
| `VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation)` | `IVehiculeService` | `POST /api/vehicules/{immatriculation}/maintenances?description=` | 201 |
| `ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin)` | `IContratService` | `POST /api/contrats/affectation?dateSignature=&dateDebut=&dateFin=` | 201 |
| `ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO)` | `IReservationService` | `POST /api/reservations/avec-contrat` | 201 |

## DTO ajoutés (`web.dto`)
`ReservationResponseDTO` (avec son `ContratDTO` éventuel), `VehiculeDTO` (avec la liste de ses équipements et de ses maintenances),
`ContratDTO`, `ReservationWithContratRequestDTO` (validé par Bean Validation). Les mappers correspondants : `toResponseDTO`, `toDTO`.

## Règles métier retenues
1. **Réservation → client** : le client est retrouvé par nom et prénom (insensible à la casse). Aucun client : 404. Plusieurs clients : 409.
2. **Véhicule → équipement** : ajout dans la relation plusieurs-à-plusieurs ; sans effet si l'équipement est déjà affecté.
3. **Maintenance → véhicule** : le véhicule est retrouvé par son immatriculation (404 sinon). La maintenance débute aujourd'hui (durée inconnue,
   `dateFin` = `dateDebut`) et le véhicule passe au statut `MAINTENANCE`.
4. **Contrat → réservation** : la réservation est retrouvée par sa période exacte. On retient la plus ancienne qui n'a pas de contrat
   et n'est pas annulée (404 sinon). Le montant vaut nombre de jours (au moins 1) x tarif journalier du véhicule ; le contrat est valide ;
   une réservation `EN_ATTENTE` passe à `CONFIRMEE`.
5. **Réservation + contrat** : tout se fait dans une seule transaction (`@Transactional`) : si la création du contrat échoue, la réservation n'est pas enregistrée.
   La réservation est créée `CONFIRMEE` ; si le montant n'est pas fourni, il est calculé comme ci-dessus (`MontantCalculator`).
