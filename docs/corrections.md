# Corrections et ce que l'agent doit faire

## Nouveautés du protocole (compatibles : champs ajoutés seulement)
- `Registered.storage_url` (4) : rempli si `AGENT_STORAGE_URL` est défini.
- `LaunchJob.gpu_indices` et `max_runtime_seconds` sont désormais remplis. **C'est l'agent qui applique la limite.**

## Dépôt du modèle final (à implémenter côté agent s'il ne le fait pas ainsi)
1. `PUT {storage}/api/files/{sha256}`, `Content-Type: application/octet-stream`, avec le jeton agent.
2. Puis `Finished` avec `result_key` = `result_sha256` = le SHA-256, et `result_size_bytes`.

Un résultat annoncé mais absent ou incohérent fait passer le job en `FAILED`.

## Réglages
| Variable | Défaut | Effet |
|---|---|---|
| `MAX_REASSIGNMENTS` | 3 | au-delà, le job passe `FAILED` |
| `DEFAULT_MAX_RUNTIME` | 0s | limite des jobs qui n'en demandent pas (0 = aucune) |
| `MAX_GPU_TEMPERATURE` | 85 | pas de nouveau job GPU au-delà |
| `computehive.files.max-result-size` | 2GB | taille maximale d'un modèle déposé |

`COMPUTEHIVE_AGENTS_TOKEN` doit être défini : sans lui, n'importe qui peut déposer des fichiers.

## Limites connues
- Seul le premier GPU d'une machine est utilisé.
- Le jeton agent est partagé : il ne distingue pas un PC d'un autre.
- Un fichier déposé avec une mauvaise empreinte est refusé mais reste dans le stockage (pas de purge).
- Une panne du stockage pendant la vérification d'un checkpoint acquitte quand même le message (comportement
  antérieur, non modifié) : ce checkpoint est perdu.
