# Gestion des stages — Couche métier (Spring Boot + Maven)

Ce module contient uniquement la **couche métier** (`domain` et `service`) développée avec Spring Boot et Maven, sans données statiques ni couches persistance/web/REST.

## Structure

- `src/main/java/tn/iit/stages/GestionStagesApplication.java` : point d'entrée Spring Boot
- `src/main/java/tn/iit/stages/domain/` : entités et règles métier (`utilisateur`, `entreprise`, `stage`, `candidature`, `RegleMetierException`)
- `src/main/java/tn/iit/stages/service/` : services Spring (`EtudiantService`, `EnseignantService`, `AdministrateurService`, `StageService`, `CandidatureService`)
- `src/test/java/tn/iit/stages/service/` : tests unitaires et d'intégration de la couche métier

## Exécution des tests

```bash
mvn test
```
