# product-management-ms-catalog

Catalog microservice of the product-management project.

Specs and changes for this service live in the `product-management-specs` repository.

## Environments

| Environment | Runs as | Profile | URL |
|---|---|---|---|
| local | `./gradlew bootRun` (no Docker) | `local` | http://localhost:9001 |
| dev | Docker, `docker-compose.dev.yml` | `dev` | http://localhost:9101 |
| prod | Docker, `docker-compose.yml` | none | http://localhost:9201 |

API docs (`/v3/api-docs`, `/swagger-ui.html`) are available in local and dev only.

## Docker network

Every machine that runs the containers needs the shared Docker network. Create it once:

```bash
docker network create product-management_network
```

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

```bash
./gradlew test
```
