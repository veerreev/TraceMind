# TraceMind Target Application — API Contract

**Document:** `CONTRACT.md`  
**Contract version:** 0.1 (proposed initial contract)  
**Status:** Draft for team review  
**Scope:** Target distributed application only

---

## 1. Purpose and scope

This document defines the initial communication contracts for the target application monitored by TraceMind.

It covers:

- Client ↔ API Gateway
- API Gateway ↔ Order Service
- Order Service ↔ Payment Service
- Order Service ↔ Inventory Service
- Payment Service ↔ PostgreSQL
- Inventory Service ↔ PostgreSQL

The contract defines service responsibilities, HTTP endpoints, JSON request and response structures, persistence responsibilities, and error handling.

**This is a proposed design contract, not a claim that these endpoints or schemas are already implemented.** The SRS describes the target application as a sample distributed application with an API Gateway, Order Service, Payment Service, Inventory Service, and persistence. It does not prescribe detailed business rules or endpoint schemas. The assumptions below therefore need team review before implementation.

The TraceMind platform's own APIs (telemetry, experiments, incidents, anomaly detection, RCA, dashboard, etc.) are explicitly out of scope.

## 2. Design decisions and assumptions

The initial target application is a small synchronous order/checkout application intended to generate realistic inter-service traffic for observability and fault-injection experiments.

1. The client communicates only with the API Gateway for application operations.
2. The API Gateway routes client order requests to the Order Service. It does not implement order, payment, or inventory business logic.
3. The Order Service orchestrates checkout and is the only service in this initial design that calls both Payment and Inventory.
4. Payment and Inventory do not expose client-facing endpoints.
5. Service-to-service communication uses HTTP/JSON over the internal Docker network.
6. PostgreSQL is accessed by Payment and Inventory through their own persistence layers using a database driver/SQL. PostgreSQL is **not** an HTTP microservice and does not call the application services.
7. Payment and Inventory own their data. The Order Service does not directly read or write their tables.
8. The initial checkout flow is synchronous. Asynchronous messaging/events can be introduced later if the implementation requires them.
9. Payment is simulated for the target application; no real payment provider or sensitive card data is included.
10. Amounts are represented as integer minor units (for example, `2599` means 25.99 in the currency specified). This avoids floating-point money calculations.
11. All timestamps use ISO 8601 UTC strings.
12. Every client order-creation request must include an idempotency key so that a retry does not create duplicate orders or duplicate payment attempts.

### 2.1 Checkout sequence

The proposed successful flow is:

1. Client sends an order request to the API Gateway.
2. Gateway forwards it to the Order Service.
3. Order Service validates the request and creates an order in `PENDING` state.
4. Order Service asks Inventory Service to reserve the requested quantities.
5. If inventory is reserved, Order Service asks Payment Service to process the payment.
6. If payment succeeds, Order Service marks the order `CONFIRMED`.
7. Order Service returns the order result through the Gateway to the client.

Failure handling:

- If inventory cannot be reserved, the order is marked `REJECTED`; payment is not attempted.
- If payment is declined or fails definitively, Order Service asks Inventory Service to release the reservation and marks the order `PAYMENT_FAILED`.
- If a dependency times out and the outcome is unknown, Order Service must not blindly repeat a non-idempotent operation. It should use the same idempotency key when retrying or query the dependency to establish the outcome.
- If releasing inventory fails, the order remains failed and the release failure is logged/observable for later retry or investigation. The system must not report that the reservation was released unless Inventory confirms it.

The Order Service is the checkout orchestrator. This keeps business decisions out of the Gateway.

## 3. Service boundaries and responsibilities

