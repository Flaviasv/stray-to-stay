# StrayToStay

A web platform connecting pet shelters with adopters and foster caregivers.

## Team — Group 7
- Flavia Viana — Project Manager
- Aikaterini Ioannidis — Frontend
- Ahmad Abu-Khater — Frontend
- Ali Cagri Demir — Backend
- Thomas Longtin — Backend

## Tech Stack
- Frontend: HTML, CSS, Vanilla JavaScript, JSP, JSTL
- Backend: Java, Jakarta Servlets, Apache Tomcat
- Database: PostgreSQL
- Build & containerization: Maven, Docker
- Architecture: Monolithic, MVC

## Features
- **Authentication** — register as an adopter or shelter staff member, log in and log out. Passwords are hashed, sessions carry CSRF protection, and pages are restricted by role.
- **Animal Listings** — shelter staff add, edit, and change the status of pets, and upload photos that are shown on each pet's detail page.
- **Search & Filtering** — browse all available pets and filter by keyword, species, breed, size, age, city, and whether they are good with kids or other pets.
- **Applications** — adopters and foster caregivers submit an inquiry for a pet; shelter staff review and respond, and each inquiry ends in a final approved or denied outcome.
- **Shelter Profiles** — shelter staff edit their shelter's information, address, and operating hours.
- **Reviews** — adopters rate a shelter from 1 to 5 stars with an optional comment, and the shelter page shows the average rating.

## Branch Strategy
- `main` — stable branch, only receives pull requests from `test`
- `test` — integration branch; feature branches merge here via pull request
- `feature/<area>-<name>` — created off `test` (e.g. `feature/backend-login`, `feature/frontend-pet-list`)

See [CONTRIBUTING.md](CONTRIBUTING.md) for the full workflow and the frontend/backend ownership rules.

## Project Structure
```
stray-to-stay/
├── .github/                 CODEOWNERS, PR template, CI workflow (mvn package on every PR)
├── db/                      01_schema.sql, 02_seed.sql — run automatically by the db container
├── docs/diagrams/           architecture, class, ER, activity and sequence diagrams (png + svg)
├── perf/                    search load test: 5,000 extra pets + a Python script
├── k8s/                     Kubernetes manifests (namespace, Postgres, app, service)
├── src/main/java/com/group7/straytostay/
│   ├── controller/          servlets                      (backend)
│   ├── filter/              auth + CSRF filters           (backend)
│   ├── service/             business rules                (backend)
│   ├── dao/                 data access, PreparedStatement (backend)
│   ├── model/               immutable models, enums       (backend)
│   └── util/                connection pool, hashing, validation (backend)
├── src/main/resources/      logback.xml
├── src/main/webapp/
│   ├── WEB-INF/web.xml      session + error-page config   (backend)
│   ├── WEB-INF/views/       JSP pages by area             (frontend)
│   ├── static/css|js|img    stylesheets, scripts, images  (frontend)
│   └── index.jsp            landing page                  (frontend)
├── src/test/java/           JUnit 5 + Mockito tests
├── pom.xml                  Maven build (Java 17, WAR)
├── Dockerfile               two-stage build: Maven -> Tomcat 10.1
└── docker-compose.yml       app + PostgreSQL 16
```

## Setup
Requires Docker Desktop. Nothing else needs to be installed.

```bash
git clone https://github.com/Flaviasv/stray-to-stay.git
cd stray-to-stay
cp .env.example .env
docker compose up --build
```

- App: http://localhost:8080 (health check: http://localhost:8080/health)
- Database: `localhost:5432`, database/user/password from `.env`
- Sample logins (seed data): `staff@ottawahumane.example` and `adopter@example.com`, password `Password1!`

Reset the database: `docker compose down -v && docker compose up --build`
Run the test suite: `mvn test`

## Kubernetes Deployment
The live deployment runs on Kubernetes from the manifests in `k8s/`. The app image is
published to Docker Hub (`flaviaviana/stray-to-stay-app`), and database credentials are
read from a `stray-to-stay-env` Secret on the cluster. Apply in order:

```bash
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/postgres.yaml
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml
```
