# ComputeHive Frontend

Frontend Angular 21 standalone, organisé par feature (`service/`, `page/`, `model/`, `*-ui-module.service.ts`).

## Démarrage

Prérequis : Node.js compatible avec Angular 21, npm, backend Spring Boot disponible sur `http://localhost:8080`.

```bash
npm ci
npm start
```

Le proxy Angular `proxy.conf.json` transmet `/api` vers `http://localhost:8080`. Modifier cette cible si le backend écoute ailleurs.

## Build

```bash
npm run build
```

## Contrats REST vérifiés dans le backend fourni

- Auth : `/api/auth/csrf`, `/signup`, `/login`, `/logout`, `/me`.
- Dashboard : `/api/dashboard` (ADMIN), `/api/dashboard/me` (MEMBER), détails `/jobs/{id}` ou `/me/jobs/{id}`.
- Users : `/api/admin/users` (ADMIN), `PATCH /{id}/status`, `PATCH /{id}/diagnostics`.
- Jobs : `/api/jobs` GET/POST, `/{id}` GET/DELETE.
- Machines : `/api/machines` (ADMIN), `/api/machines/available` (utilisateur authentifié).
- Files : `/api/library` GET/POST/DELETE. Upload ZIP brut sur `/api/library/code/{name}` ou `/api/library/datasets/{name}`.
- Quotas : `/api/quotas` (ADMIN), `/api/quotas/me` (utilisateur authentifié).
- Diagnostics : `/api/diagnostics/jobs/{jobId}` GET et `/retry` POST. Pas de liste globale.
- Scheduling : pas de contrôleur REST public dans le backend livré ; les tentatives sont incluses dans les détails Dashboard de chaque job. L'écran Scheduling agrège ces détails.

## Notes

- Les comptes nouvellement inscrits doivent être approuvés par un ADMIN avant connexion (règle backend).
- Les jobs `CUSTOM` nécessitent un bundle code (codeFileId, entrypoint et datasets). Le formulaire simplifié ne propose que `MNIST_TRAIN` ; cela évite d'envoyer une requête CUSTOM incomplète.
- Les endpoints `/api/files/**` du backend sont réservés au protocole de téléchargement agent. La bibliothèque utilisateur est `/api/library/**`.
- Les pages ADMIN sont protégées côté Angular et restent contrôlées côté Spring Security.

## Docker / Nginx

Le `Dockerfile` construit l'application Angular puis sert le bundle navigateur avec Nginx. Le `nginx.conf` transmet `/api` au service Docker backend `app-main:8080`. Pour que la résolution DNS fonctionne, démarrez le conteneur frontend sur le même réseau Docker Compose que le service `app-main` (ou adaptez l'upstream Nginx).

La matrice détaillée des routes backend réellement présentes se trouve dans `BACKEND_API_MATRIX.md`.
