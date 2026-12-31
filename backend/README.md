# Milestone, backend

Spring Boot 4.2: business rules, REST API, login page and administration (Thymeleaf), PostgreSQL database.

## Prerequisites

- Java 21 or later (`java -version`)
- Maven 3.9 (`mvn -version`)
- Docker Desktop running, for the database and the tests

## Run locally

Run all commands from the `backend` folder.

**1. Start the database** (PostgreSQL on port 15432)

```powershell
docker compose -f ../docker-compose.dev.yml up -d --wait
```

**2. Start Spring Boot** with the demo data

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
```

The backend is ready when the console shows `Started MilestoneApplication`. To check: http://localhost:8081/actuator/health returns `UP`.

**3. Open the application** by also starting the [frontend](../frontend/README.md), then go to http://localhost:3000.

Port 8081 alone is enough to test the API and the administration, but the home page, the teacher and student spaces and the photos come from the frontend.

**Stop**: `Ctrl+C`, then for the database:

```powershell
docker compose -f ../docker-compose.dev.yml stop
```

The data is kept for next time.

### From IntelliJ IDEA

Open the `backend` folder, start the database (step 1), then run `MilestoneApplication` with the `demo` profile active.

## Demo accounts

They are listed in the [main README](../README.md#demo-accounts). They are only created if the database is empty.

## Tests

```powershell
mvn test
```

Docker must be running. The tests create their own temporary database and do not touch your data.

## Configuration

Every value has a default suited to development. Change them with environment variables.

| Variable | Default | Purpose |
|---|---|---|
| `PORT` | `8081` | Backend port |
| `DB_URL` | `jdbc:postgresql://localhost:15432/milestone` | Database address |
| `DB_USER`, `DB_PASSWORD` | `milestone` | Database credentials |
| `MILESTONE_ADMIN_EMAIL`, `MILESTONE_ADMIN_PASSWORD` | empty | First administrator, without the `demo` profile |

## Troubleshooting

| Message | Solution |
|---|---|
| `Connection to localhost:15432 refused` | The database is not running: repeat step 1. |
| `Port 8081 was already in use` | Another program is using the port. Close it, or set `PORT` here and `BACKEND_URL` on the frontend side. |
| `error during connect` or `docker daemon` | Start Docker Desktop. |
