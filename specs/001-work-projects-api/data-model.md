# Data Model: Work Projects API

**Date**: 2026-06-19

---

## Entities

### Project

Represents a single portfolio work item displayed on the website.

| Field        | Type              | Constraints                                    | Notes                              |
|--------------|-------------------|------------------------------------------------|------------------------------------|
| `id`         | BIGINT            | PK, AUTO_INCREMENT, NOT NULL                   | System-generated                   |
| `title`      | VARCHAR(200)      | NOT NULL                                       | Short display name                 |
| `date`       | DATE              | NOT NULL                                       | Project date (completion/start)    |
| `description`| TEXT              | NOT NULL, max 5000 chars (app-level validation)| Narrative detail                   |
| `github_url` | VARCHAR(500)      | NOT NULL, must match `https://github.com/…`    | Repository link                    |
| `created_at` | DATETIME          | NOT NULL, default CURRENT_TIMESTAMP            | System-managed                     |
| `updated_at` | DATETIME          | NOT NULL, on update CURRENT_TIMESTAMP          | System-managed                     |

### ProjectTag (element collection)

Stores the tags belonging to a Project. Not an independent entity — owned
entirely by its parent Project.

| Field        | Type              | Constraints                                    |
|--------------|-------------------|------------------------------------------------|
| `project_id` | BIGINT            | FK → projects.id, ON DELETE CASCADE, NOT NULL  |
| `tag`        | VARCHAR(100)      | NOT NULL                                       |

No surrogate PK on this table; `(project_id, tag)` is the natural composite key.

---

## Relationships

```
Project (1) ──< ProjectTag (*)
```

A Project has zero or more tags. Tags have no independent identity or
lifecycle outside their owning Project.

---

## Flyway Migration SQL

### V1__create_projects_table.sql

```sql
CREATE TABLE projects (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    title       VARCHAR(200) NOT NULL,
    date        DATE         NOT NULL,
    description TEXT         NOT NULL,
    github_url  VARCHAR(500) NOT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
                             ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE project_tags (
    project_id  BIGINT       NOT NULL,
    tag         VARCHAR(100) NOT NULL,
    CONSTRAINT fk_project_tags_project
        FOREIGN KEY (project_id) REFERENCES projects(id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

## Validation Rules (enforced at API boundary)

| Field        | Rule                                                       |
|--------------|------------------------------------------------------------|
| `title`      | Required; 1–200 characters                                 |
| `date`       | Required; valid ISO 8601 date (YYYY-MM-DD)                 |
| `description`| Required; 1–5000 characters                                |
| `githubUrl`  | Required; valid URL; must start with `https://github.com/` |
| `tags`       | Required (list); may be empty; each tag 1–100 characters   |

---

## JPA Entity Sketch (Kotlin)

```kotlin
// Illustrative — not prescriptive about package location
@Entity
@Table(name = "projects")
class Project(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false, length = 200)
    var title: String,

    @Column(nullable = false)
    var date: LocalDate,

    @Column(nullable = false, columnDefinition = "TEXT")
    var description: String,

    @Column(name = "github_url", nullable = false, length = 500)
    var githubUrl: String,

    @ElementCollection
    @CollectionTable(name = "project_tags",
        joinColumns = [JoinColumn(name = "project_id")])
    @Column(name = "tag", nullable = false, length = 100)
    var tags: MutableList<String> = mutableListOf(),

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
)
```

---

## Default Ordering

Project list is returned ordered by `date DESC` (newest project first).
No user-configurable sort in v1.

---

## Out of Scope (v1)

- Pagination / cursor (< 100 projects assumed)
- Tag normalization / canonical vocabulary
- Full-text search
- Project images or attachments
- Soft delete (hard delete only)
