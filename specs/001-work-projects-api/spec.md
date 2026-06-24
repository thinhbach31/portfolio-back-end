# Feature Specification: Work Projects API

**Feature Branch**: `001-work-projects-api`
**Created**: 2026-06-19
**Status**: Draft
**Input**: User description: "this domain should provides API to create, update, delete and get project list. a project contains: a title, tags, date, description and a github url."

## Clarifications

### Session 2026-06-19

- Q: What dependency injection style should be used? → A: Constructor injection via Kotlin's native constructor syntax (equivalent to Lombok `@RequiredArgsConstructor` in Java; Lombok does not support Kotlin).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Browse Portfolio Projects (Priority: P1)

A visitor to the portfolio website retrieves the list of projects to see what work
the author has done. This is the most-viewed flow — every front-end page load
that renders the projects section depends on it.

**Why this priority**: The project list is the primary read path. Without it,
the portfolio cannot display any work. Everything else is admin-only.

**Independent Test**: Send a GET request to the project list endpoint; verify
a list of project objects is returned with the expected fields.

**Acceptance Scenarios**:

1. **Given** at least one project exists, **When** a caller requests the project
   list, **Then** all projects are returned as a collection with title, tags,
   date, description, and GitHub URL for each.
2. **Given** no projects have been created yet, **When** a caller requests the
   project list, **Then** an empty collection is returned (not an error).

---

### User Story 2 - Add a New Project (Priority: P2)

The portfolio author adds a new project entry so that it appears on the public
site. This is the foundational write operation; the other write operations depend
on projects existing first.

**Why this priority**: Create must exist before update or delete are meaningful.

**Independent Test**: Submit a valid project payload to the create endpoint;
verify the new project is returned with its generated identifier and then appears
in the project list.

**Acceptance Scenarios**:

1. **Given** valid project data (title, tags, date, description, GitHub URL),
   **When** the author submits a create request, **Then** the project is
   persisted and a response with the new project (including its ID) is returned.
2. **Given** a request missing a required field (e.g., title), **When** the
   author submits the request, **Then** a validation error is returned describing
   the missing field(s) and the project is not created.
3. **Given** a request with an invalid GitHub URL, **When** submitted,
   **Then** a validation error is returned.

---

### User Story 3 - Edit an Existing Project (Priority: P3)

The portfolio author updates the details of an existing project (e.g., correcting
a description or adding new tags after extended work on the project).

**Why this priority**: Important for keeping the portfolio accurate but not
blocking for initial launch — it can be replaced temporarily by delete + create.

**Independent Test**: Update a specific project's description; verify the change
is reflected when retrieving that project.

**Acceptance Scenarios**:

1. **Given** an existing project, **When** the author submits updated fields,
   **Then** those fields are persisted and the response reflects the new values.
2. **Given** a non-existent project ID, **When** an update is requested,
   **Then** a not-found error is returned.
3. **Given** an update with an invalid field (e.g., malformed URL), **When**
   submitted, **Then** a validation error is returned and no data is changed.

---

### User Story 4 - Remove a Project (Priority: P4)

The portfolio author deletes a project entry that is no longer relevant or was
added in error.

**Why this priority**: Least critical write operation; the portfolio remains
functional without it.

**Independent Test**: Delete a known project; verify it no longer appears in
the project list.

**Acceptance Scenarios**:

1. **Given** an existing project, **When** the author sends a delete request,
   **Then** the project is removed and a success acknowledgement is returned.
2. **Given** a non-existent project ID, **When** a delete is requested,
   **Then** a not-found error is returned.

---

### Edge Cases

- What happens when the GitHub URL points to a private or non-existent repository?
  (Assumption: the API does not validate URL reachability — only URL format.)
- How does the system handle concurrent updates to the same project?
  (Assumption: last-write-wins for v1; no optimistic locking required initially.)
- What happens when `tags` is submitted as an empty list?
  (Expected: accepted as valid; zero tags is a valid state.)
- What happens when `date` is in the future?
  (Expected: accepted — the author may list planned or upcoming work.)
- How large can `description` be?
  (Assumption: up to 5,000 characters; larger input returns a validation error.)

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The system MUST expose an endpoint to retrieve all projects as an
  ordered collection (default: newest date first).
- **FR-002**: The system MUST expose an endpoint to create a new project accepting:
  title (required, ≤200 chars), tags (required, list of strings, may be empty),
  date (required, ISO 8601 date), description (required, ≤5,000 chars), and
  GitHub URL (required, valid URL format, must begin with `https://github.com/`).
- **FR-003**: The system MUST expose an endpoint to update any combination of
  fields on an existing project by its identifier.
- **FR-004**: The system MUST expose an endpoint to delete an existing project by
  its identifier.
- **FR-005**: All write operations (create, update, delete) MUST require
  authentication; the project list endpoint MAY be accessed without authentication.
- **FR-006**: The system MUST validate all input at the API boundary and return
  descriptive, structured error responses for invalid requests.
- **FR-007**: The system MUST return a structured not-found error when a requested
  project identifier does not exist.
- **FR-008**: The system MUST persist projects so they survive service restarts.
- **FR-009**: All service and configuration classes MUST use constructor injection
  for their dependencies; field injection is not permitted.

### Key Entities

- **Project**: Represents a single portfolio work item. Attributes:
  - `id`: unique identifier (system-generated)
  - `title`: short display name (required, ≤200 chars)
  - `tags`: list of string labels (required, may be empty)
  - `date`: the project date — publication, completion, or start (required, ISO 8601 date)
  - `description`: narrative detail about the project (required, ≤5,000 chars)
  - `githubUrl`: link to the project repository (required, valid GitHub URL)
  - `createdAt`: record creation timestamp (system-managed)
  - `updatedAt`: last modification timestamp (system-managed)

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A caller can retrieve the full project list in a single request
  with no additional queries needed to display each project's complete card.
- **SC-002**: Creating, updating, or deleting a project is reflected in the next
  project list retrieval (no stale reads).
- **SC-003**: Invalid create or update requests receive an error response that
  names the specific failing field(s) — no generic "bad request" without detail.
- **SC-004**: All four operations (list, create, update, delete) return responses
  within acceptable latency for a self-hosted personal site under normal load
  (single-user administrative operations).
- **SC-005**: Unauthenticated write attempts are rejected without exposing any
  project data or server internals.

## Assumptions

- The API consumer is a single front-end (the portfolio website); no third-party
  or mobile clients are in scope for v1.
- Authentication for write operations uses HTTP Basic Auth with credentials
  supplied via environment variables (never committed to source control).
- Tags are free-form strings with no canonical vocabulary enforced by this API;
  the front-end is responsible for any tag normalization or suggestion UI.
- GitHub URL validation checks format only (`https://github.com/…`); live
  reachability of the repository is not verified by the back-end.
- The GitHub URL field stores the URL as provided; no link-preview or metadata
  fetching is performed.
- Project ordering defaults to descending by `date`; no user-configurable sort
  is required in v1.
- Pagination of the project list is not required in v1 (portfolio size expected
  to remain small — under 100 projects).
- Search or filtering by tag is out of scope for v1.
- Constructor injection is the sole DI pattern used throughout; Kotlin's native
  constructor syntax provides this without additional libraries (Lombok is
  Java-only and not applicable to this Kotlin codebase).
