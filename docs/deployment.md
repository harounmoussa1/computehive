# Déploiement et configuration du frontend

## Variables pertinentes

- `COMPUTEHIVE_FRONTEND_ORIGINS` (propriété Spring `computehive.frontend.allowed-origins`) : liste séparée par des virgules des origines Angular autorisées; valeur locale par défaut `http://localhost:4200`.
- En production, utiliser HTTPS, configurer les cookies de session en mode `Secure`, et définir explicitement les origines autorisées.

## Démarrage local

Lancer les services d'infrastructure selon `docker-compose.yml`, puis démarrer `apps/app-main`. Le port HTTP et les paramètres de base de données sont définis dans la configuration de l'application et le fichier Compose.

## Documentation interactive

Après démarrage de `app-main` :

- Swagger UI : `/swagger-ui/index.html`
- OpenAPI JSON : `/v3/api-docs`

Les routes Swagger/OpenAPI sont accessibles sans session dans cette configuration; elles décrivent les endpoints mais n'accordent aucun droit d'accès à ces endpoints.
