# Structure du projet — Gestion des stages

> Document destiné aux développeurs qui reprennent ce dépôt.
> Périmètre couvert : **« Étudiant 3 : métier, persistance, intégration »**
> (entités JPA du cœur, services, repositories, Docker/Compose, tests de persistance).

---

## 1. Périmètre de cette partie

| Dans le périmètre ✅ | Hors périmètre ❌ (étapes suivantes) |
| --- | --- |
| Entités JPA du cœur (`entites`) | Couche web / REST / IHM |
| Services métier (`services`) | Sécurité applicative (Spring Security, JWT, sessions) |
| Authentification des acteurs (`Utilisateur.sAuthentifier`) | IHM / écrans de connexion |
| Persistance **PostgreSQL** (Docker + Compose) | Données statiques ou base en mémoire (volontairement absentes) |
| Tests de persistance / intégration (`mvn test`) | — |

Principe directeur : **les données vivent uniquement dans PostgreSQL**. Aucune base H2, aucune donnée codée en dur.

---

## 2. Architecture (multi-couches)

```text
┌─────────────────────┐   ┌──────────────────────┐   ┌───────────────────────┐   ┌──────────────┐
│  Controller (absent)│ → │  Service  @Service   │ → │ Repository (Spring    │ → │  PostgreSQL  │
│  (couche suivante)  │   │  @Transactional      │   │ Data JPA / Hibernate) │   │   (Docker)   │
└─────────────────────┘   └──────────────────────┘   └───────────────────────┘   └──────────────┘
                                     ↘  entites (entités JPA + règles métier)  ↙
```

