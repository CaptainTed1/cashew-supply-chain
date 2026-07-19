# Cashew Supply Chain Management — Backend

A multi-tenant REST backend for managing a cashew supply chain: suppliers, cashew
types, purchase batches, customers, customer orders, and derived inventory. Every
resource is scoped to the owning user; authentication is JWT bearer tokens with a
Redis-backed session/blacklist store.

## Tech Stack

- **Language:** Java 17
- **Framework:** Spring Framework 6.1 (non-Boot; packaged as a WAR served by Tomcat)
- **ORM:** Hibernate 6.4 (JPA)
- **Database:** PostgreSQL, schema managed by Flyway migrations
- **Token store:** Redis
- **Build:** Maven

## Quick Start

### Docker (one command)

The fastest way to run the whole stack (API + PostgreSQL + Redis):

```bash
docker compose up --build
```

- API at `http://localhost:8080` (health check: `GET /api/health`).
- Flyway applies migrations and seeds the database on first boot — no manual
  `CREATE DATABASE` needed.
- Reset everything, including the database volume: `docker compose down -v`.
- The DB credentials and JWT secret in `docker-compose.yml` are **dev-only
  defaults**; override them with real environment variables for any real
  deployment. The app builds as a WAR and is served by Tomcat 10.1 as `ROOT.war`.

### Manual (without Docker)

1. Start PostgreSQL and create the database:
   ```sql
   CREATE DATABASE cashew_supply_chain;
   ```
2. Start Redis (e.g. `docker run -d --name cashew-redis -p 6379:6379 redis`).
3. Configure environment:
   ```bash
   cp .env.example .env   # then edit values for your machine
   ```
4. Build and run:
   ```bash
   mvn clean package
   ```
   Deploy the produced WAR to a Tomcat 10.1 container (the Docker path does this
   for you). Flyway runs the migrations automatically on startup.

## Configuration

The backend reads configuration from (highest precedence first): real OS/process
environment variables → a git-ignored `.env` file in the project root → built-in
defaults. See `.env.example` for the full annotated list. Key variables:

| Variable | Default | Purpose |
|---|---|---|
| `CASHEW_DB_URL` | `jdbc:postgresql://localhost:5432/cashew_supply_chain` | JDBC URL |
| `CASHEW_DB_USER` / `CASHEW_DB_PASSWORD` | `postgres` / — | DB credentials |
| `CASHEW_HBM2DDL` | `validate` | Hibernate schema check (Flyway owns the schema) |
| `CASHEW_REDIS_HOST` / `CASHEW_REDIS_PORT` | `localhost` / `6379` | Redis token store |
| `CASHEW_REDIS_PASSWORD` | _(unset)_ | Redis AUTH, if configured |
| `CASHEW_JWT_SECRET` | _(random per process)_ | HS256 signing secret, **≥ 32 chars** |
| `CASHEW_ACCESS_TTL_MINUTES` | `15` | Access-token lifetime |
| `CASHEW_REFRESH_TTL_DAYS` | `30` | Refresh-token lifetime |
| `CASHEW_CORS_ALLOWED_ORIGINS` | `http://localhost:3000,…` | Comma-separated allowed browser origins |

> When `CASHEW_JWT_SECRET` is unset a random key is generated per process, so
> tokens do **not** survive a restart. Set it in any real or multi-instance
> deployment.

## Authentication

- `POST /api/users/register` — create an account (public).
- `POST /api/auth/login` — exchange username/password for an access + refresh token pair.
- Send the access token as `Authorization: Bearer <token>` on every protected request.
- `POST /api/auth/refresh` — rotate tokens. **Send the current access token in the
  `Authorization` header** so it is revoked as part of the rotation; the refresh
  session keeps its original absolute expiry (rotation does not reset the 30-day clock).
- `POST /api/auth/logout` — best-effort revocation. Send the access token in the
  `Authorization` header and/or the refresh token in the body; either may be omitted.
  Works even after the access token has expired.

## API Overview

All success responses use the envelope `DataResponse { data, pagination }`; errors
use `ErrorResponse { code, message, errors }` where `code` is a stable
machine-readable enum name and `errors` is present only for field validation
failures. Mutations with no resource body return `204 No Content`.

| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/login`, `/refresh`, `/logout` |
| Users | `POST /api/users/register`, `GET/PUT /api/users/me`, `GET /api/users/admin/all`, `DELETE /api/users/admin/{id}` |
| Suppliers | `GET/POST /api/suppliers`, `GET/PUT/DELETE /api/suppliers/{id}`, `GET /api/suppliers/active`, cashew-type mapping (`/{id}/cashew-types`), quick-map by names |
| Cashew types | `GET/POST /api/cashew-types`, `GET/PUT/DELETE /api/cashew-types/{id}` |
| Purchase batches | `GET/POST /api/purchase-batches`, `GET/PUT /api/purchase-batches/{id}`, `GET /api/purchase-batches/{id}/history` |
| Customers | `GET/POST /api/customers`, `GET/PUT/DELETE /api/customers/{id}`, `GET /api/customers/active` |
| Customer orders | `GET/POST /api/customer-orders`, `GET/PUT /api/customer-orders/{id}`, `GET /api/customer-orders/customer/{id}`, `GET /api/customer-orders/{id}/history` |
| Inventory | `GET /api/inventory`, `/by-cashew-type`, `/incoming`, `/outgoing`, `/order-deficit` |

## Inventory Semantics (intentional model)

The inventory model is deliberately loose — orders are recorded freely and stock is
derived from status, never guarded on write:

- Orders never check stock: there is no availability guard on create or update.
- `ORDERED` order items do **not** reserve or consume stock — only `IN_TRANSIT` and
  `DELIVERED` order items consume it.
- Batches default to status `ORDERED` and count as on-hand only once `RECEIVED`.
- Net inventory may go negative (a deficit) — a cashew type consumed with no received
  batches shows up as a negative row rather than being hidden.
- `GET /api/inventory/order-deficit` reports outstanding `ORDERED` demand versus
  current availability per cashew type.

## Project Structure

Package-by-feature under `com.cashew`. Each feature package
(`authentication/`, `user/`, `supplier/`, `cashew/`, `batches/`, `customer/`,
`order/`, `inventory/`, `history/`) holds its own full vertical slice
(entity, controller, service, repository, request/response DTOs, mapper).
Cross-cutting code lives in `common/` (shared base classes), `config/` (Spring
configuration), `controller/` (response envelope + global exception handling),
and `exception/`. Flyway migrations are in `src/main/resources/db/migration`
(`V{n}__description.sql`).

## Build & Test

```bash
mvn clean test       # compile + run the unit test suite
mvn clean package    # build the deployable WAR
mvn verify           # also runs Spotless (google-java-format) checks
```

## License

[MIT](LICENSE).
