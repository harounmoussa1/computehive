# Authentication et sessions

L'API utilise une session HTTP côté serveur. Après connexion, le navigateur conserve le cookie `JSESSIONID`. Les appels Angular doivent utiliser `withCredentials: true`.

Toutes les requêtes qui modifient l'état (`POST`, `PUT`, `PATCH`, `DELETE`) sont protégées par CSRF, y compris l'inscription et la connexion.

## Obtenir un jeton CSRF

- **URL** : `/api/auth/csrf`
- **Méthode** : `GET`
- **Authentification** : publique
- **Paramètres** : aucun
- **Réponse 200** :

```json
{
  "headerName": "X-XSRF-TOKEN",
  "parameterName": "_csrf",
  "token": "<csrf-token>"
}
```

Le serveur pose également le cookie `XSRF-TOKEN`. Envoyer sa valeur dans l'en-tête `X-XSRF-TOKEN` pour les requêtes mutantes.

## Inscription

- **URL** : `/api/auth/signup`
- **Méthode** : `POST`
- **Authentification** : publique, jeton CSRF requis
- **Corps JSON** :

```json
{ "email": "member@example.com", "name": "Member", "password": "<mot-de-passe>" }
```

- **Réponse 201** (exemple) :

```json
{
  "message": "Inscription effectuée. Votre compte doit être approuvé.",
  "user": { "id": "usr-123", "email": "member@example.com", "name": "Member", "role": "MEMBER", "status": "PENDING", "diagnosticsAllowed": false, "createdAt": "2026-12-24T10:00:00Z" }
}
```

- **Erreurs** : `400` données invalides ou validation métier ; `409` conflit d'adresse selon le service.

## Connexion

- **URL** : `/api/auth/login`
- **Méthode** : `POST`
- **Authentification** : publique, jeton CSRF requis
- **Corps JSON** :

```json
{ "email": "member@example.com", "password": "<mot-de-passe>" }
```

- **Réponse 200** (exemple) : `message` et `user`; le serveur crée une session `JSESSIONID`.

```json
{ "message": "Connexion réussie", "user": { "id": "usr-123", "email": "member@example.com", "name": "Member", "role": "MEMBER", "status": "ACTIVE", "diagnosticsAllowed": false, "createdAt": "2026-12-24T10:00:00Z" } }
```

- **Erreurs** : `400` requête invalide, `401` identifiants incorrects ou compte non actif, `429` trop de tentatives.

## Utilisateur connecté

- **URL** : `/api/auth/me`
- **Méthode** : `GET`
- **Authentification** : ADMIN ou MEMBER
- **Réponse 200** : objet `UserInfo` (`id`, `email`, `name`, `role`, `status`, `diagnosticsAllowed`, `createdAt`). Exemple :

```json
{ "id": "usr-123", "email": "member@example.com", "name": "Member", "role": "MEMBER", "status": "ACTIVE", "diagnosticsAllowed": false, "createdAt": "2026-12-24T10:00:00Z" }
```

- **Erreur** : `401` session absente, invalide ou utilisateur introuvable.

## Déconnexion

- **URL** : `/api/auth/logout`
- **Méthode** : `POST`
- **Authentification** : ADMIN ou MEMBER, jeton CSRF requis
- **Réponse 200** : `{ "message": "Déconnexion réussie" }`; la session est invalidée.
- **Erreur** : `401` non authentifié.

## Règles Angular

1. Appeler `GET /api/auth/csrf` avant l'inscription ou la connexion.
2. Envoyer `X-XSRF-TOKEN` sur chaque requête mutante.
3. Utiliser `withCredentials: true` pour envoyer et recevoir `JSESSIONID`.
4. Appeler `/api/auth/me` au rechargement de l'application pour restaurer l'état connecté.