| Component | Owns / responsible for | Must not do |
|---|---|---|
| Client | Submit order requests; retrieve order details; display returned status and errors | Call Payment or Inventory directly; connect to PostgreSQL |
| API Gateway | Public HTTP entry point; route requests to Order Service; apply cross-cutting request handling; propagate request/trace identifiers; return downstream responses/errors | Implement checkout, payment, or stock business rules; access service databases |
| Order Service | Validate order-level rules; create and update order state; orchestrate inventory reservation and payment; handle compensation; expose order endpoints | Read/write Payment or Inventory tables directly; implement payment processing or stock accounting |
| Payment Service | Process simulated payment requests; enforce payment idempotency; persist payment attempts/results; return payment outcome | Create or update orders; reserve inventory; expose its API to the client in this design |
| Inventory Service | Maintain product stock; reserve and release quantities; prevent overselling; persist stock and reservation state | Process payments; create or update orders; expose its API to the client in this design |
| PostgreSQL | Durable persistence for Payment and Inventory data | Initiate HTTP calls or business workflows; act as an application API |

### 3.1 Communication overview

| Caller | Receiver | Protocol | Purpose |
|---|---|---|---|
| Client | API Gateway | HTTP/JSON | Create and retrieve orders |
| API Gateway | Order Service | Internal HTTP/JSON | Forward public order operations |
| Order Service | Inventory Service | Internal HTTP/JSON | Reserve and release stock |
| Order Service | Payment Service | Internal HTTP/JSON | Process and retrieve payment outcome |
| Payment Service | PostgreSQL | PostgreSQL wire protocol / SQL via driver | Persist payment records |
| Inventory Service | PostgreSQL | PostgreSQL wire protocol / SQL via driver | Persist products, stock, and reservations |

**Two-way communication clarification:** In the service-to-service rows, the caller sends a request and the receiver returns an HTTP response on that same connection. This does not mean both services independently initiate requests. In the database rows, the application service initiates SQL operations and receives query results; PostgreSQL does not call the service.

## 4. Shared API conventions

### 4.1 Base paths

- Public API: `/api/v1`
- Internal service APIs: `/internal/v1`

The hostnames and ports are deployment configuration and must not be hard-coded into this contract. Within Docker Compose, services should use their service names for internal DNS resolution.

### 4.2 Content and identifiers

- Request and response content type: `application/json`
- Resource identifiers: UUID strings.
- `orderId`, `paymentId`, `reservationId`, and `productId` are UUIDs.
- `quantity` is a positive integer.
- `amountMinor` is a non-negative integer.
- `currency` is a three-letter uppercase currency code (for example, `INR`).
- Timestamps are UTC ISO 8601 strings, for example: `2026-11-02T10:15:30Z`.

### 4.3 Common headers

| Header | Direction | Required | Meaning |
|---|---|---:|---|
| `Content-Type: application/json` | Request | Yes, when body exists | JSON request body |
| `Accept: application/json` | Request | Recommended | JSON response expected |
| `X-Request-Id` | Client/Gateway and propagated internally | Recommended | Identifier for one HTTP request |
| `traceparent` | Propagated across services | When tracing is enabled | W3C Trace Context propagation |
| `Idempotency-Key` | Client → Gateway → Order | Required for order creation | Prevents duplicate order creation on retries |
| `Idempotency-Key` | Order → Payment | Required | Prevents duplicate payment processing |
| `X-Correlation-Id` | Propagated internally | Recommended | Correlates logs for a business operation |

The Gateway should preserve incoming correlation/trace headers where valid and create a request ID when one is absent. The services should include these identifiers in logs. Distributed trace propagation should use the standard `traceparent` header rather than inventing a custom trace format.

### 4.4 Common error response

All HTTP APIs use the following error envelope for request, validation, authorization, conflict, and server errors:

```json
{
  "timestamp": "2026-11-02T10:15:30Z",
  "status": 400,
  "code": "VALIDATION_ERROR",
  "message": "The request contains invalid fields.",
  "details": [
    {
      "field": "items[0].quantity",
      "issue": "must be greater than zero"
    }
  ],
  "requestId": "d8c17d35-7b5b-4e6c-98a8-8aefc4b10c11"
}
```

Field rules:

| Field | Type | Required | Description |
|---|---|---:|---|
| `timestamp` | string (date-time) | Yes | Time the error was produced |
| `status` | integer | Yes | HTTP status code |
| `code` | string | Yes | Stable machine-readable error code |
| `message` | string | Yes | Human-readable summary |
| `details` | array of objects | No | Optional field or dependency details |
| `requestId` | string | No | Request identifier for troubleshooting |

