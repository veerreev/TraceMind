# TraceMind Target Application

This repository contains the target distributed order application that
TraceMind will monitor. It is not the TraceMind observability platform.

## Services

- API Gateway: public `http://localhost:8080`
- Order Service: internal port 8081
- Payment Service: internal port 8082
- Inventory Service: internal port 8083
- PostgreSQL: one container with separate `payment_db`, `inventory_db`, and
  `order_db` databases and separate service credentials

Only Gateway is published by the final Compose topology.

## Compose setup

Copy `.env.example` to a local ignored `.env` and set the existing Payment
credentials plus Inventory and Order credentials. Do not overwrite the
existing Payment `.env` or remove the `payment_postgres_data` volume.

Start the application:

```text
docker compose up --build
```

The `postgres-bootstrap` one-shot service creates `inventory_db`/
`inventory_user` and `order_db`/`order_user` only when absent. It does not
drop databases, recreate the PostgreSQL volume, or modify the existing
Payment schema. Do not use `docker compose down -v`.

Health checks:

```text
curl http://localhost:8080/actuator/health/readiness
```

The deterministic demo products and their initial stock are documented in
`Documentation/API Contract.md` and `inventory-service/README.md`.

## Tests

Run each Maven wrapper from its service directory:

```text
cmd.exe /d /c mvnw.cmd -B test
```

Database-backed tests require the corresponding PostgreSQL database and
credentials. See `PROGRESS.md` for exact evidence and known environment
limitations.
