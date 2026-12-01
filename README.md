# Flashcards MCP

[![Build](https://github.com/crionuke/flashcards-mcp/actions/workflows/build.yml/badge.svg)](https://github.com/crionuke/flashcards-mcp/actions/workflows/build.yml)

Spaced-repetition flashcards as an [MCP](https://modelcontextprotocol.io) server, so an LLM can run your practice.

The LLM creates decks and cards, asks you the next due card, grades your answer and sends the rating back. The server
keeps the schedule with an FSRS-style algorithm. Each user sees only their own data: the server takes the user ID from
the OIDC bearer token and puts it in every query.

## MCP tools

| Tool | What it does |
| --- | --- |
| `createDeck` / `listDecks` / `deleteDeck` | Manage decks. `listDecks` gives the card and due counts of each deck. |
| `createCards` | Add 1–100 cards (front and back) to a deck in one transaction. |
| `listCards` / `deleteCards` | Show the cards of a deck with state and due date, or delete 1–100 cards by ID. |
| `getNextCard` | Give the due card of a deck with the earliest due date. |
| `reviewCard` | Apply a rating (`AGAIN`, `GOOD`, `EASY`), reschedule the card and return the next due card. |

## How it works

```text
LLM client (MCP Inspector, Claude, ...)
   │  MCP over HTTP, Authorization: Bearer <JWT>
   ▼
Quarkus  /mcp/*  ── validates the token ──►  Keycloak (realm flashcards-mcp)
   │  *Tools  →  *Tool  →  *Service (@Transactional)  →  Panache repository
   ▼
PostgreSQL  (Flyway: flashcards_deck, flashcards_card)
```

- **Auth:** `/mcp/*` accepts only authenticated requests. Quarkus OIDC runs in service (bearer-only) mode and
  publishes OAuth protected resource metadata, so an MCP client can find the authorization server.
- **Scheduling:** cards move through `NEW → LEARNING → REVIEW ⇄ RELEARNING`. Stability sets the next interval for a
  0.9 target retention (1 to 365 days, ×1.3 for `EASY`); difficulty changes how stability grows. Learning steps,
  retention and initial values are config (`flashcards.fsrs.*` in `application.yaml`).
- **Code:** one package per tool (`mcp/<area>/<tool>/`) with its response records. Hibernate Validator checks tool
  arguments, domain exceptions become MCP tool errors, and an interceptor puts a request ID and the user in the MDC.

## Stack

Java 25 · Quarkus 3 · `quarkus-mcp-server-http` · Hibernate ORM with Panache · PostgreSQL 18 · Flyway ·
Keycloak 26 (OIDC) · JUnit with `@QuarkusTest` · Docker Compose · GitHub Actions (build, test, push to GHCR).

## Run locally

```bash
docker compose up -d --wait               # PostgreSQL on :5432, Keycloak with the imported realm on :8000
./mvnw quarkus:dev                        # the app in dev mode
npx @modelcontextprotocol/inspector       # MCP Inspector; the realm has a client for it on localhost:6274
```

Health checks are at `/q/health`. `./export_realm.sh` writes the current Keycloak realm back to
`src/main/resources/keycloak/flashcards-mcp.json`. Production settings come from environment variables
(`DB_*`, `AUTH_*`), see `application-prod.yaml`. `./mvnw package` builds the fast-jar in `target/quarkus-app/`
and the image `ghcr.io/crionuke/flashcards-mcp`; `-Dnative` builds a native executable.

## Test

Run `docker compose up -d --wait && ./mvnw test`. The tests run against the real PostgreSQL of `docker compose`, with
no mocks and no Testcontainers. They cover the scheduler, the services (including access to the data of another user)
and each tool. If Docker runs on another host, set `TEST_HOST` (default `localhost`). CI runs the same steps with
`./mvnw package`, which also builds the container image.

## License

[MIT](LICENSE). The Keycloak realm export in `src/main/resources/keycloak/` holds fixed keys, a fixed client secret
and a test user. It and the credentials in `compose.yaml` and `src/main/resources/application-{dev,test}.yaml` are
for local development only: a real deployment creates its own realm, keys and secrets.
