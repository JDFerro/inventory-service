# Architecture

## Package layout (feature-first)

```
com.company.inventory
├── InventoryApplication
├── common
│   ├── exception     ResourceNotFoundException, BusinessRuleViolationException (plain Java)
│   └── web           GlobalExceptionHandler (errors -> HTTP), PageResponse
├── config            OpenApiConfiguration (Swagger metadata)
├── product           catalog feature
│   ├── Product, ProductRepository, ProductSpecifications
│   ├── ProductService (interface) + DefaultProductService
│   ├── CreateProductCommand, UpdateProductCommand, ProductSearchCriteria
│   └── web           ProductController, request/response DTOs, ProductWebMapper
└── stock             stock-ledger feature
    ├── StockMovement, StockMovementRepository
    ├── StockService (interface) + DefaultStockService, StockConfiguration
    ├── domain        framework-free: strategies, rules, MovementType, StockContext, exceptions
    └── web           StockController, request/response DTOs, StockWebMapper
```

Dependencies point in one direction: `web -> service -> repository`, and `stock -> product`
(never the reverse). The `stock.domain` package has no Spring or JPA imports.

## Request flow

`POST /api/v1/products/{id}/stock-movements`

1. `StockController` validates the body (Bean Validation) and builds a `RegisterMovementCommand`.
2. `DefaultStockService.register` (one transaction):
   1. loads the product **with a row lock** (`findByIdForUpdate`);
   2. asks `StockEffectStrategies` for the signed delta (Strategy);
   3. reads the balance (`SUM` over the ledger);
   4. runs the `StockRuleChain` (rules throw when the movement is not allowed);
   5. appends a `StockMovement`.
3. `GlobalExceptionHandler` turns any exception into a problem-details response.

## Design patterns

| Pattern | Where |
|---|---|
| Layered architecture | controller -> service -> repository |
| Repository | `ProductRepository`, `StockMovementRepository` (Spring Data) |
| Service layer + interface | `ProductService` / `DefaultProductService`, `StockService` / `DefaultStockService` |
| DTO + Mapper | `*Request`, `*Response` records, `ProductWebMapper`, `StockWebMapper` |
| Command | `CreateProductCommand`, `UpdateProductCommand`, `RegisterMovementCommand` keep the web layer out of the services |
| Strategy | `StockEffectStrategy` (`InboundStrategy`, `OutboundStrategy`) |
| Registry / Factory | `StockEffectStrategies` picks the strategy for a movement type |
| Chain of responsibility / Composite | `StockRuleChain` applies every `StockRule` |
| Specification | `ProductSpecifications` composes the optional list filters |
| Dependency Injection / Composition root | constructor injection everywhere; `StockConfiguration` wires the domain |
| Global exception handling | `GlobalExceptionHandler` (`@RestControllerAdvice`) |
| Soft delete | `DELETE` deactivates a product; its history is preserved |
| Optimistic + pessimistic locking | `@Version` on `Product`; row lock when moving stock |

## SOLID

- **S** — each class has one reason to change: controllers do HTTP, services orchestrate, repositories
  persist, each `StockRule` enforces exactly one rule, mappers translate.
- **O** — a new movement direction = a new strategy class + one bean; a new business rule = a new
  `StockRule` class + one bean. `DefaultStockService` does not change.
- **L** — any `StockRule` or `StockEffectStrategy` can replace another; the service only knows the interface.
- **I** — small, focused interfaces (`StockRule` has one method; services expose only their use cases).
- **D** — controllers and services depend on interfaces and receive collaborators by constructor injection.

## Where the conditionals went

Services and controllers contain **no `if` statements**. Decisions live in dedicated places:

| Decision | Where it is made |
|---|---|
| Is the input well-formed? | Bean Validation annotations on the request records |
| Does the PATCH carry at least one field? | `@AssertTrue` on `UpdateProductRequest` |
| Which fields does a PATCH change? | `Optional.ofNullable(...).ifPresent(...)` in `Product.applyChanges` |
| Is the product active? Is there enough stock? | `ActiveProductRule`, `SufficientStockRule` |
| Add or remove stock? | `InboundStrategy`, `OutboundStrategy` |
| Which optional filters apply to a listing? | `ProductSpecifications` |
| Which HTTP status for which error? | `GlobalExceptionHandler` |
| Is the SKU unique? | The database unique constraint (race-free), reported as 409 |

## Stock model

`products` holds the catalog only. `stock_movements` is an independent table linked to the product by
`product_id`. Each row stores the **positive `quantity`** entered in that movement, and its type decides
whether it adds (`RECEIPT`, `ADJUSTMENT_INCREASE`) or removes (`ISSUE`, `ADJUSTMENT_DECREASE`) stock. The
database enforces that the quantity is greater than zero and that every movement references an existing
product (`ON DELETE RESTRICT`). The direction of each type is defined in one place, `MovementType`.

- Stock on hand = sum of the quantities that add stock minus the sum of those that remove it (0 if there
  are no movements).
- A product is created without stock. Stock is added later with `RECEIPT` or `ADJUSTMENT_INCREASE`, as many
  times as needed.
- Movements are never edited or deleted. A mistake is corrected with a compensating adjustment, which keeps
  a full audit trail.

### Concurrency

Two simultaneous issues could both read "10 in stock" and both succeed. `findByIdForUpdate` takes a row
lock on the product, so movements for the same product are serialized while different products stay
parallel. `InventoryApiIntegrationTest.concurrentIssuesNeverOversell` fires 25 concurrent issues of 1 unit
against a stock of 10 and asserts that exactly 10 succeed.

## Configuration and secrets

`application.yml` reads everything from the environment. `db_password` has no default value, so the
application refuses to start without it. It is resolved from `/run/secrets/db_password` (Docker secret,
through `spring.config.import=configtree:`) or from the `DB_PASSWORD` environment variable. Hibernate runs
with `ddl-auto=validate`; the schema is owned by Flyway migrations (`src/main/resources/db/migration`).

## Operations

- Multi-stage `Dockerfile`: Maven build stage, JRE-only runtime image, non-root user, container healthcheck.
- `docker-compose.yml`: PostgreSQL + API, database password as a Docker secret, ports bound to `127.0.0.1`,
  the API waits for a healthy database.
- GitHub Actions: `mvn verify` (unit + integration tests with Testcontainers, coverage report), then a
  Docker smoke test.
- Actuator: `/actuator/health` (with liveness/readiness probes) and `/actuator/info`.
