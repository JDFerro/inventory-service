# Inventory Service

REST API built with Spring Boot 3 and PostgreSQL. It manages a **product catalog** and a **stock ledger**:
stock is not a column of the product; it is derived from immutable stock movements. A product can
therefore be created without stock, and stock can be increased (or decreased) at any later time.

- Java 21, Spring Boot 3.4, Spring Data JPA, Flyway, springdoc (Swagger UI)
- 8 endpoints (CRUD for products + stock movements), validated input, RFC 9457 error responses
- Business rules live in small classes outside the services (Strategy + rule chain)
- Unit, web-layer and integration tests (Testcontainers); Docker image and `docker compose`
- Secrets are never in the code: the database password has no default value

Architecture and design decisions: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)

## Endpoints

| Method | Path | Description | Success |
|---|---|---|---|
| POST | `/api/v1/products` | Create a product (no stock needed) | 201 |
| GET | `/api/v1/products` | List (filters `q`, `active`; `page`, `size`, `sort`) | 200 |
| GET | `/api/v1/products/{id}` | Get one | 200 |
| PATCH | `/api/v1/products/{id}` | Partial update | 200 |
| DELETE | `/api/v1/products/{id}` | Deactivate (soft delete) | 204 |
| GET | `/api/v1/products/{id}/stock` | Current stock on hand | 200 |
| POST | `/api/v1/products/{id}/stock-movements` | Register `RECEIPT`, `ISSUE`, `ADJUSTMENT_INCREASE`, `ADJUSTMENT_DECREASE` | 201 |
| GET | `/api/v1/products/{id}/stock-movements` | Movement history, newest first | 200 |

Errors: `400` invalid input · `404` not found · `409` duplicate SKU / concurrent modification ·
`422` business rule (`INSUFFICIENT_STOCK`, `PRODUCT_INACTIVE`) · `500` unexpected (details only in logs).

- Swagger UI: http://localhost:8080/docs
- API document: http://localhost:8080/swagger.json
- Health: http://localhost:8080/actuator/health

## What to install (Windows)

1. **JDK 21** (Eclipse Temurin): https://adoptium.net  (or `winget install EclipseAdoptium.Temurin.21.JDK`).
   Check: `java -version`.
2. **Maven 3.9+**: https://maven.apache.org/download.cgi — unzip, add its `bin` folder to `PATH`.
   Check: `mvn -v`. (IntelliJ IDEA bundles Maven, so with IntelliJ this step is optional.)
3. **An IDE**: IntelliJ IDEA Community, or VS Code with *Extension Pack for Java* and *Spring Boot Extension Pack*.
4. **Postman** (or Insomnia) — or use the `.http` file in `postman/`.
5. PostgreSQL and Docker Desktop, which you already have.

## Run locally (PostgreSQL on your machine)

1. Create an empty database (pgAdmin, or psql):
   ```sql
   CREATE DATABASE inventory;
   ```
   Flyway creates the tables on the first start.
2. In PowerShell, inside the project folder:
   ```powershell
   $env:DB_PASSWORD = "your-postgres-password"
   mvn spring-boot:run
   ```
   Optional variables: `DB_HOST` (localhost), `DB_PORT` (5432), `DB_NAME` (inventory), `DB_USER` (postgres).
3. Open http://localhost:8080/docs, or import `postman/inventory-service.postman_collection.json`
   into Postman and run the requests in order (the collection saves the product id by itself).

## Run with Docker (PostgreSQL + API)

```powershell
python scripts/generate_secrets.py      # once; creates secrets/db_password.txt
docker compose up --build
```

The API is on http://localhost:8080 and PostgreSQL on `127.0.0.1:5434`. Run only one mode at a
time (both use port 8080). Stop with `docker compose stop`; `docker compose down -v` also deletes the data.

## Tests

```powershell
mvn test        # unit + web-layer tests; integration tests run when Docker is running
mvn verify      # same, plus the coverage report in target/site/jacoco/index.html
```

| Kind | Where | Needs |
|---|---|---|
| Unit (domain, services, entity) | `StockDomainTest`, `DefaultStockServiceTest`, `ProductTest` | nothing |
| Web layer (HTTP contract, validation, error mapping) | `ProductControllerTest`, `StockControllerTest` | nothing |
| Integration (real PostgreSQL, real migrations, concurrency) | `InventoryApiIntegrationTest` | Docker (skipped without it) |

## Known limits

- No authentication or authorization yet (see the `store-api` project for JWT + roles); put the service
  behind an API gateway or add Spring Security before exposing it.
- `GET /products?q=` treats `%` and `_` typed by the user as wildcards.
- Stock is computed with `SUM` over the ledger. This is exact and fast with the provided index; for very
  large ledgers, add a periodically refreshed snapshot table.
