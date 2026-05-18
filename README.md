# Order Management System

This is a simple Spring Boot backend application for managing customer orders.

The main focus of the implementation is asynchronous order processing, optimistic locking for concurrent updates, and soft delete handling.

When an order is created, the API stores it with `PENDING` status and immediately returns the response. A background async process later calculates the total order value and updates the status to `CONFIRMED`. Orders can then be updated to `SHIPPED`.

The project is implemented using Java 17, Spring Boot, Spring Data JPA, MySQL, and Gradle.

## Running the application

Run the application using:

```bash
./gradlew bootRun
```

Base URL:

```text
http://localhost:8080/api/v1
```

The application expects MySQL to be running on `localhost:3306`.

Set DB credentials before starting:

```bash
export MYSQL_USERNAME=root
export MYSQL_PASSWORD=your-password
./gradlew bootRun
```

The JDBC URL is configured with `createDatabaseIfNotExist=true`, so the database gets created automatically if permissions are available.

Tables are managed using Hibernate `ddl-auto=update`.

## Implementation details

Some implementation points worth mentioning:

- Order finalization is handled asynchronously using `@Async`
- Optimistic locking is implemented using JPA `@Version` on the `Order` entity
- Orders are soft deleted using Hibernate annotations
- Total value API is allowed only after the order reaches `CONFIRMED` state

## Main APIs

Customer APIs:

- `POST /customers`
- `GET /customers/{id}`
- `PUT /customers/{id}`
- `DELETE /customers/{id}`

Order APIs:

- `POST /orders`
- `GET /customers/{id}/orders`
- `PATCH /orders/{id}/status`
- `GET /orders/{id}/total-value`
- `DELETE /orders/{id}`

## Sample flow

Create customer:

```bash
curl -X POST localhost:8080/api/v1/customers \
-H "Content-Type: application/json" \
-d '{"name":"Ada","email":"ada@example.com","address":"1 Lane"}'
```

Create order:

```bash
curl -X POST localhost:8080/api/v1/orders \
-H "Content-Type: application/json" \
-d '{"customerId":1,"orderDate":"2026-05-01","items":[{"price":9.99,"quantity":2}]}'
```

Fetch total value after async confirmation:

```bash
curl localhost:8080/api/v1/orders/1/total-value
```

Update status:

```bash
curl -X PATCH localhost:8080/api/v1/orders/1/status \
-H "Content-Type: application/json" \
-d '{"status":"SHIPPED"}'
```