# API Contract: Projects Domain

**Version**: v1
**Base URL**: `/api/v1`
**Content-Type**: `application/json`
**Authentication**: HTTP Basic Auth required for write operations (POST, PUT, DELETE).
  Read operations are public.

---

## Common Response Shapes

### Project Object

```json
{
  "id": 1,
  "title": "My Kotlin Project",
  "tags": ["kotlin", "spring-boot", "api"],
  "date": "2025-11-01",
  "description": "A REST API built with Kotlin and Spring Boot.",
  "githubUrl": "https://github.com/username/my-kotlin-project",
  "createdAt": "2026-01-15T10:30:00",
  "updatedAt": "2026-06-19T08:00:00"
}
```

### Error Object

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "fieldErrors": [
    { "field": "title", "message": "must not be blank" },
    { "field": "githubUrl", "message": "must start with https://github.com/" }
  ],
  "timestamp": "2026-06-19T08:00:00"
}
```

`fieldErrors` is present only for validation errors (HTTP 400).
For non-validation errors (404, 401, 500), `fieldErrors` is omitted.

---

## Endpoints

### GET /api/v1/projects

Retrieve all projects, ordered by date descending.

**Authentication**: None required.

**Request**: No body, no parameters.

**Response 200 OK**:

```json
[
  {
    "id": 2,
    "title": "Newer Project",
    "tags": ["kotlin"],
    "date": "2026-01-01",
    "description": "...",
    "githubUrl": "https://github.com/username/newer-project",
    "createdAt": "2026-01-01T00:00:00",
    "updatedAt": "2026-01-01T00:00:00"
  },
  {
    "id": 1,
    "title": "Older Project",
    "tags": ["java", "spring"],
    "date": "2024-06-01",
    "description": "...",
    "githubUrl": "https://github.com/username/older-project",
    "createdAt": "2024-06-01T00:00:00",
    "updatedAt": "2024-06-01T00:00:00"
  }
]
```

Empty list `[]` when no projects exist — never null.

---

### POST /api/v1/projects

Create a new project.

**Authentication**: HTTP Basic Auth required.

**Request body**:

```json
{
  "title": "My Kotlin Project",
  "tags": ["kotlin", "spring-boot"],
  "date": "2025-11-01",
  "description": "A REST API built with Kotlin and Spring Boot.",
  "githubUrl": "https://github.com/username/my-kotlin-project"
}
```

| Field       | Type           | Required | Constraints                            |
|-------------|----------------|----------|----------------------------------------|
| title       | string         | Yes      | 1–200 characters                       |
| tags        | array[string]  | Yes      | May be empty; each tag 1–100 chars     |
| date        | string (date)  | Yes      | ISO 8601 `YYYY-MM-DD`                  |
| description | string         | Yes      | 1–5000 characters                      |
| githubUrl   | string         | Yes      | Valid URL, starts `https://github.com/`|

**Response 201 Created** — body: the created Project Object (with generated `id`,
`createdAt`, `updatedAt`).

**Response 400 Bad Request** — body: Error Object with `fieldErrors`.

**Response 401 Unauthorized** — missing or invalid credentials.

---

### PUT /api/v1/projects/{id}

Update an existing project. All fields are accepted; send only the fields to
change (partial update). Fields not sent retain their current values.

**Authentication**: HTTP Basic Auth required.

**Path parameter**: `id` — project identifier (long integer).

**Request body**: Same shape as POST; all fields optional.

```json
{
  "description": "Updated description after further development.",
  "tags": ["kotlin", "spring-boot", "jpa"]
}
```

**Response 200 OK** — body: the updated Project Object.

**Response 400 Bad Request** — body: Error Object with `fieldErrors`.

**Response 401 Unauthorized** — missing or invalid credentials.

**Response 404 Not Found** — body: Error Object (no `fieldErrors`).

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Project with id 99 not found",
  "timestamp": "2026-06-19T08:00:00"
}
```

---

### DELETE /api/v1/projects/{id}

Delete a project permanently.

**Authentication**: HTTP Basic Auth required.

**Path parameter**: `id` — project identifier (long integer).

**Request**: No body.

**Response 204 No Content** — empty body. Project has been deleted.

**Response 401 Unauthorized** — missing or invalid credentials.

**Response 404 Not Found** — body: Error Object (no `fieldErrors`).

---

## Status Code Summary

| Code | Meaning                                         |
|------|-------------------------------------------------|
| 200  | OK — successful GET or PUT                      |
| 201  | Created — successful POST                       |
| 204  | No Content — successful DELETE                  |
| 400  | Bad Request — input validation failed           |
| 401  | Unauthorized — missing or invalid credentials   |
| 404  | Not Found — project ID does not exist           |
| 500  | Internal Server Error — unexpected failure      |

---

## Error Guarantees

- Stack traces are NEVER exposed in any error response.
- 4xx errors always include a human-readable `message`.
- Validation errors (400) always include `fieldErrors` naming the failing field.
- 500 responses include only `status`, `error`, `message`, and `timestamp`.
