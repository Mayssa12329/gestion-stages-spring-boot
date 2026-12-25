# API REST

## Lancer (Docker requis)
    docker compose up -d db
    mvn test
    mvn spring-boot:run "-Dspring-boot.run.profiles=demo"

Swagger : http://localhost:8080/swagger-ui.html
Compte de démonstration : `sara@iit.tn` / `demo123`

## Endpoints

| Méthode | URL | Corps JSON |
|---|---|---|
| POST | `/api/auth/login` | `{"email","motDePasse"}` |
| GET, POST | `/api/etudiants` | `{"nom","prenom","email","motDePasse","filiere","niveau"}` |
| GET, PUT, DELETE | `/api/etudiants/{id}` | PUT : motDePasse facultatif |
| GET, POST | `/api/enseignants` | `{"nom","prenom","email","motDePasse","specialite"}` |
| GET, PUT, DELETE | `/api/enseignants/{id}` | |
| GET | `/api/enseignants/{id}/etudiants` | |
| GET, POST | `/api/entreprises` | `{"nom","adresse","secteur","contact"}` |
| GET, PUT, DELETE | `/api/entreprises/{id}` | |
| GET, POST | `/api/stages` (`?etudiantId=`) | `{"sujet","etudiantId","entrepriseId","dateDebut","dateFin"}` |
| GET, PUT, DELETE | `/api/stages/{id}` | |
| PUT | `/api/stages/{id}/encadrant` | `{"enseignantId"}` (passe le stage EN_COURS) |
| PATCH | `/api/stages/{id}/statut` | `{"statut":"TERMINE"}` ou `ANNULE` |
| GET | `/api/stages/statistiques` | |
| GET, POST | `/api/stages/{id}/reunions` | `{"date":"2027-02-05T10:00:00","lieu","compteRendu"}` |
| PUT, DELETE | `/api/reunions/{id}` | |
| GET, POST | `/api/stages/{id}/observations` | `{"texte","reunionId"}` |
| PUT, DELETE | `/api/observations/{id}` | |
| POST | `/api/observations/{id}/recommandations` | `{"texte"}` |
| DELETE | `/api/observations/{id}/recommandations/{idRec}` | |
| GET, POST | `/api/stages/{id}/avancements` | `{"description","pourcentage"}` |
| PUT, DELETE | `/api/avancements/{id}` | |
| GET, POST | `/api/stages/{id}/livrables` | `{"titre","lien"}` |
| PUT, DELETE | `/api/livrables/{id}` | |
| GET, POST | `/api/stages/{id}/etapes` | `{"libelle"}` |
| PUT, DELETE | `/api/etapes/{id}` | |
| PATCH | `/api/etapes/{id}/validation` | |
| GET, POST | `/api/offres` | `{"titre","description","dateLimite","entrepriseId"}` |
| GET, PUT, DELETE | `/api/offres/{id}` | |
| PATCH | `/api/offres/{id}/fermeture` | |
| GET, POST | `/api/candidatures` (`?etudiantId=`) | `{"etudiantId","offreId","lienCV"}` |
| PATCH | `/api/candidatures/{id}/validation` (crée le stage) et `/refus` | |

Erreurs : 400 (données invalides), 401 (connexion), 404 (introuvable), 409 (règle métier).

## Limite
La connexion vérifie l'identité, mais **aucun endpoint n'est protégé** (pas de Spring Security).

## Changements dans la couche métier (à valider avec Mayssa)
- Méthodes ajoutées dans `Stage`, `Observation`, `Avancement`, `Livrable`, `EtapeProgression`, `OffreStage`
  pour permettre la modification et la suppression.
- Repositories ajoutés pour les éléments de suivi ; une méthode ajoutée dans `StageRepository`
  et `CandidatureRepository`.
- `Dockerfile` : tests ignorés pendant le build (PostgreSQL n'y est pas accessible).
- `docker-compose.yml` : port 8080 publié.
