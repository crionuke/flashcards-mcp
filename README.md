# Flashcards (starters.app)

Spaced-repetition flashcards exposed over [MCP](https://modelcontextprotocol.io) so you can create decks, review cards,
and let an LLM drive your practice session. Built with Quarkus, PostgreSQL, and the FSRS scheduling algorithm.

## Stack

- Quarkus 3 on Java 25 (Hibernate ORM with Panache, OIDC)
- `quarkus-mcp-server-http` for the MCP transport
- PostgreSQL 18 with Flyway migrations
- Keycloak 26 for authentication (bearer tokens for `/mcp/*`)

## Useful scripts for local development

- Start required dependencies (Postgres for the app, Postgres + Keycloak for auth): `docker compose up -d`
- Run the app in dev mode: `./mvnw quarkus:dev`
- Run MCP Inspector against the local server: `npx @modelcontextprotocol/inspector`
- Export the current Keycloak realm to `src/main/resources/keycloak/flashcards-mcp.json`: `./export_realm.sh`

## Testing

Dev Services are disabled; tests run against the `docker compose` dependencies instead of spawning Testcontainers, so
the suite works under Docker-in-Docker. Start the dependencies (`docker compose up -d --wait`) and run `./mvnw test`.
Tests reach Postgres and Keycloak at `${ENVIRONMENT_DEPS_HOST}` (default `localhost`); when the daemon is remote or the
deps run as sibling containers, set `ENVIRONMENT_DEPS_HOST` to that host (e.g. `ENVIRONMENT_DEPS_HOST=docker`).

## Endpoints

- `POST /mcp/*` — MCP server, bearer-token authenticated (service OIDC tenant)
- `GET /q/health` — health checks

## Configuration

App-specific settings live under the `flashcards:` namespace in `src/main/resources/application.yaml` (e.g. FSRS
retention, learning/relearning steps, initial stability and difficulty). Environment-specific overrides go in
`application-dev.yaml`, `application-test.yaml`, and `application-prod.yaml`.

## Build

- Package: `./mvnw package` (produces a fast-jar in `target/quarkus-app/`)
- Container image: built automatically by the `quarkus-container-image-docker` extension and tagged
  `ghcr.io/crionuke/flashcards-mcp`
- Native image: `./mvnw package -Dnative`
