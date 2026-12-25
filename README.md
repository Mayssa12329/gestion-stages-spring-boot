# Gestion des stages — Spring Boot (couche métier + persistance)

Application **Spring Boot / Maven** pour la gestion des stages et le suivi des étudiants (IIT).
Ce dépôt contient la **couche métier** (`entites`, `services`), sa **persistance** (`repositories` + Spring Data JPA / Hibernate) sur une base **PostgreSQL**, ainsi qu'une **API REST minimale d'authentification** sécurisée par **JWT** (mode stateless). Aucune base en mémoire et aucune donnée statique : les données vivent dans PostgreSQL.

> 📘 **Développeurs :** l'architecture détaillée (rôle des packages, description de chaque entité JPA, conventions, bonnes pratiques et guide de contribution) est décrite dans [STRUCTURE.md](STRUCTURE.md).

## Objectif

Fournir les règles métier et les opérations principales autour du cycle de vie d'un stage : affectation, suivi (réunions, observations, avancements, livrables), gestion des candidatures/offres et consultation de statistiques — le tout persisté en base de données.

## Architecture (multi-couches)

```text
Controller (REST auth)  →  Service (@Service)  →  Repository (Spring Data JPA)  →  PostgreSQL
                                  ↑
                          securite (JWT, filtre, configuration)
```

- **`entites`** : entités JPA du cœur métier portant les règles (+ les énumérations `StatutStage`, `StatutOffre`, `StatutCandidature`).
- **`repositories`** : interfaces `JpaRepository` (implémentations générées par Spring).
- **`services`** : services métier `@Transactional` orchestrant le domaine et la persistance.
- **`securite`** : sécurité **JWT stateless** (`JwtService`, `JwtAuthenticationFilter`, `SecuriteConfig`).
- **`controleurs`** : API REST minimale (`AuthentificationController`) et gestion centralisée des erreurs (`GestionnaireExceptions`).
- **`dto`** : objets d'échange de l'API (`DemandeAuthentification`, `ReponseAuthentification`).
- **`exceptions`** : `RegleMetierException`, levée lorsqu'une règle métier est violée.

## Fonctionnalités (couche métier)

