# Ajouts pour le dashboard Angular

## Nouvelles routes et nouveaux champs

| Route | Accès | Rôle |
|---|---|---|
| `GET /api/machines/available` | connecté | machines non `DEAD`, pour la liste de choix |
| `GET /api/dashboard/me/jobs/{id}` | propriétaire | `JobDetails` : tentatives et `logTail` des échecs |
| `GET /api/diagnostics/jobs/{jobId}` (+ `/retry`) | ADMIN, ou propriétaire autorisé | `404` job d'un autre, `403` diagnostics non autorisés |
| `POST /api/jobs` | connecté | accepte `requirements.machineId` et `code` |

Job avec son propre code (envoyer d'abord les ZIP dans `/api/library`) :

```json
{
  "name": "mon-entrainement",
  "type": "CUSTOM",
  "params": { "epochs": 10, "learningRate": 0.001, "batchSize": 32 },
  "requirements": { "gpu": true, "minGpuMemoryMb": 4096, "machineId": null },
  "code": { "codeFileId": "<id>", "entrypoint": "train.py", "datasetFileIds": ["<id>"], "config": "{}" }
}
```

`entrypoint` doit être un chemin présent dans `entries` du fichier code. `params.epochs` doit être le nombre
total d'epochs annoncé par le script.

## Règles de la machine choisie

- Le job attend (`PENDING`) tant que la machine choisie est occupée ou hors ligne.
- Si l'agent refuse, le job reste `PENDING` : l'utilisateur voit la raison dans les tentatives et peut l'annuler.
- Si la machine tombe pendant le job, il reprend depuis le checkpoint sur une autre machine compatible.

## Types TypeScript à ajouter

```ts
export type JobType = 'MNIST_TRAIN' | 'CUSTOM';
export interface JobRequirements { gpu: boolean; minGpuMemoryMb: number; machineId?: string | null; }
export interface JobCode { codeFileId: string; entrypoint: string; datasetFileIds: string[]; config?: string; }
export interface JobSubmit {
  name: string; type: JobType; params: JobParams; requirements?: JobRequirements; code?: JobCode;
}
export interface JobBundle {
  entrypoint: string; config: string;
  files: { key: string; sha256: string; sizeBytes: number; kind: 'CODE' | 'DATASET'; name: string }[];
}
export interface AvailableMachine {
  id: string; name: string; kind: 'GPU' | 'CPU'; status: 'ONLINE' | 'BUSY'; cpuCores: number; ramTotalMb: number;
  gpuName: string | null; gpuMemoryTotalMb: number | null; gpuMemoryFreeMb: number | null; cuda: boolean;
}
// Attempt : ajouter  logTail: string | null;
// JobInfo : ajouter  bundle: JobBundle | null;  (et ne plus étendre Required<JobSubmit>, car la réponse n'a pas `code`)
```

## Limites

- Les datasets envoyés par la bibliothèque passent par le serveur. Le transfert direct entre agents (P2P)
  n'est pas branché sur cette API : pour des datasets de plusieurs Go, il reste à le concevoir.
- `logTail` n'existe que pour les tentatives en échec ; il n'y a pas de logs en direct.
