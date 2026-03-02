# Full-Stack App (Angular + Spring Boot + Keycloak)

Monorepo containing:

- **Angular** frontend (`angular-app`)
- **Spring Boot** backend (`spring-boot-backend`)
- **Docker Compose** infrastructure (`docker/`) including Postgres, Keycloak, nginx, pgAdmin, MailDev

Authentication is handled by **Keycloak (OAuth2/OIDC)**.

## Quick start (local)

### 1) Prereqs
- Docker + Docker Compose
- Java 17
- Node.js + **Yarn**
- (Recommended) add `app.local` to your hosts file:
  - `127.0.0.1 app.local`

### 2) Start infrastructure

From the repo root:

```bash
docker compose up -d
```

Services:

- Postgres (app DB): `localhost:5432`
- Keycloak (via nginx): `http://app.local/auth`
- pgAdmin: `http://localhost:5050`
- MailDev: `http://localhost:1080`

### 3) Run the backend

```bash
cd spring-boot-backend
./mvnw spring-boot:run
```

### 4) Run the frontend

```bash
cd angular-app
yarn install
yarn start
```

Open:

- `https://app.local:4200/`

> The Angular app uses HTTPS on `app.local` for Keycloak PKCE support.  
> See `angular-app/README.md` for local certificate setup.

## Keycloak: admin login + realm + test user

### Admin console
Open the Keycloak Admin Console:

- `http://app.local/auth/admin`

Sign in with the **admin** credentials configured for Docker Compose (see the project’s environment configuration).

### Realm
This project uses a Keycloak realm named:

- `ninjasmoke`

After logging into the admin console, select the `ninjasmoke` realm from the realm dropdown.

### Test user for local login
When the infrastructure is started, the project imports a realm configuration that includes **a test user** you can use to log into the Angular app via Keycloak.

- Test username: `jeremy`
- Test password: `taco`

> Note: The real `ninjasmoke` realm exists and includes this test user in the imported configuration.

## Project structure

- `angular-app/` — Angular UI (Keycloak-enabled)
- `spring-boot-backend/` — Spring Boot API (OAuth2 Resource Server + OAuth2 Login)
- `docker/` — Docker Compose + Keycloak import/themes + nginx config

## Security overview

- Backend `/api/**` is secured as an **OAuth2 Resource Server** (JWT bearer tokens).
- Browser flows use **OIDC login** (session-based).
- Backend persists Keycloak users + client roles to Postgres (upsert on login/API requests).

## Docs

- Frontend: `angular-app/README.md`
- Backend: `spring-boot-backend/README.md`
```