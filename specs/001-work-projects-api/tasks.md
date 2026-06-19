# Tasks: Work Projects API

**Input**: Design documents from `specs/001-work-projects-api/`
**Prerequisites**: plan.md ✅ | spec.md ✅ | research.md ✅ | data-model.md ✅ | contracts/ ✅ | quickstart.md ✅

**Note on tests**: The project constitution (Principle III — Pragmatic Test Discipline)
mandates integration tests for all REST endpoints and repository tests for non-trivial
queries. Test tasks are included as non-negotiable, not optional.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no incomplete dependencies)
- **[Story]**: Which user story this task serves (US1–US4)
- File paths use the Spring Boot package root:
  `src/main/kotlin/com/example/portfoliobackend/` → abbreviated as `src/.../`
  `src/test/kotlin/com/example/portfoliobackend/` → abbreviated as `test/.../`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Add all new dependencies and configuration so the project compiles
and the database container starts before any domain code is written.

- [x] T001 Add dependencies to `build.gradle`: `spring-boot-starter-security`, `flyway-core`, `flyway-mysql`, `mysql-connector-j` (runtime); `h2` (testRuntimeOnly); remove any redundant test starters if present
- [x] T002 Create `docker/docker-compose.yml` — MySQL 8.4 service with `MYSQL_ROOT_PASSWORD`, `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD` from env, port 3306, named volume `mysql_data`, and healthcheck as specified in `quickstart.md`
- [x] T003 [P] Create `src/main/resources/application.yaml` — replace placeholder with env-var bindings for `spring.datasource.url`, `spring.datasource.username`, `spring.datasource.password`, `spring.jpa.hibernate.ddl-auto=validate`, `spring.flyway.enabled=true`, and `admin.username`/`admin.password` for Basic Auth
- [x] T004 [P] Create `src/test/resources/application.yaml` — configure H2 in-memory datasource with `MODE=MySQL` JDBC URL, `spring.jpa.hibernate.ddl-auto=create-drop`, `spring.flyway.enabled=false` so tests run without Docker
- [x] T005 [P] Create `.env.example` at repo root documenting all required variables (`MYSQL_ROOT_PASSWORD`, `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`, `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `ADMIN_USERNAME`, `ADMIN_PASSWORD`); verify `.gitignore` already excludes `.env`

**Checkpoint**: `docker compose up -d mysql` starts the DB; `./gradlew compileKotlin` passes with new deps.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Schema, error handling, and security infrastructure that ALL user
stories share. Nothing domain-specific yet.

**⚠️ CRITICAL**: No user story work begins until this phase is complete.

- [x] T006 Create `src/main/resources/db/migration/V1__create_projects_table.sql` — exact DDL from `data-model.md`: `projects` table (id, title, date, description, github_url, created_at, updated_at) and `project_tags` table (project_id FK cascade, tag) with `utf8mb4_unicode_ci`
- [x] T007 [P] Create `src/main/.../common/error/ErrorResponse.kt` — data class with fields `status: Int`, `error: String`, `message: String`, `fieldErrors: List<FieldError>?`, `timestamp: LocalDateTime`; inner data class `FieldError(val field: String, val message: String)`
- [x] T008 [P] Create `src/main/.../common/error/ProjectNotFoundException.kt` — extends `RuntimeException`, accepts `id: Long`, message `"Project with id $id not found"`
- [x] T009 [P] Create `src/main/.../common/error/GlobalExceptionHandler.kt` — `@RestControllerAdvice`; handle `MethodArgumentNotValidException` → 400 with populated `fieldErrors`; `ProjectNotFoundException` → 404; `Exception` → 500 (no stack trace in body)
- [x] T010 Create `src/main/.../config/SecurityConfig.kt` — `@Configuration @EnableWebSecurity`; HTTP Basic Auth; `GET /api/v1/projects` permitAll; all other `POST|PUT|DELETE /api/v1/projects/**` require auth; in-memory `UserDetailsService` from `ADMIN_USERNAME`/`ADMIN_PASSWORD` env vars; CSRF disabled (stateless REST)

**Checkpoint**: `./gradlew build` compiles; an unauthenticated POST attempt to any path returns 401.

---

## Phase 3: User Story 1 — Browse Portfolio Projects (Priority: P1) 🎯 MVP

**Goal**: Public `GET /api/v1/projects` returns all projects ordered by date descending.

**Independent Test**: `curl http://localhost:8080/api/v1/projects` returns `[]` with a fresh DB, and returns correctly shaped project objects after seeding data.

### Tests

- [x] T011 [US1] Write `test/.../projects/ProjectRepositoryTest.kt` (`@DataJpaTest`) — verify `findAllByOrderByDateDesc()` returns empty list when no data, and returns projects newest-first when multiple rows exist

### Implementation

- [x] T012 [P] [US1] Create `src/main/.../projects/Project.kt` — `@Entity @Table(name="projects")`; fields per `data-model.md` (id, title, date: LocalDate, description, githubUrl, tags: MutableList<String> via `@ElementCollection @CollectionTable`, createdAt, updatedAt); Kotlin primary constructor; no-arg constructor via JPA plugin
- [x] T013 [P] [US1] Create `src/main/.../projects/dto/ProjectResponse.kt` — data class mirroring all Project fields; add a companion/static `fun from(project: Project): ProjectResponse` factory
- [x] T014 [US1] Create `src/main/.../projects/ProjectRepository.kt` — `interface ProjectRepository : JpaRepository<Project, Long>`; declare `fun findAllByOrderByDateDesc(): List<Project>`
- [x] T015 [US1] Create `src/main/.../projects/ProjectService.kt` — constructor-injected `ProjectRepository`; `fun getAllProjects(): List<ProjectResponse>` calling repository and mapping via `ProjectResponse.from`
- [x] T016 [US1] Create `src/main/.../projects/ProjectController.kt` — `@RestController @RequestMapping("/api/v1/projects")`; constructor-injected `ProjectService`; `@GetMapping fun listProjects(): List<ProjectResponse>`; write `test/.../projects/ProjectControllerTest.kt` (`@WebMvcTest(ProjectController::class)`) asserting GET returns 200 with `[]` and GET returns 200 with correct shape when service returns data

**Checkpoint**: `./gradlew test` passes; `curl http://localhost:8080/api/v1/projects` returns `[]`.

---

## Phase 4: User Story 2 — Add a New Project (Priority: P2)

**Goal**: Authenticated `POST /api/v1/projects` persists a new project and returns 201 with the created resource.

**Independent Test**: Authenticated POST with a valid payload returns 201 and the project appears in a subsequent GET.

### Tests

- [x] T017 [US2] Add POST tests to `test/.../projects/ProjectControllerTest.kt` — authenticated valid payload → 201 with id; missing `title` → 400 with `fieldErrors` naming `title`; invalid `githubUrl` → 400; unauthenticated POST → 401

### Implementation

- [x] T018 [US2] Create `src/main/.../projects/dto/ProjectRequest.kt` — data class with Bean Validation: `@field:NotBlank @field:Size(max=200) val title`, `@field:NotNull val tags: List<@Size(max=100) String>`, `@field:NotNull val date: LocalDate`, `@field:NotBlank @field:Size(max=5000) val description`, `@field:NotBlank @field:Pattern(regexp="https://github\\.com/.+") val githubUrl`
- [x] T019 [US2] Add `fun createProject(request: ProjectRequest): ProjectResponse` to `ProjectService.kt` — map request to `Project` entity, save, return `ProjectResponse.from(saved)`
- [x] T020 [US2] Add `@PostMapping @ResponseStatus(HttpStatus.CREATED) fun createProject(@Valid @RequestBody request: ProjectRequest): ProjectResponse` to `ProjectController.kt`

**Checkpoint**: Authenticated POST creates a project; unauthenticated POST returns 401; invalid payload returns 400 with field names.

---

## Phase 5: User Story 3 — Edit an Existing Project (Priority: P3)

**Goal**: Authenticated `PUT /api/v1/projects/{id}` updates the specified project and returns 200 with updated data.

**Independent Test**: PUT on an existing project changes the targeted fields; PUT on a non-existent id returns 404.

### Tests

- [x] T021 [US3] Add PUT tests to `test/.../projects/ProjectControllerTest.kt` — authenticated valid update → 200 with new values; non-existent id → 404; invalid field value → 400; unauthenticated → 401

### Implementation

- [x] T022 [US3] Add `fun updateProject(id: Long, request: ProjectRequest): ProjectResponse` to `ProjectService.kt` — call `findById(id)` throwing `ProjectNotFoundException` if absent; apply all non-null request fields to entity; save; return response
- [x] T023 [US3] Add `@PutMapping("/{id}") fun updateProject(@PathVariable id: Long, @Valid @RequestBody request: ProjectRequest): ProjectResponse` to `ProjectController.kt`

**Checkpoint**: PUT updates fields; PUT on missing id returns 404 JSON error body.

---

## Phase 6: User Story 4 — Remove a Project (Priority: P4)

**Goal**: Authenticated `DELETE /api/v1/projects/{id}` permanently removes the project and returns 204 No Content.

**Independent Test**: DELETE on an existing project returns 204 and the project no longer appears in GET; DELETE on a non-existent id returns 404.

### Tests

- [x] T024 [US4] Add DELETE tests to `test/.../projects/ProjectControllerTest.kt` — authenticated existing id → 204 empty body; non-existent id → 404; unauthenticated → 401

### Implementation

- [x] T025 [US4] Add `fun deleteProject(id: Long)` to `ProjectService.kt` — verify existence (throw `ProjectNotFoundException` if absent); call `repository.deleteById(id)`
- [x] T026 [US4] Add `@DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) fun deleteProject(@PathVariable id: Long)` to `ProjectController.kt`

**Checkpoint**: All four REST operations work end-to-end; `./gradlew test` remains green.

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: Logging, operational validation, security hygiene — all non-functional requirements from the constitution.

- [x] T027 [P] Add structured request logging to `ProjectController.kt` — log each incoming request (method, path, auth status) and response status at INFO level using SLF4J (no sensitive data in logs)
- [x] T028 [P] Verify `.gitignore` excludes `.env`; run `git status` and confirm no secret files are staged; update `.gitignore` if needed
- [x] T029 Run `./gradlew test` — ALL tests must pass (constitution Principle III gate); fix any failures before marking complete
- [x] T030 [P] Validate `quickstart.md` end-to-end: start Docker MySQL, run `./gradlew bootRun`, execute the `curl` commands from the quickstart, verify responses match documented contract; update quickstart if any step is wrong
- [x] T031 Run the backup command from `quickstart.md` against the running Docker container; confirm the output `.sql` file is non-empty and parseable (constitution Principle IV gate)

**Checkpoint**: All 31 tasks complete; `./gradlew test` green; constitution Principle III and IV gates satisfied.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: No dependencies — start immediately.
- **Phase 2 (Foundational)**: Requires Phase 1 complete — blocks all user stories.
- **Phase 3 (US1 — Browse)**: Requires Phase 2 complete. No dependency on US2/US3/US4.
- **Phase 4 (US2 — Create)**: Requires Phase 2 + US1 entity/DTO/repository complete (T012–T014).
- **Phase 5 (US3 — Edit)**: Requires Phase 4 complete (`ProjectRequest.kt` reused).
- **Phase 6 (US4 — Delete)**: Requires Phase 3 complete (service pattern established). Runs in parallel with Phase 5.
- **Phase 7 (Polish)**: Requires all user story phases complete.

### User Story Dependencies

- **US1 (P1)**: Independent after Foundational — no story dependencies.
- **US2 (P2)**: Depends on US1 entity, DTO, and repository being created (T012–T014).
- **US3 (P3)**: Depends on US2 `ProjectRequest.kt` (T018) — reuses the same request DTO.
- **US4 (P4)**: Depends on US1 service structure (T015) — adds a new method, no new entities.

### Within Each Story

- Create DTO/entity before service; service before controller.
- Write tests alongside or immediately after the unit under test (constitution mandates they pass before merge, not before coding).

### Parallel Opportunities

- T003, T004, T005 can run in parallel with each other (different files).
- T007, T008, T009, T010 can run in parallel within Phase 2 (different files; T010 can start once T007 is done for SecurityConfig to reference error types).
- T012 and T013 can run in parallel within US1 (entity and response DTO are independent).
- T027 and T028 can run in parallel in Polish phase.

---

## Parallel Example: Phase 2 Foundational

```bash
# Run these four tasks concurrently (different files, no inter-dependencies):
Task T007: Create ErrorResponse.kt + ProjectNotFoundException.kt
Task T008: Create GlobalExceptionHandler.kt
Task T009: Create SecurityConfig.kt
# T006 (SQL migration) also runs concurrently — pure SQL, no Kotlin deps
Task T006: Create V1__create_projects_table.sql
```

## Parallel Example: User Story 1 Setup

```bash
# Entity and response DTO have no dependency on each other:
Task T012: Create Project.kt entity
Task T013: Create ProjectResponse.kt DTO
# Then sequentially:
Task T014: ProjectRepository (needs entity)
Task T015: ProjectService (needs repository + DTO)
Task T016: ProjectController + test (needs service)
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational (CRITICAL — blocks all stories)
3. Complete Phase 3: User Story 1 (Browse Projects)
4. **STOP AND VALIDATE**: `curl http://localhost:8080/api/v1/projects` returns `[]`
5. The portfolio front-end can now display (an empty) projects list end-to-end.

### Incremental Delivery

1. Setup + Foundational → compiling app, DB schema ready
2. US1 (Browse) → public read endpoint live — front-end integration possible
3. US2 (Create) → author can add projects
4. US3 + US4 (Edit + Delete) → full CRUD admin surface complete
5. Polish → logging, backup verification, final green build

### Solo Developer Order (Recommended)

Since this is a solo project, follow phase order strictly P1 → P2 → P3 → P4 → Polish.
US3 and US4 can overlap slightly (both only add methods to the existing service and
controller), but complete US3 tests before starting US4 to keep `ProjectControllerTest`
changes focused.

---

## Notes

- `[P]` tasks write to different files — safe to run simultaneously with other `[P]` tasks in the same phase.
- `[Story]` label links each task to its user story for spec traceability.
- Constructor injection only — no `@Autowired` field injection anywhere (FR-009 / constitution).
- No Lombok — Kotlin native constructors provide identical conciseness.
- Commit after each phase checkpoint at minimum; finer commits are encouraged.
- Run `./gradlew test` at each checkpoint — do not advance to the next phase with a red build.
