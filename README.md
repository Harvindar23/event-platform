# Distributed Event Processing Platform

Accepts events from producers, processes them asynchronously through Kafka and delivers them
to subscribed webhook endpoints with retries, a dead letter queue, rate limiting and full
observability. Built as a modular monolith on Java 25 and Spring Boot 4.

## Run locally

Requirements: JDK 25, Docker (Docker Desktop or Colima).

```bash
cp .env.example .env              # then change the passwords
docker compose up -d              # PostgreSQL, Redis, Kafka
docker compose ps                 # wait until all three are "healthy"
./mvnw spring-boot:run            # app on http://127.0.0.1:8080
```

The API has no authentication until the security milestone, so the app and every container
listen on 127.0.0.1 only.

## Useful endpoints

| URL | What it shows |
|---|---|
| `GET /actuator/health` | App, database and disk health |
| `GET /actuator/prometheus` | Metrics in Prometheus format |
