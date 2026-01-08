# Körber Java Microservices Assignment (Spring Boot)

This repository contains two microservices:
- **inventory-service** (port **8081**) — maintains inventory batches (expiry-based) and reserves stock (FEFO)
- **order-service** (port **8080**) — places orders and communicates with inventory-service via REST

Key features
- H2 + Liquibase data load at startup
- Controller/Service/Repository layers
- Inventory reservation strategy behind a **Factory Pattern**
- Basic observability: request **Correlation Id** header (`X-Correlation-Id`)
- Swagger UI enabled for quick API exploration

## Prerequisites
- Java 17+
- Maven 3.9+

## Build
```bash
mvn clean install
```

## Run
### 1) Inventory Service
```bash
cd inventory-service
mvn spring-boot:run
```

### 2) Order Service
```bash
cd order-service
mvn spring-boot:run
```

## Swagger
- Inventory: http://localhost:8081/swagger-ui.html
- Order: http://localhost:8080/swagger-ui.html

## APIs

### Inventory
- `GET /inventory/{productId}`  
  Returns batches **sorted by expiryDate**.
- `POST /inventory/update`  
  Reserves inventory (FEFO) and decreases stock.

Example reserve request:
```json
{ "productId": 1002, "quantity": 3 }
```

### Order
- `POST /order`  
  Places an order (status `PLACED`) and reserves inventory.

Example request:
```json
{ "productId": 1002, "quantity": 3 }
```

## Reservation Mode
Inventory supports config:
- `inventory.reservation.allow-partial=true` (default): partial reservation returns **206**
- `inventory.reservation.allow-partial=false`: insufficient reservation returns **409**

Order supports:
- `order.allow-partial=true` (default): partial order saved as `PARTIALLY_PLACED`
- `order.allow-partial=false`: partial reservation leads to `REJECTED`

## H2 Console
- Inventory: http://localhost:8081/h2-console (JDBC: `jdbc:h2:mem:inventorydb`)
- Order: http://localhost:8080/h2-console (JDBC: `jdbc:h2:mem:orderdb`)

## Tests
```bash
mvn test
```
