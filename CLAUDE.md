# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

```bash
# Build all modules (skip tests)
mvn clean install -DskipTests

# Build and push Docker images to Docker Hub
mvn spring-boot:build-image -DskipTests

# Run a single module locally
mvn -pl spring-kafka-otel-producer spring-boot:run

# Start the full local stack (Kafka, CockroachDB, OTel, Grafana, all services)
cd docker-compose && docker compose up -d

# Tear down
cd docker-compose && docker compose down

# End-to-end check (builds, starts Compose, asserts, stops; wipes Compose volumes)
scripts/e2e.sh

# Dependency scan with Trivy and the VEX gate (needs Docker)
mvn verify -Psecurity -fae -Dimage.publish=false

# Rebuild the base Java+OTel agent image (only needed when upgrading agent version)
cd docker-compose/base-image && docker build \
  --build-arg CORRETTO_VERSION=22-alpine \
  --build-arg OPENTELEMETRY_JAVA_AGENT_VERSION=2.18.0 \
  -f Dockerfile.base -t robotfood/java-otel-base:1.0.0 .
```

**Kubernetes (Helm):**
```bash
helm upgrade --install otel-demo ./helm --namespace otel-demo --create-namespace
```

## Architecture Overview

This is a multi-module Spring Boot 4.2.0 / Java 21 demo that traces a message end-to-end through a distributed pipeline using OpenTelemetry.

### Message Flow

```
HTTP POST /api/v1/kafka/publish
        │
        ▼
[producer] ──Kafka topic──▶ [consumer] ──writes──▶ CockroachDB
                                                         │
                                          [websocket] reads & polls
                                                         │
                                    [websocket-frontend] WebSocket client (Thymeleaf/STOMP)
```

The producer also supports a `delaySendSeconds` field to simulate slow producers (used by the `producer-slow` Docker Compose service for load-testing contrast).

### Modules

| Module | Port (local compose) | Role |
|---|---|---|
| `spring-kafka-otel-producer` | 8090 (fast), 8091 (slow) | REST → Kafka |
| `spring-kafka-otel-consumer` | 8092 | Kafka → CockroachDB |
| `spring-kafka-otel-websocket` | 8093 | CockroachDB → WebSocket |
| `spring-kafka-otel-websocket-frontend` | 8094 | Thymeleaf UI + STOMP client |
| `scaler` | — | K8s custom controller for autoscaling based on metrics |

`kafka-otel-websocket-frontend` (Angular) is a one-form page that publishes through the producer (`npm start`, which proxies `/api` to :8090; not a Compose service). Grafana Faro reports browser logs and traces to the `alloy` service (:12347), which sends logs to Loki and traces via the OTel collector to Tempo. `scripts/trace-check.mjs` there asserts a trace spans browser, producer and consumer.

### Observability Stack (Docker Compose)

All Java services use the **OpenTelemetry Java Agent** (attached via `JAVA_TOOL_OPTIONS`). Traces flow:

```
Java services / Kafka broker
        │  OTLP HTTP (4318)
        ▼
[otel-collector]
    │ traces ──▶ Tempo (3200)
    │ logs   ──▶ Loki (3100)
[Prometheus] scrapes /actuator/prometheus on all services
[Grafana] (3000) — anonymous login, visualizes all three signal types
```

The OTel collector config (`docker-compose/otel-collector.yaml`) filters out noise: Prometheus scrape spans and CockroachDB internal service spans are dropped before export to Tempo.

### Key Environment Variables

For running a service outside Docker Compose, set:
```bash
SPRING_KAFKA_BOOTSTRAP_SERVERS=localhost:9092
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:26257/testdb?sslmode=disable
OTEL_EXPORTER_OTLP_ENDPOINT=http://localhost:4318
OTEL_SERVICE_NAME=<service-name>
OTEL_METRICS_EXPORTER=none   # Prometheus is used instead of OTLP for metrics
```

Docker Compose reads defaults from `docker-compose/.env`.

### Database

CockroachDB runs in insecure mode (`sslmode=disable`). The consumer auto-creates two tables on startup (`kafka_message`, `update_time`) via JPA. The websocket service polls these tables and pushes updates over WebSocket.

### Kafka

Single-broker KRaft mode (no Zookeeper) in both Docker Compose and Helm. Default topic: `your_topic_name`. Consumer group: `spring-kafka-otel-consumer`.

### Load Testing

Two Locust containers (`locust-fast` :8089, `locust-slow` :8087) target the fast and slow producer instances respectively, enabling side-by-side latency comparison in Grafana.

### CI

GitHub Actions (`.github/workflows/ci.yml`) builds on JDK 21 and pushes images to Docker Hub (`emmettmoore/spring-kafka-otel-demo:<module-name>`) on push/PR to `main`. Requires `DOCKERHUB_USERNAME` and `DOCKER_HUB_TOKEN` secrets.
