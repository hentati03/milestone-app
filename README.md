# Milestone

Gestion des stages et du suivi des étudiants. Mini-projet Spring Boot, IIT, 2026/2027.

| Partie | Technologie | Rendu |
|---|---|---|
| Connexion et administration | Spring MVC, Thymeleaf | SSR |
| Accueil, à propos, espaces enseignant et étudiant | Next.js (export statique), React Bits | CSR pour les données |
| API, métier, persistance | Spring Boot 4.2, Spring Security, Spring Data JPA, Flyway | |
| Base de données | PostgreSQL 17 | |
| Déploiement | Docker Compose, Nginx | |

Les choix d'architecture sont justifiés dans [docs/adr](docs/adr).

## Lancer l'application

Prérequis : Docker Desktop démarré.

```
docker compose up --build -d
```

Ouvrir http://localhost:8088. Pour changer de port : variable `MILESTONE_PORT`.

### Comptes de démonstration

Mot de passe commun : `milestone-demo`

| Rôle | E-mail |
|---|---|
| Administrateur | `admin@milestone.test` |
| Enseignant | `enseignant@milestone.test` |
| Étudiant | `etudiant@milestone.test` |

Les données fictives ne sont créées que sur une base vide. Pour repartir de zéro (supprime toutes les données) : `docker compose down -v`.

### Démarrer avec une base propre

Créer un fichier `.env` à côté de `docker-compose.yml` :

```
MILESTONE_PROFILE=
MILESTONE_ADMIN_EMAIL=votre-adresse
MILESTONE_ADMIN_PASSWORD=votre-mot-de-passe
DB_PASSWORD=un-mot-de-passe
```

## Mettre à jour les images Docker

Les images contiennent une copie du code : après une modification, il faut les reconstruire.

```
docker compose up --build -d
```

Les données de la base sont conservées.

## Développer sans reconstruire les images

Lancer chaque projet en local, dans son propre terminal, puis ouvrir http://localhost:3000 :

1. [backend/README.md](backend/README.md) : base de données et Spring Boot
2. [frontend/README.md](frontend/README.md) : Next.js

## Tester

```
cd backend
mvn test
```

Docker doit être démarré : les tests de persistance utilisent un vrai PostgreSQL (Testcontainers).

| Classe | Niveau |
|---|---|
| `StageTest` | Règles métier, sans Spring |
| `EtudiantServiceTest` | Service, dépôts simulés avec Mockito |
| `StageRepositoryTest` | Persistance : schéma, contraintes, requêtes |
| `ApplicationTest` | Application complète : sécurité, pages SSR, API |

## Organisation du code

```
backend/src/main/java/tn/iit/milestone
  web         contrôleurs MVC (Thymeleaf)
  api         contrôleurs REST
  service     cas d'usage et conversion en DTO
  domain      entités JPA et règles métier
  repository  accès aux données
  dto         objets échangés avec les vues et l'API
  security    authentification et droits
  config      paramètres et données de démonstration
  exception   erreurs métier
frontend/src
  app         pages
  components  composants partagés, dont reactbits/
  lib         appels HTTP et types de l'API
```

### Fichiers partagés par les deux interfaces

La version de référence est dans `backend/src/main/resources/static/assets`. Après modification, la recopier :

| Fichier | Copie | Rôle |
|---|---|---|
| `css/milestone.css` | `frontend/src/styles` | Couleurs, composants, navigation |
| `js/dom-glass.js` | `frontend/src/lib/partage` | Verre de la navigation |
| `js/interactions.js` | `frontend/src/lib/partage` | Onglets glissants, maintien pour confirmer |

### Verre et navigateurs

La carte de connexion (`liquid-glass.js`) utilise WebGL et fonctionne dans tous les navigateurs récents. La navigation déforme la page dans Chrome, Edge et Brave ; Firefox et Safari affichent un simple flou. Sans JavaScript, la connexion reste utilisable.

## API REST

Authentification par session. Les écritures exigent l'en-tête `X-XSRF-TOKEN`, dont la valeur est dans le cookie `XSRF-TOKEN`. Les erreurs suivent la RFC 9457. Chaque écriture renvoie le stage à jour.

| Méthode | URL | Rôle | Action |
|---|---|---|---|
| GET | `/api/moi` | Tous | Utilisateur connecté |
| GET | `/api/etudiant/stages` | Étudiant | Ses stages |
| GET | `/api/etudiant/stages/{id}` | Étudiant | Détail d'un stage |
| POST | `/api/etudiant/stages/{id}/avancements` | Étudiant | Déclarer un avancement |
| POST | `/api/etudiant/stages/{id}/livrables` | Étudiant | Déposer un livrable |
| DELETE | `/api/etudiant/livrables/{id}` | Étudiant | Retirer un livrable |
| POST | `/api/etudiant/etapes/{id}/soumission` | Étudiant | Soumettre une étape |
| GET | `/api/enseignant/stages` | Enseignant | Stages encadrés |
| GET | `/api/enseignant/stages/{id}` | Enseignant | Détail d'un stage encadré |
| POST | `/api/enseignant/etapes/{id}/validation` | Enseignant | Valider une étape |
| POST | `/api/enseignant/etapes/{id}/renvoi` | Enseignant | Demander une reprise |
| POST | `/api/enseignant/stages/{id}/observations` | Enseignant | Ajouter une observation |
| POST | `/api/enseignant/stages/{id}/reunions` | Enseignant | Planifier une réunion |
| PUT | `/api/enseignant/reunions/{id}` | Enseignant | Modifier une réunion |
| DELETE | `/api/enseignant/reunions/{id}` | Enseignant | Supprimer une réunion |

## Crédits

- Photo d'accueil : [Abdullah Öğük, Unsplash](https://unsplash.com/photos/red-and-brown-concrete-building-qPNGfFMbg70). Original dans `frontend/hero-original.jpg`.
- Composants : [React Bits](https://reactbits.dev).
- Police : Overpass, licence OFL.
