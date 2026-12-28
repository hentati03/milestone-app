# ADR-003 : Session Spring Security et origine unique derrière Nginx

**Statut :** Accepté
**Date :** 2026-12-27
**Décideurs :** équipe projet

## Contexte

Les pages Thymeleaf et l'interface Next.js doivent partager la même connexion. Chaque rôle a son espace et un enseignant ne doit voir que ses propres étudiants.

## Décision

Nginx expose un seul port et répartit les requêtes : `/api`, `/admin`, `/login`, `/logout` et `/assets` vont vers Spring Boot, le reste vers les fichiers Next.js. L'authentification repose sur la session Spring Security (cookie `HttpOnly`, `SameSite=Lax`). Un jeton CSRF est exigé pour toute écriture.

## Options envisagées

### Option A : session et cookie (retenue)

| Dimension | Évaluation |
|---|---|
| Complexité | Faible |
| Coût | Mémoire serveur par session |
| Évolutivité | Session à externaliser en cas de réplication |
| Familiarité | Forte |

**Avantages :** une connexion pour SSR et CSR, déconnexion immédiate, identifiant de session illisible en JavaScript.
**Inconvénients :** serveur avec état, protection CSRF nécessaire.

### Option B : JWT

| Dimension | Évaluation |
|---|---|
| Complexité | Moyenne à élevée |
| Coût | Gestion du renouvellement et de la révocation |
| Évolutivité | Très bonne |
| Familiarité | Moyenne |

**Avantages :** serveur sans état, adapté aux clients mobiles.
**Inconvénients :** Thymeleaf attend une session ; il faudrait maintenir deux mécanismes.

## Analyse des compromis

Avec une seule origine et un seul serveur, l'absence d'état du JWT n'apporte rien ici, et la configuration CORS disparaît.

## Conséquences

- Plus simple : connexion commune, pas de CORS, un seul port à ouvrir.
- Plus difficile : répliquer l'application sans Spring Session.
- À revoir : HTTPS et cookie `Secure` avant toute mise en production réelle.

## Actions

1. [x] Répondre 401 (et non une redirection) aux appels `/api` sans session.
2. [x] Filtrer chaque accès par propriétaire dans les requêtes SQL.
