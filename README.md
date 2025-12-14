# Spring Boot Phone Shop Backend

Backend REST API for the static phone shop frontend.

## Tech

- Java 17, Spring Boot 3.1.x
- H2 in-memory DB (no external database needed)
- JWT auth (Bearer token)

## Seeded accounts / data

- Admin account is created automatically on startup:
  - username: `admin`
  - password: `adadad`
- Products are auto-seeded from `src/main/resources/seed/products.json` (converted from the frontend's `data/products.js`).

## Run

```bash
cd springboot-backend
mvn spring-boot:run
```

- API base URL: `http://localhost:8080`
- H2 console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:phoneshop`)

## API endpoints

### Auth

- `POST /api/auth/register`  
  Body: `{ "username": "...", "password": "...", "firstName": "...", "lastName": "...", "email": "..." }`

- `POST /api/auth/login`  
  Body: `{ "username": "...", "password": "..." }`  
  Response: `{ "token": "...", "user": { ... } }`

- `GET /api/auth/me` (requires Bearer token)

### Products

- `GET /api/products`
- `GET /api/products/{masp}`

Admin-only (Bearer token of an ADMIN):

- `POST /api/products`
- `PUT /api/products/{masp}`
- `DELETE /api/products/{masp}`

### Orders

Authenticated user:

- `POST /api/orders`  
  Body:
  ```json
  {"items":[{"masp":"Sam0","quantity":1}]}
  ```

- `GET /api/orders/me`

Admin:

- `GET /api/admin/orders`
- `PUT /api/admin/orders/{id}/status`  
  Body: `{ "status": "APPROVED" }`

- `GET /api/admin/users`
- `PUT /api/admin/users/{id}/lock?off=true|false`

## Notes

- CORS is enabled with `*` for development convenience.
- JWT secret is in `application.properties`. Change it for any real deployment.