Clients should make decisions using `status` and `code`, not by parsing the human-readable `message`.

---

## 5. Client ↔ API Gateway contract

The client calls only the Gateway. The Gateway exposes the following initial endpoints and forwards them to the Order Service.

### 5.1 Create an order

`POST /api/v1/orders`

**Required headers**

```http
Content-Type: application/json
Accept: application/json
Idempotency-Key: <unique-client-generated-key>
```

**Request body**

```json
{
  "customerId": "f43c2d4e-8f4e-4c1a-9d6d-42e1fcbf52d2",
  "items": [
    {
      "productId": "a6b0a15c-8c9d-4b67-9c4d-8a54e4a03c17",
      "quantity": 2
    }
  ],
  "paymentMethod": "SIMULATED"
}
```

| Field | Type | Required | Rules |
|---|---|---:|---|
| `customerId` | string (UUID) | Yes | Identifies the customer in the demo application |
| `items` | array | Yes | Must contain at least one item |
| `items[].productId` | string (UUID) | Yes | Product to order |
| `items[].quantity` | integer | Yes | Must be greater than zero |
| `paymentMethod` | string | Yes | Initially only `SIMULATED` is supported |

The client does not supply the price or total. The Order Service obtains trusted product pricing from Inventory Service (see Section 7.1) and calculates the order total. This avoids trusting a client-submitted price.

**Success response — `201 Created`**

```json
{
  "orderId": "1b72cb34-ff0c-48f4-bd57-b45d0c9a4a21",
  "customerId": "f43c2d4e-8f4e-4c1a-9d6d-42e1fcbf52d2",
  "status": "CONFIRMED",
  "items": [
    {
      "productId": "a6b0a15c-8c9d-4b67-9c4d-8a54e4a03c17",
      "quantity": 2,
      "unitPriceMinor": 1299,
      "currency": "INR",
      "lineTotalMinor": 2598
    }
  ],
  "totalAmountMinor": 2598,
  "currency": "INR",
  "paymentId": "5d318e19-ef54-45d0-97e6-9a6d8b8b1d88",
  "createdAt": "2026-11-02T10:15:30Z"
}
```

| Field | Type | Description |
|---|---|---|
| `orderId` | string (UUID) | Created order |
| `customerId` | string (UUID) | Customer |
| `status` | string enum | `CONFIRMED`, `PAYMENT_FAILED`, or `REJECTED` |
| `items` | array | Items and server-calculated prices |
| `items[].productId` | string (UUID) | Product |
| `items[].quantity` | integer | Ordered quantity |
| `items[].unitPriceMinor` | integer | Unit price in minor currency units |
| `items[].currency` | string | ISO 4217 currency code |
| `items[].lineTotalMinor` | integer | Unit price × quantity |
| `totalAmountMinor` | integer | Total order amount |
| `currency` | string | Order currency |
| `paymentId` | string (UUID) or null | Payment record, if one was created |
| `createdAt` | string (date-time) | Creation timestamp |

`201 Created` means the order resource was created. It does not guarantee that payment succeeded. The `status` field communicates the business outcome. For example, a declined simulated payment can produce `201` with `status: "PAYMENT_FAILED"` and a payment record.

**Business rejection — `409 Conflict`**

If requested stock is unavailable, the Gateway returns the Order Service's conflict response:

```json
{
  "timestamp": "2026-11-02T10:15:30Z",
  "status": 409,
  "code": "INSUFFICIENT_STOCK",
  "message": "One or more products do not have sufficient stock.",
  "details": [
    {
      "productId": "a6b0a15c-8c9d-4b67-9c4d-8a54e4a03c17",
      "requestedQuantity": 2,
      "availableQuantity": 1
    }
  ],
  "requestId": "d8c17d35-7b5b-4e6c-98a8-8aefc4b10c11"
}
```

**Other responses**

