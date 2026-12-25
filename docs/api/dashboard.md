# Dashboard

## Vue globale ADMIN

- **URL** : `GET /api/dashboard`
- **Authentification** : ADMIN uniquement.
- **Réponse** : `DashboardSnapshot`, avec compteurs globaux, machines, jobs récents, consommations globales et types de jobs.
- **Erreurs** : `401` non authentifié, `403` rôle insuffisant.

## Détail global d'un job ADMIN

- **URL** : `GET /api/dashboard/jobs/{id}`
- **Authentification** : ADMIN uniquement.
- **Paramètres** : `id` dans le chemin; aucun corps.
- **Réponse 200** : `JobDetails` (`job`, `attempts`, `attemptsAvailable`), par exemple `{ "job": { "id": "job-123" }, "attempts": [], "attemptsAvailable": true }` (le champ `job` complet est un `JobInfo`).
- **Erreurs** : `404` job inconnu, `401` non authentifié, `403` rôle insuffisant.

## Dashboard personnel

- **URL** : `GET /api/dashboard/me`
- **Authentification** : ADMIN ou MEMBER.
- **Paramètres / corps** : aucun; l'identifiant provient de la session.
- **Réponse 200** : `MemberDashboardSnapshot`, par exemple :

```json
{ "generatedAt": "2026-12-24T10:00:00Z", "jobsByStatus": { "PENDING": 1, "RUNNING": 0, "DONE": 2 }, "jobs": [], "hiddenFinishedJobs": 0, "usage": { "user": { "id": "usr-123", "type": "MEMBER" }, "gpuSeconds": 3600, "cpuSeconds": 0, "jobsCompleted": 2, "lastJobAt": "2026-12-23T16:00:00Z", "priority": 0.7 }, "jobTypes": ["MNIST_TRAIN"] }
```
- **Données exclues** : liste globale des machines, classement des quotas et jobs des autres comptes.
- **Erreur** : `401` non authentifié.
