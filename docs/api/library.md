# Bibliothèque de fichiers

Base URL : `/api/library`. Les données sont isolées par utilisateur. ADMIN utilise également sa propre bibliothèque; le rôle ADMIN ne donne pas automatiquement accès aux fichiers privés des membres.

## Lister

- **Méthode** : `GET /api/library`
- **Authentification** : ADMIN ou MEMBER.
- **Paramètre** : `kind` optionnel (`CODE` ou `DATASET`).
- **Corps de requête** : aucun.
- **Réponse 200** : tableau de `FileInfo` appartenant à la session courante, par exemple :

```json
[{ "id": "file-123", "owner": { "id": "usr-123", "name": "Member", "type": "MEMBER" }, "kind": "DATASET", "name": "mnist", "sha256": "<sha256>", "sizeBytes": 1024, "entryCount": 2, "uncompressedBytes": 4096, "entries": ["train.csv", "labels.csv"], "uploadedAt": "2026-12-24T10:00:00Z" }]
```

## Envoyer une archive

- **Méthode** : `POST /api/library/{kind}/{name}`
- **Authentification** : ADMIN ou MEMBER; jeton CSRF requis.
- **Valeurs de `kind`** : `code` ou `datasets`.
- **Corps** : octets bruts d'une archive ZIP, `Content-Type: application/zip` (ou `application/octet-stream`).
- **Réponse 201** : `Location: /api/library/{id}`, corps `FileInfo` (structure ci-dessus).
- **Erreurs** : `400` section inconnue ou archive invalide, `409` nom déjà utilisé, `503` stockage indisponible.

## Lire les métadonnées d'un fichier

- **Méthode** : `GET /api/library/{id}`
- **Permissions** : propriétaire uniquement.
- **Corps de requête** : aucun.
- **Réponse 200** : `FileInfo` (structure ci-dessus).
- **Erreur** : `404` fichier absent ou appartenant à un autre utilisateur.

## Supprimer

- **Méthode** : `DELETE /api/library/{id}`
- **Permissions** : propriétaire uniquement; jeton CSRF requis.
- **Corps de requête** : aucun.
- **Réponse** : `204 No Content` (aucun JSON).
- **Erreur** : `404` fichier absent ou appartenant à un autre utilisateur.
