# Distributed Event Processing Platform

Accepts events from producers, processes them asynchronously through Kafka and delivers them
to subscribed webhook endpoints with retries, a dead letter queue, rate limiting and full
observability. Built as a modular monolith on Java 25 and Spring Boot 4.

## Run locally

Requirements: JDK 25, Colima (or Docker Desktop) with Docker Compose.

```bash
colima start --cpu 4 --memory 6
cp .env.example .env
docker compose up -d              # PostgreSQL :5433, Redis :6380, Kafka :9092
docker compose ps                 # wait until all three are "healthy"
export JAVA_HOME=<path to JDK 25>
./mvnw spring-boot:run            # app on http://127.0.0.1:8080
```

PostgreSQL and Redis use host ports 5433 and 6380 so they don't clash with native installs on
the default ports. The API has no authentication until the security milestone, so the app and
every container listen on 127.0.0.1 only.

## Useful endpoints

| URL | What it shows |
|---|---|
| `GET /actuator/health` | App, database and disk health |
| `GET /actuator/prometheus` | Metrics in Prometheus format |
