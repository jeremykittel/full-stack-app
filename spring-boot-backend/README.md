# Spring Boot + Keycloak (OAuth2 / OIDC)

Spring Boot backend secured with **Keycloak** using:

- **OAuth2 Resource Server (JWT bearer tokens)** for `/api/**`
- **OAuth2 Login (OIDC)** for browser login flows (session-based)

The app also **persists Keycloak users + client roles** into the application PostgreSQL database (upsert on login/API requests) to support auditing and application-level queries.

## Tech stack

- Java 17
- Spring Boot 4.x
- Spring Security (OAuth2 Resource Server + OAuth2 Login)
- Spring Data JPA (PostgreSQL)
- Maven
- Docker Compose (Postgres, Keycloak, nginx, pgAdmin, MailDev)

## Running with Docker (recommended)

1) Create/update `.env` at the project root (used by Docker Compose).
2) Start infra:

```bash
docker compose up -d
```

### Services started by Docker Compose

- **PostgreSQL (app DB)**: `localhost:5432`
- **Keycloak PostgreSQL (Keycloak DB)**: `localhost:5433`
- **Keycloak** (behind nginx): `http://app.local/auth`
- **pgAdmin**: `http://localhost:5050`
- **MailDev**: `http://localhost:1080`

> Note: `app.local` is provided as a Docker network alias for nginx.  
> If you’re calling it from your host machine, you may need a hosts entry:
> `127.0.0.1 app.local`

## Running the backend

From the `spring-boot-backend` directory:

```bash
./mvnw spring-boot:run
```

## Authentication & authorization

### API requests
Call API endpoints with an **access token** from Keycloak:

- `Authorization: Bearer <ACCESS_TOKEN>`

### Role/permission mapping
The backend reads **client roles** from the Keycloak token and exposes them as Spring Security authorities:

- Role labels: `ADMIN`, `MANAGER`, `USER` are also available as `ROLE_ADMIN`, `ROLE_MANAGER`, `ROLE_USER`
- Permission-style roles (e.g. `admin:read`, `management:create`) are available as raw authorities (no `ROLE_` prefix)

### Persisting users & roles
On successful login / API requests, the backend upserts the local user row and stored authorities into PostgreSQL.

## API docs (OpenAPI / Swagger)

Once the app is running, open Swagger UI (path depends on Springdoc config). Common defaults:

- `/swagger-ui.html`
- `/swagger-ui/index.html`

## Build

```bash
./mvnw clean verify
```