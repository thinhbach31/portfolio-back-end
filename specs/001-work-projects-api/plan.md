# Implementation Plan: Work Projects API

**Branch**: `init-spring-boot-be` | **Date**: 2026-06-19 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `specs/001-work-projects-api/spec.md`

## Summary

Implement a CRUD REST API for the `projects` domain of a self-hosted portfolio
back-end. Projects (title, tags, date, description, GitHub URL) are persisted in
a MySQL 8.4 Docker container via Spring Data JPA. The list endpoint is public;
create, update, and delete require HTTP Basic Auth. Flyway manages schema
migrations. Tech stack: Kotlin / JVM 21 / Spring Boot 4.1 / Gradle.

## Technical Context

**Language/Version**: Kotlin 2.3.21 / JVM 21
**Primary Dependencies**: Spring Boot 4.1 (Web MVC, Data JPA, Security), Flyway,
  MySQL Connector/J, H2 (test scope)
**Storage**: MySQL 8.4 in Docker (docker-compose), named volume for persistence
**Testing**: JUnit 5 via Spring Boot Test (`spring-boot-starter-data-jpa-test`,
  `spring-boot-starter-webmvc-test`); H2 in-memory with MySQL compat mode
**Target Platform**: Linux (author's personal computer); self-hosted
**Project Type**: web-service (REST API, back-end only)
**Performance Goals**: Single-author admin surface; no concurrent write load.
  Read endpoint targets < 500 ms for a list of < 100 projects under local network
  conditions.
**Constraints**: Minimal resource footprint; must restart cleanly on reboot;
  no secrets in source control
**Scale/Scope**: < 100 projects; single front-end consumer; no pagination in v1

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| I. API-First Contract Design | ✅ PASS | Contracts defined in `contracts/projects-api.md` before implementation. Endpoint shapes and error responses specified. |
| II. Domain-Modular Architecture | ✅ PASS | All projects code lives under `src/.../projects/` package. No cross-domain calls. Common error handling in `common/` package. |
| III. Pragmatic Test Discipline | ✅ PASS | Endpoint integration tests (`ProjectControllerTest`) and repository test (`ProjectRepositoryTest`) planned. `./gradlew test` gate before merge. |
| IV. Self-Hosted Operability | ✅ PASS | Single-command startup via Docker Compose + `./gradlew bootRun`. Backup/restore documented in `quickstart.md`. Secrets via env vars. |
| V. Data Integrity & Security | ✅ PASS | Input validated at controller boundary (Bean Validation). Secrets in `.env` (git-ignored). Write ops behind HTTP Basic Auth. JPA parameterized queries only — no raw SQL from user input. |

No violations. No Complexity Tracking entry required.

## Project Structure

### Documentation (this feature)

```text
specs/001-work-projects-api/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── contracts/
│   └── projects-api.md  # Phase 1 output
└── tasks.md             # Phase 2 output (/speckit-tasks command)
```

### Source Code (repository root)

```text
src/
├── main/
│   ├── kotlin/com/example/portfoliobackend/
│   │   ├── projects/
│   │   │   ├── Project.kt                  # JPA entity
│   │   │   ├── ProjectRepository.kt        # Spring Data JPA repository
│   │   │   ├── ProjectService.kt           # Domain service
│   │   │   ├── ProjectController.kt        # REST controller
│   │   │   └── dto/
│   │   │       ├── ProjectRequest.kt       # Create/update request DTO
│   │   │       └── ProjectResponse.kt      # Response DTO
│   │   ├── common/
│   │   │   └── error/
│   │   │       ├── ErrorResponse.kt        # Structured error body
│   │   │       └── GlobalExceptionHandler.kt # @ControllerAdvice
│   │   ├── config/
│   │   │   └── SecurityConfig.kt           # HTTP Basic Auth config
│   │   └── PortfolioBackEndApplication.kt  # Entry point (existing)
│   └── resources/
│       ├── application.yaml                # Base config (env-var placeholders)
│       └── db/
│           └── migration/
│               └── V1__create_projects_table.sql
├── test/
│   └── kotlin/com/example/portfoliobackend/
│       ├── projects/
│       │   ├── ProjectControllerTest.kt    # MVC slice + integration tests
│       │   └── ProjectRepositoryTest.kt    # JPA slice test (H2)
│       └── PortfolioBackEndApplicationTests.kt (existing)

docker/
└── docker-compose.yml                      # MySQL 8.4 + named volume

.env                                        # git-ignored; holds secrets
.gitignore                                  # must include .env
```

**Structure Decision**: Domain-modular single-project layout (Option 1 adapted).
Source is organized by domain (`projects/`, `common/`, `config/`) under the
existing Spring Boot package root — satisfying Principle II without a
multi-module Gradle setup (unnecessary complexity for one domain at this stage).

## Phase 0 Output

See [research.md](research.md) — all NEEDS CLARIFICATION items resolved:

- Storage: MySQL 8.4 in Docker (user-specified)
- Tags: `@ElementCollection` join table
- Migration: Flyway versioned SQL
- Auth: HTTP Basic Auth, credentials from env vars
- API versioning: URL prefix `/api/v1/`
- Test DB: H2 with MySQL compat mode

## Phase 1 Output

- [data-model.md](data-model.md) — entity definitions, SQL migration, validation rules
- [contracts/projects-api.md](contracts/projects-api.md) — full REST contract (4 endpoints)
- [quickstart.md](quickstart.md) — startup, test, backup/restore commands