- **Étudiant (`EtudiantService`)** : consulter les offres ouvertes, suivre son stage actif, déclarer un avancement, déposer un livrable, consulter les observations.
- **Enseignant (`EnseignantService`)** : planifier/modifier/annuler une réunion, saisir une observation (éventuellement liée à une réunion), ajouter une recommandation, gérer les étapes de progression.
- **Administration (`AdministrateurService`)** : affecter un enseignant encadrant, consulter les statistiques (stages en cours, terminés, sans encadrant, total) calculées en base.
- **Stage (`StageService`)** : définir la période, ajouter un avancement/un livrable, terminer ou annuler un stage.
- **Candidature (`CandidatureService`)** : postuler à une offre, accepter ou refuser une candidature (création du stage à l'acceptation).

Les règles sont portées par le domaine (ex. `Stage`, `RegleMetierException`) : contrôles de cohérence (période valide, stage actif/clôturé, pourcentage d'avancement 0–100, réunion passée non annulable, etc.).

## Authentification des acteurs ✅

L'authentification est **implémentée** pour **tous les acteurs** (Administrateur, Enseignant encadrant, Étudiant stagiaire), conformément au cas d'utilisation « S'authentifier » et à la méthode `Utilisateur.sAuthentifier(email, motDePasse)` du diagramme de classes.

- `UtilisateurRepository.findByEmail(email)` retrouve l'acteur par son email ;
- `AuthentificationService.authentifier(email, motDePasse)` orchestre le contrôle et renvoie l'utilisateur, ou lève `RegleMetierException` (« Email ou mot de passe incorrect ») ;
- le mot de passe est vérifié via `PasswordEncoder.matches` (hachage **BCrypt**, jamais stocké en clair).

```java
Utilisateur acteur = authentificationService.authentifier("mayssa@iit.tn", "secret");
String role = acteur.getRole(); // "Etudiant", "Enseignant" ou "Administrateur"
```

## Sécurité — JWT stateless (adapté à un front CSR) 🔐

L'API REST d'authentification est protégée par **Spring Security** en mode **stateless** (jeton **JWT**) : aucune session n'est créée côté serveur, ce qui convient à un front **CSR** (Angular / React) qui envoie l'en-tête `Authorization: Bearer <token>`.

- **`SecuriteConfig`** : `SessionCreationPolicy.STATELESS` (pas de session serveur), CSRF désactivé (inutile pour une API sans cookie), seule `/auth/login` est publique, tout le reste exige un JWT valide, mots de passe hachés en **BCrypt**. Une requête non authentifiée renvoie **401**, un utilisateur authentifié au rôle insuffisant **403**. L'**autorisation par rôle** est déjà branchée sur la convention d'URL `/admin/**` (ADMIN), `/enseignant/**` (ENSEIGNANT), `/etudiant/**` (ETUDIANT).
- **`GestionnaireErreursSecurite`** : renvoie les erreurs de sécurité en JSON (`{"erreur":"..."}`), cohérent avec le reste de l'API : **401** (jeton absent/invalide) et **403** (rôle insuffisant).
- **`JwtService`** : génère (sujet = email, `role`) et valide les jetons signés en **HMAC-SHA** (`jjwt`).
- **`JwtAuthenticationFilter`** : lit l'en-tête `Authorization`, valide le jeton et place l'utilisateur authentifié dans le contexte de sécurité.
- **`AuthentificationController`** : `POST /auth/login` (public) renvoie `{ "token": "...", "role": "..." }` ; `GET /auth/profil` (protégé) renvoie l'email et le rôle lus dans le jeton.
- **Validation des entrées** : les identifiants de connexion sont vérifiés (`@Valid`, `@NotBlank`, `@Email`) ; entrée invalide → **400**, identifiants erronés → **401**, accès interdit → **403**.

```bash
# 1) Connexion → jeton
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"mayssa@iit.tn","motDePasse":"secret"}'
# → {"token":"eyJhbGciOiJIUzI1NiJ9...","role":"ETUDIANT"}

# 2) Vérifier le jeton sur un endpoint protégé
curl http://localhost:8080/auth/profil -H "Authorization: Bearer <token>"
# → {"email":"mayssa@iit.tn","role":"ETUDIANT"}

# 3) Sans jeton → 401
curl -i http://localhost:8080/auth/profil
# → HTTP/1.1 401 Unauthorized
```

> Répartition des rôles (portés par le jeton `role`, exposés en `ROLE_*`) : `ADMIN`, `ENSEIGNANT`, `ETUDIANT`. Les règles d'autorisation sont **déjà en place** : tout contrôleur mappé sous `/admin/**`, `/enseignant/**` ou `/etudiant/**` est automatiquement réservé au rôle correspondant (sinon, un utilisateur authentifié mais de mauvais rôle reçoit **403**).

Configuration (`application.properties`) :

```properties
securite.jwt.secret=${SECURITE_JWT_SECRET:dev-secret-a-changer-...}   # clé HMAC (≥ 32 caractères)
securite.jwt.expiration-ms=${SECURITE_JWT_EXPIRATION_MS:3600000}      # 1 h
```

> **Bonnes pratiques OWASP appliquées (et périmètre).**
> - *Injection SQL* : **aucune** requête concaténée ; tout passe par des requêtes dérivées Spring Data ou du **JPQL paramétré** (`@Query("... :param")`), donc neutralisée par les *bind parameters*.
> - *Password Storage* : mots de passe hachés avec **BCrypt** (jamais en clair) ;
> - *CSRF* : non applicable ici, l'API est sans cookie de session (jeton porteur). Avec un front **SSR** (Thymeleaf + cookie de session), il faudrait au contraire laisser CSRF **activé** et garder des sessions.
> - *Transport* : en production, servir l'API en **HTTPS** et surcharger `SECURITE_JWT_SECRET` par une clé secrète robuste.
>
> Tout ce qui dépasse ce périmètre (refresh tokens, révocation, HTTPS, rôles fins par endpoint) n'est **pas** implémenté — choix volontaire de simplicité pour un mini-projet.
>
> Références OWASP : [Top 10](https://owasp.org/www-project-top-ten/) · [Cheat Sheet Series](https://cheatsheetseries.owasp.org/) · [SQL Injection Prevention](https://cheatsheetseries.owasp.org/cheatsheets/SQL_Injection_Prevention_Cheat_Sheet.html) · [Password Storage](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html) · [CSRF Prevention](https://cheatsheetseries.owasp.org/cheatsheets/Cross-Site_Request_Forgery_Prevention_Cheat_Sheet.html) · [JWT for Java](https://cheatsheetseries.owasp.org/cheatsheets/JSON_Web_Token_for_Java_Cheat_Sheet.html)

## Stack technique

- Java 17
- Spring Boot 3.3.5
  - `spring-boot-starter-web` (API REST)
  - `spring-boot-starter-validation` (validation des entrées)
  - `spring-boot-starter-data-jpa` (JPA + Hibernate)
  - `spring-boot-starter-security` (authentification, filtre)
  - `io.jsonwebtoken:jjwt` 0.12.6 (jetons JWT)
  - driver `org.postgresql:postgresql`
- Maven 3.9+
- PostgreSQL 16 (via Docker Compose)
- Tests : JUnit 5 / AssertJ / Spring Boot Test (`mvn test`)

## Structure du projet

```text
gestion-stages/
├── pom.xml
├── Dockerfile                       # Build Maven + exécution du jar
├── docker-compose.yml               # Services « db » (PostgreSQL) et « app »
├── docker/initdb/01-init.sql        # Création de la base de tests au 1er démarrage
├── README.md
└── src/
    ├── main/
    │   ├── java/tn/iit/stages/
    │   │   ├── GestionStagesApplication.java      # Point d'entrée Spring Boot
    │   │   ├── entites/                            # Entités JPA + enums (à plat)
    │   │   │   ├── Utilisateur.java                # abstrait (JOINED) → Etudiant, Enseignant, Administrateur
    │   │   │   ├── Entreprise.java
    │   │   │   ├── OffreStage.java · Candidature.java
    │   │   │   ├── Stage.java                      # agrégat central
    │   │   │   ├── Reunion.java · Observation.java · Recommandation.java
    │   │   │   ├── Avancement.java · Livrable.java · EtapeProgression.java
    │   │   │   └── StatutStage.java · StatutOffre.java · StatutCandidature.java
    │   │   ├── repositories/                       # Repositories Spring Data JPA
    │   │   │   ├── UtilisateurRepository.java      # findByEmail (authentification)
    │   │   │   ├── EtudiantRepository.java
    │   │   │   ├── EnseignantRepository.java
    │   │   │   ├── AdministrateurRepository.java
    │   │   │   ├── EntrepriseRepository.java
    │   │   │   ├── OffreStageRepository.java
    │   │   │   ├── CandidatureRepository.java
    │   │   │   └── StageRepository.java
    │   │   ├── services/                           # Services Spring (@Service, @Transactional)
    │   │   │   ├── EtudiantService.java
    │   │   │   ├── EnseignantService.java
    │   │   │   ├── AdministrateurService.java
    │   │   │   ├── StageService.java
    │   │   │   ├── CandidatureService.java
    │   │   │   └── AuthentificationService.java    # authentifier(email, mot de passe) + BCrypt
    │   │   ├── securite/                           # Sécurité JWT stateless
    │   │   │   ├── JwtService.java                 # génération / validation des jetons
    │   │   │   ├── JwtAuthenticationFilter.java    # lit « Authorization: Bearer »
    │   │   │   ├── GestionnaireErreursSecurite.java # erreurs 401 / 403 en JSON
    │   │   │   └── SecuriteConfig.java             # SecurityFilterChain (STATELESS, BCrypt)
    │   │   ├── controleurs/                         # API REST minimale
    │   │   │   ├── AuthentificationController.java # POST /auth/login, GET /auth/profil
    │   │   │   └── GestionnaireExceptions.java     # erreurs → HTTP 400 / 401
    │   │   ├── dto/                                 # Objets d'échange de l'API
    │   │   │   ├── DemandeAuthentification.java    # validé (@NotBlank, @Email)
    │   │   │   ├── ReponseAuthentification.java
    │   │   │   └── ReponseProfil.java
    │   │   └── exceptions/                         # RegleMetierException (erreurs métier)
    │   └── resources/
    │       └── application.properties              # DataSource PostgreSQL + JPA + securite.jwt.*
    └── test/
        ├── java/tn/iit/stages/
        │   ├── services/
        │   │   ├── StageServiceTest.java           # Test de persistance / intégration
        │   │   └── AuthentificationServiceTest.java # Authentification métier + BCrypt
        │   └── securite/
        │       └── SecuriteAuthentificationTest.java # Sécurité JWT (MockMvc) : 200/400/401/403
        └── resources/
            └── application.properties              # Base PostgreSQL dédiée aux tests
```

## Modèle de domaine (aperçu)

- **Utilisateur** (abstrait, héritage JPA `JOINED`) → `Etudiant`, `Enseignant`, `Administrateur`.
- **Entreprise** publie des `OffreStage`.
- **Candidature** relie un `Etudiant` à une `OffreStage` (statut de candidature/offre).
- **Stage** (agrégat central) relie `Etudiant`, `Entreprise` et éventuellement un `Enseignant` encadrant ; il contient par composition (`cascade = ALL`, `orphanRemoval`) ses éléments de suivi : `Reunion`, `Observation`, `Avancement`, `Livrable`, `EtapeProgression` (et `Recommandation`). Statut : `EN_ATTENTE_AFFECTATION`, `EN_COURS`, `TERMINE`, `ANNULE`.

Conventions JPA utilisées : clés `@GeneratedValue(strategy = IDENTITY)`, relations `@ManyToOne(fetch = LAZY)`, énumérations persistées en chaîne (`@Enumerated(EnumType.STRING)`) et requêtes dérivées du nom de méthode ou JPQL (`@Query`).

## Prérequis

- JDK 17+
- Maven 3.9+ (ou utiliser Docker)
- PostgreSQL 16 accessible (le plus simple : le service `db` de `docker compose`)

## Lancer les tests

Les tests de persistance s'exécutent sur la base PostgreSQL `gestion_stages_test`.
Démarrez d'abord la base (elle crée automatiquement la base de tests via `docker/initdb/01-init.sql`) puis lancez les tests :

```bash
docker compose up -d db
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

Le `docker-compose.yml` démarre PostgreSQL (`db`, avec `healthcheck`) puis l'application (`app`, qui ne démarre qu'une fois la base prête). Le `Dockerfile` réalise un build Maven puis exécute le jar (`eclipse-temurin:17-jre-alpine`).
*Note : l'application expose une API REST minimale (`POST /auth/login` pour obtenir un JWT) ; le reste de la couche métier est appelé depuis les services.*

## Branches

- `main` : branche principale.
- `feature/couche_métier` : développement de la couche métier.

## Documentation

| Document | Contenu |
| --- | --- |
| [README.md](README.md) | Présentation, architecture, fonctionnalités, prérequis et démarrage rapide (ce fichier). |
| [STRUCTURE.md](STRUCTURE.md) | Architecture détaillée pour les développeurs : arborescence commentée, description **entité par entité**, énumérations, repositories/services, conventions JPA, guide de contribution et correspondance avec les diagrammes. |

Rappel des packages du code (`src/main/java/tn/iit/stages/`) : `entites/` (entités JPA + enums), `repositories/`, `services/`, `securite/` (JWT), `controleurs/` (API REST), `dto/`, `exceptions/`.

## Auteurs / Contexte

Mini-projet académique — gestion des stages et suivi des étudiants (IIT).
