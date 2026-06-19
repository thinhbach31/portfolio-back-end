<!--
SYNC IMPACT REPORT
==================
Version change: (template) → 1.0.0
Bump rationale: Initial ratification. First concrete constitution replacing the
  unfilled template; establishes the full set of governing principles, so the
  baseline is 1.0.0.

Modified principles:
  - [PRINCIPLE_1_NAME] → I. API-First Contract Design
  - [PRINCIPLE_2_NAME] → II. Domain-Modular Architecture
  - [PRINCIPLE_3_NAME] → III. Pragmatic Test Discipline
  - [PRINCIPLE_4_NAME] → IV. Self-Hosted Operability
  - [PRINCIPLE_5_NAME] → V. Data Integrity & Security

Added sections:
  - Technology & Hosting Constraints (replaces [SECTION_2_NAME])
  - Development Workflow & Quality Gates (replaces [SECTION_3_NAME])

Removed sections: none

Templates requiring updates:
  - ✅ .specify/templates/plan-template.md (Constitution Check gate references
       generic principles; compatible — no edit required)
  - ✅ .specify/templates/spec-template.md (no mandatory-section conflict)
  - ✅ .specify/templates/tasks-template.md (task categories cover testing,
       API, persistence; compatible — no edit required)
  - ✅ .specify/templates/commands/*.md (no such directory present; nothing to
       reconcile)

Follow-up TODOs: none. RATIFICATION_DATE set to initial adoption date.
-->

# Portfolio Back-End Constitution

## Core Principles

### I. API-First Contract Design

The back-end exists to serve a single consumer: the portfolio front-end. Every
capability MUST be exposed as an explicit, documented HTTP/REST endpoint before
it is implemented.

- Endpoints MUST be defined by their request/response contract (path, method,
  status codes, JSON shape) first; implementation follows the contract.
- Responses MUST use stable, versioned JSON. Breaking a published contract MUST
  follow the versioning rules in Governance.
- The four content domains — git projects, music, writing, and "about me" — MUST
  each have clearly separated, predictable endpoints. No domain leaks into
  another's contract.
- Errors MUST return meaningful HTTP status codes and a consistent JSON error
  body; never expose stack traces or internal details to clients.

Rationale: A portfolio site is a long-lived public face. A stable, documented
contract lets the front-end evolve independently and keeps the API
understandable months later.

### II. Domain-Modular Architecture

Code MUST be organized by business domain (projects, music, writing, about), not
by technical layer alone.

- Each domain MUST be self-contained: its own controllers, services, persistence,
  and models, with a clear public boundary.
- Cross-domain calls MUST go through a domain's public service interface, never
  directly into another domain's persistence or internals.
- Shared concerns (configuration, error handling, common types) live in a clearly
  named common/shared module and MUST NOT carry domain-specific logic.

Rationale: Modular domains keep a solo-maintained codebase navigable and let new
content types be added without destabilizing existing ones.

### III. Pragmatic Test Discipline

Tests are required where they protect behavior that is expensive to debug or easy
to break silently. Full TDD is encouraged but not mandated; coverage of critical
paths is.

- Every REST endpoint MUST have at least one integration test asserting its
  contract (status code and response shape).
- Every persistence repository with non-trivial queries MUST have a test against a
  real or test database instance.
- Domain service logic with branching or validation rules MUST have unit tests.
- A change MUST NOT be merged while its associated tests fail. `./gradlew test`
  MUST pass before merge.

Rationale: As a solo project, time is finite; testing effort is concentrated on
contracts and data integrity where regressions are costly and silent, rather than
on exhaustive coverage of trivial code.

### IV. Self-Hosted Operability

The service and its database are hosted on personal hardware. Everything MUST be
operable, recoverable, and observable by a single person.

- The application MUST start with a single documented command and externalized
  configuration (environment variables / `application.yaml` profiles); no values
  may require source edits to change between environments.
- The database MUST be self-hostable, and a documented backup-and-restore
  procedure MUST exist before any real content is stored.
- Structured logging MUST be emitted for startup, requests, and errors so that a
  single operator can diagnose issues from logs alone.
- Dependencies MUST be kept minimal and justified; each added runtime dependency
  is a maintenance and resource cost on constrained personal hardware.

Rationale: Self-hosting means the author is also the ops team. Simple startup,
reliable backups, and clear logs are non-negotiable for keeping the site alive.

### V. Data Integrity & Security

The API is internet-facing; content and the host machine MUST be protected.

- All external input MUST be validated at the API boundary before reaching domain
  logic or persistence.
- Secrets (database credentials, API keys) MUST NOT be committed to the
  repository; they MUST be supplied via environment or untracked configuration.
- Write/admin operations MUST be authenticated and MUST NOT be exposed as
  unauthenticated public endpoints.
- Database access MUST use parameterized queries / JPA bindings; no string-built
  SQL from user input.

Rationale: A self-hosted public service shares the host's network and disk; a
single injection or leaked credential can compromise far more than the website.

## Technology & Hosting Constraints

- Language & runtime: Kotlin on the JVM, Java toolchain 21.
- Framework: Spring Boot 4.x with Spring Web MVC and Spring Data JPA.
- Build: Gradle (Groovy DSL) via the committed `gradlew` wrapper. The wrapper MUST
  be the canonical build entry point.
- Database: a self-hostable relational database accessed through JPA. PostgreSQL
  is the recommended default; any chosen engine MUST run on the author's hardware
  and support scripted backup/restore.
- Hosting: the service and database run on the author's personal computer.
  Resource footprint, startup reliability, and restart-after-reboot behavior MUST
  be considered for any new dependency or feature.
- Serialization: JSON via the configured Jackson/Kotlin module; entity classes
  MUST NOT be returned directly when doing so would leak internal fields — use
  explicit response models where shapes differ from entities.

## Development Workflow & Quality Gates

- Branching: work happens on feature branches; `develop` is the integration
  branch and the default base for merges.
- Quality gate: `./gradlew build` (compile + test) MUST pass before a branch is
  merged. No merge with failing tests or compilation errors.
- Review: each change MUST be reviewed against this constitution before merge.
  For solo work this is an explicit self-review checklist, not an informal glance.
- Configuration changes MUST be reflected in `application.yaml` / profile docs in
  the same change, never left undocumented.
- Database schema changes MUST be intentional and reversible; the backup procedure
  MUST be runnable before applying a schema change to live data.

## Governance

This constitution supersedes ad-hoc practice for the portfolio back-end. When a
decision conflicts with these principles, the constitution wins unless it is
formally amended.

- Amendments MUST be made by editing this file, accompanied by a Sync Impact
  Report and a version bump.
- Versioning policy (semantic):
  - MAJOR: removing or redefining a principle in a backward-incompatible way.
  - MINOR: adding a new principle or materially expanding guidance.
  - PATCH: clarifications, wording, and non-semantic refinements.
- Compliance: every merge MUST verify adherence to the principles above. Any
  deliberate deviation MUST be documented in the change description with its
  justification; unjustified complexity MUST be removed rather than merged.
- Runtime guidance for AI-assisted development lives in `CLAUDE.md` and the active
  plan; those documents MUST stay consistent with this constitution.

**Version**: 1.0.0 | **Ratified**: 2026-06-19 | **Last Amended**: 2026-06-19