| Status | Code | Meaning |
|---:|---|---|
| `400` | `VALIDATION_ERROR` | Invalid JSON or fields |
| `409` | `IDEMPOTENCY_KEY_CONFLICT` | Same key reused with a different request body |
| `422` | `UNSUPPORTED_PAYMENT_METHOD` | Payment method is not supported |
| `502` | `DEPENDENCY_ERROR` | A downstream service returned an unusable response |
| `503` | `DEPENDENCY_UNAVAILABLE` | A required service is unavailable |
| `504` | `DEPENDENCY_TIMEOUT` | A downstream service timed out |

### 5.2 Retrieve an order

`GET /api/v1/orders/{orderId}`

**Path parameter**

| Name | Type | Required | Description |
|---|---|---:|---|
| `orderId` | UUID string | Yes | Order to retrieve |

**Success — `200 OK`**

Returns the same order representation as the create-order response, using the current persisted order status.

**Errors**

- `400 INVALID_ORDER_ID` — malformed UUID.
- `404 ORDER_NOT_FOUND` — no order exists for the supplied ID.
- `503 DEPENDENCY_UNAVAILABLE` — Order Service cannot be reached.

### 5.3 Gateway forwarding behaviour

| Public Gateway route | Internal destination |
|---|---|
| `POST /api/v1/orders` | `POST http://order-service/internal/v1/orders` |
| `GET /api/v1/orders/{orderId}` | `GET http://order-service/internal/v1/orders/{orderId}` |

The Gateway should:
- forward the HTTP method, body, and relevant headers;
- propagate trace and correlation identifiers;
- apply configured connection/read timeouts;
- avoid automatically retrying order creation unless the same idempotency key is preserved;
- return the Order Service's response status and body without changing business meaning;
- return a standard gateway error envelope if the Order Service cannot be reached.

No public Gateway routes to Payment or Inventory are defined in this initial contract.

---

## 6. API Gateway ↔ Order Service contract

The Gateway is the caller; Order Service is the receiver.

### 6.1 Create an order internally

`POST /internal/v1/orders`

The request body and required `Idempotency-Key` are identical to Section 5.1. The Gateway forwards the request rather than translating it into a different business payload.

**Responses**

- `201 Created` — order resource created; body is the order representation from Section 5.1.
- `400`, `409`, `422`, `502`, `503`, `504` — common error envelope with the codes defined in Section 5.1.

### 6.2 Retrieve an order internally

`GET /internal/v1/orders/{orderId}`

**Response:** `200 OK` with the order representation, or `400` / `404` / `500` as appropriate.

### 6.3 Internal API security

These endpoints must be reachable only on the internal application network in the initial Docker Compose environment. They must not be published as public client endpoints. If the deployment later requires stronger service identity, add service-to-service authentication (for example, mTLS or signed service credentials) as a separately reviewed change.

---

## 7. Order Service ↔ Inventory Service contract

Order Service initiates inventory operations. Inventory returns a synchronous response.

### 7.1 Get product information and price

`GET /internal/v1/products/{productId}`

This endpoint allows Order Service to obtain the authoritative unit price and currency before calculating the order total.

**Success — `200 OK`**

```json
{
  "productId": "a6b0a15c-8c9d-4b67-9c4d-8a54e4a03c17",
  "name": "Demo product",
  "unitPriceMinor": 1299,
  "currency": "INR",
  "active": true
}
```

| Field | Type | Description |
|---|---|---|
| `productId` | UUID string | Product identifier |
| `name` | string | Display name |
| `unitPriceMinor` | integer | Price in minor currency units |
| `currency` | string | ISO 4217 currency code |
| `active` | boolean | Whether the product can be ordered |

**Errors:** `404 PRODUCT_NOT_FOUND`, `409 PRODUCT_INACTIVE`, `503 DATABASE_UNAVAILABLE`.

### 7.2 Reserve stock

`POST /internal/v1/inventory/reservations`

