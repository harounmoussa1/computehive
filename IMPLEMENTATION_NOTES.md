# Backend readiness for Angular

Cette archive contient les corrections préparatoires décrites dans `docs/`.

## Modifications principales

- Jobs et Library utilisent l'identité issue de Spring Security `Authentication`; les anciens headers `X-User-Id` et `X-User-Name` ne sont plus utilisés par ces contrôleurs.
- `/api/dashboard` et `/api/dashboard/jobs/{id}` sont réservés à ADMIN.
- `/api/dashboard/me` retourne les jobs, compteurs et quotas du seul compte connecté.
- `/api/quotas/me` retourne la consommation du compte connecté; le classement global et `/api/quotas/{userId}` sont réservés à ADMIN.
- `/api/machines/**` est réservé à ADMIN.
- Les API privées renvoient `401` sans authentification et `403` lorsque le rôle est insuffisant.
- CSRF utilise le cookie `XSRF-TOKEN` et accepte sa valeur brute dans l'en-tête Angular `X-XSRF-TOKEN`.
- OpenAPI/Swagger UI est intégré dans `app-main` via springdoc 2.6.0, compatible avec Spring Boot 3.3.5.
- Les contrats REST sont décrits sous `docs/api/`.

## Vérification Maven

Commandes à exécuter depuis la racine du dépôt :

```bash
./mvnw -pl modules/dashboard/dashboard-service-impl,modules/dashboard/dashboard-ws-rest,modules/users/users-ws-rest,modules/quotas/quotas-ws-rest -am test
./mvnw clean verify
```

La distribution Maven Wrapper est déclarée dans `.mvn/wrapper/maven-wrapper.properties`. L'environnement de préparation de cette archive ne disposait pas d'un Maven installé et ne pouvait pas télécharger la distribution Maven; les tests n'ont donc pas pu être exécutés ici. La syntaxe XML des POM et la présence des fichiers modifiés ont été contrôlées, mais cela ne remplace pas `mvn test` / `mvn verify`.

## Documentation interactive

Après démarrage de `app-main` :

- Swagger UI : `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON : `http://localhost:8080/v3/api-docs`
