# Milestone

Internship management and student follow-up. Spring Boot mini-project, IIT, 2026/2027.

| Part | Technology | Rendering |
|---|---|---|
| Login and administration | Spring MVC, Thymeleaf | SSR |
| Home, about, teacher and student spaces | Next.js (static export), React Bits | CSR for the data |
| API, business logic, persistence | Spring Boot 4.2, Spring Security, Spring Data JPA, Flyway | |
| Database | PostgreSQL 17 | |
| Deployment | Docker Compose, Nginx | |

The architecture choices are explained in [docs/adr](docs/adr) (in French).

## Run the application

Prerequisite: Docker Desktop is running.

```
docker compose up --build -d
```

Open http://localhost:8088. To change the port, set the `MILESTONE_PORT` variable.

### Demo accounts

Shared password: `milestone-demo`

| Role | Email |
|---|---|
| Administrator | `admin@milestone.test` |
| Teacher | `enseignant@milestone.test` |
| Student | `etudiant@milestone.test` |

The sample data is only created on an empty database. To start over (deletes all data): `docker compose down -v`.

### Start with a clean database

Create a `.env` file next to `docker-compose.yml`:

```
MILESTONE_PROFILE=
MILESTONE_ADMIN_EMAIL=your-email
MILESTONE_ADMIN_PASSWORD=your-password
DB_PASSWORD=a-password
```

## Update the Docker images

The images contain a copy of the code, so they must be rebuilt after a change.

```
docker compose up --build -d
```

The data in the database is kept.

## Develop without rebuilding the images

Run each project locally, in its own terminal, then open http://localhost:3000:

1. [backend/README.md](backend/README.md): database and Spring Boot
2. [frontend/README.md](frontend/README.md): Next.js

## Test

```
cd backend
mvn test
```

Docker must be running: the persistence tests use a real PostgreSQL (Testcontainers).

| Class | Level |
|---|---|
| `StageTest` | Business rules, without Spring |
| `EtudiantServiceTest` | Service, with repositories mocked by Mockito |
| `StageRepositoryTest` | Persistence: schema, constraints, queries |
| `ApplicationTest` | Full application: security, SSR pages, API |

## Code organization

```
backend/src/main/java/tn/iit/milestone
  web         MVC controllers (Thymeleaf)
  api         REST controllers
  service     use cases and conversion to DTOs
  domain      JPA entities and business rules
  repository  data access
  dto         objects exchanged with the views and the API
  security    authentication and permissions
  config      settings and demo data
  exception   business errors
frontend/src
  app         pages
  components  shared components, including reactbits/
  lib         HTTP calls and API types
```

### Files shared by both interfaces

The reference version is in `backend/src/main/resources/static/assets`. After a change, copy it over:

| File | Copy | Purpose |
|---|---|---|
| `css/milestone.css` | `frontend/src/styles` | Colors, components, navigation |
| `js/dom-glass.js` | `frontend/src/lib/partage` | Navigation glass effect |
| `js/interactions.js` | `frontend/src/lib/partage` | Sliding tabs, hold to confirm |

### Glass effect and browsers

The login card (`liquid-glass.js`) uses WebGL and works in all recent browsers. The navigation bar bends the page behind it in Chrome, Edge and Brave; Firefox and Safari show a simple blur. Login still works without JavaScript.

## REST API

Authentication is session-based. Write requests require the `X-XSRF-TOKEN` header, whose value is in the `XSRF-TOKEN` cookie. Errors follow RFC 9457. Every write request returns the updated internship.

| Method | URL | Role | Action |
|---|---|---|---|
| GET | `/api/moi` | All | Logged-in user |
| GET | `/api/etudiant/stages` | Student | Own internships |
| GET | `/api/etudiant/stages/{id}` | Student | Internship details |
| POST | `/api/etudiant/stages/{id}/avancements` | Student | Report progress |
| POST | `/api/etudiant/stages/{id}/livrables` | Student | Submit a deliverable |
| DELETE | `/api/etudiant/livrables/{id}` | Student | Remove a deliverable |
| POST | `/api/etudiant/etapes/{id}/soumission` | Student | Submit a step |
| GET | `/api/enseignant/stages` | Teacher | Supervised internships |
| GET | `/api/enseignant/stages/{id}` | Teacher | Supervised internship details |
| POST | `/api/enseignant/etapes/{id}/validation` | Teacher | Approve a step |
| POST | `/api/enseignant/etapes/{id}/renvoi` | Teacher | Request changes to a step |
| POST | `/api/enseignant/stages/{id}/observations` | Teacher | Add an observation |
| POST | `/api/enseignant/stages/{id}/reunions` | Teacher | Schedule a meeting |
| PUT | `/api/enseignant/reunions/{id}` | Teacher | Edit a meeting |
| DELETE | `/api/enseignant/reunions/{id}` | Teacher | Delete a meeting |

## Credits

- Home page photo: [Abdullah Öğük, Unsplash](https://unsplash.com/photos/red-and-brown-concrete-building-qPNGfFMbg70). Original in `frontend/hero-original.jpg`.
- Components: [React Bits](https://reactbits.dev).
- Font: Overpass, OFL license.
