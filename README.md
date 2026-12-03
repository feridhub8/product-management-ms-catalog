# product-management-ms-catalog

Catalog microservice of the product-management project.

Specs and changes for this service live in the `product-management-specs` repository.

## Environments

| Environment | Runs as | Profile | URL | Database |
|---|---|---|---|---|
| local | `./gradlew bootRun` (no Docker) | `local` | http://localhost:9001 | `catalogDev` |
| dev | Docker, `docker-compose.dev.yml` | `dev` | http://localhost:9101 | `catalogDev` |
| prod | Docker, `docker-compose.yml` | none | http://localhost:9201 | `catalog` |

API docs (`/v3/api-docs`, `/swagger-ui.html`) are available in local and dev only.

## Requirements

- The tools from `product-management-infrastructure` must be running (`docker compose up -d` there). The service does not start without its database.
- Every machine that runs the containers needs the shared Docker network. Create it once:

  ```bash
  docker network create product-management_network
  ```

## Configuration

The database password comes from an env file. `.env.example` lists the key. Copy it to two files and fill them in:

| File | Used by | `DB_PASSWORD` |
|---|---|---|
| `.env` | prod (`docker-compose.yml`) | `CATALOG_DB_PASSWORD` from infrastructure's `postgres/.env` |
| `.env.dev` | dev (`docker-compose.dev.yml`) and local (`bootRun`) | `CATALOG_DEV_DB_PASSWORD` from infrastructure's `postgres/.env` |

Never commit these files. Liquibase applies `src/main/resources/db/changelog/db.changelog-master.yaml` on every start.

## Run

Local (requires JDK 21):

```bash
./gradlew bootRun
```

When running from an IDE instead, set the active profile to `local`.

Dev:

```bash
docker compose -f docker-compose.dev.yml up --build -d
docker compose -f docker-compose.dev.yml down
```

Prod:

```bash
docker compose up --build -d
docker compose down
```

## Test

The tests start their own PostgreSQL container with Testcontainers, so Docker must be running. They do not need the infrastructure tools.

```bash
./gradlew test
```
