# API Gateway

Public entry point for the target application.

Routes only:

- `POST /api/v1/orders` → Order Service `POST /internal/v1/orders`
- `GET /api/v1/orders/{orderId}` → Order Service `GET /internal/v1/orders/{orderId}`
- `/health` and `/actuator/health`

The Gateway forwards JSON bodies and `Idempotency-Key`, `X-Request-Id`,
`X-Correlation-Id`, and `traceparent` headers. It uses bounded connect/read
timeouts and returns a standard error envelope for upstream timeout or
unavailability. It has no persistence or checkout logic.