**Required header:** `Idempotency-Key` (Order Service supplies a stable key for this order's reservation operation).

**Request**

```json
{
  "orderId": "1b72cb34-ff0c-48f4-bd57-b45d0c9a4a21",
  "items": [
    {
      "productId": "a6b0a15c-8c9d-4b67-9c4d-8a54e4a03c17",
      "quantity": 2
    }
  ]
}
```

| Field | Type | Required | Description |
|---|---|---:|---|
| `orderId` | UUID string | Yes | Order requesting the reservation |
| `items` | array | Yes | Requested stock lines |
| `items[].productId` | UUID string | Yes | Product |
| `items[].quantity` | integer | Yes | Positive quantity |

**Success — `201 Created`**

```json
{
  "reservationId": "1cb96cc0-65cb-4a1b-8c85-44e93804ab45",
  "orderId": "1b72cb34-ff0c-48f4-bd57-b45d0c9a4a21",
  "status": "RESERVED",
  "items": [
    {
      "productId": "a6b0a15c-8c9d-4b67-9c4d-8a54e4a03c17",
      "quantity": 2
    }
  ],
  "createdAt": "2026-11-02T10:15:30Z"
}
```

**Errors**

| Status | Code | Meaning |
|---:|---|---|
| `400` | `VALIDATION_ERROR` | Invalid reservation request |
| `404` | `PRODUCT_NOT_FOUND` | Product does not exist |
| `409` | `INSUFFICIENT_STOCK` | Requested quantity is unavailable |
| `409` | `IDEMPOTENCY_KEY_CONFLICT` | Key reused with a different request |
| `503` | `DATABASE_UNAVAILABLE` | Inventory database unavailable |

Inventory must reserve all requested items atomically: either all requested quantities are reserved or none are. Concurrent requests must not cause stock to become negative.

### 7.3 Release a reservation

`DELETE /internal/v1/inventory/reservations/{reservationId}`

Used as a compensating operation if payment definitively fails after stock has been reserved.

**Success — `200 OK`**

```json
{
  "reservationId": "1cb96cc0-65cb-4a1b-8c85-44e93804ab45",
  "orderId": "1b72cb34-ff0c-48f4-bd57-b45d0c9a4a21",
  "status": "RELEASED",
  "releasedAt": "2026-11-02T10:16:00Z"
}
```

Repeated release requests should be safe: if the reservation is already `RELEASED`, return `200 OK` with its current state. A reservation that does not exist returns `404 RESERVATION_NOT_FOUND`.

### 7.4 Inventory response states

- `RESERVED` — quantities have been reserved.
- `RELEASED` — previously reserved quantities have been returned to available stock.

A reservation is not the same as a completed sale. The initial contract does not require a separate stock-commit endpoint; stock decrement/commit semantics should be agreed before implementation if the team wants reservations to expire or be committed separately.

---

## 8. Order Service ↔ Payment Service contract

Order Service initiates payment processing. Payment Service returns the payment outcome. The client never calls Payment Service directly in this design.

### 8.1 Process a payment

`POST /internal/v1/payments`

**Required header:** `Idempotency-Key` (stable for the payment attempt associated with the order).

**Request**

```json
{
  "orderId": "1b72cb34-ff0c-48f4-bd57-b45d0c9a4a21",
  "customerId": "f43c2d4e-8f4e-4c1a-9d6d-42e1fcbf52d2",
  "amountMinor": 2598,
  "currency": "INR",
  "paymentMethod": "SIMULATED"
}
```

| Field | Type | Required | Description |
|---|---|---:|---|
| `orderId` | UUID string | Yes | Order being paid for |
| `customerId` | UUID string | Yes | Customer |
| `amountMinor` | integer | Yes | Positive amount in minor units |
| `currency` | string | Yes | ISO 4217 currency |
| `paymentMethod` | string | Yes | Initially `SIMULATED` only |

**Payment processed — `201 Created`**

```json
{
  "paymentId": "5d318e19-ef54-45d0-97e6-9a6d8b8b1d88",
  "orderId": "1b72cb34-ff0c-48f4-bd57-b45d0c9a4a21",
  "status": "SUCCEEDED",
  "amountMinor": 2598,
  "currency": "INR",
  "processedAt": "2026-11-02T10:15:45Z"
}
```

**Payment declined — `201 Created`**

A decline is a completed business outcome, not a server/transport error. Payment Service persists the attempt and returns a payment resource:

```json
{
  "paymentId": "5d318e19-ef54-45d0-97e6-9a6d8b8b1d88",
  "orderId": "1b72cb34-ff0c-48f4-bd57-b45d0c9a4a21",
  "status": "DECLINED",
  "amountMinor": 2598,
  "currency": "INR",
  "failureCode": "SIMULATED_DECLINE",
  "failureMessage": "The simulated payment was declined.",
  "processedAt": "2026-11-02T10:15:45Z"
}
```

| Field | Type | Description |
|---|---|---|
| `paymentId` | UUID string | Payment attempt identifier |
| `orderId` | UUID string | Associated order |
| `status` | enum | `SUCCEEDED` or `DECLINED` |
| `amountMinor` | integer | Attempted amount |
| `currency` | string | ISO 4217 currency |
| `failureCode` | string or null | Present for a decline |
| `failureMessage` | string or null | Human-readable decline explanation |
| `processedAt` | string (date-time) | Processing timestamp |

**Errors**

| Status | Code | Meaning |
|---:|---|---|
| `400` | `VALIDATION_ERROR` | Invalid payment request |
| `409` | `IDEMPOTENCY_KEY_CONFLICT` | Same key used with a different payment request |
| `422` | `UNSUPPORTED_PAYMENT_METHOD` | Method is not supported |
| `503` | `DATABASE_UNAVAILABLE` | Payment database unavailable |
| `500` | `PAYMENT_PROCESSING_ERROR` | Unexpected processing failure |

A decline is represented in the response body as `status: "DECLINED"`. It must not be represented as `500`, because the payment service successfully processed the request and determined that payment should be declined.

### 8.2 Retrieve a payment

`GET /internal/v1/payments/{paymentId}`

**Success — `200 OK`**

Returns the payment representation defined above.

**Errors:** `400 INVALID_PAYMENT_ID`, `404 PAYMENT_NOT_FOUND`, `503 DATABASE_UNAVAILABLE`.

This endpoint is useful when Order Service receives a timeout and needs to determine whether the payment was processed before deciding what to do next.

### 8.3 Payment retry rules

- Order Service may retry a request after a connection failure or timeout only with the **same** idempotency key and identical request body.
- Payment Service must return the original payment result for a repeated idempotent request, rather than creating a second payment.
- A `DECLINED` payment is a business result. Do not automatically retry it as though it were a temporary server error.
- If the outcome is unknown, Order Service should query the payment by known ID where possible or repeat the idempotent request. It must not create a new key simply because the first request timed out.

---

## 9. Service ↔ PostgreSQL persistence contracts

PostgreSQL does not expose REST endpoints in this architecture. The following is a **logical persistence contract** describing the minimum data each service owns. SQL table names and columns may be adjusted during implementation, but ownership and data meaning should remain consistent.

The services may initially use one PostgreSQL server/container for convenience, but should use separate databases or schemas and credentials so that each service owns its data. One service must not query or modify another service's tables.

### 9.1 Payment Service persistence

Suggested table: `payments`

| Column | SQL type | Constraints / meaning |
|---|---|---|
| `payment_id` | UUID | Primary key |
| `order_id` | UUID | Required; identifier supplied by Order Service |
| `customer_id` | UUID | Required |
| `amount_minor` | BIGINT | Required; greater than zero |
| `currency` | CHAR(3) | Required |
| `status` | VARCHAR(20) | `SUCCEEDED` or `DECLINED` |
| `idempotency_key` | VARCHAR(255) | Required; unique |
| `failure_code` | VARCHAR(100) | Nullable |
| `failure_message` | TEXT | Nullable |
| `created_at` | TIMESTAMPTZ | Required |
| `processed_at` | TIMESTAMPTZ | Required |

Recommended constraints/indexes:

- Primary key on `payment_id`.
- Unique constraint on `idempotency_key`.
- Index on `order_id`.
- Check constraint that `amount_minor > 0`.
- Check constraint restricting `status` to supported values.

Payment Service writes and reads this data through its own repository/persistence layer. The Order Service obtains payment information only through the Payment Service API.

### 9.2 Inventory Service persistence

Suggested tables: `products`, `inventory_stock`, and `stock_reservations`.

**`products`**

| Column | SQL type | Constraints / meaning |
|---|---|---|
| `product_id` | UUID | Primary key |
| `name` | VARCHAR(200) | Required |
| `unit_price_minor` | BIGINT | Required; non-negative |
| `currency` | CHAR(3) | Required |
| `active` | BOOLEAN | Required |

**`inventory_stock`**

| Column | SQL type | Constraints / meaning |
|---|---|---|
| `product_id` | UUID | Primary key and FK to `products` |
| `available_quantity` | INTEGER | Required; must not be negative |
| `updated_at` | TIMESTAMPTZ | Required |

**`stock_reservations`**

| Column | SQL type | Constraints / meaning |
|---|---|---|
| `reservation_id` | UUID | Primary key |
| `order_id` | UUID | Required |
| `idempotency_key` | VARCHAR(255) | Required; unique |
| `status` | VARCHAR(20) | `RESERVED` or `RELEASED` |
| `created_at` | TIMESTAMPTZ | Required |
| `released_at` | TIMESTAMPTZ | Nullable |

**`stock_reservation_items`**

| Column | SQL type | Constraints / meaning |
|---|---|---|
| `reservation_id` | UUID | FK to `stock_reservations` |
| `product_id` | UUID | FK to `products` |
| `quantity` | INTEGER | Required; greater than zero |

Recommended constraints/indexes:

- Unique constraint on `stock_reservations.idempotency_key`.
- Index on `stock_reservations.order_id`.
- Check constraints preventing negative stock and non-positive reservation quantities.
- Use a database transaction and appropriate row locking or conditional update when reserving stock, so concurrent reservations cannot oversell inventory.
- Releasing a reservation must be transactional and idempotent.

Inventory Service alone reads and writes these tables. The Order Service obtains product and reservation information through the Inventory Service API.

---

## 10. Error handling and resilience rules

### 10.1 Error categories

| Category | Example | Expected handling |
|---|---|---|
| Client/request error | Invalid UUID, missing item, quantity <= 0 | Return `400`; do not call downstream services |
| Business conflict | Insufficient stock | Return `409`; do not attempt payment |
| Business outcome | Payment declined | Persist decline; return payment resource; Order Service marks order `PAYMENT_FAILED` and releases reservation |
| Dependency unavailable | Payment or Inventory cannot be reached | Apply bounded timeout; return a dependency error if outcome cannot be established |
| Dependency timeout | No response before timeout | Treat outcome as potentially unknown; use idempotency/query before retrying |
| Persistence error | PostgreSQL unavailable | Service returns `503`; do not claim the operation succeeded |
| Unexpected error | Unhandled application exception | Return generic `500`; log detailed exception internally |

### 10.2 HTTP status code conventions

| Status | Meaning |
|---:|---|
| `200 OK` | Successful retrieval or idempotent release |
| `201 Created` | A new order, payment, or reservation resource was created |
| `400 Bad Request` | Malformed request or invalid field |
| `404 Not Found` | Requested resource does not exist |
| `409 Conflict` | Insufficient stock or idempotency conflict |
| `422 Unprocessable Content` | Syntactically valid request with unsupported operation/value |
| `500 Internal Server Error` | Unexpected service failure |
| `502 Bad Gateway` | Gateway received an invalid/unusable upstream response |
| `503 Service Unavailable` | Required service or database unavailable |
| `504 Gateway Timeout` | Gateway or caller timed out waiting for an upstream service |

### 10.3 Timeout and retry guidance

Initial configurable defaults for local development (to be tuned after measuring the application):

| Call | Connect timeout | Response timeout |
|---|---:|---:|
| Gateway → Order | 1 second | 3 seconds |
| Order → Inventory | 1 second | 2 seconds |
| Order → Payment | 1 second | 3 seconds |

These values are starting points, not performance requirements.

- Use bounded timeouts; never wait indefinitely.
- Do not retry validation errors, insufficient-stock responses, or payment declines.
- Retry only transient failures, with a small retry limit and backoff.
- Preserve the same idempotency key and request body across retries.
- Avoid retrying at multiple layers simultaneously, which can multiply requests.
- A timeout does not prove that the receiver did not process the request.
- Log dependency name, operation, duration, outcome, request ID, and trace context.

### 10.4 Order consistency and compensation

The checkout flow spans multiple services and databases; it is not one distributed PostgreSQL transaction.

The Order Service should coordinate the workflow:

| Step | Action | If it fails |
|---|---|---|
| 1 | Create order as `PENDING` | Return an appropriate error |
| 2 | Reserve inventory | Mark order `REJECTED` if stock is unavailable |
| 3 | Process payment | If definitively declined, release inventory and mark `PAYMENT_FAILED` |
| 4 | Confirm order | Mark `CONFIRMED` after successful payment |

If a timeout leaves payment outcome unknown, do not release stock or initiate a fresh payment until the payment outcome has been checked. If a compensation operation fails, record it clearly so it can be retried or investigated.

This is a small orchestrated saga-style workflow; the initial implementation does not require a message broker.

### 10.5 Security and data handling

- Do not expose internal service endpoints or database ports to the public client.
- Do not store or log real card numbers, CVVs, passwords, or payment credentials. The initial payment method is simulated.
- Validate all incoming request fields at the service boundary.
- Keep database credentials in environment configuration/secrets, not in source control.
- Return generic server-error messages to clients; keep stack traces and sensitive details in internal logs only.

---

## 11. Suggested additional communication

No additional synchronous service-to-service relationship is required for the initial checkout workflow.

In particular:

- Do **not** make Payment Service call Inventory Service directly. Order Service coordinates both operations.
- Do **not** make Inventory Service call Payment Service.
- Do **not** route internal Order → Payment or Order → Inventory calls back through the public Gateway.
- Do **not** let PostgreSQL call either service.

A future payment-provider integration could add Payment Service ↔ external payment provider communication. That is outside the initial simulated-payment contract.

A future asynchronous event such as `OrderConfirmed` or `PaymentFailed` may be useful if the application later introduces notifications or independent consumers. A message broker is not necessary for the first implementation.

---

## 12. Contract implementation and change rules

1. Review this draft as a team before implementing endpoints.
2. Agree on endpoint paths, field names, enum values, status codes, and failure behaviour.
3. Keep this document in the shared repository as `CONTRACT.md`.
4. Implement DTOs and service interfaces to match the agreed contract.
5. Use mocks/stubs based on these request and response examples so services can be developed in parallel.
6. Add integration tests for the successful checkout path and each defined failure path.
7. If a contract changes, update this document and the affected tests together.
8. Do not silently change field names, meanings, or status codes in one service without coordinating with its callers.

### 12.1 Minimum integration scenarios

- Successful order: stock reserved, payment succeeds, order confirmed.
- Insufficient stock: order rejected; Payment Service is not called.
- Payment declined: reservation released; order marked payment failed.
- Inventory Service unavailable: no payment attempt; dependency error returned.
- Payment Service unavailable before processing: bounded failure response; no false confirmation.
- Payment timeout after possible processing: idempotency/query prevents duplicate payment.
- Duplicate client order request with same idempotency key and same body: same order result returned.
- Same idempotency key with a different body: `409 IDEMPOTENCY_KEY_CONFLICT`.
- Inventory reservation race: stock never becomes negative.
- Order retrieval: current persisted order state returned.

---

## 13. Items requiring team confirmation

The SRS and initial implementation plan establish the target application components and broad purpose, but do not specify the detailed business contract. Confirm these decisions before treating this draft as final:

1. Is the target application's demo use case an order/checkout flow with customer and product IDs?
2. Should payment be simulated, as assumed here, or should it integrate with an external provider?
3. Should an order be retained with `PAYMENT_FAILED` status after a decline, or should failed orders be represented differently?
4. Should inventory reservations expire automatically, or is explicit release sufficient for the initial version?
5. Will Payment and Inventory use separate PostgreSQL databases, separate schemas, or separate credentials within one database?
6. Are the proposed public order retrieval endpoint and internal product lookup endpoint required for the first demo?

Until these are agreed, this document should be treated as **Draft 0.1**, not as an approved or implemented contract.
