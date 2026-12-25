# Architecture (vue API)

ComputeHive est organisé en modules Maven. Les contrôleurs REST traduisent HTTP vers les façades de service (`*Module`); les modules conservent la propriété de leurs données. Le dashboard agrège les façades Jobs, Machines, Quotas et Scheduling sans accéder directement aux repositories.

## Séparation des vues

- ADMIN : dashboard global, liste des machines, classement global des quotas, administration des comptes.
- MEMBER : ses propres jobs, sa bibliothèque privée, sa consommation personnelle et `/api/dashboard/me`.
- Les identifiants et rôles utilisés pour attribuer un propriétaire proviennent de `Authentication`, jamais d'en-têtes client.

Le module Dashboard expose deux contrats distincts : `DashboardSnapshot` (global) et `MemberDashboardSnapshot` (personnel).
