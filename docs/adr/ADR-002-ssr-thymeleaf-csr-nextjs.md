# ADR-002 : Administration en SSR (Thymeleaf), espaces de suivi en CSR (Next.js exporté)

**Statut :** Accepté
**Date :** 2026-12-27
**Décideurs :** équipe projet

## Contexte

Le sujet impose une interface SSR et une interface CSR. Les deux doivent être réellement utilisées, sans développer deux fois les mêmes écrans. L'équipe veut employer des composants React (React Bits).

## Décision

- **SSR, Thymeleaf :** connexion et administration (tableaux, formulaires, statistiques).
- **CSR, Next.js :** espaces enseignant et étudiant.

Next.js est compilé avec `output: "export"`. Le résultat est un ensemble de fichiers statiques servis par Nginx. Aucun serveur Node ne tourne en production : le HTML contient la coquille de la page et le navigateur charge toutes les données par des appels à `/api`.

## Options envisagées

### Option A : Next.js en export statique (retenue)

| Dimension | Évaluation |
|---|---|
| Complexité | Moyenne |
| Coût | Fichiers statiques, pas de serveur supplémentaire |
| Évolutivité | Très bonne, contenu statique |
| Familiarité | Bonne (React) |

**Avantages :** routage par fichiers, accès à React Bits, CSR sans ambiguïté pour les données.
**Inconvénients :** pas de routes dynamiques inconnues à la compilation, d'où l'URL `/espace/enseignant/stage?id=1`.

### Option B : Next.js avec serveur Node

| Dimension | Évaluation |
|---|---|
| Complexité | Élevée |
| Coût | Un conteneur Node de plus |
| Évolutivité | Bonne |
| Familiarité | Moyenne |

**Avantages :** toutes les fonctions de Next.js.
**Inconvénients :** deux technologies SSR dans le même projet, ce qui brouille la comparaison SSR/CSR demandée.

### Option C : Angular

| Dimension | Évaluation |
|---|---|
| Complexité | Moyenne |
| Coût | Fichiers statiques |
| Évolutivité | Très bonne |
| Familiarité | Variable |

**Avantages :** CSR par défaut, injection de dépendances proche de Spring.
**Inconvénients :** composants React Bits inutilisables.

## Analyse des compromis

Les formulaires d'administration se prêtent au SSR : validation côté serveur et très peu de JavaScript. Le suivi demande des mises à jour partielles sans rechargement, ce qui convient au CSR.

## Conséquences

- Plus simple : déployer l'interface, montrer clairement la différence entre SSR et CSR.
- Plus difficile : garder deux interfaces visuellement cohérentes (mêmes couleurs, même police).
- À revoir : le mode d'export, si des pages publiques devaient être référencées avec des données dynamiques.

## Actions

1. [x] Désactiver `cacheComponents`, incompatible avec l'export statique.
2. [x] Relayer `/api` vers Spring Boot en développement.
