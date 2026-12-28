# ADR-001 : Monolithe Spring Boot en couches

**Statut :** Accepté
**Date :** 2026-12-27
**Décideurs :** équipe projet

## Contexte

L'application gère les stages d'un établissement : trois rôles, une dizaine d'entités, un volume de données faible. Elle doit être modulaire et évolutive, servir à la fois des pages SSR et une API REST, et être livrée le 29/12/2026.

## Décision

Une seule application Spring Boot, découpée en paquetages par couche : `web` et `api` (présentation), `service` (métier), `repository` (accès aux données), `domain` (entités). Les contrôleurs MVC et REST appellent les mêmes services. Les services renvoient des DTO : aucune entité JPA ne sort de la couche métier.

## Options envisagées

### Option A : monolithe en couches (retenue)

| Dimension | Évaluation |
|---|---|
| Complexité | Faible |
| Coût | Un conteneur applicatif, une base |
| Évolutivité | Suffisante ; réplication possible si la session est externalisée |
| Familiarité | Forte, structure vue en cours |

**Avantages :** une transaction par cas d'usage, règles métier écrites une fois, tests simples.
**Inconvénients :** tout se déploie ensemble ; une fonctionnalité touche plusieurs paquetages.

### Option B : monolithe découpé par fonctionnalité

| Dimension | Évaluation |
|---|---|
| Complexité | Moyenne |
| Coût | Identique à A |
| Évolutivité | Meilleure isolation des modules |
| Familiarité | Moyenne |

**Avantages :** fort regroupement du code d'une même fonctionnalité.
**Inconvénients :** presque tout tourne autour de `Stage`, donc les modules dépendraient fortement les uns des autres.

### Option C : microservices

| Dimension | Évaluation |
|---|---|
| Complexité | Élevée |
| Coût | Plusieurs services, bases et contrats réseau |
| Évolutivité | Élevée, sans besoin réel ici |
| Familiarité | Faible |

**Avantages :** déploiements indépendants.
**Inconvénients :** transactions distribuées pour un domaine très lié.

## Analyse des compromis

Le domaine est petit et centré sur le stage. L'isolation offerte par B et C coûterait plus qu'elle n'apporterait. Le découpage par couche rend en plus les responsabilités visibles directement dans l'arborescence.

## Conséquences

- Plus simple : ajouter un nouveau client de l'API, tester une règle métier sans serveur web.
- Plus difficile : faire évoluer ou déployer une partie seule.
- À revoir : le découpage, si un second domaine (offres de stage, conventions) apparaît.

## Actions

1. [x] Désactiver `open-in-view` pour que tout chargement reste dans les services.
2. [x] Versionner le schéma avec Flyway.
