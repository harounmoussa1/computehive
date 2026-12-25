# Quotas et consommation

## Consommation personnelle

- **URL** : `GET /api/quotas/me`
- **Authentification** : ADMIN ou MEMBER.
- **Paramètres / corps** : aucun; l'identifiant provient de la session.
- **Réponse 200** : un `UsageInfo` (`user`, `gpuSeconds`, `cpuSeconds`, `jobsCompleted`, `lastJobAt`, `priority`), par exemple :

```json
{ "user": { "id": "usr-123", "name": "Member", "type": "MEMBER" }, "gpuSeconds": 3600, "cpuSeconds": 0, "jobsCompleted": 2, "lastJobAt": "2026-12-23T16:00:00Z", "priority": 0.7 }
```
- **Erreur** : `401` non authentifié.

## Classement global

- **URL** : `GET /api/quotas`
- **Authentification** : ADMIN uniquement.
- **Paramètres / corps** : aucun.
- **Réponse 200** : liste de `UsageInfo` triée de la plus forte à la plus faible (structure ci-dessus).
- **Erreurs** : `401` non authentifié, `403` MEMBER.

## Consommation d'un utilisateur donné

- **URL** : `GET /api/quotas/{userId}`
- **Authentification** : ADMIN uniquement.
- **Paramètres** : `userId` dans le chemin; aucun corps.
- **Réponse 200** : `UsageInfo` de l'utilisateur demandé (structure ci-dessus).
- **Erreurs** : `401` non authentifié, `403` MEMBER.
