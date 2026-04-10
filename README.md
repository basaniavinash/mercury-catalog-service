# Mercury Catalog Service

Product catalog service for the Mercury e-commerce platform. Manages item inventory with a two-layer caching strategy (Redis + DB), Prometheus metrics, and structured JSON logging — built for a production observability stack.

---

## What it does

| Feature | Detail |
|---------|--------|
| **Item lookup** | `GET /items/{id}` — cache-first with DB fallback |
| **Item creation** | `POST /items` — writes to DB and invalidates cache |
| **Category filtering** | `GET /items?category=...` — paginated listing by category enum |
| **Metrics** | Prometheus endpoint via Micrometer; cache hit/miss rates, request latency |
| **Request tracing** | `X-Request-ID` header propagated through all log lines |

---

## Stack

| Layer | Technology |
|-------|-----------|
| Runtime | Java 21, Spring Boot 4.0 |
| Database | PostgreSQL + Flyway migrations |
| Cache | Redis (Lettuce client, 10-minute TTL) |
| Auth | Spring Security, OAuth2 Resource Server |
| Observability | Micrometer/Prometheus, Logstash JSON logging, OpenTelemetry |

---

## Caching strategy

Cache-aside with miss markers to prevent cache stampedes:

```
GET /items/{id}
  │
  ├─ Redis HIT → return item
  │
  ├─ Redis MISS-MARKER HIT → return 404 (item doesn't exist, cached negative)
  │
  └─ Redis MISS
      ├─ Query PostgreSQL
      ├─ Found → cache item (TTL: 10 min), return item
      └─ Not found → cache miss marker (TTL: 60 sec), return 404
```

The miss marker prevents multiple concurrent requests from hammering the database for a non-existent item. The short TTL (60s vs 10min) means newly created items become visible quickly.

Cache failures are swallowed — the service degrades gracefully to DB-only rather than returning errors.

---

## Design decisions

### Two-tier TTL

Items are cached for 10 minutes. Negative results ("item not found") are cached for only 60 seconds. This asymmetry balances read performance against the window where a newly created item is invisible to reads.

### JSON schema validation

Incoming requests are validated against a JSON schema before any business logic runs. This gives structured error responses for malformed payloads without polluting service code with validation conditionals.

### Distributed tracing via request ID filter

A `RequestIdFilter` generates or propagates a UUID on every request and injects it into the MDC. Every log line written during that request carries the same ID — making distributed trace reconstruction possible without a full tracing backend.

---

## Running locally

```bash
# Start infrastructure (see mercury-docker)
docker compose up postgres redis

./mvnw spring-boot:run
```

Metrics available at `http://localhost:8080/actuator/prometheus`. Scrape with Prometheus or point at the full stack in `mercury-docker`.
