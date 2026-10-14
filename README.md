# Restaurant management

React site and Spring Boot API for the manager's daily papers, vendors, prices, staff, and attendance. PostgreSQL is the database.

Another agent should start at [docs/HANDOVER.md](docs/HANDOVER.md). Product rules are in [docs/PRD.md](docs/PRD.md), the system in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), open work in [docs/TASKS.md](docs/TASKS.md), and the visual system in [docs/DESIGN_SYSTEM.md](docs/DESIGN_SYSTEM.md).

## Layout

- `frontend` — React, Vite, React Router, Oxlint
- `backend` — Spring Boot REST API
- `docker-compose.yml` — local PostgreSQL 16

The first launch creates two local accounts if the users table is empty:

- Admin: `admin@localhost` / `admin`
- Manager: `manager@localhost` / `manager`

Change these before any shared use. Environment variables are listed in `.env.example`. The API does not load that file unless the variables are exported.

Prices, vendors, cutoff times, and reopening a day are admin actions. The manager uploads the purchase-order photo, vendor bill photos, and the expense sheet, and records staff attendance. Reading those photos is not built yet. See `docs/TASKS.md`.

## Prerequisites

- Node.js
- Java 21. On this Mac that is Homebrew `openjdk@21`.
- Docker, for the database in `docker-compose.yml`. If Docker is not available, Postgres 16 has to be running on localhost with the same database name and user.

```sh
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
```

## Run locally

Start the database:

```sh
docker compose up -d
```

The local database name, user, and password are all `restaurant` / `restaurant_management`. These values are for this machine only.

Start the API:

```sh
cd backend
gradle bootRun
```

`./gradlew` is included for other machines. On this Mac, Homebrew Gradle is the command that runs the build. The wrapper cannot download Gradle until this JDK trusts `services.gradle.org`.

Start the site:

```sh
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. The site proxies `/api` to http://localhost:8080.

## Checks

```sh
cd frontend && npm run lint
cd backend && gradle test
```
