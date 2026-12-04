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

Swagger UI has an Authorize button for a bearer (JWT) token and keeps the token across page reloads. The service does not check tokens yet; that comes with ms-auth.

## API

| Method | Path | Result |
|---|---|---|
| `POST` | `/categories` | 201, the created category |
| `GET` | `/categories?page=0&size=20` | 200, a page of categories, by name A to Z (`size` at most 100) |
| `GET` | `/categories/{id}` | 200, the category |
| `PUT` | `/categories/{id}` | 200, the updated category (name and description are replaced) |
| `DELETE` | `/categories/{id}` | 204; 409 while the category has products |
| `POST` | `/products` | 201, the created product |
| `GET` | `/products?page=0&size=20&categoryId=` | 200, a page of products, newest first (`size` at most 100, `categoryId` optional) |
| `GET` | `/products/{id}` | 200, the product |
| `PUT` | `/products/{id}` | 200, the updated product (name, description, price and category are replaced) |
| `DELETE` | `/products/{id}` | 204 |

A category has `id`, `name` (required, at most 100 characters), `description` (optional), `createdAt` and `updatedAt`. Active category names are unique regardless of letter case (409 on a duplicate); the name of a deleted category can be used again.

A product has `id`, `name` (required, at most 200 characters), `description` (optional), `price` (required, greater than 0, two decimals), `category` (`id` and `name`), `createdAt` and `updatedAt`. Requests send `categoryId`, which must be an active category (400 otherwise).

Deleting is a soft delete for products and categories: the row stays in its table with `is_deleted = true` and `deleted_at` set to the deletion time, but the API treats it as gone (404 on read, update and delete, and missing from the list).

Errors are returned as `ProblemDetail` (`application/problem+json`): 400 for invalid input, 404 for unknown or deleted products and categories, 409 for a taken category name or a category that still has products.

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
