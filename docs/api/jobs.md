# Jobs

Base URL : `/api/jobs`. Toutes les routes nécessitent une session authentifiée et un jeton CSRF pour les mutations.

## Lister les jobs

- **Méthode** : `GET /api/jobs`
- **Paramètres** : `status` (optionnel, enum `JobStatus`), `owner` (optionnel).
- **Permissions** : MEMBER reçoit toujours ses propres jobs, même s'il fournit `owner`; ADMIN peut lister tous les jobs ou filtrer par propriétaire.
- **Corps de requête** : aucun.
- **Réponse 200** : tableau de `JobInfo`, par exemple :

```json
[{ "id": "job-123", "name": "mnist-lr-0.01", "type": "MNIST_TRAIN", "owner": { "id": "usr-123", "name": "Member", "type": "MEMBER" }, "params": { "epochs": 10, "learningRate": 0.01, "batchSize": 64 }, "requirements": { "gpu": true, "minGpuMemoryMb": 4096 }, "status": "PENDING", "machine": null, "currentEpoch": 0, "progress": 0.0, "lastLoss": null, "lastCheckpoint": null, "accuracy": null, "failureReason": null, "submittedAt": "2026-12-24T10:00:00Z", "startedAt": null, "finishedAt": null }]
```

## Soumettre un job

- **Méthode** : `POST /api/jobs`
- **Permissions** : ADMIN ou MEMBER. Le propriétaire est construit à partir de la session, jamais à partir du JSON client.
- **Corps JSON** :

```json
{
  "name": "mnist-lr-0.01",
  "type": "MNIST_TRAIN",
  "params": { "epochs": 10, "learningRate": 0.01, "batchSize": 64 },
  "requirements": { "gpu": true, "minGpuMemoryMb": 4096 }
}
```

`requirements` est facultatif; en son absence, les exigences CPU sont utilisées.
- **Réponse 201** : `Location: /api/jobs/{id}`, corps `JobInfo` (même structure que l'exemple de liste ci-dessus).
- **Erreurs possibles** : `400` validation/requête invalide, `401` non authentifié, `409` conflit métier.

## Lire un job

- **Méthode** : `GET /api/jobs/{id}`
- **Permissions** : propriétaire ou ADMIN.
- **Corps de requête** : aucun.
- **Réponse 200** : `JobInfo` (même structure que l'exemple de liste).
- **Erreurs** : `404` job inconnu ou appartenant à un autre membre; `401` non authentifié.

## Annuler un job

- **Méthode** : `DELETE /api/jobs/{id}`
- **Permissions** : propriétaire ou ADMIN; jeton CSRF requis.
- **Corps de requête** : aucun.
- **Réponse 200** : `JobInfo` après annulation, avec le statut actualisé (par exemple `CANCELLED`).
- **Erreurs** : `404` job inconnu ou appartenant à un autre membre, `409` transition impossible, `401` non authentifié.
