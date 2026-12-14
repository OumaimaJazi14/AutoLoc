# Atelier 8 — Requêtes par mot-clé et requêtes JPQL (@Query)

Toutes les requêtes passent par les couches habituelles : `Controller → Service → Repository` (aucune logique dans `web.controller`).
Le port de l'API est `8081` (voir `application.properties`).

## A. Requêtes par mot-clé (Spring Data derived queries)

| # | Besoin métier | Méthode du repository | Endpoint |
|---|---|---|---|
| K1 | Contrats d'un client (nom, prénom) | `IContratRepository.findByReservationClientNomIgnoreCaseAndReservationClientPrenomIgnoreCase(nom, prenom)` | `GET /api/contrats/client?nom=&prenom=` |
| K2 | Réservations d'un client pour un véhicule, date de fin entre deux dates, tri date de fin décroissante | `IReservationRepository.findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(idClient, idVehicule, debut, fin)` | `GET /api/reservations/recherche?clientId=&vehiculeId=&dateDebut=&dateFin=` |
| K3 | Agences ayant un contrat de montant total > montant | `IAgenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(montant)` | `GET /api/agences/avec-contrat-superieur-a?montant=` |

Notes :
- K1 : chemin `Contrat → reservation → client → nom/prenom`, `IgnoreCase` sur les deux champs.
- K2 : `Between` est **inclusif** ; dates inversées → 400.
- K3 : chemin `Agence → vehicules → reservations → contrat → montantTotal` ; `Distinct` évite qu'une agence apparaisse une fois par contrat.

## B. Requêtes JPQL (`@Query`)

| # | Besoin métier | Méthode du repository | Endpoint |
|---|---|---|---|
| J1 | Véhicules disponibles (ville, catégorie, période) | `IVehiculeRepository.findDisponibles(ville, categorie, dateDebut, dateFin)` | `GET /api/vehicules/disponibles?ville=&categorie=&dateDebut=&dateFin=` |
| J2 | Chiffre d'affaires par agence | `IContratRepository.chiffreAffairesParAgence()` | `GET /api/agences/chiffre-affaires` |
| J3 | Contrats arrivant à échéance sous N heures | `IContratRepository.findArrivantAEcheance(debut, fin)` (existante, réutilisée) | `GET /api/contrats/echeance?heures=` |
| J4 | Top 5 clients par nombre de réservations | `IClientRepository.findTopClientsParNombreReservations(Pageable)` | `GET /api/clients/top-reservations` |

Règles retenues :
- **J1** : une réservation **chevauche** la période si `r.dateDebut <= :dateFin AND r.dateFin >= :dateDebut` (bornes incluses). Les réservations `ANNULEE` ne bloquent pas le véhicule. Les véhicules au statut `MAINTENANCE` sont exclus. Ville insensible à la casse. Le statut `LOUE` n'exclut pas : un véhicule loué aujourd'hui peut être libre à une date future.
- **J2** : `select new ChiffreAffairesAgenceDTO(a.idAgence, a.nom, sum(c.montantTotal))` avec jointure `Contrat → Reservation → Vehicule → Agence` ; tri par CA décroissant. Une agence sans contrat n'apparaît pas.
- **J3** : l'échéance d'un contrat est la `dateFin` de sa réservation (type `LocalDate`, pas d'heure). « Sous N heures » = `dateFin` entre aujourd'hui et la date de `maintenant + N heures` (même règle que le scheduler de 48 h). Contrats valides, réservations ni `ANNULEE` ni `TERMINEE`.
- **J4** : JPQL n'a pas de `LIMIT` standard : on passe `PageRequest.of(0, 5)`. Égalité départagée par `idClient`. Toutes les réservations comptent, quel que soit leur statut.

Nouveaux DTO : `ChiffreAffairesAgenceDTO`, `ClientTopReservationsDTO`.

## C. Tester avec Postman (captures d'écran)

1. Démarrer MySQL (port 3307) puis l'application. `ddl-auto=create` : la base est recréée à chaque démarrage.
2. Importer `docs/postman/AutoLoc.postman_collection.json` et l'environnement `local.postman_environment.json`.
3. Exécuter le dossier **12 - Jeu de données** (S1 à S11, dans l'ordre) : il crée 2 agences, 3 véhicules, 2 clients et 4 réservations avec contrat, dates relatives à aujourd'hui (J = aujourd'hui).
4. Exécuter les dossiers **13** (K1 à K3) et **14** (J1 à J4), requête par requête. Chaque requête a ses tests Postman ; prendre une capture montrant l'URL, le code 200, le JSON et l'onglet *Test Results*.
5. Alternative Swagger : `http://localhost:8081/swagger-ui.html`, tags *Contrats*, *Reservations*, *Agences*, *Vehicules*, *Clients*.

Jeu de données (contrat = nb de jours × tarif) :

| Réservation | Client | Véhicule (agence) | Période | Contrat |
|---|---|---|---|---|
| R1 | C1 | V1 (Tunis, CITADINE 50) | J+1 → J+3 | 100 |
| R2 | C1 | V1 | J+10 → J+15 | 250 |
| R3 | C1 | V2 (Tunis, CITADINE 60) | J+20 → J+25 | 300 |
| R4 | C2 | V3 (Sousse, SUV 120) | J+2 → J+4 | 240 |

Résultats attendus (base vide avant le jeu de données) :

| Requête | Résultat attendu |
|---|---|
| K1 (C1) | 3 contrats |
| K2 (C1, V1, J → J+20) | 2 réservations : R2 puis R1 |
| K3 (montant = 260) | Agence Tunis uniquement (300 > 260 ; Sousse max 240) |
| J1 (Tunis, CITADINE, J+2 → J+4) | V2 seulement (V1 chevauche R1) |
| J2 | Tunis = 650, Sousse = 240 |
| J3 (72 h) | contrat de R1 (fin J+3), pas celui de R4 (fin J+4) |
| J4 | C1 en tête avec 3 réservations, puis C2 avec 1 |