- **`entites`** — entités JPA qui portent les règles métier (invariants, transitions d'état) + les énumérations.
- **`services`** — orchestration (`@Transactional`) : chargement, contrôles, mutations, persistance.
- **`repositories`** — interfaces `JpaRepository` (implémentations générées par Spring).
- **`exceptions`** — `RegleMetierException`, levée quand une règle métier est violée.
- La couche **Controller n'existe pas encore** : c'est le prolongement naturel de ce travail.

---

## 3. Arborescence commentée

```text
gestion-stages/
├── pom.xml                              # Dépendances Maven (Spring Boot 3.3.5, Data JPA, PostgreSQL, Test)
├── Dockerfile                           # Build Maven (multi-stage) + image JRE
├── docker-compose.yml                   # Services « db » (PostgreSQL 16) et « app »
├── docker/initdb/01-init.sql            # Crée la base « gestion_stages_test » au 1er démarrage
├── README.md                            # Démarrage rapide
├── STRUCTURE.md                         # ← ce document (architecture détaillée)
└── src/
    ├── main/
    │   ├── java/tn/iit/stages/
    │   │   ├── GestionStagesApplication.java   # Point d'entrée @SpringBootApplication
    │   │   ├── entites/                         # ── Couche domaine : entités JPA + enums (à plat)
    │   │   │   ├── Utilisateur.java             # abstrait (JOINED) → Etudiant, Enseignant, Administrateur
    │   │   │   ├── Entreprise.java
    │   │   │   ├── OffreStage.java · Candidature.java
    │   │   │   ├── Stage.java                   # agrégat central
    │   │   │   ├── Reunion.java · Observation.java · Recommandation.java
    │   │   │   ├── Avancement.java · Livrable.java · EtapeProgression.java
    │   │   │   └── StatutStage.java · StatutOffre.java · StatutCandidature.java   # énumérations
    │   │   ├── repositories/                    # ── Couche persistance : 8 repositories Spring Data JPA
    │   │   ├── services/                        # ── Couche application : 6 services @Transactional
    │   │   └── exceptions/                      # ── RegleMetierException (erreurs métier)
    │   └── resources/
    │       └── application.properties           # DataSource PostgreSQL + JPA (Hibernate)
    └── test/
        ├── java/tn/iit/stages/services/
        │   └── StageServiceTest.java            # Test de persistance / intégration
        └── resources/
            └── application.properties           # BDD PostgreSQL dédiée aux tests
```

Commande : les **entités sont regroupées « à plat »** dans `entites/` (entités + enums au même niveau), et les couches techniques sont des dossiers frères (`repositories`, `services`, `exceptions`). Le parcours du code est donc direct : toutes les entités se trouvent toujours au même endroit.

---

## 4. Modèle de domaine (entités JPA)

### 4.1 Vue d'ensemble des relations

```text
Utilisateur (abstrait, JOINED)
   ├── Etudiant        ──(1) soumet (0..*)── Candidature ──(0..*) vise (1)── OffreStage ──(0..*) publie (1)── Entreprise
   ├── Enseignant      ──(1) encadre (0..*)── Stage
   └── Administrateur

Stage (agrégat, propriétaire de ses composants par composition)
   ├── Reunion            (0..*)
   ├── Observation        (0..*) ──(0..*) Recommandation
   ├── Avancement         (0..*)
   ├── Livrable           (0..*)
   └── EtapeProgression   (0..*)

Stage ──(1) concerne (0..*)── Etudiant
Stage ──(1) accueilli par (0..*)── Entreprise
Stage ──(0..1) encadré par── Enseignant
```

### 4.2 Tableau récapitulatif

| Entité | Table | Rôle | Relations principales |
| --- | --- | --- | --- |
| `Utilisateur` (abstrait) | `utilisateur` | Base commune des acteurs (héritage `JOINED`) | — |
| `Etudiant` | `etudiant` | Stagiaire candidat/suivi | hérite `Utilisateur` |
| `Enseignant` | `enseignant` | Encadrant pédagogique | `1-N` `Stage` (inverse) |
| `Administrateur` | `administrateur` | Gestion pédagogique | hérite `Utilisateur` |
| `Entreprise` | `entreprise` | Structure d'accueil | — |
| `OffreStage` | `offre_stage` | Offre publiée | `N-1` `Entreprise`, `1-N` `Candidature` |
| `Candidature` | `candidature` | Dépôt d'un étudiant sur une offre | `N-1` `Etudiant`, `N-1` `OffreStage` |
| `Stage` | `stage` | **Agrégat central** | `N-1` `Etudiant`/`Entreprise`/`Enseignant`, `1-N` composants |
| `Reunion` | `reunion` | Réunion de suivi | `N-1` `Stage` |
| `Observation` | `observation` | Observation de l'encadrant | `N-1` `Stage`, `N-1` `Reunion`, `1-N` `Recommandation` |
| `Recommandation` | `recommandation` | Recommandation liée à une observation | `N-1` `Observation` |
| `Avancement` | `avancement` | Déclaration d'avancement | `N-1` `Stage` |
| `Livrable` | `livrable` | Dépôt de livrable | `N-1` `Stage` |
| `EtapeProgression` | `etape_progression` | Étape validable | `N-1` `Stage` |

### 4.3 Détail par entité

#### `Utilisateur` — `entites/Utilisateur.java`
Entité **abstraite**, stratégie d'héritage **`JOINED`** (une table par classe, reliées par la PK), `@DiscriminatorColumn` `type_utilisateur`.

| Champ | Type | Contrainte |
| --- | --- | --- |
| `id` | `Long` | `@Id` `@GeneratedValue(IDENTITY)` |
| `nom` | `String(50)` | non nul |
| `prenom` | `String(50)` | non nul |
| `email` | `String(100)` | non nul, **unique**, stocké en minuscules |
| `motDePasse` | `String(100)` (`mot_de_passe`) | non nul |

- Constructeur sans argument **`protected`** (requis par JPA) + constructeur métier `protected`.
- Méthode abstraite `getRole()` ; `getNomComplet()`.
- ✅ `sAuthentifier(String email, String motDePasse)` — vérifie que l'email (insensible à la casse) et le mot de passe correspondent ; **socle de l'authentification des acteurs** (voir `AuthentificationService`).

#### `Etudiant` — `entites/Etudiant.java`
Discriminant `ETUDIANT`. Champs propres : `filiere String(50)`, `niveau String(20)`. `getRole()` → `"ETUDIANT"`.

#### `Enseignant` — `entites/Enseignant.java`
Discriminant `ENSEIGNANT`. Champ propre : `specialite String(50)`.
Relation inverse `@OneToMany(mappedBy = "encadrant") List<Stage> stages` (pas de cascade : le `Stage` est le propriétaire).
Méthodes de synchronisation bidirectionnelle : `ajouterStage(stage)`, `retirerStage(stage)`.

#### `Administrateur` — `entites/Administrateur.java`
Discriminant `ADMIN`. Aucun champ propre.

#### `Entreprise` — `entites/Entreprise.java`
`nom String(100)` non nul, `adresse String(150)`, `secteur String(50)`, `contact String(100)`.

#### `OffreStage` — `entites/OffreStage.java`
`titre String(150)` non nul, `description String(500)`, `dateLimite LocalDate` non nul,
`@ManyToOne(LAZY)` `entreprise` non nul, `statut StatutOffre` (défaut `OUVERTE`),
`@OneToMany(mappedBy="offre", cascade=ALL) List<Candidature> candidatures`.
Règles : `estOuverte()` (statut ouvert **et** date limite non dépassée), `fermer()`, `ajouterCandidature()`.

#### `Candidature` — `entites/Candidature.java`
`dateCandidature LocalDate` (aujourd'hui), `@ManyToOne(LAZY)` `etudiant` et `offre` (non nuls),
`lienCV String(255)` non nul, `statut StatutCandidature` (défaut `EN_ATTENTE`).
Règles : `estEnAttente()`, `accepter()`, `refuser()` — refusées si la candidature est **déjà traitée**.

#### `Stage` — `entites/Stage.java`  ⭐ agrégat central
| Champ | Type | Contrainte |
| --- | --- | --- |
| `id` | `Long` | `@Id` `IDENTITY` |
| `sujet` | `String(150)` | non nul |
| `etudiant` | `Etudiant` | `@ManyToOne(LAZY)` non nul |
| `entreprise` | `Entreprise` | `@ManyToOne(LAZY)` non nul |
| `encadrant` | `Enseignant` | `@ManyToOne(LAZY)` **nullable** |
| `dateDebut` / `dateFin` | `LocalDate` | facultatives |
| `statut` | `StatutStage` | défaut `EN_ATTENTE_AFFECTATION` |

Collections **composées** (propriétaire de l'agrégat) : `reunions`, `observations`, `avancements`,
`livrables`, `etapes` — toutes en `@OneToMany(mappedBy="stage", cascade=ALL, orphanRemoval=true)`.

Méthodes métier : `affecterEnseignant(...)` (→ `EN_COURS`, gère la réciprocité avec `Enseignant`),
`definirPeriode(debut, fin)`, `estActif()`, `estCloture()`, `terminer()`, `annuler()`,
`ajouterReunion(...)`, `retirerReunion(...)`, `ajouterObservation(...)`, `ajouterAvancement(...)`,
`ajouterLivrable(...)`, `ajouterEtape(...)`.

#### `Reunion` — `entites/Reunion.java`
`@ManyToOne(LAZY)` `stage` non nul, `date LocalDateTime` (`date_reunion`) non nul, `lieu String(100)` non nul,
`compteRendu String(500)`. Règles : `estPassee()`, `reprogrammer(...)` (interdit sur une réunion passée), `setCompteRendu(...)`.

#### `Observation` — `entites/Observation.java`
`@ManyToOne(LAZY)` `stage` non nul, `texte String(500)` non nul, `date LocalDate` non nul,
`@ManyToOne(LAZY, cascade=PERSIST)` `reunion` (facultative — cf. §8.3),
`@OneToMany(mappedBy="observation", cascade=ALL, orphanRemoval=true) List<Recommandation> recommandations`.
Méthode `ajouterRecommandation(texte)`.

#### `Recommandation` — `entites/Recommandation.java`
`@ManyToOne(LAZY)` `observation` non nul, `texte String(300)` non nul, `date LocalDate` non nul.
Constructeur **package-private** (créée via `Observation.ajouterRecommandation`).

#### `Avancement` — `entites/Avancement.java`
`@ManyToOne(LAZY)` `stage` non nul, `description String(300)` non nul, `pourcentage int` non nul, `date LocalDate`.
Règle : `estValide()` → `0 ≤ pourcentage ≤ 100`.

#### `Livrable` — `entites/Livrable.java`
`@ManyToOne(LAZY)` `stage` non nul, `titre String(150)`, `lien String(300)`, `dateDepot LocalDate`.

#### `EtapeProgression` — `entites/EtapeProgression.java`
`@ManyToOne(LAZY)` `stage` non nul, `libelle String(150)`, `validee boolean`, `dateValidation LocalDate`.
Règle : `valider()` (interdit si déjà validée, date de validation automatique).

---

## 5. Énumérations

| Enum | Package | Valeurs |
| --- | --- | --- |
| `StatutStage` | `entites` | `EN_ATTENTE_AFFECTATION`, `EN_COURS`, `TERMINE`, `ANNULE` |
| `StatutOffre` | `entites` | `OUVERTE`, `FERMEE` |
| `StatutCandidature` | `entites` | `EN_ATTENTE`, `ACCEPTEE`, `REFUSEE` |

Toutes persistées en **chaîne** (`@Enumerated(EnumType.STRING)`) pour rester lisibles en base.

---

## 6. Repositories (Spring Data JPA)

Tous étendent `JpaRepository<Entité, Long>` (CRUD + pagination offerts gratuitement).

| Repository | Méthodes personnalisées |
| --- | --- |
| `UtilisateurRepository` | `findByEmail` (**authentification**), `existsByEmail` |
| `EtudiantRepository` | `findByEmail`, `findByFiliere` |
| `EnseignantRepository` | `findBySpecialite` |
| `AdministrateurRepository` | *(hérite uniquement du CRUD)* |
| `EntrepriseRepository` | `findBySecteur` |
| `OffreStageRepository` | `findByStatutAndDateLimiteGreaterThanEqual`, `findByEntrepriseId`, `findByNomEntreprise` (**JPQL**) |
| `CandidatureRepository` | `existsByEtudiantAndOffre`, `findByEtudiantId`, `countByStatut` |
| `StageRepository` | `findFirstByEtudiantAndStatutNotOrderByIdDesc`, `findByEncadrantId`, `existsByEtudiantAndStatutNotIn`, `countByStatut`, `countByEncadrantIsNullAndStatutIn`, `findSansEncadrant` (**JPQL**) |

Deux styles de requêtes cohabitent (cf. cours « Persistance avec Spring ») :
des **query methods** dérivées du nom, et des requêtes **JPQL** explicites via `@Query`.

---

## 7. Services métier (`@Service`, `@Transactional`)

> Convention transactionnelle : `@Transactional` au niveau **classe** ;
> les méthodes de **lecture** sont annotées `@Transactional(readOnly = true)`.

| Service | Dépendances | Rôle |
| --- | --- | --- |
| `EtudiantService` | `OffreStageRepository`, `StageRepository` | Parcours de l'étudiant stagiaire |
| `EnseignantService` | `StageRepository` | Suivi pédagogique par l'encadrant |
| `AdministrateurService` | `StageRepository` | Affectations + statistiques |
| `StageService` | *(aucune)* | Transitions du cycle de vie du `Stage` |
| `CandidatureService` | `CandidatureRepository`, `StageRepository` | Dépôt / validation des candidatures |
| `AuthentificationService` | `UtilisateurRepository` | Authentification des acteurs (email + mot de passe) |

### `EtudiantService`
- `consulterOffresOuvertes()` *(lecture)* — offres `OUVERTE` non expirées.
- `consulterStageActif(etudiant)` *(lecture)* — dernier stage non annulé, sinon `RegleMetierException`.
- `declarerAvancement(etudiant, description, pourcentage)` — ajoute un `Avancement`.
- `deposerLivrable(etudiant, titre, lien)` — ajoute un `Livrable`.
- `consulterObservations(etudiant)` *(lecture)*.

### `EnseignantService`
- `consulterEtudiantsAffectes(enseignant)` *(lecture)*.
- `planifierReunion`, `modifierReunion`, `annulerReunion`.
- `ajouterObservation(enseignant, stage, texte, reunion)`, `ajouterRecommandation(enseignant, observation, texte)`.
- `ajouterEtape(enseignant, stage, libelle)`, `validerEtape(enseignant, etape)`.
- Contrôle privé `verifierEncadrement(...)` : l'enseignant doit être l'encadrant **et** le stage non clôturé.

### `AdministrateurService`
- `affecterEnseignant(stage, enseignant)` — délègue à `Stage.affecterEnseignant(...)`.
- `consulterStatistiques()` *(lecture)* — renvoie un record `StatistiquesStages(enCours, termines, sansEncadrant, total)` calculé **en base**.

### `StageService`
Façade des transitions d'agrégat : `definirPeriode`, `ajouterAvancement`, `ajouterLivrable`, `terminerStage`, `annulerStage`.

### `CandidatureService`
- `postuler(etudiant, offre, lienCV)` — vérifie que l'offre est ouverte et qu'il n'y a pas de doublon.
- `validerCandidature(candidature)` — accepte la candidature **et crée le `Stage`** associé.
- `refuserCandidature(candidature)`.

### `AuthentificationService`
- `authentifier(email, motDePasse)` *(lecture)* — retrouve l'acteur par email (`UtilisateurRepository.findByEmail`), vérifie le mot de passe via `Utilisateur.sAuthentifier(...)`, et renvoie l'utilisateur (dont le `getRole()` indique l'acteur). Lève `RegleMetierException` (« Email ou mot de passe incorrect ») si l'email est inconnu ou le mot de passe erroné.
- Couvre le cas d'utilisation **« S'authentifier »**, commun à l'Administrateur, l'Enseignant encadrant et l'Étudiant stagiaire.

---

## 8. Conventions & bonnes pratiques JPA

Respecter ces conventions garantit la cohérence avec le reste du code.

### 8.1 Mapping
- Clés : `@Id` + `@GeneratedValue(strategy = GenerationType.IDENTITY)`.
- Associations : `@ManyToOne(fetch = FetchType.LAZY)` ; côté inverse `@OneToMany(mappedBy = ...)`.
- Collections **possédées** : `cascade = CascadeType.ALL, orphanRemoval = true`.
- Enums : `@Enumerated(EnumType.STRING)`.
- Toujours un **constructeur sans argument `protected`** pour JPA + un constructeur métier qui valide.
- Validation via les helpers `RegleMetierException.verifier(...)` / `obligatoire(...)` (jamais de `null` silencieux).

### 8.2 Transactions & « dirty checking » ⚠️ règle importante
Dans une transaction, une entité **gérée** (managed) est persistée **automatiquement** au commit.
**On n'appelle donc `save()` que pour une entité *nouvelle*.**

```java
Stage stage = stageRepository.findById(id).orElseThrow();   // entité GÉRÉE
stage.definirPeriode(dubut, fin);                            // aucune save() nécessaire ✅
// ❌ stageRepository.save(stage)  → déclenche un merge inutile
```

**Piège corrigé dans ce projet** : appeler `save(stage)` (⇒ `merge`) juste après avoir ajouté un
enfant (`stage.ajouterObservation(...)`) **remplace l'enfant par une copie managée** ; l'objet enfant
retourné par la méthode n'est alors plus celui présent dans la collection (les tests échouent sur des
contrôles d'identité). ⇒ **Jamais de `save()` sur une entité gérée après ajout d'un enfant.**

### 8.3 Référence à une entité sœur encore transiente
`Observation.reunion` porte `cascade = CascadeType.PERSIST` : elle peut pointer vers une `Reunion`
créée dans la **même transaction**. Sans cette cascade, Hibernate lève
`TransientPropertyValueException` au flush.

---

## 9. Configuration & intégration

### 9.1 `application.properties` (principal)
```properties
spring.datasource.url=${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/gestion_stages}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME:stages}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD:stages}
spring.jpa.hibernate.ddl-auto=update
```
URL/utilisateur/mot de passe sont **paramétrables par variables d'environnement** (avec valeurs par défaut).
`ddl-auto=update` en dev ; en test le schéma est recréé (`create-drop`).

### 9.2 `application.properties` (test)
Pointe sur une base **dédiée** `gestion_stages_test` (créée par `docker/initdb/01-init.sql`), port par défaut `5432`.

### 9.3 Docker
- `docker-compose.yml` : service `db` (PostgreSQL 16 + `healthcheck`) et service `app` (`depends_on: service_healthy`).
- `Dockerfile` : build Maven multi-stage → image `eclipse-temurin:17-jre-alpine`.

---

## 10. Comment lancer / tester

```bash
# 1) Base PostgreSQL (crée aussi la base de test au 1er démarrage)
docker compose up -d db

# 2) Tests de persistance
mvn test

# 3) Build complet
mvn clean package

# 4) (Option) Application + base via Docker
docker compose up --build
```

---

## 11. Correspondance avec les diagrammes fournis

### 11.1 Cas d'utilisation → implémentation

| Cas d'utilisation (diagramme) | Implémentation |
| --- | --- |
| S'authentifier | `AuthentificationService.authentifier` + `Utilisateur.sAuthentifier` (+ `UtilisateurRepository.findByEmail`) |
| Administrateur · Gérer les étudiants / enseignants / entreprises / offres | CRUD via les `*Repository` (pas encore de service dédié) |
| Administrateur · Affecter un enseignant à un étudiant | `AdministrateurService.affecterEnseignant` |
| Administrateur · Consulter les stages et les statistiques | `AdministrateurService.consulterStatistiques` + `StageRepository` |
| Administrateur · Valider une candidature « include » Créer un stage | `CandidatureService.validerCandidature` |
| Enseignant · Consulter les étudiants affectés | `EnseignantService.consulterEtudiantsAffectes` |
| Enseignant · Gérer les réunions de suivi | `EnseignantService.planifierReunion` / `modifierReunion` / `annulerReunion` |
| Enseignant · Ajouter une observation « extend » Ajouter une recommandation | `EnseignantService.ajouterObservation` / `ajouterRecommandation` |
| Enseignant · Valider une étape de progression | `EnseignantService.ajouterEtape` / `validerEtape` |
| Étudiant · Consulter les offres | `EtudiantService.consulterOffresOuvertes` |
| Étudiant · Postuler à une offre | `CandidatureService.postuler` |
| Étudiant · Suivre ses candidatures | `CandidatureRepository.findByEtudiantId` (à exposer dans un service) |
| Étudiant · Consulter son stage | `EtudiantService.consulterStageActif` |
| Étudiant · Déclarer l'avancement « include » Déposer un livrable | `EtudiantService.declarerAvancement` / `deposerLivrable` |
| Étudiant · Consulter les observations | `EtudiantService.consulterObservations` |

### 11.2 Diagramme de classes → code
Le diagramme de classes répartit les opérations sur les entités. Dans le code, elles sont **réparties en deux** :
- **règles & transitions d'état** → dans les entités du `entites` (ex. `Stage.terminer()`, `Candidature.accepter()`) ;
- **orchestration & persistance** → dans les `services` (ex. `EtudiantService.declarerAvancement`, `EnseignantService.planifierReunion`).
L'authentification suit exactement ce schéma : règle dans `Utilisateur.sAuthentifier(...)`, orchestration dans `AuthentificationService.authentifier(...)`.
Cette séparation (domaine riche + services applicatifs) est conforme au cours « Architectures logicielles ».

---

## 12. Guide de contribution

### Ajouter une entité
1. Créer la classe dans `entites/`, annotée `@Entity @Table`.
2. `@Id` + `@GeneratedValue(IDENTITY)`, constructeur `protected` vide + constructeur métier validant.
3. Déclarer les associations (`@ManyToOne(LAZY)` ; `@OneToMany(mappedBy=..., cascade=ALL, orphanRemoval=true)` si composée).
4. Créer le `<Nom>Repository extends JpaRepository<...>` dans `repositories/`.
5. Si la persistance doit être testée : ajouter un cas dans `StageServiceTest` (ou un nouveau test).

### Ajouter une requête
- **Query method** : nommer la méthode selon la convention Spring (`findByXxx`, `countByXxx`, `existsByXxx`).
- **Requête complexe** : `@Query` en **JPQL** (`select e from Entite e where ...`).

### Ajouter un service
- `@Service` + `@Transactional` au niveau classe, `readOnly = true` sur les lectures.
- Injecter les repositories par **constructeur**.
- Ne pas appeler `save()` sur une entité gérée (cf. §8.2).

### Erreurs fréquentes à connaître
| Symptôme | Cause probable | Solution |
| --- | --- | --- |
| `TransientPropertyValueException` au flush | référence à une entité sœur non persistée sans cascade | ajouter `cascade = PERSIST` sur l'association (§8.3) |
| Enfant retourné ≠ enfant dans la collection | `save()` (merge) après ajout d'un enfant | supprimer le `save()`, laisser le dirty checking (§8.2) |
| `LazyInitializationException` | accès à une association `LAZY` hors transaction | exécuter le code dans une méthode `@Transactional`, ou adapter le fetch |
| `RegleMetierException` | règle métier non respectée | comportement attendu : vérifier l'ordre des opérations |

---

## 13. Limites & prochaines étapes

- **Couche web absente** : ajouter des `@RestController` (ou une IHM) au-dessus des `services`, + gestion centralisée des erreurs (`RegleMetierException` → HTTP 400).
- **Sécurité applicative** à renforcer : mots de passe hachés (BCrypt), Spring Security, sessions/JWT (l'authentification `Utilisateur.sAuthentifier` est fournie).
- **CRUD administratif** (étudiants, enseignants, entreprises, offres) à exposer via des services dédiés.
- **Migrations de schéma** : remplacer `ddl-auto=update` par Flyway/Liquibase en production.
