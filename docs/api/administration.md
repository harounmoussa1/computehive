# Administration des utilisateurs

Toutes les routes `/api/admin/**` sont réservées à ADMIN. Les mutations exigent un jeton CSRF.

## Lister les utilisateurs

- **URL** : `GET /api/admin/users`
- **Paramètre** : `status` optionnel (`UserStatus`).
- **Paramètres** : `status` facultatif; aucun corps.
- **Réponse 200** : liste de `UserInfo` (structure de réponse documentée dans [Authentication](authentication.md#utilisateur-connecté)).

## Lire un utilisateur

- **URL** : `GET /api/admin/users/{userId}`
- **Paramètres** : `userId` dans le chemin; aucun corps.
- **Réponse 200** : `UserInfo`; `404` si absent.

## Modifier le statut

- **URL** : `PATCH /api/admin/users/{userId}/status`
- **Corps JSON** : `{ "action": "APPROVE" }`.
- **Actions** : `APPROVE`, `REJECT`, `BLOCK`, `UNBLOCK`.
- **Réponse 200** : `UserInfo`; `400` action absente ou invalide. Exemple de réponse : objet `UserInfo` documenté dans [Authentication](authentication.md#utilisateur-connecté).

## Autoriser les diagnostics

- **URL** : `PATCH /api/admin/users/{userId}/diagnostics`
- **Corps JSON** : `{ "allowed": true }`.
- **Réponse 200** : `UserInfo`; `400` corps invalide. Exemple de réponse : objet `UserInfo` documenté dans [Authentication](authentication.md#utilisateur-connecté).

Pour toutes les routes : `401` si non authentifié, `403` si le rôle n'est pas ADMIN.
