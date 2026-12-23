# Gestion des stages — Spring Boot (couche métier)

Application **Spring Boot / Maven** pour la gestion des stages et le suivi des étudiants (IIT).  
Ce dépôt contient **uniquement la couche métier** : modèle de domaine (`domain`) et services métier (`service`), sans couche web/REST ni persistance (pas de base de données, pas de données statiques).

## Objectif

Fournir les règles métier et les opérations principales autour du cycle de vie d'un stage : affectation, suivi (réunions, observations, avancements, livrables), gestion des candidatures/offres et consultation de statistiques.

## Fonctionnalités (couche métier)

- **Étudiant (`EtudiantService`)** : consulter les offres disponibles, postuler à une offre (création d'une candidature).
- **Enseignant (`EnseignantService`)** : planifier/annuler une réunion, saisir une observation (éventuellement liée à une réunion), ajouter une recommandation, consulter les stages suivis.
- **Administration (`AdministrateurService`)** : affecter un enseignant encadrant à un stage, consulter des statistiques (stages en cours, terminés, sans encadrant, total).
- **Stage (`StageService`)** : définir la période, ajouter un avancement/livrable, terminer ou annuler un stage.
- **Candidature (`CandidatureService`)** : accepter ou refuser une candidature (avec mise à jour du statut de l'offre/stage selon les règles).

Les règles sont portées par le domaine (ex. `Stage`, `RegleMetierException`) : contrôles de cohérence (période valide, stage actif/clôturé, pourcentage d'avancement 0–100, réunion passée non annulable, etc.).

## Stack technique

- Java 17
- Spring Boot 3.3.5 (`spring-boot-starter`)
- Maven (wrapper non inclus, Maven système requis)
- Tests : JUnit 5 / Spring Boot Test (`mvn test`)
- Docker / Docker Compose (build + exécution du jar)

## Structure du projet

```text
gestion-stages/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── README.md
└── src/
    ├── main/
    │   ├── java/tn/iit/stages/
    │   │   ├── GestionStagesApplication.java      # Point d'entrée Spring Boot
    │   │   ├── domain/                             # Modèle métier (entités + règles)
    │   │   │   ├── RegleMetierException.java
    │   │   │   ├── utilisateur/                    # Utilisateur, Etudiant, Enseignant, Administrateur
    │   │   │   ├── entreprise/                     # Entreprise
    │   │   │   ├── candidature/                    # OffreStage, Candidature, StatutOffre, StatutCandidature
    │   │   │   └── stage/                          # Stage, Reunion, Observation, Avancement, Livrable,
    │   │   │                                       # EtapeProgression, Recommandation, StatutStage
    │   │   └── service/                            # Services Spring (@Service)
    │   │       ├── EtudiantService.java
    │   │       ├── EnseignantService.java
    │   │       ├── AdministrateurService.java
    │   │       ├── StageService.java
    │   │       └── CandidatureService.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/tn/iit/stages/service/
            └── StageServiceTest.java               # Tests de la couche métier
```

## Modèle de domaine (aperçu)

- **Utilisateur** (abstrait) → `Etudiant`, `Enseignant`, `Administrateur`.
- **Entreprise** publie des `OffreStage`.
- **Candidature** relie un `Etudiant` à une `OffreStage` (statut de candidature/offre).
- **Stage** (agrégat central) relie `Etudiant`, `Entreprise` et éventuellement un `Enseignant` encadrant ; il contient par composition les éléments de suivi : `Reunion`, `Observation`, `Avancement`, `Livrable`, `EtapeProgression` (et `Recommandation`). Statut : `EN_ATTENTE_AFFECTATION`, `EN_COURS`, `TERMINE`, `ANNULE`.

## Prérequis

- JDK 17+
- Maven 3.9+ (ou utiliser Docker)

## Lancer les tests

```bash
mvn test
```

## Construire le projet

```bash
mvn clean package
```

## Exécution avec Docker

```bash
docker compose up --build
```

Le `Dockerfile` réalise un build Maven puis exécute le jar (`eclipse-temurin:17-jre-alpine`).  
*Note : le projet étant une librairie de couche métier (sans API web), l'exécution du jar démarre simplement le contexte Spring.*

## Branches

- `main` : branche principale.
- `feature/couche_métier` : développement de la couche métier.

## Auteurs / Contexte

Mini-projet académique — gestion des stages et suivi des étudiants (IIT).
