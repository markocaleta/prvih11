# Prvih11

![CI](https://github.com/markocaleta/prvih11/actions/workflows/ci.yml/badge.svg)

Fantasy football for the Croatian HNL. Pick a 15-player squad within a budget,
choose your starting XI and collect points each gameweek.

- **Demo league**: a fictional 10-club league with simulated matches.
- **Real league**: scored from real HNL matches (planned).

## Tech stack

Java 25 · Spring Boot 4.2 · PostgreSQL 17 · Flyway · Hibernate · Testcontainers · JUnit 5 · springdoc-openapi · GitHub
Actions

## Status

- ✅ Domain model and database schema (Flyway)
- ✅ Round-robin fixture scheduler and deterministic league generator
- ✅ Squad rules: budget, position quotas, club limit, formation
- ✅ REST API: player search, clubs, next gameweek, create and update fantasy team
- ✅ Error handling with RFC 9457 Problem Details
- ✅ Integration tests against a real PostgreSQL (Testcontainers)
- ✅ Gameweek deadlines: pessimistic locking and lineup snapshots, with concurrency tests
- ⏳ Authentication (JWT)
- ⏳ Real HNL data import
- ⏳ Match simulation and live scoring with Kafka

## Highlights

- **Squad validation reports all rule violations at once.** Violations are a sealed
  type hierarchy, mapped to messages with an exhaustive pattern-matching switch,
  so adding a new rule without handling it fails at compile time.
- **Consistent error responses.** 400 lists invalid fields, 404/409 explain what is
  missing or conflicting, 422 lists every broken game rule.
- **Optimistic locking against lost updates.** Squad updates carry the version the
  client last saw. A stale version returns 409 instead of silently overwriting changes.
- **No N+1 queries.** Player, match and team endpoints load related clubs in a single
  query using entity graphs.
- **Dynamic filtering** with JPA Specifications, pagination, and a whitelist of
  sortable fields.
- **Deterministic seed data.** The league generator is seeded, so every run produces
  the same league and tests are reproducible.
- **Deadline-safe locking.** At the deadline a scheduled job takes a `FOR UPDATE` lock on the
  gameweek and snapshots all squads; squad changes hold a `FOR SHARE` lock on the same row,
  so a change is either fully in the snapshot or applies to the next gameweek. Covered by
  tests that run concurrent threads against a real PostgreSQL database.

## API

With the app running, the API docs are at `http://localhost:8080/swagger-ui.html`.

| Method | Endpoint                  | Description                                               |
|--------|---------------------------|-----------------------------------------------------------|
| GET    | `/api/players`            | Search players (position, club, price, rating; paginated) |
| GET    | `/api/clubs`              | List clubs                                                |
| GET    | `/api/gameweeks/next`     | Next gameweek with fixtures                               |
| POST   | `/api/teams`              | Create a fantasy team                                     |
| GET    | `/api/teams/me?seasonId=` | Get your team                                             |
| PUT    | `/api/teams/me/squad`     | Replace your squad                                        |

## Running locally

Requirements: Java 25, Docker.

```bash
cp .env.example .env        # then set DB_PASSWORD
docker compose up -d
cd core
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

The `dev` profile loads the demo league and a demo user on first start.

Run tests (Docker must be running):

```bash
cd core
./mvnw verify
```