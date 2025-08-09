# YourShop - Advanced E-commerce Backend (Spring Boot 3, Java 17)

Enterprise-grade e-commerce backend featuring authentication, product catalog, cart, orders, payments (simulated), reviews, and search-ready architecture.

## Tech Stack
- Java 17, Spring Boot 3.x
- MySQL, Redis (optional), Elasticsearch (optional)
- JPA/Hibernate, MapStruct, Spring Security (JWT)
- Swagger/OpenAPI via Springdoc

## Run locally
1. With Docker:
   - `docker compose up --build`
2. Without Docker:
   - Ensure MySQL is running and update `src/main/resources/application.yml`
   - Run: `./mvnw spring-boot:run` (or `mvn spring-boot:run`)

Swagger UI: http://localhost:8080/swagger-ui.html

## Modules
- Auth: `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/refresh`, `GET /api/auth/me`
- Products: CRUD and search `GET /api/products`
- Categories: CRUD and `GET /api/categories/tree`
- Vendors: `POST /api/vendors/apply`, admin approve
- Cart: add/update/remove, `POST /api/orders/checkout`
- Orders: view my orders, admin list and status update
- Payments: `POST /api/payments/initiate` (simulated)
- Reviews: add, list per product, admin approve (auto updates avg rating)

## SQL Schema
See `src/main/resources/schema.sql` for a reference schema. Hibernate manages DDL at runtime.

## Testing
- Unit tests in `src/test/java/com/yourshop/services/*`
- Run: `mvn test`

## Configuration
Configure MySQL and JWT in `application.yml` or via environment variables.

## Security
- JWT access and refresh tokens
- Roles: `ROLE_USER`, `ROLE_VENDOR`, `ROLE_ADMIN`
