# Order Service

Internal checkout orchestrator for the TraceMind target application.

## Endpoints

- `POST /internal/v1/orders` with required `Idempotency-Key`
- `GET /internal/v1/orders/{orderId}`
- Actuator health: `/actuator/health`

The service owns PostgreSQL database `order_db` and user `order_user`. It
obtains authoritative product prices from Inventory, reserves stock, calls the
simulated Payment Service, commits inventory after successful payment, and
releases inventory after definitive decline.

Payment retries always reuse the same idempotency key and identical body.
Order idempotency records are retained indefinitely. Unknown payment outcomes
return `504 DEPENDENCY_TIMEOUT` and persist `PAYMENT_OUTCOME_UNKNOWN` without
committing or releasing inventory. Inventory commit failure persists
`PENDING`/`COMMIT_PENDING`; release failure after decline uses bounded retries
and then requires manual recovery.
