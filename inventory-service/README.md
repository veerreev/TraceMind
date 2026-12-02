# Inventory Service

Internal Inventory API for the TraceMind target order application.

## Endpoints

- `GET /internal/v1/products/{productId}`
- `POST /internal/v1/inventory/reservations` with `Idempotency-Key`
- `POST /internal/v1/inventory/reservations/{reservationId}/commit`
- `DELETE /internal/v1/inventory/reservations/{reservationId}`
- Actuator health: `/actuator/health`

Reservations transition only from `RESERVED` to `COMMITTED` or `RELEASED`.
Commit and release are transactional and idempotent. The same reservation
cannot be committed after release or released after commit.

## Database configuration

The service uses the separate PostgreSQL database `inventory_db` and user
`inventory_user`. Configure `INVENTORY_DB_URL`, `INVENTORY_DB_USERNAME`, and
`INVENTORY_DB_PASSWORD`; never commit real credentials.

The initial repeatable demo seed is:

| Product ID | Name | Price minor | Currency | Stock |
|---|---|---:|---|---:|
| `a6b0a15c-8c9d-4b67-9c4d-8a54e4a03c17` | Demo product | 1299 | INR | 100 |
| `b7c1b26d-9d0e-4c78-8d5e-9b65f5b14d28` | Demo product plus | 2599 | INR | 50 |
| `c8d2c37e-0e1f-4d89-9e6f-ac76a6c25e39` | Demo accessory | 499 | INR | 200 |

Existing rows are not reset on startup.

## Tests

Run `cmd.exe /d /c mvnw.cmd -B test` after the Inventory database is
available. The deterministic fingerprint tests can run without PostgreSQL:

`cmd.exe /d /c mvnw.cmd -B -Dtest=ReservationFingerprintTest test`
