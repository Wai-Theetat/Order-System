# Order Management REST API (Learning Edition)

A straightforward **Java 21 + Spring Boot 4.2.0 + Spring Data JPA + PostgreSQL** backend project demonstrating clean 3-layer architecture, relational entity modeling (`orders` ↔ `order_items`), and enforced order status lifecycle transitions.

## Prerequisites

- Java 21
- Docker & Docker Compose
- No global Maven installation needed — use the included Maven Wrapper (`./mvnw`).

## Quick Start

### 1. Start PostgreSQL
```bash
docker compose up -d
```

### 2. Run the API
```bash
./mvnw spring-boot:run
```
The server listens on `http://localhost:8080`. Hibernate automatically creates/updates the `orders` and `order_items` tables (`ddl-auto=update`).

### 3. Run Automated Tests
Unit and MockMvc tests do not require a running database:
```bash
./mvnw test
```

---

## Project Structure

```text
src/main/java/com/example/ordermanagement/
├── OrderManagementApplication.java
├── controller/   # OrderController (HTTP endpoints under /api/orders)
├── service/      # OrderService (business logic & lifecycle validation)
├── repository/   # OrderRepository (Spring Data JPA + @EntityGraph)
├── model/        # Order, OrderItem, OrderStatus
├── dto/          # Java 21 request/response records
└── exception/    # Custom exceptions & GlobalExceptionHandler (400 / 404)
```

---

## Order Lifecycle

- `PENDING` → `CONFIRMED` or `CANCELLED`
- `CONFIRMED` → `SHIPPED`
- `SHIPPED` → `DELIVERED`
- `DELIVERED` and `CANCELLED` are terminal states.

Invalid transitions return `400 Bad Request`.

---

## Core REST Endpoints (`curl` Examples)

### Create an order (`POST /api/orders`)
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Alice Smith",
    "items": [
      { "productName": "Keyboard", "quantity": 2, "unitPrice": 49.99 },
      { "productName": "Mouse", "quantity": 1, "unitPrice": 25.00 }
    ]
  }'
```

### List orders (`GET /api/orders` or `GET /api/orders?status=PENDING`)
```bash
curl http://localhost:8080/api/orders
curl "http://localhost:8080/api/orders?status=PENDING"
```

### Get a single order (`GET /api/orders/{id}`)
```bash
curl http://localhost:8080/api/orders/1
```

### Update order status (`PATCH /api/orders/{id}/status`)
```bash
curl -X PATCH http://localhost:8080/api/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{ "status": "CONFIRMED" }'
```

### Delete an order (`DELETE /api/orders/{id}`)
```bash
curl -X DELETE http://localhost:8080/api/orders/1
```

---

## Stopping PostgreSQL
```bash
docker compose down
```
(Add `-v` if you also want to wipe the `postgres_data` volume.)


## AI-Usage

This is project using Gemini-AI to generate \
	- Automate Test for faster my learning varification.\
	- Generate readme.\
	- Guide my way of learning Java Spring Boot.

