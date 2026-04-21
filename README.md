# ms-order-service

Order microservice built with Spring Boot that persists orders in PostgreSQL and publishes an order-processing message to RabbitMQ.

## Overview

This service is part of a microservices study project.
It handles order creation and order listing, stores data in PostgreSQL, and emits a message after a new order is created.

## Main Responsibilities

- Expose REST endpoints for creating and listing orders.
- Persist `Order` and `OrderItem` entities with JPA/Hibernate.
- Publish an event/message to RabbitMQ after order creation.

## Tech Stack

- Java 17
- Spring Boot 4
- Spring Web MVC
- Spring Data JPA
- PostgreSQL
- Spring AMQP (RabbitMQ)
- Docker Compose (PostgreSQL + Adminer for local support)

## Architecture

The project follows a simple layered architecture:

- `controller`: HTTP entrypoints.
- `service`: business orchestration and entity preparation.
- `repository`: persistence abstraction with Spring Data JPA.
- `model`: JPA entities.

Flow:

```text
Client -> OrderController -> OrderService -> OrderRepository -> PostgreSQL
                                      -> RabbitTemplate -> RabbitMQ
```

## Project Structure

- `src/main/java/com/microservices/order/controller/OrderController.java`: REST endpoints (`POST /orders`, `GET /orders`).
- `src/main/java/com/microservices/order/service/OrderService.java`: creates orders and binds child items to parent order before save.
- `src/main/java/com/microservices/order/model/Order.java`: `orders` entity with one-to-many items.
- `src/main/java/com/microservices/order/model/OrderItem.java`: item entity with many-to-one order.
- `src/main/java/com/microservices/order/repository/OrderRepository.java`: order persistence.
- `src/main/java/com/microservices/order/repository/OrderItemRepository.java`: order item persistence.
- `src/main/resources/application-example.properties`: configuration template.
- `docker-compose.yaml`: local PostgreSQL and Adminer.

## Domain Model

| Entity | Fields |
| --- | --- |
| `Order` | `id: Long`, `description: String`, `items: List<OrderItem>` |
| `OrderItem` | `id: Long`, `name: String`, `quantity: Integer`, `order: Order` |

Relationship: `Order` 1:N `OrderItem` with `CascadeType.ALL`.

## API

### Create Order

- `POST /orders`
- Body example:

```json
{
  "description": "First order",
  "items": [
    { "name": "Notebook", "quantity": 1 },
    { "name": "Mouse", "quantity": 2 }
  ]
}
```

- Behavior: saves order and items in PostgreSQL, then publishes a message to RabbitMQ.

### List Orders

- `GET /orders`
- Returns all persisted orders.

## Messaging Behavior

After `POST /orders`, the controller publishes with:

- Exchange: `""` (default exchange)
- Routing key: value from `broker.queue.processing.name`
- Payload: `orderCreated.toString()`

Default routing key currently used:

- `exchange.order.processing`

## Configuration

Use environment variables (recommended) with `application.properties` values:

- `SERVER_PORT` default: `8081`
- `SPRING_DATASOURCE_URL` default: `jdbc:postgresql://localhost:5433/msorder`
- `SPRING_DATASOURCE_USERNAME` default: `postgres`
- `SPRING_DATASOURCE_PASSWORD` default: `123456`
- `SPRING_JPA_HIBERNATE_DDL_AUTO` default: `update`
- `SPRING_RABBITMQ_ADDRESSES` required in current template
- `BROKER_QUEUE_PROCESSING_NAME` optional suggestion: use to externalize `broker.queue.processing.name`

Important:

- Keep `src/main/resources/application.properties` local and unversioned.
- Use `src/main/resources/application-example.properties` as the shared template.

## Local Run

### 1. Start local dependencies

```bash
docker compose up -d
```

This starts:

- PostgreSQL on `localhost:5433`
- Adminer on `localhost:8082`

### 2. Export environment variables

```bash
export SERVER_PORT=8081
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/msorder
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=123456
export SPRING_JPA_HIBERNATE_DDL_AUTO=update
export SPRING_RABBITMQ_ADDRESSES=amqp://guest:guest@localhost:5672
export BROKER_QUEUE_PROCESSING_NAME=exchange.order.processing
```

### 3. Run the service

```bash
mvn spring-boot:run
```

If your Maven wrapper is fully configured, you can also use:

```bash
./mvnw spring-boot:run
```

## Testing

Run tests with:

```bash
mvn test
```

Current automated test coverage is minimal (`contextLoads` only).

## Notes and Current Limitations

- `docker-compose.yaml` does not include RabbitMQ container yet.
- Published message payload is currently `Order#toString()` output.
- Queue/exchange declaration is expected to exist in RabbitMQ infrastructure.
