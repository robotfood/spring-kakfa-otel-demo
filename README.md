# Getting Started

## What is this?

This is a project for demonstrating observability concepts. It contains a docker compose containing:

* OTEL Collector
* Grafana
* Grafana Tempo
* Prometheus
* Zookeeper
* Kafka
* CockroachDB (OSS version)
* Pyrra

Currently, the non-containerized components are:

* A Kafka producer, which accepts messages via REST and publishes to a Kafka topic
* A Kafka consumer, which reads messages from a Kafka topic and writes to CockroachDB
* A websocket application, which reads messages from CockroachDB and publishes them to a websocket
* A front end that streams messages to a user from a websocket connection

## Pre-requisites

* docker
* docker compose
* JDK 21

## How To Run?

### Compile the Java project

* mvn clean install -DskipTests

### Start Observability Stack

* cd ./docker-compose \
* docker-compose up -d

### Stop Observability Stack

cd ./docker-compose \
docker compose down

### Restart Observability Stack

cd ./docker-compose 
docker compose down && docker compose build && docker compose up -d

### Shell into a container

Example: docker exec -it docker-compose-roach-1 /bin/sh

### Build the applicaiton

mvn clean install -DskipTests

### Start the demo apps via Maven

mvn -pl spring-kafka-otel-consumer -am spring-boot:run -javaagent:./opentelemetry-javaagent.jar -Dotel.service.name=spring-kafka-demo -Dotel.exporter otlp.endpoint=<http://localhost:14317>

mvn -pl spring-kafka-otel-producer -am spring-boot:run

### Start traffic via Locust (Fast Producer)

http://localhost:8088/

### Start traffic via Locust (Slow Producer)

http://localhost:8089/

### Manually post a message to the Fast Poducer

<http://localhost:8090/kafka/publish?message=abc123>

### Manually post a message to the Slow Producer

<http://localhost:8091/kafka/publish?message=abc123&delay=5000>

### View the websocket GUI

<http://localhost:8094>

### View the metrics

<http://localhost:8091/actuator/prometheus>
<http://localhost:8092/actuator/prometheus>

![HTTP metrics](./docs/image.png)

![Kafka metrics](./docs/image-1.png)

### View the traces

<http://localhost:3000>

![Traces view 1](./docs/image-2.png)

![Traces view 2](./docs/image-3.png)