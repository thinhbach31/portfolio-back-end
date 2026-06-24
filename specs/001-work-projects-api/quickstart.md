# Quickstart: Work Projects API

## Prerequisites

- Docker and Docker Compose installed
- JDK 21 installed (`java -version` should show 21+)
- The `gradlew` wrapper committed to the repo (already present)

---

## 1. Configure environment

Create a `.env` file at the project root (this file is git-ignored):

```
MYSQL_ROOT_PASSWORD=changeme
MYSQL_DATABASE=portfolio
MYSQL_USER=portfolio_user
MYSQL_PASSWORD=changeme

SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/portfolio?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
SPRING_DATASOURCE_USERNAME=portfolio_user
SPRING_DATASOURCE_PASSWORD=changeme

ADMIN_USERNAME=admin
ADMIN_PASSWORD=changeme
```

**Important**: Replace every `changeme` value before exposing the service to
the internet.

---

## 2. Start the database

```bash
docker compose up -d mysql
```

Wait ~10 seconds for MySQL to initialize, then verify:

```bash
docker compose logs mysql | tail -20
# Look for: "ready for connections"
```

---

## 3. Run database migrations

Flyway migrations run automatically at application startup via Spring Boot
auto-configuration. No manual step required — proceed to step 4.

---

## 4. Start the application

```bash
./gradlew bootRun
```

Or, to run the pre-built JAR:

```bash
./gradlew build -x test
java -jar build/libs/portfolio-back-end-*.jar
```

The service starts on port **8080** by default.

---

## 5. Verify

```bash
# Public endpoint — should return [] initially
curl http://localhost:8080/api/v1/projects

# Create a project (replace admin:changeme with your credentials)
curl -X POST http://localhost:8080/api/v1/projects \
  -u admin:changeme \
  -H "Content-Type: application/json" \
  -d '{
    "title": "My First Project",
    "tags": ["kotlin", "spring-boot"],
    "date": "2025-11-01",
    "description": "A test project.",
    "githubUrl": "https://github.com/username/my-first-project"
  }'
```

---

## 6. Run tests

```bash
./gradlew test
```

Tests use an H2 in-memory database — no Docker dependency required.

---

## Docker Compose reference

`docker/docker-compose.yml` (to be created during implementation):

```yaml
services:
  mysql:
    image: mysql:8.4
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      MYSQL_DATABASE:      ${MYSQL_DATABASE}
      MYSQL_USER:          ${MYSQL_USER}
      MYSQL_PASSWORD:      ${MYSQL_PASSWORD}
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 5

volumes:
  mysql_data:
```

---

## Backup & Restore

**Backup** (run before any schema migration or when data matters):

```bash
docker exec <mysql-container-name> \
  mysqldump -u portfolio_user -p<password> portfolio \
  > backup-$(date +%Y%m%d-%H%M%S).sql
```

**Restore**:

```bash
docker exec -i <mysql-container-name> \
  mysql -u portfolio_user -p<password> portfolio \
  < backup-YYYYMMDD-HHMMSS.sql
```

---

## Stopping the service

```bash
# Stop app: Ctrl+C in the terminal running bootRun

# Stop database (data persisted in volume)
docker compose stop mysql

# Remove database and ALL data (destructive)
docker compose down -v
```
