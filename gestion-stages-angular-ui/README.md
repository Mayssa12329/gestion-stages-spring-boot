# StagePilot — Frontend Angular (CSR)

Interface client **Angular 16** (Client-Side Rendering) connectée à l'API REST Spring Boot de gestion des stages.

---

## 1. Architecture & Principe DRY

```
src/app/
├── core/
│   ├── guards/          # AuthGuard (CanActivate + CanActivateChild) & GuestGuard
│   ├── interceptors/    # AuthInterceptor (JWT same-origin, 401 auto-logout, 403 redirect)
│   ├── models/          # Interfaces TypeScript alignées 1:1 sur les DTOs Spring Boot
│   └── services/
│       ├── api.service.ts        # Passerelle HTTP générique (GET/POST/PUT/PATCH/DELETE/upload/download)
│       ├── auth.service.ts       # Gestion session JWT, décodage exp, timer auto-déconnexion
│       └── stage-data.service.ts # État métier réactif synchronisé par rôle (aucune donnée mockée)
├── features/
│   ├── auth/            # Login & Register (étudiant)
│   ├── admin/           # Dashboard, Étudiants, Enseignants, Entreprises, Stages, Offres & Candidatures, Statistiques
│   ├── enseignant/      # Dashboard, Mes étudiants, Réunions, Observations & Recommandations, Validations & Livrables
│   └── etudiant/        # Dashboard, Mon stage (+ historique), Avancement & Étapes, Livrables (PDF/DOCX/Lien), Observations, Offres
├── layout/              # PortalLayoutComponent (navigation dynamique par rôle)
└── shared/              # Composants UI réutilisables (PageHeader, KpiCard, DataToolbar, StatusBadge, ConfirmDialog, etc.)
```

---

## 2. Sécurité Côté Frontend

| Mesure | Implémentation |
|---|---|
| **Stockage de session** | `sessionStorage` (nettoyé à la fermeture de l'onglet et purgé au logout) |
| **Validation JWT client** | Décodage base64url avec padding du claim `exp` + timer d'auto-logout |
| **Fuite de token impossible** | `AuthInterceptor` n'ajoute `Authorization: Bearer` qu'aux URLs `/api/` et `/auth/profil` |
| **Isolation des routes par rôle** | `AuthGuard` (`canActivate` + `canActivateChild`) sur `/admin`, `/enseignant`, `/etudiant` |
| **Protection XSS sur liens** | `ApiService.sanitizeExternalUrl()` rejette `javascript:` / `data:` |
| **Téléchargement sécurisé** | `ApiService.download()` récupère les PDF/DOCX en `Blob` avec en-tête `Bearer` (aucun token dans l'URL) |
| **En-têtes HTTP (Nginx)** | CSP, `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, `Referrer-Policy`, `Permissions-Policy` |

---

## 3. Commandes de Développement & Build

```bash
# Installer les dépendances
npm ci

# Démarrer en local (proxy automatique /api et /auth -> http://localhost:8080 via proxy.conf.json)
npm start

# Build production (utilisé dans le Dockerfile multi-stage)
npm run build -- --configuration production
```

## 4. Docker
Le `Dockerfile` utilise un build multi-stage (`node:20-alpine` → `nginx:1.27-alpine`) avec `nginx.conf` configuré en reverse proxy vers `http://app:8080`, compression gzip, `client_max_body_size 15M`, en-têtes de sécurité et `HEALTHCHECK` sur `/health`.
