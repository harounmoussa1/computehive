# Machines

Les machines représentent l'infrastructure d'exécution et peuvent révéler des informations opérationnelles. Les routes publiques REST de consultation sont donc réservées à ADMIN.

## Lister

- **URL** : `GET /api/machines`
- **Authentification** : ADMIN uniquement.
- **Paramètres / corps** : aucun.
- **Réponse 200** : tableau de `MachineInfo`, par exemple :

```json
[{ "id": "machine-123", "agentId": "agent-123", "name": "gpu-node-01", "kind": "GPU", "status": "ONLINE", "agentVersion": "1.0.0", "cpuCores": 16, "ramTotalMb": 32768, "gpuName": "RTX 4090", "gpuMemoryTotalMb": 24576, "gpuMemoryFreeMb": 20000, "gpuUtilizationPercent": 10, "cuda": true, "registeredAt": "2026-12-24T09:00:00Z", "lastHeartbeat": "2026-12-24T10:00:00Z" }]
```
- **Erreurs** : `401` non authentifié, `403` MEMBER.

## Détail

- **URL** : `GET /api/machines/{id}`
- **Authentification** : ADMIN uniquement.
- **Paramètres** : `id` dans le chemin; aucun corps.
- **Réponse 200** : `MachineInfo` (structure ci-dessus).
- **Erreurs** : `404` machine inconnue, `401` non authentifié, `403` MEMBER.
