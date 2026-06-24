# Research: Work Projects API

**Date**: 2026-06-19
**Feature**: Work Projects API
**Branch**: init-spring-boot-be

---

## Decision 1: Database Engine & Hosting

**Decision**: MySQL 8.4 (LTS) in a Docker container, managed via Docker Compose.

**Rationale**: The user explicitly specified MySQL + Docker. MySQL 8.4 is the
current LTS release, stable for a long-running self-hosted service. Docker
Compose provides a single-command startup for both the application and the
database, fulfilling the "operable by one person" constitution requirement.
A named Docker volume persists data across container restarts.

**Alternatives considered**:
- PostgreSQL: recommended in the constitution as default but overridden by user
  preference. MySQL 8.4 is fully supported by Spring Data JPA / Hibernate 7.
- SQLite: simpler but lacks networked access and is inappropriate for a
  Spring Data JPA service that may eventually scale.
- Bare MySQL install: more permanent but harder to start/stop/reset during
  development and harder to document for disaster recovery.

---

## Decision 2: Tags Storage Strategy

**Decision**: `@ElementCollection` with a dedicated `project_tags` join table.

**Rationale**: Tags are a list of strings owned by a Project. `@ElementCollection`
maps naturally to this in JPA — no extra entity class, no custom type
converters, and the data is stored in a normalized `project_tags` table that
is easy to query and back up. MySQL 8 JSON columns would be simpler to declare
but require a custom type converter and are harder to query with JPQL/Spring
Data. Comma-separated strings in a single column are brittle and violate
first-normal-form.

**Alternatives considered**:
- JSON column in MySQL 8: avoids a join table but requires `@Convert` or
  `@JdbcTypeCode(SqlTypes.JSON)`. Overkill for a small portfolio.
- Single VARCHAR with comma-separated values: simple but makes tag-based
  queries fragile and violates the data-integrity principle.

---

## Decision 3: Schema Migration Tool

**Decision**: Flyway (Spring Boot auto-configuration), versioned SQL migrations.

**Rationale**: The constitution requires schema changes to be "intentional and
reversible." Flyway versioned migrations (V1__, V2__, …) provide a traceable,
repeatable schema history that satisfies this. Spring Boot 4.x auto-configures
Flyway when the dependency is present — zero additional setup. Migration files
live under `src/main/resources/db/migration/` and are committed to version
control alongside the code that requires them.

Production JPA setting: `spring.jpa.hibernate.ddl-auto=validate` — Hibernate
verifies the schema matches the entity model but never auto-alters it.

Test setting: `spring.jpa.hibernate.ddl-auto=create-drop` with an in-memory
H2 database (or a dedicated Docker test MySQL) so tests are fully isolated.

**Alternatives considered**:
- Liquibase: more powerful but heavier for a solo project.
- `ddl-auto=create-drop` in production: too destructive; risks data loss on
  restart. Explicitly forbidden for non-test profiles.
- `ddl-auto=update`: silently alters schema; violates the intentionality
  requirement of the constitution.

---

## Decision 4: Write-Endpoint Authentication

**Decision**: HTTP Basic Auth with credentials supplied via environment variables.

**Rationale**: The portfolio author is the sole writer. A single
username/password pair loaded from environment variables (never committed to
the repo) is the simplest arrangement that satisfies Principle V — secrets not
in source, write ops authenticated. Spring Security configures HTTP Basic Auth
in fewer than 20 lines. No token rotation, no session store, no refresh-token
flow needed.

The read endpoint (`GET /api/v1/projects`) is public (no credentials required),
matching the spec: "project list endpoint MAY be accessed without authentication."

**Alternatives considered**:
- JWT: appropriate for multi-user or token-revocation scenarios. Significant
  additional complexity for a single-author admin surface.
- Static Bearer token / API key via `Authorization: Bearer <token>`: viable
  but requires a custom filter and offers little advantage over Basic Auth for
  a private admin endpoint accessed only by the author.
- Spring Security's `UserDetailsService` with a database-backed user store:
  over-engineered for one user.

---

## Decision 5: API Versioning

**Decision**: URL-path prefix `/api/v1/` for all endpoints.

**Rationale**: Consistent with Principle I (stable, versioned JSON). URL versioning
is the simplest and most visible option — no header negotiation needed. A
personal portfolio API will rarely need v2, but having a version prefix from
day one costs nothing and prevents a breaking rename later.

**Alternatives considered**:
- Header-based (`Accept: application/vnd.portfolio.v1+json`): more RESTful
  purist but harder to test in a browser or simple curl call.
- No versioning: violates the constitution's breaking-change policy.

---

## Decision 6: Test Database Strategy

**Decision**: H2 in-memory database with MySQL compatibility mode for unit and
slice tests; real MySQL Docker container for integration/CI tests.

**Rationale**: H2 with `MODE=MySQL` provides fast, isolated test execution with
no Docker dependency for unit and MVC slice tests. For full end-to-end
integration tests (or future CI), Testcontainers can spin up a real MySQL 8.4
container — keeping tests faithful to production without requiring a persistent
local MySQL service.

For v1, start with H2 for all tests; Testcontainers integration can be added
when the test suite matures.

**Alternatives considered**:
- Real MySQL for all tests: slower startup, requires Docker running during
  every test run.
- No DB tests: violates Principle III ("repository with non-trivial queries
  MUST have a test against a real or test database").
