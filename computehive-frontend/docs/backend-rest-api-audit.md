# ComputeHive — audit du contrat REST (archive backend du 27/12/2026)

Ce document décrit les contrôleurs présents dans l'archive backend examinée. Les routes `/internal/**` et les routes de stockage réservées aux agents ne doivent pas être appelées directement par le navigateur.

## Authentification et compte

| Méthode | Route | Accès / usage |
|---|---|---|
| GET | `/api/auth/csrf` | Public — initialise le cookie CSRF |
| POST | `/api/auth/signup` | Public — inscription |
| POST | `/api/auth/login` | Public — connexion, session cookie |
| GET | `/api/auth/me` | Session — utilisateur courant |
| POST | `/api/auth/logout` | Session + CSRF — déconnexion |
| GET | `/api/admin/users` | ADMIN — liste, filtre `?status=` |
| GET | `/api/admin/users/{userId}` | ADMIN — détail |
| PATCH | `/api/admin/users/{userId}/status` | ADMIN — action de statut |
| PATCH | `/api/admin/users/{userId}/diagnostics` | ADMIN — autorisation diagnostics |

Le frontend doit envoyer les cookies (`withCredentials: true`) et conserver le flux CSRF avant les opérations mutantes.

## Jobs et entraînements

| Méthode | Route | Accès / usage |
|---|---|---|
| GET | `/api/jobs` | Session — MEMBER limité à ses jobs; ADMIN peut filtrer `status` et `owner` |
| POST | `/api/jobs` | Session — soumission d'un job |
| GET | `/api/jobs/{id}` | Propriétaire ou ADMIN — détail du job |
| DELETE | `/api/jobs/{id}` | Propriétaire ou ADMIN — annulation |
| GET | `/api/jobs/{id}/result` | Propriétaire ou ADMIN — téléchargement du résultat binaire |

La soumission CUSTOM référence les archives déjà importées : `code.codeFileId`, `code.entrypoint`, `code.datasetFileIds`, et `code.config`. Le serveur vérifie que l'utilisateur possède les fichiers et que l'entrypoint figure dans l'archive de code.

**Résultat d'entraînement :** `JobInfo.result` contient `key`, `sha256`, `sizeBytes`. Le téléchargement passe par `/api/jobs/{id}/result`, pas par `/api/files/{key}`. Le contrôleur renvoie `application/octet-stream`, un nom `result-{jobId}.bin` et `X-File-Sha256`. Le résultat n'est téléchargeable que si `result` existe (normalement après publication réussie par l'agent). L'archive ne définit pas de format métier universel (ONNX, PT, ZIP, etc.) pour ce `.bin`.

## Dashboard et historique de scheduling

| Méthode | Route | Accès / usage |
|---|---|---|
| GET | `/api/dashboard` | ADMIN — snapshot global, machines, jobs, quotas/ranking |
| GET | `/api/dashboard/me` | Session — snapshot strictement personnel |
| GET | `/api/dashboard/jobs/{id}` | ADMIN — job + tentatives de scheduling |
| GET | `/api/dashboard/me/jobs/{id}` | Propriétaire — job + tentatives de scheduling |

Il n'existe **pas** de contrôleur REST public `/api/scheduling` dans cette archive. Le frontend doit donc utiliser les endpoints de détail Dashboard ci-dessus pour afficher les tentatives. `JobDetails` expose `attempts`, `attemptsAvailable`; chaque tentative inclut notamment `status`, `createdAt`, `endedAt`, `endReason`, `logTail`.

## Machines, quotas, bibliothèque et diagnostics

| Méthode | Route | Accès / usage |
|---|---|---|
| GET | `/api/machines` | ADMIN — toutes les machines |
| GET | `/api/machines/available` | Session — machines disponibles |
| GET | `/api/machines/{id}` | ADMIN — détail machine |
| GET | `/api/quotas` | ADMIN — classement des consommations |
| GET | `/api/quotas/me` | Session — consommation personnelle |
| GET | `/api/quotas/{userId}` | ADMIN — consommation d'un utilisateur |
| POST | `/api/library/{kind}/{name}` | Session — upload ZIP brut; `kind=code` ou `datasets` |
| GET | `/api/library` | Session — liste personnelle, filtre `?kind=CODE|DATASET` |
| GET | `/api/library/{id}` | Session — métadonnées d'un fichier |
| DELETE | `/api/library/{id}` | Session — suppression d'un fichier |
| GET | `/api/diagnostics/jobs/{jobId}` | Propriétaire avec diagnostics activés, ou ADMIN |
| POST | `/api/diagnostics/jobs/{jobId}/retry` | Même règle — relancer le diagnostic |

L'upload de la bibliothèque n'est **pas multipart/form-data** : le corps HTTP est directement le contenu ZIP (`Content-Type: application/zip`). Le endpoint `/api/files/{key}` est un endpoint de transfert agent (authentification propre au stockage), pas un endpoint de téléchargement utilisateur. Ne pas le relier à un bouton de téléchargement de la bibliothèque sans ajouter un endpoint utilisateur sécurisé.

## API internes / agents — ne pas exposer au frontend

- `/internal/jobs`: création et mises à jour de statut/progression/checkpoint par les composants internes.
- `/internal/machines`: enregistrement, heartbeat, réservation, libération, état des machines.
- `/internal/scheduling`: tentative courante et historique par job.
- `/internal/quotas`: priorité, usage et ranking internes.
- `/api/checkpoints/**`: transfert de checkpoints agent.
- `/api/files/{key}`: transfert de fichiers agent avec support Range et empreinte SHA-256.

## Points d'attention relevés

1. Les résultats sont disponibles via une route sécurisée `/api/jobs/{id}/result`; le frontend fourni avait le listing et le détail des jobs, mais n'appelait pas cette route.
2. Le résultat est exposé comme binaire générique `.bin`. Pour des téléchargements avec extension/aperçu corrects, faire évoluer `JobResult` et le contrôleur pour stocker `fileName`, `contentType` et éventuellement `format`.
3. La bibliothèque stocke des archives ZIP brutes. L'UI ne doit pas envoyer un `FormData`.
4. L'historique scheduling est agrégé par Dashboard, et non par un contrôleur `/api/scheduling`.
5. Les membres et administrateurs n'ont pas le même périmètre d'accès. Les appels dashboard globaux, machines globales et ranking sont ADMIN; les snapshots `/me` sont pour les membres.
6. Le backend exprime `JobProgress.percent` sur une échelle de 0 à 100 (pas 0 à 1). Le frontend doit afficher `progress%` et l'utiliser directement comme largeur CSS; multiplier par 100 provoque des valeurs comme 10 000%.
7. Les routes `/internal/**` et `/api/files/**` sont des contrats techniques agent/service. Les appeler depuis Angular contournerait les frontières de sécurité attendues.
