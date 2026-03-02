# Account Balance Microservice

A Spring Boot REST microservice for managing multi-currency account balances. Supports credit, debit, and currency exchange operations backed by PostgreSQL.

## Tech stack

| Layer | Technology |
|---|---|
| Runtime | Java 21 |
| Framework | Spring Boot 3.4.3 |
| Persistence | Spring Data JPA + PostgreSQL |
| Migrations | Flyway |
| Security | Spring Security (API key) |
| Observability | Spring Boot Actuator |
| Testing | JUnit 5 + MockMvc + H2 |

## Prerequisites

- Docker and Docker Compose

That's it for running the service. For local development without Docker you also need JDK 21.

## Running with Docker

Copy the example env file and set your secrets:

```bash
cp .env.example .env
# edit .env with real values
```

Start everything:

```bash
docker compose up --build
```

The app will wait for Postgres to be healthy before starting.

## Environment variables

| Variable | Description | Default |
|---|---|---|
| `API_KEY` | Required header value for all `/api/**` requests | `changeme-dev-key` |
| `DB_URL` | JDBC URL for PostgreSQL | `jdbc:postgresql://localhost:5432/accountbalance` |
| `DB_USERNAME` | Database username | `appuser` |
| `DB_PASSWORD` | Database password | `apppass` |

> Defaults are provided for local development only. Always set real values in production.

## API

All endpoints are under `/api/accounts/{accountId}` and require the header:

```
X-API-Key: <your-api-key>
```

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/accounts/{accountId}/credit` | Add funds in a currency |
| `POST` | `/api/accounts/{accountId}/debit` | Withdraw funds in a currency |
| `POST` | `/api/accounts/{accountId}/exchange` | Convert between currencies |
| `GET` | `/api/accounts/{accountId}/balance` | Get all balances for an account |

### Supported currencies

`EUR`, `USD`, `SEK`, `GBP`

### Error responses

Errors follow the [RFC 9457 Problem Detail](https://www.rfc-editor.org/rfc/rfc9457) format:

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Insufficient funds"
}
```

A missing or invalid `X-API-Key` returns `401`.

## Actuator (health / metrics)

Actuator endpoints are public (no API key required):

| Endpoint | Description |
|---|---|
| `GET /actuator/health` | Liveness and readiness probes |
| `GET /actuator/info` | Build info |
| `GET /actuator/metrics` | Application metrics |

## Running tests

Tests use an in-memory H2 database — no external dependencies needed:

```bash
./gradlew test
```

## Database schema

A single table managed by Flyway:

```sql
CREATE TABLE account_balance (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_id VARCHAR(255)   NOT NULL,
    currency   VARCHAR(3)     NOT NULL,
    amount     DECIMAL(19, 4) NOT NULL DEFAULT 0,
    CONSTRAINT uq_account_currency UNIQUE (account_id, currency)
);
```
