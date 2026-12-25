# Sécurité REST

- Authentification par session HTTP (`JSESSIONID`), avec identité rechargée depuis `UsersModule` à chaque requête par `SessionAuthenticationFilter`.
- Autorités Spring Security : `ROLE_ADMIN` et `ROLE_MEMBER`.
- Réponse `401` pour une requête API non authentifiée; `403` pour une identité authentifiée sans permission.
- CSRF activé avec `CookieCsrfTokenRepository`; le client lit `XSRF-TOKEN` et envoie `X-XSRF-TOKEN` pour les mutations.
- CORS limité à `computehive.frontend.allowed-origins` (par défaut `http://localhost:4200`) avec credentials.
- MEMBER ne peut pas forcer `owner` sur les jobs, lire les jobs ou fichiers d'un autre utilisateur, ni consulter les quotas globaux.
- ADMIN seul accède au dashboard global, aux machines, aux classements de quotas et à `/api/admin/**`.
- `/api/dashboard/me` et `/api/quotas/me` calculent les données depuis `Authentication.getName()`.

Ne jamais désactiver CSRF en production pour faciliter les appels Angular. Configurer HTTPS et des cookies `Secure` en production.
