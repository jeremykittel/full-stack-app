# Angular App (Keycloak-enabled)

Angular frontend for the full-stack app. Local development is set up to work with **Keycloak** authentication.

## Prereqs

- Node.js (use the version expected by the repo/tooling)
- Yarn (this repo uses **Yarn**)

Install dependencies:

```bash
yarn install
```

## Development server

Start the dev server:

```bash
yarn start
```

Open:

- `https://app.local:4200/`

The app reloads automatically when you change source files.

## HTTPS on `app.local` (required for Keycloak PKCE)

`keycloak-js` uses the Web Crypto API for PKCE. Browsers only expose Web Crypto in a **secure context**:

- `https://…` ✅
- `http://localhost…` ✅ (special-case)
- `http://app.local…` ❌

So for local dev on `app.local`, run Angular on **HTTPS**.

### 1) Map `app.local` to localhost

Add to `/etc/hosts`:

```text
127.0.0.1 app.local
```

### 2) Install mkcert (macOS)

```bash
brew install mkcert
brew install nss # optional; helpful for Firefox
mkcert -install
```

### 3) Generate a local certificate for `app.local`

From the `angular-app` folder:

```bash
mkdir -p .cert
mkcert -key-file .cert/app.local-key.pem -cert-file .cert/app.local.pem app.local
```

This creates:

- `angular-app/.cert/app.local.pem`
- `angular-app/.cert/app.local-key.pem`

> Do not commit the private key.

### 4) Keycloak SPA client settings

In Keycloak, the SPA client should include:

- **Valid redirect URIs**: `https://app.local:4200/*`
- **Web origins**: `https://app.local:4200`

## API calls (local)

If the frontend calls the backend API during local development, use one of:

- an Angular dev-server **proxy** (recommended), or
- environment configuration pointing to the backend base URL.

## Build

```bash
yarn build
```

Build output is written to `dist/`.

## Unit tests

```bash
yarn test
```
