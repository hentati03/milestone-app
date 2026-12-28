# Milestone, backend

Spring Boot 4.2 : règles métier, API REST, page de connexion et administration (Thymeleaf), base PostgreSQL.

## Prérequis

- Java 21 ou plus (`java -version`)
- Maven 3.9 (`mvn -version`)
- Docker Desktop démarré, pour la base de données et les tests

## Lancer en local

Toutes les commandes partent du dossier `backend`.

**1. Démarrer la base** (PostgreSQL sur le port 15432)

```powershell
docker compose -f ../docker-compose.dev.yml up -d --wait
```

**2. Démarrer Spring Boot** avec les données de démonstration

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Le backend est prêt quand la console affiche `Started MilestoneApplication`. Vérification : http://localhost:8081/actuator/health répond `UP`.

**3. Ouvrir l'application** en lançant aussi le [frontend](../frontend/README.md), puis http://localhost:3000.

Le port 8081 seul suffit pour tester l'API et l'administration, mais l'accueil, les espaces de suivi et les photos viennent du frontend.

**Arrêter** : `Ctrl+C`, puis pour la base :

```powershell
docker compose -f ../docker-compose.dev.yml stop
```

Les données sont conservées pour la prochaine fois.

### Depuis IntelliJ IDEA

Ouvrir le dossier `backend`, démarrer la base (étape 1), puis lancer `MilestoneApplication` avec le profil actif `demo`.

## Comptes de démonstration

Ils sont dans le [README principal](../README.md#comptes-de-démonstration). Ils ne sont créés que si la base est vide.

## Tests

```powershell
mvn test
```

Docker doit être démarré. Les tests créent leur propre base temporaire : ils ne touchent pas à vos données.

## Configuration

Toutes les valeurs ont un défaut adapté au développement. Elles se changent par variable d'environnement.

| Variable | Défaut | Rôle |
|---|---|---|
| `PORT` | `8081` | Port du backend |
| `DB_URL` | `jdbc:postgresql://localhost:15432/milestone` | Adresse de la base |
| `DB_USER`, `DB_PASSWORD` | `milestone` | Accès à la base |
| `MILESTONE_ADMIN_EMAIL`, `MILESTONE_ADMIN_PASSWORD` | vides | Premier administrateur, sans le profil `demo` |

## En cas de problème

| Message | Solution |
|---|---|
| `Connection to localhost:15432 refused` | La base n'est pas démarrée : refaire l'étape 1. |
| `Port 8081 was already in use` | Un autre programme utilise le port. Le fermer, ou définir `PORT` ici et `BACKEND_URL` côté frontend. |
| `error during connect` ou `docker daemon` | Démarrer Docker Desktop. |
